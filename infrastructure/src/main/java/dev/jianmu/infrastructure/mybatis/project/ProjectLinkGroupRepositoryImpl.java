package dev.jianmu.infrastructure.mybatis.project;

import dev.jianmu.infrastructure.mapper.project.ProjectLinkGroupMapper;
import dev.jianmu.project.aggregate.ProjectLinkGroup;
import dev.jianmu.project.repository.ProjectLinkGroupRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 项目-项目组关联仓储实现类
 * <p>
 * 属于 infrastructure 模块 mybatis.project 子包，基于 MyBatis 实现 {@link ProjectLinkGroupRepository}。
 * 管理项目与项目组之间的关联关系，支持排序和批量操作。
 * </p>
 *
 * @author Daihw
 */
@Repository
public class ProjectLinkGroupRepositoryImpl implements ProjectLinkGroupRepository {
    private final ProjectLinkGroupMapper projectLinkGroupMapper;

    public ProjectLinkGroupRepositoryImpl(ProjectLinkGroupMapper projectLinkGroupMapper) {
        this.projectLinkGroupMapper = projectLinkGroupMapper;
    }

    /**
     * 新增项目
     * @param projectLinkGroup
     * @return 查询结果
     */

    @Override
    public void add(ProjectLinkGroup projectLinkGroup) {
        this.projectLinkGroupMapper.add(projectLinkGroup);
    }

    /**
     * 新增项目
     * @param projectLinkGroups
     * @return 查询结果
     */

    @Override
    public void addAll(List<ProjectLinkGroup> projectLinkGroups) {
        this.projectLinkGroupMapper.addAll(projectLinkGroups);
    }

    /**
     * 新增项目
     * @param groupId
     * @return 查询结果
     */

    @Override
    public List<String> findAllProjectIdByGroupId(String groupId) {
        return this.projectLinkGroupMapper.findAllProjectIdByGroupId(groupId);
    }

    /**
     * 新增项目
     * @param projectGroupId
     * @return 查询结果
     */

    @Override
    public Optional<ProjectLinkGroup> findByProjectGroupIdAndSortMax(String projectGroupId) {
        return this.projectLinkGroupMapper.findByProjectGroupIdAndSortMax(projectGroupId);
    }

    /**
     * 新增项目
     * @param projectGroupId
     * @return 查询结果
     */

    @Override
    public void deleteByProjectGroupId(String projectGroupId) {
        this.projectLinkGroupMapper.deleteByProjectGroupId(projectGroupId);
    }

    /**
     * 新增项目
     * @param projectLinkGroupId
     * @return 查询结果
     */

    @Override
    public Optional<ProjectLinkGroup> findById(String projectLinkGroupId) {
        return this.projectLinkGroupMapper.findById(projectLinkGroupId);
    }

    /**
     * 新增项目
     * @param projectLinkGroupId
     * @return 查询结果
     */

    @Override
    public void deleteById(String projectLinkGroupId) {
        this.projectLinkGroupMapper.deleteById(projectLinkGroupId);
    }

    /**
     * 新增项目
     * @param projectLinkGroupIds
     * @return 查询结果
     */

    @Override
    public void deleteByIdIn(List<String> projectLinkGroupIds) {
        if (projectLinkGroupIds.isEmpty()) {
            return;
        }
        this.projectLinkGroupMapper.deleteByIdIn(projectLinkGroupIds);
    }

    /**
     * 新增项目
     * @param projectGroupId
     * @param originSort
     * @param targetSort
     * @return 查询结果
     */

    @Override
    public List<ProjectLinkGroup> findAllByGroupIdAndSortBetween(String projectGroupId, Integer originSort, Integer targetSort) {
        return this.projectLinkGroupMapper.findAllByGroupIdAndSortBetween(projectGroupId, originSort, targetSort);
    }

    /**
     * 新增项目
     * @param projectId
     * @return 查询结果
     */

    @Override
    public Optional<ProjectLinkGroup> findByProjectId(String projectId) {
        return this.projectLinkGroupMapper.findByProjectId(projectId);
    }

    public Optional<ProjectLinkGroup> findByGroupIdAndProjectId(String groupId, String projectId) {
        return this.projectLinkGroupMapper.findByGroupIdAndProjectId(groupId, projectId);
    }

    /**
     * 新增项目
     * @param projectIds
     * @return 查询结果
     */

    @Override
    public List<ProjectLinkGroup> findAllByProjectIdIn(List<String> projectIds) {
        if (projectIds.isEmpty()) {
            return List.of();
        }
        return this.projectLinkGroupMapper.findAllByProjectIdIn(projectIds);
    }
}
