package dev.jianmu.project.aggregate;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 项目聚合根
 * <p>
 * 属于 project-core 模块，是建木 DevOps 平台的核心领域对象。
 * 表示一个可执行的 DSL 项目，关联了流程定义、Git 仓库、触发方式等信息。
 * 支持通过内部 Builder 构建实例，并通过枚举定义 DSL 来源、DSL 类型和触发类型。
 * </p>
 *
 * @author Ethan Liu
 * @create 2021-04-23 10:55
 */
public class Project {
    /**
     * DSL来源枚举，标识DSL文件的来源渠道
     */
    public enum DslSource {
        /** 来自Git仓库 */
        GIT,
        /** 来自本地 */
        LOCAL
    }

    /**
     * DSL类型枚举，标识DSL定义的流程模型类型
     */
    public enum DslType {
        /** 工作流类型 */
        WORKFLOW,
        /** 流水线类型 */
        PIPELINE
    }

    /**
     * 触发类型枚举，标识项目的触发方式
     */
    public enum TriggerType {
        /** 事件桥接触发 */
        EVENT_BRIDGE,
        /** Webhook触发 */
        WEBHOOK,
        /** 定时触发 */
        CRON,
        /** 手动触发 */
        MANUAL
    }

    /** 项目唯一标识 */
    private String id;
    /** DSL来源 */
    private DslSource dslSource;
    /** DSL类型 */
    private DslType dslType;
    /** 触发类型 */
    private TriggerType triggerType;
    /** 关联Git仓库ID */
    private String gitRepoId;
    /** 关联流程定义名称 */
    private String workflowName;
    /** 关联流程定义描述 */
    private String workflowDescription;
    /** 关联流程定义引用标识 */
    private String workflowRef;
    /** 关联流程定义版本 */
    private String workflowVersion;
    /** 流程节点数量 */
    private int steps;
    /** 项目是否启用 */
    private boolean enabled = true;
    /** 项目状态是否可变 */
    private boolean mutable = false;
    /** 并发执行策略值 */
    private int concurrent;
    /** 原始DSL文本内容 */
    private String dslText;
    /** 项目创建时间 */
    private final LocalDateTime createdTime = LocalDateTime.now();
    /** 最后修改者标识 */
    private String lastModifiedBy;
    /** 最后修改时间 */
    private LocalDateTime lastModifiedTime;

    /**
     * 切换项目的启用状态
     * <p>
     * 仅当 mutable 为 true 时允许切换，否则抛出运行时异常。
     * </p>
     *
     * @param enabled 是否启用，true表示启用，false表示禁用
     * @throws RuntimeException 当 mutable 为 false 时抛出异常，提示项目状态不可更改
     */
    public void switchEnabled(boolean enabled) {
        if (!this.mutable) {
            throw new RuntimeException("mutable为false时项目状态不可更改");
        }
        this.enabled = enabled;
    }

    /**
     * 直接设置项目的启用状态，不受 mutable 限制
     *
     * @param enabled 是否启用，true表示启用，false表示禁用
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 设置项目状态是否可变
     *
     * @param mutable 是否可变，true表示状态可更改，false表示状态不可更改
     */
    public void setMutable(boolean mutable) {
        this.mutable = mutable;
    }

    /**
     * 设置项目的并发执行策略
     *
     * @param concurrent 并发策略值
     */
    public void setConcurrent(int concurrent) {
        this.concurrent = concurrent;
    }

    /**
     * 设置关联流程定义的名称
     *
     * @param workflowName 流程定义名称
     */
    public void setWorkflowName(String workflowName) {
        this.workflowName = workflowName;
    }

    /**
     * 设置关联流程定义的描述
     *
     * @param workflowDescription 流程定义描述
     */
    public void setWorkflowDescription(String workflowDescription) {
        this.workflowDescription = workflowDescription;
    }

    /**
     * 设置关联流程定义的版本号
     *
     * @param workflowVersion 流程定义版本号
     */
    public void setWorkflowVersion(String workflowVersion) {
        this.workflowVersion = workflowVersion;
    }

    /**
     * 设置流程节点数量
     *
     * @param steps 流程节点数量
     */
    public void setSteps(int steps) {
        this.steps = steps;
    }

    /**
     * 设置原始DSL文本内容
     *
     * @param dslText DSL文本内容
     */
    public void setDslText(String dslText) {
        this.dslText = dslText;
    }

    /**
     * 设置DSL类型
     *
     * @param dslType DSL类型枚举值
     */
    public void setDslType(DslType dslType) {
        this.dslType = dslType;
    }

    /**
     * 设置触发类型
     *
     * @param triggerType 触发类型枚举值
     */
    public void setTriggerType(TriggerType triggerType) {
        this.triggerType = triggerType;
    }

    /**
     * 设置最后修改者
     *
     * @param lastModifiedBy 最后修改者标识
     */
    public void setLastModifiedBy(String lastModifiedBy) {
        this.lastModifiedBy = lastModifiedBy;
    }

    /**
     * 设置最后修改时间为当前时间
     */
    public void setLastModifiedTime() {
        this.lastModifiedTime = LocalDateTime.now();
    }

    /**
     * 获取项目ID
     *
     * @return 项目唯一标识
     */
    public String getId() {
        return id;
    }

    /**
     * 获取DSL来源
     *
     * @return DSL来源枚举值
     */
    public DslSource getDslSource() {
        return dslSource;
    }

    /**
     * 获取DSL类型
     *
     * @return DSL类型枚举值
     */
    public DslType getDslType() {
        return dslType;
    }

    /**
     * 获取触发类型
     *
     * @return 触发类型枚举值
     */
    public TriggerType getTriggerType() {
        return triggerType;
    }

    /**
     * 获取关联Git仓库ID
     *
     * @return Git仓库唯一标识
     */
    public String getGitRepoId() {
        return gitRepoId;
    }

    /**
     * 获取关联流程定义名称
     *
     * @return 流程定义名称
     */
    public String getWorkflowName() {
        return workflowName;
    }

    /**
     * 获取关联流程定义描述
     *
     * @return 流程定义描述
     */
    public String getWorkflowDescription() {
        return workflowDescription;
    }

    /**
     * 获取关联流程定义引用标识
     *
     * @return 流程定义引用标识
     */
    public String getWorkflowRef() {
        return workflowRef;
    }

    /**
     * 获取关联流程定义版本号
     *
     * @return 流程定义版本号
     */
    public String getWorkflowVersion() {
        return workflowVersion;
    }

    /**
     * 获取流程节点数量
     *
     * @return 流程节点数量
     */
    public int getSteps() {
        return steps;
    }

    /**
     * 判断项目是否启用
     *
     * @return true表示已启用，false表示已禁用
     */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * 判断项目状态是否可变
     *
     * @return true表示状态可更改，false表示状态不可更改
     */
    public boolean isMutable() {
        return mutable;
    }

    /**
     * 获取并发执行策略值
     *
     * @return 并发策略值
     */
    public int getConcurrent() {
        return concurrent;
    }

    /**
     * 获取原始DSL文本内容
     *
     * @return DSL文本内容
     */
    public String getDslText() {
        return dslText;
    }

    /**
     * 获取最后修改者
     *
     * @return 最后修改者标识
     */
    public String getLastModifiedBy() {
        return lastModifiedBy;
    }

    /**
     * 获取最后修改时间
     *
     * @return 最后修改时间
     */
    public LocalDateTime getLastModifiedTime() {
        return lastModifiedTime;
    }

    /**
     * 获取项目创建时间
     *
     * @return 创建时间
     */
    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    /**
     * 项目构建器
     * <p>
     * 采用建造者模式构建 Project 实例。
     * 在构建时会自动生成唯一ID，并校验 mutable 与 enabled 不能同时为 false。
     * </p>
     */
    public static final class Builder {
        /** DSL来源 */
        private DslSource dslSource;
        /** DSL类型 */
        private DslType dslType;
        /** 触发类型 */
        private TriggerType triggerType;
        /** 关联Git仓库ID */
        private String gitRepoId;
        /** 关联流程定义名称 */
        private String workflowName;
        /** 关联流程定义描述 */
        private String workflowDescription;
        /** 关联流程定义引用标识 */
        private String workflowRef;
        /** 关联流程定义版本 */
        private String workflowVersion;
        /** 流程节点数量 */
        private int steps;
        /** 项目是否启用 */
        private boolean enabled;
        /** 项目状态是否可变 */
        private boolean mutable;
        /** 并发执行策略值 */
        private int concurrent;
        /** 原始DSL文本内容 */
        private String dslText;
        /** 最后修改者标识 */
        private String lastModifiedBy;

        /**
         * 私有构造函数，限制外部直接实例化
         */
        private Builder() {
        }

        /**
         * 创建一个新的 Builder 实例
         *
         * @return 新的 Builder 实例
         */
        public static Builder aReference() {
            return new Builder();
        }

        /**
         * 设置DSL来源
         *
         * @param dslSource DSL来源枚举值
         * @return 当前 Builder 实例
         */
        public Builder dslSource(DslSource dslSource) {
            this.dslSource = dslSource;
            return this;
        }

        /**
         * 设置DSL类型
         *
         * @param dslType DSL类型枚举值
         * @return 当前 Builder 实例
         */
        public Builder dslType(DslType dslType) {
            this.dslType = dslType;
            return this;
        }

        /**
         * 设置触发类型
         *
         * @param triggerType 触发类型枚举值
         * @return 当前 Builder 实例
         */
        public Builder triggerType(TriggerType triggerType) {
            this.triggerType = triggerType;
            return this;
        }

        /**
         * 设置关联Git仓库ID
         *
         * @param gitRepoId Git仓库唯一标识
         * @return 当前 Builder 实例
         */
        public Builder gitRepoId(String gitRepoId) {
            this.gitRepoId = gitRepoId;
            return this;
        }

        /**
         * 设置关联流程定义名称
         *
         * @param workflowName 流程定义名称
         * @return 当前 Builder 实例
         */
        public Builder workflowName(String workflowName) {
            this.workflowName = workflowName;
            return this;
        }

        /**
         * 设置关联流程定义描述
         *
         * @param workflowDescription 流程定义描述
         * @return 当前 Builder 实例
         */
        public Builder workflowDescription(String workflowDescription) {
            this.workflowDescription = workflowDescription;
            return this;
        }

        /**
         * 设置关联流程定义引用标识
         *
         * @param workflowRef 流程定义引用标识
         * @return 当前 Builder 实例
         */
        public Builder workflowRef(String workflowRef) {
            this.workflowRef = workflowRef;
            return this;
        }

        /**
         * 设置关联流程定义版本号
         *
         * @param workflowVersion 流程定义版本号
         * @return 当前 Builder 实例
         */
        public Builder workflowVersion(String workflowVersion) {
            this.workflowVersion = workflowVersion;
            return this;
        }

        /**
         * 设置流程节点数量
         *
         * @param steps 流程节点数量
         * @return 当前 Builder 实例
         */
        public Builder steps(int steps) {
            this.steps = steps;
            return this;
        }

        /**
         * 设置项目启用状态
         *
         * @param enabled 是否启用
         * @return 当前 Builder 实例
         */
        public Builder enabled(boolean enabled) {
            this.enabled = enabled;
            return this;
        }

        /**
         * 设置项目状态是否可变
         *
         * @param mutable 是否可变
         * @return 当前 Builder 实例
         */
        public Builder mutable(boolean mutable) {
            this.mutable = mutable;
            return this;
        }

        /**
         * 设置并发执行策略值
         *
         * @param concurrent 并发策略值
         * @return 当前 Builder 实例
         */
        public Builder concurrent(int concurrent) {
            this.concurrent = concurrent;
            return this;
        }

        /**
         * 设置原始DSL文本内容
         *
         * @param dslText DSL文本内容
         * @return 当前 Builder 实例
         */
        public Builder dslText(String dslText) {
            this.dslText = dslText;
            return this;
        }

        /**
         * 设置最后修改者
         *
         * @param lastModifiedBy 最后修改者标识
         * @return 当前 Builder 实例
         */
        public Builder lastModifiedBy(String lastModifiedBy) {
            this.lastModifiedBy = lastModifiedBy;
            return this;
        }

        /**
         * 构建 Project 实例
         * <p>
         * 当 mutable 与 enabled 同时为 false 时抛出异常，因为此时项目将永远不可用。
         * 自动生成唯一ID并设置最后修改时间为当前时间。
         * </p>
         *
         * @return 构建完成的 Project 实例
         * @throws RuntimeException 当 mutable 与 enabled 同时为 false 时抛出
         */
        public Project build() {
            if (!this.mutable && !this.enabled) {
                throw new RuntimeException("mutable与enabled同时为false时，项目将永不可用");
            }
            Project project = new Project();
            project.id = UUID.randomUUID().toString().replace("-", "");
            project.workflowVersion = this.workflowVersion;
            project.workflowName = this.workflowName;
            project.workflowDescription = this.workflowDescription;
            project.dslSource = this.dslSource;
            project.dslType = this.dslType;
            project.triggerType = this.triggerType;
            project.gitRepoId = this.gitRepoId;
            project.steps = this.steps;
            project.enabled = this.enabled;
            project.mutable = this.mutable;
            project.concurrent = this.concurrent;
            project.workflowRef = this.workflowRef;
            project.dslText = this.dslText;
            project.lastModifiedBy = this.lastModifiedBy;
            project.lastModifiedTime = LocalDateTime.now();
            return project;
        }
    }
}
