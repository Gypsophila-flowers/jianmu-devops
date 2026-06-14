package dev.jianmu.oauth2.api.exception;

import dev.jianmu.oauth2.api.enumeration.ErrorCodeEnum;

/**
 * HTTP客户端请求异常
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 当调用第三方平台API时发生HTTP客户端错误（如4xx状态码，非401/403）时抛出此异常。
 *
 * @author huangxi
 * @create 2022-07-06 15:41
 */
public class HttpClientException extends BaseBusinessException {
    /**
     * 构造函数，使用默认错误消息
     */
    public HttpClientException() {
        super(ErrorCodeEnum.HTTP_CLIENT_ERROR);
    }

    /**
     * 构造函数，使用自定义错误消息
     *
     * @param msg 自定义错误消息
     */
    public HttpClientException(String msg) {
        super(ErrorCodeEnum.HTTP_CLIENT_ERROR, msg);
    }
}
