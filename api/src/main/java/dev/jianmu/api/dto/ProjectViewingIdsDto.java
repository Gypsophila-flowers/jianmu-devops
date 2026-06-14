package dev.jianmu.api.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 项目ID列表查询数据传输对象
 * <p>
 * 属于api模块dto包，用于根据项目ID列表批量查询项目信息。
 * </p>
 */
@Getter
@Setter
public class ProjectViewingIdsDto {
    /** 项目ID列表 */
    @NotNull(message = "id不能为空")
    private List<String> ids;
}
