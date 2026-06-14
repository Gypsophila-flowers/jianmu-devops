package dev.jianmu.infrastructure.client;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

/**
 * 节点定义版本传输对象
 * <p>
 * 属于 infrastructure 模块 client 子包，用于与注册中心通信时的节点定义版本数据传输。
 * 包含版本的参数定义和输出定义。
 * </p>
 *
 * @author Ethan Liu
 */
@NoArgsConstructor
@Data
public class NodeDefinitionVersionDto {
    /** 所有者引用 */
    private String ownerRef;
    /** 节点定义引用 */
    private String ref;
    /** 创建者名称 */
    private String creatorName;
    /** 创建者引用 */
    private String creatorRef;
    /** 版本号 */
    private String version;
    /** 版本描述 */
    private String description;
    /** 结果文件路径 */
    private String resultFile;
    /** 输入参数集合 */
    private Set<Parameter> inputParameters = new HashSet<>();
    /** 输出参数集合 */
    private Set<Parameter> outputParameters = new HashSet<>();
    /** 规格定义 */
    private String spec;
}
