package dev.jianmu.workflow.aggregate.definition;

import dev.jianmu.workflow.el.EvaluationContext;
import dev.jianmu.workflow.el.ExpressionLanguage;

import java.util.List;

/**
 * 网关接口，属于 workflow-core 模块流程定义聚合。
 * <p>
 * 定义流程网关的公共行为，包括分支目标计算、环回分支查找和非环回分支查找。
 * 具体实现包括条件网关（{@link Condition}）和Switch网关（{@link SwitchGateway}）。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-03-16
 */
public interface Gateway {
    /**
     * 根据表达式语言和计算上下文，计算网关的目标分支。
     *
     * @param expressionLanguage 表达式语言服务
     * @param context            表达式计算上下文
     * @return 命中的分支
     */
    Branch calculateTarget(ExpressionLanguage expressionLanguage, EvaluationContext context);

    /**
     * 查找所有非环回分支的目标节点引用列表。
     *
     * @return 非环回分支目标节点引用列表
     */
    List<String> findNonLoopBranch();

    /**
     * 查找所有环回分支的目标节点引用列表。
     *
     * @return 环回分支目标节点引用列表
     */
    List<String> findLoopBranch();

    /**
     * 判断是否存在非环回分支。
     *
     * @return 若存在非环回分支返回true，否则返回false
     */
    boolean hasNonLoopBranch();
}
