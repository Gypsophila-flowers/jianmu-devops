package dev.jianmu.application.service;

import dev.jianmu.task.repository.TaskInstanceRepository;
import dev.jianmu.worker.aggregate.Worker;
import dev.jianmu.worker.repository.WorkerRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Worker应用服务
 * <p>
 * 属于application模块service包，负责Worker的查询与删除管理。
 * 提供查询所有Worker列表和删除Worker及其关联任务实例的能力。
 * </p>
 */
@Slf4j
@Service
public class WorkerApplication {
    /** Worker仓储 */
    private final WorkerRepository workerRepository;
    /** 任务实例仓储 */
    private final TaskInstanceRepository taskInstanceRepository;

    public WorkerApplication(WorkerRepository workerRepository, TaskInstanceRepository taskInstanceRepository) {
        this.workerRepository = workerRepository;
        this.taskInstanceRepository = taskInstanceRepository;
    }

    /**
     * 查询所有Worker列表
     *
     * @return Worker列表
     */
    public List<Worker> findAll() {
        return this.workerRepository.findAll();
    }

    /**
     * 删除Worker及其关联的任务实例
     *
     * @param workerId Worker ID
     */
    @Transactional
    public void delete(String workerId) {
        this.workerRepository.findById(workerId).ifPresent(worker -> {
            this.workerRepository.delete(worker);
            this.taskInstanceRepository.deleteByWorkerId(worker.getId());
        });
    }
}
