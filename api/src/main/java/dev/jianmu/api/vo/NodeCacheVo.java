package dev.jianmu.api.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 节点缓存视图对象
 * <p>
 * 属于api模块vo包，封装异步任务节点的缓存信息，包括缓存名称、可用性和路径。
 * </p>
 *
 * @author Daihw
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NodeCacheVo {
    /** 缓存名称 */
    private String name;
    /** 缓存是否可用 */
    private Boolean available;
    /** 缓存路径 */
    private String path;
}
