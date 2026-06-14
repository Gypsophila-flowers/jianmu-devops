package dev.jianmu.workflow.aggregate.definition;

import dev.jianmu.workflow.aggregate.parameter.StringParameter;
import dev.jianmu.workflow.el.EvaluationContext;
import dev.jianmu.workflow.el.EvaluationResult;
import dev.jianmu.workflow.el.Expression;
import dev.jianmu.workflow.el.ExpressionLanguage;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Switch网关节点，属于 workflow-core 模块流程定义聚合。
 * <p>
 * 继承自 {@link BaseNode} 并实现 {@link Gateway} 接口。
 * 根据表达式的计算结果匹配对应的Case分支，目前仅支持String类型的Case比较。
 * 支持环回分支和非环回分支的区分。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-01-21
 */
public class SwitchGateway extends BaseNode implements Gateway {
    /** Switch网关表达式 */
    private String expression;
    /** Switch网关条件Case映射，目前只支持String类型比较，区分大小写 */
    private Map<String, String> cases = new HashMap<>();
    /** 分支列表 */
    private List<Branch> branches;
    /** 表达式语言服务 */
    private ExpressionLanguage expressionLanguage;
    /** 参数计算上下文 */
    private EvaluationContext context;

    /**
     * 私有构造方法，设置节点类型为当前类名。
     */
    private SwitchGateway() {
        this.type = this.getClass().getSimpleName();
    }

    /**
     * 获取Switch网关的表达式。
     *
     * @return 表达式字符串
     */
    public String getExpression() {
        return expression;
    }

    /**
     * 计算Switch网关的下一个分支。
     * <p>
     * 解析表达式并求值，将结果与各分支的匹配条件进行比较，
     * 返回第一个匹配的分支。
     * </p>
     *
     * @return 命中的分支
     * @throws RuntimeException 若表达式计算失败或无法找到匹配的条件
     */
    private Branch getNext() {
        // TODO expression 表达式求值返回String类型的Case，应支持number类型
        String expResult = "";
        Expression expression = this.expressionLanguage.parseExpression(this.expression);
        EvaluationResult evaluationResult = this.expressionLanguage.evaluateExpression(expression, context);
        if (!evaluationResult.isFailure() && evaluationResult.getValue() instanceof StringParameter) {
            expResult = ((StringParameter) evaluationResult.getValue()).getValue();
        }
        // TODO 如果没有匹配case，是否应该使用default
        Optional<Branch> found = Optional.empty();
        for (Branch branch : this.branches) {
            if (branch.getMatchedCondition().equals(expResult)) {
                found = Optional.of(branch);
                break;
            }
        }
        return found
                .orElseThrow(() -> new RuntimeException("Switch无法找到匹配的条件"));
    }

    /**
     * 计算Switch网关的目标分支。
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
     * SwitchGateway构建器，使用Builder模式创建SwitchGateway实例。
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
        /** Switch网关表达式 */
        private String expression;
        /** Switch网关条件Case映射，目前只支持String类型比较，区分大小写 */
        private Map<String, String> cases = new HashMap<>();

        private Builder() {
        }

        /**
         * 创建SwitchGateway构建器实例。
         *
         * @return 构建器实例
         */
        public static Builder aSwitchGateway() {
            return new Builder();
        }

        /**
         * 设置Switch网关表达式。
         *
         * @param expression 表达式字符串
         * @return 构建器实例
         */
        public Builder expression(String expression) {
            this.expression = expression;
            return this;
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
         * 设置Switch网关条件Case映射。
         *
         * @param cases 条件Case映射
         * @return 构建器实例
         */
        public Builder cases(Map<String, String> cases) {
            this.cases = cases;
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
         * 构建SwitchGateway实例。
         *
         * @return 构建完成的SwitchGateway实例
         */
        public SwitchGateway build() {
            SwitchGateway switchGateway = new SwitchGateway();
            switchGateway.expression = this.expression;
            switchGateway.name = this.name;
            switchGateway.ref = this.ref;
            switchGateway.cases = this.cases;
            switchGateway.description = this.description;
            switchGateway.sources = this.sources;
            return switchGateway;
        }
    }
}
