package dev.jianmu.api.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 项目缓存视图对象
 * <p>
 * 属于api模块vo包，封装项目级别的缓存信息，包括缓存名称、可用性、
 * 所属Worker和各节点使用该缓存的详情。
 * </p>
 *
 * @author Daihw
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectCacheVo {
    /** 缓存ID */
    private String id;
    /** 缓存名称 */
    private String name;
    /** 缓存是否可用 */
    private Boolean available;
    /** 所属Worker ID */
    private String workerId;
    /** 节点缓存列表 */
    private List<ProjectNodeCacheVo> nodeCaches;

    /**
     * 项目节点缓存视图对象
     * <p>
     * 封装单个节点使用缓存的信息，包括节点名称、元数据和缓存路径。
     * </p>
     */
    @Getter
    @Builder
    public static class ProjectNodeCacheVo{
        /** 节点名称 */
        private final String name;
        /** 节点元数据 */
        private final String metadata;
        /** 缓存路径 */
        private final String path;
    }
}
