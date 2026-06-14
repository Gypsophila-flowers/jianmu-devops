package dev.jianmu.infrastructure.storage.vo;

import lombok.*;

/**
 * 日志视图对象
 * <p>
 * 属于 infrastructure 模块 storage.vo 子包，用于封装日志读取结果。
 * 包含最后事件ID和日志数据内容，支持 SSE 推送和分页读取场景。
 * </p>
 *
 * @author Daihw
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LogVo {
    /** 最后事件ID，用于 SSE 推送的标识 */
    private String lastEventId;
    /** 日志数据内容 */
    private String data;
}
