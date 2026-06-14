package dev.jianmu.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Webhook请求数据传输对象
 * <p>
 * 属于api模块dto包，用于分页查询指定项目的Webhook请求记录。
 * 继承自分页DTO，必须指定项目ID。
 * </p>
 *
 * @author Ethan Liu
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "WebRequest DTO")
public class WebRequestDto extends PageDto {
    /** 项目ID */
    @NotEmpty(message = "projectId不能为空")
    private String projectId;
}
