package dev.jianmu.project.repository;

import dev.jianmu.project.aggregate.Project;

import java.util.Optional;

/**
 * 回收站项目仓储接口
 * <p>
 * 属于 project-core 模块，定义已删除项目（回收站）的持久化操作。
 * 提供回收站项目的增删查功能，用于管理被移入回收站的项目数据。
 * </p>
 *
 * @author Daihw
 * @create 2023/5/22 10:32 上午
 */
public interface TrashProjectRepository {
    /**
     * 将项目添加到回收站
     *
     * @param project 要添加到回收站的项目实例
     */
    void add(Project project);

    /**
     * 根据流程定义引用从回收站中删除项目
     *
     * @param workflowRef 流程定义引用标识
     */
    void deleteByWorkflowRef(String workflowRef);

    /**
     * 根据ID在回收站中查找项目
     *
     * @param id 项目唯一标识
     * @return 包含项目的Optional，若不存在则为空
     */
    Optional<Project> findById(String id);
}
