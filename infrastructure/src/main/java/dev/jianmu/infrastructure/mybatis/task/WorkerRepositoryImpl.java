package dev.jianmu.infrastructure.mybatis.task;

import dev.jianmu.infrastructure.mapper.task.WorkerMapper;
import dev.jianmu.worker.aggregate.Worker;
import dev.jianmu.worker.repository.WorkerRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Worker 仓储实现类
 * <p>
 * 属于 infrastructure 模块 mybatis.task 子包，基于 MyBatis 实现 {@link WorkerRepository}。
 * 提供 Worker 的增删改查功能，内置嵌入式 Worker 的默认实现。
 * </p>
 *
 * @author Ethan Liu
 */
@Repository
public class WorkerRepositoryImpl implements WorkerRepository {
    private final WorkerMapper workerMapper;

    public WorkerRepositoryImpl(WorkerMapper workerMapper) {
        this.workerMapper = workerMapper;
    }

    /**
     * 新增项目
     * @param worker
     * @return 查询结果
     */

    @Override
    public void add(Worker worker) {
        this.workerMapper.add(worker);
    }

    /**
     * 新增项目
     * @param worker
     * @return 查询结果
     */

    @Override
    public void delete(Worker worker) {
        this.workerMapper.delete(worker);
    }

    /**
     * 新增项目
     * @param worker
     * @return 查询结果
     */

    @Override
    public void updateStatus(Worker worker) {
        this.workerMapper.updateStatus(worker);
    }

    /**
     * 新增项目
     * @param worker
     * @return 查询结果
     */

    @Override
    public void updateInfo(Worker worker) {
        this.workerMapper.updateInfo(worker);
    }

    /**
     * 新增项目
     * @return 查询结果
     */

    @Override
    public List<Worker> findAll() {
        return this.workerMapper.findAll();
    }

    /**
     * 新增项目
     * @param workerId
     * @return 查询结果
     */

    @Override
    public Optional<Worker> findById(String workerId) {
        return this.workerMapper.findById(workerId);
    }

    /**
     * 新增项目
     * @param type
     * @return 查询结果
     */

    @Override
    public Worker findByType(Worker.Type type) {
        return Worker.Builder.aWorker()
                .id("embedded-worker-1")
                .name("Embedded-Worker")
                .type(Worker.Type.EMBEDDED)
                .status(Worker.Status.ONLINE)
                .build();
    }

    /**
     * 新增项目
     * @param types
     * @param createdTime
     * @return 查询结果
     */

    @Override
    public List<Worker> findByTypeInAndCreatedTimeLessThan(List<Worker.Type> types, LocalDateTime createdTime) {
        return this.workerMapper.findByTypeInAndCreatedTimeLessThan(types, createdTime);
    }

    /**
     * 新增项目
     * @param types
     * @param tags
     * @param createdTime
     * @return 查询结果
     */

    @Override
    public List<Worker> findByTypeInAndTagAndCreatedTimeLessThan(List<Worker.Type> types, List<String> tags, LocalDateTime createdTime) {
        return this.workerMapper.findByTypeInAndTagAndCreatedTimeLessThan(types, tags, createdTime);
    }
}
