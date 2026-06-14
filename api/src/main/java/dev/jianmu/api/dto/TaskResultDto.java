package dev.jianmu.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 任务执行结果数据传输对象
 * <p>
 * 属于api模块dto包，用于传递任务执行完成后的结果信息。
 * 包含任务实例ID、命令状态码、执行是否成功、结果文件路径等。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TaskResultDto {
    /** 任务实例ID */
    private String taskInstanceId;
    /** 命令状态码 */
    private int cmdStatusCode;
    /** 执行是否成功 */
    private boolean succeeded;
    /** 结果文件路径 */
    private String resultFile;
}
