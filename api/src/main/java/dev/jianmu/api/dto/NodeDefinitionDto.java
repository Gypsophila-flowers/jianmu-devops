package dev.jianmu.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 节点定义数据传输对象
 * <p>
 * 属于api模块dto包，用于新增自定义节点定义时传递节点信息。
 * 包含节点名称、描述和DSL定义文本。
 * </p>
 *
 * @author Ethan Liu
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "NodeDefinitionDto")
public class NodeDefinitionDto {
    /** 节点定义名称 */
    @NotBlank
    private String name;
    /** 节点定义描述 */
    private String description;
    /** 节点定义DSL文本 */
    @NotBlank
    private String dsl;
}
