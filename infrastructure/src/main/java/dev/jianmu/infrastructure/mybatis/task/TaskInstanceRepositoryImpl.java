package dev.jianmu.infrastructure.mybatis.task;

import dev.jianmu.infrastructure.mapper.task.TaskInstanceMapper;
import dev.jianmu.task.aggregate.InstanceStatus;
import dev.jianmu.task.aggregate.TaskInstance;
import dev.jianmu.task.event.*;
import dev.jianmu.task.repository.TaskInstanceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 任务实例仓储实现类
 * <p>
 * 属于 infrastructure 模块 mybatis.task 子包，基于 MyBatis 实现 {@link TaskInstanceRepository}。
 * 提供任务实例的增删改查功能，根据任务状态自动发布对应的领域事件。
 * </p>
 *
 * @author Ethan Liu
 */
@Repository
public class TaskInstanceRepositoryImpl implements TaskInstanceRepository {
    /** final */
    private static final Logger logger = LoggerFactory.getLogger(TaskInstanceRepositoryImpl.class);
    private final TaskInstanceMapper taskInstanceMapper;
    private final ApplicationEventPublisher applicationEventPublisher;

    public TaskInstanceRepositoryImpl(
            TaskInstanceMapper taskInstanceMapper,
            ApplicationEventPublisher applicationEventPublisher
    ) {
        this.taskInstanceMapper = taskInstanceMapper;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    private void publishEvent(TaskInstance taskInstance) {
        switch (taskInstance.getStatus()) {
            case INIT:
                this.applicationEventPublisher.publishEvent(
                        TaskInstanceCreatedEvent.Builder.aTaskInstanceCreatedEvent()
                                .defKey(taskInstance.getDefKey())
                                .asyncTaskRef(taskInstance.getAsyncTaskRef())
                                .triggerId(taskInstance.getTriggerId())
                                .businessId(taskInstance.getBusinessId())
                                .taskInstanceId(taskInstance.getId())
                                .build()
                );
                break;
            case WAITING:
                this.applicationEventPublisher.publishEvent(
                        TaskInstanceWaitingEvent.Builder.aTaskInstanceRunningEvent()
                                .defKey(taskInstance.getDefKey())
                                .asyncTaskRef(taskInstance.getAsyncTaskRef())
                                .triggerId(taskInstance.getTriggerId())
                                .businessId(taskInstance.getBusinessId())
                                .taskInstanceId(taskInstance.getId())
                                .build()
                );
                break;
            case RUNNING:
                this.applicationEventPublisher.publishEvent(
                        TaskInstanceRunningEvent.Builder.aTaskInstanceRunningEvent()
                                .defKey(taskInstance.getDefKey())
                                .asyncTaskRef(taskInstance.getAsyncTaskRef())
                                .triggerId(taskInstance.getTriggerId())
                                .businessId(taskInstance.getBusinessId())
                                .taskInstanceId(taskInstance.getId())
                                .build()
                );
                break;
            case EXECUTION_FAILED:
                this.applicationEventPublisher.publishEvent(
                        TaskInstanceFailedEvent.Builder.aTaskInstanceFailedEvent()
                                .defKey(taskInstance.getDefKey())
                                .asyncTaskRef(taskInstance.getAsyncTaskRef())
                                .triggerId(taskInstance.getTriggerId())
                                .businessId(taskInstance.getBusinessId())
                                .taskInstanceId(taskInstance.getId())
                                .build()
                );
                break;
            case EXECUTION_SUCCEEDED:
                this.applicationEventPublisher.publishEvent(
                        TaskInstanceSucceedEvent.Builder.aTaskInstanceSucceedEvent()
                                .defKey(taskInstance.getDefKey())
                                .asyncTaskRef(taskInstance.getAsyncTaskRef())
                                .triggerId(taskInstance.getTriggerId())
                                .businessId(taskInstance.getBusinessId())
                                .taskInstanceId(taskInstance.getId())
                                .build()
                );
                break;
            case DISPATCH_FAILED:
                this.applicationEventPublisher.publishEvent(
                        TaskInstanceDispatchFailedEvent.Builder.aTaskInstanceDispatchFailedEvent()
                                .defKey(taskInstance.getDefKey())
                                .asyncTaskRef(taskInstance.getAsyncTaskRef())
                                .triggerId(taskInstance.getTriggerId())
                                .businessId(taskInstance.getBusinessId())
                                .taskInstanceId(taskInstance.getId())
                                .build()
                );
                break;
            default:
                logger.warn("任务实例未知状态");
        }
    }


    /**
     * 新增项目
     * @param taskInstance
     * @return 查询结果
     */

    @Override
    public void add(TaskInstance taskInstance) {
        this.taskInstanceMapper.add(taskInstance);
        // end任务手动commit
        if (taskInstance.getAsyncTaskRef().equals("end")) {
            return;
        }
        this.publishEvent(taskInstance);
    }

    /**
     * 新增项目
     * @param taskInstance
     * @return 查询结果
     */

    @Override
    public void updateStatus(TaskInstance taskInstance) {
        this.taskInstanceMapper.updateStatus(taskInstance);
        this.publishEvent(taskInstance);
    }

    /**
     * 新增项目
     * @param taskInstance
     * @return 查询结果
     */

    @Override
    public void updateWorkerId(TaskInstance taskInstance) {
        var succeed = this.taskInstanceMapper.updateWorkerId(taskInstance);
        if (succeed) {
            this.publishEvent(taskInstance);
        }
    }

    /**
     * acceptTask
     * @param taskInstance
     * @return 查询结果
     */

    @Override
    public boolean acceptTask(TaskInstance taskInstance) {
        return this.taskInstanceMapper.acceptTask(taskInstance);
    }

    /**
     * terminate
     * @param taskInstance
     * @return 查询结果
     */

    @Override
    public void terminate(TaskInstance taskInstance) {
        this.taskInstanceMapper.updateStatus(taskInstance);
    }

    /**
     * 新增项目
     * @param taskInstance
     * @return 查询结果
     */

    @Override
    public void saveSucceeded(TaskInstance taskInstance) {
        this.taskInstanceMapper.saveSucceeded(taskInstance);
        this.publishEvent(taskInstance);
    }

    /**
     * commitEvent
     * @param taskInstance
     * @return 查询结果
     */

    @Override
    public void commitEvent(TaskInstance taskInstance) {
        this.publishEvent(taskInstance);
    }

    /**
     * 新增项目
     * @param instanceId
     * @return 查询结果
     */

    @Override
    public Optional<TaskInstance> findById(String instanceId) {
        return this.taskInstanceMapper.findById(instanceId);
    }

    /**
     * 新增项目
     * @param businessId
     * @return 查询结果
     */

    @Override
    public Optional<TaskInstance> findByBusinessIdAndMaxSerialNo(String businessId) {
        return this.taskInstanceMapper.findByBusinessIdAndMaxSerialNo(businessId);
    }

    /**
     * 新增项目
     * @param triggerId
     * @return 查询结果
     */

    @Override
    public List<TaskInstance> findByTriggerId(String triggerId) {
        return this.taskInstanceMapper.findByTriggerId(triggerId);
    }

    /**
     * 新增项目
     * @param workerId
     * @return 查询结果
     */

    @Override
    public List<TaskInstance> findByWorkerId(String workerId) {
        return this.taskInstanceMapper.findByWorkerId(workerId);
    }

    /**
     * 新增项目
     * @return 查询结果
     */

    @Override
    public List<TaskInstance> findRunningTask() {
        return this.taskInstanceMapper.findRunningTask();
    }

    /**
     * 新增项目
     * @param businessId
     * @return 查询结果
     */

    @Override
    public List<TaskInstance> findByBusinessId(String businessId) {
        return this.taskInstanceMapper.findByBusinessId(businessId);
    }

    /**
     * 新增项目
     * @param pageNum
     * @param pageSize
     * @return 查询结果
     */

    @Override
    public List<TaskInstance> findAll(int pageNum, int pageSize) {
        return this.taskInstanceMapper.findAll(pageNum, pageSize);
    }

    /**
     * 新增项目
     * @param workflowRef
     * @return 查询结果
     */

    @Override
    public void deleteByWorkflowRef(String workflowRef) {
        this.taskInstanceMapper.deleteByWorkflowRef(workflowRef);
    }

    /**
     * 新增项目
     * @param triggerId
     * @return 查询结果
     */

    @Override
    public void deleteByTriggerId(String triggerId) {
        this.taskInstanceMapper.deleteByTriggerId(triggerId);
    }

    /**
     * 新增项目
     * @param workerId
     * @return 查询结果
     */

    @Override
    public void deleteByWorkerId(String workerId) {
        this.taskInstanceMapper.deleteByWorkerId(workerId);
    }

    /**
     * 新增项目
     * @param workerId
     * @param triggerId
     * @return 查询结果
     */

    @Override
    public Optional<TaskInstance> findByWorkerIdAndTriggerIdLimit(String workerId, String triggerId) {
        return this.taskInstanceMapper.findByWorkerIdAndTriggerIdLimit(workerId, triggerId);
    }

    /**
     * 新增项目
     * @param businessId
     * @param version
     * @return 查询结果
     */

    @Override
    public Optional<TaskInstance> findByBusinessIdAndVersion(String businessId, int version) {
        return this.taskInstanceMapper.findByBusinessIdAndVersion(businessId, version);
    }

    /**
     * 新增项目
     * @param triggerId
     * @param status
     * @return 查询结果
     */

    @Override
    public List<TaskInstance> findByTriggerIdAndStatus(String triggerId, InstanceStatus status) {
        return this.taskInstanceMapper.findByTriggerIdAndStatus(triggerId, status);
    }

    /**
     * 新增项目
     * @param workflowRef
     * @return 查询结果
     */

    @Override
    public List<TaskInstance> findIdAndRefByWorkflowRef(String workflowRef) {
        return this.taskInstanceMapper.findIdAndRefByWorkflowRef(workflowRef);
    }
}
