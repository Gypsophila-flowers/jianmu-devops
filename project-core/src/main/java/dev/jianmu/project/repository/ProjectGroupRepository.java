package dev.jianmu.project.repository;


import dev.jianmu.project.aggregate.ProjectGroup;

import java.util.List;
import java.util.Optional;

/**
 * 项目组仓储接口
 * <p>
 * 属于 project-core 模块，定义项目组聚合根的持久化操作。
 * 提供项目组的增删改查功能，支持按排序范围查询、查询最大排序值、
 * 项目数量增减以及批量删除等操作。
 * </p>
 *
 * @author Daihw
 * @create 2021/11/24 3:36 下午
 */
public interface ProjectGroupRepository {
    /**
     * 添加新项目组
     *
     * @param projectGroup 要添加的项目组实例
     */
    void add(ProjectGroup projectGroup);

    /**
     * 批量添加项目组
     *
     * @param projectGroups 要添加的项目组列表
     */
    void addAll(List<ProjectGroup> projectGroups);

    /**
     * 根据ID删除项目组
     *
     * @param id 项目组唯一标识
     */
    void deleteById(String id);

    /**
     * 根据ID查找项目组
     *
     * @param id 项目组唯一标识
     * @return 包含项目组的Optional，若不存在则为空
     */
    Optional<ProjectGroup> findById(String id);

    /**
     * 根据名称查找项目组
     *
     * @param name 项目组名称
     * @return 包含项目组的Optional，若不存在则为空
     */
    Optional<ProjectGroup> findByName(String name);

    /**
     * 更新项目组信息
     *
     * @param originProjectGroup 包含更新信息的项目组实例
     */
    void update(ProjectGroup originProjectGroup);

    /**
     * 查询排序值在指定范围内的所有项目组
     *
     * @param originSort 起始排序值
     * @param targetSort 结束排序值
     * @return 符合排序范围的项目组列表
     */
    List<ProjectGroup> findAllBySortBetween(Integer originSort, Integer targetSort);

    /**
     * 查询排序值最大的项目组
     *
     * @return 包含排序值最大的项目组的Optional，若不存在则为空
     */
    Optional<ProjectGroup> findBySortMax();

    /**
     * 增加指定项目组的项目数量
     *
     * @param projectGroupId 项目组唯一标识
     * @param count          要增加的数量
     */
    void addProjectCountById(String projectGroupId, int count);

    /**
     * 减少指定项目组的项目数量
     *
     * @param projectGroupId 项目组唯一标识
     * @param count          要减少的数量
     */
    void subProjectCountById(String projectGroupId, int count);

    /**
     * 根据ID列表批量删除项目组
     *
     * @param ids 要删除的项目组ID列表
     */
    void deleteByIdIn(List<String> ids);

    /**
     * 查询所有项目组
     *
     * @return 所有项目组列表
     */
    List<ProjectGroup> findAll();
}
