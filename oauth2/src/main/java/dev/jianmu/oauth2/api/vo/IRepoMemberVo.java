package dev.jianmu.oauth2.api.vo;

/**
 * 仓库成员值对象接口
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 定义了OAuth2认证后获取的第三方平台仓库成员信息的统一抽象，
 * 各平台分别实现此接口以适配不同的成员数据结构。
 *
 * @author huangxi
 * @create 2022-07-07 11:47
 */
public interface IRepoMemberVo {
    /**
     * 获取成员用户名
     *
     * @return 成员的登录用户名
     */
    String getUsername();

    /**
     * 判断成员是否为仓库所有者
     *
     * @return 如果是仓库所有者返回true，否则返回false
     */
    boolean isOwner();

    /**
     * 判断成员是否为仓库管理员
     *
     * @return 如果是仓库管理员返回true，否则返回false
     */
    boolean isAdmin();
}
