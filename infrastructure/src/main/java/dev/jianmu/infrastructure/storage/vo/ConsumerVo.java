package dev.jianmu.infrastructure.storage.vo;

import lombok.Getter;
import lombok.Setter;

import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BiConsumer;

/**
 * 文件变更消费者包装对象
 * <p>
 * 属于 infrastructure 模块 storage.vo 子包，封装文件变更回调及其行计数器。
 * 用于 {@link dev.jianmu.infrastructure.storage.MonitoringFileService} 的订阅机制。
 * </p>
 */
@Getter
@Setter
public class ConsumerVo {
    /** 文件变更回调函数 */
    private BiConsumer<Path, AtomicLong> consumer;
    /** 行计数器，记录当前读取位置，默认从第1行开始 */
    private AtomicLong counter = new AtomicLong(1);

    /**
     * 构造消费者包装对象
     *
     * @param consumer 文件变更回调函数，接收文件路径和行计数器
     */
    public ConsumerVo(BiConsumer<Path, AtomicLong> consumer) {
        this.consumer = consumer;
    }
}
