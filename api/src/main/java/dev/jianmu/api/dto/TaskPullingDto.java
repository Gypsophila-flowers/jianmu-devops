package dev.jianmu.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 任务拉取数据传输对象
 * <p>
 * 属于api模块dto包，用于Kubernetes Worker拉取任务时传递触发器ID参数。
 * </p>
 *
 * @author Daihw
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "LoginDto")
public class TaskPullingDto {
    /** 触发器ID */
    private String triggerId;
}
