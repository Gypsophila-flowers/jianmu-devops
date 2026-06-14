package dev.jianmu.application.service;

import com.github.pagehelper.PageInfo;
import dev.jianmu.infrastructure.GlobalProperties;
import dev.jianmu.infrastructure.mybatis.workflow.WorkflowInstanceRepositoryImpl;
import dev.jianmu.workflow.aggregate.process.WorkflowInstance;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 流程实例应用服务
 * <p>
 * 属于application模块service包，负责流程实例的查询与检索功能。
 * 提供按ID、流程引用、触发器ID等条件查询流程实例的能力，
 * 并支持分页查询和获取最大序号等操作。
 * </p>
 *
 * @author Ethan Liu
 */
@Service
public class WorkflowInstanceApplication {
    /** 流程实例仓储实现 */
    private final WorkflowInstanceRepositoryImpl workflowInstanceRepository;
    /** 全局配置属性 */
    private final GlobalProperties globalProperties;

    public WorkflowInstanceApplication(
            WorkflowInstanceRepositoryImpl workflowInstanceRepository,
            GlobalProperties globalProperties
    ) {
        this.workflowInstanceRepository = workflowInstanceRepository;
        this.globalProperties = globalProperties;
    }

    /**
     * 根据ID查找流程实例
     *
     * @param id 流程实例ID
     * @return 包含流程实例的Optional，若不存在则为空
     */
    public Optional<WorkflowInstance> findById(String id) {
        return this.workflowInstanceRepository.findById(id);
    }

    /**
     * 根据流程引用查找流程实例列表
     * <p>
     * 返回限制数量内的流程实例及所有运行中的实例
     * </p>
     *
     * @param workflowRef 流程唯一引用名称
     * @return 流程实例列表
     */
    public List<WorkflowInstance> findByWorkflowRef(String workflowRef) {
        var list = this.workflowInstanceRepository.findByWorkflowRefLimit(workflowRef, globalProperties.getGlobal().getRecord().getMax());
        var runnings = this.workflowInstanceRepository.findByWorkflowAndRunningStatusOffset(workflowRef, this.globalProperties.getGlobal().getRecord().getMax());
        list.addAll(runnings);
        return list;
    }

    /**
     * 根据流程引用分页查询流程实例
     *
     * @param pageNum     页码
     * @param pageSize    每页大小
     * @param workflowRef 流程唯一引用名称
     * @return 流程实例分页信息
     */
    public PageInfo<WorkflowInstance> findPageByWorkflowRef(Integer pageNum, Integer pageSize, String workflowRef) {
        return this.workflowInstanceRepository.findPageByWorkflowRef(pageNum, pageSize, workflowRef);
    }

    /**
     * 根据流程引用查找最大序号的流程实例
     *
     * @param workflowRef 流程唯一引用名称
     * @return 包含最大序号流程实例的Optional，若不存在则为空
     */
    public Optional<WorkflowInstance> findByRefAndSerialNoMax(String workflowRef) {
        return this.workflowInstanceRepository.findByRefAndSerialNoMax(workflowRef);
    }

    /**
     * 根据触发器ID查找流程实例
     *
     * @param triggerId 触发器ID
     * @return 包含流程实例的Optional，若不存在则为空
     */
    public Optional<WorkflowInstance> findByTriggerId(String triggerId) {
        return this.workflowInstanceRepository.findByTriggerId(triggerId);
    }
}
