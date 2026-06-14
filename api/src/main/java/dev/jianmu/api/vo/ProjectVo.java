package dev.jianmu.api.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 项目视图对象
 * <p>
 * 属于api模块vo包，封装项目列表展示所需的信息，包括项目基本信息、
 * 来源、DSL类型、触发类型、执行状态、时间信息和缓存配置等。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "项目VO")
public class ProjectVo {
    /** 项目来源枚举 */
    public enum Source {
        /** 来自Git仓库 */
        GIT,
        /** 本地创建 */
        LOCAL
    }

    /** DSL类型枚举 */
    public enum DslType {
        /** 工作流类型 */
        WORKFLOW,
        /** 流水线类型 */
        PIPELINE
    }

    /** 项目ID */
    @Schema(description = "项目ID")
    private String id;
    /** 项目名称 */
    @Schema(description = "项目名称")
    private String name;
    /** 项目描述 */
    @Schema(description = "项目描述")
    private String description;
    /** 流程定义引用 */
    @Schema(description = "ref")
    private String workflowRef;
    /** 项目来源 */
    @Schema(description = "项目来源")
    private Source source;
    /** DSL类型 */
    @Schema(description = "DSL类型")
    private DslType dslType;
    /** 触发类型 */
    @Schema(description = "触发类型")
    private String triggerType;
    /** 项目是否启用 */
    @Schema(description = "项目状态")
    private boolean enabled;
    /** 状态是否可变 */
    @Schema(description = "状态是否可变")
    private boolean mutable;
    /** 可否并发执行 */
    @Schema(description = "可否并发执行")
    private int concurrent;
    /** Git仓库ID */
    @Schema(description = "Git库ID")
    private String gitRepoId;
    /** 流程实例ID */
    @Schema(description = "流程实例ID")
    private String workflowInstanceId;
    /** 流程实例序号 */
    @Schema(description = "流程实例序号")
    private int serialNo;
    /** 触发时间 */
    @Schema(description = "触发时间")
    private LocalDateTime occurredTime;
    /** 开始执行时间 */
    @Schema(description = "开始执行时间")
    private LocalDateTime startTime;
    /** 挂起时间 */
    @Schema(description = "挂起时间")
    private LocalDateTime suspendedTime;
    /** 最后执行时间 */
    @Schema(description = "最后执行时间")
    private LocalDateTime latestTime;
    /** 下次执行时间 */
    @Schema(description = "下次执行时间")
    private LocalDateTime nextTime;
    /** 最后一次执行状态 */
    @Schema(description = "最后一次执行状态")
    private String status;
    /** 缓存配置列表 */
    @Schema(description = "缓存")
    private List<String> caches;
}
