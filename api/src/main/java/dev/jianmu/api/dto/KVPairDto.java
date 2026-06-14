package dev.jianmu.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 密钥键值对数据传输对象
 * <p>
 * 属于api模块dto包，用于创建密钥键值对时传递键名和值。
 * 键名只允许数字、英文字母和下划线。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "键值对Dto")
public class KVPairDto {
    /** 密钥名称 */
    @Schema(required = true)
    @NotBlank(message = "密钥名称不能为空")
    @Pattern(regexp = "^\\w+$", message = "密钥名称只能输入由数字、26个英文字母或者下划线组成的字符串")
    private String key;
    /** 密钥值 */
    @Schema(required = true)
    @NotBlank(message = "密钥值不能为空")
    private String value;
}
