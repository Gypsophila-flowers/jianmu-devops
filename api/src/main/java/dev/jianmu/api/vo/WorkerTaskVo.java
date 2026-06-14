package dev.jianmu.api.vo;

import dev.jianmu.infrastructure.worker.ContainerSpec;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Worker任务视图对象
 * <p>
 * 属于api模块vo包，封装下发给Worker执行的任务信息，包括任务类型、
 * 容器规格、结果文件路径、Volume操作、镜像仓库认证和任务版本等。
 * </p>
 *
 * @author Daihw
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Worker任务Vo")
public class WorkerTaskVo {
    /** 任务类型 */
    @Schema(description = "类型")
    private Type type;

    /** 任务实例ID */
    @Schema(description = "任务实例ID")
    private String taskInstanceId;

    /** 镜像拉取策略 */
    @Schema(description = "拉取策略")
    private String pullStrategy;

    /** 容器规格定义 */
    @Schema(description = "容器规格定义")
    private ContainerSpec containerSpec;

    /** 结果文件地址 */
    @Schema(description = "返回文件地址")
    private String resultFile;

    /** Volume操作信息 */
    @Schema(description = "volume")
    private VolumeVo volume;

    /** 镜像仓库认证信息 */
    @Schema(description = "Auth")
    private Auth auth;

    /** 任务版本号 */
    @Schema(description = "任务版本")
    private Integer version;

    /** Worker任务类型枚举 */
    public enum Type {
        /** 普通任务 */
        TASK,
        /** Volume操作任务 */
        VOLUME
    }
}
