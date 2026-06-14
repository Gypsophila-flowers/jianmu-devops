package dev.jianmu.workflow.aggregate.definition;

import dev.jianmu.workflow.aggregate.parameter.BoolParameter;
import dev.jianmu.workflow.el.EvaluationContext;
import dev.jianmu.workflow.el.EvaluationResult;
import dev.jianmu.workflow.el.Expression;
import dev.jianmu.workflow.el.ExpressionLanguage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 条件网关节点，属于 workflow-core 模块流程定义聚合。
 * <p>
 * 继承自 {@link BaseNode} 并实现 {@link Gateway} 接口。
 * 根据布尔表达式的计算结果选择对应的分支，下游节点不得超过2个。
 * 支持环回分支和非环回分支的区分。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-01-21
 */
public class Condition extends BaseNode implements Gateway {
    /** 目标节点映射（布尔条件 -> 目标节点引用） */
    private Map<Boolean, String> targetMap = new HashMap<>();
    /** 分支列表 */
    private List<Branch> branches;
    /** 条件表达式 */
    private String expression;
    /** 表达式语言服务 */
    private ExpressionLanguage expressionLanguage;
    /** 参数计算上下文 */
    private EvaluationContext context;
    /** 日志记录器 */
    private static final Logger logger = LoggerFactory.getLogger(Condition.class);

    /**
     * 私有构造方法，设置节点类型为当前类名。
     */
    private Condition() {
        this.type = this.getClass().getSimpleName();
    }

    /**
     * 获取目标节点映射（布尔条件 -> 目标节点引用）。
     *
     * @return 目标节点映射
     */
    public Map<Boolean, String> getTargetMap() {
        return targetMap;
    }

    /**
     * 设置目标节点映射。
     *
     * @param targetMap 目标节点映射
     */
    public void setTargetMap(Map<Boolean, String> targetMap) {
        this.targetMap = Map.copyOf(targetMap);
    }

    /**
     * 获取分支列表。
     *
     * @return 分支列表
     */
    public List<Branch> getBranches() {
        return branches;
    }

    /**
     * 设置分支列表。
     *
     * @param branches 分支列表
     */
    public void setBranches(List<Branch> branches) {
        this.branches = branches;
    }

    /**
     * 获取条件表达式。
     *
     * @return 条件表达式字符串
     */
    public String getExpression() {
        return expression;
    }

    /**
     * 设置下游节点集合，条件网关下游节点不得超过2个。
     *
     * @param targets 下游节点引用集合
     * @throws RuntimeException 若下游节点数量超过2个
     */
    @Override
    public void setTargets(Set<String> targets) {
        if (targets.size() > 2) {
            throw new RuntimeException("条件网关下游节点不得超过2个");
        }
        super.setTargets(targets);
    }

    /**
     * 计算条件网关的下一个分支。
     * <p>
     * 解析条件表达式并求值，将布尔结果与各分支的匹配条件进行比较，
     * 返回匹配的分支。
     * </p>
     *
     * @return 命中的分支
     * @throws RuntimeException 若表达式计算错误或无法找到匹配的条件
     */
    private Branch getNext() {
        Boolean expResult;
        Expression expression = this.expressionLanguage.parseExpression(this.expression);
        EvaluationResult evaluationResult = this.expressionLanguage.evaluateExpression(expression, context);
        if (!evaluationResult.isFailure() && evaluationResult.getValue() instanceof BoolParameter) {
            expResult = ((BoolParameter) evaluationResult.getValue()).getValue();
            logger.info("条件网关表达式计算：{} 计算成功结果为：{}", this.expression, evaluationResult.getValue().getStringValue());
        } else {
            logger.info("条件网关表达式计算: {} 计算错误: {}", this.expression, evaluationResult.getFailureMessage());
            throw new RuntimeException("条件网关表达式计算错误");
        }
        Optional<Branch> found = Optional.empty();
        for (Branch branch : this.branches) {
            var c = Boolean.parseBoolean((String) branch.getMatchedCondition());
            if (c == expResult) {
                found = Optional.of(branch);
                break;
            }
        }
        return found
                .orElseThrow(() -> new RuntimeException("Condition无法找到匹配的条件"));
    }

    /**
     * 计算条件网关的目标分支。
     *
     * @param expressionLanguage 表达式语言服务
     * @param context            表达式计算上下文
     * @return 命中的分支
     */
    @Override
    public Branch calculateTarget(ExpressionLanguage expressionLanguage, EvaluationContext context) {
        this.expressionLanguage = expressionLanguage;
        this.context = context;
        return this.getNext();
    }

    /**
     * 查找所有非环回分支的目标节点引用列表。
     *
     * @return 非环回分支目标节点引用列表
     */
    @Override
    public List<String> findNonLoopBranch() {
        return branches.stream()
                .filter(branch -> !branch.isLoop())
                .map(Branch::getTarget)
                .collect(Collectors.toList());
    }

    /**
     * 查找所有环回分支的目标节点引用列表。
     *
     * @return 环回分支目标节点引用列表
     */
    @Override
    public List<String> findLoopBranch() {
        return branches.stream()
                .filter(Branch::isLoop)
                .map(Branch::getTarget)
                .collect(Collectors.toList());
    }

    /**
     * 判断是否存在非环回分支。
     *
     * @return 若存在非环回分支返回true，否则返回false
     */
    @Override
    public boolean hasNonLoopBranch() {
        var c = branches.stream()
                .filter(branch -> !branch.isLoop())
                .count();
        return c > 0;
    }

    /**
     * 设置条件表达式。
     *
     * @param expression 条件表达式字符串
     */
    public void setExpression(String expression) {
        this.expression = expression;
    }

    /**
     * Condition构建器，使用Builder模式创建Condition实例。
     */
    public static final class Builder {
        /** 显示名称 */
        protected String name;
        /** 唯一引用名称 */
        protected String ref;
        /** 描述 */
        protected String description;
        /** 上游节点列表 */
        protected Set<String> sources = new HashSet<>();
        /** 分支列表 */
        private List<Branch> branches;
        /** 条件表达式 */
        private String expression;

        private Builder() {
        }

        /**
         * 创建Condition构建器实例。
         *
         * @return 构建器实例
         */
        public static Builder aCondition() {
            return new Builder();
        }

        /**
         * 设置显示名称。
         *
         * @param name 显示名称
         * @return 构建器实例
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * 设置分支列表。
         *
         * @param branches 分支列表
         * @return 构建器实例
         */
        public Builder branches(List<Branch> branches) {
            this.branches = branches;
            return this;
        }

        /**
         * 设置唯一引用名称。
         *
         * @param ref 唯一引用名称
         * @return 构建器实例
         */
        public Builder ref(String ref) {
            this.ref = ref;
            return this;
        }

        /**
         * 设置条件表达式。
         *
         * @param expression 条件表达式字符串
         * @return 构建器实例
         */
        public Builder expression(String expression) {
            this.expression = expression;
            return this;
        }

        /**
         * 设置描述。
         *
         * @param description 描述
         * @return 构建器实例
         */
        public Builder description(String description) {
            this.description = description;
            return this;
        }

        /**
         * 设置上游节点列表。
         *
         * @param sources 上游节点引用集合
         * @return 构建器实例
         */
        public Builder sources(Set<String> sources) {
            this.sources = sources;
            return this;
        }

        /**
         * 构建Condition实例。
         *
         * @return 构建完成的Condition实例
         */
        public Condition build() {
            Condition condition = new Condition();
            condition.name = this.name;
            condition.ref = this.ref;
            condition.expression = this.expression;
            condition.description = this.description;
            condition.sources = this.sources;
            condition.branches = this.branches;
            return condition;
        }
    }
}
