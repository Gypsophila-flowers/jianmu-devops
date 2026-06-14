package dev.jianmu.api.vo;

import dev.jianmu.node.definition.aggregate.NodeParameter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 节点定义版本视图对象
 * <p>
 * 属于api模块vo包，封装节点定义特定版本的详细信息，包括归属信息、
 * 版本号、描述、输入输出参数、返回文件路径和镜像规格等。
 * </p>
 *
 * @author Daihw
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "节点版本Vo")
public class NodeDefVersionVo {
    /** 归属唯一标识 */
    @Schema(required = true, description = "归属唯一标识")
    private String ownerRef;
    /** 节点定义唯一标识 */
    @Schema(required = true, description = "节点定义唯一表示")
    private String ref;
    /** 创建人名称 */
    @Schema(required = true, description = "创建人名称")
    private String creatorName;
    /** 创建人唯一标识 */
    @Schema(required = true, description = "创建人唯一标识")
    private String creatorRef;
    /** 版本号 */
    @Schema(required = true, description = "版本")
    private String version;
    /** 描述 */
    @Schema(description = "描述")
    private String description;
    /** 返回文件路径 */
    @Schema(description = "返回文件路径")
    private String resultFile;
    /** 输入参数列表 */
    @Schema(description = "输入参数")
    private List<NodeParameter> inputParameters;
    /** 输出参数列表 */
    @Schema(description = "输出参数")
    private List<NodeParameter> outputParameters;
    /** 镜像相关信息 */
    @Schema(required = true, description = "镜像相关信息")
    private String spec;
}
