package dev.jianmu.infrastructure.mybatis.workflow;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import dev.jianmu.infrastructure.mapper.workflow.WorkflowInstanceMapper;
import dev.jianmu.workflow.aggregate.process.ProcessStatus;
import dev.jianmu.workflow.aggregate.process.WorkflowInstance;
import dev.jianmu.workflow.repository.WorkflowInstanceRepository;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 流程实例仓储实现类
 * <p>
 * 属于 infrastructure 模块 mybatis.workflow 子包，基于 MyBatis 实现 {@link WorkflowInstanceRepository}。
 * 提供流程实例的增删改查功能，支持基于数据库行级锁的防重复创建机制，
 * 并通过 Spring 事件发布器提交领域事件。
 * </p>
 *
 * @author Ethan Liu
 */
@Slf4j
@Repository
public class WorkflowInstanceRepositoryImpl implements WorkflowInstanceRepository {

    /** final */
    private static final Logger logger = LoggerFactory.getLogger(WorkflowInstanceRepositoryImpl.class);
    @Resource
    private ApplicationEventPublisher publisher;

    @Resource
    private WorkflowInstanceMapper workflowInstanceMapper;

    /**
     * 根据流程引用和状态列表查找流程实例
     *
     * @param workflowRef 流程引用标识
     * @param statuses    流程状态列表
     * @return 流程实例列表
     */
    @Override
    public List<WorkflowInstance> findByRefAndStatuses(String workflowRef, List<ProcessStatus> statuses) {
        return this.workflowInstanceMapper.findByRefAndVersionAndStatuses(workflowRef, statuses);
    }

    /**
     * 根据流程引用和状态查找最小序号的流程实例
     *
     * @param workflowRef 流程引用标识
     * @param status      流程状态
     * @return 流程实例对象
     */
    @Override
    public Optional<WorkflowInstance> findByRefAndStatusAndSerialNoMin(String workflowRef, ProcessStatus status) {
        return this.workflowInstanceMapper.findByRefAndStatusAndSerialNoMin(workflowRef, status);
    }

    /**
     * 根据实例ID查找流程实例
     *
     * @param instanceId 流程实例ID
     * @return 流程实例对象
     */
    @Override
    public Optional<WorkflowInstance> findById(String instanceId) {
        return this.workflowInstanceMapper.findById(instanceId);
    }

    /**
     * 根据触发器ID查找流程实例
     *
     * @param triggerId 触发器ID
     * @return 流程实例对象
     */
    @Override
    public Optional<WorkflowInstance> findByTriggerId(String triggerId) {
        return this.workflowInstanceMapper.findByTriggerId(triggerId);
    }

    /**
     * 新增流程实例
     *
     * @param workflowInstance 流程实例对象
     */
    @Override
    public void add(WorkflowInstance workflowInstance) {
        this.workflowInstanceMapper.add(workflowInstance, 1);
        publisher.publishEvent(workflowInstance);
    }

    /**
     * 保存流程实例更新
     *
     * @param workflowInstance 流程实例对象
     */
    @Override
    public void save(WorkflowInstance workflowInstance) {
        this.workflowInstanceMapper.save(workflowInstance);
        this.publisher.publishEvent(workflowInstance);
    }

    /**
     * 将流程实例状态更新为运行中，基于数据库行级锁防止重复创建
     *
     * @param workflowInstance 流程实例对象
     * @return 是否成功更新为运行状态
     */
    @Override
    public boolean running(WorkflowInstance workflowInstance) {
        // 基于数据库行级锁，防止任务重复创建
        // fix: https://gitee.com/jianmu-dev/jianmu/issues/I6691G
        if (this.workflowInstanceMapper.running(workflowInstance)) {
            this.publisher.publishEvent(workflowInstance);
            return true;
        }
        log.warn("防止任务重复创建");
        return false;
    }

    /**
     * 提交流程实例的领域事件
     *
     * @param workflowInstance 流程实例对象
     */
    @Override
    public void commitEvents(WorkflowInstance workflowInstance) {
        this.publisher.publishEvent(workflowInstance);
    }

    /**
     * 分页查询所有流程实例
     *
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @return 流程实例列表
     */
    @Override
    public List<WorkflowInstance> findAll(int pageNum, int pageSize) {
        return this.workflowInstanceMapper.findAll(pageNum, pageSize);
    }

    /**
     * 根据流程引用查找所有流程实例
     *
     * @param workflowRef 流程引用标识
     * @return 流程实例列表
     */
    @Override
    public List<WorkflowInstance> findByRef(String workflowRef) {
        return this.workflowInstanceMapper.findByRef(workflowRef);
    }

    /**
     * 根据流程引用查找最大序号的流程实例
     *
     * @param workflowRef 流程引用标识
     * @return 流程实例对象
     */
    @Override
    public Optional<WorkflowInstance> findByRefAndSerialNoMax(String workflowRef) {
        return this.workflowInstanceMapper.findByRefAndSerialNoMax(workflowRef);
    }

    /**
     * 根据流程引用删除流程实例
     *
     * @param workflowRef 流程引用标识
     */
    @Override
    public void deleteByWorkflowRef(String workflowRef) {
        this.workflowInstanceMapper.deleteByWorkflowRef(workflowRef);
    }

    /**
     * 根据ID删除流程实例
     *
     * @param id 流程实例ID
     */
    @Override
    public void deleteById(String id) {
        this.workflowInstanceMapper.deleteById(id);
    }

    /**
     * 根据流程引用和运行状态偏移查询流程实例
     *
     * @param workflowRef 流程引用标识
     * @param offset      偏移量
     * @return 流程实例列表
     */
    @Override
    public List<WorkflowInstance> findByWorkflowAndRunningStatusOffset(String workflowRef, Long offset) {
        return this.workflowInstanceMapper.findByWorkflowAndRunningStatusOffset(workflowRef, offset);
    }

    /**
     * 根据流程引用偏移查询流程实例
     *
     * @param workflowRef 流程引用标识
     * @param offset      偏移量
     * @return 流程实例列表
     */
    @Override
    public List<WorkflowInstance> findByRefOffset(String workflowRef, long offset) {
        return this.workflowInstanceMapper.findByRefOffset(workflowRef, offset);
    }

    /**
     * 根据流程引用限制查询流程实例
     *
     * @param workflowRef 流程引用标识
     * @param offset      偏移量
     * @return 流程实例列表
     */
    @Override
    public List<WorkflowInstance> findByWorkflowRefLimit(String workflowRef, long offset) {
        return this.workflowInstanceMapper.findByWorkflowRef(workflowRef, offset);
    }

    /**
     * 分页查询指定流程引用的流程实例
     *
     * @param pageNum      页码
     * @param pageSize     每页大小
     * @param workflowRef  流程引用标识
     * @return 分页流程实例信息
     */
    public PageInfo<WorkflowInstance> findPageByWorkflowRef(int pageNum, int pageSize, String workflowRef) {
        return PageHelper.startPage(pageNum, pageSize)
                .doSelectPageInfo(() -> this.workflowInstanceMapper.findPageByWorkflowRef(workflowRef));
    }
}
