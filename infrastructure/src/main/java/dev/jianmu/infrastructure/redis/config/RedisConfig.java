package dev.jianmu.infrastructure.redis.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.listener.PatternTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import static dev.jianmu.infrastructure.redis.processor.RedisEventListenerAnnotationBeanPostProcessor.ADAPTERS;

/**
 * Redis 配置类
 * <p>
 * 属于 infrastructure 模块 redis.config 子包，当事件类型配置为 "redis" 时生效。
 * 配置 RedisTemplate 序列化策略和 Redis 消息监听容器，
 * 自动注册所有标注了 {@link dev.jianmu.infrastructure.redis.annotation.RedisEventListener} 的监听器。
 * </p>
 *
 * @author Daihw
 */
@ConditionalOnProperty(prefix = "jianmu.event", name = "type", havingValue = "redis")
@Configuration
public class RedisConfig {
    /**
     * 配置 RedisTemplate，使用 String 序列化键、JSON 序列化值
     *
     * @param redisConnectionFactory Redis 连接工厂
     * @return 配置好的 RedisTemplate
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory redisConnectionFactory) {
        var redisTemplate = new RedisTemplate<String, Object>();
        redisTemplate.setConnectionFactory(redisConnectionFactory);

        redisTemplate.setKeySerializer(new StringRedisSerializer());
        redisTemplate.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        return redisTemplate;
    }

    /**
     * 配置 Redis 消息监听容器，注册所有事件监听适配器
     *
     * @param redisConnectionFactory Redis 连接工厂
     * @return 配置好的 RedisMessageListenerContainer
     */
    @Bean
    public RedisMessageListenerContainer container(RedisConnectionFactory redisConnectionFactory) {
        RedisMessageListenerContainer redisMessageListenerContainer = new RedisMessageListenerContainer();
        redisMessageListenerContainer.setConnectionFactory(redisConnectionFactory);
        // 订阅
        // TODO ADAPTERS待优化
        ADAPTERS.forEach((key, value) ->
                redisMessageListenerContainer.addMessageListener(value, new PatternTopic(key)));
        // 序列化
        var serializer = new Jackson2JsonRedisSerializer<>(String.class);
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        serializer.setObjectMapper(objectMapper);
        redisMessageListenerContainer.setTopicSerializer(serializer);
        return redisMessageListenerContainer;
    }
}
