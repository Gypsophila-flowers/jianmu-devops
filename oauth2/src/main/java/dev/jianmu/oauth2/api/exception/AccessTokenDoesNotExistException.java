package dev.jianmu.oauth2.api.exception;


import dev.jianmu.oauth2.api.enumeration.ErrorCodeEnum;

/**
 * 访问令牌不存在异常
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 当OAuth2访问令牌无效或不存在时抛出此异常，
 * 通常在获取用户信息时令牌验证失败的场景下使用。
 *
 * @author huangxi
 * @create 2021-06-30 14:08
 */
public class AccessTokenDoesNotExistException extends BaseBusinessException {
    /**
     * 构造函数，使用默认错误消息
     */
    public AccessTokenDoesNotExistException() {
        super(ErrorCodeEnum.ACCESS_TOKEN_DOES_NOT_EXIST);
    }

    /**
     * 构造函数，使用自定义错误消息
     *
     * @param msg 自定义错误消息
     */
    public  AccessTokenDoesNotExistException(String msg){
        super(ErrorCodeEnum.ACCESS_TOKEN_DOES_NOT_EXIST, msg);
    }
}
