package dev.jianmu.oauth2.api.exception;

import dev.jianmu.oauth2.api.enumeration.ErrorCodeEnum;

/**
 * 无权限异常
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 当用户没有足够的权限访问指定资源时抛出此异常，
 * 通常在HTTP 401 Unauthorized或403 Forbidden响应时使用。
 *
 * @author huangxi
 * @create 2022-07-07 17:26
 */
public class NoPermissionException extends BaseBusinessException{
    /**
     * 构造函数，使用自定义错误消息
     *
     * @param msg 自定义错误消息
     */
    public NoPermissionException(String msg) {
        super(ErrorCodeEnum.NO_PERMISSION, msg);
    }
}
