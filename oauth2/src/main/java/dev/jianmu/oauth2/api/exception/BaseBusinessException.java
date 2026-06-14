package dev.jianmu.oauth2.api.exception;

import dev.jianmu.oauth2.api.enumeration.ErrorCodeEnum;

/**
 * 业务异常基类
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 所有OAuth2模块自定义异常的抽象基类，封装了错误码和错误消息。
 * 子类通过指定不同的ErrorCodeEnum来表示不同类型的业务异常。
 *
 * @author huangxi
 * @create 2021-06-30 14:08
 */
public abstract class BaseBusinessException extends RuntimeException {

    /**
     * 错误码枚举
     */
    private ErrorCodeEnum errorCode;

    /**
     * 构造函数，仅指定错误码
     *
     * @param errorCode 错误码枚举
     */
    protected BaseBusinessException(ErrorCodeEnum errorCode) {
        this(errorCode, null);
    }

    /**
     * 构造函数，指定错误码和自定义消息
     *
     * @param errorCode 错误码枚举
     * @param msg       自定义错误消息，为null时使用错误码默认消息
     */
    protected BaseBusinessException(ErrorCodeEnum errorCode, String msg) {
        super(msg == null ? errorCode.getMessage() : msg);
        this.errorCode = errorCode;
    }

}
