package dev.jianmu.application.query;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.jianmu.application.exception.OutputParamNotFoundException;
import dev.jianmu.node.definition.aggregate.NodeParameter;
import lombok.Builder;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 节点定义
 * <p>
 * 属于application模块query包，表示流程节点的定义信息。
 * 包含节点名称、描述、图标、归属信息、输入输出参数、结果文件、
 * Shell节点配置（镜像和脚本）等。
 * </p>
 *
 * @author Ethan Liu
 */
@Getter
@Builder
@Slf4j
public class NodeDef {
    /** 节点名称 */
    private final String name;
    /** 节点描述 */
    private final String description;
    /** 节点图标 */
    private final String icon;
    /** 归属者名称 */
    private final String ownerName;
    /** 归属者类型 */
    private final String ownerType;
    /** 归属者引用 */
    private final String ownerRef;
    /** 创建者名称 */
    private final String creatorName;
    /** 创建者引用 */
    private final String creatorRef;
    /** 源码链接 */
    private final String sourceLink;
    /** 文档链接 */
    private final String documentLink;
    /** 节点类型 */
    private final String type;
    /** Worker类型 */
    private final String workerType;
    /** 输入参数列表 */
    @JsonIgnore
    private final List<NodeParameter> inputParameters;
    /** 输出参数列表 */
    @JsonIgnore
    private final List<NodeParameter> outputParameters;
    /** 结果文件路径 */
    @JsonIgnore
    private final String resultFile;
    /** 节点规格定义 */
    @JsonIgnore
    private final String spec;
    /** Shell节点镜像名称 */
    @JsonIgnore
    private final String image;
    /** Shell节点命令列表 */
    @JsonIgnore
    private final List<String> script;

    /**
     * 匹配输出参数
     * <p>
     * 根据参数映射表匹配节点的输出参数，必填参数为空时抛出异常
     * </p>
     *
     * @param parameterMap 参数映射表
     * @return 匹配到的输出参数列表
     * @throws OutputParamNotFoundException 当必填输出参数为空时抛出
     */
    public List<NodeParameter> matchedOutputParameters(Map<String, Object> parameterMap) {
        var nodeParameters = new ArrayList<NodeParameter>();
        outputParameters.forEach(nodeParameter -> {
            if (nodeParameter.getRequired() && parameterMap.get(nodeParameter.getRef()) == null) {
                throw new OutputParamNotFoundException(name + "节点的必填输出参数" + nodeParameter.getRef() + "为空");
            }
            if (parameterMap.get(nodeParameter.getRef()) != null) {
                nodeParameters.add(nodeParameter);
            }
        });
        return nodeParameters;
    }

    /**
     * 将节点定义序列化为JSON字符串
     *
     * @return JSON字符串
     * @throws RuntimeException 当序列化失败时抛出
     */
    public String toJsonString() {
        var mapper = new ObjectMapper();
        try {
            return mapper.writeValueAsString(this);
        } catch (JsonProcessingException e) {
            log.warn("节点定义Json序列化失败: {}", e.getMessage());
            throw new RuntimeException("节点定义Json序列化失败");
        }
    }
}
