package dev.jianmu.project.event;

/**
 * 项目移动事件
 * <p>
 * 属于 project-core 模块，当项目从一个项目组移动到另一个项目组时发布此领域事件。
 * 携带项目ID和目标项目组ID，用于通知其他模块响应项目分组变更操作。
 * </p>
 *
 * @author Daihw
 * @create 2022/3/14 3:21 下午
 */
public class MovedEvent {
    /** 被移动的项目唯一标识 */
    private String projectId;
    /** 目标项目组唯一标识 */
    private String projectGroupId;

    /**
     * 根据项目ID和目标项目组ID构造移动事件
     *
     * @param projectId      被移动的项目唯一标识
     * @param projectGroupId 目标项目组唯一标识
     */
    public MovedEvent(String projectId, String projectGroupId) {
        this.projectId = projectId;
        this.projectGroupId = projectGroupId;
    }

    /**
     * 获取项目ID
     *
     * @return 被移动的项目唯一标识
     */
    public String getProjectId() {
        return projectId;
    }

    /**
     * 获取目标项目组ID
     *
     * @return 目标项目组唯一标识
     */
    public String getProjectGroupId() {
        return projectGroupId;
    }
}
