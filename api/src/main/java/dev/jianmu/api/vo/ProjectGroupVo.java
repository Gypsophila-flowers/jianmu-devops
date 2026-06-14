package dev.jianmu.api.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 项目组视图对象
 * <p>
 * 属于api模块vo包，封装项目组的展示信息，包括名称、描述、排序、
 * 项目数量、创建时间、是否默认分组和是否首页展示等。
 * </p>
 *
 * @author Daihw
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "项目组Vo")
public class ProjectGroupVo {
    /** 项目组ID */
    @Schema(description = "ID")
    private String id;
    /** 项目组名称 */
    @Schema(description = "名称")
    private String name;
    /** 项目组描述 */
    @Schema(description = "描述")
    private String description;
    /** 排序序号 */
    @Schema(description = "排序")
    private Integer sort;
    /** 项目数量 */
    @Schema(description = "项目数")
    private Integer projectCount;
    /** 创建时间 */
    @Schema(description = "创建时间")
    private LocalDateTime createdTime;
    /** 最后修改时间 */
    @Schema(description = "最后修改时间")
    private LocalDateTime lastModifiedTime;
    /** 是否为默认分组 */
    @Schema(description = "是否是默认分组")
    private Boolean isDefaultGroup;
    /** 是否首页展示 */
    @Schema(description = "是否首页展示")
    private Boolean isShow;
}
