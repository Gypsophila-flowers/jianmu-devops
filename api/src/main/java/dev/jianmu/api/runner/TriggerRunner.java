package dev.jianmu.api.runner;

import dev.jianmu.application.service.TriggerApplication;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 触发器运行器
 * <p>
 * 属于api模块runner包，应用启动时自动启动所有Cron触发器。
 * 确保应用重启后定时触发器能够恢复执行。
 * </p>
 *
 * @author Ethan Liu
 */
@Component
@Slf4j
public class TriggerRunner implements ApplicationRunner {
    /** 触发器应用服务 */
    private final TriggerApplication triggerApplication;

    public TriggerRunner(TriggerApplication triggerApplication) {
        this.triggerApplication = triggerApplication;
    }

    /**
     * 应用启动时启动所有触发器
     *
     * @param args 应用启动参数
     * @throws Exception 执行异常
     */
    @Override
    public void run(ApplicationArguments args) throws Exception {
        this.triggerApplication.startTriggers();
    }
}
