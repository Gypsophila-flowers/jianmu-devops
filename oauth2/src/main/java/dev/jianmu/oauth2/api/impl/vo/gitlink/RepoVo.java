package dev.jianmu.oauth2.api.impl.vo.gitlink;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.jianmu.oauth2.api.vo.IRepoVo;
import lombok.*;

/**
 * Gitlink平台仓库信息值对象
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 实现IRepoVo接口，映射Gitlink平台返回的仓库详细信息数据结构，
 * 包括仓库ID、名称、所有者、默认分支、权限等完整仓库信息。
 *
 * @author huangxi
 * @create 2022-07-06 15:15
 */
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class RepoVo implements IRepoVo {
    /**
     * 响应消息
     */
    private String message;
    /**
     * 仓库标识符
     */
    private String identifier;
    /**
     * 仓库名称
     */
    private String name;
    /**
     * 项目ID
     */
    @JsonProperty("project_id")
    private int projectId;
    /**
     * 仓库ID
     */
    @JsonProperty("repo_id")
    private int repoId;
    /**
     * Issue数量
     */
    @JsonProperty("issues_count")
    private int issuesCount;
    /**
     * 合并请求数量
     */
    @JsonProperty("pull_requests_count")
    private int pullRequestsCount;
    /**
     * 项目标识符
     */
    @JsonProperty("project_identifier")
    private String projectIdentifier;
    /**
     * 点赞数量
     */
    @JsonProperty("praises_count")
    private int praisesCount;
    /**
     * Fork数量
     */
    @JsonProperty("forked_count")
    private int forkedCount;
    /**
     * 关注者数量
     */
    @JsonProperty("watchers_count")
    private int watchersCount;
    /**
     * 版本数量
     */
    @JsonProperty("versions_count")
    private int versionsCount;
    /**
     * 已发布版本数量
     */
    @JsonProperty("version_releases_count")
    private int versionReleasesCount;
    /**
     * 已发行版本数量
     */
    @JsonProperty("version_releasesed_count")
    private int versionReleasesedCount;
    /**
     * 贡献者数量
     */
    @JsonProperty("contributor_users_count")
    private int contributorUsersCount;
    /**
     * 仓库权限
     */
    private String permission;
    /**
     * 镜像URL
     */
    @JsonProperty("mirror_url")
    private String mirrorUrl;
    /**
     * 是否为镜像仓库
     */
    private boolean mirror;
    /**
     * 仓库类型
     */
    private int type;
    /**
     * 是否开启DevOps
     */
    @JsonProperty("open_devops")
    private boolean openDevops;
    /**
     * 镜像状态
     */
    @JsonProperty("mirror_status")
    private int mirrorStatus;
    /**
     * 镜像编号
     */
    @JsonProperty("mirror_num")
    private int mirrorNum;
    /**
     * 是否首次同步
     */
    @JsonProperty("first_sync")
    private boolean firstSync;
    /**
     * 是否已关注
     */
    private boolean watched;
    /**
     * 是否已点赞
     */
    private boolean praised;
    /**
     * 响应状态码
     */
    private int status;
    /**
     * Fork来源项目ID
     */
    @JsonProperty("forked_from_project_id")
    private String forkedFromProjectId;
    /**
     * 仓库大小
     */
    private String size;
    /**
     * SSH克隆URL
     */
    @JsonProperty("ssh_url")
    private String sshUrl;
    /**
     * HTTPS克隆URL
     */
    @JsonProperty("clone_url")
    private String cloneUrl;
    /**
     * 默认分支名称
     */
    @JsonProperty("default_branch")
    private String _defaultBranch;
    /**
     * 是否为空仓库
     */
    private boolean empty;
    /**
     * 仓库全名（格式：owner/repo）
     */
    @JsonProperty("full_name")
    private String fullName;
    /**
     * 是否为私有仓库
     */
    @JsonProperty("private")
    private boolean _private;
    /**
     * 仓库作者信息
     */
    private AuthorVo author;

    /**
     * 获取仓库ID
     *
     * @return 项目ID的字符串形式
     */
    @Override
    public String getId() {
        return String.valueOf(this.projectId);
    }

    /**
     * 获取仓库所有者
     *
     * @return 仓库所有者名称（从fullName中提取）
     */
    @Override
    public String getOwner() {
        return this.fullName.split("/")[0];
    }

    /**
     * 获取仓库名称
     *
     * @return 仓库名称（从fullName中提取）
     */
    @Override
    public String getRepo() {
        return this.fullName.split("/")[1];
    }

    /**
     * 获取仓库默认分支
     *
     * @return 默认分支名称
     */
    @Override
    public String getDefaultBranch() {
        return this._defaultBranch;
    }

    /**
     * 仓库作者信息内部类
     * <p>
     * 表示Gitlink平台仓库作者/所有者的基本信息
     */
    @Setter
    @Getter
    public static class AuthorVo {
        /**
         * 作者ID
         */
        private int id;
        /**
         * 作者登录名
         */
        private String login;
        /**
         * 作者类型
         */
        private String type;
        /**
         * 作者名称
         */
        private String name;
        /**
         * 作者头像URL
         */
        private String image_url;
    }
}
