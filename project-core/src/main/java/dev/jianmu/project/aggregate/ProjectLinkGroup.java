package dev.jianmu.project.aggregate;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 项目与项目组关联实体
 * <p>
 * 属于 project-core 模块，作为项目（Project）与项目组（ProjectGroup）之间的中间关联对象。
 * 记录项目所属的项目组及在该组内的排序位置，支持通过内部 Builder 构建实例。
 * </p>
 *
 * @author Daihw
 * @create 2021/11/24 2:54 下午
 */
public class ProjectLinkGroup {
    /** 关联记录唯一标识 */
    private String id;
    /** 关联的项目唯一标识 */
    private String projectId;
    /** 关联的项目组唯一标识 */
    private String projectGroupId;
    /** 排序值，数值越小越靠前 */
    private Integer sort;
    /** 关联记录创建时间 */
    private final LocalDateTime createdTime = LocalDateTime.now();

    /**
     * 获取关联记录ID
     *
     * @return 关联记录唯一标识
     */
    public String getId() {
        return id;
    }

    /**
     * 获取关联的项目ID
     *
     * @return 项目唯一标识
     */
    public String getProjectId() {
        return projectId;
    }

    /**
     * 获取关联的项目组ID
     *
     * @return 项目组唯一标识
     */
    public String getProjectGroupId() {
        return projectGroupId;
    }

    /**
     * 获取排序值
     *
     * @return 排序值，数值越小越靠前
     */
    public Integer getSort() {
        return sort;
    }

    /**
     * 获取关联记录创建时间
     *
     * @return 创建时间
     */
    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    /**
     * 项目-项目组关联构建器
     * <p>
     * 采用建造者模式构建 ProjectLinkGroup 实例。
     * 在构建时会自动生成唯一ID。
     * </p>
     */
    public static class Builder{
        /** 关联的项目唯一标识 */
        private String projectId;
        /** 关联的项目组唯一标识 */
        private String projectGroupId;
        /** 排序值 */
        private Integer sort;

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
         * 设置关联的项目ID
         *
         * @param projectId 项目唯一标识
         * @return 当前 Builder 实例
         */
        public Builder projectId(String projectId) {
            this.projectId = projectId;
            return this;
        }

        /**
         * 设置关联的项目组ID
         *
         * @param projectGroupId 项目组唯一标识
         * @return 当前 Builder 实例
         */
        public Builder projectGroupId(String projectGroupId) {
            this.projectGroupId = projectGroupId;
            return this;
        }

        /**
         * 设置排序值
         *
         * @param sort 排序值
         * @return 当前 Builder 实例
         */
        public Builder sort(Integer sort) {
            this.sort = sort;
            return this;
        }

        /**
         * 构建 ProjectLinkGroup 实例
         * <p>
         * 自动生成唯一ID。
         * </p>
         *
         * @return 构建完成的项目-项目组关联实例
         */
        public ProjectLinkGroup build() {
            ProjectLinkGroup projectLinkGroup = new ProjectLinkGroup();
            projectLinkGroup.id = UUID.randomUUID().toString().replace("-", "");
            projectLinkGroup.projectId = this.projectId;
            projectLinkGroup.projectGroupId = this.projectGroupId;
            projectLinkGroup.sort = this.sort;
            return projectLinkGroup;
        }
    }
}
