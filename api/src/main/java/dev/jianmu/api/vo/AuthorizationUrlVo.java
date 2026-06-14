package dev.jianmu.api.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * OAuth2授权URL视图对象
 * <p>
 * 属于api模块vo包，封装OAuth2第三方平台的授权URL信息。
 * </p>
 *
 * @author huangxi
 */
@Getter
@Builder
@Setter
public class AuthorizationUrlVo {
    /**
     * 授权url
     */
    @Schema(required = true)
    private String authorizationUrl;
}
