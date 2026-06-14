package dev.jianmu.infrastructure.mybatis.project;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import dev.jianmu.infrastructure.mapper.project.ProjectMapper;
import dev.jianmu.project.aggregate.Project;
import dev.jianmu.project.query.ProjectVo;
import dev.jianmu.project.repository.ProjectRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 项目仓储实现类
 * <p>
 * 属于 infrastructure 模块 mybatis.project 子包，基于 MyBatis 实现 {@link ProjectRepository}。
 * 提供项目的增删改查功能，支持分页查询和按项目组筛选。
 * </p>
 *
 * @author Ethan Liu
 */
@Repository
public class ProjectRepositoryImpl implements ProjectRepository {
    private final ProjectMapper projectMapper;

    public ProjectRepositoryImpl(ProjectMapper projectMapper) {
        this.projectMapper = projectMapper;
    }

    /**
     * 新增项目
     * @param project
     * @return 查询结果
     */

    @Override
    public void add(Project project) {
        this.projectMapper.add(project);
    }

    /**
     * 新增项目
     * @param workflowRef
     * @return 查询结果
     */

    @Override
    public void deleteByWorkflowRef(String workflowRef) {
        this.projectMapper.deleteByWorkflowRef(workflowRef);
    }

    /**
     * 新增项目
     * @param project
     * @return 查询结果
     */

    @Override
    public void updateByWorkflowRef(Project project) {
        this.projectMapper.updateByWorkflowRef(project);
    }

    /**
     * 新增项目
     * @param id
     * @return 查询结果
     */

    @Override
    public Optional<Project> findById(String id) {
        return this.projectMapper.findById(id);
    }

    /**
     * 新增项目
     * @param name
     * @return 查询结果
     */

    @Override
    public Optional<Project> findByName(String name) {
        return this.projectMapper.findByName(name);
    }

    /**
     * 新增项目
     * @param workflowRef
     * @return 查询结果
     */

    @Override
    public Optional<Project> findByWorkflowRef(String workflowRef) {
        return this.projectMapper.findByWorkflowRef(workflowRef);
    }

    /**
     * 新增项目
     * @param ids
     * @return 查询结果
     */

    @Override
    public List<ProjectVo> findVoByIdIn(List<String> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        return this.projectMapper.findVoByIdIn(ids);
    }

    public PageInfo<Project> findAllPage(String workflowName, int pageNum, int pageSize) {
        return PageHelper.startPage(pageNum, pageSize)
                .doSelectPageInfo(() -> this.projectMapper.findAllPage(workflowName));
    }

    public List<Project> findAll() {
        return this.projectMapper.findAll();
    }

    public PageInfo<ProjectVo> findPageByGroupId(Integer pageNum, Integer pageSize, String projectGroupId, String workflowName, String sortType) {
        return PageHelper.startPage(pageNum, pageSize)
                .doSelectPageInfo(() -> this.projectMapper.findAllByGroupId(projectGroupId, workflowName, sortType));
    }
}
