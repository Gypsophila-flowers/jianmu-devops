package dev.jianmu.project.event;

/**
 * 项目删除事件
 * <p>
 * 属于 project-core 模块，当项目被删除时发布此领域事件。
 * 携带被删除项目的唯一标识，用于通知其他模块响应项目删除操作。
 * </p>
 *
 * @author Ethan Liu
 * @create 2021-08-21 18:31
 */
public class DeletedEvent {
    /** 被删除的项目唯一标识 */
    private final String projectId;

    /**
     * 根据项目ID构造删除事件
     *
     * @param projectId 被删除的项目唯一标识
     */
    public DeletedEvent(String projectId) {
        this.projectId = projectId;
    }

    /**
     * 获取项目ID
     *
     * @return 被删除的项目唯一标识
     */
    public String getProjectId() {
        return projectId;
    }
}
