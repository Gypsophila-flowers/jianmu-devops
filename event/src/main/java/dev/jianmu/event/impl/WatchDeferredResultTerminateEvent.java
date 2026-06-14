package dev.jianmu.event.impl;

import lombok.*;

/**
 * Watch延迟结果终止事件，属于event模块。
 * <p>
 * 当需要终止指定Watch的延迟结果（DeferredResult）时触发此事件。
 * 订阅者接收到此事件后，应终止对应WorkerId和BusinessId关联的
 * 延迟结果对象，停止相关监听并释放资源。
 * </p>
 *
 * @author Daihw
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class WatchDeferredResultTerminateEvent extends BaseEvent {

    /**
     * 需要终止延迟结果的Worker标识。
     */
    private String workerId;

    /**
     * 关联的业务标识，用于定位具体的业务监听上下文。
     */
    private String businessId;
}
