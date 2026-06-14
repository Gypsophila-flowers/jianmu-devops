package dev.jianmu.application.dsl;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.jianmu.application.exception.DataNotFoundException;
import dev.jianmu.application.exception.DslException;
import dev.jianmu.application.query.NodeDef;
import dev.jianmu.node.definition.aggregate.NodeParameter;
import dev.jianmu.node.definition.aggregate.ShellNode;
import dev.jianmu.project.aggregate.Project;
import dev.jianmu.trigger.aggregate.WebhookAuth;
import dev.jianmu.trigger.aggregate.WebhookParameter;
import dev.jianmu.workflow.aggregate.definition.*;
import dev.jianmu.workflow.aggregate.parameter.Parameter;
import dev.jianmu.workflow.aggregate.process.FailureMode;
import lombok.extern.slf4j.Slf4j;
import org.jgrapht.alg.cycle.JohnsonSimpleCycles;
import org.jgrapht.graph.DefaultEdge;
import org.jgrapht.graph.builder.GraphTypeBuilder;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.DuplicateKeyException;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * DSL解析器
 * <p>
 * 属于application模块dsl包，负责将YAML格式的DSL文本解析为流程定义对象。
 * 核心功能包括：DSL语法校验、触发器配置解析、全局参数解析、
 * Workflow/Pipeline模式节点计算、环路检测、Shell节点处理等。
 * </p>
 *
 * @author Ethan Liu
 */
@Slf4j
public class DslParser {
    /** 触发器配置映射 */
    private Map<String, Object> trigger;
    /** 触发类型 */
    private Project.TriggerType triggerType = Project.TriggerType.MANUAL;
    /** Webhook触发器配置 */
    private Webhook webhook;
    /** Cron调度表达式 */
    private String cron;
    /** 全局配置映射 */
    private final Map<String, Object> global = new HashMap<>();
    /** Workflow模式配置映射 */
    private Map<String, Object> workflow;
    /** Pipeline模式配置映射 */
    private Map<String, Object> pipeline;
    /** 是否启用 */
    private boolean enabled = true;
    /** 是否可变 */
    private boolean mutable = false;
    /** 并发数 */
    private int concurrent = 1;
    /** 执行器标签 */
    private String tag = "";
    /** 项目名称 */
    private String name;
    /** 项目描述 */
    private String description;
    /** 原始数据 */
    @JsonProperty("raw-data")
    private String rawData;
    /** 流程类型（WORKFLOW/PIPELINE） */
    private Workflow.Type type;
    /** DSL节点列表 */
    private final List<DslNode> dslNodes = new ArrayList<>();
    /** Shell节点列表 */
    private final List<ShellNode> shellNodes = new ArrayList<>();
    /** 全局参数集合 */
    private Set<GlobalParameter> globalParameters = new HashSet<>();
    /** 缓存名称列表 */
    private List<String> caches;

    /** 节点符号表，用于节点引用关系计算 */
    private Map<String, Node> symbolTable = new HashMap<>();

    /** YAML解析器 */
    private final Yaml yaml;
    /** JSON序列化工具 */
    ObjectMapper mapper = new ObjectMapper();

    public DslParser() {
        LoaderOptions loaderOptions = new LoaderOptions();
        loaderOptions.setAllowDuplicateKeys(false);
        yaml = new Yaml(loaderOptions);
    }

    /**
     * 解析DSL文本
     *
     * @param dslText DSL文本内容
     * @return 解析后的DslParser对象
     */
    public static DslParser parse(String dslText) {
        var parser = new DslParser();
        try {
            Map<String, Object> yamlMap = parser.yaml.load(dslText);
            String yamlJson = parser.mapper.writeValueAsString(yamlMap);
            parser = parser.mapper.readValue(yamlJson, DslParser.class);
            parser.syntaxCheck();
        } catch (IOException | DuplicateKeyException e) {
            throw new DslException("DSL解析异常: " + e.getMessage());
        }
        return parser;
    }

    /**
     * 根据节点定义列表创建流程节点集合
     *
     * @param nodeDefs 节点定义列表
     * @return 流程节点集合
     */
    public Set<Node> createNodes(List<NodeDef> nodeDefs) {
        if (type.equals(Workflow.Type.WORKFLOW)) {
            return this.calculateWorkflowNodes(nodeDefs);
        } else {
            return this.calculatePipelineNodes(nodeDefs);
        }
    }

    /**
     * 获取流程步骤数
     *
     * @return 步骤数量
     */
    public int getSteps() {
        if (this.pipeline != null) {
            return this.dslNodes.size();
        } else {
            return this.dslNodes.size() - 2;
        }
    }

    /**
     * 计算环路关系
     *
     * @param node   当前节点
     * @param branch 分支对象
     * @param targetRef 目标节点引用
     */
    private void calculateLoop(Node node, Branch branch, String targetRef) {
        var target = symbolTable.get(targetRef);
        if (target.getRef().equals(node.getRef())) {
            branch.setLoop(true);
            return;
        }
        if (target instanceof End) {
            return;
        }
        target.getTargets().forEach(nextTargetRef -> this.calculateLoop(node, branch, nextTargetRef));
    }

    /**
     * 查找流程中的环路
     *
     * @param nodes 流程节点集合
     * @return 环路列表，每个环路为节点引用列表
     */
    private List<List<String>> findCycles(Set<Node> nodes) {
        var graph = GraphTypeBuilder
                .<String, DefaultEdge>directed().allowingMultipleEdges(true)
                .allowingSelfLoops(false).edgeClass(DefaultEdge.class).weighted(false)
                .buildGraph();
        nodes.forEach(node -> graph.addVertex(node.getRef()));
        nodes.stream()
                .filter(node -> !(node instanceof End))
                .forEach(node -> node.getTargets().forEach(target -> graph.addEdge(node.getRef(), target)));
        JohnsonSimpleCycles<String, DefaultEdge> johnson = new JohnsonSimpleCycles<>(graph);
        return johnson.findSimpleCycles();
    }

    /**
     * 计算Workflow模式的流程节点
     *
     * @param nodeDefs 节点定义列表
     * @return 流程节点集合
     */
    private Set<Node> calculateWorkflowNodes(List<NodeDef> nodeDefs) {
        // 创建节点
        dslNodes.forEach(dslNode -> {
            if (dslNode.getType().equals("start")) {
                var start = Start.Builder.aStart().name(dslNode.getName()).ref(dslNode.getName()).build();
                symbolTable.put(dslNode.getName(), start);
                return;
            }
            if (dslNode.getType().equals("end")) {
                var end = End.Builder.anEnd().name(dslNode.getName()).ref(dslNode.getName()).build();
                symbolTable.put(dslNode.getName(), end);
                return;
            }
            if (dslNode.getType().equals("condition")) {
                var branches = dslNode.getBranches();
                var condition = Condition.Builder.aCondition()
                        .name(dslNode.getName())
                        .ref(dslNode.getName())
                        .expression(dslNode.getExpression())
                        .branches(branches)
                        .build();
                symbolTable.put(dslNode.getName(), condition);
                return;
            }
            AsyncTask task;
            if (dslNode.getImage() != null) {
                // 创建Shell Node类型的任务节点
                task = this.createAsyncTask(dslNode);
            } else {
                // 创建任务节点
                var d = nodeDefs.stream()
                        .filter(nodeDef -> dslNode.getType().equals(nodeDef.getType()))
                        .findFirst()
                        .orElseThrow(() -> new DataNotFoundException("未找到任务定义"));
                task = this.createAsyncTask(dslNode, d);
            }
            symbolTable.put(dslNode.getName(), task);
        });
        // 添加节点引用关系
        dslNodes.forEach(dslNode -> {
            var n = symbolTable.get(dslNode.getName());
            if (n instanceof Condition) {
                for (Branch branch : dslNode.getBranches()) {
                    var target = symbolTable.get(branch.getTarget());
                    if (target == null) {
                        throw new DslException("条件网关" + dslNode.getName() + "指定的case目标: " + branch.getTarget() + "不存在");
                    } else {
                        n.addTarget(target.getRef());
                    }
                }
            }
            if (null != n) {
                dslNode.getTargets().forEach(nodeName -> {
                    var target = symbolTable.get(nodeName);
                    if (null != target) {
                        n.addTarget(target.getRef());
                    } else {
                        throw new DslException("节点" + dslNode.getName() + "指定的target: " + nodeName + "不存在");
                    }
                });
                dslNode.getSources().forEach(nodeName -> {
                    var source = symbolTable.get(nodeName);
                    if (null != source) {
                        n.addSource(source.getRef());
                    } else {
                        throw new DslException("节点" + dslNode.getName() + "指定的source: " + nodeName + "不存在");
                    }
                });
            }
        });
        // 校验并发网关上游下游语法
        symbolTable.values().forEach(node -> {
            node.getTargets().forEach(nodeName -> {
                var target = symbolTable.get(nodeName);
                if (!target.getSources().contains(node.getRef())) {
                    throw new DslException("节点" + nodeName + "未指定source: " + node.getRef());
                }
            });
            node.getSources().forEach(nodeName -> {
                var source = symbolTable.get(nodeName);
                if (!source.getTargets().contains(node.getRef())) {
                    throw new DslException("节点" + nodeName + "未指定target: " + node.getRef());
                }
            });
        });
        // 环路计算
        var nodes = new HashSet<>(symbolTable.values());
        var cycles = this.findCycles(nodes);
        cycles.forEach(cycle -> {
            cycle.forEach(nodeRef -> {
                var node = symbolTable.get(nodeRef);
                var sources = new HashSet<>(node.getSources());
                sources.retainAll(cycle);
                var targets = new HashSet<>(node.getTargets());
                targets.retainAll(cycle);
                if (sources.isEmpty() || targets.isEmpty()) {
                    log.warn("环路节点与节点上下游不匹配");
                    return;
                }
                node.addLoopPair(
                        LoopPair.Builder.aLoopPair()
                                .source(sources.iterator().next())
                                .target(targets.iterator().next())
                                .build()
                );
                // 网关分支是否为循环
                if (node instanceof Condition) {
                    for (Branch branch : ((Condition) node).getBranches()) {
                        if (cycle.contains(branch.getTarget())) {
                            branch.setLoop(true);
                        }
                    }
                }
            });
        });
        return nodes;
    }

    /**
     * 创建全局参数集合
     *
     * @param globalParam 全局参数配置对象
     */
    private void createGlobalParameters(Object globalParam) {
        if (globalParam instanceof Map) {
            this.globalParameters = ((Map<String, Object>) globalParam).entrySet().stream()
                    .filter(entry -> entry.getValue() != null)
                    .map(entry -> {
                        String type = null;
                        Object value = null;
                        if (entry.getValue() instanceof String) {
                            value = entry.getValue().toString();
                            type = "STRING";
                        }
                        if (entry.getValue() instanceof Map) {
                            value = ((Map<?, ?>) entry.getValue()).get("value");
                            type = ((Map<String, String>) entry.getValue()).get("type");
                        }
                        return GlobalParameter.Builder.aGlobalParameter()
                                .name(entry.getKey())
                                .type(type)
                                .value(value)
                                .build();
                    }).collect(Collectors.toSet());
        }
    }

    /**
     * 解析全局配置（参数、启用状态、并发数、标签、缓存）
     */
    private void createGlobal() {
        var globalParam = this.global.get("param");
        this.createGlobalParameters(globalParam);
        var enabled = this.global.get("enabled");
        if (enabled instanceof Boolean) {
            this.enabled = (Boolean) enabled;
        }
        if (enabled instanceof Map) {
            var value = ((Map<String, Object>) enabled).get("value");
            if (value instanceof Boolean) {
                this.enabled = (Boolean) value;
            }
            var mutable = ((Map<String, Object>) enabled).get("mutable");
            if (mutable instanceof Boolean) {
                this.mutable = (Boolean) mutable;
            }
        }
        var concurrent = this.global.get("concurrent");
        if (concurrent instanceof Boolean) {
            this.concurrent = (Boolean) concurrent ? 9 : 1;
        }
        if (concurrent instanceof Number) {
            this.concurrent = (int) concurrent;
        }
        var tag = this.global.get("tag");
        if (tag instanceof String) {
            this.tag = (String) tag;
        } else if (tag instanceof List) {
            List<Object> tags = (List<Object>) tag;
            this.tag = tags.stream().map(Object::toString).collect(Collectors.joining(","));
        }

        var cache = this.global.get("cache");
        if (cache instanceof String) {
            this.caches = List.of((String) cache);
        }
        if (cache instanceof List) {
            this.caches = ((List<?>) cache).stream().map(t -> (String) t).collect(Collectors.toList());
        }
    }

    /**
     * 计算Pipeline模式的流程节点
     *
     * @param nodeDefs 节点定义列表
     * @return 流程节点集合
     */
    private Set<Node> calculatePipelineNodes(List<NodeDef> nodeDefs) {
        // 创建节点
        Map<String, Node> symbolTable = new HashMap<>();
        // 添加开始节点
        var start = Start.Builder.aStart().name("Start").ref("Start").build();
        symbolTable.put("Start", start);
        // 添加结束节点
        var end = End.Builder.anEnd().name("End").ref("End").build();
        symbolTable.put("End", end);
        dslNodes.forEach(dslNode -> {
            AsyncTask task;
            if (dslNode.getImage() != null) {
                // 创建Shell Node类型的任务节点
                task = this.createAsyncTask(dslNode);
            } else {
                // 创建任务节点
                var d = nodeDefs.stream()
                        .filter(nodeDef -> dslNode.getType().equals(nodeDef.getType()))
                        .findFirst()
                        .orElseThrow(() -> new DataNotFoundException("未找到任务定义"));
                task = this.createAsyncTask(dslNode, d);
            }
            symbolTable.put(dslNode.getName(), task);
        });
        // 添加节点引用关系
        dslNodes.forEach(withCounter((i, dslNode) -> {
            var n = symbolTable.get(dslNode.getName());
            if (null != n && i == 0) {
                var startNode = symbolTable.get("Start");
                n.addSource(startNode.getRef());
                startNode.addTarget(n.getRef());
            }
            if (null != n && i == (dslNodes.size() - 1)) {
                var endNode = symbolTable.get("End");
                n.addTarget(endNode.getRef());
                endNode.addSource(n.getRef());
            }
            if (null != n && i > 0) {
                var sourceNode = dslNodes.get(i - 1);
                var source = symbolTable.get(sourceNode.getName());
                n.addSource(source.getRef());
            }
            if (null != n && i < (dslNodes.size() - 1)) {
                var targetNode = dslNodes.get(i + 1);
                var target = symbolTable.get(targetNode.getName());
                n.addTarget(target.getRef());
            }
        }));
        return new HashSet<>(symbolTable.values());
    }

    /**
     * 创建Shell类型的异步任务节点
     *
     * @param dslNode DSL节点
     * @return 异步任务节点
     */
    private AsyncTask createAsyncTask(DslNode dslNode) {
        Set<TaskParameter> taskParameters = Set.of();
        if (dslNode.getEnvironment() != null) {
            taskParameters = AsyncTask.createTaskParameters(dslNode.getEnvironment());
        }
        var taskCaches = AsyncTask.createCaches(dslNode.getCache());
        var asyncTask = AsyncTask.Builder.anAsyncTask()
                .name("Shell Node")
                .ref(dslNode.getName())
                .type(dslNode.getType())
                .taskParameters(taskParameters)
                .description("Shell Node")
                .metadata("{}")
                .taskCaches(taskCaches)
                .build();
        if (dslNode.getOnFailure() != null) {
            if (dslNode.getOnFailure().equals("suspend")) {
                asyncTask.setFailureMode(FailureMode.SUSPEND);
            }
            if (dslNode.getOnFailure().equals("ignore")) {
                asyncTask.setFailureMode(FailureMode.IGNORE);
            }
        }
        return asyncTask;
    }

    /**
     * 创建普通异步任务节点
     *
     * @param dslNode DSL节点
     * @param nodeDef 节点定义
     * @return 异步任务节点
     */
    private AsyncTask createAsyncTask(DslNode dslNode, NodeDef nodeDef) {
        this.checkNodeParamRequired(dslNode, nodeDef);
        Set<TaskParameter> taskParameters = Set.of();
        if (dslNode.getParam() != null) {
            var inputParameters = nodeDef.getInputParameters().stream()
                    .map(nodeParameter -> Map.entry(nodeParameter.getRef(), nodeParameter.getType()))
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
            taskParameters = AsyncTask.createTaskParameters(dslNode.getParam(), inputParameters);
        }
        var taskCaches = AsyncTask.createCaches(dslNode.getCache());
        var asyncTask = AsyncTask.Builder.anAsyncTask()
                .name(nodeDef.getName())
                .ref(dslNode.getName())
                .type(dslNode.getType())
                .taskParameters(taskParameters)
                .description(nodeDef.getDescription())
                .metadata(nodeDef.toJsonString())
                .taskCaches(taskCaches)
                .build();
        if (dslNode.getOnFailure() != null) {
            if (dslNode.getOnFailure().equals("suspend")) {
                asyncTask.setFailureMode(FailureMode.SUSPEND);
            }
            if (dslNode.getOnFailure().equals("ignore")) {
                asyncTask.setFailureMode(FailureMode.IGNORE);
            }
        }
        return asyncTask;
    }

    /**
     * 带计数器的Consumer包装器
     *
     * @param consumer 带索引的消费函数
     * @param <T>      元素类型
     * @return 包装后的Consumer
     */
    private static <T> Consumer<T> withCounter(BiConsumer<Integer, T> consumer) {
        AtomicInteger counter = new AtomicInteger(0);
        return item -> consumer.accept(counter.getAndIncrement(), item);
    }

    /**
     * 校验节点必填参数
     *
     * @param dslNode DSL节点
     * @param nodeDef 节点定义
     */
    private void checkNodeParamRequired(DslNode dslNode, NodeDef nodeDef) {
        nodeDef.getInputParameters().stream()
                .filter(NodeParameter::getRequired)
                .forEach(param -> {
                    var value = dslNode.getParam().keySet().stream()
                            .filter(k -> param.getRef().equals(k))
                            .findFirst()
                            .orElseThrow(() -> new DslException(dslNode.getName() + "节点的必填参数不能为空"));
                    if (value == null) {
                        throw new DslException(dslNode.getName() + "节点的必填参数不能为空");
                    }
                });
    }

    /**
     * DSL语法校验
     * <p>
     * 校验项目名称、触发器配置、全局参数、流程定义等DSL语法
     * </p>
     */
    private void syntaxCheck() {
        if (null == this.name) {
            throw new DslException("project name未设置");
        }
        this.triggerSyntaxCheck();
        this.globalParamSyntaxCheck();
        this.createGlobal();
        if (null != this.workflow) {
            this.workflowSyntaxCheck();
            this.type = Workflow.Type.WORKFLOW;
            this.workflow.forEach((key, val) -> {
                if (val instanceof Map) {
                    var dslNode = DslNode.of(key, (Map<?, ?>) val);
                    if (dslNode.getImage() != null) {
                        var shellNode = ShellNode.Builder.aShellNode()
                                .image(dslNode.getImage())
                                .environment(dslNode.getEnvironment())
                                .script(dslNode.getScript())
                                .build();
                        dslNode.setType("shell:" + shellNode.getId());
                        shellNodes.add(shellNode);
                    }
                    dslNodes.add(dslNode);
                }
            });
            return;
        }
        if (null != this.pipeline) {
            this.pipelineSyntaxCheck();
            this.type = Workflow.Type.PIPELINE;
            this.pipeline.forEach((key, val) -> {
                if (val instanceof Map) {
                    var dslNode = DslNode.of(key, (Map<?, ?>) val);
                    if (dslNode.getImage() != null) {
                        var shellNode = ShellNode.Builder.aShellNode()
                                .image(dslNode.getImage())
                                .environment(dslNode.getEnvironment())
                                .script(dslNode.getScript())
                                .build();
                        dslNode.setType("shell:" + shellNode.getId());
                        shellNodes.add(shellNode);
                    }
                    dslNodes.add(dslNode);
                }
            });
            return;
        }
        throw new DslException("workflow或pipeline未设置");
    }

    /**
     * 触发器语法校验
     * <p>
     * 校验Cron和Webhook触发器的配置语法
     * </p>
     */
    private void triggerSyntaxCheck() {
        if (this.trigger == null) {
            return;
        }
        var triggerType = this.trigger.get("type");
        if (!(triggerType instanceof String)) {
            throw new IllegalArgumentException("trigger type配置错误");
        }
        if (triggerType.equals("cron")) {
            var schedule = this.trigger.get("schedule");
            if (!(schedule instanceof String)) {
                throw new IllegalArgumentException("schedule未配置");
            }
            this.triggerType = Project.TriggerType.CRON;
            this.cron = (String) schedule;
        }
        if (triggerType.equals("webhook")) {
            var param = this.trigger.get("param");
            var auth = this.trigger.get("auth");
            var only = this.trigger.get("only");
            var webhookBuilder = Webhook.builder();
            if (only instanceof String) {
                if (!this.isEl((String) only)) {
                    throw new IllegalArgumentException("only表达式格式错误");
                }
                webhookBuilder.only((String) only);
            }
            if (auth instanceof Map) {
                var token = ((Map<?, ?>) auth).get("token");
                var value = ((Map<?, ?>) auth).get("value");
                if (token instanceof String && value instanceof String) {
                    if (this.isSecret((String) value) == null) {
                        throw new IllegalArgumentException("token值应为密钥参数类型");
                    }
                    webhookBuilder.auth(
                            WebhookAuth.Builder.aWebhookAuth()
                                    .token((String) token)
                                    .value((String) value)
                                    .build()
                    );
                } else {
                    throw new IllegalArgumentException("token格式不正确");
                }
            }
            if (param instanceof List) {
                var names = new HashSet<>();
                var ps = ((List<?>) param).stream()
                        .filter(p -> p instanceof Map)
                        .map(p -> (Map<String, Object>) p)
                        .map(p -> {
                            var name = p.get("name");
                            var type = p.get("type");
                            var exp = p.get("exp");
                            var required = p.get("required");
                            var defaultValue = p.get("default");
                            if (!(name instanceof String) || !((String) name).matches("^[a-zA-Z_][_a-zA-Z0-9]{0,29}$")) {
                                throw new DslException("Webhook参数名称以英文字母或下划线开头，支持下划线、数字、英文字母，不超过30个字符");
                            }
                            if (names.contains(name)) {
                                throw new DslException("Webhook参数名称\"" + name + "\"重复");
                            }
                            names.add(name);
                            if (!(type instanceof String)) {
                                throw new IllegalArgumentException("Webhook参数类型配置错误");
                            }
                            if (!(exp instanceof String)) {
                                throw new IllegalArgumentException("Webhook参数表达式配置错误");
                            }
                            if (required != null && !(required instanceof Boolean)) {
                                throw new IllegalArgumentException("Webhook参数是否必填配置错误");
                            }
                            Parameter<?> parameter = Parameter.Type.getTypeByName((String) type).newParameter(defaultValue);
                            return WebhookParameter.Builder.aWebhookParameter()
                                    .name((String) name)
                                    .type((String) type)
                                    .exp((String) exp)
                                    .required(required != null && (Boolean) required)
                                    .defaultVault(parameter.getValue())
                                    .build();
                        }).collect(Collectors.toList());
                webhookBuilder.param(ps);
            }
            this.webhook = webhookBuilder.build();
            this.triggerType = Project.TriggerType.WEBHOOK;
        }
    }

    /**
     * 全局参数语法校验
     * <p>
     * 校验全局参数类型（不支持SECRET）、并发数和缓存配置
     * </p>
     */
    private void globalParamSyntaxCheck() {
        var globalParam = this.global.get("param");
        if (globalParam instanceof Map) {
            ((Map<String, Object>) globalParam).forEach((k, v) -> {
                if (v instanceof Map) {
                    var type = ((Map<String, String>) v).get("type");
                    var value = ((Map<?, ?>) v).get("value");
                    var p = Parameter.Type.getTypeByName(type).newParameter(value);
                    if (Parameter.Type.SECRET == p.getType()) {
                        throw new DslException("全局参数不支持使用SECRET类型");
                    }
                }
            });
        }
        var concurrent = this.global.get("concurrent");
        if (concurrent != null && !(concurrent instanceof Boolean) && !(concurrent instanceof Number)) {
            throw new DslException("concurrent必须为大于0、小于10000的正整数");
        }
        if (concurrent instanceof Number) {
            if (!(concurrent instanceof Integer)) {
                throw new DslException("concurrent必须为大于0、小于10000的正整数");
            }
            if ((int) concurrent < 1 || (int) concurrent > 9999) {
                throw new DslException("concurrent必须为大于0、小于10000的正整数");
            }
        }

        var cache = this.global.get("cache");
        if (cache != null) {
            if (!(cache instanceof String) && !(cache instanceof List)) {
                throw new DslException("global段cache格式配置错误");
            }
            if (cache instanceof List) {
                ((List<?>) cache).forEach(v -> {
                    if (!(v instanceof String)) {
                        throw new DslException("cache名称仅支持字符串类型");
                    }
                    if (!((String) v).matches("^[a-zA-Z_][_a-zA-Z0-9]{0,29}$")) {
                        throw new DslException("cache名称以英文字母或下划线开头，支持下划线、数字、英文字母，不超过30个字符");
                    }
                });
            }
        }
    }

    /**
     * Pipeline语法校验
     * <p>
     * 校验Pipeline节点名称唯一性和节点配置
     * </p>
     */
    private void pipelineSyntaxCheck() {
        var pipe = this.pipeline;
        var treeMap = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        pipe.forEach((key, val) -> {
            if (val == null) {
                throw new DslException(key + "节点不能为空");
            }
            if (val instanceof Map) {
                this.checkPipeNode(key, (Map<?, ?>) val);
            }
            treeMap.put(key, val);
        });
        if (this.pipeline.size() != treeMap.size()) {
            throw new DslException("节点名称不能重复（不区分大小写）");
        }
    }

    /**
     * 校验Pipeline节点配置
     *
     * @param nodeName 节点名称
     * @param node     节点配置映射
     */
    private void checkPipeNode(String nodeName, Map<?, ?> node) {
        // 验证保留关键字
        // TODO 待删除
        if (nodeName.equals("event")) {
            throw new DslException("节点名称不能使用event");
        }
        if (nodeName.equals("global")) {
            throw new DslException("节点名称不能使用global");
        }
        if (nodeName.equalsIgnoreCase("start")) {
            throw new DslException("节点名称不能使用" + nodeName);
        }
        if (nodeName.equalsIgnoreCase("end")) {
            throw new DslException("节点名称不能使用" + nodeName);
        }
       this.checkNodeCache(nodeName, node);

        // 如果为Shell Node，不校验type
        var image = node.get("image");
        if (image != null) {
            this.checkShellNode(nodeName, node);
            return;
        }
        var type = node.get("type");
        if (null == type) {
            throw new DslException("Node type未设置");
        }
    }

    /**
     * 校验节点缓存配置
     *
     * @param nodeName 节点名称
     * @param node     节点配置映射
     */
    private void checkNodeCache(String nodeName, Map<?, ?> node) {
        var cache = node.get("cache");
        if (cache == null) {
            return;
        }
        if (!(cache instanceof Map)) {
            throw new DslException("节点\"" + nodeName + "\"缓存格式配置错误");
        }
        var dirs = new HashSet<String>();
        ((Map<?, ?>) cache).forEach((k, v) -> {
            if (this.caches == null || !this.caches.contains((String) k)) {
                throw new DslException("未定义缓存：" + k);
            }
            if (!(v instanceof String)) {
                throw new DslException("节点\"" + nodeName + "\"缓存配置错误，目录为以\"/\"开头的字符串");
            }
            if (!((String) v).matches("^[/].*")) {
                throw new DslException("节点\"" + nodeName + "\"缓存配置错误，目录为以\"/\"开头的字符串");
            }
            if (dirs.contains((String) v)) {
                throw new DslException("节点\"" + nodeName + "\"缓存配置错误，目录不能重复");
            }
            dirs.add((String) v);
        });
    }

    /**
     * Workflow语法校验
     * <p>
     * 校验Workflow节点名称唯一性和节点配置
     * </p>
     */
    private void workflowSyntaxCheck() {
        var flow = this.workflow;
        var treeMap = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        flow.forEach((key, val) -> {
            if (val instanceof Map) {
                this.checkNode(key, (Map<?, ?>) val);
            }
            treeMap.put(key, val);
        });
        if (this.workflow.size() != treeMap.size()) {
            throw new DslException("节点名称不能重复（不区分大小写）");
        }
    }

    /**
     * 校验Workflow节点配置
     *
     * @param nodeName 节点名称
     * @param node     节点配置映射
     */
    private void checkNode(String nodeName, Map<?, ?> node) {
        this.checkNodeCache(nodeName, node);
        // 如果为Shell Node，不校验type
        var image = node.get("image");
        if (image != null) {
            this.checkShellNode(nodeName, node);
            return;
        }
        var type = node.get("type");
        if (null == type) {
            throw new DslException("Node type未设置");
        }
        if (type.equals("start")) {
            this.checkStart(node);
            return;
        }
        if (type.equals("end")) {
            this.checkEnd(node);
            return;
        }
        if (type.equals("condition")) {
            this.checkCondition(node);
            return;
        }
        // 验证保留关键字
        if (nodeName.equals("event")) {
            throw new DslException("节点名称不能使用event");
        }
        if (nodeName.equals("global")) {
            throw new DslException("节点名称不能使用global");
        }
        this.checkTask(nodeName, node);
    }

    /**
     * 校验任务节点配置
     *
     * @param nodeName 节点名称
     * @param node     节点配置映射
     */
    private void checkTask(String nodeName, Map<?, ?> node) {
        var sources = node.get("sources");
        var targets = node.get("targets");
        if (!(sources instanceof List) || ((List<?>) sources).isEmpty()) {
            throw new DslException("任务节点" + nodeName + "：sources未设置");
        }
        if (!(targets instanceof List) || ((List<?>) targets).isEmpty()) {
            throw new DslException("任务节点" + nodeName + "：targets未设置");
        }
    }

    /**
     * 校验条件网关节点配置
     *
     * @param node 节点配置映射
     */
    private void checkCondition(Map<?, ?> node) {
        var expression = node.get("expression");
        var cases = node.get("cases");
        var targets = node.get("targets");
        if (null == expression) {
            throw new DslException("条件网关expression未设置");
        }
        if (!(cases instanceof Map<?, ?>)) {
            throw new DslException("条件网关cases未设置");
        }
        if (((Map<?, ?>) cases).size() != 2) {
            throw new DslException("cases数量错误");
        }
        if (null != targets) {
            throw new DslException("条件网关节点无需设置targets");
        }
        var t = ((Map<?, ?>) cases).get("true");
        var f = ((Map<?, ?>) cases).get("false");
        if (t == null || f == null) {
            throw new DslException("条件网关case设置错误");
        }
    }

    /**
     * 校验结束节点配置
     *
     * @param node 节点配置映射
     */
    private void checkEnd(Map<?, ?> node) {
        var sources = node.get("sources");
        if (!(sources instanceof List)) {
            throw new DslException("结束节点sources未设置");
        }
    }

    /**
     * 校验开始节点配置
     *
     * @param node 节点配置映射
     */
    private void checkStart(Map<?, ?> node) {
        var targets = node.get("targets");
        if (!(targets instanceof List)) {
            throw new DslException("开始节点targets未设置");
        }
    }

    /**
     * 校验Shell节点配置
     *
     * @param nodeName 节点名称
     * @param node     节点配置映射
     */
    private void checkShellNode(String nodeName, Map<?, ?> node) {
        var script = node.get("script");
        if (script == null) {
            return;
        }
        if (!(script instanceof List) && !(script instanceof String)) {
            throw new DslException("节点 " + nodeName + " 的script参数必须为数组或字符串类型");
        }
    }

    /**
     * 判断字符串是否为EL表达式
     *
     * @param paramValue 参数值
     * @return 是否为EL表达式
     */
    private boolean isEl(String paramValue) {
        Pattern pattern = Pattern.compile("^\\(.*\\)$");
        Matcher matcher = pattern.matcher(paramValue);
        return matcher.lookingAt();
    }

    /**
     * 判断字符串是否为密钥表达式
     *
     * @param paramValue 参数值
     * @return 密钥标识字符串，若不是密钥表达式则返回null
     */
    private String isSecret(String paramValue) {
        Pattern pattern = Pattern.compile("^\\(\\(([a-zA-Z0-9_-]+\\.+[a-zA-Z0-9_-]+)\\)\\)$");
        Matcher matcher = pattern.matcher(paramValue);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    /**
     * 获取所有异步任务的类型集合
     *
     * @return 异步任务类型集合
     */
    public Set<String> getAsyncTaskTypes() {
        return dslNodes.stream()
                .map(DslNode::getType)
                .filter(type -> !type.equals("start"))
                .filter(type -> !type.equals("end"))
                .filter(type -> !type.equals("condition"))
                .filter(type -> !type.startsWith("shell:"))
                .map(type -> {
                    String[] strings = type.split(":");
                    if (strings.length == 1) {
                        return type + ":latest";
                    }
                    return type;
                })
                .collect(Collectors.toSet());
    }

    public Project.TriggerType getTriggerType() {
        return triggerType;
    }

    public String getCron() {
        return cron;
    }

    public Map<String, Object> getTrigger() {
        return trigger;
    }

    public Webhook getWebhook() {
        return webhook;
    }

    public Map<String, Object> getGlobal() {
        return global;
    }

    public Map<String, Object> getWorkflow() {
        return workflow;
    }

    public Map<String, Object> getPipeline() {
        return pipeline;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public boolean isMutable() {
        return mutable;
    }

    public int getConcurrent() {
        return concurrent;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Workflow.Type getType() {
        return type;
    }

    public List<DslNode> getDslNodes() {
        return dslNodes;
    }

    public List<ShellNode> getShellNodes() {
        return shellNodes;
    }

    public Set<GlobalParameter> getGlobalParameters() {
        return globalParameters;
    }

    public String getTag() {
        return tag;
    }

    public List<String> getCaches() {
        return caches;
    }
}
