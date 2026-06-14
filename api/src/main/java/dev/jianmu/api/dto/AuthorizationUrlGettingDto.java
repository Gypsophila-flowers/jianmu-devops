package dev.jianmu.api.dto;

import dev.jianmu.oauth2.api.enumeration.ThirdPartyTypeEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

/**
 * 授权URL获取数据传输对象
 * <p>
 * 属于api模块dto包，用于获取OAuth2授权URL时传递第三方平台类型和回调地址。
 * </p>
 *
 * @author huangxi
 */
@Getter
@Setter
public class AuthorizationUrlGettingDto {
    /**
     * 第三方平台类型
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
     * 转换第三方平台类型为枚举类型
     *
     * @return 第三方平台类型枚举
     */
    public ThirdPartyTypeEnum thirdPartyType() {
        return ThirdPartyTypeEnum.valueOf(this.thirdPartyType);
    }
}
