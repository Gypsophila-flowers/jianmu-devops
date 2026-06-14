package dev.jianmu.task.aggregate;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 存储卷聚合根，属于 task-core 模块。
 * <p>
 * 表示任务执行过程中的持久化存储卷。支持两种作用域：工作流级别（WORKFLOW）
 * 和项目级别（PROJECT）。提供存储卷的激活、标记污染、清理等生命周期管理方法。
 * 存储卷与Worker关联，在Worker上创建并挂载到任务实例中使用。
 * </p>
 *
 * @author <a href="https://gitee.com/ethan-liu">Ethan Liu</a>
 */
public class Volume {
    /**
     * 默认构造器
     */
    public Volume() {
    }

    /**
     * 存储卷作用域枚举
     */
    public enum Scope {
        /** 工作流级别作用域 */
        WORKFLOW,
        /** 项目级别作用域 */
        PROJECT,
    }

    /** 存储卷ID */
    private String id;
    /** 存储卷名称 */
    private String name;
    /** 存储卷作用域 */
    private Scope scope;
    /** 关联的流程定义引用 */
    private String workflowRef;
    /** 关联的Worker ID */
    private String workerId;
    /** 是否可用 */
    private boolean available = false;
    /** 是否被标记为污染（删除失败） */
    private boolean taint = false;
    /** 是否正在清理中 */
    private boolean cleaning = false;
    /** 创建时间，自动设置为当前时间 */
    private final LocalDateTime createdTime = LocalDateTime.now();
    /** 变为可用的时间 */
    private LocalDateTime availableTime;

    /**
     * 激活存储卷，将其绑定到指定Worker并标记为可用状态
     *
     * @param workerId 执行该存储卷操作的Worker ID
     */
    public void activate(String workerId) {
        this.workerId = workerId;
        this.available = true;
        this.cleaning = false;
        this.availableTime = LocalDateTime.now();
    }

    /**
     * 标记存储卷为污染状态，表示删除失败
     */
    public void taint() {
        this.taint = true;
    }

    /**
     * 将存储卷标记为正在清理状态，同时设为不可用
     */
    public void clean() {
        this.cleaning = true;
        this.available = false;
    }

    /**
     * 获取挂载名称。若关联了流程定义引用，则格式为"流程引用_名称"；否则直接返回名称
     *
     * @return 挂载名称
     */
    public String getMountName() {
        if (this.workflowRef == null) {
            return this.name;
        }
        return this.workflowRef + "_" + this.name;
    }

    /**
     * 获取存储卷ID
     *
     * @return 存储卷ID
     */
    public String getId() {
        return id;
    }

    /**
     * 获取存储卷名称
     *
     * @return 存储卷名称
     */
    public String getName() {
        return name;
    }

    /**
     * 获取存储卷作用域
     *
     * @return 存储卷作用域
     */
    public Scope getScope() {
        return scope;
    }

    /**
     * 获取关联的流程定义引用
     *
     * @return 流程定义引用
     */
    public String getWorkflowRef() {
        return workflowRef;
    }

    /**
     * 获取关联的Worker ID
     *
     * @return Worker ID
     */
    public String getWorkerId() {
        return workerId;
    }

    /**
     * 判断存储卷是否可用
     *
     * @return 如果可用返回true，否则返回false
     */
    public boolean isAvailable() {
        return available;
    }

    /**
     * 判断存储卷是否被标记为污染（删除失败）
     *
     * @return 如果被污染返回true，否则返回false
     */
    public boolean isTainted() {
        return taint;
    }

    /**
     * 判断存储卷是否正在清理中
     *
     * @return 如果正在清理返回true，否则返回false
     */
    public boolean isCleaning() {
        return cleaning;
    }

    /**
     * 获取存储卷创建时间
     *
     * @return 创建时间
     */
    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    /**
     * 获取存储卷变为可用的时间
     *
     * @return 可用时间，若尚未激活则返回null
     */
    public LocalDateTime getAvailableTime() {
        return availableTime;
    }

    /**
     * Volume 的构建器，用于创建 Volume 实例。
     * <p>
     * 采用建造者模式，支持链式调用设置各属性值，最终通过 {@link #build()} 构建实例。
     * ID默认使用UUID生成（去除连字符）。
     * </p>
     */
    public static final class Builder {
        /** 存储卷ID，默认使用UUID生成（去除连字符） */
        // TODO 暂时使用UUID的值
        private String id = UUID.randomUUID().toString().replace("-", "");
        /** 存储卷名称 */
        private String name;
        /** 存储卷作用域 */
        private Scope scope;
        /** 关联的流程定义引用 */
        private String workflowRef;

        /**
         * 私有构造器，限制外部直接实例化
         */
        private Builder() {
        }

        /**
         * 创建 Volume 构建器实例
         *
         * @return 新的构建器实例
         */
        public static Builder aVolume() {
            return new Builder();
        }

        /**
         * 设置存储卷名称
         *
         * @param name 存储卷名称
         * @return 当前构建器实例
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * 设置存储卷作用域
         *
         * @param scope 存储卷作用域
         * @return 当前构建器实例
         */
        public Builder scope(Scope scope) {
            this.scope = scope;
            return this;
        }

        /**
         * 设置关联的流程定义引用
         *
         * @param workflowRef 流程定义引用
         * @return 当前构建器实例
         */
        public Builder workflowRef(String workflowRef) {
            this.workflowRef = workflowRef;
            return this;
        }

        /**
         * 构建 Volume 实例
         *
         * @return 构建完成的 Volume 实例
         */
        public Volume build() {
            Volume volume = new Volume();
            volume.name = this.name;
            volume.id = this.id;
            volume.scope = this.scope;
            volume.workflowRef = this.workflowRef;
            return volume;
        }
    }
}
