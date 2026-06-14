package dev.jianmu.api.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 存储卷视图对象
 * <p>
 * 属于api模块vo包，封装Worker任务中Volume操作的名称和类型信息。
 * 支持创建（CREATION）和删除（DELETION）两种操作类型。
 * </p>
 *
 * @author Daihw
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "VolumeVo")
public class VolumeVo {
    /** Volume名称 */
    @Schema(description = "名称")
    private String name;

    /** 操作类型 */
    @Schema(description = "操作类型")
    private Type type;

    /** Volume操作类型枚举 */
    public enum Type {
        /** 创建Volume */
        CREATION,
        /** 删除Volume */
        DELETION
    }
}
