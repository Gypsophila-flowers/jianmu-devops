package dev.jianmu.api.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 任务实例参数视图对象
 * <p>
 * 属于api模块vo包，封装任务实例的参数信息，包括参数引用名称、
 * 输入输出类型、参数类型、是否必填和参数值。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "任务实例参数VO")
public class InstanceParameterVo {
    /** 参数引用名称 */
    private String ref;
    /** 输入输出类型 */
    private String type;
    /** 参数值类型 */
    private String valueType;
    /** 是否必填 */
    private Boolean required;
    /** 参数值 */
    private String value;
}
