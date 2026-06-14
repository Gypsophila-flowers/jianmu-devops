package dev.jianmu.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 项目搜索数据传输对象
 * <p>
 * 属于api模块dto包，用于按名称搜索项目，继承自分页DTO。
 * </p>
 *
 * @author Ethan Liu
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "项目搜索DTO")
public class ProjectSearchDto extends PageDto {
    /** 项目名称 */
    private String name;
}
