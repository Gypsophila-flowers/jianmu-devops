package dev.jianmu.project.repository;

import dev.jianmu.project.aggregate.ProjectLinkGroup;

import java.util.List;
import java.util.Optional;

/**
 * 项目-项目组关联仓储接口
 * <p>
 * 属于 project-core 模块，定义项目与项目组关联关系的持久化操作。
 * 提供关联记录的增删查功能，支持按项目组查询关联项目、
 * 按排序范围查询、按项目ID查询所属项目组等操作。
 * </p>
 *
 * @author Daihw
 * @create 2021/11/24 3:38 下午
 */
public interface ProjectLinkGroupRepository {
    /**
     * 添加项目-项目组关联记录
     *
     * @param projectLinkGroup 要添加的关联记录
     */
    void add(ProjectLinkGroup projectLinkGroup);

    /**
     * 批量添加项目-项目组关联记录
     *
     * @param projectLinkGroups 要添加的关联记录列表
     */
    void addAll(List<ProjectLinkGroup> projectLinkGroups);

    /**
     * 根据项目组ID查询该组下所有项目ID
     *
     * @param groupId 项目组唯一标识
     * @return 项目ID列表
     */
    List<String> findAllProjectIdByGroupId(String groupId);

    /**
     * 查询指定项目组中排序值最大的关联记录
     *
     * @param projectGroupId 项目组唯一标识
     * @return 包含关联记录的Optional，若不存在则为空
     */
    Optional<ProjectLinkGroup> findByProjectGroupIdAndSortMax(String projectGroupId);

    /**
     * 根据项目组ID删除所有关联记录
     *
     * @param projectGroupId 项目组唯一标识
     */
    void deleteByProjectGroupId(String projectGroupId);

    /**
     * 根据关联记录ID查找关联记录
     *
     * @param projectLinkGroupId 关联记录唯一标识
     * @return 包含关联记录的Optional，若不存在则为空
     */
    Optional<ProjectLinkGroup> findById(String projectLinkGroupId);

    /**
     * 根据关联记录ID删除关联记录
     *
     * @param projectLinkGroupId 关联记录唯一标识
     */
    void deleteById(String projectLinkGroupId);

    /**
     * 根据ID列表批量删除关联记录
     *
     * @param projectLinkGroupIds 要删除的关联记录ID列表
     */
    void deleteByIdIn(List<String> projectLinkGroupIds);

    /**
     * 查询指定项目组中排序值在指定范围内的关联记录
     *
     * @param projectGroupId 项目组唯一标识
     * @param originSort     起始排序值
     * @param targetSort     结束排序值
     * @return 符合条件的关联记录列表
     */
    List<ProjectLinkGroup> findAllByGroupIdAndSortBetween(String projectGroupId, Integer originSort, Integer targetSort);

    /**
     * 根据项目ID查找其所属的项目组关联记录
     *
     * @param projectId 项目唯一标识
     * @return 包含关联记录的Optional，若不存在则为空
     */
    Optional<ProjectLinkGroup> findByProjectId(String projectId);

    /**
     * 根据项目组ID和项目ID查找关联记录
     *
     * @param groupId   项目组唯一标识
     * @param projectId 项目唯一标识
     * @return 包含关联记录的Optional，若不存在则为空
     */
    Optional<ProjectLinkGroup> findByGroupIdAndProjectId(String groupId, String projectId);

    /**
     * 根据项目ID列表批量查询关联记录
     *
     * @param projectIds 项目ID列表
     * @return 关联记录列表
     */
    List<ProjectLinkGroup> findAllByProjectIdIn(List<String> projectIds);
}
