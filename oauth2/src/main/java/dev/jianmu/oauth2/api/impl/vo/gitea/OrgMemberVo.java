package dev.jianmu.oauth2.api.impl.vo.gitea;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

/**
 * Gitea平台组织成员值对象
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 映射Gitea平台返回的组织成员权限信息，通过isAdmin字段判断成员角色。
 *
 * @author Daihw
 * @create 2022/12/6 4:48 下午
 */
@Getter
public class OrgMemberVo {
    /**
     * 是否为组织管理员
     */
    @JsonProperty("is_admin")
    private Boolean isAdmin;

    /**
     * 获取成员在组织中的角色
     * <p>
     * 根据isAdmin字段返回"admin"或"member"
     *
     * @return 角色字符串，"admin"表示管理员，"member"表示普通成员
     */
    public String getRole() {
      return isAdmin ? "admin" : "member";
   }
}
