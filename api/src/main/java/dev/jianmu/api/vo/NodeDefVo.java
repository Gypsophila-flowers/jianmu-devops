package dev.jianmu.api.vo;

import dev.jianmu.node.definition.aggregate.NodeDefinition;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 节点定义视图对象
 * <p>
 * 属于api模块vo包，封装节点定义的展示信息，包括图标、名称、所有者信息、
 * 创建者信息、类型、描述、版本列表和废弃标记等。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "节点定义VO")
public class NodeDefVo {
    /** 节点图标 */
    private String icon;
    /** 节点名称 */
    private String name;
    /** 所有者名称 */
    private String ownerName;
    /** 所有者类型 */
    private String ownerType;
    /** 所有者引用 */
    private String ownerRef;
    /** 创建者名称 */
    private String creatorName;
    /** 创建者引用 */
    private String creatorRef;
    /** 节点类型 */
    private NodeDefinition.Type type;
    /** 节点描述 */
    private String description;
    /** 节点引用 */
    private String ref;
    /** 源码链接 */
    private String sourceLink;
    /** 文档链接 */
    private String documentLink;
    /** 版本列表 */
    private List<String> versions;
    /** 是否已废弃 */
    private Boolean deprecated;
}
