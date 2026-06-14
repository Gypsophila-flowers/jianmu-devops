package dev.jianmu.project.repository;


import dev.jianmu.project.aggregate.Project;
import dev.jianmu.project.query.ProjectVo;

import java.util.List;
import java.util.Optional;

/**
 * 项目仓储接口
 * <p>
 * 属于 project-core 模块，定义项目聚合根的持久化操作。
 * 提供项目的增删改查功能，支持按ID、名称和流程定义引用进行查询，
 * 并支持批量查询项目的视图信息。
 * </p>
 *
 * @author Ethan Liu
 * @create 2021-04-23 11:18
 */
public interface ProjectRepository {
    /**
     * 添加新项目
     *
     * @param project 要添加的项目实例
     */
    void add(Project project);

    /**
     * 根据流程定义引用删除项目
     *
     * @param workflowRef 流程定义引用标识
     */
    void deleteByWorkflowRef(String workflowRef);

    /**
     * 根据流程定义引用更新项目
     *
     * @param project 包含更新信息的项目实例
     */
    void updateByWorkflowRef(Project project);

    /**
     * 根据ID查找项目
     *
     * @param id 项目唯一标识
     * @return 包含项目的Optional，若不存在则为空
     */
    Optional<Project> findById(String id);

    /**
     * 根据名称查找项目
     *
     * @param name 项目名称
     * @return 包含项目的Optional，若不存在则为空
     */
    Optional<Project> findByName(String name);

    /**
     * 根据流程定义引用查找项目
     *
     * @param workflowRef 流程定义引用标识
     * @return 包含项目的Optional，若不存在则为空
     */
    Optional<Project> findByWorkflowRef(String workflowRef);

    /**
     * 根据ID列表批量查询项目视图信息
     *
     * @param ids 项目ID列表
     * @return 项目视图对象列表
     */
    List<ProjectVo> findVoByIdIn(List<String> ids);
}
