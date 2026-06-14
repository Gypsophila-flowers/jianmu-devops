package dev.jianmu.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 日志订阅数据传输对象
 * <p>
 * 属于api模块dto包，用于SSE方式订阅日志时传递日志读取大小参数。
 * </p>
 *
 * @author Daihw
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "LogSubscribingDto")
public class LogSubscribingDto {
    /** 日志读取大小 */
    @NotNull(message = "参数size不能为空")
    private Integer size;
}
