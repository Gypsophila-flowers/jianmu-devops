package dev.jianmu.infrastructure;

import dev.jianmu.task.service.InstanceDomainService;
import dev.jianmu.workflow.service.ParameterDomainService;
import dev.jianmu.workflow.service.WorkflowInstanceDomainService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.RetryCallback;
import org.springframework.retry.RetryContext;
import org.springframework.retry.RetryListener;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.security.web.firewall.HttpFirewall;
import org.springframework.security.web.firewall.StrictHttpFirewall;
import org.springframework.web.servlet.config.annotation.AsyncSupportConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.lang.reflect.Method;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * @author Ethan Liu
 * @class AppConfig
 * @description 自定义Bean配置类
 * @create 2021-03-17 16:49
 */
@Slf4j
@Configuration
public class AppConfig implements AsyncConfigurer, WebMvcConfigurer {
    /** 日志记录器 */
    private static final Logger logger = LoggerFactory.getLogger(AppConfig.class);

    /**
     * 创建流程实例领域服务 Bean
     *
     * @return 流程实例领域服务实例
     */
    @Bean
    public WorkflowInstanceDomainService createWorkflowInstanceDomainService() {
        return new WorkflowInstanceDomainService();
    }

    /**
     * 创建任务实例领域服务 Bean
     *
     * @return 任务实例领域服务实例
     */
    @Bean
    public InstanceDomainService createInstanceDomainService() {
        return new InstanceDomainService();
    }

    /**
     * 创建参数领域服务 Bean
     *
     * @return 参数领域服务实例
     */
    @Bean
    public ParameterDomainService createParameterDomainService() {
        return new ParameterDomainService();
    }

    /**
     * 创建允许 URL 编码斜线的 HTTP 防火墙 Bean
     *
     * @return 配置好的 HttpFirewall 实例
     */
    @Bean
    public HttpFirewall allowUrlEncodedSlashHttpFirewall() {
        StrictHttpFirewall firewall = new StrictHttpFirewall();
        firewall.setAllowUrlEncodedSlash(true);
        return firewall;
    }

    /**
     * 获取异步任务执行器，配置核心线程数、最大线程数和队列容量
     *
     * @return 异步任务执行器
     */
    @Bean
    @Override
    public Executor getAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        //核心线程数10：线程池创建时候初始化的线程数
        executor.setCorePoolSize(10);
        //最大线程数20：线程池最大的线程数，只有在缓冲队列满了之后才会申请超过核心线程数的线程
        executor.setMaxPoolSize(20);
        //缓冲队列200：用来缓冲执行任务的队列
        executor.setQueueCapacity(200);
        //允许线程的空闲时间60秒：当超过了核心线程出之外的线程在空闲时间到达之后会被销毁
        executor.setKeepAliveSeconds(60);
        //线程池对拒绝任务的处理策略：这里采用了CallerRunsPolicy策略，
        // 当线程池没有处理能力的时候，该策略会直接在 execute 方法的调用线程中运行被拒绝的任务；
        // 如果执行程序已关闭，则会丢弃该任务
        executor.setThreadNamePrefix("asyncTask-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        return executor;
    }

    /**
     * 获取异步方法未捕获异常处理器
     *
     * @return 异步异常处理器
     */
    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return new SpringAsyncExceptionHandler();
    }

    /**
     * Spring 异步方法未捕获异常处理器
     * <p>
     * 当异步方法执行抛出未捕获异常时，记录错误日志。
     * </p>
     */
    static class SpringAsyncExceptionHandler implements AsyncUncaughtExceptionHandler {
        /**
         * 处理异步方法未捕获的异常
         *
         * @param throwable 异常对象
         * @param method    发生异常的方法
         * @param obj       方法的参数
         */
        @Override
        public void handleUncaughtException(Throwable throwable, Method method, Object... obj) {
            logger.error("Async方法执行异常", throwable);
        }
    }

    /**
     * 创建 MVC 异步任务执行器
     *
     * @return MVC 任务执行器
     */
    @Bean
    public ThreadPoolTaskExecutor mvcTaskExecutor() {
        ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
        taskExecutor.setCorePoolSize(10);
        taskExecutor.setMaxPoolSize(10);
        return taskExecutor;
    }

    /**
     * 配置异步支持，设置任务执行器和超时时间
     *
     * @param configurer 异步支持配置器
     */
    public void configureAsyncSupport(AsyncSupportConfigurer configurer) {
        configurer.setTaskExecutor(mvcTaskExecutor());
        configurer.setDefaultTimeout(60000L);
    }

    /**
     * 创建重试监听器 Bean，记录重试过程中的异常信息
     *
     * @return 重试监听器
     */
    @Bean
    public RetryListener retryListener() {
        return new RetryListener() {
            @Override
            public <T, E extends Throwable> void onError(
                    RetryContext context, RetryCallback<T, E> callback, Throwable throwable) {
                String exceptionName = throwable.getClass().getSimpleName();
                log.warn("[{}] Try count: {}", exceptionName, context.getRetryCount());
                log.warn("[{}] Try method: {}", exceptionName, context.getAttribute("context.name"));
                log.warn("[{}] Try exception: {}", exceptionName, throwable.toString());
            }
        };
    }
}
