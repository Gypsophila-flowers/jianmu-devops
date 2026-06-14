package dev.jianmu.oauth2.api.exception;

import dev.jianmu.oauth2.api.enumeration.ErrorCodeEnum;

/**
 * HTTP服务器端异常
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 当调用第三方平台API时发生HTTP服务器端错误（如5xx状态码）时抛出此异常。
 *
 * @author huangxi
 * @create 2022-07-06 15:41
 */
public class HttpServerException extends BaseBusinessException {
    /**
     * 构造函数，使用默认错误消息
     */
    public HttpServerException() {
        super(ErrorCodeEnum.HTTP_SERVER_ERROR);
    }

    /**
     * 构造函数，使用自定义错误消息
     *
     * @param msg 自定义错误消息
     */
    public HttpServerException(String msg) {
        super(ErrorCodeEnum.HTTP_SERVER_ERROR, msg);
    }
}
