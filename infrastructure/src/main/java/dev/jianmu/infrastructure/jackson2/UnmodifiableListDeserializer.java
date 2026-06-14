package dev.jianmu.infrastructure.jackson2;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 不可变 List 反序列化器
 * <p>
 * 属于 infrastructure 模块 jackson2 子包，将 JSON 数组反序列化为不可变 List。
 * 确保反序列化后的 List 不允许修改。
 * </p>
 *
 * @author Daihw
 */
public class UnmodifiableListDeserializer extends JsonDeserializer<List<?>> {
    /**
     * 将 JSON 数组反序列化为不可变列表
     *
     * @param jsonParser              JSON 解析器
     * @param deserializationContext  反序列化上下文
     * @return 不可变列表
     * @throws IOException 反序列化失败时抛出
     */
    @Override
    public List deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException, JsonProcessingException {
        ObjectMapper mapper = (ObjectMapper) jsonParser.getCodec();
        JsonNode node = mapper.readTree(jsonParser);
        List<Object> result = new ArrayList<>();
        if (node != null) {
            if (node instanceof ArrayNode) {
                ArrayNode arrayNode = (ArrayNode) node;
                for (JsonNode elementNode : arrayNode) {
                    result.add(mapper.readValue(elementNode.traverse(mapper), Object.class));
                }
            }
            else {
                result.add(mapper.readValue(node.traverse(mapper), Object.class));
            }
        }
        return Collections.unmodifiableList(result);
    }
}
