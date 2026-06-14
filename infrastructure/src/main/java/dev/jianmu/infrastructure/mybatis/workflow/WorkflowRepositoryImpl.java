package dev.jianmu.infrastructure.mybatis.workflow;

import dev.jianmu.infrastructure.exception.DBException;
import dev.jianmu.infrastructure.mapper.workflow.WorkflowMapper;
import dev.jianmu.workflow.aggregate.definition.Workflow;
import dev.jianmu.workflow.repository.WorkflowRepository;
import jakarta.annotation.Resource;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 流程定义仓储实现类
 * <p>
 * 属于 infrastructure 模块 mybatis.workflow 子包，基于 MyBatis 实现 {@link WorkflowRepository}。
 * 提供流程定义的增删查功能，并通过 Spring 事件发布器提交领域事件。
 * </p>
 *
 * @author Ethan Liu
 */
@Repository
public class WorkflowRepositoryImpl implements WorkflowRepository {

    @Resource
    private WorkflowMapper workflowMapper;
    @Resource
    private ApplicationEventPublisher publisher;

    /**
     * 根据流程引用和版本号查找流程定义
     *
     * @param ref     流程引用标识
     * @param version 流程版本号
     * @return 流程定义对象
     */
    @Override
    public Optional<Workflow> findByRefAndVersion(String ref, String version) {
        return this.workflowMapper.findByRefAndVersion(ref + version);
    }

    /**
     * 根据引用版本字符串查找流程定义
     *
     * @param refVersion 引用版本组合字符串
     * @return 流程定义对象
     */
    @Override
    public Optional<Workflow> findByRefVersion(String refVersion) {
        return this.workflowMapper.findByRefAndVersion(refVersion);
    }

    /**
     * 根据多个引用版本字符串批量查找流程定义
     *
     * @param refVersions 引用版本组合字符串列表
     * @return 流程定义列表
     */
    @Override
    public List<Workflow> findByRefVersions(List<String> refVersions) {
        if (refVersions.isEmpty()) {
            return List.of();
        }
        return this.workflowMapper.findByRefAndVersions(refVersions);
    }

    /**
     * 根据流程引用查找所有版本的流程定义
     *
     * @param ref 流程引用标识
     * @return 流程定义列表
     */
    @Override
    public List<Workflow> findByRef(String ref) {
        return this.workflowMapper.findByRef(ref);
    }

    /**
     * 新增流程定义
     *
     * @param workflow 流程定义对象
     * @return 新增后的流程定义对象
     */
    @Override
    public Workflow add(Workflow workflow) {
        this.workflowMapper.add(workflow);
        Optional<Workflow> workflowOptional = this.workflowMapper
                .findByRefAndVersion(workflow.getRef() + workflow.getVersion());
        return workflowOptional.orElseThrow(() -> new DBException.InsertFailed("流程定义插入失败"));
    }

    /**
     * 根据流程引用和版本号删除流程定义
     *
     * @param ref     流程引用标识
     * @param version 流程版本号
     */
    @Override
    public void deleteByRefAndVersion(String ref, String version) {
        this.workflowMapper.deleteByRefAndVersion(ref + version);
    }

    /**
     * 根据流程引用删除所有版本的流程定义
     *
     * @param ref 流程引用标识
     */
    @Override
    public void deleteByRef(String ref) {
        this.workflowMapper.deleteByRef(ref);
    }

    /**
     * 提交流程定义的领域事件
     *
     * @param workflow 流程定义对象
     */
    @Override
    public void commitEvents(Workflow workflow) {
        this.publisher.publishEvent(workflow);
    }
}
