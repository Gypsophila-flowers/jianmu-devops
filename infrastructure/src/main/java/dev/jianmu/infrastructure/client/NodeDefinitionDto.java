package dev.jianmu.infrastructure.client;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import dev.jianmu.node.definition.aggregate.NodeDefinition;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 节点定义传输对象
 * <p>
 * 属于 infrastructure 模块 client 子包，用于与注册中心通信时的节点定义数据传输。
 * 包含节点定义的名称、描述、图标等元数据。
 * </p>
 *
 * @author Ethan Liu
 */
@NoArgsConstructor
@Data
public class NodeDefinitionDto {
    /** 节点图标 */
    @JsonSetter(nulls = Nulls.AS_EMPTY)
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
    @JsonSetter(nulls = Nulls.AS_EMPTY)
    private String description;
    /** 节点定义引用 */
    private String ref;
    /** 源码链接 */
    private String sourceLink;
    /** 文档链接 */
    private String documentLink;
    /** 是否已废弃 */
    private Boolean deprecated;
}
