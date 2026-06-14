package dev.jianmu.git.repo.aggregate;

/**
 * 流水线实体
 *
 * <p>属于 git-repo-core 模块，表示Git仓库中与分支关联的流水线。
 * 每条流水线绑定一个项目ID和所属分支名称，用于在分支同步时维护流水线与分支的映射关系。</p>
 *
 * <p>核心功能：
 * <ul>
 *   <li>标识流水线所属的项目</li>
 *   <li>标识流水线所关联的Git分支</li>
 * </ul>
 * </p>
 *
 * @author laoji
 */
public class Flow {
    /**
     * 项目id
     */
    private String projectId;

    /**
     * 分支名
     */
    private String branchName;
}
