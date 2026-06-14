package dev.jianmu.embedded.worker.aggregate.spec;

/**
 * Docker挂载类型枚举
 *
 * <p>所属模块：embedded-worker（嵌入式Worker模块）
 *
 * <p>核心功能：定义Docker容器支持的挂载类型，对应Docker API中的Mount Type。
 * <ul>
 *   <li>{@link #BIND} - 绑定挂载，将宿主机指定路径直接挂载到容器</li>
 *   <li>{@link #VOLUME} - 数据卷挂载，由Docker管理的命名卷</li>
 *   <li>{@link #TMPFS} - 临时文件系统挂载，数据仅存储在内存中</li>
 * </ul>
 *
 * @author Ethan Liu
 */
public enum MountType {
    BIND,
    VOLUME,
    TMPFS
}
