package dev.jianmu.git.repo.aggregate;

/**
 * Git仓库分支实体
 *
 * <p>属于 git-repo-core 模块，表示Git仓库中的一个分支。
 * 记录分支名称以及该分支是否为仓库的默认分支，用于在分支同步和流水线关联时进行判断。</p>
 *
 * <p>核心功能：
 * <ul>
 *   <li>标识Git仓库中的分支名称</li>
 *   <li>标记该分支是否为默认分支，默认分支在流水线分支不存在时作为回退目标</li>
 * </ul>
 * </p>
 *
 * @author laoji
 */
public class Branch {
    /**
     * 分支名
     */
    private String name;

    /**
     * 是否默认分支
     */
    private Boolean isDefault;
}
