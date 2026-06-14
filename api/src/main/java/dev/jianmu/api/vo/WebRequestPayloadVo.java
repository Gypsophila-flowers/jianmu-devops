package dev.jianmu.api.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Web请求Payload视图对象
 * <p>
 * 属于api模块vo包，封装Webhook请求的Payload数据。
 * </p>
 *
 * @author Daihw
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebRequestPayloadVo {
    /** Webhook请求Payload数据 */
    private String payload;
}
