package dev.jianmu.infrastructure.storage;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 存储配置属性类
 * <p>
 * 属于 infrastructure 模块 storage 子包，用于绑定以 "storage" 为前缀的配置项。
 * 配置文件存储的根路径等参数。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@Component
@ConfigurationProperties(prefix = "storage")
public class StorageProperties {
    /** 文件存储根路径，默认为 "ci" */
    private String filepath = "ci";
}
