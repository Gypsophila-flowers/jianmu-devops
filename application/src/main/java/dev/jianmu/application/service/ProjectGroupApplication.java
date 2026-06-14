package dev.jianmu.application.service;

import dev.jianmu.application.exception.DataNotFoundException;
import dev.jianmu.application.exception.ProjectGroupException;
import dev.jianmu.application.exception.RepeatFoundException;
import dev.jianmu.infrastructure.mybatis.project.ProjectLinkGroupRepositoryImpl;
import dev.jianmu.project.aggregate.ProjectGroup;
import dev.jianmu.project.aggregate.ProjectLinkGroup;
import dev.jianmu.project.repository.ProjectGroupRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 项目组应用服务
 * <p>
 * 属于application模块service包，负责项目组的全生命周期管理。
 * 核心功能包括：项目组的创建/更新/删除、项目组排序调整、
 * 项目在分组间的移动、项目组内项目排序、项目组显示状态切换等。
 * </p>
 *
 * @author Daihw
 */
@Service
public class ProjectGroupApplication {
    /** 默认项目组名称 */
    public static final String DEFAULT_PROJECT_GROUP_NAME = "默认分组";

    /** 项目组仓储 */
    private final ProjectGroupRepository projectGroupRepository;
    /** 项目分组关联仓储实现 */
    private final ProjectLinkGroupRepositoryImpl projectLinkGroupRepository;

    public ProjectGroupApplication(ProjectGroupRepository projectGroupRepository, ProjectLinkGroupRepositoryImpl projectLinkGroupRepository) {
        this.projectGroupRepository = projectGroupRepository;
        this.projectLinkGroupRepository = projectLinkGroupRepository;
    }

    /**
     * 查询所有项目组
     *
     * @return 项目组列表
     */
    public List<ProjectGroup> findAll() {
        return this.projectGroupRepository.findAll();
    }

    /**
     * 根据ID查找项目组
     *
     * @param projectGroupId 项目组ID
     * @return 项目组对象
     */
    public ProjectGroup findById(String projectGroupId) {
        return this.projectGroupRepository.findById(projectGroupId)
                .orElseThrow(() -> new DataNotFoundException("未找到项目组"));
    }

    /**
     * 创建项目组
     *
     * @param projectGroup 项目组对象
     */
    @Transactional
    public void createProjectGroup(ProjectGroup projectGroup) {
        this.projectGroupRepository.findByName(projectGroup.getName())
                .ifPresent(t -> {
                    throw new RepeatFoundException(t.getName() + "项目组已存在");
                });
        var sort = this.projectGroupRepository.findBySortMax()
                .map(ProjectGroup::getSort)
                .orElseThrow(() -> new DataNotFoundException("未找到默认项目组"));
        projectGroup.setProjectCount(0);
        projectGroup.setSort(++sort);
        projectGroup.setIsShow(projectGroup.getIsShow());
        projectGroup.setLastModifiedTime();
        this.projectGroupRepository.add(projectGroup);
    }

    /**
     * 更新项目组信息
     *
     * @param projectGroupId 项目组ID
     * @param projectGroup   包含更新信息的项目组对象
     */
    @Transactional
    public void updateProjectGroup(String projectGroupId, ProjectGroup projectGroup) {
        var originProjectGroup = this.projectGroupRepository.findById(projectGroupId)
                .orElseThrow(() -> new DataNotFoundException("未找到项目组"));
        this.projectGroupRepository.findByName(projectGroup.getName())
                .ifPresent(t -> {
                    if (!t.getId().equals(projectGroupId)) {
                        throw new RepeatFoundException(t.getName() + "项目组已存在");
                    }
                });
        if (!DEFAULT_PROJECT_GROUP_NAME.equals(originProjectGroup.getName())) {
            originProjectGroup.setName(projectGroup.getName());
        }
        originProjectGroup.setIsShow(projectGroup.getIsShow());
        originProjectGroup.setDescription(projectGroup.getDescription());
        originProjectGroup.setLastModifiedTime();
        this.projectGroupRepository.update(originProjectGroup);
    }

    /**
     * 根据ID删除项目组
     * <p>
     * 删除项目组后，组内项目将自动移至默认分组
     * </p>
     *
     * @param projectGroupId 项目组ID
     */
    @Transactional
    public void deleteById(String projectGroupId) {
        var defaultGroupId = this.projectGroupRepository.findByName(DEFAULT_PROJECT_GROUP_NAME).map(ProjectGroup::getId)
                .orElseThrow(() -> new DataNotFoundException("未找到默认项目组"));
        if (projectGroupId.equals(defaultGroupId)) {
            throw new ProjectGroupException("不能删除默认分组");
        }
        var projectIds = this.projectLinkGroupRepository.findAllProjectIdByGroupId(projectGroupId);
        // 删除分组中间表
        this.projectLinkGroupRepository.deleteByProjectGroupId(projectGroupId);
        // 添加到默认分组
        var sort = this.projectLinkGroupRepository.findByProjectGroupIdAndSortMax(defaultGroupId)
                .map(ProjectLinkGroup::getSort)
                .orElse(-1);
        List<ProjectLinkGroup> projectLinkGroups = new ArrayList<>();
        for (String projectId : projectIds) {
            projectLinkGroups.add(ProjectLinkGroup.Builder.aReference()
                    .projectGroupId(defaultGroupId)
                    .projectId(projectId)
                    .sort(++sort)
                    .build());
        }
        if (!projectLinkGroups.isEmpty()) {
            this.projectLinkGroupRepository.addAll(projectLinkGroups);
            this.projectGroupRepository.addProjectCountById(defaultGroupId, projectLinkGroups.size());
        }
        // 删除项目组
        this.projectGroupRepository.deleteById(projectGroupId);
    }

    /**
     * 更新项目组排序
     *
     * @param originGroupId 原项目组ID
     * @param targetGroupId 目标项目组ID
     */
    @Transactional
    public void updateSort(String originGroupId, String targetGroupId) {
        var originSort = this.projectGroupRepository.findById(originGroupId).map(ProjectGroup::getSort)
                .orElseThrow(() -> new DataNotFoundException("未找到该项目组"));
        var targetSort = this.projectGroupRepository.findById(targetGroupId).map(ProjectGroup::getSort)
                .orElseThrow(() -> new DataNotFoundException("未找到该项目组"));
        var groups = this.projectGroupRepository.findAllBySortBetween(Math.min(originSort, targetSort), Math.max(originSort, targetSort));
        // 删除项目组
        this.projectGroupRepository.deleteByIdIn(groups.stream().map(ProjectGroup::getId).collect(Collectors.toList()));
        // 添加项目组
        var projectGroups = new ArrayList<ProjectGroup>();
        ProjectGroup targetProjectGroup;
        if (originSort > targetSort) {
            for (int i = 0; i < groups.size() - 1; i++) {
                ProjectGroup projectGroup = groups.get(i);
                projectGroups.add(ProjectGroup.Builder.aReference()
                        .id(projectGroup.getId())
                        .name(projectGroup.getName())
                        .description(projectGroup.getDescription())
                        .sort(groups.get(i + 1).getSort())
                        .isShow(projectGroup.getIsShow())
                        .projectCount(projectGroup.getProjectCount())
                        .createdTime(projectGroup.getCreatedTime())
                        .build());
            }
            targetProjectGroup = groups.get(groups.size() - 1);
        } else {
            for (int i = 1; i < groups.size(); i++) {
                ProjectGroup projectGroup = groups.get(i);
                projectGroups.add(ProjectGroup.Builder.aReference()
                        .id(projectGroup.getId())
                        .name(projectGroup.getName())
                        .description(projectGroup.getDescription())
                        .sort(groups.get(i - 1).getSort())
                        .isShow(projectGroup.getIsShow())
                        .projectCount(projectGroup.getProjectCount())
                        .createdTime(projectGroup.getCreatedTime())
                        .build());
            }
            targetProjectGroup = groups.get(0);
        }
        projectGroups.add(ProjectGroup.Builder.aReference()
                .id(targetProjectGroup.getId())
                .name(targetProjectGroup.getName())
                .description(targetProjectGroup.getDescription())
                .sort(targetSort)
                .isShow(targetProjectGroup.getIsShow())
                .projectCount(targetProjectGroup.getProjectCount())
                .createdTime(targetProjectGroup.getCreatedTime())
                .build());
        this.projectGroupRepository.addAll(projectGroups);
    }

    /**
     * 添加项目到指定项目组
     *
     * @param projectGroupId 项目组ID
     * @param projectIds     项目ID列表
     */
    @Transactional
    public void addProject(String projectGroupId, List<String> projectIds) {
        // 删除分组中间表
        var projectLinkGroups = this.projectLinkGroupRepository.findAllByProjectIdIn(projectIds);
        this.projectLinkGroupRepository.deleteByIdIn(projectLinkGroups.stream()
                .map(ProjectLinkGroup::getId)
                .collect(Collectors.toList()));
        // 添加分组中间表
        var sort = this.projectLinkGroupRepository.findByProjectGroupIdAndSortMax(projectGroupId)
                .map(ProjectLinkGroup::getSort)
                .orElse(-1);
        var newProjectLinkGroups = new ArrayList<ProjectLinkGroup>();
        for (String projectId : projectIds) {
            newProjectLinkGroups.add(ProjectLinkGroup.Builder.aReference()
                    .projectGroupId(projectGroupId)
                    .projectId(projectId)
                    .sort(++sort)
                    .build());
        }
        this.projectLinkGroupRepository.addAll(newProjectLinkGroups);
        // 修改项目组个数
        var groupCountMap = projectLinkGroups.stream()
                .collect(Collectors.groupingBy(ProjectLinkGroup::getProjectGroupId, Collectors.counting()));
        groupCountMap.forEach((key, value) -> this.projectGroupRepository.subProjectCountById(key, Math.toIntExact(value)));
        this.projectGroupRepository.addProjectCountById(projectGroupId, projectIds.size());
    }

    /**
     * 从项目组中删除项目，将其移回默认分组
     *
     * @param projectId 项目ID
     */
    @Transactional
    public void deleteProject(String projectId) {
        var projectLinkGroup = this.projectLinkGroupRepository.findByProjectId(projectId)
                .orElseThrow(() -> new DataNotFoundException("未找到该项目"));
        var defaultGroupId = this.projectGroupRepository.findByName(DEFAULT_PROJECT_GROUP_NAME).map(ProjectGroup::getId)
                .orElseThrow(() -> new DataNotFoundException("未找到默认项目组"));
        if (projectLinkGroup.getProjectGroupId().equals(defaultGroupId)) {
            throw new ProjectGroupException("不能删除默认分组的项目");
        }
        // 删除分组中间表
        this.projectLinkGroupRepository.deleteById(projectLinkGroup.getId());
        // 添加到默认分组
        var sort = this.projectLinkGroupRepository.findByProjectGroupIdAndSortMax(defaultGroupId)
                .map(ProjectLinkGroup::getSort)
                .orElseThrow(() -> new DataNotFoundException("未找到默认项目组"));
        var newProjectLinkGroup = ProjectLinkGroup.Builder.aReference()
                .projectGroupId(defaultGroupId)
                .projectId(projectLinkGroup.getProjectId())
                .sort(++sort)
                .build();
        this.projectLinkGroupRepository.add(newProjectLinkGroup);
        // 修改项目组个数
        this.projectGroupRepository.subProjectCountById(projectLinkGroup.getProjectGroupId(), 1);
        this.projectGroupRepository.addProjectCountById(defaultGroupId, 1);
    }

    /**
     * 更新项目组内项目排序
     *
     * @param projectGroupId 项目组ID
     * @param originProjectId 原项目ID
     * @param targetProjectId 目标项目ID
     */
    @Transactional
    public void updateProjectSort(String projectGroupId, String originProjectId, String targetProjectId) {
        var originSort = this.projectLinkGroupRepository.findByGroupIdAndProjectId(projectGroupId, originProjectId)
                .map(ProjectLinkGroup::getSort)
                .orElseThrow(() -> new DataNotFoundException("未找到该项目组中的项目"));
        var targetSort = this.projectLinkGroupRepository.findByGroupIdAndProjectId(projectGroupId, targetProjectId)
                .map(ProjectLinkGroup::getSort)
                .orElseThrow(() -> new DataNotFoundException("未找到该项目组中的项目"));
        var linkGroups = this.projectLinkGroupRepository.findAllByGroupIdAndSortBetween(projectGroupId,
                Math.min(originSort, targetSort),
                Math.max(originSort, targetSort));
        // 删除分组中间表
        this.projectLinkGroupRepository.deleteByIdIn(linkGroups.stream().map(ProjectLinkGroup::getId).collect(Collectors.toList()));
        // 添加分组中间表
        var newLinkGroups = new ArrayList<ProjectLinkGroup>();
        if (originSort > targetSort) {
            for (int i = 0; i < linkGroups.size() - 1; i++) {
                newLinkGroups.add(ProjectLinkGroup.Builder.aReference()
                        .projectGroupId(projectGroupId)
                        .projectId(linkGroups.get(i).getProjectId())
                        .sort(linkGroups.get(i + 1).getSort())
                        .build());
            }
        } else {
            for (int i = 1; i < linkGroups.size(); i++) {
                newLinkGroups.add(ProjectLinkGroup.Builder.aReference()
                        .projectGroupId(projectGroupId)
                        .projectId(linkGroups.get(i).getProjectId())
                        .sort(linkGroups.get(i - 1).getSort())
                        .build());
            }

        }
        newLinkGroups.add(ProjectLinkGroup.Builder.aReference()
                .projectGroupId(projectGroupId)
                .projectId(originSort > targetSort ? linkGroups.get(linkGroups.size() - 1).getProjectId() : linkGroups.get(0).getProjectId())
                .sort(targetSort)
                .build());
        this.projectLinkGroupRepository.addAll(newLinkGroups);
    }

    /**
     * 切换项目组显示状态
     *
     * @param projectGroupId 项目组ID
     */
    public void updateProjectGroupIsShow(String projectGroupId) {
        var projectGroup = this.projectGroupRepository.findById(projectGroupId)
                .orElseThrow(() -> new DataNotFoundException("未找到该项目组"));
        projectGroup.setIsShow(!projectGroup.getIsShow());
        this.projectGroupRepository.update(projectGroup);
    }

    /**
     * 根据项目ID查找项目分组关联
     *
     * @param projectId 项目ID
     * @return 包含项目分组关联的Optional
     */
    public Optional<ProjectLinkGroup> findLinkByProjectId(String projectId) {
        return this.projectLinkGroupRepository.findByProjectId(projectId);
    }

    /**
     * 将项目移动到指定项目组
     *
     * @param dslId         项目DSL ID
     * @param projectGroupId 目标项目组ID
     */
    public void moveProject(String dslId, String projectGroupId) {
        var projectLinkGroup = this.projectLinkGroupRepository.findByProjectId(dslId)
                .orElseThrow(() -> new DataNotFoundException("未找到该项目关联项目组"));
        if (projectLinkGroup.getProjectGroupId().equals(projectGroupId)) {
            return;
        }
        var targetGroupId = this.projectGroupRepository.findById(projectGroupId).map(ProjectGroup::getId)
                .orElseThrow(() -> new DataNotFoundException("未找到目标项目组"));
        this.projectLinkGroupRepository.deleteById(projectLinkGroup.getId());
        var sort = this.projectLinkGroupRepository.findByProjectGroupIdAndSortMax(targetGroupId)
                .map(ProjectLinkGroup::getSort)
                .orElse(-1);
        var newProjectLinkGroup = ProjectLinkGroup.Builder.aReference()
                .projectGroupId(targetGroupId)
                .projectId(projectLinkGroup.getProjectId())
                .sort(++sort)
                .build();
        this.projectLinkGroupRepository.add(newProjectLinkGroup);
        this.projectGroupRepository.subProjectCountById(projectLinkGroup.getProjectGroupId(), 1);
        this.projectGroupRepository.addProjectCountById(targetGroupId, 1);
    }
}
