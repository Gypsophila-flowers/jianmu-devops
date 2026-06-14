package dev.jianmu.infrastructure.redis.annotation;

import java.lang.annotation.*;

/**
 * Redis 事件监听器注解
 * <p>
 * 属于 infrastructure 模块 redis.annotation 子包，标注在方法上，
 * 用于标识该方法为 Redis 事件监听器。被标注的方法将由
 * {@link dev.jianmu.infrastructure.redis.processor.RedisEventListenerAnnotationBeanPostProcessor}
 * 自动扫描并注册为 Redis 消息监听器。
 * </p>
 *
 * @author Daihw
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RedisEventListener {
}

