package dev.jianmu.project.repository;

import dev.jianmu.project.aggregate.ProjectLastExecution;

import java.util.Optional;

/**
 * 项目最近执行记录仓储接口
 * <p>
 * 属于 project-core 模块，定义项目最近执行记录的持久化操作。
 * 提供执行记录的增删改查功能，支持按流程定义引用进行查询和删除。
 * </p>
 *
 * @author Daihw
 * @create 2022/7/18 4:06 下午
 */
public interface ProjectLastExecutionRepository {
    /**
     * 添加新的执行记录
     *
     * @param projectLastExecution 要添加的执行记录实例
     */
    void add(ProjectLastExecution projectLastExecution);

    /**
     * 更新执行记录
     *
     * @param projectLastExecution 包含更新信息的执行记录实例
     */
    void update(ProjectLastExecution projectLastExecution);

    /**
     * 根据流程定义引用删除执行记录
     *
     * @param workflowRef 流程定义引用标识
     */
    void deleteByRef(String workflowRef);

    /**
     * 根据流程定义引用查找执行记录
     *
     * @param workflowRef 流程定义引用标识
     * @return 包含执行记录的Optional，若不存在则为空
     */
    Optional<ProjectLastExecution> findByRef(String workflowRef);
}
