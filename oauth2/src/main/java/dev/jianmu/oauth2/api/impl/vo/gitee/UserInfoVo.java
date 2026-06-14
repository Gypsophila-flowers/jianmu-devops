package dev.jianmu.oauth2.api.impl.vo.gitee;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.jianmu.oauth2.api.exception.JsonParseException;
import dev.jianmu.oauth2.api.vo.IUserInfoVo;
import lombok.Getter;
import lombok.Setter;

/**
 * Gitee平台用户信息值对象
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 实现IUserInfoVo接口，映射Gitee平台返回的用户信息数据结构，
 * 包括用户ID、登录名、昵称、头像URL等完整的Gitee用户信息。
 *
 * @author huangxi
 * @create 2021-06-30 14:08
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserInfoVo implements IUserInfoVo {
    /**
     * 用户ID
     */
    @JsonProperty("id")
    private Integer _id;

    /**
     * 用户登录名
     */
    private String login;

    /**
     * 用户昵称
     */
    private String name;

    /**
     * 用户头像URL
     */
    @JsonProperty("avatar_url")
    private String avatarUrl;

    /**
     * 用户API地址
     */
    private String url;

    /**
     * 用户主页URL
     */
    @JsonProperty("html_url")
    private String htmlUrl;

    /**
     * 用户备注
     */
    private String remark;

    /**
     * 粉丝列表URL
     */
    @JsonProperty("followers_url")
    private String followersUrl;

    /**
     * 关注列表URL
     */
    @JsonProperty("following_url")
    private String followingUrl;

    /**
     * Gist列表URL
     */
    @JsonProperty("gists_url")
    private String gistsUrl;

    /**
     * 星标项目URL
     */
    @JsonProperty("starred_url")
    private String starredUrl;

    /**
     * 订阅列表URL
     */
    @JsonProperty("subscriptions_url")
    private String subscriptionsUrl;

    /**
     * 组织列表URL
     */
    @JsonProperty("organizations_url")
    private String organizationsUrl;

    /**
     * 仓库列表URL
     */
    @JsonProperty("repos_url")
    private String reposUrl;

    /**
     * 事件列表URL
     */
    @JsonProperty("events_url")
    private String eventsUrl;

    /**
     * 接收事件列表URL
     */
    @JsonProperty("received_events_url")
    private String received_eventsUrl;

    /**
     * 用户类型
     */
    private String type;

    /**
     * 用户博客地址
     */
    private String blog;

    /**
     * 用户微博账号
     */
    private String weibo;

    /**
     * 用户个人简介
     */
    private String bio;

    /**
     * 公开仓库数量
     */
    @JsonProperty("public_repos")
    private String publicRepos;

    /**
     * 公开Gist数量
     */
    @JsonProperty("public_gists")
    private String publicGists;

    /**
     * 粉丝数量
     */
    private String followers;

    /**
     * 关注数量
     */
    private String following;

    /**
     * 星标数量
     */
    private String stared;

    /**
     * 关注仓库数量
     */
    private String watched;

    /**
     * 账号创建时间
     */
    @JsonProperty("created_at")
    private String createdAt;

    /**
     * 账号更新时间
     */
    @JsonProperty("updated_at")
    private String updatedAt;

    /**
     * 用户邮箱
     */
    private String email;

    /**
     * 获取用户ID
     *
     * @return 用户ID的字符串形式
     */
    @Override
    @JsonIgnore
    public String getId() {
        return String.valueOf(this._id);
    }

    /**
     * 获取用户头像URL
     *
     * @return 用户头像URL
     */
    @Override
    public String getAvatarUrl() {
        return this.avatarUrl;
    }

    /**
     * 获取用户昵称
     *
     * @return 用户昵称（name字段）
     */
    @Override
    public String getNickname() {
        return this.name;
    }

    /**
     * 获取用户登录名
     *
     * @return 用户登录名
     */
    @Override
    public String getUsername() {
        return this.login;
    }

    /**
     * 将用户信息序列化为JSON字符串
     *
     * @return 用户信息的JSON字符串表示
     * @throws JsonParseException JSON序列化失败时抛出
     */
    @Override
    public String getData() {
        ObjectMapper mapper = new ObjectMapper();
        try {
            return mapper.writeValueAsString(this);
        } catch (JsonProcessingException e) {
            throw new JsonParseException();
        }
    }
}
