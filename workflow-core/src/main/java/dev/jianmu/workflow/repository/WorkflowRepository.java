package dev.jianmu.workflow.repository;

import dev.jianmu.workflow.aggregate.definition.Workflow;

import java.util.List;
import java.util.Optional;

/**
 * 流程定义仓储接口，属于 workflow-core 模块仓储层。
 * <p>
 * 提供流程定义聚合根的持久化操作，包括查找和保存。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-01-21
 */
public interface WorkflowRepository {
    /**
     * 根据引用名称和版本号查找流程定义。
     *
     * @param ref     流程定义唯一引用名称
     * @param version 流程定义版本号
     * @return 流程定义可选对象
     */
    Optional<Workflow> findByRefAndVersion(String ref, String version);

    Optional<Workflow> findByRefVersion(String refVersion);

    List<Workflow> findByRefVersions(List<String> refVersions);

    List<Workflow> findByRef(String ref);

    Workflow add(Workflow workflow);

    void deleteByRefAndVersion(String ref, String version);

    void deleteByRef(String ref);

    void commitEvents(Workflow workflow);
}
