package dev.jianmu.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 日志随机读取数据传输对象
 * <p>
 * 属于api模块dto包，用于随机位置读取日志时传递起始行号和读取大小参数。
 * </p>
 *
 * @author Daihw
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "LogRandomSubscribingDto")
public class LogRandomSubscribingDto {
    /** 起始行号 */
    @NotNull(message = "参数size不能为空")
    private Integer line;
    /** 读取行数 */
    @NotNull(message = "参数size不能为空")
    private Integer size;
}
