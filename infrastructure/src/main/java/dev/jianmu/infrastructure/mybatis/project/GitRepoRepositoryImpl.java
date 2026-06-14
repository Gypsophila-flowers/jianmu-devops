package dev.jianmu.infrastructure.mybatis.project;

import dev.jianmu.infrastructure.mapper.project.GitRepoMapper;
import dev.jianmu.project.aggregate.GitRepo;
import dev.jianmu.project.repository.GitRepoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Git 仓库仓储实现类
 * <p>
 * 属于 infrastructure 模块 mybatis.project 子包，基于 MyBatis 实现 {@link GitRepoRepository}。
 * 提供 Git 仓库配置的增删查功能。
 * </p>
 *
 * @author Ethan Liu
 */
@Repository
public class GitRepoRepositoryImpl implements GitRepoRepository {
    private final GitRepoMapper gitRepoMapper;

    public GitRepoRepositoryImpl(GitRepoMapper gitRepoMapper) {
        this.gitRepoMapper = gitRepoMapper;
    }

    /**
     * 新增项目
     * @param gitRepo
     * @return 查询结果
     */

    @Override
    public void add(GitRepo gitRepo) {
        this.gitRepoMapper.add(gitRepo);
    }

    /**
     * 新增项目
     * @param id
     * @return 查询结果
     */

    @Override
    public void deleteById(String id) {
        this.gitRepoMapper.deleteById(id);
    }

    /**
     * 新增项目
     * @param id
     * @return 查询结果
     */

    @Override
    public Optional<GitRepo> findById(String id) {
        return this.gitRepoMapper.findById(id);
    }
}
