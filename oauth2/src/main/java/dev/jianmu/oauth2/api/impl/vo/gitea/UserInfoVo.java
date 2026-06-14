package dev.jianmu.oauth2.api.impl.vo.gitea;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.jianmu.oauth2.api.vo.IUserInfoVo;
import lombok.Getter;
import lombok.Setter;

/**
 * Gitea平台用户信息值对象
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 实现IUserInfoVo接口，映射Gitea平台返回的用户信息数据结构，
 * 包括用户ID、用户名、全名和头像URL。
 *
 * @author huangxi
 * @create 2022-08-24 15:01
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
    @JsonProperty("username")
    private String _username;
    /**
     * 用户全名（昵称）
     */
    @JsonProperty("full_name")
    private String fullName;
    /**
     * 用户头像URL
     */
    @JsonProperty("avatar_url")
    private String avatarUrl;

    /**
     * 获取用户ID
     *
     * @return 用户ID的字符串形式
     */
    @Override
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
     * @return 用户全名（fullName字段）
     */
    @Override
    public String getNickname() {
        return this.fullName;
    }

    /**
     * 获取用户登录名
     *
     * @return 用户登录名
     */
    @Override
    public String getUsername() {
        return this._username;
    }
}
