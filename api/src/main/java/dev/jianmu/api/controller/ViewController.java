package dev.jianmu.api.controller;

import com.github.pagehelper.PageInfo;
import dev.jianmu.api.dto.*;
import dev.jianmu.api.mapper.*;
import dev.jianmu.api.vo.*;
import dev.jianmu.application.dsl.DslParser;
import dev.jianmu.application.exception.DataNotFoundException;
import dev.jianmu.application.service.*;
import dev.jianmu.application.service.internal.WorkerInternalApplication;
import dev.jianmu.application.service.internal.WorkflowInternalApplication;
import dev.jianmu.infrastructure.storage.StorageService;
import dev.jianmu.infrastructure.storage.vo.LogVo;
import dev.jianmu.node.definition.aggregate.NodeDefinitionVersion;
import dev.jianmu.secret.aggregate.KVPair;
import dev.jianmu.secret.aggregate.Namespace;
import dev.jianmu.task.aggregate.InstanceParameter;
import dev.jianmu.task.aggregate.Volume;
import dev.jianmu.trigger.event.TriggerEvent;
import dev.jianmu.worker.aggregate.Worker;
import dev.jianmu.workflow.aggregate.definition.Workflow;
import dev.jianmu.workflow.aggregate.parameter.Parameter;
import dev.jianmu.workflow.aggregate.process.ProcessStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import static dev.jianmu.application.service.ProjectGroupApplication.DEFAULT_PROJECT_GROUP_NAME;

/**
 * 视图查询控制器
 * <p>
 * 属于api模块controller包，为前端页面提供各类数据查询接口。
 * 包括项目列表/详情、流程实例、任务实例、节点定义、命名空间、
 * 日志订阅/下载、项目缓存、项目组等全面的只读查询功能。
 * </p>
 *
 * @author Ethan Liu
 */
@RestController
@RequestMapping("view")
@Tag(name = "查询API", description = "查询API")
public class ViewController {
    /** 项目应用服务 */
    private final ProjectApplication projectApplication;
    /** 触发器应用服务 */
    private final TriggerApplication triggerApplication;
    /** 异步任务实例应用服务 */
    private final AsyncTaskInstanceApplication asyncTaskInstanceApplication;
    /** 节点库应用服务 */
    private final HubApplication hubApplication;
    /** 密钥应用服务 */
    private final SecretApplication secretApplication;
    /** 流程实例应用服务 */
    private final WorkflowInstanceApplication instanceApplication;
    /** 任务实例应用服务 */
    private final TaskInstanceApplication taskInstanceApplication;
    /** 参数应用服务 */
    private final ParameterApplication parameterApplication;
    /** 存储服务，用于日志读写 */
    private final StorageService storageService;
    /** 项目组应用服务 */
    private final ProjectGroupApplication projectGroupApplication;
    /** 缓存应用服务 */
    private final CacheApplication cacheApplication;
    /** 流程定义内部应用服务 */
    private final WorkflowInternalApplication workflowInternalApplication;

    public ViewController(
            ProjectApplication projectApplication,
            TriggerApplication triggerApplication,
            AsyncTaskInstanceApplication asyncTaskInstanceApplication,
            HubApplication hubApplication,
            SecretApplication secretApplication,
            WorkflowInstanceApplication instanceApplication,
            TaskInstanceApplication taskInstanceApplication,
            ParameterApplication parameterApplication,
            StorageService storageService,
            ProjectGroupApplication projectGroupApplication,
            CacheApplication cacheApplication,
            WorkflowInternalApplication workflowInternalApplication
    ) {
        this.projectApplication = projectApplication;
        this.triggerApplication = triggerApplication;
        this.asyncTaskInstanceApplication = asyncTaskInstanceApplication;
        this.hubApplication = hubApplication;
        this.secretApplication = secretApplication;
        this.instanceApplication = instanceApplication;
        this.taskInstanceApplication = taskInstanceApplication;
        this.parameterApplication = parameterApplication;
        this.storageService = storageService;
        this.projectGroupApplication = projectGroupApplication;
        this.cacheApplication = cacheApplication;
        this.workflowInternalApplication = workflowInternalApplication;
    }

    /**
     * 获取参数类型枚举列表
     *
     * @return 参数类型数组
     */
    @GetMapping("/parameters/types")
    @Operation(summary = "参数类型获取接口", description = "参数类型获取接口")
    public Parameter.Type[] getTypes() {
        return Parameter.Type.values();
    }

    /**
     * 获取项目的WebHook URL
     *
     * @param projectId 项目ID
     * @return Webhook视图对象
     */
    @GetMapping("/trigger/webhook/{projectId}")
    @ResponseBody
    @Operation(summary = "获取WebHook Url", description = "获取WebHook Url")
    public WebhookVo getWebhookUrl(@PathVariable String projectId) {
        var webhook = this.triggerApplication.getWebhookUrl(projectId);
        return WebhookVo.builder().webhook(webhook).build();
    }

    /**
     * 查询触发事件详情
     *
     * @param triggerId 触发器ID
     * @return 触发事件对象
     */
    @GetMapping("/trigger_events/{triggerId}")
    @Operation(summary = "查询触发事件", description = "查询触发事件")
    public TriggerEvent findTriggerEvent(@PathVariable String triggerId) {
        return this.triggerApplication.findTriggerEvent(triggerId);
    }

    /**
     * 查询所有密钥命名空间列表
     *
     * @return 命名空间列表视图对象
     */
    @GetMapping("/namespaces")
    @Operation(summary = "查询命名空间列表", description = "查询命名空间列表")
    public NameSpacesVo findAllNamespace() {
        var type = this.secretApplication.getCredentialManagerType();
        var list = this.secretApplication.findAll();
        return NameSpacesVo.builder()
                .credentialManagerType(type)
                .list(list)
                .build();
    }

    /**
     * 根据名称查询命名空间详情
     *
     * @param name 命名空间名称
     * @return 命名空间对象
     */
    @GetMapping("/namespaces/{name}")
    @Operation(summary = "查询命名空间详情", description = "查询命名空间详情")
    public Namespace findByName(@PathVariable String name) {
        return this.secretApplication.findByName(name).orElseThrow(() -> new DataNotFoundException("未找到该命名空间"));
    }

    /**
     * 查询指定命名空间下的键名列表
     *
     * @param name 命名空间名称
     * @return 键名列表
     */
    @GetMapping("/namespaces/{name}/keys")
    @Operation(summary = "查询键值对列表", description = "查询键值对列表")
    public List<String> findAll(@PathVariable String name) {
        var kvs = this.secretApplication.findAllByNamespaceName(name);
        return kvs.stream().map(KVPair::getKey).collect(Collectors.toList());
    }

    /**
     * 分页查询节点定义列表
     *
     * @param dto 节点定义查询参数DTO
     * @return 节点定义分页信息
     */
    @GetMapping("/nodes")
    @Operation(summary = "分页查询节点定义列表", description = "分页查询节点定义列表")
    public PageInfo<NodeDefVo> findNodeAll(NodeDefViewingDto dto) {
        var page = this.hubApplication.findPage(
                dto.getPageNum(),
                dto.getPageSize(),
                dto.getType(),
                dto.getName()
        );
        var nodes = page.getList();
        List<NodeDefVo> nodeDefVos = nodes.stream().map(nodeDefinition -> {
            var versions = this.hubApplication.findByOwnerRefAndRef(nodeDefinition.getOwnerRef(), nodeDefinition.getRef()).stream()
                    .map(NodeDefinitionVersion::getVersion).collect(Collectors.toList());
            return NodeDefVo.builder()
                    .icon(nodeDefinition.getIcon())
                    .name(nodeDefinition.getName())
                    .ownerName(nodeDefinition.getOwnerName())
                    .ownerType(nodeDefinition.getOwnerType())
                    .ownerRef(nodeDefinition.getOwnerRef())
                    .creatorName(nodeDefinition.getCreatorName())
                    .creatorRef(nodeDefinition.getCreatorRef())
                    .type(nodeDefinition.getType())
                    .description(nodeDefinition.getDescription())
                    .ref(nodeDefinition.getRef())
                    .sourceLink(nodeDefinition.getSourceLink())
                    .documentLink(nodeDefinition.getDocumentLink())
                    .versions(versions)
                    .deprecated(nodeDefinition.getDeprecated())
                    .build();
        }).collect(Collectors.toList());
        PageInfo<NodeDefVo> newPage = PageUtils.pageInfo2PageInfoVo(page);
        newPage.setList(nodeDefVos);
        return newPage;
    }

    /**
     * 根据所有者引用和节点引用获取节点定义
     *
     * @param ownerRef 节点所有者引用
     * @param ref      节点引用
     * @return 节点定义视图对象
     */
    @GetMapping("nodes/{ownerRef}/{ref}")
    @Operation(summary = "获取节点定义", description = "获取节点定义")
    public NodeDefVo findNode(@PathVariable String ownerRef, @PathVariable String ref) {
        return this.hubApplication.findById(ownerRef + "/" + ref).map(nodeDefinition -> {
            var versions = this.hubApplication.findByOwnerRefAndRef(nodeDefinition.getOwnerRef(), nodeDefinition.getRef()).stream()
                    .map(NodeDefinitionVersion::getVersion).collect(Collectors.toList());
            return NodeDefVo.builder()
                    .icon(nodeDefinition.getIcon())
                    .name(nodeDefinition.getName())
                    .ownerName(nodeDefinition.getOwnerName())
                    .ownerType(nodeDefinition.getOwnerType())
                    .ownerRef(nodeDefinition.getOwnerRef())
                    .creatorName(nodeDefinition.getCreatorName())
                    .creatorRef(nodeDefinition.getCreatorRef())
                    .type(nodeDefinition.getType())
                    .description(nodeDefinition.getDescription())
                    .ref(nodeDefinition.getRef())
                    .sourceLink(nodeDefinition.getSourceLink())
                    .documentLink(nodeDefinition.getDocumentLink())
                    .versions(versions)
                    .deprecated(nodeDefinition.getDeprecated())
                    .build();
        }).orElseThrow(() -> new DataNotFoundException("未找到该节点"));
    }

    /**
     * 获取节点定义的版本列表
     *
     * @param ownerRef 节点所有者引用
     * @param ref      节点引用
     * @return 节点定义版本列表视图对象
     */
    @GetMapping("nodes/{ownerRef}/{ref}/versions")
    @Operation(summary = "获取节点定义版本列表", description = "获取节点定义版本列表")
    public NodeDefVersionListVo findNodeVersions(@PathVariable String ownerRef, @PathVariable String ref) {
        return NodeDefVersionListVo.builder()
                .versions(this.hubApplication.findByOwnerRefAndRef(ownerRef, ref).stream()
                        .map(NodeDefinitionVersion::getVersion)
                        .collect(Collectors.toList()))
                .build();
    }

    /**
     * 获取指定版本的节点定义
     *
     * @param ownerRef 节点所有者引用
     * @param ref      节点引用
     * @param version  版本号
     * @return 节点定义版本视图对象
     */
    @GetMapping("nodes/{ownerRef}/{ref}/versions/{version}")
    @Operation(summary = "获取节点定义版本", description = "获取节点定义版本")
    public NodeDefVersionVo findNodeVersions(@PathVariable String ownerRef, @PathVariable String ref, @PathVariable String version) {
        return this.hubApplication.findByOwnerRefAndRefAndVersion(ownerRef, ref, version)
                .map(nodeDefinitionVersion -> NodeDefVersionVo.builder()
                        .ownerRef(nodeDefinitionVersion.getOwnerRef())
                        .ref((nodeDefinitionVersion.getRef()))
                        .creatorName(nodeDefinitionVersion.getCreatorName())
                        .creatorRef(nodeDefinitionVersion.getCreatorRef())
                        .version(nodeDefinitionVersion.getVersion())
                        .description(nodeDefinitionVersion.getDescription())
                        .inputParameters(nodeDefinitionVersion.getInputParameters())
                        .outputParameters(nodeDefinitionVersion.getOutputParameters())
                        .resultFile(nodeDefinitionVersion.getResultFile())
                        .spec(nodeDefinitionVersion.getSpec())
                        .build())
                .orElseThrow(() -> new DataNotFoundException("未找到节点定义版本: " + ownerRef + "/" + ref + ":" + version));
    }

    /**
     * 查询所有项目列表（含最新运行状态）
     *
     * @return 项目视图对象列表
     */
    @GetMapping("/projects")
    @Operation(summary = "查询项目列表", description = "查询项目列表")
    public List<ProjectVo> findAll() {
        var projects = this.projectApplication.findAll();
        return projects.stream().map(project -> this.instanceApplication
                .findByRefAndSerialNoMax(project.getWorkflowRef())
                .map(workflowInstance -> {
                    var projectVo = ProjectMapper.INSTANCE.toProjectVo(project);
                    projectVo.setLatestTime(workflowInstance.getEndTime());
                    projectVo.setSuspendedTime(workflowInstance.getSuspendedTime());
                    projectVo.setNextTime(this.triggerApplication.getNextFireTime(project.getId()));
                    if (workflowInstance.getStatus().equals(ProcessStatus.TERMINATED)) {
                        projectVo.setStatus("FAILED");
                    }
                    if (workflowInstance.getStatus() == ProcessStatus.SUSPENDED) {
                        projectVo.setStatus("SUSPENDED");
                    }
                    if (workflowInstance.getStatus().equals(ProcessStatus.FINISHED)) {
                        projectVo.setStatus("SUCCEEDED");
                    }
                    if (workflowInstance.getStatus().equals(ProcessStatus.RUNNING)) {
                        projectVo.setStartTime(workflowInstance.getStartTime());
                        projectVo.setStatus("RUNNING");
                    }
                    return projectVo;
                })
                .orElseGet(() -> {
                    var projectVo = ProjectMapper.INSTANCE.toProjectVo(project);
                    projectVo.setNextTime(this.triggerApplication.getNextFireTime(project.getId()));
                    return projectVo;
                })).collect(Collectors.toList());
    }

    /**
     * 获取项目详情
     *
     * @param projectId 项目ID
     * @return 项目详情视图对象
     */
    @GetMapping("/projects/{projectId}")
    @Operation(summary = "获取项目详情", description = "获取项目详情")
    public ProjectDetailVo getProject(@PathVariable String projectId) {
        var project = this.projectApplication.findById(projectId).orElseThrow(() -> new DataNotFoundException("未找到该项目"));
        var projectVo = ProjectMapper.INSTANCE.toProjectDetailVo(project);
        var projectLinkGroup = this.projectGroupApplication.findLinkByProjectId(projectId)
                .orElseThrow(() -> new DataNotFoundException("未找到该项目关联项目组"));
        projectVo.setProjectGroupId(projectLinkGroup.getProjectGroupId());
        projectVo.setProjectGroupName(this.projectGroupApplication.findById(projectLinkGroup.getProjectGroupId()).getName());
        return projectVo;
    }

    /**
     * 跳转至Git仓库页面
     *
     * @param gitRepoId Git仓库ID
     * @param response  HTTP响应对象
     * @throws IOException 重定向异常
     */
    @GetMapping("/repo/{gitRepoId}")
    public void gotoRepo(@PathVariable String gitRepoId, HttpServletResponse response) throws IOException {
        var repo = this.projectApplication.findGitRepoById(gitRepoId);
        response.sendRedirect(repo.getUri());
    }

    /**
     * 根据流程引用查询流程实例列表
     *
     * @param workflowRef 流程定义引用
     * @return 流程实例视图对象列表
     */
    @GetMapping("/workflow_instances/{workflowRef}")
    @Operation(summary = "根据workflowRef查询流程实例列表", description = "根据workflowRef查询流程实例列表")
    public List<WorkflowInstanceVo> findByWorkflowRef(@PathVariable String workflowRef) {
        var instances = this.instanceApplication.findByWorkflowRef(workflowRef);
        return WorkflowInstanceMapper.INSTANCE.toWorkflowInstanceVoList(instances);
    }

    /**
     * 根据流程引用分页查询流程实例列表
     *
     * @param workflowRef 流程定义引用
     * @param pageDto     分页参数DTO
     * @return 流程实例分页信息
     */
    @GetMapping("/workflow_instances/pages/{workflowRef}")
    @Operation(summary = "根据workflowRef分页查询流程实例列表", description = "根据workflowRef分页查询流程实例列表")
    public PageInfo<WorkflowInstanceVo> findPageByWorkflowRef(@PathVariable String workflowRef, PageDto pageDto) {
        var pages = this.instanceApplication.findPageByWorkflowRef(pageDto.getPageNum(), pageDto.getPageSize(), workflowRef);
        var workflowInstanceVos = pages.getList().stream()
                .map(WorkflowInstanceMapper.INSTANCE::toWorkflowInstanceVo)
                .collect(Collectors.toList());
        PageInfo<WorkflowInstanceVo> pageInfo = PageUtils.pageInfo2PageInfoVo(pages);
        pageInfo.setList(workflowInstanceVos);
        return pageInfo;
    }

    /**
     * 根据触发器ID查询流程实例
     *
     * @param triggerId 触发器ID
     * @return 流程实例视图对象
     */
    @GetMapping("/workflow_instance/{triggerId}")
    @Operation(summary = "根据triggerId查询流程实例", description = "根据triggerId查询流程实例")
    public WorkflowInstanceVo findByTriggerId(@PathVariable String triggerId) {
        var instance = this.instanceApplication.findByTriggerId(triggerId)
                .orElseThrow(() -> new RuntimeException("未找到流程实例"));
        return WorkflowInstanceMapper.INSTANCE.toWorkflowInstanceVo(instance);
    }

    /**
     * 根据引用和版本获取流程定义
     *
     * @param ref     流程定义引用
     * @param version 版本号
     * @return 流程定义视图对象
     */
    @GetMapping("/workflow/{ref}/{version}")
    @Operation(summary = "获取流程定义", description = "获取流程定义")
    public WorkflowVo findByRefAndVersion(@PathVariable String ref, @PathVariable String version) {
        var workflow = this.projectApplication.findByRefAndVersion(ref, version);
        return WorkflowMapper.INSTANCE.toWorkflowVo(workflow);
    }

    /**
     * 根据触发器ID查询异步任务实例列表
     *
     * @param triggerId 触发器ID
     * @return 异步任务实例视图对象列表
     */
    @GetMapping("/async_task_instances/{triggerId}")
    @Operation(summary = "异步任务实例列表接口", description = "异步任务实例列表接口")
    public List<AsyncTaskInstanceVo> findAsyncTasksByTriggerId(@PathVariable String triggerId) {
        var asyncTaskInstances = this.asyncTaskInstanceApplication.findByTriggerId(triggerId);
        if (asyncTaskInstances.isEmpty()) {
            return List.of();
        }
        var asyncTaskInstance = asyncTaskInstances.get(0);
        var workflow = this.workflowInternalApplication.findByRefAndVersion(asyncTaskInstance.getWorkflowRef(), asyncTaskInstance.getWorkflowVersion())
                .orElseThrow(() -> new DataNotFoundException("未找到流程：" + asyncTaskInstance.getWorkflowRef() + asyncTaskInstance.getWorkflowVersion()));
        return asyncTaskInstances.stream()
                .map(instance -> {
                    var instanceVo = AsyncTaskInstanceMapper.INSTANCE.toAsyncTaskInstanceVo(instance);
                    instanceVo.setTaskCaches(workflow.findNode(instance.getAsyncTaskRef()).getTaskCaches());
                    return instanceVo;
                })
                .collect(Collectors.toList());
    }

    /**
     * 根据异步任务实例业务ID查询任务实例列表
     *
     * @param businessId 异步任务实例业务ID
     * @return 任务实例视图对象列表
     */
    @GetMapping("/v2/task_instances/{businessId}")
    @Operation(summary = "任务实例列表接口", description = "根据异步任务实例ID查询")
    public List<TaskInstanceVo> findByBusinessId(@PathVariable String businessId) {
        var taskInstances = this.taskInstanceApplication.findByBusinessId(businessId);
        if (taskInstances.isEmpty()) {
            return List.of();
        }
        var taskInstance = taskInstances.get(0);
        var workflow = this.workflowInternalApplication.findByRefAndVersion(taskInstance.getWorkflowRef(), taskInstance.getWorkflowVersion())
                .orElseThrow(() -> new DataNotFoundException("未找到流程：" + taskInstance.getWorkflowRef() + taskInstance.getWorkflowVersion()));
        return taskInstances.stream()
                .map(instance -> {
                    var taskInstanceVo = TaskInstanceMapper.INSTANCE.toTaskInstanceVo(instance);
                    taskInstanceVo.setTaskCaches(workflow.findNode(instance.getAsyncTaskRef()).getTaskCaches());
                    return taskInstanceVo;
                })
                .collect(Collectors.toList());
    }

    /**
     * 根据实例ID查询任务实例详情
     *
     * @param instanceId 任务实例ID
     * @return 任务实例视图对象
     */
    @GetMapping("/task_instance/{instanceId}")
    @Operation(summary = "任务实例详情接口", description = "任务实例详情接口")
    public TaskInstanceVo findById(@PathVariable String instanceId) {
        var taskInstance = this.taskInstanceApplication.findById(instanceId)
                .orElseThrow(() -> new DataNotFoundException("未找到该任务实例"));
        return TaskInstanceMapper.INSTANCE.toTaskInstanceVo(taskInstance);
    }

    /**
     * 查询任务实例的参数列表
     *
     * @param instanceId 任务实例ID
     * @return 实例参数视图对象列表
     */
    @GetMapping("/task_instance/{instanceId}/parameters")
    @Operation(summary = "查询任务实例参数接口", description = "查询任务实例参数接口")
    public List<InstanceParameterVo> findParameters(@PathVariable String instanceId) {
        var instanceParameters = this.taskInstanceApplication.findParameters(instanceId);
        var ids = instanceParameters.stream().map(InstanceParameter::getParameterId).collect(Collectors.toSet());
        var parameters = this.parameterApplication.findParameters(ids);
        return parameters.stream()
                .filter(parameter -> !(parameter.getType() == Parameter.Type.SECRET && ((String) parameter.getValue()).isBlank()))
                .map(parameter -> {
                    var instanceParameterVo = new InstanceParameterVo();
                    instanceParameters.forEach(instanceParameter -> {
                        if (instanceParameter.getParameterId().equals(parameter.getId())) {
                            instanceParameterVo.setRef(instanceParameter.getRef());
                            instanceParameterVo.setType(instanceParameter.getType().toString());
                            instanceParameterVo.setValueType(parameter.getType().toString());
                            instanceParameterVo.setRequired(instanceParameter.getRequired());
                            if (parameter.getType() == Parameter.Type.SECRET) {
                                instanceParameterVo.setValue("**********");
                            } else {
                                instanceParameterVo.setValue(parameter.getStringValue());
                            }
                        }
                    });
                    return instanceParameterVo;
                }).collect(Collectors.toList());
    }

    /**
     * 获取任务日志文件（已废弃，支持Range分段获取）
     *
     * @param logId 日志ID
     * @return 文件系统资源响应
     */
    @GetMapping("/logs/{logId}")
    @Operation(summary = "日志获取接口", description = "日志获取接口,可以使用Range方式分段获取", deprecated = true)
    public ResponseEntity<FileSystemResource> getLog(@PathVariable String logId) {
        var fileSystemResource = new FileSystemResource(this.storageService.logFile(logId));
        if (fileSystemResource.exists()) {
            return ResponseEntity
                    .ok()
                    .contentType(MediaType.TEXT_PLAIN)
                    .body(fileSystemResource);
        } else {
            return ResponseEntity
                    .ok()
                    .contentType(MediaType.TEXT_PLAIN)
                    .build();
        }
    }

    /**
     * 通过SSE方式订阅任务日志
     *
     * @param logId 日志ID
     * @param dto   日志订阅参数DTO
     * @return SSE发射器
     */
    @GetMapping(path = "/logs/task/subscribe/{logId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "任务日志订阅接口", description = "任务日志订阅接口,可以使用SSE方式订阅最新日志")
    public SseEmitter streamSseTaskLog(@PathVariable String logId, @Valid LogSubscribingDto dto) {
        return this.storageService.readLog(logId, dto.getSize(), true);
    }

    /**
     * 通过SSE方式订阅流程日志
     *
     * @param logId 日志ID
     * @param dto   日志订阅参数DTO
     * @return SSE发射器
     */
    @GetMapping(path = "/logs/workflow/subscribe/{logId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "流程日志订阅接口", description = "流程日志订阅接口,可以使用SSE方式订阅最新日志")
    public SseEmitter streamSseWorkflowLog(@PathVariable String logId, @Valid LogSubscribingDto dto) {
        return this.storageService.readLog(logId, dto.getSize(), false);
    }

    /**
     * 随机获取任务日志
     *
     * @param logId 日志ID
     * @param dto   日志随机获取参数DTO
     * @return 日志视图对象列表
     */
    @GetMapping(path = "/logs/task/random/{logId}")
    @Operation(summary = "任务日志随机获取接口", description = "任务日志随机获取接口")
    public List<LogVo> loadMoreTaskLog(@PathVariable String logId, @Valid LogRandomSubscribingDto dto) {
        return this.storageService.randomReadLog(logId, dto.getLine(), dto.getSize(), true);
    }

    /**
     * 随机获取流程日志
     *
     * @param logId 日志ID
     * @param dto   日志随机获取参数DTO
     * @return 日志视图对象列表
     */
    @GetMapping(path = "/logs/workflow/random/{logId}")
    @Operation(summary = "流程日志随机获取接口", description = "流程日志随机获取接口")
    public List<LogVo> loadMoreWorkflowLog(@PathVariable String logId, @Valid LogRandomSubscribingDto dto) {
        return this.storageService.randomReadLog(logId, dto.getLine(), dto.getSize(), false);
    }

    /**
     * 下载任务日志文件
     *
     * @param response HTTP响应对象
     * @param logId    日志ID
     */
    @GetMapping(path = "/logs/task/download/{logId}")
    @Operation(summary = "任务日志下载接口", description = "任务日志下载接口")
    public void downloadTaskFile(HttpServletResponse response, @PathVariable("logId") String logId) {
        var file = this.storageService.logFile(logId);
        try (var bis = new BufferedInputStream(new FileInputStream(file));
             var os = response.getOutputStream()
        ) {
            byte[] bytes = new byte[1024];
            int len;
            while ((len = bis.read(bytes)) != -1) {
                os.write(bytes, 0, len);
            }
        } catch (IOException ignored) {
        }
    }

    /**
     * 下载流程日志文件
     *
     * @param response HTTP响应对象
     * @param logId    日志ID
     */
    @GetMapping(path = "/logs/workflow/download/{logId}")
    @Operation(summary = "流程日志下载接口", description = "流程日志下载接口")
    public void downloadWorkflowFile(HttpServletResponse response, @PathVariable("logId") String logId) {
        var file = this.storageService.workflowLogFile(logId);
        try (var bis = new BufferedInputStream(new FileInputStream(file));
             var os = response.getOutputStream()
        ) {
            byte[] bytes = new byte[1024];
            int len;
            while ((len = bis.read(bytes)) != -1) {
                os.write(bytes, 0, len);
            }
        } catch (IOException ignored) {
        }
    }

    /**
     * 获取流程日志文件（已废弃，支持Range分段获取）
     *
     * @param logId 日志ID
     * @return 文件系统资源响应
     */
    @GetMapping("/logs/workflow/{logId}")
    @Operation(summary = "流程日志获取接口", description = "流程日志获取接口,可以使用Range方式分段获取", deprecated = true)
    public ResponseEntity<FileSystemResource> getWorkflowLog(@PathVariable String logId) {
        var fileSystemResource = new FileSystemResource(this.storageService.workflowLogFile(logId));
        if (fileSystemResource.exists()) {
            return ResponseEntity
                    .ok()
                    .contentType(MediaType.TEXT_PLAIN)
                    .body(fileSystemResource);
        } else {
            return ResponseEntity
                    .ok()
                    .contentType(MediaType.TEXT_PLAIN)
                    .build();
        }
    }

    /**
     * 分页查询项目列表（V2版本，含运行状态和缓存信息）
     *
     * @param dto 项目查询参数DTO
     * @return 项目视图对象分页信息
     */
    @GetMapping("/v2/projects")
    @Operation(summary = "查询项目列表", description = "查询项目列表")
    public PageInfo<ProjectVo> findProjectPage(@Valid ProjectViewingDto dto) {
        var projects = this.projectApplication.findPageByGroupId(dto.getPageNum(), dto.getPageSize(), dto.getProjectGroupId(), dto.getName(), dto.getSortTypeName());
        var refVersions = projects.getList().stream()
                .map(t -> t.getWorkflowRef() + t.getWorkflowVersion())
                .collect(Collectors.toList());
        var workflows = this.workflowInternalApplication.findByRefVersions(refVersions);
        var projectVos = projects.getList().stream().map(project -> {
            var projectVo = ProjectVoMapper.INSTANCE.toProjectVo(project);
            projectVo.setNextTime(this.triggerApplication.getNextFireTime(project.getId()));
            projectVo.setCaches(workflows.stream()
                    .filter(workflow -> workflow.getRef().equals(projectVo.getWorkflowRef()))
                    .findFirst()
                    .map(Workflow::getCaches)
                    .orElse(null)
            );
            if (project.getStatus() == null) {
                return projectVo;
            }
            if (project.getStatus().equals(ProcessStatus.TERMINATED.name())) {
                projectVo.setStatus("FAILED");
            }
            if (project.getStatus().equals(ProcessStatus.FINISHED.name())) {
                projectVo.setStatus("SUCCEEDED");
            }
            if (project.getStatus().equals(ProcessStatus.SUSPENDED.name())) {
                projectVo.setSuspendedTime(project.getSuspendedTime());
                projectVo.setStatus("SUSPENDED");
            }
            if (project.getStatus().equals(ProcessStatus.RUNNING.name())) {
                projectVo.setStartTime(project.getStartTime());
                projectVo.setStatus("RUNNING");
            }
            return projectVo;
        }).collect(Collectors.toList());
        PageInfo<ProjectVo> pageInfo = PageUtils.pageInfo2PageInfoVo(projects);
        pageInfo.setList(projectVos);
        return pageInfo;
    }

    /**
     * 获取项目缓存列表
     *
     * @param workflowRef 流程定义引用
     * @return 项目缓存视图对象列表
     */
    @PostMapping("/caches/{workflowRef}")
    @Operation(summary = "获取项目缓存", description = "获取项目缓存")
    public List<ProjectCacheVo> getProjectCache(@PathVariable String workflowRef) {
        var volumes = this.cacheApplication.findByWorkflowRefAndScope(workflowRef, Volume.Scope.PROJECT);
        var workflow = this.projectApplication.findLastWorkflowByRef(workflowRef);
        if (workflow.getCaches() == null) {
            return List.of();
        }
        var parse = DslParser.parse(workflow.getDslText());
        return workflow.getCaches().stream()
                .map(cache -> {
                    var volume = volumes.stream()
                            .filter(t -> t.getName().equals(cache))
                            .findFirst()
                            .orElse(Volume.Builder.aVolume().build());
                    var name = volume.getName();
                    return ProjectCacheVo.builder()
                            .id(volume.getId())
                            .name(name)
                            .available(volume.isAvailable())
                            .workerId(volume.getWorkerId())
                            .nodeCaches(parse.getDslNodes().stream()
                                    .filter(node -> node.getCache() != null && node.getCache().containsKey(name))
                                    .map(node -> ProjectCacheVo.ProjectNodeCacheVo.builder()
                                            .name(node.getAlias())
                                            .metadata(workflow.findNode(node.getName()).getMetadata())
                                            .path(node.getCache().get(name))
                                            .build()
                                    ).collect(Collectors.toList())
                            )
                            .build();
                }).collect(Collectors.toList());
    }

    /**
     * 获取异步任务实例的缓存列表
     *
     * @param asyncTaskId 异步任务实例ID
     * @return 节点缓存视图对象列表
     */
    @PostMapping("/caches/async_task_instances/{asyncTaskId}")
    @Operation(summary = "获取任务缓存", description = "获取任务缓存")
    public List<NodeCacheVo> getAsyncTaskCache(@PathVariable String asyncTaskId) {
        var asyncTaskInstance = this.asyncTaskInstanceApplication.findById(asyncTaskId)
                .orElseThrow(() -> new DataNotFoundException("未找到异步任务实例：" + asyncTaskId));
        var workflow = this.workflowInternalApplication.findByRefAndVersion(asyncTaskInstance.getWorkflowRef(), asyncTaskInstance.getWorkflowVersion())
                .orElseThrow(() -> new DataNotFoundException("未找到workflow: " + asyncTaskInstance.getWorkflowRef() + asyncTaskInstance.getWorkflowVersion()));
        var node = workflow.findNode(asyncTaskInstance.getAsyncTaskRef());
        if (node.getTaskCaches() == null) {
            return List.of();
        }
        var volumes = this.cacheApplication.findByWorkflowRefAndScope(asyncTaskInstance.getWorkflowRef(), Volume.Scope.PROJECT);
        return node.getTaskCaches().stream()
                .map(cache -> NodeCacheVo.builder()
                        .name(cache.getSource())
                        .path(cache.getTarget())
                        .available(volumes.stream()
                                .filter(volume -> cache.getSource().equals(volume.getName()))
                                .findFirst()
                                .map(Volume::isAvailable)
                                .orElse(false))
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * 根据ID列表查询项目列表
     *
     * @param dto 项目ID查询参数DTO
     * @return 项目视图对象列表
     */
    @GetMapping("/v2/projects/ids")
    @Operation(summary = "通过id查询项目列表", description = "通过id查询项目列表")
    public List<ProjectVo> findProjectByIds(@Valid ProjectViewingIdsDto dto) {
        var projects = this.projectApplication.findByIds(dto.getIds());
        return projects.stream().map(project -> {
            var projectVo = ProjectVoMapper.INSTANCE.toProjectVo(project);
            projectVo.setNextTime(this.triggerApplication.getNextFireTime(project.getId()));
            if (project.getStatus() == null) {
                return projectVo;
            }
            if (project.getStatus().equals(ProcessStatus.TERMINATED.name())) {
                projectVo.setStatus("FAILED");
            }
            if (project.getStatus().equals(ProcessStatus.FINISHED.name())) {
                projectVo.setStatus("SUCCEEDED");
            }
            if (project.getStatus().equals(ProcessStatus.SUSPENDED.name())) {
                projectVo.setSuspendedTime(project.getSuspendedTime());
                projectVo.setStatus("SUSPENDED");
            }
            if (project.getStatus().equals(ProcessStatus.RUNNING.name())) {
                projectVo.setStartTime(project.getStartTime());
                projectVo.setStatus("RUNNING");
            }
            return projectVo;
        }).collect(Collectors.toList());
    }

    /**
     * 查询所有项目组列表
     *
     * @return 项目组视图对象列表
     */
    @GetMapping("/projects/groups")
    @Operation(summary = "查询项目组列表", description = "查询项目组列表")
    public List<ProjectGroupVo> findProjectGroupPage() {
        var projectGroups = this.projectGroupApplication.findAll();
        return projectGroups.stream()
                .map(projectGroup -> ProjectGroupVo.builder()
                        .id(projectGroup.getId())
                        .name(projectGroup.getName())
                        .description(projectGroup.getDescription())
                        .sort(projectGroup.getSort())
                        .isShow(projectGroup.getIsShow())
                        .projectCount(projectGroup.getProjectCount())
                        .createdTime(projectGroup.getCreatedTime())
                        .lastModifiedTime(projectGroup.getLastModifiedTime())
                        .isDefaultGroup(DEFAULT_PROJECT_GROUP_NAME.equals(projectGroup.getName()))
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * 查询项目组详情
     *
     * @param projectGroupId 项目组ID
     * @return 项目组视图对象
     */
    @GetMapping("/projects/groups/{projectGroupId}")
    @Operation(summary = "查询项目组详情", description = "查询项目组详情")
    public ProjectGroupVo findProjectDetail(@PathVariable String projectGroupId) {
        var projectGroup = this.projectGroupApplication.findById(projectGroupId);
        return ProjectGroupVo.builder()
                .id(projectGroup.getId())
                .name(projectGroup.getName())
                .description(projectGroup.getDescription())
                .sort(projectGroup.getSort())
                .isShow(projectGroup.getIsShow())
                .projectCount(projectGroup.getProjectCount())
                .createdTime(projectGroup.getCreatedTime())
                .lastModifiedTime(projectGroup.getLastModifiedTime())
                .isDefaultGroup(DEFAULT_PROJECT_GROUP_NAME.equals(projectGroup.getName()))
                .build();
    }
}
