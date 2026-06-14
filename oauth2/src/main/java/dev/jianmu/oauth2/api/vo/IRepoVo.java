package dev.jianmu.oauth2.api.vo;

/**
 * 仓库信息值对象接口
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 定义了OAuth2认证后获取的第三方平台仓库信息的统一抽象，
 * 各平台分别实现此接口以适配不同的仓库数据结构。
 *
 * @author huangxi
 * @create 2022-07-07 11:47
 */
public interface IRepoVo {
    /**
     * 获取仓库ID
     *
     * @return 仓库唯一标识
     */
    String getId();

    /**
     * 获取仓库所有者
     *
     * @return 仓库所有者名称
     */
    String getOwner();

    /**
     * 获取仓库名称
     *
     * @return 仓库名称
     */
    String getRepo();

    /**
     * 获取仓库默认分支
     *
     * @return 默认分支名称
     */
    String getDefaultBranch();
}
