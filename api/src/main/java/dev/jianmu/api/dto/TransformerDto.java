package dev.jianmu.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 参数转换器数据传输对象
 * <p>
 * 属于api模块dto包，用于定义流程参数的转换规则。
 * 包含变量名称、变量类型和转换表达式。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "TransformerDto")
public class TransformerDto {
    /** 变量名称 */
    @NotBlank
    private String variableName;
    /** 变量类型 */
    @NotBlank
    private String variableType;
    /** 转换表达式 */
    @NotBlank
    private String expression;
}
