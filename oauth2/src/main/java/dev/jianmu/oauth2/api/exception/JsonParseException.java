package dev.jianmu.oauth2.api.exception;


import dev.jianmu.oauth2.api.enumeration.ErrorCodeEnum;

/**
 * JSON解析异常
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 当JSON序列化或反序列化失败时抛出此异常，
 * 通常在解析第三方平台API响应数据时发生。
 *
 * @author huangxi
 * @create 2021-06-30 14:08
 */
public class JsonParseException extends BaseBusinessException {
    /**
     * 构造函数，使用默认错误消息
     */
    public JsonParseException() {
        super(ErrorCodeEnum.JSON_PARSE_EXCEPTION);
    }

    /**
     * 构造函数，使用自定义错误消息
     *
     * @param msg 自定义错误消息
     */
    public JsonParseException(String msg) {
        super(ErrorCodeEnum.JSON_PARSE_EXCEPTION, msg);
    }
}
