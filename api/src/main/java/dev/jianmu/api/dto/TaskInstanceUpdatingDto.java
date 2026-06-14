package dev.jianmu.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 任务实例更新数据传输对象
 * <p>
 * 属于api模块dto包，用于Worker更新任务实例状态时传递更新信息。
 * 包含任务状态、结果文件路径、退出码和错误信息。
 * </p>
 *
 * @author Daihw
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "更新任务Dto")
public class TaskInstanceUpdatingDto {
    /** 任务状态枚举 */
    public enum Status{
        /** 运行中 */
        RUNNING,
        /** 执行成功 */
        SUCCEED,
        /** 执行失败 */
        FAILED
    }

    /** 任务状态 */
    @NotNull(message = "参数status不能为空")
    @Schema(required = true, description = "任务状态")
    private Status status;

    /** 结果文件路径 */
    @Schema(description = "返回文件")
    private String resultFile;

    /** 退出码 */
    @Schema(description = "退出码")
    private Integer exitCode;

    /** 错误信息 */
    @Schema(description = "错误信息")
    private String errorMsg;
}
