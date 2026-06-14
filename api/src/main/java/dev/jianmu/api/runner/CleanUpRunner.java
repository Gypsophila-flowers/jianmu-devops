package dev.jianmu.api.runner;

import dev.jianmu.application.service.ProjectApplication;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.dao.DeadlockLoserDataAccessException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

/**
 * 清理运行器
 * <p>
 * 属于api模块runner包，应用启动时自动执行项目数据清理操作。
 * 清理已删除项目的残留数据，支持死锁重试。
 * </p>
 *
 * @author Ethan Liu
 */
@Component
@Slf4j
public class CleanUpRunner implements ApplicationRunner {
    /** 项目应用服务 */
    private final ProjectApplication projectApplication;

    public CleanUpRunner(ProjectApplication projectApplication) {
        this.projectApplication = projectApplication;
    }

    /**
     * 应用启动时执行自动清理，支持死锁重试
     *
     * @param args 应用启动参数
     * @throws Exception 执行异常
     */
    @Retryable(
            value = {DeadlockLoserDataAccessException.class, CannotAcquireLockException.class},
            maxAttempts = 5,
            backoff = @Backoff(delay = 1000L, multiplier = 2),
            listeners = "retryListener"
    )
    @Override
    public void run(ApplicationArguments args) throws Exception {
        this.projectApplication.autoClean();
    }
}
