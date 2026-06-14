package dev.jianmu.application.dsl;

import dev.jianmu.workflow.aggregate.definition.Branch;
import lombok.Getter;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * DSL节点定义
 * <p>
 * 属于application模块dsl包，表示DSL文本中解析出的节点信息。
 * 包含节点名称、类型、上下游关系、参数、分支表达式、Shell节点配置等。
 * </p>
 *
 * @author Ethan Liu
 */
@Getter
public class DslNode {
    /** 节点名称 */
    private String name;
    /** 节点别名 */
    private String alias;
    /** 节点类型 */
    private String type;
    /** 失败处理策略 */
    private String onFailure;
    /** 上游节点引用列表 */
    private List<String> sources;
    /** 下游节点引用列表 */
    private List<String> targets;
    /** 节点参数映射 */
    private Map<String, String> param;
    /** 条件表达式 */
    private String expression;
    /** 条件分支列表 */
    private List<Branch> branches;
    /** Shell节点镜像名称 */
    private String image;
    /** Shell节点环境变量 */
    private Map<String, String> environment;
    /** Shell节点脚本命令列表 */
    private List<String> script;
    /** 节点缓存映射 */
    private Map<String, String> cache;

    /**
     * 设置节点类型
     *
     * @param type 节点类型
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * 创建Shell类型的DSL节点
     *
     * @param nodeName 节点名称
     * @param nodeMap  节点配置映射
     * @return Shell类型的DSL节点
     */
    private static DslNode shellNode(String nodeName, Map<?, ?> nodeMap) {
        var node = new DslNode();
        node.name = nodeName;
        var alias = (String) nodeMap.get("alias");
        node.alias = alias == null ? nodeName : alias;
        setRelation(nodeMap, node);
        node.image = (String) nodeMap.get("image");
        node.onFailure = (String) nodeMap.get("on-failure");

        var environment = nodeMap.get("environment");
        if (environment instanceof Map) {
            node.environment = ((Map<?, ?>) environment)
                    .entrySet().stream()
                    .filter(entry -> entry.getValue() != null)
                    .map(entry -> Map.entry((String) entry.getKey(), entry.getValue().toString()))
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        } else {
            node.environment = Map.of();
        }
        var script = nodeMap.get("script");
        if (script instanceof List) {
            node.script = ((List<?>) script).stream().map(i -> (String) i).collect(Collectors.toList());
        } else if (script instanceof String) {
            node.script = List.of((String) script);
        } else {
            node.script = List.of();
        }

        var cache = nodeMap.get("cache");
        if (cache instanceof Map) {
            node.cache = ((Map<?, ?>) cache).entrySet().stream()
                    .filter(entry -> entry.getValue() != null)
                    .map(entry -> Map.entry((String) entry.getKey(), (String) entry.getValue()))
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,(k1, k2) -> k2, LinkedHashMap::new));
        }
        return node;
    }

    /**
     * 创建普通类型的DSL节点
     *
     * @param nodeName 节点名称
     * @param node     节点配置映射
     * @return 普通类型的DSL节点
     */
    private static DslNode normalNode(String nodeName, Map<?, ?> node) {
        var dslNode = new DslNode();
        dslNode.name = nodeName;
        var alias = (String) node.get("alias");
        dslNode.alias = alias == null ? nodeName : alias;
        dslNode.type = (String) node.get("type");
        dslNode.onFailure = (String) node.get("on-failure");
        setRelation(node, dslNode);

        var p = node.get("param");
        if (p instanceof Map) {
            dslNode.param = ((Map<?, ?>) p)
                    .entrySet().stream()
                    .filter(entry -> entry.getValue() != null)
                    .map(entry -> {
                        if (entry.getValue() instanceof String) {
                            return Map.entry((String) entry.getKey(), (String) entry.getValue());
                        }
                        var value = "(" + entry.getValue().toString() + ")";
                        return Map.entry((String) entry.getKey(), value);
                    })
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        } else {
            dslNode.param = Map.of();
        }
        var c = node.get("cases");
        if (c instanceof Map) {
            dslNode.branches = ((Map<?, ?>) c)
                    .entrySet().stream()
                    .filter(entry -> entry.getValue() != null)
                    .map(entry ->
                            Branch.Builder.aBranch()
                                    .matchedCondition(entry.getKey())
                                    .target((String) entry.getValue())
                                    .build()
                    )
                    .collect(Collectors.toList());
        } else {
            dslNode.branches = List.of();
        }
        var e = node.get("expression");
        if (e instanceof String) {
            dslNode.expression = (String) e;
        } else {
            dslNode.expression = "";
        }

        var cache = node.get("cache");
        if (cache instanceof Map) {
            dslNode.cache = ((Map<?, ?>) cache).entrySet().stream()
                    .filter(entry -> entry.getValue() != null)
                    .map(entry -> Map.entry((String) entry.getKey(), (String) entry.getValue()))
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        }
        return dslNode;
    }

    /**
     * 设置节点的上下游关系
     *
     * @param node    节点配置映射
     * @param dslNode DSL节点对象
     */
    private static void setRelation(Map<?, ?> node, DslNode dslNode) {
        var s = node.get("sources");
        if (s instanceof List) {
            dslNode.sources = ((List<?>) s).stream().map(i -> (String) i).collect(Collectors.toList());
        } else {
            dslNode.sources = List.of();
        }
        var t = node.get("targets");
        if (t instanceof List) {
            dslNode.targets = ((List<?>) t).stream().map(i -> (String) i).collect(Collectors.toList());
        } else {
            dslNode.targets = List.of();
        }
    }

    /**
     * 根据节点配置创建DSL节点
     * <p>
     * 根据是否包含image字段判断创建Shell节点还是普通节点
     * </p>
     *
     * @param nodeName 节点名称
     * @param nodeMap  节点配置映射
     * @return DSL节点对象
     */
    public static DslNode of(String nodeName, Map<?, ?> nodeMap) {
        var image = (String) nodeMap.get("image");
        if (image != null) {
            return DslNode.shellNode(nodeName, nodeMap);
        } else {
            return DslNode.normalNode(nodeName, nodeMap);
        }
    }

    private DslNode() {
    }
}
