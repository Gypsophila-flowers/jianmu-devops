package dev.jianmu.oauth2.api.impl.vo.gitee;

import lombok.Getter;

/**
 * Gitee平台组织成员值对象
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 映射Gitee平台返回的组织成员信息，包含成员在组织中的角色。
 *
 * @author Daihw
 * @create 2022/12/6 4:48 下午
 */
@Getter
public class OrgMemberVo {
    /**
     * 成员在组织中的角色（如admin、member等）
     */
    private String role;
}
