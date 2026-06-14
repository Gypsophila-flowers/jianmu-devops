package dev.jianmu.oauth2.api.exception;

import dev.jianmu.oauth2.api.enumeration.ErrorCodeEnum;

/**
 * 未知错误异常
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 当发生无法归类的未知错误时抛出此异常，
 * 通常在第三方平台返回非预期的响应状态时使用。
 *
 * @author huangxi
 * @create 2022-07-08 10:55
 */
public class UnKnownException extends BaseBusinessException{
    /**
     * 构造函数，使用自定义错误消息
     *
     * @param msg 自定义错误消息
     */
    public UnKnownException(String msg) {
        super(ErrorCodeEnum.UNKNOWN_ERROR, msg);
    }
}
