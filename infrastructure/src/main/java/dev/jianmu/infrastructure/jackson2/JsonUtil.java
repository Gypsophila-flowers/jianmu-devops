package dev.jianmu.infrastructure.jackson2;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

/**
 * JSON 工具类
 * <p>
 * 属于 infrastructure 模块 jackson2 子包，基于 Jackson ObjectMapper 提供 JSON 序列化和反序列化功能。
 * 配置忽略未知属性，注册自定义反序列化器以支持不可变集合。
 * </p>
 *
 * @author Daihw
 */
@Slf4j
public class JsonUtil {
    /** Jackson JSON 对象映射器 */
    private static final ObjectMapper MAPPER;

    static {
        MAPPER = new ObjectMapper();
        MAPPER.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    /**
     * 获取 Jackson 对象映射器实例
     *
     * @return ObjectMapper 实例
     */
    public static ObjectMapper getMapper() {
        return MAPPER;
    }

    /**
     * 将 Java 对象序列化为 JSON 字符串
     *
     * @param t 待序列化的对象
     * @param <T> 对象类型
     * @return JSON 字符串
     * @throws RuntimeException 序列化失败时抛出
     */
    public static <T> String jsonToString(T t) {
        try {
            return MAPPER.writeValueAsString(t);
        } catch (JsonProcessingException e) {
            log.warn("Json序列化失败: {}", e.getMessage());
            throw new RuntimeException("Json序列化失败");
        }
    }

    /**
     * 将 JSON 字符串反序列化为 Java 对象
     *
     * @param str JSON 字符串
     * @param cls 目标类型
     * @param <T> 目标类型泛型
     * @return 反序列化后的对象
     * @throws RuntimeException 反序列化失败时抛出
     */
    public static <T> T stringToJson(String str, Class<T> cls) {
        try {
            return MAPPER.readValue(str, cls);
        } catch (JsonProcessingException e) {
            log.warn("Json反序列化失败: {}", e.getMessage());
            throw new RuntimeException("Json反序列化失败");
        }
    }
}
