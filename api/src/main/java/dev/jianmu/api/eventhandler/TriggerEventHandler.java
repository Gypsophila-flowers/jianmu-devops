package dev.jianmu.api.eventhandler;

import dev.jianmu.application.event.CronEvent;
import dev.jianmu.application.event.ManualEvent;
import dev.jianmu.application.event.WebhookEvent;
import dev.jianmu.application.service.ProjectApplication;
import dev.jianmu.application.service.TriggerApplication;
import dev.jianmu.infrastructure.quartz.CronTriggerEvent;
import dev.jianmu.trigger.event.TriggerEvent;
import dev.jianmu.trigger.event.TriggerFailedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.LocalDateTime;

/**
 * 触发器事件处理器
 * <p>
 * 属于api模块eventhandler包，监听Cron定时触发、Webhook触发、手动触发等事件，
 * 负责触发器的创建、更新、删除以及项目触发执行。
 * </p>
 *
 * @author Ethan Liu
 */
@Component
@Slf4j
public class TriggerEventHandler {
    /** 项目应用服务 */
    private final ProjectApplication projectApplication;
    /** 触发器应用服务 */
    private final TriggerApplication triggerApplication;

    public TriggerEventHandler(ProjectApplication projectApplication, TriggerApplication triggerApplication) {
        this.projectApplication = projectApplication;
        this.triggerApplication = triggerApplication;
    }

    /**
     * 处理Cron定时触发事件
     *
     * @param cronTriggerEvent Cron触发事件
     */
    @EventListener
    public void handleCronTriggerEvent(CronTriggerEvent cronTriggerEvent) {
        // 处理quartz触发的事件
        log.info("Got CronTriggerEvent: {} at: {}", cronTriggerEvent, LocalDateTime.now());
        this.triggerApplication.trigger(cronTriggerEvent.getTriggerId());
    }

    /**
     * 处理触发事件，异步触发项目执行
     *
     * @param triggerEvent 触发事件
     */
    @Async
    @EventListener
    public void handleTriggerEvent(TriggerEvent triggerEvent) {
        // 触发项目模块
        log.info("Got TriggerEvent: {} at: {}", triggerEvent, triggerEvent.getOccurredTime());
        this.projectApplication.trigger(triggerEvent.getProjectId(), triggerEvent.getId(), triggerEvent.getTriggerType(), triggerEvent.getOccurredTime());
    }

    /**
     * 处理Cron事件，创建或更新Cron触发器
     *
     * @param cronEvent Cron事件
     */
    @TransactionalEventListener
    public void handleCronEvent(CronEvent cronEvent) {
        // 创建Cron触发器
        this.triggerApplication.saveOrUpdate(cronEvent.getProjectId(), cronEvent.getSchedule());
    }

    /**
     * 处理Webhook事件，创建或更新Webhook触发器
     *
     * @param webhookEvent Webhook事件
     */
    @TransactionalEventListener
    public void handleWebhookEvent(WebhookEvent webhookEvent) {
        // 创建Webhook触发器
        this.triggerApplication.saveOrUpdate(webhookEvent.getProjectId(), webhookEvent.getWebhook());
    }

    /**
     * 处理手动触发事件，删除关联的触发器
     *
     * @param manualEvent 手动触发事件
     */
    @TransactionalEventListener
    public void handleManualEvent(ManualEvent manualEvent) {
        // 删除相关触发器
        this.triggerApplication.deleteByProjectId(manualEvent.getProjectId());
    }

    /**
     * 处理触发失败事件，更新触发器状态
     *
     * @param triggerFailedEvent 触发失败事件
     */
    @Async
    @EventListener
    public void handleTriggerFailedEvent(TriggerFailedEvent triggerFailedEvent) {
        // 修改Webhook状态
        this.triggerApplication.updateTriggerStatus(triggerFailedEvent.getTriggerId(), triggerFailedEvent.getTriggerType());
    }
 }
