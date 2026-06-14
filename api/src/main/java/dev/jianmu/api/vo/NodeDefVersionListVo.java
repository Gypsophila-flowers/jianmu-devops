package dev.jianmu.api.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 节点定义版本列表视图对象
 * <p>
 * 属于api模块vo包，封装节点定义的所有版本号列表。
 * </p>
 *
 * @author Daihw
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "节点定义版本列表Vo")
public class NodeDefVersionListVo {
    /** 版本号列表 */
    @Schema(required = true, description = "版本列表")
    private List<String> versions;
}
