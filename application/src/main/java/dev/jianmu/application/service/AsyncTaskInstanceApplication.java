package dev.jianmu.application.service;

import dev.jianmu.workflow.aggregate.process.AsyncTaskInstance;
import dev.jianmu.workflow.repository.AsyncTaskInstanceRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 异步任务实例应用服务
 * <p>
 * 属于application模块service包，负责异步任务实例的查询功能。
 * 提供按触发器ID和异步任务ID查询异步任务实例的能力。
 * </p>
 *
 * @author Ethan Liu
 */
@Service
@Slf4j
public class AsyncTaskInstanceApplication {
    /** 异步任务实例仓储 */
    private final AsyncTaskInstanceRepository asyncTaskInstanceRepository;

    public AsyncTaskInstanceApplication(AsyncTaskInstanceRepository asyncTaskInstanceRepository) {
        this.asyncTaskInstanceRepository = asyncTaskInstanceRepository;
    }

    /**
     * 根据触发器ID查找异步任务实例列表
     *
     * @param triggerId 触发器ID
     * @return 异步任务实例列表
     */
    public List<AsyncTaskInstance> findByTriggerId(String triggerId) {
        return this.asyncTaskInstanceRepository.findByTriggerId(triggerId);
    }

    /**
     * 根据ID查找异步任务实例
     *
     * @param asyncTaskId 异步任务实例ID
     * @return 包含异步任务实例的Optional
     */
    public Optional<AsyncTaskInstance> findById(String asyncTaskId) {
        return this.asyncTaskInstanceRepository.findById(asyncTaskId);
    }
}
