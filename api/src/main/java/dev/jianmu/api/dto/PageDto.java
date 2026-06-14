package dev.jianmu.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 分页数据传输对象
 * <p>
 * 属于api模块dto包，作为所有分页查询DTO的基类。
 * 包含页码和每页大小两个基本分页参数。
 * </p>
 *
 * @author Ethan Liu
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "分页DTO")
public class PageDto {
    /** 页码 */
    @Schema(required = true)
    private int pageNum;
    /** 每页大小 */
    @Schema(required = true)
    private int pageSize;
}
