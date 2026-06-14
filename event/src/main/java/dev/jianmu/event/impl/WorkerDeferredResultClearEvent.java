package dev.jianmu.event.impl;

import lombok.*;

/**
 * Worker延迟结果清除事件，属于event模块。
 * <p>
 * 当需要清除指定Worker的延迟结果（DeferredResult）时触发此事件。
 * 订阅者接收到此事件后，应清除对应WorkerId关联的延迟结果对象，
 * 释放相关资源。
 * </p>
 *
 * @author Daihw
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class WorkerDeferredResultClearEvent extends BaseEvent {

    /**
     * 需要清除延迟结果的Worker标识。
     */
    private String workerId;
}
