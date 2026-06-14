package dev.jianmu.api.dto;

import dev.jianmu.oauth2.api.enumeration.ThirdPartyTypeEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

/**
 * OAuth2登录数据传输对象
 * <p>
 * 属于api模块dto包，用于OAuth2第三方登录认证时传递授权码、
 * 第三方平台类型、回调地址以及Git仓库信息。
 * </p>
 *
 * @author huangxi
 */
@Getter
@Setter
public class Oauth2LoggingDto {
    /**
     * 授权码
     */
    @NotBlank(message = "请输入授权码")
    private String code;

    /**
     * 第三方登录平台
     */
    @NotNull
    private String thirdPartyType;

    /**
     * 回调地址
     */
    @NotBlank(message = "回调地址不能为空")
    @Pattern(regexp = "^$|(https?)://[-A-Za-z0-9+&@#/%?=~_|!:,.;]+[-A-Za-z0-9+&@#/%=~_|]", message = "请输入正确的地址")
    private String redirectUri;

    /**
     * 仓库名
     */
    private String gitRepo;

    /**
     * 仓库所有者
     */
    private String gitRepoOwner;

    /**
     * 转换第三方平台类型为枚举类型
     *
     * @return 第三方平台类型枚举
     */
    public ThirdPartyTypeEnum thirdPartyType() {
        return ThirdPartyTypeEnum.valueOf(this.thirdPartyType);
    }
}
