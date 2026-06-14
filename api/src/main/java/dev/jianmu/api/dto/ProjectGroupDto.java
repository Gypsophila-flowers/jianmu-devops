package dev.jianmu.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 项目组数据传输对象
 * <p>
 * 属于api模块dto包，用于创建和编辑项目组时传递项目组信息。
 * 包含项目组名称、描述和是否展示等属性。
 * </p>
 *
 * @author Daihw
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "项目组Dto")
public class ProjectGroupDto {
    /** 项目组名称 */
    @Schema(required = true)
    @NotBlank(message = "名称不能为空")
    private String name;
    /** 项目组描述 */
    @Size(max = 256, message = "描述不能超过256个字符")
    private String description;
    /** 是否首页展示 */
    @NotNull(message = "是否展示不能为空")
    private Boolean isShow;
}
