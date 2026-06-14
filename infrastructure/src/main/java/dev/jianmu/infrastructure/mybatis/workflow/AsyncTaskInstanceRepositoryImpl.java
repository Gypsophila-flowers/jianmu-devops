package dev.jianmu.infrastructure.mybatis.workflow;

import dev.jianmu.infrastructure.exception.DBException;
import dev.jianmu.infrastructure.mapper.workflow.AsyncTaskInstanceMapper;
import dev.jianmu.workflow.aggregate.process.AsyncTaskInstance;
import dev.jianmu.workflow.repository.AsyncTaskInstanceRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 异步任务实例仓储实现类
 * <p>
 * 属于 infrastructure 模块 mybatis.workflow 子包，基于 MyBatis 实现 {@link AsyncTaskInstanceRepository}。
 * 提供异步任务实例的增删改查功能，支持乐观锁并发控制，
 * 并通过 Spring 事件发布器提交领域事件。
 * </p>
 *
 * @author Ethan Liu
 */
@Slf4j
@Repository
public class AsyncTaskInstanceRepositoryImpl implements AsyncTaskInstanceRepository {
    private final AsyncTaskInstanceMapper asyncTaskInstanceMapper;
    private final ApplicationEventPublisher publisher;

    /**
     * 构造异步任务实例仓储
     *
     * @param asyncTaskInstanceMapper 异步任务实例 Mapper
     * @param publisher               Spring 事件发布器
     */
    public AsyncTaskInstanceRepositoryImpl(AsyncTaskInstanceMapper asyncTaskInstanceMapper, ApplicationEventPublisher publisher) {
        this.asyncTaskInstanceMapper = asyncTaskInstanceMapper;
        this.publisher = publisher;
    }

    /**
     * 新增项目
     * @param id
     * @return 查询结果
     */

    @Override
    public Optional<AsyncTaskInstance> findById(String id) {
        return this.asyncTaskInstanceMapper.findById(id);
    }

    /**
     * 新增项目
     * @param instanceId
     * @return 查询结果
     */

    @Override
    public List<AsyncTaskInstance> findByInstanceId(String instanceId) {
        return this.asyncTaskInstanceMapper.findByInstanceId(instanceId);
    }

    /**
     * 新增项目
     * @param triggerId
     * @return 查询结果
     */

    @Override
    public List<AsyncTaskInstance> findByTriggerId(String triggerId) {
        return this.asyncTaskInstanceMapper.findByTriggerId(triggerId);
    }

    /**
     * 新增项目
     * @param triggerId
     * @param taskRef
     * @return 查询结果
     */

    @Override
    public Optional<AsyncTaskInstance> findByTriggerIdAndTaskRef(String triggerId, String taskRef) {
        return this.asyncTaskInstanceMapper.findByTriggerIdAndTaskRef(triggerId, taskRef);
    }

    /**
     * 新增项目
     * @param asyncTaskInstances
     * @return 查询结果
     */

    @Override
    public void addAll(List<AsyncTaskInstance> asyncTaskInstances) {
        this.asyncTaskInstanceMapper.addAll(asyncTaskInstances);
    }

    /**
     * 新增项目
     * @param asyncTaskInstance
     * @return 查询结果
     */

    @Override
    public void updateById(AsyncTaskInstance asyncTaskInstance) {
        this.asyncTaskInstanceMapper.updateById(asyncTaskInstance);
        this.publisher.publishEvent(asyncTaskInstance);
    }

    /**
     * succeedById
     * @param asyncTaskInstance
     * @param version
     * @return 查询结果
     */

    @Override
    public void succeedById(AsyncTaskInstance asyncTaskInstance, int version) {
        var succeed = this.asyncTaskInstanceMapper.succeedById(asyncTaskInstance, version);
        if (!succeed) {
            throw new DBException.OptimisticLocking("未找到对应的乐观锁版本数据，无法完成数据更新");
        }
        this.publisher.publishEvent(asyncTaskInstance);
    }

    /**
     * activateById
     * @param asyncTaskInstance
     * @param version
     * @return 查询结果
     */

    @Override
    public void activateById(AsyncTaskInstance asyncTaskInstance, int version) {
        var succeed = this.asyncTaskInstanceMapper.activateById(asyncTaskInstance, version);
        if (!succeed) {
            throw new DBException.OptimisticLocking("未找到对应的乐观锁版本数据，无法完成数据更新");
        }
        this.publisher.publishEvent(asyncTaskInstance);
    }

    /**
     * retryById
     * @param asyncTaskInstance
     * @param version
     * @return 查询结果
     */

    @Override
    public void retryById(AsyncTaskInstance asyncTaskInstance, int version) {
        var succeed = this.asyncTaskInstanceMapper.activateById(asyncTaskInstance, version);
        if (!succeed) {
            throw new DBException.OptimisticLocking("未找到对应的乐观锁版本数据，无法完成数据更新");
        }
        this.publisher.publishEvent(asyncTaskInstance);
    }

    /**
     * ignoreById
     * @param asyncTaskInstance
     * @return 查询结果
     */

    @Override
    public void ignoreById(AsyncTaskInstance asyncTaskInstance) {
        int version = this.asyncTaskInstanceMapper.getVersion(asyncTaskInstance.getId());
        var succeed = this.asyncTaskInstanceMapper.activateById(asyncTaskInstance, version);
        if (!succeed) {
            throw new DBException.OptimisticLocking("未找到对应的乐观锁版本数据，无法完成数据更新");
        }
        this.publisher.publishEvent(asyncTaskInstance);
    }

    /**
     * 新增项目
     * @param asyncTaskInstances
     * @return 查询结果
     */

    @Override
    public void updateAll(List<AsyncTaskInstance> asyncTaskInstances) {
        asyncTaskInstances.forEach(this.publisher::publishEvent);
    }

    /**
     * 新增项目
     * @param workflowInstanceId
     * @return 查询结果
     */

    @Override
    public void deleteByWorkflowInstanceId(String workflowInstanceId) {
        this.asyncTaskInstanceMapper.deleteByWorkflowInstanceId(workflowInstanceId);
    }

    /**
     * 新增项目
     * @param workflowRef
     * @return 查询结果
     */

    @Override
    public void deleteByWorkflowRef(String workflowRef) {
        this.asyncTaskInstanceMapper.deleteByWorkflowRef(workflowRef);
    }
}
