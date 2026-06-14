package dev.jianmu.embedded.worker.aggregate;

import java.io.BufferedWriter;

/**
 * Docker工作器接口
 *
 * <p>所属模块：embedded-worker（嵌入式Worker模块）
 *
 * <p>核心功能：定义与Docker引擎交互的抽象契约，包括数据卷管理、容器任务的运行与恢复、
 * 任务终止以及镜像的删除与更新等操作。具体的Docker交互逻辑由实现类提供。
 *
 * @author Ethan Liu
 */
public interface DockerWorker {
    /**
     * 创建Docker数据卷
     *
     * @param volumeName 数据卷名称
     */
    void createVolume(String volumeName);

    /**
     * 删除Docker数据卷
     *
     * @param volumeName 数据卷名称
     */
    void deleteVolume(String volumeName);

    /**
     * 运行Docker任务
     *
     * @param dockerTask Docker任务定义，包含容器规格和任务元数据
     * @param logWriter  日志写入器，用于将容器运行日志输出到指定位置
     */
    void runTask(DockerTask dockerTask, BufferedWriter logWriter);

    /**
     * 恢复已暂停的Docker任务
     *
     * @param dockerTask Docker任务定义，包含容器规格和任务元数据
     * @param logWriter  日志写入器，用于将容器运行日志输出到指定位置
     */
    void resumeTask(DockerTask dockerTask, BufferedWriter logWriter);

    /**
     * 终止正在运行的Docker任务
     *
     * @param taskInstanceId 任务实例ID，用于唯一标识一个运行中的任务
     */
    void terminateTask(String taskInstanceId);

    /**
     * 删除Docker镜像
     *
     * @param imageName 镜像名称
     */
    void deleteImage(String imageName);

    /**
     * 更新（拉取）Docker镜像
     *
     * @param imageName 镜像名称
     */
    void updateImage(String imageName);
}
