package dev.jianmu.oauth2.api.impl.vo.gitlab;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

/**
 * GitLab平台组织成员值对象
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 映射GitLab平台返回的组织成员信息，包含成员在组织中的访问级别。
 *
 * @author Daihw
 * @create 2022/12/6 4:48 下午
 */
@Getter
public class OrgMemberVo {
    /**
     * 成员在组织中的访问级别（10=Guest, 20=Reporter, 30=Developer, 40=Maintainer, 50=Owner）
     */
    @JsonProperty(value = "access_level")
    private Integer accessLevel;
}
