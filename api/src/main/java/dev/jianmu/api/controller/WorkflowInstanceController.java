package dev.jianmu.api.controller;

import dev.jianmu.application.service.internal.AsyncTaskInstanceInternalApplication;
import dev.jianmu.application.service.internal.WorkflowInstanceInternalApplication;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 流程实例控制器
 * <p>
 * 属于api模块controller包，提供流程实例的终止、重试、忽略等操作接口。
 * 用于管理流程实例的生命周期，包括全部终止、单个终止、任务重试和任务忽略等功能。
 * </p>
 *
 * @author Ethan Liu
 */
@RestController
@RequestMapping("workflow_instances")
@Tag(name = "流程实例接口", description = "提供流程实例启动停止等API")
@SecurityRequirement(name = "bearerAuth")
public class WorkflowInstanceController {
    /** 流程实例内部应用服务 */
    private final WorkflowInstanceInternalApplication instanceApplication;
    /** 异步任务实例内部应用服务 */
    private final AsyncTaskInstanceInternalApplication taskInstanceInternalApplication;

    public WorkflowInstanceController(WorkflowInstanceInternalApplication instanceApplication, AsyncTaskInstanceInternalApplication taskInstanceInternalApplication) {
        this.instanceApplication = instanceApplication;
        this.taskInstanceInternalApplication = taskInstanceInternalApplication;
    }

    /**
     * 终止指定流程引用下的所有流程实例
     *
     * @param workflowRef 流程定义引用
     */
    @PutMapping("/{workflowRef}/stop")
    @Operation(summary = "全部流程终止接口", description = "全部流程终止接口")
    public void terminateAll(
            @Parameter(description = "流程ref") @PathVariable String workflowRef
    ) {
        this.instanceApplication.terminateByRef(workflowRef);
    }

    /**
     * 终止指定的流程实例
     *
     * @param instanceId 流程实例ID
     */
    @PutMapping("/stop/{instanceId}")
    @Operation(summary = "流程终止接口", description = "流程终止接口")
    public void terminate(
            @Parameter(description = "流程实例ID") @PathVariable String instanceId
    ) {
        this.instanceApplication.terminate(instanceId);
    }

    /**
     * 重试流程实例中指定的异步任务
     *
     * @param instanceId 流程实例ID
     * @param taskRef    异步任务引用
     */
    @PutMapping("/retry/{instanceId}/{taskRef}")
    @Operation(summary = "流程实例任务重试接口", description = "流程实例任务重试接口")
    public void retry(@PathVariable String instanceId, @PathVariable String taskRef) {
        this.taskInstanceInternalApplication.retry(instanceId, taskRef);
    }

    /**
     * 忽略流程实例中指定的异步任务
     *
     * @param instanceId 流程实例ID
     * @param taskRef    异步任务引用
     */
    @PutMapping("/ignore/{instanceId}/{taskRef}")
    @Operation(summary = "流程实例任务忽略接口", description = "流程实例任务忽略接口")
    public void ignore(@PathVariable String instanceId, @PathVariable String taskRef) {
        this.taskInstanceInternalApplication.ignore(instanceId, taskRef);
    }
}
