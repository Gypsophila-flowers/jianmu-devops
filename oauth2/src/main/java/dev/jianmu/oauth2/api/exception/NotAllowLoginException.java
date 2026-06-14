package dev.jianmu.oauth2.api.exception;

import dev.jianmu.oauth2.api.enumeration.ErrorCodeEnum;

/**
 * 不允许登录异常
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 当用户不在允许登录的用户列表或组织角色范围内时抛出此异常，
 * 用于OAuth2登录权限控制。
 *
 * @author huangxi
 * @create 2022-07-07 17:26
 */
public class NotAllowLoginException extends BaseBusinessException{
    /**
     * 构造函数，使用默认错误消息
     */
    public NotAllowLoginException() {
        super(ErrorCodeEnum.NOT_ALLOW_LOGIN);
    }
}
