package dev.jianmu.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 命名空间查询数据传输对象
 * <p>
 * 属于api模块dto包，用于按名称搜索密钥命名空间，继承自分页DTO。
 * </p>
 *
 * @author Ethan Liu
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Namespace查询DTO")
public class NamespaceSearchDto extends PageDto {
    /** 命名空间名称 */
    private String name;
}
