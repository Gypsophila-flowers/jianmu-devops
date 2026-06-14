package dev.jianmu.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DSL文本数据传输对象
 * <p>
 * 属于api模块dto包，用于创建和更新项目时传递DSL流程定义文本。
 * 包含DSL内容和项目组ID。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "Dsl文本Dto")
public class DslTextDto {
    /** DSL流程定义文本内容 */
    @Schema(required = true)
    @NotBlank(message = "Dsl内容不能为空")
    private String dslText;
    /** 项目组ID */
    @NotBlank(message = "项目组ID不能为空")
    @Schema(description = "项目组ID")
    private String projectGroupId;
}
