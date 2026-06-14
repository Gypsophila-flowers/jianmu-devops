package dev.jianmu.infrastructure.mybatis.project;

import dev.jianmu.infrastructure.mapper.project.TrashProjectMapper;
import dev.jianmu.project.aggregate.Project;
import dev.jianmu.project.repository.TrashProjectRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 回收站项目仓储实现类
 * <p>
 * 属于 infrastructure 模块 mybatis.project 子包，基于 MyBatis 实现 {@link TrashProjectRepository}。
 * 管理已删除但未彻底清除的项目数据，支持恢复操作。
 * </p>
 *
 * @author Daihw
 */
@Repository
public class TrashProjectRepositoryImpl implements TrashProjectRepository {
    private final TrashProjectMapper trashProjectMapper;

    public TrashProjectRepositoryImpl(TrashProjectMapper trashProjectMapper) {
        this.trashProjectMapper = trashProjectMapper;
    }

    /**
     * 新增项目
     * @param project
     * @return 查询结果
     */

    @Override
    public void add(Project project) {
        this.trashProjectMapper.add(project);
    }

    /**
     * 新增项目
     * @param workflowRef
     * @return 查询结果
     */

    @Override
    public void deleteByWorkflowRef(String workflowRef) {
        this.trashProjectMapper.deleteByWorkflowRef(workflowRef);
    }

    /**
     * 新增项目
     * @param id
     * @return 查询结果
     */

    @Override
    public Optional<Project> findById(String id) {
        return this.trashProjectMapper.findById(id);
    }
}
