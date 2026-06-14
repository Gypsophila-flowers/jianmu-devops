package dev.jianmu.api.dto;

import dev.jianmu.worker.aggregate.Worker;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Worker注册数据传输对象
 * <p>
 * 属于api模块dto包，用于Worker节点注册时传递连接信息。
 * 包含Worker的类型、名称、标签、容量、操作系统和架构等信息。
 * </p>
 *
 * @author Daihw
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Worker连接Dto")
public class WorkerJoiningDto {
    /** Worker类型 */
    @Schema(required = true, description = "type")
    private Worker.Type type = Worker.Type.DOCKER;
    /** Worker名称 */
    @Schema(required = true, description = "name")
    private String name;
    /** Worker标签 */
    @Schema(required = true, description = "tag")
    private String tag;
    /** Worker容量 */
    @Schema(description = "capacity")
    private Integer capacity;
    /** 操作系统 */
    @Schema(description = "os")
    private String os;
    /** 系统架构 */
    @Schema(description = "arch")
    private String arch;
}
