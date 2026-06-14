package dev.jianmu.infrastructure.client;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 参数传输对象
 * <p>
 * 属于 infrastructure 模块 client 子包，用于与注册中心通信时的参数数据传输。
 * 包含参数引用、名称、类型、描述和值。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Parameter {
    /** 参数名称 */
    private String name;
    /** 参数引用 */
    private String ref;
    /** 参数描述 */
    private String description;
    /** 参数类型 */
    private String type;
    /** 是否必填 */
    private Boolean required;
    /** 参数值 */
    private Object value;
}
