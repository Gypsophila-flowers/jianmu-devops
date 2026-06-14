package dev.jianmu.workflow.aggregate.definition;

import dev.jianmu.workflow.aggregate.parameter.Parameter;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 异步任务节点，属于 workflow-core 模块流程定义聚合。
 * <p>
 * 表示流程中需要异步执行的任务节点，继承自 {@link BaseNode}。
 * 提供任务参数和缓存的创建工厂方法，支持通过Builder模式构建实例。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-01-21
 */
public class AsyncTask extends BaseNode {
    /**
     * 私有构造方法。
     */
    private AsyncTask() {
    }

    /**
     * 根据参数映射和输入参数类型映射创建任务参数集合。
     *
     * @param param          参数键值对映射（参数引用名称 -> 表达式）
     * @param inputParameters 输入参数类型映射（参数引用名称 -> 类型名称）
     * @return 任务参数集合
     * @throws IllegalArgumentException 若节点定义中未找到对应的输入参数
     */
    public static Set<TaskParameter> createTaskParameters(Map<String, String> param, Map<String, String> inputParameters) {
        return param.entrySet().stream().map(entry -> {
                    var typeString = inputParameters.get(entry.getKey());
                    if (typeString == null) {
                        throw new IllegalArgumentException("节点定义中未找到输入参数名为:" + entry.getKey() + "的参数定义");
                    }
                    var type = Parameter.Type.getTypeByName(typeString);
                    return TaskParameter.Builder.aTaskParameter()
                            .ref(entry.getKey())
                            .type(type)
                            .expression(entry.getValue())
                            .build();
                }
        ).collect(Collectors.toSet());
    }

    /**
     * 根据参数映射创建任务参数集合（自动推断参数类型）。
     *
     * @param param 参数键值对映射（参数引用名称 -> 表达式）
     * @return 任务参数集合
     */
    public static Set<TaskParameter> createTaskParameters(Map<String, String> param) {
        return param.entrySet().stream().map(entry ->
                TaskParameter.Builder.aTaskParameter()
                        .ref(entry.getKey())
                        .type(findEnvironmentType(entry.getValue()))
                        .expression(entry.getValue())
                        .build()
        ).collect(Collectors.toSet());
    }

    /**
     * 根据参数值推断参数类型，密钥格式返回SECRET，否则返回STRING。
     *
     * @param paramValue 参数值
     * @return 推断出的参数类型
     */
    private static Parameter.Type findEnvironmentType(String paramValue) {
        Pattern pattern = Pattern.compile("^\\(\\(([a-zA-Z0-9_-]+\\.*[a-zA-Z0-9_-]+)\\)\\)$");
        Matcher matcher = pattern.matcher(paramValue);
        if (matcher.find()) {
            return Parameter.Type.SECRET;
        }
        return Parameter.Type.STRING;
    }

    /**
     * 根据缓存映射创建任务缓存列表。
     *
     * @param cache 缓存键值对映射（源路径 -> 目标路径），可为null
     * @return 任务缓存列表，若输入为null则返回null
     */
    public static List<TaskCache> createCaches(Map<String, String> cache) {
        if (cache == null) {
            return null;
        }
        return cache.entrySet().stream().map(entry ->
                TaskCache.Builder.aTaskCache()
                        .source(entry.getKey())
                        .target(entry.getValue())
                        .build()
        ).collect(Collectors.toList());
    }

    /**
     * AsyncTask构建器，使用Builder模式创建AsyncTask实例。
     */
    public static final class Builder {
        /** 显示名称 */
        protected String name;
        /** 唯一引用名称 */
        protected String ref;
        /** 描述 */
        protected String description;
        /** 类型 */
        protected String type;
        /** 节点元数据快照 */
        protected String metadata;
        /** 任务参数集合 */
        private Set<TaskParameter> taskParameters;
        /** 任务缓存列表 */
        private List<TaskCache> taskCaches;

        private Builder() {
        }

        /**
         * 创建AsyncTask构建器实例。
         *
         * @return 构建器实例
         */
        public static Builder anAsyncTask() {
            return new Builder();
        }

        /**
         * 设置任务参数集合。
         *
         * @param taskParameters 任务参数集合
         * @return 构建器实例
         */
        public Builder taskParameters(Set<TaskParameter> taskParameters) {
            this.taskParameters = taskParameters;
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
         * 设置类型。
         *
         * @param type 类型字符串
         * @return 构建器实例
         */
        public Builder type(String type) {
            this.type = type;
            return this;
        }

        /**
         * 设置节点元数据快照。
         *
         * @param metadata 元数据快照字符串
         * @return 构建器实例
         */
        public Builder metadata(String metadata) {
            this.metadata = metadata;
            return this;
        }

        /**
         * 设置任务缓存列表。
         *
         * @param taskCaches 任务缓存列表
         * @return 构建器实例
         */
        public Builder taskCaches(List<TaskCache> taskCaches) {
            this.taskCaches = taskCaches;
            return this;
        }

        /**
         * 构建AsyncTask实例。
         *
         * @return 构建完成的AsyncTask实例
         */
        public AsyncTask build() {
            AsyncTask asyncTask = new AsyncTask();
            asyncTask.name = this.name;
            asyncTask.ref = this.ref;
            asyncTask.description = this.description;
            asyncTask.taskParameters = this.taskParameters;
            asyncTask.type = this.type;
            asyncTask.metadata = this.metadata;
            asyncTask.taskCaches = this.taskCaches;
            return asyncTask;
        }
    }
}
