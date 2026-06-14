package dev.jianmu.api.vo;

import dev.jianmu.worker.aggregate.Worker;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Worker视图对象
 * <p>
 * 属于api模块vo包，封装Worker节点的展示信息，包括ID、名称、标签、
 * 容量、操作系统、架构、类型、状态和创建时间等。
 * </p>
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Worker定义VO")
public class WorkerVo {
    /** Worker唯一标识 */
    private String id;
    /** Worker名称 */
    private String name;
    /** Worker标签 */
    private String tags;
    /** Worker容量 */
    private Integer capacity;
    /** 操作系统 */
    private String os;
    /** 系统架构 */
    private String arch;
    /** Worker类型 */
    private Worker.Type type;
    /** Worker状态 */
    private Worker.Status status;
    /** 创建时间 */
    private LocalDateTime createdTime;
}
