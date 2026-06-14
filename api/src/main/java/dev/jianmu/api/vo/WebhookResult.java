package dev.jianmu.api.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Webhook触发结果视图对象
 * <p>
 * 属于api模块vo包，封装Webhook触发后返回的项目ID和触发器ID。
 * </p>
 *
 * @author Daihw
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebhookResult {
    /** 项目ID */
    private String projectId;
    /** 触发器ID */
    private String triggerId;
}
