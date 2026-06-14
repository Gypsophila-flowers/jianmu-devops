package dev.jianmu.api.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * API错误信息视图对象
 * <p>
 * 属于api模块vo包，封装REST API异常响应的标准格式，
 * 包括HTTP状态码、时间戳、错误信息和描述。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "API 异常信息包装类")
public class ErrorMessage {
    /** HTTP错误码 */
    @Schema(description = "HTTP 错误码")
    private int statusCode;
    /** 时间戳 */
    @Schema(description = "时间戳")
    private LocalDateTime timestamp;
    /** 错误信息 */
    @Schema(description = "错误信息")
    private String message;
    /** 错误描述 */
    @Schema(description = "描述")
    private String description;
}
