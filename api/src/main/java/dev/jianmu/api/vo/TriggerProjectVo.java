package dev.jianmu.api.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 触发项目视图对象
 * <p>
 * 属于api模块vo包，封装手动触发项目后返回的触发器ID信息。
 * </p>
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "触发项目值对象")
public class TriggerProjectVo {
    /** 触发器ID */
    private String triggerId;
}
