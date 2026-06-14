package dev.jianmu.project.aggregate;

import java.util.UUID;

/**
 * Git仓库聚合根
 * <p>
 * 属于 project-core 模块，表示项目关联的 Git 仓库配置信息。
 * 包含仓库URI、分支、认证凭据、是否克隆全部分支以及DSL文件路径等属性。
 * </p>
 *
 * @author Ethan Liu
 * @create 2021-05-12 16:02
 */
public class GitRepo {

    /** Git仓库唯一标识 */
    private String id = UUID.randomUUID().toString().replace("-", "");
    /** Git仓库访问地址 */
    private String uri;
    /** Git仓库认证凭据 */
    private Credential credential;
    /** Git仓库分支名称 */
    private String branch;
    /** 是否克隆全部分支 */
    private boolean isCloneAllBranches = false;
    /** DSL文件在仓库中的相对路径 */
    private String dslPath;

    /**
     * 设置Git仓库ID
     *
     * @param id Git仓库唯一标识
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * 获取Git仓库ID
     *
     * @return Git仓库唯一标识
     */
    public String getId() {
        return id;
    }

    /**
     * 获取Git仓库URI
     *
     * @return 仓库访问地址
     */
    public String getUri() {
        return uri;
    }

    /**
     * 设置Git仓库URI
     *
     * @param uri 仓库访问地址
     */
    public void setUri(String uri) {
        this.uri = uri;
    }

    /**
     * 获取Git仓库认证凭据
     *
     * @return 认证凭据对象
     */
    public Credential getCredential() {
        return credential;
    }

    /**
     * 设置Git仓库认证凭据
     *
     * @param credential 认证凭据对象
     */
    public void setCredential(Credential credential) {
        this.credential = credential;
    }

    /**
     * 获取Git仓库分支名称
     *
     * @return 分支名称
     */
    public String getBranch() {
        return branch;
    }

    /**
     * 设置Git仓库分支名称
     *
     * @param branch 分支名称
     */
    public void setBranch(String branch) {
        this.branch = branch;
    }

    /**
     * 判断是否克隆全部分支
     *
     * @return true表示克隆全部分支，false表示仅克隆指定分支
     */
    public boolean isCloneAllBranches() {
        return isCloneAllBranches;
    }

    /**
     * 设置是否克隆全部分支
     *
     * @param cloneAllBranches true表示克隆全部分支，false表示仅克隆指定分支
     */
    public void setCloneAllBranches(boolean cloneAllBranches) {
        isCloneAllBranches = cloneAllBranches;
    }

    /**
     * 获取DSL文件路径
     *
     * @return DSL文件在仓库中的相对路径
     */
    public String getDslPath() {
        return dslPath;
    }

    /**
     * 设置DSL文件路径
     *
     * @param dslPath DSL文件在仓库中的相对路径
     */
    public void setDslPath(String dslPath) {
        this.dslPath = dslPath;
    }
}
