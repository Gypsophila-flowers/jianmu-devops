package dev.jianmu.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 节点定义查看数据传输对象
 * <p>
 * 属于api模块dto包，用于分页查询节点定义列表。
 * 继承自分页DTO，支持按类型（全部/本地）和名称进行过滤查询。
 * </p>
 *
 * @author Daihw
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "节点定义列表查询DTO")
public class NodeDefViewingDto extends PageDto {
    /** 节点定义类型过滤 */
    @Schema(required = true)
    private Type type;
    /** 节点定义名称过滤 */
    @Schema(required = true)
    private String name;

    /**
     * 获取节点类型字符串
     *
     * @return 类型字符串，本地节点返回"local"，否则返回null
     */
    public String getType() {
        if (type == Type.LOCAL) {
            return "local";
        }
        return null;
    }

    /**
     * 节点定义类型枚举
     */
    public enum Type {
        // 全部节点
        ALL,
        // 本地节点
        LOCAL
    }
}
