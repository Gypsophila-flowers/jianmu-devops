package dev.jianmu.oauth2.api.impl.vo.gitee;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.jianmu.oauth2.api.vo.IRepoVo;
import lombok.*;

/**
 * Gitee平台仓库信息值对象
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 实现IRepoVo接口，映射Gitee平台返回的仓库信息数据结构，
 * 包括仓库ID、全名和默认分支。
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
     * 仓库ID
     */
    @JsonProperty("id")
    private long _id;
    /**
     * 仓库全名（格式：owner/repo）
     */
    @JsonProperty("full_name")
    private String fullName;
    /**
     * 默认分支名称
     */
    @JsonProperty("default_branch")
    private String _defaultBranch;

    /**
     * 获取仓库ID
     *
     * @return 仓库ID的字符串形式
     */
    @Override
    @JsonIgnore
    public String getId() {
        return String.valueOf(this._id);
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
}
