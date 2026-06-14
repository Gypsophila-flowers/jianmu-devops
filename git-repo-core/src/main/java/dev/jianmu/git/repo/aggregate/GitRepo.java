package dev.jianmu.git.repo.aggregate;

import java.util.List;

/**
 * Git仓库聚合根
 *
 * <p>属于 git-repo-core 模块，是Git仓库领域的核心聚合根对象。
 * 负责管理Git仓库下的分支列表与流水线列表，并提供分支同步等核心业务能力。</p>
 *
 * <p>核心功能：
 * <ul>
 *   <li>维护仓库所包含的所有分支信息</li>
 *   <li>维护仓库所关联的所有流水线信息</li>
 *   <li>支持从Git平台同步分支数据，并自动处理流水线与分支的关联关系</li>
 * </ul>
 * </p>
 *
 * @author laoji
 */
public class GitRepo {

    // TODO 删除仓库时，同步删除所有流水线对应的项目

    /**
     * git仓库id
     */
    private String id;

    /**
     * 所有分支
     */
    private List<Branch> branches;

    /**
     * 所有流水线
     */
    private List<Flow> flows;

    /**
     * 同步Git仓库的分支列表
     *
     * <p>从Git平台同步最新的分支数据到当前仓库，并处理流水线与分支的关联关系：
     * 当某条流水线所关联的分支在同步后不存在时，将该流水线迁移至默认分支下。</p>
     *
     * @param branches 从Git平台获取的最新分支列表
     */
    public void syncBranches(List<Branch> branches) {
        // TODO 同步git平台仓库的分支
        // TODO 同步流水线中的分支数据，若流水线的分支不存在时，把该流水线挪到默认分支中
    }
}
