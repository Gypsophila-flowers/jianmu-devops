package dev.jianmu.application.dsl.webhook;


import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import dev.jianmu.application.exception.DslException;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

/**
 * Webhook DSL解析器
 * <p>
 * 属于application模块dsl/webhook包，负责从DSL文本中解析Webhook触发器配置。
 * 使用YAML格式解析DSL文本，提取触发器参数、认证和匹配规则。
 * </p>
 *
 * @author Ethan Liu
 */
@Slf4j
@Getter
public class WebhookDslParser {

    /** 解析后的Webhook触发器配置 */
    private Webhook trigger;

    /**
     * 解析Webhook DSL文本
     *
     * @param dslText DSL文本内容
     * @return 解析后的WebhookDslParser对象
     */
    public static WebhookDslParser parse(String dslText) {
        ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        var parser = new WebhookDslParser();
        try {
            parser = mapper.readValue(dslText, WebhookDslParser.class);
        } catch (IOException e) {
            log.error("DSL解析异常:", e);
            throw new DslException("DSL解析异常");
        }
        return parser;
    }
}
