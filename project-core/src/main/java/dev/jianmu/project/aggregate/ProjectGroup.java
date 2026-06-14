package dev.jianmu.project.aggregate;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 项目组聚合根
 * <p>
 * 属于 project-core 模块，用于对项目进行分组管理。
 * 每个项目组包含名称、描述、排序、是否展示等属性，
 * 并维护所属项目数量的计数。支持通过内部 Builder 构建实例。
 * </p>
 *
 * @author Daihw
 * @create 2021/11/24 2:28 下午
 */
public class ProjectGroup {
    /** 项目组唯一标识 */
    private String id = UUID.randomUUID().toString().replace("-", "");
    /** 项目组名称 */
    private String name;
    /** 项目组描述 */
    private String description;
    /** 排序值，数值越小越靠前 */
    private Integer sort;
    /** 是否在前端展示 */
    private Boolean isShow;
    /** 项目组中的项目数量 */
    private Integer projectCount = 0;
    /** 项目组创建时间 */
    private LocalDateTime createdTime = LocalDateTime.now();
    /** 项目组最后修改时间 */
    private LocalDateTime lastModifiedTime;

    /**
     * 设置项目组名称
     *
     * @param name 项目组名称
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 设置项目组描述
     *
     * @param description 项目组描述
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * 设置项目组排序值
     *
     * @param sort 排序值，数值越小越靠前
     */
    public void setSort(Integer sort) {
        this.sort = sort;
    }

    /**
     * 设置项目组是否在前端展示
     *
     * @param isShow 是否展示，true表示展示，false表示隐藏
     */
    public void setIsShow(Boolean isShow) {
        this.isShow = isShow;
    }

    /**
     * 设置项目组中的项目数量
     *
     * @param projectCount 项目数量
     */
    public void setProjectCount(Integer projectCount) {
        this.projectCount = projectCount;
    }

    /**
     * 设置最后修改时间为当前时间
     */
    public void setLastModifiedTime() {
        this.lastModifiedTime = LocalDateTime.now();
    }

    /**
     * 获取项目组ID
     *
     * @return 项目组唯一标识
     */
    public String getId() {
        return id;
    }

    /**
     * 获取项目组名称
     *
     * @return 项目组名称
     */
    public String getName() {
        return name;
    }

    /**
     * 获取项目组描述
     *
     * @return 项目组描述
     */
    public String getDescription() {
        return description;
    }

    /**
     * 获取项目组排序值
     *
     * @return 排序值
     */
    public Integer getSort() {
        return sort;
    }

    /**
     * 获取项目组是否展示
     *
     * @return true表示展示，false表示隐藏
     */
    public Boolean getIsShow() {
        return isShow;
    }

    /**
     * 获取项目组中的项目数量
     *
     * @return 项目数量
     */
    public Integer getProjectCount() {
        return projectCount;
    }

    /**
     * 获取项目组创建时间
     *
     * @return 创建时间
     */
    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    /**
     * 获取项目组最后修改时间
     *
     * @return 最后修改时间
     */
    public LocalDateTime getLastModifiedTime() {
        return lastModifiedTime;
    }

    /**
     * 项目组构建器
     * <p>
     * 采用建造者模式构建 ProjectGroup 实例。
     * 在构建时会自动设置最后修改时间为当前时间。
     * </p>
     */
    public static class Builder{
        /** 项目组唯一标识 */
        private String id;
        /** 项目组名称 */
        private String name;
        /** 项目组描述 */
        private String description;
        /** 排序值 */
        private Integer sort;
        /** 是否在前端展示 */
        private Boolean isShow;
        /** 项目组中的项目数量 */
        private Integer projectCount;
        /** 项目组创建时间 */
        private LocalDateTime createdTime;

        /**
         * 构造函数
         */
        public Builder() {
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
         * 设置项目组ID
         *
         * @param id 项目组唯一标识
         * @return 当前 Builder 实例
         */
        public Builder id(String id) {
            this.id = id;
            return this;
        }

        /**
         * 设置项目组名称
         *
         * @param name 项目组名称
         * @return 当前 Builder 实例
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * 设置项目组描述
         *
         * @param description 项目组描述
         * @return 当前 Builder 实例
         */
        public Builder description(String description) {
            this.description = description;
            return this;
        }

        /**
         * 设置项目组排序值
         *
         * @param sort 排序值
         * @return 当前 Builder 实例
         */
        public Builder sort(Integer sort) {
            this.sort = sort;
            return this;
        }

        /**
         * 设置项目组是否展示
         *
         * @param isShow 是否展示
         * @return 当前 Builder 实例
         */
        public Builder isShow(Boolean isShow) {
            this.isShow = isShow;
            return this;
        }

        /**
         * 设置项目组中的项目数量
         *
         * @param projectCount 项目数量
         * @return 当前 Builder 实例
         */
        public Builder projectCount(Integer projectCount) {
            this.projectCount = projectCount;
            return this;
        }

        /**
         * 设置项目组创建时间
         *
         * @param createdTime 创建时间
         * @return 当前 Builder 实例
         */
        public Builder createdTime(LocalDateTime createdTime) {
            this.createdTime = createdTime;
            return this;
        }

        /**
         * 构建 ProjectGroup 实例
         * <p>
         * 自动设置最后修改时间为当前时间。
         * </p>
         *
         * @return 构建完成的项目组实例
         */
        public ProjectGroup build() {
            var projectGroup = new ProjectGroup();
            projectGroup.id = this.id;
            projectGroup.name = this.name;
            projectGroup.description = this.description;
            projectGroup.sort = this.sort;
            projectGroup.isShow = this.isShow;
            projectGroup.projectCount = this.projectCount;
            projectGroup.createdTime = this.createdTime;
            projectGroup.lastModifiedTime = LocalDateTime.now();
            return projectGroup;
        }
    }
}
