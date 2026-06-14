package dev.jianmu.workflow.el;

/**
 * 表达式计算上下文，属于 workflow-core 模块表达式语言层。
 * <p>
 * 提供表达式计算所需的变量绑定环境，通过变量名称获取对应的参数值。
 * 实现类负责管理变量与参数值之间的映射关系。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-01-21
 */
public interface EvaluationContext {
    /**
     * 根据变量名称获取对应的参数值。
     *
     * @param variableName 变量名称
     * @return 对应的参数值，若变量不存在则返回null
     */
    Object getVariable(String variableName);
}
