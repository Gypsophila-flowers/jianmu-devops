package dev.jianmu.infrastructure.jackson2;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;

import java.io.IOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

/**
 * 不可变 Set 反序列化器
 * <p>
 * 属于 infrastructure 模块 jackson2 子包，将 JSON 数组反序列化为不可变 Set。
 * 确保反序列化后的 Set 不允许修改。
 * </p>
 *
 * @author Daihw
 */
public class UnmodifiableSetDeserializer extends JsonDeserializer<Set<?>> {

    /**
     * 将 JSON 数组反序列化为不可变集合
     *
     * @param jsonParser              JSON 解析器
     * @param deserializationContext  反序列化上下文
     * @return 不可变集合
     * @throws IOException 反序列化失败时抛出
     */
    @Override
    public Set deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException, JsonProcessingException {
        ObjectMapper mapper = (ObjectMapper) jsonParser.getCodec();
        JsonNode node = mapper.readTree(jsonParser);
        Set<Object> resultSet = new HashSet<>();
        if (node != null) {
            if (node instanceof ArrayNode) {
                ArrayNode arrayNode = (ArrayNode) node;
                Iterator<JsonNode> nodeIterator = arrayNode.iterator();
                while (nodeIterator.hasNext()) {
                    JsonNode elementNode = nodeIterator.next();
                    resultSet.add(mapper.readValue(elementNode.traverse(mapper), Object.class));
                }
            } else {
                resultSet.add(mapper.readValue(node.traverse(mapper), Object.class));
            }
        }
        return Collections.unmodifiableSet(resultSet);
    }
}
