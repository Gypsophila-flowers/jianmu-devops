package dev.jianmu.oauth2.api.exception;

/**
 * 角色不存在异常
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 当OAuth2允许登录配置中指定的组织角色不在有效角色列表中时抛出此异常，
 * 用于配置校验阶段。
 *
 * @author Daihw
 * @create 2022/12/6 3:56 下午
 */
public class RoleNotExistedException extends RuntimeException {
    /**
     * 构造函数，使用自定义错误消息
     *
     * @param message 自定义错误消息
     */
    public RoleNotExistedException(String message) {
        super(message);
    }
}
