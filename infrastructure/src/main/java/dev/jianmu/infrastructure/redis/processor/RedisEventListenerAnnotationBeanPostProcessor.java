package dev.jianmu.infrastructure.redis.processor;

import dev.jianmu.event.Event;
import dev.jianmu.infrastructure.redis.annotation.RedisEventListener;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.listener.adapter.MessageListenerAdapter;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * Redis 事件监听器注解后处理器
 * <p>
 * 属于 infrastructure 模块 redis.processor 子包，当事件类型配置为 "redis" 时生效。
 * 扫描所有标注了 {@link RedisEventListener} 注解的方法，
 * 自动创建 {@link MessageListenerAdapter} 并注册到 ADAPTERS 静态映射中，
 * 供 {@link dev.jianmu.infrastructure.redis.config.RedisConfig} 使用。
 * </p>
 *
 * @author Daihw
 */
@ConditionalOnProperty(prefix = "jianmu.event", name = "type", havingValue = "redis")
@Component
public class RedisEventListenerAnnotationBeanPostProcessor implements BeanPostProcessor {
    /** 事件主题到消息监听适配器的映射，供 RedisConfig 注册使用 */
    public static final Map<String, MessageListenerAdapter> ADAPTERS = new HashMap<>();

    /**
     * 在 Bean 初始化前扫描带有 {@link RedisEventListener} 注解的方法，
     * 创建消息监听适配器并注册到 ADAPTERS 映射中
     *
     * @param bean     待处理的 Bean 实例
     * @param beanName Bean 名称
     * @return 处理后的 Bean 实例
     * @throws BeansException Bean 处理异常
     */
    @Nullable
    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
        var methods = bean.getClass().getDeclaredMethods();
        for (Method method : methods) {
            if (!method.isAnnotationPresent(RedisEventListener.class)) {
                continue;
            }
            if (method.isBridge()) {
                continue;
            }
            Event event;
            try {
                event = (Event) method.getParameterTypes()[0].getDeclaredConstructor().newInstance();
            } catch (Exception e) {
                e.printStackTrace();
                throw new RuntimeException(e);
            }
            var topic = event.getTopic();
            var messageListenerAdapter = new MessageListenerAdapter(bean, "receiveMessage");
            if (ADAPTERS.containsKey(topic)) {
                throw new RuntimeException("redis topic is repeated, " + topic);
            }
            ADAPTERS.put(topic, messageListenerAdapter);
            // fix: Cannot invoke "org.springframework.data.redis.listener.adapter.MessageListenerAdapter$MethodInvoker.getMethodName()" because "this.invoker" is null
            messageListenerAdapter.afterPropertiesSet();
        }
        return bean;
    }

    /**
     * Bean 初始化后处理，直接返回原始 Bean
     *
     * @param bean     待处理的 Bean 实例
     * @param beanName Bean 名称
     * @return 原始 Bean 实例
     * @throws BeansException Bean 处理异常
     */
    @Nullable
    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        return bean;
    }
}

