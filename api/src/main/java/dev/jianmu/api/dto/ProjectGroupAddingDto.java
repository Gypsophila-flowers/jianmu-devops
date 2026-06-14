package dev.jianmu.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 项目组添加项目数据传输对象
 * <p>
 * 属于api模块dto包，用于向项目组中批量添加项目。
 * 包含目标项目组ID和待添加的项目ID列表。
 * </p>
 *
 * @author Daihw
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "项目添加项目Dto")
public class ProjectGroupAddingDto {
    /** 目标项目组ID */
    @Schema(description = "项目组ID", required = true)
    @NotNull(message = "项目组ID不能为空")
    private String projectGroupId;

    /** 待添加的项目ID列表 */
    @Schema(description = "项目ID集合", required = true)
    @NotNull(message = "项目ID集合不能为空")
    private List<String> projectIds;
}
