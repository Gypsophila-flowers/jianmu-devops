package dev.jianmu.api.dto;

import dev.jianmu.workflow.aggregate.process.ProcessStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 流程实例查询数据传输对象
 * <p>
 * 属于api模块dto包，用于流程实例的条件搜索，继承自分页DTO。
 * 支持按ID、名称、流程版本和状态进行过滤查询。
 * </p>
 *
 * @author Ethan Liu
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "流程实例查询DTO")
public class WorkflowInstanceSearchDto extends PageDto {
    /** 流程实例ID */
    private String id;
    /** 流程实例名称 */
    private String name;
    /** 流程版本 */
    private String workflowVersion;
    /** 流程状态 */
    private ProcessStatus status;
}
