package dev.jianmu.api.controller;

import dev.jianmu.api.dto.*;
import dev.jianmu.api.vo.Auth;
import dev.jianmu.api.vo.VolumeVo;
import dev.jianmu.api.vo.WorkerTaskVo;
import dev.jianmu.application.query.NodeDefApi;
import dev.jianmu.application.service.TaskInstanceApplication;
import dev.jianmu.application.service.internal.WorkerInternalApplication;
import dev.jianmu.infrastructure.GlobalProperties;
import dev.jianmu.infrastructure.storage.StorageService;
import dev.jianmu.infrastructure.worker.DeferredResultService;
import dev.jianmu.infrastructure.worker.unit.Unit;
import dev.jianmu.task.aggregate.InstanceStatus;
import dev.jianmu.worker.aggregate.Worker;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.dao.DeadlockLoserDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.async.DeferredResult;

import java.io.IOException;

/**
 * Worker API控制器
 * <p>
 * 属于api模块controller包，为Worker节点提供任务拉取、状态更新、日志写入等核心API接口。
 * Worker节点通过此控制器与Server端进行通信，完成任务的分发与执行反馈。
 * </p>
 *
 * @author Ethan Liu
 */
@RestController
@RequestMapping("workers")
@Tag(name = "Worker API", description = "为Worker提供的API")
public class WorkerApi {
    /** Worker内部应用服务 */
    private final WorkerInternalApplication workerApplication;
    /** 延迟结果服务，用于管理Worker长轮询的DeferredResult */
    private final DeferredResultService deferredResultService;
    /** 节点定义查询API */
    private final NodeDefApi nodeDefApi;
    /** 存储服务，用于日志读写 */
    private final StorageService storageService;
    /** 任务实例应用服务 */
    private final TaskInstanceApplication taskInstanceApplication;
    /** 全局配置属性 */
    private final GlobalProperties globalProperties;

    public WorkerApi(WorkerInternalApplication workerApplication,
                     DeferredResultService deferredResultService,
                     NodeDefApi nodeDefApi,
                     StorageService storageService,
                     TaskInstanceApplication taskInstanceApplication,
                     GlobalProperties globalProperties
    ) {
        this.workerApplication = workerApplication;
        this.deferredResultService = deferredResultService;
        this.nodeDefApi = nodeDefApi;
        this.storageService = storageService;
        this.taskInstanceApplication = taskInstanceApplication;
        this.globalProperties = globalProperties;
    }

    /**
     * Worker注册接口
     *
     * @param workerId Worker唯一标识
     * @param dto      Worker注册信息DTO
     */
    @PutMapping("{workerId}/join")
    @Operation(summary = "Worker注册接口", description = "Worker注册接口")
    @Parameters({
            @Parameter(name = "X-Jianmu-Token", in = ParameterIn.HEADER, description = "认证token")
    })
    public void join(@PathVariable("workerId") String workerId, @RequestBody @Valid WorkerJoiningDto dto) {
        var worker = Worker.Builder.aWorker()
                .id(workerId)
                .name(dto.getName())
                .type(dto.getType())
                .tags(dto.getTag())
                .os(dto.getOs())
                .arch(dto.getArch())
                .capacity(dto.getCapacity())
                .build();
        this.workerApplication.join(worker);
    }

    /**
     * 通知Worker已上线
     *
     * @param workerId Worker唯一标识
     */
    @PatchMapping("{workerId}/online")
    @Operation(summary = "通知Worker已经Online", description = "通知Worker已经Online")
    @Parameters({
            @Parameter(name = "X-Jianmu-Token", in = ParameterIn.HEADER, description = "认证token")
    })
    public void online(@PathVariable("workerId") String workerId) {
        this.workerApplication.online(workerId);
    }

    /**
     * 通知Worker已离线
     *
     * @param workerId Worker唯一标识
     */
    @PatchMapping("{workerId}/offline")
    @Operation(summary = "通知Worker已经Offline", description = "通知Worker已经Offline")
    @Parameters({
            @Parameter(name = "X-Jianmu-Token", in = ParameterIn.HEADER, description = "认证token")
    })
    public void offline(@PathVariable("workerId") String workerId) {
        this.workerApplication.offline(workerId);
    }


    /**
     * Ping Server接口，用于Worker心跳检测
     *
     * @param workerId Worker唯一标识
     */
    @GetMapping("{workerId}/ping")
    @Operation(summary = "ping Server接口", description = "ping Server接口")
    @Parameters({
            @Parameter(name = "X-Jianmu-Token", in = ParameterIn.HEADER, description = "认证token")
    })
    public void ping(@PathVariable("workerId") String workerId) {
    }

    /**
     * 拉取Kubernetes任务接口
     *
     * @param workerId       Worker唯一标识
     * @param taskPullingDto 任务拉取参数DTO
     * @return 延迟响应结果，包含Kubernetes任务单元
     */
    @GetMapping("kubernetes/{workerId}/tasks")
    @Operation(summary = "拉取kube任务接口", description = "拉取kube任务接口")
    @Parameters({
            @Parameter(name = "X-Jianmu-Token", in = ParameterIn.HEADER, description = "认证token")
    })
    public DeferredResult<ResponseEntity<?>> pullKubeTasks(@PathVariable String workerId, TaskPullingDto taskPullingDto) {
        var deferredResult = this.deferredResultService.newPullDeferredResult(workerId);
        this.workerApplication.pullKubeTasks(workerId, taskPullingDto.getTriggerId()).ifPresent(taskInstance -> {
            var unit = this.workerApplication.findUnit(taskInstance);
            deferredResult.setResult(ResponseEntity.status(HttpStatus.OK).body(unit));
        });
        return deferredResult;
    }

    /**
     * 拉取任务接口，Worker通过长轮询方式获取待执行任务
     *
     * @param workerId Worker唯一标识
     * @return 延迟响应结果，包含Worker任务视图对象
     */
    @GetMapping("{workerId}/tasks")
    @Operation(summary = "拉取任务接口", description = "拉取任务接口")
    @Parameters({
            @Parameter(name = "X-Jianmu-Token", in = ParameterIn.HEADER, description = "认证token")
    })
    public DeferredResult<ResponseEntity<?>> pullTasks(@PathVariable String workerId) {
        var deferredResult = this.deferredResultService.newPullDeferredResult(workerId);
        this.workerApplication.pullTasks(workerId).ifPresent(taskInstance -> {
            if (taskInstance.isVolume()) {
                deferredResult.setResult(ResponseEntity
                        .status(HttpStatus.OK)
                        .body(WorkerTaskVo.builder()
                                .type(WorkerTaskVo.Type.VOLUME)
                                .taskInstanceId(taskInstance.getBusinessId())
                                .volume(VolumeVo.builder()
                                        .name(taskInstance.getTriggerId())
                                        .type(taskInstance.isCreationVolume() ? VolumeVo.Type.CREATION : VolumeVo.Type.DELETION)
                                        .build())
                                .auth(this.getTaskAuth())
                                .version(taskInstance.getVersion())
                                .build()
                        ));
            } else {
                deferredResult.setResult(ResponseEntity
                        .status(HttpStatus.OK)
                        .body(WorkerTaskVo.builder()
                                .type(WorkerTaskVo.Type.TASK)
                                .taskInstanceId(taskInstance.getBusinessId())
                                .pullStrategy(this.globalProperties.getWorker().getImagePullPolicy())
                                .containerSpec(this.workerApplication.getContainerSpec(taskInstance))
                                .resultFile(this.nodeDefApi.findByType(taskInstance.getDefKey()).getResultFile())
                                .auth(this.getTaskAuth())
                                .version(taskInstance.getVersion())
                                .build()
                        ));
            }
        });
        return deferredResult;
    }

    /**
     * 根据业务ID获取任务详情
     *
     * @param workerId   Worker唯一标识
     * @param businessId 任务业务ID
     * @return Worker任务视图对象
     */
    @GetMapping("{workerId}/tasks/{businessId}")
    @Operation(summary = "获取任务详情接口", description = "获取任务详情接口")
    @Parameters({
            @Parameter(name = "X-Jianmu-Token", in = ParameterIn.HEADER, description = "认证token")
    })
    public WorkerTaskVo findTaskById(@PathVariable String workerId, @PathVariable("businessId") String businessId) {
        var taskInstance = this.taskInstanceApplication.findByBusinessIdAndMaxSerialNo(businessId)
                .orElseThrow(() -> new RuntimeException("未找到任务:" + businessId));
        if (taskInstance.isVolume()) {
            return WorkerTaskVo.builder()
                    .type(WorkerTaskVo.Type.VOLUME)
                    .taskInstanceId(taskInstance.getBusinessId())
                    .volume(VolumeVo.builder()
                            .name(taskInstance.getTriggerId())
                            .type(taskInstance.isCreationVolume() ? VolumeVo.Type.CREATION : VolumeVo.Type.DELETION)
                            .build())
                    .auth(this.getTaskAuth())
                    .version(taskInstance.getVersion())
                    .build();
        } else {
            return WorkerTaskVo.builder()
                    .type(WorkerTaskVo.Type.TASK)
                    .taskInstanceId(taskInstance.getBusinessId())
                    .pullStrategy(this.globalProperties.getWorker().getImagePullPolicy())
                    .containerSpec(this.workerApplication.getContainerSpec(taskInstance))
                    .resultFile(this.nodeDefApi.findByType(taskInstance.getDefKey()).getResultFile())
                    .auth(this.getTaskAuth())
                    .version(taskInstance.getVersion())
                    .build();
        }
    }

    /**
     * 获取任务认证信息
     *
     * @return 认证信息对象
     */
    private Auth getTaskAuth() {
        var registry = globalProperties.getWorker().getRegistry();
        return Auth.builder()
                .address(registry.getAddress())
                .username(registry.getUsername())
                .password(registry.getPassword())
                .build();
    }

    /**
     * 监听任务终止接口，Worker通过长轮询方式等待任务终止信号
     *
     * @param workerId   Worker唯一标识
     * @param businessId 任务业务ID
     * @return 延迟响应结果，任务终止时返回业务ID
     */
    @PostMapping("{workerId}/tasks/{businessId}")
    @Operation(summary = "获取终止任务接口", description = "获取终止任务接口")
    @Parameters({
            @Parameter(name = "X-Jianmu-Token", in = ParameterIn.HEADER, description = "认证token")
    })
    public DeferredResult<ResponseEntity<?>> watchTasks(@PathVariable String workerId, @PathVariable("businessId") String businessId) {
        var exist = this.deferredResultService.existWatchDeferredResult(workerId, businessId);
        var deferredResult = this.deferredResultService.newWatchDeferredResult(workerId, businessId);
        if (!exist) {
            var taskInstance = this.taskInstanceApplication.findByBusinessIdAndMaxSerialNo(businessId)
                    .orElseThrow(() -> new RuntimeException("未找到任务实例，businessId: " + businessId));
            if (taskInstance.getStatus() == InstanceStatus.EXECUTION_FAILED) {
                deferredResult.setResult(ResponseEntity.status(HttpStatus.OK).body(businessId));
            }
        }
        return deferredResult;
    }

    /**
     * 确认接受任务接口，支持死锁重试
     *
     * @param response   HTTP响应对象
     * @param workerId   Worker唯一标识
     * @param businessId 任务业务ID
     * @param dto        任务确认DTO
     * @return Worker任务视图对象
     */
    @Retryable(
            value = {DeadlockLoserDataAccessException.class, CannotAcquireLockException.class},
            maxAttempts = 5,
            backoff = @Backoff(delay = 1000L, multiplier = 2),
            listeners = "retryListener"
    )
    @PatchMapping("{workerId}/tasks/{businessId}/accept")
    @Operation(summary = "确定任务接口", description = "确定任务接口")
    @Parameters({
            @Parameter(name = "X-Jianmu-Token", in = ParameterIn.HEADER, description = "认证token")
    })
    public WorkerTaskVo acceptTask(HttpServletResponse response, @PathVariable("workerId") String workerId,
                                   @PathVariable("businessId") String businessId, @Valid @RequestBody TaskInstanceAcceptingDto dto) {
        var taskInstance = this.workerApplication.acceptTask(response, workerId, businessId, dto.getVersion());
        if (response.getStatus() != HttpStatus.OK.value()) {
            return WorkerTaskVo.builder()
                    .taskInstanceId(businessId)
                    .build();
        }
        if (taskInstance.isVolume()) {
            return WorkerTaskVo.builder()
                    .type(WorkerTaskVo.Type.VOLUME)
                    .taskInstanceId(taskInstance.getBusinessId())
                    .volume(VolumeVo.builder()
                            .name(taskInstance.getTriggerId())
                            .type(taskInstance.isCreationVolume() ? VolumeVo.Type.CREATION : VolumeVo.Type.DELETION)
                            .build())
                    .auth(this.getTaskAuth())
                    .version(taskInstance.getVersion() + 1)
                    .build();
        } else {
            return WorkerTaskVo.builder()
                    .type(WorkerTaskVo.Type.TASK)
                    .taskInstanceId(taskInstance.getBusinessId())
                    .pullStrategy(this.globalProperties.getWorker().getImagePullPolicy())
                    .containerSpec(this.workerApplication.getContainerSpec(taskInstance))
                    .resultFile(this.nodeDefApi.findByType(taskInstance.getDefKey()).getResultFile())
                    .auth(this.getTaskAuth())
                    .version(taskInstance.getVersion() + 1)
                    .build();
        }
    }

    /**
     * 更新任务实例状态接口，支持死锁重试
     *
     * @param workerId   Worker唯一标识
     * @param businessId 任务业务ID
     * @param dto        任务实例更新DTO
     */
    @Retryable(
            value = {DeadlockLoserDataAccessException.class, CannotAcquireLockException.class},
            maxAttempts = 5,
            backoff = @Backoff(delay = 1000L, multiplier = 2),
            listeners = "retryListener"
    )
    @PatchMapping("{workerId}/tasks/{businessId}")
    @Operation(summary = "更新任务接口", description = "更新任务接口")
    @Parameters({
            @Parameter(name = "X-Jianmu-Token", in = ParameterIn.HEADER, description = "认证token")
    })
    public void updateTaskInstance(@PathVariable("workerId") String workerId, @PathVariable("businessId") String businessId, @Valid @RequestBody TaskInstanceUpdatingDto dto) {
        this.workerApplication.updateTaskInstance(workerId, businessId, dto.getStatus().name(), dto.getResultFile(), dto.getErrorMsg(), dto.getExitCode());
    }

    /**
     * 写入任务日志接口
     *
     * @param request    HTTP请求对象，包含日志内容
     * @param workerId   Worker唯一标识
     * @param businessId 任务业务ID
     */
    @PostMapping("{workerId}/tasks/{businessId}/logs")
    @Operation(summary = "写入任务日志接口", description = "写入任务日志接口")
    @Parameters({
            @Parameter(name = "X-Jianmu-Token", in = ParameterIn.HEADER, description = "认证token")
    })
    public void writeTaskLog(HttpServletRequest request, @PathVariable("workerId") String workerId, @PathVariable("businessId") String businessId) {
        var taskInstance = this.taskInstanceApplication.findByBusinessIdAndMaxSerialNo(businessId)
                .orElseThrow(() -> new RuntimeException("未找到任务实例, businessId：" + businessId));
        try (var writer = this.storageService.writeLog(taskInstance.getId(), false)) {
            var reader = request.getReader();
            String line;
            while ((line = reader.readLine()) != null) {
                var list = TaskInstanceWritingLogDto.parseString(line);
                list.stream()
                        .filter(dto -> dto.getContent() != null)
                        .forEach(dto -> this.workerApplication.writeTaskLog(writer, workerId, taskInstance.getId(), dto.getContent(), dto.getNumber(), dto.getTimestamp()));
            }
        } catch (IOException e) {
            throw new RuntimeException("任务日志写入失败： " + e);
        }
    }

    /**
     * 实时批量写入任务日志接口
     *
     * @param request    HTTP请求对象，包含日志内容
     * @param workerId   Worker唯一标识
     * @param businessId 任务业务ID
     */
    @PostMapping("{workerId}/tasks/{businessId}/logs/batch")
    @Operation(summary = "实时写入任务日志接口", description = "实时写入任务日志接口")
    @Parameters({
            @Parameter(name = "X-Jianmu-Token", in = ParameterIn.HEADER, description = "认证token")
    })
    public void batchWriteTaskLog(HttpServletRequest request, @PathVariable("workerId") String workerId, @PathVariable("businessId") String businessId) {
        var taskInstance = this.taskInstanceApplication.findByBusinessIdAndMaxSerialNo(businessId)
                .orElseThrow(() -> new RuntimeException("未找到任务实例, businessId：" + businessId));
        try (var writer = this.storageService.writeLog(taskInstance.getId(), true)) {
            var reader = request.getReader();
            String line;
            while ((line = reader.readLine()) != null) {
                if ("null".equals(line)) {
                    continue;
                }
                var list = TaskInstanceWritingLogDto.parseString(line);
                list.stream()
                        .filter(dto -> dto.getContent() != null)
                        .forEach(dto -> this.workerApplication.writeTaskLog(writer, workerId, taskInstance.getId(), dto.getContent(), dto.getNumber(), dto.getTimestamp()));
            }
        } catch (IOException e) {
            throw new RuntimeException("任务日志写入失败： " + e);
        }
    }

    /**
     * 根据触发器ID获取Kubernetes运行中的任务
     *
     * @param workerId  Worker唯一标识
     * @param triggerId 触发器ID
     * @return Kubernetes任务单元
     */
    @GetMapping("/kubernetes/{workerId}/tasks/{triggerId}")
    @Operation(summary = "获取k8s运行中任务", description = "获取k8s运行中任务")
    @Parameters({
            @Parameter(name = "X-Jianmu-Token", in = ParameterIn.HEADER, description = "认证token")
    })
    public Unit findRunningTaskByTriggerId(@PathVariable("workerId") String workerId, @PathVariable("triggerId") String triggerId) {
        return this.workerApplication.findRunningTaskByTriggerId(workerId, triggerId);
    }
}
