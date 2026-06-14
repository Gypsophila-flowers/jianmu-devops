package dev.jianmu.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 项目查看数据传输对象
 * <p>
 * 属于api模块dto包，用于前端分页查询项目列表。
 * 继承自分页DTO，支持按项目组、名称和排序类型进行过滤查询。
 * </p>
 *
 * @author Daihw
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "项目查看Dto")
public class ProjectViewingDto extends PageDto {
    /**
     * 项目排序类型枚举
     */
    public enum SortType{
        DEFAULT_SORT,
        LAST_MODIFIED_TIME,
        LAST_EXECUTION_TIME
    }
    /** 项目组ID */
    private String projectGroupId;
    /** 项目名称 */
    private String name;
    /** 排序类型 */
    private SortType sortType;

    /**
     * 获取排序类型名称
     *
     * @return 排序类型名称字符串
     */
    public String getSortTypeName() {
        if (this.sortType == null) {
            return SortType.DEFAULT_SORT.name();
        }
        return this.sortType.name();
    }
}
