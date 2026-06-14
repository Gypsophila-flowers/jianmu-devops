package dev.jianmu.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 命名空间数据传输对象
 * <p>
 * 属于api模块dto包，用于创建密钥命名空间时传递命名空间信息。
 * 包含命名空间名称和描述，名称只允许数字、英文字母和下划线。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "命名空间Dto")
public class NamespaceDto {
    /** 命名空间名称 */
    @Schema(required = true)
    @NotBlank(message = "命名空间名称不能为空")
    @Pattern(regexp = "^\\w+$", message = "命名空间名称只能输入由数字、26个英文字母或者下划线组成的字符串")
    private String name;
    /** 命名空间描述 */
    private String description;
}
