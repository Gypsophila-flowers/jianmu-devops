package dev.jianmu.infrastructure;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * SSE 模板工具类
 * <p>
 * 属于 infrastructure 模块根包，封装 Server-Sent Events (SSE) 的常用操作。
 * 提供 SSE 连接创建和消息发送功能，自动处理发送异常。
 * </p>
 *
 * @author Ethan Liu
 */
@Service
public class SseTemplate {

    /**
     * 创建新的 SSE 发射器，设置无限超时
     *
     * @return SseEmitter 实例
     */
    public SseEmitter newSseEmitter() {
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
        return emitter;
    }

    /**
     * 通过 SSE 发送事件消息，发送失败时自动完成并标记错误
     *
     * @param event      SSE 事件构建器
     * @param sseEmitter SSE 发射器
     */
    public void sendMessage(SseEmitter.SseEventBuilder event, SseEmitter sseEmitter) {
        try {
            sseEmitter.send(event);
        } catch (Exception ex) {
            sseEmitter.completeWithError(ex);
        }
    }
}
