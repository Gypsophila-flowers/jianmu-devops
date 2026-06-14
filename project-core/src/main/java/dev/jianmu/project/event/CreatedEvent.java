package dev.jianmu.project.event;

/**
 * 项目创建事件
 * <p>
 * 属于 project-core 模块，当项目被创建时发布此领域事件。
 * 携带被创建项目的唯一标识，用于通知其他模块响应项目创建操作。
 * </p>
 *
 * @author Ethan Liu
 * @create 2021-08-21 18:28
 */
public class CreatedEvent {
    /** 被创建的项目唯一标识 */
    private final String projectId;

    /**
     * 根据项目ID构造创建事件
     *
     * @param projectId 被创建的项目唯一标识
     */
    public CreatedEvent(String projectId) {
        this.projectId = projectId;
    }

    /**
     * 获取项目ID
     *
     * @return 被创建的项目唯一标识
     */
    public String getProjectId() {
        return projectId;
    }
}
