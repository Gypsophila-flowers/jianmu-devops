package dev.jianmu.api.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 项目详情视图对象
 * <p>
 * 属于api模块vo包，封装项目详情页展示所需的所有信息，包括DSL来源、类型、
 * 关联流程定义信息、节点数量、DSL文本、项目组信息等。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "项目详情VO")
public class ProjectDetailVo {
    /** 项目ID */
    private String id;
    /** DSL来源 */
    private String dslSource;
    /** DSL类型 */
    private String dslType;
    /** 触发类型 */
    private String triggerType;
    /** Git仓库ID */
    private String gitRepoId;
    /** 流程名称 */
    private String workflowName;
    /** 流程描述 */
    private String workflowDescription;
    /** 流程定义引用 */
    private String workflowRef;
    /** 流程定义版本 */
    private String workflowVersion;
    /** 步骤数 */
    private int steps;
    /** DSL文本 */
    private String dslText;
    /** 创建时间 */
    private LocalDateTime createdTime;
    /** 最后修改人 */
    private String lastModifiedBy;
    /** 最后修改时间 */
    private LocalDateTime lastModifiedTime;
    /** 项目组ID */
    private String projectGroupId;
    /** 项目组名称 */
    private String projectGroupName;
}
