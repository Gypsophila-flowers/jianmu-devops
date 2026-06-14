package dev.jianmu.infrastructure.mybatis.project;

import dev.jianmu.infrastructure.mapper.project.ProjectLastExecutionMapper;
import dev.jianmu.project.aggregate.ProjectLastExecution;
import dev.jianmu.project.repository.ProjectLastExecutionRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 项目最近执行记录仓储实现类
 * <p>
 * 属于 infrastructure 模块 mybatis.project 子包，基于 MyBatis 实现 {@link ProjectLastExecutionRepository}。
 * 管理项目最近一次执行的状态信息。
 * </p>
 *
 * @author Daihw
 */
@Repository
public class ProjectLastExecutionRepositoryImpl implements ProjectLastExecutionRepository {
    private final ProjectLastExecutionMapper projectLastExecutionMapper;

    public ProjectLastExecutionRepositoryImpl(ProjectLastExecutionMapper projectLastExecutionMapper) {
        this.projectLastExecutionMapper = projectLastExecutionMapper;
    }

    /**
     * 新增项目
     * @param projectLastExecution
     * @return 查询结果
     */

    @Override
    public void add(ProjectLastExecution projectLastExecution) {
        this.projectLastExecutionMapper.add(projectLastExecution);
    }

    /**
     * 新增项目
     * @param projectLastExecution
     * @return 查询结果
     */

    @Override
    public void update(ProjectLastExecution projectLastExecution) {
        this.projectLastExecutionMapper.update(projectLastExecution);
    }

    /**
     * 新增项目
     * @param workflowRef
     * @return 查询结果
     */

    @Override
    public void deleteByRef(String workflowRef) {
        this.projectLastExecutionMapper.deleteByRef(workflowRef);
    }

    /**
     * 新增项目
     * @param workflowRef
     * @return 查询结果
     */

    @Override
    public Optional<ProjectLastExecution> findByRef(String workflowRef) {
        return this.projectLastExecutionMapper.findByRef(workflowRef);
    }

}
