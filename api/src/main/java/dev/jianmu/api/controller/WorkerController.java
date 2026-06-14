package dev.jianmu.api.controller;

import dev.jianmu.api.vo.WorkerVo;
import dev.jianmu.application.service.WorkerApplication;
import dev.jianmu.worker.aggregate.Worker;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Worker前端控制器
 * <p>
 * 属于api模块controller包，为前端页面提供Worker相关的查询和删除接口。
 * 包括Worker类型获取、Worker列表查询和Worker删除等功能。
 * </p>
 */
@RestController
@RequestMapping("frontend/workers")
@Tag(name = "Worker API", description = "为前端提供的API")
public class WorkerController {

    /** Worker应用服务 */
    private final WorkerApplication workerApplication;

    public WorkerController(WorkerApplication workerApplication) {
        this.workerApplication = workerApplication;
    }

    /**
     * 获取Worker类型枚举列表
     *
     * @return Worker类型数组
     */
    @GetMapping("/types")
    @Operation(summary = "Worker类型获取接口", description = "Worker类型获取接口")
    public Worker.Type[] getTypes() {
        return Worker.Type.values();
    }

    /**
     * 删除指定Worker
     *
     * @param workerId Worker唯一标识
     */
    @DeleteMapping("{workerId}")
    @Operation(summary = "Worker删除接口", description = "Worker删除接口")
    public void delete(@PathVariable("workerId") String workerId) {
        this.workerApplication.delete(workerId);
    }

    /**
     * 查询所有Worker列表
     *
     * @return Worker视图对象列表
     */
    @GetMapping("")
    @Operation(summary = "查询Worker列表", description = "查询Worker列表")
    public List<WorkerVo> findWorkerList() {
        var workers = this.workerApplication.findAll();
        return workers.stream().map(worker -> WorkerVo.builder()
                        .id(worker.getId())
                        .name(worker.getName())
                        .type(worker.getType())
                        .tags(worker.getTags())
                        .os(worker.getOs())
                        .arch(worker.getArch())
                        .capacity(worker.getCapacity())
                        .status(worker.getStatus())
                        .createdTime(worker.getCreatedTime())
                        .build())
                .collect(Collectors.toList());
    }
}
