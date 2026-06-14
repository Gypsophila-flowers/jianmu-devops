package dev.jianmu.oauth2.api.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.jianmu.oauth2.api.exception.JsonParseException;

/**
 * 用户信息值对象接口
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 定义了OAuth2认证后获取的第三方平台用户信息的统一抽象，
 * 各平台（Gitee、Gitlink、GitLab、Gitea）分别实现此接口以适配不同的用户数据结构。
 */
public interface IUserInfoVo {
    /**
     * 获取用户ID
     *
     * @return 用户唯一标识
     */
    @JsonIgnore
    String getId();

    /**
     * 获取用户头像URL
     *
     * @return 用户头像的完整URL地址
     */
    @JsonIgnore
    String getAvatarUrl();

    /**
     * 获取用户昵称
     *
     * @return 用户昵称
     */
    @JsonIgnore
    String getNickname();

    /**
     * 获取用户登录名
     *
     * @return 用户登录名
     */
    @JsonIgnore
    String getUsername();

    /**
     * 将用户信息序列化为JSON字符串
     *
     * @return 用户信息的JSON字符串表示
     * @throws JsonParseException JSON序列化失败时抛出
     */
    @JsonIgnore
    default String getData() {
        ObjectMapper mapper = new ObjectMapper();
        try {
            return mapper.writeValueAsString(this);
        } catch (JsonProcessingException e) {
            throw new JsonParseException();
        }
    }
}
