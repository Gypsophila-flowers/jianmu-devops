package dev.jianmu.infrastructure.storage;

import dev.jianmu.infrastructure.storage.vo.LogVo;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.BufferedWriter;
import java.io.File;
import java.util.List;

/**
 * 文件存储服务接口
 * <p>
 * 属于 infrastructure 模块 storage 子包，定义文件存储的核心操作。
 * 提供日志文件的读写、Webhook 数据的读写及文件删除等功能。
 * </p>
 *
 * @author Ethan Liu
 */
public interface StorageService {
    /**
     * 初始化存储服务，创建必要的目录结构
     */
    void init();

    /**
     * 获取日志文件的写入流
     *
     * @param LogFileName 日志文件名（不含后缀）
     * @param append      是否以追加模式写入
     * @return 日志文件的 BufferedWriter
     */
    BufferedWriter writeLog(String LogFileName, boolean append);

    /**
     * 以 SSE 方式读取日志文件，支持实时推送
     *
     * @param logFileName 日志文件名（不含后缀）
     * @param size        读取的行数
     * @param isTask      是否为任务日志（true 为任务日志，false 为流程日志）
     * @return SseEmitter 用于推送日志数据
     */
    SseEmitter readLog(String logFileName, int size, boolean isTask);

    /**
     * 随机读取日志文件的指定行范围
     *
     * @param logFileName 日志文件名（不含后缀）
     * @param line        起始行号
     * @param size        读取行数
     * @param isTask      是否为任务日志
     * @return 日志内容列表
     */
    List<LogVo> randomReadLog(String logFileName, Integer line, Integer size, boolean isTask);

    /**
     * 获取任务日志文件对象
     *
     * @param LogFileName 日志文件名（不含后缀）
     * @return 任务日志文件对象
     */
    File logFile(String LogFileName);

    /**
     * 获取流程日志文件对象
     *
     * @param LogFileName 日志文件名（不含后缀）
     * @return 流程日志文件对象
     */
    File workflowLogFile(String LogFileName);

    /**
     * 获取 Webhook 数据文件的写入流
     *
     * @param webhookFileName Webhook 文件名（不含后缀）
     * @return Webhook 文件的 BufferedWriter
     */
    BufferedWriter writeWebhook(String webhookFileName);

    /**
     * 读取 Webhook 数据文件内容
     *
     * @param webhookFileName Webhook 文件名（不含后缀）
     * @return Webhook 文件的文本内容
     */
    String readWebhook(String webhookFileName);

    /**
     * 删除流程日志文件
     *
     * @param triggerId 触发器ID，用于定位日志文件
     */
    void deleteWorkflowLog(String triggerId);

    /**
     * 删除任务日志文件
     *
     * @param taskId 任务实例ID，用于定位日志文件
     */
    void deleteTaskLog(String taskId);

    /**
     * 删除 Webhook 数据文件
     *
     * @param webhookRequestId Webhook 请求ID，用于定位文件
     */
    void deleteWebhook(String webhookRequestId);
}
