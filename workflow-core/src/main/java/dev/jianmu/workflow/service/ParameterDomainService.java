package dev.jianmu.workflow.service;


import dev.jianmu.workflow.aggregate.parameter.Parameter;
import dev.jianmu.workflow.aggregate.parameter.SecretParameter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 参数领域服务，属于 workflow-core 模块服务层。
 * <p>
 * 提供参数映射的创建和匹配功能，支持参数ID到参数值的转换，
 * 以及排除密钥类型参数的映射创建。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-04-08
 */
public class ParameterDomainService {

    /**
     * 创建参数引用名称到参数ID的映射。
     * <p>
     * 将参数引用名称与对应参数对象的ID建立映射关系。
     * </p>
     *
     * @param parameterMap 参数引用名称到参数对象的映射
     * @return 参数引用名称到参数ID的映射
     */
    public Map<String, String> createParameterMap(Map<String, ? extends Parameter> parameterMap) {
        return parameterMap.entrySet().stream()
                .map(entry -> Map.entry(entry.getKey(), entry.getValue().getId()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    /**
     * 将参数映射中的参数ID替换为参数的字符串值。
     * <p>
     * 遍历参数映射，根据参数ID从参数列表中查找对应的参数对象，
     * 将映射中的值从参数ID替换为参数的字符串值。
     * </p>
     *
     * @param parameterMap 参数引用名称到参数ID的映射（会被原地修改）
     * @param parameters   参数对象列表
     */
    public void createParameterMap(Map<String, String> parameterMap, List<Parameter> parameters) {
        parameterMap.forEach((key, val) -> {
            parameters.stream()
                    .filter(parameter -> parameter.getId().equals(val))
                    .findFirst()
                    .ifPresent(parameter -> parameterMap.put(key, parameter.getStringValue()));
        });
    }

    /**
     * 创建排除密钥类型参数的参数映射。
     * <p>
     * 将参数映射中的参数ID替换为参数的字符串值，但排除密钥类型的参数。
     * </p>
     *
     * @param parameterMap 参数引用名称到参数ID的映射
     * @param parameters   参数对象列表
     * @return 排除密钥参数后的参数引用名称到参数值的映射
     */
    public Map<String, String> createNoSecParameterMap(Map<String, String> parameterMap, List<Parameter> parameters) {
        var newParameterMap = new HashMap<String, String>();
        parameterMap.forEach((key, val) -> parameters.stream()
                .filter(parameter -> !(parameter instanceof SecretParameter))
                .filter(parameter -> parameter.getId().equals(val))
                .findFirst()
                .ifPresent(parameter -> newParameterMap.put(key, parameter.getStringValue())));
        return newParameterMap;
    }

    /**
     * 根据参数映射匹配参数对象。
     * <p>
     * 将参数引用名称到参数ID的映射转换为参数引用名称到参数对象的映射。
     * </p>
     *
     * @param parameterMap 参数引用名称到参数ID的映射
     * @param parameters   参数对象列表
     * @return 参数引用名称到参数对象的映射
     * @throws RuntimeException 若未找到对应的参数
     */
    public Map<String, Parameter> matchParameters(Map<String, String> parameterMap, List<Parameter> parameters) {
        return parameterMap.entrySet().stream()
                .map(entry -> {
                    var p = parameters.stream()
                            .filter(parameter -> parameter.getId().equals(entry.getValue()))
                            .findFirst()
                            .orElseThrow(() -> new RuntimeException("未找到对应的参数"));
                    return Map.entry(entry.getKey(), p);
                }).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
}
