package dev.jianmu.oauth2.api.vo;

import java.util.List;

/**
 * 分支信息值对象接口
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 定义了OAuth2认证后获取的第三方平台仓库分支信息的统一抽象，
 * 各平台分别实现此接口以适配不同的分支数据结构。
 */
public interface IBranchesVo {
    /**
     * 获取所有分支名称列表
     *
     * @return 分支名称列表
     */
    List<String> getBranchNames();
}
