package dev.jianmu.task.aggregate;

import java.util.Locale;

/**
 * 任务实例参数实体，属于 task-core 模块。
 * <p>
 * 描述任务实例的输入/输出参数信息，包括参数引用、参数ID、所属实例、
 * 流程定义上下文标识等。每个参数实例关联一个具体的任务实例，
 * 并通过类型（INPUT/OUTPUT）区分输入参数和输出参数。
 * </p>
 *
 * @author Ethan Liu
 */
public class InstanceParameter {
    /**
     * 参数类型枚举，区分输入参数与输出参数
     */
    public enum Type {
        /** 输入参数 */
        INPUT,
        /** 输出参数 */
        OUTPUT
    }

    /** 任务实例ID */
    private String instanceId;
    /** 执行顺序号 */
    private int serialNo;
    /** 任务定义Key，表示任务定义类型 */
    private String defKey;
    /** 流程定义上下文中的AsyncTask唯一标识 */
    private String asyncTaskRef;
    /** 外部业务ID，必须唯一 */
    private String businessId;
    /** 外部触发ID，流程实例唯一 */
    private String triggerId;
    /** 参数唯一引用名称 */
    private String ref;
    /** 输入输出类型 */
    private Type type;
    /** 流程类型 */
    private String workflowType;
    /** 参数引用ID */
    private String parameterId;
    /** 参数是否必填 */
    private Boolean required;

    /**
     * 获取任务实例ID
     *
     * @return 任务实例ID
     */
    public String getInstanceId() {
        return instanceId;
    }

    /**
     * 获取执行顺序号
     *
     * @return 执行顺序号
     */
    public int getSerialNo() {
        return serialNo;
    }

    /**
     * 获取任务定义Key，表示任务定义类型
     *
     * @return 任务定义Key
     */
    public String getDefKey() {
        return defKey;
    }

    /**
     * 获取流程定义上下文中的AsyncTask唯一标识
     *
     * @return AsyncTask唯一标识
     */
    public String getAsyncTaskRef() {
        return asyncTaskRef;
    }

    /**
     * 获取外部业务ID，必须唯一
     *
     * @return 外部业务ID
     */
    public String getBusinessId() {
        return businessId;
    }

    /**
     * 获取外部触发ID，流程实例唯一
     *
     * @return 外部触发ID
     */
    public String getTriggerId() {
        return triggerId;
    }

    /**
     * 获取参数唯一引用名称
     *
     * @return 参数引用名称
     */
    public String getRef() {
        return ref;
    }

    /**
     * 获取输入输出类型
     *
     * @return 参数类型（INPUT 或 OUTPUT）
     */
    public Type getType() {
        return type;
    }

    /**
     * 获取流程类型
     *
     * @return 流程类型
     */
    public String getWorkflowType() {
        return workflowType;
    }

    /**
     * 获取参数引用ID
     *
     * @return 参数引用ID
     */
    public String getParameterId() {
        return parameterId;
    }

    /**
     * 获取参数是否必填
     *
     * @return 是否必填，true表示必填
     */
    public Boolean getRequired() {
        return required;
    }

    /**
     * InstanceParameter 的构建器，用于创建 InstanceParameter 实例。
     * <p>
     * 采用建造者模式，支持链式调用设置各属性值，最终通过 {@link #build()} 构建实例。
     * </p>
     */
    public static final class Builder {
        /** 任务实例ID */
        private String instanceId;
        /** 执行顺序号 */
        private int serialNo;
        /** 任务定义Key */
        private String defKey;
        /** AsyncTask唯一标识 */
        private String asyncTaskRef;
        /** 外部业务ID */
        private String businessId;
        /** 外部触发ID */
        private String triggerId;
        /** 参数引用名称 */
        private String ref;
        /** 参数类型 */
        private Type type;
        /** 流程类型 */
        private String workflowType;
        /** 参数引用ID */
        private String parameterId;
        /** 是否必填 */
        private Boolean required;

        /**
         * 私有构造器，限制外部直接实例化
         */
        private Builder() {
        }

        /**
         * 创建 InstanceParameter 构建器实例
         *
         * @return 新的构建器实例
         */
        public static Builder anInstanceParameter() {
            return new Builder();
        }

        /**
         * 设置任务实例ID
         *
         * @param instanceId 任务实例ID
         * @return 当前构建器实例
         */
        public Builder instanceId(String instanceId) {
            this.instanceId = instanceId;
            return this;
        }

        /**
         * 设置执行顺序号
         *
         * @param serialNo 执行顺序号
         * @return 当前构建器实例
         */
        public Builder serialNo(int serialNo) {
            this.serialNo = serialNo;
            return this;
        }

        /**
         * 设置任务定义Key
         *
         * @param defKey 任务定义Key
         * @return 当前构建器实例
         */
        public Builder defKey(String defKey) {
            this.defKey = defKey;
            return this;
        }

        /**
         * 设置AsyncTask唯一标识
         *
         * @param asyncTaskRef AsyncTask唯一标识
         * @return 当前构建器实例
         */
        public Builder asyncTaskRef(String asyncTaskRef) {
            this.asyncTaskRef = asyncTaskRef;
            return this;
        }

        /**
         * 设置外部业务ID
         *
         * @param businessId 外部业务ID
         * @return 当前构建器实例
         */
        public Builder businessId(String businessId) {
            this.businessId = businessId;
            return this;
        }

        /**
         * 设置外部触发ID
         *
         * @param triggerId 外部触发ID
         * @return 当前构建器实例
         */
        public Builder triggerId(String triggerId) {
            this.triggerId = triggerId;
            return this;
        }

        /**
         * 设置参数引用名称
         *
         * @param ref 参数引用名称
         * @return 当前构建器实例
         */
        public Builder ref(String ref) {
            this.ref = ref;
            return this;
        }

        /**
         * 设置输入输出类型
         *
         * @param type 参数类型
         * @return 当前构建器实例
         */
        public Builder type(Type type) {
            this.type = type;
            return this;
        }

        /**
         * 设置流程类型，会自动转为小写
         *
         * @param workflowType 流程类型
         * @return 当前构建器实例
         */
        public Builder workflowType(String workflowType) {
            this.workflowType = workflowType.toLowerCase(Locale.ROOT);
            return this;
        }

        /**
         * 设置参数引用ID
         *
         * @param parameterId 参数引用ID
         * @return 当前构建器实例
         */
        public Builder parameterId(String parameterId) {
            this.parameterId = parameterId;
            return this;
        }

        /**
         * 设置参数是否必填
         *
         * @param required 是否必填
         * @return 当前构建器实例
         */
        public Builder required(Boolean required) {
            this.required = required;
            return this;
        }

        /**
         * 构建 InstanceParameter 实例
         *
         * @return 构建完成的 InstanceParameter 实例
         */
        public InstanceParameter build() {
            InstanceParameter instanceParameter = new InstanceParameter();
            instanceParameter.triggerId = this.triggerId;
            instanceParameter.type = this.type;
            instanceParameter.workflowType = this.workflowType;
            instanceParameter.asyncTaskRef = this.asyncTaskRef;
            instanceParameter.parameterId = this.parameterId;
            instanceParameter.defKey = this.defKey;
            instanceParameter.instanceId = this.instanceId;
            instanceParameter.serialNo = this.serialNo;
            instanceParameter.ref = this.ref;
            instanceParameter.businessId = this.businessId;
            instanceParameter.required = this.required;
            return instanceParameter;
        }
    }
}
