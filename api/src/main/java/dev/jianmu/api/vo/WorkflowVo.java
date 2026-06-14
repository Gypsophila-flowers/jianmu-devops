package dev.jianmu.api.vo;

import dev.jianmu.workflow.aggregate.definition.GlobalParameter;
import dev.jianmu.workflow.aggregate.definition.Node;
import dev.jianmu.workflow.aggregate.definition.Workflow;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * 流程定义视图对象
 * <p>
 * 属于api模块vo包，封装流程定义的完整信息，包括名称、引用、类型、
 * 版本、节点列表、全局参数和DSL原始文本等。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "流程定义VO")
public class WorkflowVo {
    /** 流程名称 */
    private String name;
    /** 流程定义引用 */
    private String ref;
    /** 流程类型 */
    private Workflow.Type type;
    /** 流程描述 */
    private String description;
    /** 流程版本 */
    private String version;
    /** 节点集合 */
    private Set<Node> nodes;
    /** 全局参数集合 */
    private Set<GlobalParameter> globalParameters;
    /** DSL原始文本 */
    private String dslText;
}
