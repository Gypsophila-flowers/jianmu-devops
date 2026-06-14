package dev.jianmu.infrastructure.mybatis.project;

import dev.jianmu.infrastructure.mapper.project.ProjectGroupMapper;
import dev.jianmu.project.aggregate.ProjectGroup;
import dev.jianmu.project.repository.ProjectGroupRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 项目组仓储实现类
 * <p>
 * 属于 infrastructure 模块 mybatis.project 子包，基于 MyBatis 实现 {@link ProjectGroupRepository}。
 * 提供项目组的增删改查功能，支持排序和项目计数管理。
 * </p>
 *
 * @author Daihw
 */
@Repository
public class ProjectGroupRepositoryImpl implements ProjectGroupRepository {
    private final ProjectGroupMapper projectGroupMapper;

    public ProjectGroupRepositoryImpl(ProjectGroupMapper projectGroupMapper) {
        this.projectGroupMapper = projectGroupMapper;
    }

    /**
     * 新增项目
     * @param projectGroup
     * @return 查询结果
     */

    @Override
    public void add(ProjectGroup projectGroup) {
        this.projectGroupMapper.add(projectGroup);
    }

    /**
     * 新增项目
     * @param projectGroups
     * @return 查询结果
     */

    @Override
    public void addAll(List<ProjectGroup> projectGroups) {
        this.projectGroupMapper.addAll(projectGroups);
    }

    /**
     * 新增项目
     * @param id
     * @return 查询结果
     */

    @Override
    public void deleteById(String id) {
        this.projectGroupMapper.deleteById(id);
    }

    /**
     * 新增项目
     * @param id
     * @return 查询结果
     */

    @Override
    public Optional<ProjectGroup> findById(String id) {
        return this.projectGroupMapper.findById(id);
    }

    /**
     * 新增项目
     * @param name
     * @return 查询结果
     */

    @Override
    public Optional<ProjectGroup> findByName(String name) {
        return this.projectGroupMapper.findByName(name);
    }

    /**
     * 新增项目
     * @param projectGroup
     * @return 查询结果
     */

    @Override
    public void update(ProjectGroup projectGroup) {
        this.projectGroupMapper.update(projectGroup);
    }

    /**
     * 新增项目
     * @param originSort
     * @param targetSort
     * @return 查询结果
     */

    @Override
    public List<ProjectGroup> findAllBySortBetween(Integer originSort, Integer targetSort) {
        return this.projectGroupMapper.findAllBySortBetween(originSort, targetSort);
    }

    /**
     * 新增项目
     * @return 查询结果
     */

    @Override
    public Optional<ProjectGroup> findBySortMax() {
        return this.projectGroupMapper.findBySortMax();
    }

    /**
     * 新增项目
     * @param projectGroupId
     * @param count
     * @return 查询结果
     */

    @Override
    public void addProjectCountById(String projectGroupId, int count) {
        this.projectGroupMapper.addProjectCountById(projectGroupId, count);
    }

    /**
     * 减少项目计数
     * @param projectGroupId
     * @param count
     * @return 查询结果
     */

    @Override
    public void subProjectCountById(String projectGroupId, int count) {
        this.projectGroupMapper.subProjectCountById(projectGroupId, count);
    }

    /**
     * 新增项目
     * @param ids
     * @return 查询结果
     */

    @Override
    public void deleteByIdIn(List<String> ids) {
        if (ids.isEmpty()) {
            return;
        }
        this.projectGroupMapper.deleteByIdIn(ids);
    }

    public List<ProjectGroup> findAll() {
        return this.projectGroupMapper.findAllOrderBySort();
    }
}
