package dev.jianmu.api.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * 第三方平台类型视图对象
 * <p>
 * 属于api模块vo包，封装当前系统配置的第三方OAuth2平台类型、
 * 是否启用准入机制以及认证模式信息。
 * </p>
 *
 * @author huangxi
 */
@Getter
@Builder
@Setter
public class ThirdPartyTypeVo {
    /**
     * 第三方平台
     */
    @Schema(required = true)
    private String thirdPartyType;

    /**
     * gitRepoEntry
     */
    @Schema(required = true)
    private boolean entry;

    /**
     * authMode
     */
    @Schema(required = true)
    private String authMode;
}
