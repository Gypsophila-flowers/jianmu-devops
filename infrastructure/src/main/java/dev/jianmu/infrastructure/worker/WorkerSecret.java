package dev.jianmu.infrastructure.worker;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * Worker 密钥信息
 * <p>
 * 属于 infrastructure 模块 worker 子包，封装传递给 Worker 的密钥数据。
 * 包含环境变量名、密钥值和是否遮罩标志。
 * </p>
 *
 * @author Daihw
 */
@Getter
@Setter
@Builder
public class WorkerSecret {
    /** 环境变量名 */
    private String env;
    /** 密钥数据 */
    private String data;
    /** 是否在日志中遮罩显示 */
    private Boolean mask;
}
