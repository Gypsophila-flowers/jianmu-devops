package dev.jianmu.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 任务实例确认数据传输对象
 * <p>
 * 属于api模块dto包，用于Worker确认接受任务时传递任务版本号。
 * </p>
 *
 * @author Daihw
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "任务实例确定Dto")
public class TaskInstanceAcceptingDto {
    /** 任务版本号 */
    @NotNull(message = "参数version不能为空")
    @Schema(required = true, description = "任务版本")
    private Integer version;
}
