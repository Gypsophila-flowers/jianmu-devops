package dev.jianmu.project.event;

/**
 * 项目移入回收站事件
 * <p>
 * 属于 project-core 模块，当项目被移入回收站时发布此领域事件。
 * 携带被移入回收站的项目唯一标识，用于通知其他模块响应项目回收操作。
 * </p>
 *
 * @author Daihw
 * @create 2023/5/22 10:26 上午
 */
public class TrashEvent {
    /** 被移入回收站的项目唯一标识 */
    private String projectId;

    /**
     * 根据项目ID构造回收站事件
     *
     * @param projectId 被移入回收站的项目唯一标识
     */
    public TrashEvent(String projectId) {
        this.projectId = projectId;
    }

    /**
     * 获取项目ID
     *
     * @return 被移入回收站的项目唯一标识
     */
    public String getProjectId() {
        return projectId;
    }
}
