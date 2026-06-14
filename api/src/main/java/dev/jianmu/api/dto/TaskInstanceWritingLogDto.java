package dev.jianmu.api.dto;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * 任务实例日志写入数据传输对象
 * <p>
 * 属于api模块dto包，用于Worker向Server写入任务日志时传递日志内容。
 * 包含日志行号、日志内容和时间戳，支持JSON字符串解析为列表。
 * </p>
 *
 * @author Daihw
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "写入任务日志Dto")
public class TaskInstanceWritingLogDto {
    /** JSON对象映射器 */
    static ObjectMapper objectMapper = new ObjectMapper();
    /** 日志行号 */
    private Long number;
    /** 日志内容 */
    private String content;
    /** 时间戳 */
    private Long timestamp;

    /**
     * 将JSON字符串解析为日志DTO列表
     *
     * @param json JSON格式字符串
     * @return 日志DTO列表
     */
    public static List<TaskInstanceWritingLogDto> parseString(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<>() {
            });
        } catch (JsonProcessingException e) {
            throw new RuntimeException("解析任务日志异常: " + e);
        }
    }
}
