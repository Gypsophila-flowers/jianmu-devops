package dev.jianmu.api.controller;

import dev.jianmu.api.dto.NodeDefinitionDto;
import dev.jianmu.application.service.HubApplication;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 节点库控制器
 * <p>
 * 属于api模块controller包，提供节点定义的同步、删除和新增功能。
 * 用于管理Hub中的自定义节点定义，支持节点版本同步和节点定义的创建。
 * </p>
 *
 * @author Ethan Liu
 */
@RestController
@RequestMapping("library")
@Tag(name = "Hub", description = "Hub API")
@SecurityRequirement(name = "bearerAuth")
public class LibraryController {
    /** 节点库应用服务 */
    private final HubApplication hubApplication;

    public LibraryController(HubApplication hubApplication) {
        this.hubApplication = hubApplication;
    }

    /**
     * 同步节点定义
     *
     * @param ownerRef 节点所有者引用
     * @param ref      节点引用
     */
    @PutMapping("/{ownerRef}/{ref}")
    @Operation(summary = "节点定义同步", description = "节点定义同步")
    public void sync(@PathVariable String ownerRef, @PathVariable String ref) {
        this.hubApplication.syncNode(ownerRef, ref);
    }

    /**
     * 删除节点定义
     *
     * @param ownerRef 节点所有者引用
     * @param ref      节点引用
     */
    @DeleteMapping("/{ownerRef}/{ref}")
    @Operation(summary = "删除节点定义", description = "删除节点定义")
    public void delete(@PathVariable String ownerRef, @PathVariable String ref) {
        this.hubApplication.deleteNode(ownerRef, ref);
    }

    /**
     * 新增节点定义
     *
     * @param dto 节点定义DTO
     */
    @PostMapping("/nodes")
    @Operation(summary = "新增节点定义", description = "新增节点定义")
    public void create(@RequestBody @Validated NodeDefinitionDto dto) {
        this.hubApplication.addNode(dto.getName(), dto.getDescription(), dto.getDsl());
    }
}
