package dev.jianmu.application.service.internal;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.jianmu.application.command.TaskActivatingCmd;
import dev.jianmu.application.exception.DataNotFoundException;
import dev.jianmu.application.query.NodeDef;
import dev.jianmu.application.query.NodeDefApi;
import dev.jianmu.el.ElContext;
import dev.jianmu.event.Publisher;
import dev.jianmu.event.impl.WatchDeferredResultTerminateEvent;
import dev.jianmu.infrastructure.exception.DBException;
import dev.jianmu.infrastructure.storage.MonitoringFileService;
import dev.jianmu.node.definition.aggregate.NodeParameter;
import dev.jianmu.task.aggregate.*;
import dev.jianmu.task.repository.InstanceParameterRepository;
import dev.jianmu.task.repository.TaskInstanceRepository;
import dev.jianmu.task.repository.VolumeRepository;
import dev.jianmu.task.service.InstanceDomainService;
import dev.jianmu.trigger.event.TriggerEvent;
import dev.jianmu.trigger.repository.TriggerEventRepository;
import dev.jianmu.workflow.aggregate.parameter.Parameter;
import dev.jianmu.workflow.aggregate.process.ProcessStatus;
import dev.jianmu.workflow.aggregate.process.TaskStatus;
import dev.jianmu.workflow.el.ExpressionLanguage;
import dev.jianmu.workflow.repository.AsyncTaskInstanceRepository;
import dev.jianmu.workflow.repository.ParameterRepository;
import dev.jianmu.workflow.repository.WorkflowInstanceRepository;
import dev.jianmu.workflow.repository.WorkflowRepository;
import dev.jianmu.workflow.service.ParameterDomainService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 任务实例内部应用服务
 * <p>
 * 属于application模块service/internal包，负责任务实例的内部生命周期管理。
 * 核心功能包括：任务实例的创建/执行成功/执行失败/运行/终止、
 * Volume任务创建、End任务激活、输出参数处理等。
 * </p>
 *
 * @author Ethan Liu
 */
@Service
@Slf4j
public class TaskInstanceInternalApplication {
    /** 任务实例仓储 */
    private final TaskInstanceRepository taskInstanceRepository;
    /** 流程定义仓储 */
    private final WorkflowRepository workflowRepository;
    /** 实例领域服务 */
    private final InstanceDomainService instanceDomainService;
    /** 参数仓储 */
    private final ParameterRepository parameterRepository;
    /** 参数领域服务 */
    private final ParameterDomainService parameterDomainService;
    /** 触发器事件仓储 */
    private final TriggerEventRepository triggerEventRepository;
    /** 实例参数仓储 */
    private final InstanceParameterRepository instanceParameterRepository;
    /** 节点定义查询API */
    private final NodeDefApi nodeDefApi;
    /** 表达式语言服务 */
    private final ExpressionLanguage expressionLanguage;
    /** 流程实例仓储 */
    private final WorkflowInstanceRepository workflowInstanceRepository;
    /** 文件监控服务 */
    private final MonitoringFileService monitoringFileService;
    /** 异步任务实例仓储 */
    private final AsyncTaskInstanceRepository asyncTaskInstanceRepository;
    /** 缓存卷仓储 */
    private final VolumeRepository volumeRepository;
    /** 事件发布器 */
    private final Publisher publisher;

    public TaskInstanceInternalApplication(
            TaskInstanceRepository taskInstanceRepository,
            WorkflowRepository workflowRepository,
            InstanceDomainService instanceDomainService,
            ParameterRepository parameterRepository,
            ParameterDomainService parameterDomainService,
            TriggerEventRepository triggerEventRepository,
            InstanceParameterRepository instanceParameterRepository,
            NodeDefApi nodeDefApi,
            ExpressionLanguage expressionLanguage,
            WorkflowInstanceRepository workflowInstanceRepository,
            MonitoringFileService monitoringFileService,
            AsyncTaskInstanceRepository asyncTaskInstanceRepository,
            VolumeRepository volumeRepository,
            Publisher publisher
    ) {
        this.taskInstanceRepository = taskInstanceRepository;
        this.workflowRepository = workflowRepository;
        this.instanceDomainService = instanceDomainService;
        this.parameterRepository = parameterRepository;
        this.parameterDomainService = parameterDomainService;
        this.triggerEventRepository = triggerEventRepository;
        this.instanceParameterRepository = instanceParameterRepository;
        this.nodeDefApi = nodeDefApi;
        this.expressionLanguage = expressionLanguage;
        this.workflowInstanceRepository = workflowInstanceRepository;
        this.monitoringFileService = monitoringFileService;
        this.asyncTaskInstanceRepository = asyncTaskInstanceRepository;
        this.volumeRepository = volumeRepository;
        this.publisher = publisher;
    }

    /**
     * 查找所有运行中的任务
     *
     * @return 运行中的任务实例列表
     */
    public List<TaskInstance> findRunningTask() {
        return this.taskInstanceRepository.findRunningTask();
    }

    /**
     * 创建任务实例
     * <p>
     * 根据激活命令创建任务实例，计算任务参数，保存输入参数和任务实例
     * </p>
     *
     * @param cmd 任务激活命令
     */
    @Transactional
    public void create(TaskActivatingCmd cmd) {
        var workflow = this.workflowRepository.findByRefAndVersion(cmd.getWorkflowRef(), cmd.getWorkflowVersion())
                .orElseThrow(() -> new DataNotFoundException("未找到流程定义: " + cmd.getWorkflowRef()));
        var asyncTask = workflow.findNode(cmd.getNodeRef());
        var nodeDef = this.nodeDefApi.getByType(asyncTask.getType());
        // 创建任务实例
        List<TaskInstance> taskInstances = this.taskInstanceRepository.findByBusinessId(cmd.getAsyncTaskInstanceId());
        // 运行前检查规则
        this.instanceDomainService.runningCheck(taskInstances);
        var nodeInfo = NodeInfo.Builder.aNodeDef()
                .name(nodeDef.getName())
                .icon(nodeDef.getIcon())
                .description(nodeDef.getDescription())
                .creatorName(nodeDef.getCreatorName())
                .creatorRef(nodeDef.getCreatorRef())
                .ownerName(nodeDef.getOwnerName())
                .ownerRef(nodeDef.getOwnerRef())
                .ownerType(nodeDef.getOwnerType())
                .workerType(nodeDef.getWorkerType())
                .type(nodeDef.getType())
                .documentLink(nodeDef.getDocumentLink())
                .sourceLink(nodeDef.getSourceLink())
                .build();
        var taskInstance = TaskInstance.Builder.anInstance()
                .serialNo(taskInstances.size() + 1)
                .defKey(asyncTask.getType())
                .nodeInfo(nodeInfo)
                .asyncTaskRef(asyncTask.getRef())
                .workflowRef(workflow.getRef())
                .workflowVersion(workflow.getVersion())
                .businessId(cmd.getAsyncTaskInstanceId())
                .triggerId(cmd.getTriggerId())
                .build();
        // 查询参数源
        var eventParameters = this.triggerEventRepository.findById(cmd.getTriggerId())
                .map(TriggerEvent::getParameters)
                .orElseGet(List::of);
        var instanceParameters = this.instanceParameterRepository
                .findLastOutputParamByTriggerId(cmd.getTriggerId());
        // 创建表达式上下文
        var context = new ElContext();
        // 全局参数加入上下文
        workflow.getGlobalParameters()
                .forEach(globalParameter -> context.add(
                        "global",
                        globalParameter.getName(),
                        Parameter.Type.getTypeByName(globalParameter.getType()).newParameter(globalParameter.getValue()))
                );
        // 事件参数加入上下文
        var eventParams = eventParameters.stream()
                .map(eventParameter -> Map.entry(eventParameter.getName(), eventParameter.getParameterId()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        var eventParamValues = this.parameterRepository.findByIds(new HashSet<>(eventParams.values()));
        var eventMap = this.parameterDomainService.matchParameters(eventParams, eventParamValues);
        // 事件参数scope为event
        eventMap.forEach((key, val) -> context.add("trigger", key, val));
        // 任务输出参数加入上下文
        Map<String, String> outParams = new HashMap<>();
        instanceParameters.forEach(instanceParameter -> {
            // 输出参数scope为workflowType.asyncTaskRef
            outParams.put(instanceParameter.getWorkflowType() + "." + instanceParameter.getAsyncTaskRef() + "." + instanceParameter.getRef(), instanceParameter.getParameterId());
            // 输出参数scope为asyncTaskRef
            outParams.put(instanceParameter.getAsyncTaskRef() + "." + instanceParameter.getRef(), instanceParameter.getParameterId());
        });
        var outParamValues = this.parameterRepository.findByIds(new HashSet<>(outParams.values()));
        var outMap = this.parameterDomainService.matchParameters(outParams, outParamValues);
        outMap.forEach(context::add);

        workflow.setExpressionLanguage(this.expressionLanguage);
        workflow.setContext(context);
        Map<String, Parameter<?>> params = Map.of();
        try {
            params = workflow.calculateTaskParams(asyncTask.getRef());
        } catch (RuntimeException e) {
            log.warn("任务参数计算错误：{}", e.getMessage());
            taskInstance.executeFailed();
            // 保存任务实例
            this.taskInstanceRepository.add(taskInstance);
            return;
        }

        // 创建任务实例输入参数
        var instanceInputParameters = this.createInstanceParameters(params, taskInstance, workflow.getType().name(), nodeDef.getInputParameters());

        // 保存参数
        this.parameterRepository.addAll(new ArrayList<>(params.values()));
        // 保存任务实例输入参数
        this.instanceParameterRepository.addAll(instanceInputParameters);
        // 保存任务实例
        this.taskInstanceRepository.add(taskInstance);
    }

    /**
     * 创建Volume类型的任务实例
     * <p>
     * 为流程实例创建开始/结束任务实例和Volume记录
     * </p>
     *
     * @param triggerId 触发器ID
     */
    @Transactional
    public void createVolumeTask(String triggerId) {
        this.workflowInstanceRepository.findByTriggerId(triggerId)
                .ifPresent(workflow -> {
                    var startAsyncTaskInstance = this.asyncTaskInstanceRepository.findByTriggerIdAndTaskRef(triggerId, "start")
                            .orElseThrow(() -> new RuntimeException("未找到异步开始任务实例 " + triggerId));
                    this.taskInstanceRepository.add(TaskInstance.Builder.anInstance()
                            .serialNo(1)
                            .defKey("start")
                            .nodeInfo(NodeInfo.Builder.aNodeDef().name("start").build())
                            .asyncTaskRef("start")
                            .workflowRef(workflow.getWorkflowRef())
                            .workflowVersion(workflow.getWorkflowVersion())
                            .businessId(startAsyncTaskInstance.getId())
                            .triggerId(triggerId)
                            .build());
                    var endAsyncTaskInstance = this.asyncTaskInstanceRepository.findByTriggerIdAndTaskRef(triggerId, "end")
                            .orElseThrow(() -> new RuntimeException("未找到异步结束任务实例 " + triggerId));
                    this.taskInstanceRepository.add(TaskInstance.Builder.anInstance()
                            .serialNo(1)
                            .defKey("end")
                            .nodeInfo(NodeInfo.Builder.aNodeDef().name("end").build())
                            .asyncTaskRef("end")
                            .workflowRef(workflow.getWorkflowRef())
                            .workflowVersion(workflow.getWorkflowVersion())
                            .businessId(endAsyncTaskInstance.getId())
                            .triggerId(triggerId)
                            .build());
                    // 创建Volume记录
                    var volume = Volume.Builder.aVolume().name(triggerId)
                            .scope(Volume.Scope.WORKFLOW)
                            .workflowRef(startAsyncTaskInstance.getWorkflowRef())
                            .build();
                    this.volumeRepository.create(volume);
                    log.info("创建Volume: {}", volume.getName());
                });
    }

    /**
     * 激活End任务
     * <p>
     * 检查流程中所有非End任务是否已完成，若完成则激活End任务
     * </p>
     *
     * @param triggerId 触发器ID
     */
    @Retryable(
            value = {DBException.OptimisticLocking.class},
            maxAttempts = 5,
            backoff = @Backoff(delay = 1000L, multiplier = 2),
            listeners = "retryListener"
    )
    @Transactional
    public void activeEndTask(String triggerId) {
        var workflowInstance = this.workflowInstanceRepository.findByTriggerId(triggerId)
                .orElseThrow(() -> new DataNotFoundException("未找到流程实例"));
        if (workflowInstance.getStatus() == ProcessStatus.FINISHED) {
            this.commitEndEvent(triggerId);
            return;
        }
        // 终止状态的流程实例
        var asyncTaskInstances = this.asyncTaskInstanceRepository.findByTriggerId(triggerId);
        var finished = asyncTaskInstances.stream()
                .filter(asyncTaskInstance -> !asyncTaskInstance.getAsyncTaskType().equalsIgnoreCase("end"))
                .noneMatch(asyncTaskInstance -> asyncTaskInstance.getStatus() == TaskStatus.RUNNING);
        var endAsyncTask = asyncTaskInstances.stream()
                .filter(asyncTaskInstance -> asyncTaskInstance.getAsyncTaskType().equalsIgnoreCase("end"))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("未找到结束任务"));
        if (!finished || endAsyncTask.getStatus() != TaskStatus.INIT) {
            return;
        }
        endAsyncTask.waiting();
        this.asyncTaskInstanceRepository.activateById(endAsyncTask, endAsyncTask.getVersion());
        this.commitEndEvent(triggerId);
    }

    /**
     * 提交End任务事件
     *
     * @param triggerId 触发器ID
     */
    private void commitEndEvent(String triggerId) {
        this.taskInstanceRepository.findByTriggerId(triggerId).stream()
                .filter(taskInstance -> taskInstance.getDefKey().equals("end") && taskInstance.getStatus() == InstanceStatus.INIT)
                .findFirst()
                .ifPresent(this.taskInstanceRepository::commitEvent);
    }

    /**
     * 终止任务实例
     *
     * @param asyncTaskInstanceId 异步任务实例ID
     */
    @Transactional
    public void terminate(String asyncTaskInstanceId) {
        var taskInstance = this.taskInstanceRepository.findByBusinessIdAndMaxSerialNo(asyncTaskInstanceId)
                .orElseThrow(() -> new DataNotFoundException("未找到该任务实例"));
        this.publisher.publish(WatchDeferredResultTerminateEvent.builder()
                .workerId(taskInstance.getWorkerId())
                .businessId(taskInstance.getBusinessId())
                .build());
        if (taskInstance.getStatus() == InstanceStatus.WAITING) {
            taskInstance.executeFailed();
            this.taskInstanceRepository.updateStatus(taskInstance);
        }
    }

    /**
     * 处理任务执行成功
     * <p>
     * 解析输出参数，保存任务实例输出参数和参数值
     * </p>
     *
     * @param taskInstanceId 任务实例ID
     * @param resultFile     结果文件内容
     */
    @Transactional
    public void executeSucceeded(String taskInstanceId, String resultFile) {
        TaskInstance taskInstance = this.taskInstanceRepository.findById(taskInstanceId)
                .orElseThrow(() -> new DataNotFoundException("未找到该任务实例"));
        MDC.put("triggerId", taskInstance.getTriggerId());
        taskInstance.executeSucceeded();
        if (taskInstance.isVolume()) {
            this.taskInstanceRepository.saveSucceeded(taskInstance);
            return;
        }
        var workflow = this.workflowRepository.findByRefAndVersion(taskInstance.getWorkflowRef(), taskInstance.getWorkflowVersion())
                .orElseThrow(() -> new DataNotFoundException("未找到流程定义: " + taskInstance.getWorkflowRef()));
        // 普通任务
        var nodeVersion = this.nodeDefApi.findByType(taskInstance.getDefKey());
        Map<InstanceParameter, Parameter<?>> outputParameters = new HashMap<>();
        if (nodeVersion.getOutputParameters() != null &&
                !nodeVersion.getOutputParameters().isEmpty()) {
            outputParameters = this.handleOutputParameter(
                    resultFile, nodeVersion, workflow.getType().name(), taskInstance
            );
            if (outputParameters.isEmpty()) {
                this.executeFailed(taskInstanceId);
                return;
            }
        }
        outputParameters.putAll(this.createInnerOutputParameters(taskInstance, workflow.getType().name()));
        // 保存任务实例输出参数
        this.instanceParameterRepository.addAll(outputParameters.keySet());
        // 保存参数
        this.parameterRepository.addAll(new ArrayList<>(outputParameters.values()));
        this.taskInstanceRepository.saveSucceeded(taskInstance);
    }

    /**
     * 处理任务执行失败
     *
     * @param taskInstanceId 任务实例ID
     */
    @Transactional
    public void executeFailed(String taskInstanceId) {
        TaskInstance taskInstance = this.taskInstanceRepository.findById(taskInstanceId)
                .orElseThrow(() -> new DataNotFoundException("未找到该任务实例"));
        MDC.put("triggerId", taskInstance.getTriggerId());
        var workflow = this.workflowRepository.findByRefAndVersion(taskInstance.getWorkflowRef(), taskInstance.getWorkflowVersion())
                .orElseThrow(() -> new DataNotFoundException("未找到流程定义: " + taskInstance.getWorkflowRef()));
        taskInstance.executeFailed();
        // 开始结束任务
        if (taskInstance.isVolume()) {
            this.taskInstanceRepository.updateStatus(taskInstance);
            return;
        }
        // 普通任务
        var outputParameters =
                this.createInnerOutputParameters(taskInstance, workflow.getType().name());
        this.parameterRepository.addAll(new ArrayList<>(outputParameters.values()));
        this.instanceParameterRepository.addAll(outputParameters.keySet());
        this.taskInstanceRepository.updateStatus(taskInstance);
    }

    /**
     * 更新任务实例为运行中状态
     *
     * @param taskInstanceId 任务实例ID
     */
    @Transactional
    public void running(String taskInstanceId) {
        TaskInstance taskInstance = this.taskInstanceRepository.findById(taskInstanceId)
                .orElseThrow(() -> new DataNotFoundException("未找到该任务实例"));
        taskInstance.running();
        this.taskInstanceRepository.updateStatus(taskInstance);
    }

    /**
     * 解析JSON结果文件
     *
     * @param resultFile 结果文件内容
     * @return 解析后的参数映射
     */
    private Map<String, Object> parseJson(String resultFile) {
        if (resultFile == null || resultFile.isBlank()) {
            throw new IllegalArgumentException("任务结果文件为空");
        }
        var objectMapper = new ObjectMapper();
        try {
            return objectMapper.readValue(resultFile, new TypeReference<>() {
            });
        } catch (JsonProcessingException e) {
            log.error("Json转换", e);
            throw new IllegalArgumentException("任务结果文件格式错误");
        }
    }

    /**
     * 创建任务实例输入参数集合
     *
     * @param parameterMap    参数映射
     * @param taskInstance    任务实例
     * @param workflowType    流程类型
     * @param nodeParameters  节点参数定义列表
     * @return 实例参数集合
     */
    private Set<InstanceParameter> createInstanceParameters(
            Map<String, Parameter<?>> parameterMap,
            TaskInstance taskInstance,
            String workflowType,
            List<NodeParameter> nodeParameters
    ) {
        var instanceParameters = parameterMap.entrySet().stream()
                .filter(entry ->
                        nodeParameters.stream()
                                .anyMatch(nodeParameter -> nodeParameter.getRef().equals(entry.getKey()))
                )
                .map(entry ->
                        InstanceParameter.Builder.anInstanceParameter()
                                .instanceId(taskInstance.getId())
                                .triggerId(taskInstance.getTriggerId())
                                .defKey(taskInstance.getDefKey())
                                .asyncTaskRef(taskInstance.getAsyncTaskRef())
                                .businessId(taskInstance.getBusinessId())
                                .ref(entry.getKey())
                                .serialNo(taskInstance.getSerialNo())
                                .parameterId(entry.getValue().getId())
                                .required(nodeParameters.stream()
                                        .filter(nodeParameter -> nodeParameter.getRef().equals(entry.getKey()))
                                        .findFirst()
                                        .map(NodeParameter::getRequired)
                                        .orElse(false)
                                )
                                .type(InstanceParameter.Type.INPUT)
                                .workflowType(workflowType)
                                .build()
                ).collect(Collectors.toSet());
        // 合并节点定义的默认参数与DSL中指定的参数
        nodeParameters.forEach(nodeParameter -> {
            // 如果不存在则使用默认参数
            if (!parameterMap.containsKey(nodeParameter.getRef())) {
                var p = InstanceParameter.Builder.anInstanceParameter()
                        .instanceId(taskInstance.getId())
                        .triggerId(taskInstance.getTriggerId())
                        .defKey(taskInstance.getDefKey())
                        .asyncTaskRef(taskInstance.getAsyncTaskRef())
                        .businessId(taskInstance.getBusinessId())
                        .ref(nodeParameter.getRef())
                        .serialNo(taskInstance.getSerialNo())
                        .parameterId(nodeParameter.getParameterId())
                        .type(InstanceParameter.Type.INPUT)
                        .required(nodeParameter.getRequired())
                        .workflowType(workflowType)
                        .build();
                instanceParameters.add(p);
            }
        });
        return instanceParameters;
    }

    /**
     * 创建内置输出参数（执行状态、开始时间、结束时间）
     *
     * @param taskInstance 任务实例
     * @param workflowType 流程类型
     * @return 内置输出参数映射
     */
    private Map<InstanceParameter, Parameter<?>> createInnerOutputParameters(TaskInstance taskInstance, String workflowType) {
        Map<InstanceParameter, Parameter<?>> innerOutputParameters = new HashMap<>();
        var formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        // inner.execution_status
        var executionStatusValue = Parameter.Type.STRING.newParameter(taskInstance.getStatus().name());
        var executionStatusKey = InstanceParameter.Builder.anInstanceParameter()
                .instanceId(taskInstance.getId())
                .triggerId(taskInstance.getTriggerId())
                .defKey(taskInstance.getDefKey())
                .asyncTaskRef(taskInstance.getAsyncTaskRef())
                .businessId(taskInstance.getBusinessId())
                .ref("inner.execution_status")
                .serialNo(taskInstance.getSerialNo())
                .parameterId(executionStatusValue.getId())
                .required(true)
                .type(InstanceParameter.Type.OUTPUT)
                .workflowType(workflowType)
                .build();
        innerOutputParameters.put(executionStatusKey, executionStatusValue);
        // inner.start_time
        var startTimeValue = Parameter.Type.STRING
                .newParameter(formatter.format(taskInstance.getStartTime()));
        var startTimeKey = InstanceParameter.Builder.anInstanceParameter()
                .instanceId(taskInstance.getId())
                .triggerId(taskInstance.getTriggerId())
                .defKey(taskInstance.getDefKey())
                .asyncTaskRef(taskInstance.getAsyncTaskRef())
                .businessId(taskInstance.getBusinessId())
                .ref("inner.start_time")
                .serialNo(taskInstance.getSerialNo())
                .parameterId(startTimeValue.getId())
                .required(true)
                .type(InstanceParameter.Type.OUTPUT)
                .workflowType(workflowType)
                .build();
        innerOutputParameters.put(startTimeKey, startTimeValue);
        // inner.end_time
        var endTimeValue = Parameter.Type.STRING
                .newParameter(formatter.format(taskInstance.getEndTime()));
        var endTimeKey = InstanceParameter.Builder.anInstanceParameter()
                .instanceId(taskInstance.getId())
                .triggerId(taskInstance.getTriggerId())
                .defKey(taskInstance.getDefKey())
                .asyncTaskRef(taskInstance.getAsyncTaskRef())
                .businessId(taskInstance.getBusinessId())
                .ref("inner.end_time")
                .serialNo(taskInstance.getSerialNo())
                .parameterId(endTimeValue.getId())
                .required(true)
                .type(InstanceParameter.Type.OUTPUT)
                .workflowType(workflowType)
                .build();
        innerOutputParameters.put(endTimeKey, endTimeValue);
        return innerOutputParameters;
    }

    /**
     * 处理输出参数
     * <p>
     * 解析结果文件JSON，匹配节点定义的输出参数，创建实例输出参数
     * </p>
     *
     * @param resultFile  结果文件内容
     * @param nodeDef     节点定义
     * @param workflowType 流程类型
     * @param taskInstance 任务实例
     * @return 输出参数映射
     */
    private Map<InstanceParameter, Parameter<?>> handleOutputParameter(
            String resultFile,
            NodeDef nodeDef,
            String workflowType,
            TaskInstance taskInstance
    ) {
        try {
            // 解析Json为Map
            var parameterMap = this.parseJson(resultFile);
            // 创建任务实例输出参数与参数存储参数
            // 查找需赋值的输出参数
            var outputParameters = nodeDef.matchedOutputParameters(parameterMap);
            return outputParameters.stream()
                    .map(nodeParameter -> {
                        var value = parameterMap.get(nodeParameter.getRef());
                        // 创建参数
                        var parameter = Parameter.Type.getTypeByName(nodeParameter.getType()).newParameter(value);
                        // 创建任务实例输出参数
                        var instanceParameter = InstanceParameter.Builder.anInstanceParameter()
                                .instanceId(taskInstance.getId())
                                .serialNo(taskInstance.getSerialNo())
                                .asyncTaskRef(taskInstance.getAsyncTaskRef())
                                .defKey(taskInstance.getDefKey())
                                .businessId(taskInstance.getBusinessId())
                                .triggerId(taskInstance.getTriggerId())
                                .ref(nodeParameter.getRef())
                                .serialNo(taskInstance.getSerialNo())
                                .type(InstanceParameter.Type.OUTPUT)
                                .required(nodeParameter.getRequired())
                                .workflowType(workflowType)
                                .parameterId(parameter.getId())
                                .build();
                        return Map.entry(instanceParameter, parameter);
                    })
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        } catch (RuntimeException e) {
            log.warn("e: ", e);
        }
        return Map.of();
    }
}
