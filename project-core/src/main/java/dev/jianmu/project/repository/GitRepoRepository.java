package dev.jianmu.project.repository;

import dev.jianmu.project.aggregate.GitRepo;

import java.util.Optional;

/**
 * Git仓库仓储接口
 * <p>
 * 属于 project-core 模块，定义 Git 仓库配置的持久化操作。
 * 提供 Git 仓库的增删查功能。
 * </p>
 *
 * @author Ethan Liu
 * @create 2021-05-14 14:54
 */
public interface GitRepoRepository {
    /**
     * 添加新的Git仓库配置
     *
     * @param gitRepo 要添加的Git仓库实例
     */
    void add(GitRepo gitRepo);

    /**
     * 根据ID删除Git仓库配置
     *
     * @param id Git仓库唯一标识
     */
    void deleteById(String id);

    /**
     * 根据ID查找Git仓库配置
     *
     * @param id Git仓库唯一标识
     * @return 包含Git仓库的Optional，若不存在则为空
     */
    Optional<GitRepo> findById(String id);
}
