package dev.jianmu.oauth2.api.impl.vo.gitlink;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.jianmu.oauth2.api.config.OAuth2Properties;
import dev.jianmu.oauth2.api.utils.ApplicationContextUtils;
import dev.jianmu.oauth2.api.vo.IUserInfoVo;
import lombok.Getter;
import lombok.Setter;

/**
 * Gitlink平台用户信息值对象
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 实现IUserInfoVo接口，映射Gitlink平台返回的用户信息数据结构，
 * 包括用户ID、用户名、昵称、头像等信息。
 *
 * @author huangxi
 * @create 2021-06-30 14:08
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserInfoVo implements IUserInfoVo {
    /**
     * 用户昵称
     */
    @JsonProperty("username")
    private String username_;

    /**
     * 用户登录名
     */
    private String login;

    /**
     * 用户头像相对路径
     */
    @JsonProperty("image_url")
    private String imageUrl;

    /**
     * 是否为管理员
     */
    private boolean admin;

    /**
     * 用户ID
     */
    @JsonProperty("user_id")
    private long userId;

    /**
     * 获取用户ID
     *
     * @return 用户ID的字符串形式
     */
    @Override
    public String getId() {
        return String.valueOf(this.userId);
    }

    /**
     * 获取用户头像URL，拼接Gitlink基础地址和图片路径
     *
     * @return 完整的用户头像URL
     */
    @Override
    public String getAvatarUrl() {
        return ApplicationContextUtils.getBean(OAuth2Properties.class).getGitlink().getBaseUrl() + this.imageUrl;
    }

    /**
     * 获取用户昵称
     *
     * @return 用户昵称
     */
    @Override
    public String getNickname() {
        return this.username_;
    }

    /**
     * 获取用户登录名
     *
     * @return 用户登录名
     */
    @Override
    @JsonIgnore
    public String getUsername() {
        return this.login;
    }
}
