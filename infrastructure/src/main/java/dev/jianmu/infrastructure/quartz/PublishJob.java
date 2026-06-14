package dev.jianmu.infrastructure.quartz;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * 定时触发发布任务
 * <p>
 * 属于 infrastructure 模块 quartz 子包，实现 Quartz Job 接口。
 * 当 Cron 触发器触发时，发布 {@link CronTriggerEvent} 事件以启动流程。
 * </p>
 *
 * @author Ethan Liu
 */
@Component
public class PublishJob implements Job {
    /** Spring 事件发布器 */
    private final ApplicationEventPublisher publisher;

    /**
     * 构造定时触发发布任务
     *
     * @param publisher Spring 事件发布器
     */
    public PublishJob(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    /**
     * 执行定时触发任务，从 JobDataMap 中获取触发器ID并发布事件
     *
     * @param context Quartz 任务执行上下文
     * @throws JobExecutionException 任务执行异常
     */
    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        var triggerId = context.getTrigger().getJobDataMap().get("triggerId").toString();
        var evt = CronTriggerEvent.builder().triggerId(triggerId).build();
        this.publisher.publishEvent(evt);
    }
}
