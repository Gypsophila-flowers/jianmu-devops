package dev.jianmu.embedded.worker.aggregate;


import dev.jianmu.embedded.worker.aggregate.spec.ContainerSpec;

/**
 * Docker任务聚合实体
 *
 * <p>所属模块：embedded-worker（嵌入式Worker模块）
 *
 * <p>核心功能：封装Docker容器任务的完整定义，包括任务实例标识、业务标识、触发标识、
 * 任务定义Key、结果文件路径以及容器规格等。使用Builder模式构建实例，
 * 作为DockerWorker执行容器操作的核心参数对象。
 *
 * @author Ethan Liu
 */
public class DockerTask {
    /** 任务实例ID */
    private String taskInstanceId;
    /** 业务ID */
    private String businessId;
    /** 外部触发ID，流程实例唯一 */
    private String triggerId;
    /** 任务定义唯一Key */
    private String defKey;
    /** 结果文件路径 */
    private String resultFile;
    /** 容器规格定义 */
    private ContainerSpec spec;

    /**
     * 私有构造方法，限制外部直接实例化，需通过Builder构建
     */
    private DockerTask() {
    }

    /**
     * 获取任务实例ID
     *
     * @return 任务实例ID
     */
    public String getTaskInstanceId() {
        return taskInstanceId;
    }

    /**
     * 获取业务ID
     *
     * @return 业务ID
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
     * 获取任务定义唯一Key
     *
     * @return 任务定义唯一Key
     */
    public String getDefKey() {
        return defKey;
    }

    /**
     * 获取结果文件路径
     *
     * @return 结果文件路径
     */
    public String getResultFile() {
        return resultFile;
    }

    /**
     * 获取容器规格定义
     *
     * @return 容器规格定义
     */
    public ContainerSpec getSpec() {
        return spec;
    }

    /**
     * DockerTask构建器
     *
     * <p>使用Builder模式逐步构建DockerTask实例，支持链式调用。
     */
    public static final class Builder {
        /** 任务实例ID */
        private String taskInstanceId;
        /** 业务ID */
        private String businessId;
        /** 外部触发ID，流程实例唯一 */
        private String triggerId;
        /** 任务定义唯一Key */
        private String defKey;
        /** 结果文件路径 */
        private String resultFile;
        /** 容器规格定义 */
        private ContainerSpec spec;

        /**
         * 私有构造方法，限制外部直接实例化
         */
        private Builder() {
        }

        /**
         * 创建Builder实例
         *
         * @return 新的Builder实例
         */
        public static Builder aDockerTask() {
            return new Builder();
        }

        /**
         * 设置任务实例ID
         *
         * @param taskInstanceId 任务实例ID
         * @return 当前Builder实例
         */
        public Builder taskInstanceId(String taskInstanceId) {
            this.taskInstanceId = taskInstanceId;
            return this;
        }

        /**
         * 设置业务ID
         *
         * @param businessId 业务ID
         * @return 当前Builder实例
         */
        public Builder businessId(String businessId) {
            this.businessId = businessId;
            return this;
        }

        /**
         * 设置外部触发ID
         *
         * @param triggerId 外部触发ID
         * @return 当前Builder实例
         */
        public Builder triggerId(String triggerId) {
            this.triggerId = triggerId;
            return this;
        }

        /**
         * 设置任务定义唯一Key
         *
         * @param defKey 任务定义唯一Key
         * @return 当前Builder实例
         */
        public Builder defKey(String defKey) {
            this.defKey = defKey;
            return this;
        }

        /**
         * 设置结果文件路径
         *
         * @param resultFile 结果文件路径
         * @return 当前Builder实例
         */
        public Builder resultFile(String resultFile) {
            this.resultFile = resultFile;
            return this;
        }

        /**
         * 设置容器规格定义
         *
         * @param spec 容器规格定义
         * @return 当前Builder实例
         */
        public Builder spec(ContainerSpec spec) {
            this.spec = spec;
            return this;
        }

        /**
         * 构建DockerTask实例
         *
         * @return 构建完成的DockerTask实例
         */
        public DockerTask build() {
            DockerTask dockerTask = new DockerTask();
            dockerTask.spec = this.spec;
            dockerTask.triggerId = this.triggerId;
            dockerTask.businessId = this.businessId;
            dockerTask.taskInstanceId = this.taskInstanceId;
            dockerTask.defKey = this.defKey;
            dockerTask.resultFile = this.resultFile;
            return dockerTask;
        }
    }
}
