package dev.jianmu.infrastructure.storage;

import dev.jianmu.infrastructure.storage.vo.ConsumerVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.*;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BiConsumer;

import static java.nio.file.StandardWatchEventKinds.ENTRY_MODIFY;

/**
 * 文件监控服务
 * <p>
 * 属于 infrastructure 模块 storage 子包，基于 Java WatchService 实现文件变更监控。
 * 当日志文件发生修改时，通过回调机制实时通知订阅者，支持 SSE 日志推送场景。
 * </p>
 *
 * @author Ethan Liu
 */
@Service
@Slf4j
public class MonitoringFileService implements DisposableBean {
    /** 日志文件后缀 */
    private static final String LogfilePostfix = ".log";

    /** 主题到消费者列表的映射 */
    private final Map<String, CopyOnWriteArrayList<ConsumerVo>> callbackMap = new ConcurrentHashMap<>();
    /** 文件监控服务 */
    private WatchService watchService;
    /** 监控的任务日志目录 */
    private Path monitoringTaskDirectory;
    /** 监控的流程日志目录 */
    private Path monitoringWorkflowDirectory;

    /**
     * 初始化文件监控服务，注册监控目录并启动监控线程
     *
     * @param taskPath     任务日志目录路径
     * @param workflowPath 流程日志目录路径
     * @throws IOException 当目录注册监控失败时抛出
     */
    public void init(Path taskPath, Path workflowPath) throws IOException {
        this.monitoringTaskDirectory = taskPath;
        this.monitoringWorkflowDirectory = workflowPath;
        this.watchService = FileSystems.getDefault().newWatchService();
        this.monitoringWorkflowDirectory.register(this.watchService, ENTRY_MODIFY);
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.submit(this::monitor);
    }

    /**
     * 订阅指定主题的文件变更通知
     *
     * @param topic    订阅的主题（通常为日志文件名）
     * @param consumer 文件变更回调，接收文件路径和行计数器
     * @return 消费者包装对象，可用于取消订阅
     */
    public ConsumerVo listen(String topic, BiConsumer<Path, AtomicLong> consumer) {
        callbackMap.putIfAbsent(topic, new CopyOnWriteArrayList<>());
        var consumerVo = new ConsumerVo(consumer);
        callbackMap.get(topic).add(consumerVo);
        return consumerVo;
    }

    /**
     * 监控文件变更事件循环，检测文件修改并通知订阅者
     */
    void monitor() {
        while (true) {
            try {
                var key = this.watchService.take();
                for (final WatchEvent<?> event : key.pollEvents()) {
                    final Path changed = this.monitoringWorkflowDirectory.resolve((Path) event.context());
                    final String fileName = changed.getFileName().toString();
                    var set = this.callbackMap.get(fileName);
                    if (event.kind() == ENTRY_MODIFY && set != null) {
                        set.forEach(consumerVo -> {
                            log.trace("monitor - ENTRY_MODIFY: " + changed);
                            consumerVo.getConsumer().accept(changed, consumerVo.getCounter());
                        });
                    }
                }
                boolean isKeyStillValid = key.reset();
                if (!isKeyStillValid) {
                    log.trace("monitor - key is no longer valid: " + key);
                }
            } catch (ClosedWatchServiceException ex) {
                log.trace("");
            } catch (Exception ex) {
                log.trace("MonitoringFileService:", ex);
            }
        }
    }

    /**
     * 清除指定日志ID对应的所有回调
     *
     * @param logId 日志ID
     */
    public void clearCallbackByLogId(String logId) {
        var topic = logId + LogfilePostfix;
        this.callbackMap.remove(topic);
    }

    /**
     * 主动向指定日志ID的订阅者推送当前日志内容
     *
     * @param logId 日志ID
     */
    public void sendLog(String logId) {
        var topic = logId + LogfilePostfix;
        var list = this.callbackMap.get(topic);
        if (list == null) {
            return;
        }
        list.forEach(consumerVo -> {
            var path = this.monitoringTaskDirectory.resolve(topic);
            consumerVo.getConsumer().accept(path, consumerVo.getCounter());
        });
    }

    /**
     * 销毁时关闭 WatchService 资源
     *
     * @throws Exception 关闭时可能抛出的异常
     */
    @Override
    public void destroy() throws Exception {
        this.watchService.close();
    }
}
