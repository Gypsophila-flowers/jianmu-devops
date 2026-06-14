package dev.jianmu.oauth2.api.enumeration;

import lombok.Getter;

/**
 * 错误码枚举
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 定义OAuth2模块中所有业务异常对应的错误码和默认错误消息，
 * 每个错误码关联一条中文描述信息。
 *
 * @author huangxi
 * @create 2021-06-30 14:08
 */
public enum ErrorCodeEnum {
    /**
     * 不支持此第三方平台
     */
    NOT_SUPPORTED_THIRD_PART_PLATFORM("不支持此第三方平台"),
    /**
     * JSON解析失败
     */
    JSON_PARSE_EXCEPTION("json解析失败"),
    /**
     * 请求参数错误，获取token失败
     */
    GET_TOKEN_REQUEST_PARAMETER_ERROR("请求参数错误，获取token失败"),
    /**
     * 访问令牌错误或访问令牌不存在
     */
    ACCESS_TOKEN_DOES_NOT_EXIST("访问令牌错误或访问令牌不存在"),
    /**
     * 客户端请求错误
     */
    HTTP_CLIENT_ERROR("客户端请求错误"),
    /**
     * 服务器端请求错误
     */
    HTTP_SERVER_ERROR("服务器段请求错误"),
    /**
     * 没有权限
     */
    NO_PERMISSION("没有权限"),
    /**
     * 未知错误
     */
    UNKNOWN_ERROR("未知错误"),
    /**
     * 无登录权限
     */
    NOT_ALLOW_LOGIN("无登录权限");

    /**
     * 错误消息描述
     */
    @Getter
    private String message;

    /**
     * 枚举构造函数
     *
     * @param message 错误消息描述
     */
    ErrorCodeEnum(String message) {
        this.message = message;
    }
}
