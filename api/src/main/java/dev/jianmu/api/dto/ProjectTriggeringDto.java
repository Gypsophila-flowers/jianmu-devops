package dev.jianmu.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 项目触发数据传输对象
 * <p>
 * 属于api模块dto包，用于手动触发项目执行时传递触发器参数。
 * 包含触发器参数列表，支持将参数转换为Map格式。
 * </p>
 *
 * @author Daihw
 */
@Getter
@Schema(description = "项目触发Dto")
public class ProjectTriggeringDto {
    /** 触发器参数列表 */
    @Valid
    @Schema(description = "触发器参数")
    private List<TriggerParamVo> triggerParams;

    /**
     * 将触发器参数列表转换为Map
     *
     * @return 参数名与值的映射
     */
    public Map<String, Object> toMap() {
        if (this.triggerParams == null) {
            return Map.of();
        }
        return this.triggerParams.stream()
                .filter(t -> t.getValue() != null)
                .collect(Collectors.toMap(TriggerParamVo::getName, TriggerParamVo::getValue, (k1, k2) -> k2));
    }

    /**
     * 触发器参数视图对象
     */
    @Getter
    public static class TriggerParamVo {
        /** 参数名称 */
        @NotBlank(message = "参数名称不能为空")
        private String name;
        /** 参数值 */
        private Object value;
    }
}
