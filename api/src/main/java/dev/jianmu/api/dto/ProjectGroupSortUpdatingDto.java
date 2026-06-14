package dev.jianmu.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 项目组排序修改数据传输对象
 * <p>
 * 属于api模块dto包，用于修改项目组的排序顺序。
 * 通过指定原项目组ID和目标项目组ID实现位置交换。
 * </p>
 *
 * @author Daihw
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "项目组排序修改Dto")
public class ProjectGroupSortUpdatingDto {
    /** 原项目组ID */
    @NotBlank(message = "原项目组ID不能为空")
    @Schema(required = true, description = "原项目组ID")
    private String originGroupId;

    /** 目标项目组ID */
    @NotBlank(message = "目标项目组ID不能为空")
    @Schema(required = true, description = "目标项目组ID")
    private String targetGroupId;
}
