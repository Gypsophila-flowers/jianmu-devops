package dev.jianmu.api.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

/**
 * 项目ID视图对象
 * <p>
 * 属于api模块vo包，封装创建项目后返回的项目ID。
 * </p>
 *
 * @author laoji
 */
@Getter
@Builder
@Schema(description = "项目ID值对象")
public class ProjectIdVo {
    /** 项目ID */
    @Schema(description = "项目ID", required = true)
    private final String id;
}
