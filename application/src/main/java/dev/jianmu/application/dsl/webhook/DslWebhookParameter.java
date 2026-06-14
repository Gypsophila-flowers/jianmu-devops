package dev.jianmu.application.dsl.webhook;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * Webhook DSL参数定义
 * <p>
 * 属于application模块dsl/webhook包，表示Webhook触发器中单个参数的配置信息。
 * 包含参数名称、类型、提取表达式、是否必填、默认值和实际提取值。
 * </p>
 *
 * @author Ethan Liu
 */
@Getter
public class DslWebhookParameter {
    /** 参数名称 */
    private String name;
    /** 参数类型 */
    private String type;
    /** 参数提取表达式（JSONPath） */
    private String exp;
    /** 是否必填 */
    private Boolean required = false;
    /** 默认值 */
    @JsonProperty("default")
    private Object defaultValue;
    /** 实际提取的参数值 */
    @Setter
    private Object value;
}
