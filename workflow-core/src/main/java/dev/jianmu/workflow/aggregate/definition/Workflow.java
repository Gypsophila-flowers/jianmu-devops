package dev.jianmu.workflow.aggregate.definition;

import dev.jianmu.workflow.aggregate.AggregateRoot;
import dev.jianmu.workflow.aggregate.parameter.Parameter;
import dev.jianmu.workflow.el.EvaluationContext;
import dev.jianmu.workflow.el.EvaluationResult;
import dev.jianmu.workflow.el.Expression;
import dev.jianmu.workflow.el.ExpressionLanguage;
import dev.jianmu.workflow.event.definition.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 流程定义聚合根，属于 workflow-core 模块流程定义聚合。
 * <p>
 * 核心领域对象，表示一个完整的工作流定义，包含节点集合、全局参数、DSL文本等。
 * 负责流程节点的激活、跳过、参数计算等核心业务逻辑，通过领域事件驱动流程执行。
 * 支持两种流程类型：WORKFLOW（工作流）和 PIPELINE（流水线）。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-01-21
 */
public class Workflow extends AggregateRoot {

    /**
     * 流程类型枚举
     * <p>
     * WORKFLOW - 工作流类型
     * PIPELINE - 流水线类型
     * </p>
     */
    public enum Type {
        WORKFLOW,
        PIPELINE
    }

    /** 显示名称 */
    private String name;
    /** 唯一引用名称 */
    private String ref;
    /** 流程类型 */
    private Type type;
    /** 对应执行器标签 */
    private String tag;
    /** 缓存列表 */
    private List<String> caches;
    /** 描述 */
    private String description;
    /** 版本号，自动生成UUID */
    private final String version = UUID.randomUUID().toString().replace("-", "");
    /** 节点集合 */
    private Set<Node> nodes;
    /** 全局参数 */
    private Set<GlobalParameter> globalParameters = Set.of();
    /** DSL原始内容 */
    private String dslText;
    /** 创建时间 */
    private final LocalDateTime createdTime = LocalDateTime.now();
    /** 表达式计算服务 */
    private ExpressionLanguage expressionLanguage;
    /** 参数上下文 */
    private EvaluationContext context;

    private Workflow() {
    }

    /**
     * 设置表达式语言服务。
     *
     * @param expressionLanguage 表达式语言服务实例
     */
    public void setExpressionLanguage(ExpressionLanguage expressionLanguage) {
        this.expressionLanguage = expressionLanguage;
    }

    /**
     * 设置参数计算上下文。
     *
     * @param context 表达式计算上下文
     */
    public void setContext(EvaluationContext context) {
        this.context = context;
    }

    /**
     * 激活指定节点，根据节点类型发布不同的领域事件。
     * <p>
     * 若节点为结束节点，发布节点成功事件和流程结束事件；
     * 若节点为异步任务节点，发布异步任务激活事件；
     * 若节点为网关节点，计算目标分支并发布节点成功事件。
     * </p>
     *
     * @param triggerId 触发器ID
     * @param nodeRef   待激活节点的引用名称
     * @param version   乐观锁版本号
     */
    public void activateNode(String triggerId, String nodeRef, int version) {
        Node node = this.findNode(nodeRef);
        if (node instanceof End) {
            NodeSucceedEvent succeedEvent = NodeSucceedEvent.Builder.aNodeSucceedEvent()
                    .nodeRef(node.getRef())
                    .triggerId(triggerId)
                    .workflowRef(this.ref)
                    .workflowVersion(this.version)
                    .version(version)
                    .build();
            this.raiseEvent(succeedEvent);
            WorkflowEndEvent workflowEndEvent = WorkflowEndEvent.Builder.aWorkflowEndEvent()
                    .nodeRef(node.getRef())
                    .triggerId(triggerId)
                    .workflowRef(this.ref)
                    .workflowVersion(this.version)
                    .build();
            this.raiseEvent(workflowEndEvent);
            return;
        }
        if (node instanceof AsyncTask) {
            AsyncTaskActivatingEvent asyncTaskActivatingEvent = AsyncTaskActivatingEvent.Builder.anAsyncTaskActivatingEvent()
                    .nodeRef(node.getRef())
                    .nodeType(node.getType())
                    .triggerId(triggerId)
                    .workflowRef(this.ref)
                    .workflowVersion(this.version)
                    .version(version)
                    .build();
            this.raiseEvent(asyncTaskActivatingEvent);
            return;
        }
        if (node instanceof Gateway) {
            var branch = ((Gateway) node).calculateTarget(expressionLanguage, context);
            NodeSucceedEvent succeedEvent = NodeSucceedEvent.Builder.aNodeSucceedEvent()
                    .nodeRef(node.getRef())
                    .triggerId(triggerId)
                    .workflowRef(this.ref)
                    .workflowVersion(this.version)
                    .nextTarget(branch.getTarget())
                    .version(version)
                    .build();
            this.raiseEvent(succeedEvent);
        }
    }

    /**
     * 推进到下一个节点，根据当前节点类型发布下游节点激活或跳过事件。
     * <p>
     * 若当前节点为网关，则计算分支目标并激活对应下游节点，同时跳过其他分支节点；
     * 若当前节点为普通节点，则激活所有下游节点。
     * </p>
     *
     * @param triggerId 触发器ID
     * @param nodeRef   当前节点的引用名称
     */
    public void next(String triggerId, String nodeRef) {
        Node node = this.findNode(nodeRef);
        if (node instanceof Gateway) {
            var branch = ((Gateway) node).calculateTarget(expressionLanguage, context);
            NodeActivatingEvent activatingEvent = NodeActivatingEvent.Builder.aNodeActivatingEvent()
                    .nodeRef(branch.getTarget())
                    .triggerId(triggerId)
                    .workflowRef(this.ref)
                    .workflowVersion(this.version)
                    .sender(nodeRef)
                    .build();
            this.raiseEvent(activatingEvent);
            if (!branch.isLoop()) {
                var targets = ((Gateway) node).findNonLoopBranch().stream()
                        .filter(targetRef -> !targetRef.equals(branch.getTarget()))
                        .collect(Collectors.toList());
                targets.forEach(targetRef -> {
                    var nodeSkipEvent = NodeSkipEvent.Builder.aNodeSkipEvent()
                            .nodeRef(targetRef)
                            .triggerId(triggerId)
                            .workflowRef(this.ref)
                            .workflowVersion(this.version)
                            .sender(nodeRef)
                            .build();
                    this.raiseEvent(nodeSkipEvent);
                });
            } else {
                var targets = ((Gateway) node).findLoopBranch().stream()
                        .filter(targetRef -> !targetRef.equals(branch.getTarget()))
                        .collect(Collectors.toList());
                targets.forEach(targetRef -> {
                    var nodeSkipEvent = NodeSkipEvent.Builder.aNodeSkipEvent()
                            .nodeRef(targetRef)
                            .triggerId(triggerId)
                            .workflowRef(this.ref)
                            .workflowVersion(this.version)
                            .sender(nodeRef)
                            .build();
                    this.raiseEvent(nodeSkipEvent);
                });
            }
            return;
        }
        Set<String> nodes = node.getTargets();
        nodes.forEach(n -> {
            NodeActivatingEvent activatingEvent = NodeActivatingEvent.Builder.aNodeActivatingEvent()
                    .nodeRef(n)
                    .triggerId(triggerId)
                    .workflowRef(this.ref)
                    .workflowVersion(this.version)
                    .sender(nodeRef)
                    .build();
            this.raiseEvent(activatingEvent);
        });
    }

    /**
     * 启动流程，发布开始节点执行成功事件。
     *
     * @param triggerId 触发器ID
     */
    public void start(String triggerId) {
        Node node = this.findStart();
        NodeSucceedEvent succeedEvent = NodeSucceedEvent.Builder.aNodeSucceedEvent()
                .nodeRef(node.getRef())
                .triggerId(triggerId)
                .workflowRef(this.ref)
                .workflowVersion(this.version)
                .version(0)
                .build();
        this.raiseEvent(succeedEvent);
    }

    /**
     * 跳过指定节点，根据节点类型发布不同的领域事件。
     * <p>
     * 若节点为结束节点，发布流程结束事件；
     * 若节点为网关且存在非环回分支，跳过所有非环回分支节点；
     * 否则跳过所有下游节点。
     * </p>
     *
     * @param triggerId 触发器ID
     * @param nodeRef   待跳过节点的引用名称
     */
    public void skipNode(String triggerId, String nodeRef) {
        Node node = this.findNode(nodeRef);
        if (node instanceof End) {
            WorkflowEndEvent workflowEndEvent = WorkflowEndEvent.Builder.aWorkflowEndEvent()
                    .nodeRef(node.getRef())
                    .triggerId(triggerId)
                    .workflowRef(this.ref)
                    .workflowVersion(this.version)
                    .build();
            this.raiseEvent(workflowEndEvent);
            return;
        }
        if (node instanceof Gateway) {
            if (((Gateway) node).hasNonLoopBranch()) {
                ((Gateway) node).findNonLoopBranch()
                        .forEach(targetRef -> {
                            var nodeSkipEvent = NodeSkipEvent.Builder.aNodeSkipEvent()
                                    .nodeRef(targetRef)
                                    .triggerId(triggerId)
                                    .workflowRef(this.ref)
                                    .workflowVersion(this.version)
                                    .sender(nodeRef)
                                    .build();
                            this.raiseEvent(nodeSkipEvent);
                        });
                return;
            }
        }
        var targets = node.getTargets();
        targets.forEach(targetRef -> {
            var nodeSkipEvent = NodeSkipEvent.Builder.aNodeSkipEvent()
                    .nodeRef(targetRef)
                    .triggerId(triggerId)
                    .workflowRef(this.ref)
                    .workflowVersion(this.version)
                    .sender(nodeRef)
                    .build();
            this.raiseEvent(nodeSkipEvent);
        });
    }

    /**
     * 计算指定异步任务节点的所有参数值。
     * <p>
     * 根据任务参数定义中的表达式，结合表达式语言服务和参数上下文，
     * 计算每个参数的最终值，包括密钥类型参数的特殊处理。
     * </p>
     *
     * @param taskRef 异步任务节点的引用名称
     * @return 参数引用名称到参数对象的映射
     */
    public Map<String, Parameter<?>> calculateTaskParams(String taskRef) {
        var asyncTask = this.findTask(taskRef);
        return asyncTask.getTaskParameters().stream().map(taskParameter -> {
            var parameter = this.calculateTaskParameter(taskParameter);
            return Map.entry(taskParameter.getRef(), parameter);
        }).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    /**
     * 计算单个任务参数的值。
     * <p>
     * 密钥类型参数单独处理，其他类型通过表达式语言服务计算。
     * 计算后会校验结果类型是否与定义的参数类型匹配。
     * </p>
     *
     * @param taskParameter 任务参数定义
     * @return 计算后的参数实例
     * @throws RuntimeException       若表达式计算错误
     * @throws IllegalArgumentException 若计算结果类型与定义类型不匹配
     */
    private Parameter<?> calculateTaskParameter(TaskParameter taskParameter) {
        if (taskParameter.getType() == Parameter.Type.SECRET) {
            var secret = this.findSecret(taskParameter.getExpression());
            if (secret != null) {
                return Parameter.Type.SECRET.newParameter(secret);
            }
        }
        if (taskParameter.getType() == null) {
            var secret = this.findSecret(taskParameter.getExpression());
            if (secret != null) {
                return Parameter.Type.SECRET.newParameter(secret);
            }
        }
        String el;
        if (isEl(taskParameter.getExpression())) {
            el = taskParameter.getExpression();
        } else {
            el = "`" + taskParameter.getExpression() + "`";
        }
        Expression expression = expressionLanguage.parseExpression(el);
        EvaluationResult evaluationResult = expressionLanguage.evaluateExpression(expression, context);
        if (evaluationResult.isFailure()) {
            var errorMsg = "参数：" + taskParameter.getRef() +
                    " 表达式: " + taskParameter.getExpression() +
                    " 计算错误: " + evaluationResult.getFailureMessage();
            throw new RuntimeException(errorMsg);
        }
        if (taskParameter.getType() == null) {
            return evaluationResult.getValue();
        }
        if (taskParameter.getType() == Parameter.Type.SECRET) {
            return Parameter.Type.SECRET.newParameter(evaluationResult.getValue().getStringValue());
        }
        if (taskParameter.getType() != evaluationResult.getValue().getType()) {
            throw new IllegalArgumentException("表达式:" + el + " 计算结果类型为" + evaluationResult.getValue().getType() + "与节点定义参数" + taskParameter.getRef() + "类型不匹配");
        }
        return evaluationResult.getValue();
    }

    /**
     * 判断参数值是否为表达式格式（以左括号开头）。
     *
     * @param paramValue 参数值
     * @return 若为表达式格式返回true，否则返回false
     */
    private boolean isEl(String paramValue) {
        Pattern pattern = Pattern.compile("^\\(");
        Matcher matcher = pattern.matcher(paramValue);
        return matcher.lookingAt();
    }

    /**
     * 从参数值中提取密钥名称。
     * <p>
     * 密钥格式为 ((secret.key))，提取其中的 secret.key 部分。
     * </p>
     *
     * @param paramValue 参数值
     * @return 密钥名称，若不匹配密钥格式则返回null
     */
    private String findSecret(String paramValue) {
        Pattern pattern = Pattern.compile("^\\(\\(([a-zA-Z0-9_-]+\\.*[a-zA-Z0-9_-]+)\\)\\)$");
        Matcher matcher = pattern.matcher(paramValue);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    /**
     * 根据引用名称查找异步任务节点。
     *
     * @param taskRef 任务引用名称
     * @return 异步任务节点
     * @throws RuntimeException 若未找到该异步任务节点
     */
    private AsyncTask findTask(String taskRef) {
        var node = this.findNode(taskRef);
        if (node instanceof AsyncTask) {
            return (AsyncTask) node;
        }
        throw new RuntimeException("未找到该异步任务：" + taskRef);
    }

    /**
     * 查找流程中的开始节点。
     *
     * @return 开始节点
     * @throws RuntimeException 若未找到开始节点
     */
    public Node findStart() {
        return this.nodes.stream()
                .filter(n -> n instanceof Start)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("未找到启动节点"));
    }

    /**
     * 根据引用名称查找节点。
     *
     * @param nodeRef 节点引用名称
     * @return 对应的节点
     * @throws RuntimeException 若未找到该节点
     */
    public Node findNode(String nodeRef) {
        return this.nodes.stream()
                .filter(n -> n.getRef().equals(nodeRef))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("未找到该节点定义: " + nodeRef));
    }

    /**
     * 返回当前节点上游Node的ref列表。
     *
     * @param nodeRef 当前节点引用名称
     * @return 上游节点引用名称列表
     */
    public List<String> findNodes(String nodeRef) {
        Node node = this.findNode(nodeRef);
        return this.nodes.stream()
                .map(Node::getRef)
                .filter(ref -> node.getSources().contains(ref))
                .collect(Collectors.toList());
    }

    /**
     * 返回当前节点上游网关的ref列表。
     *
     * @param nodeRef 当前节点引用名称
     * @return 上游网关节点引用名称列表
     */
    public List<String> findGateWay(String nodeRef) {
        Node node = this.findNode(nodeRef);
        return this.nodes.stream()
                .filter(n -> n instanceof Gateway)
                .map(Node::getRef)
                .filter(ref -> node.getSources().contains(ref))
                .collect(Collectors.toList());
    }

    /**
     * 返回所有异步任务节点列表。
     *
     * @return 异步任务节点列表
     */
    public List<Node> findTasks() {
        return this.nodes.stream()
                .filter(n -> n instanceof AsyncTask)
                .collect(Collectors.toList());
    }

    /**
     * 返回不包含网关节点的当前节点上游Node的ref列表。
     *
     * @param nodeRef 当前节点引用名称
     * @return 排除网关后的上游节点引用名称列表
     */
    public List<String> findNodesWithoutGateway(String nodeRef) {
        Node node = this.findNode(nodeRef);
        return this.nodes.stream()
                .filter(n -> !(n instanceof Gateway))
                .map(Node::getRef)
                .filter(ref -> node.getSources().contains(ref))
                .collect(Collectors.toList());
    }

    /**
     * 获取流程显示名称。
     *
     * @return 流程显示名称
     */
    public String getName() {
        return name;
    }

    /**
     * 获取流程唯一引用名称。
     *
     * @return 流程唯一引用名称
     */
    public String getRef() {
        return ref;
    }

    /**
     * 获取流程类型。
     *
     * @return 流程类型
     */
    public Type getType() {
        return type;
    }

    /**
     * 获取执行器标签。
     *
     * @return 执行器标签字符串
     */
    public String getTag() {
        return this.tag;
    }

    /**
     * 获取执行器标签列表（按逗号分隔）。
     *
     * @return 执行器标签列表
     */
    public List<String> getTags() {
        return Arrays.asList(this.tag.split(","));
    }

    /**
     * 获取缓存列表。
     *
     * @return 缓存列表
     */
    public List<String> getCaches() {
        return caches;
    }

    /**
     * 获取流程描述。
     *
     * @return 流程描述
     */
    public String getDescription() {
        return description;
    }

    /**
     * 获取流程版本号。
     *
     * @return 流程版本号
     */
    public String getVersion() {
        return version;
    }

    /**
     * 获取节点集合的不可变副本。
     *
     * @return 节点集合
     */
    public Set<Node> getNodes() {
        return Set.copyOf(nodes);
    }

    /**
     * 获取全局参数集合。
     *
     * @return 全局参数集合
     */
    public Set<GlobalParameter> getGlobalParameters() {
        return globalParameters;
    }

    /**
     * 获取DSL原始文本内容。
     *
     * @return DSL原始文本
     */
    public String getDslText() {
        return dslText;
    }

    /**
     * 获取流程创建时间。
     *
     * @return 创建时间
     */
    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    /**
     * Workflow构建器，使用Builder模式创建Workflow实例。
     * <p>
     * 构建时会进行业务规则校验：节点数量不少于2、有且仅有1个开始节点、
     * 有且仅有1个结束节点、节点引用名称不允许重复。
     * </p>
     */
    public static final class Builder {
        /** 显示名称 */
        private String name;
        /** 唯一引用名称 */
        private String ref;
        /** 流程类型 */
        private Type type;
        /** 执行器标签 */
        private String tag;
        /** 缓存列表 */
        private List<String> caches;
        /** 描述 */
        private String description;
        /** 节点集合 */
        private Set<Node> nodes;
        /** 全局参数 */
        private Set<GlobalParameter> globalParameters;
        /** DSL原始内容 */
        private String dslText;

        private Builder() {
        }

        /**
         * 创建Workflow构建器实例。
         *
         * @return 构建器实例
         */
        public static Builder aWorkflow() {
            return new Builder();
        }

        /**
         * 设置流程显示名称。
         *
         * @param name 显示名称
         * @return 构建器实例
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * 设置流程类型。
         *
         * @param type 流程类型
         * @return 构建器实例
         */
        public Builder type(Type type) {
            this.type = type;
            return this;
        }

        /**
         * 设置流程唯一引用名称。
         *
         * @param ref 唯一引用名称
         * @return 构建器实例
         */
        public Builder ref(String ref) {
            this.ref = ref;
            return this;
        }

        /**
         * 设置执行器标签。
         *
         * @param tag 执行器标签
         * @return 构建器实例
         */
        public Builder tag(String tag) {
            this.tag = tag;
            return this;
        }

        /**
         * 设置缓存列表。
         *
         * @param caches 缓存列表
         * @return 构建器实例
         */
        public Builder caches(List<String> caches) {
            this.caches = caches;
            return this;
        }

        /**
         * 设置流程描述。
         *
         * @param description 流程描述
         * @return 构建器实例
         */
        public Builder description(String description) {
            this.description = description;
            return this;
        }

        /**
         * 设置节点集合。
         *
         * @param nodes 节点集合
         * @return 构建器实例
         */
        public Builder nodes(Set<Node> nodes) {
            this.nodes = nodes;
            return this;
        }

        /**
         * 设置全局参数集合。
         *
         * @param globalParameters 全局参数集合
         * @return 构建器实例
         */
        public Builder globalParameters(Set<GlobalParameter> globalParameters) {
            this.globalParameters = globalParameters;
            return this;
        }

        /**
         * 设置DSL原始文本内容。
         *
         * @param dslText DSL原始文本
         * @return 构建器实例
         */
        public Builder dslText(String dslText) {
            this.dslText = dslText;
            return this;
        }

        /**
         * 构建Workflow实例，执行业务规则校验。
         *
         * @return 构建完成的Workflow实例
         * @throws RuntimeException 若节点数量不足、开始/结束节点不唯一或引用名称重复
         */
        public Workflow build() {

            if (this.nodes.size() < 2) {
                throw new RuntimeException("Node数量不能小于2");
            }
            long startCount = this.nodes.stream().filter(node -> node instanceof Start).count();
            if (startCount != 1) {
                throw new RuntimeException("开始节点不存在或多于1个");
            }
            long endCount = this.nodes.stream().filter(node -> node instanceof End).count();
            if (endCount != 1) {
                throw new RuntimeException("结束节点不存在或多于1个");
            }

            boolean d = this.nodes.stream()
                    .collect(Collectors.groupingBy(Node::getRef, Collectors.counting()))
                    .values().stream()
                    .anyMatch(count -> count > 1);
            if (d) {
                throw new RuntimeException("节点唯一引用名称不允许重复");
            }


            Workflow workflow = new Workflow();
            workflow.nodes = Set.copyOf(this.nodes);
            workflow.globalParameters = Set.copyOf(this.globalParameters);
            workflow.ref = this.ref;
            workflow.tag = this.tag;
            workflow.caches = this.caches;
            workflow.dslText = this.dslText;
            workflow.type = this.type;
            workflow.name = this.name;
            workflow.description = this.description;
            return workflow;
        }
    }
}
