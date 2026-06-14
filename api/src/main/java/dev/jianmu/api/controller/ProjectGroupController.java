package dev.jianmu.api.controller;

import dev.jianmu.api.dto.ProjectGroupAddingDto;
import dev.jianmu.api.dto.ProjectGroupDto;
import dev.jianmu.api.dto.ProjectGroupSortUpdatingDto;
import dev.jianmu.api.dto.ProjectSortUpdatingDto;
import dev.jianmu.api.mapper.ProjectGroupDtoMapper;
import dev.jianmu.application.service.ProjectGroupApplication;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 项目组控制器
 * <p>
 * 属于api模块controller包，提供项目组的创建、编辑、删除、排序以及
 * 项目组内项目的添加、删除和排序等管理功能。
 * </p>
 *
 * @author Daihw
 */
@RestController
@RequestMapping("projects/groups")
@Tag(name = "项目组API", description = "项目组API")
@SecurityRequirement(name = "bearerAuth")
public class ProjectGroupController {

    /** 项目组应用服务 */
    private final ProjectGroupApplication projectGroupApplication;

    public ProjectGroupController(ProjectGroupApplication projectGroupApplication) {
        this.projectGroupApplication = projectGroupApplication;
    }

    /**
     * 创建项目组
     *
     * @param projectGroupDto 项目组DTO
     */
    @PostMapping
    @Operation(summary = "创建项目组", description = "创建项目组")
    public void createProjectGroup(@RequestBody @Valid ProjectGroupDto projectGroupDto) {
        var projectGroup = ProjectGroupDtoMapper.INSTANCE.toProjectGroup(projectGroupDto);
        this.projectGroupApplication.createProjectGroup(projectGroup);
    }

    /**
     * 编辑项目组
     *
     * @param projectGroupId 项目组ID
     * @param projectGroupDto 项目组DTO
     */
    @PutMapping("/{projectGroupId}")
    @Operation(summary = "编辑项目组", description = "编辑项目组")
    public void updateProjectGroup(@PathVariable String projectGroupId, @RequestBody @Valid ProjectGroupDto projectGroupDto) {
        var projectGroup = ProjectGroupDtoMapper.INSTANCE.toProjectGroup(projectGroupDto);
        this.projectGroupApplication.updateProjectGroup(projectGroupId, projectGroup);
    }

    /**
     * 删除项目组
     *
     * @param projectGroupId 项目组ID
     */
    @DeleteMapping("/{projectGroupId}")
    @Operation(summary = "删除项目组", description = "删除项目组")
    public void deleteProjectGroup(@PathVariable String projectGroupId) {
        this.projectGroupApplication.deleteById(projectGroupId);
    }

    /**
     * 修改项目组排序
     *
     * @param projectGroupSortUpdatingDto 项目组排序更新DTO
     */
    @PatchMapping("/sort")
    @Operation(summary = "修改项目组排序", description = "修改项目组排序")
    public void updateProjectGroupSort(@RequestBody @Valid ProjectGroupSortUpdatingDto projectGroupSortUpdatingDto) {
        this.projectGroupApplication.updateSort(projectGroupSortUpdatingDto.getOriginGroupId(), projectGroupSortUpdatingDto.getTargetGroupId());
    }

    /**
     * 修改项目组是否展示
     *
     * @param projectGroupId 项目组ID
     */
    @PutMapping("/{projectGroupId}/is_show")
    @Operation(summary = "修改项目组是否展示", description = "修改项目组是否展示")
    public void updateProjectGroupIsShow(@PathVariable String projectGroupId) {
        this.projectGroupApplication.updateProjectGroupIsShow(projectGroupId);
    }

    /**
     * 向项目组添加项目
     *
     * @param projectGroupAddingDto 项目组添加项目DTO
     */
    @PostMapping("/projects")
    @Operation(summary = "项目组添加项目", description = "项目组添加项目")
    public void addProjectByGroupId(@RequestBody @Valid ProjectGroupAddingDto projectGroupAddingDto) {
        this.projectGroupApplication.addProject(projectGroupAddingDto.getProjectGroupId(), projectGroupAddingDto.getProjectIds());
    }

    /**
     * 从项目组中删除项目
     *
     * @param projectId 项目ID
     */
    @DeleteMapping("/projects/{projectId}")
    @Operation(summary = "项目组删除项目", description = "项目组删除项目")
    public void deleteProjectByGroup(@PathVariable String projectId) {
        this.projectGroupApplication.deleteProject(projectId);
    }

    /**
     * 修改项目组中的项目排序
     *
     * @param projectGroupId       项目组ID
     * @param projectSortUpdatingDto 项目排序更新DTO
     */
    @PatchMapping("/{projectGroupId}/projects/sort")
    @Operation(summary = "修改项目组中的项目排序", description = "修改项目组中的项目排序")
    public void updateProjectSort(@PathVariable String projectGroupId, @RequestBody @Valid ProjectSortUpdatingDto projectSortUpdatingDto) {
        this.projectGroupApplication.updateProjectSort(projectGroupId, projectSortUpdatingDto.getOriginProjectId(), projectSortUpdatingDto.getTargetProjectId());
    }
}
