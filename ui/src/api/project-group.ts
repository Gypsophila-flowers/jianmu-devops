import { restProxy } from '@/api';
import {
  IProjectGroupCreatingDto,
  IProjectGroupEditingDto,
  IProjectGroupSortUpdatingDto,
  IProjectGroupAddingDto,
  IProjectSortUpdatingDto,
} from '@/api/dto/project-group';

/** 项目组管理API的基础URL */
const baseUrl = '/projects/groups';

/**
 * 创建项目组
 * @param dto 项目组创建参数，包含名称、描述等信息
 * @returns 返回Promise，操作成功时resolve为void
 */
export function createProjectGroup(dto: IProjectGroupCreatingDto): Promise<void> {
  return restProxy({
    url: `${baseUrl}`,
    method: 'post',
    payload: dto,
    auth: true,
  });
}

/**
 * 编辑项目组
 * @param projectGroupId 项目组ID
 * @param dto 项目组编辑参数，包含名称、描述等可修改信息
 * @returns 返回Promise，操作成功时resolve为void
 */
export function editProjectGroup(projectGroupId: string, dto: IProjectGroupEditingDto): Promise<void> {
  return restProxy({
    url: `${baseUrl}/${projectGroupId}`,
    method: 'put',
    payload: dto,
    auth: true,
  });
}

/**
 * 删除项目组
 * @param projectGroupId 项目组id
 * @returns 返回Promise，操作成功时resolve为void
 */
export function deleteProjectGroup(projectGroupId: string): Promise<void> {
  return restProxy({
    url: `${baseUrl}/${projectGroupId}`,
    method: 'delete',
    auth: true,
  });
}

/**
 * 修改项目组排序
 * @param dto 项目组排序参数，包含项目组排序信息
 * @returns 返回Promise，操作成功时resolve为void
 */
export function updateProjectGroupSort(dto: IProjectGroupSortUpdatingDto): Promise<void> {
  return restProxy({
    url: `${baseUrl}/sort`,
    method: 'patch',
    payload: dto,
    auth: true,
  });
}

/**
 * 向项目组中添加项目
 * @param dto 项目组添加项目参数，包含项目组ID和项目ID列表
 * @returns 返回Promise，操作成功时resolve为void
 */
export function projectGroupAddProject(dto: IProjectGroupAddingDto): Promise<void> {
  return restProxy({
    url: `${baseUrl}/projects`,
    method: 'post',
    payload: dto,
    auth: true,
  });
}

/**
 * 修改项目组内的项目排序
 * @param projectGroupId 项目组ID
 * @param dto 项目排序更新参数
 * @returns 返回Promise，操作成功时resolve为void
 */
export function updateProjectGroupProjectSort(projectGroupId: string, dto: IProjectSortUpdatingDto): Promise<void> {
  return restProxy({
    url: `${baseUrl}/${projectGroupId}/projects/sort`,
    method: 'patch',
    payload: dto,
    auth: true,
  });
}

/**
 * 从项目组中删除项目
 * @param projectLinkGroupId 项目与项目组的关联ID
 * @returns 返回Promise，操作成功时resolve为void
 */
export function deleteProjectGroupProject(projectLinkGroupId: string): Promise<void> {
  return restProxy({
    url: `${baseUrl}/projects/${projectLinkGroupId}`,
    method: 'delete',
    auth: true,
  });
}

/**
 * 切换项目组在首页的展示状态
 * @param projectGroupId 项目组ID
 * @returns 返回Promise，操作成功时resolve为void
 */
export function updateProjectGroupShow(projectGroupId: string): Promise<void> {
  return restProxy({
    url: `${baseUrl}/${projectGroupId}/is_show`,
    method: 'put',
    auth: true,
  });
}
/**
 * 项目组添加项目（与projectGroupAddProject功能相同的快捷方法）
 * @param dto 项目组添加项目参数
 * @returns 返回Promise，操作成功时resolve为void
 */
export function addProject(dto: IProjectGroupAddingDto): Promise<void> {
  return restProxy({
    url: `${baseUrl}/projects`,
    method: 'post',
    auth: true,
    payload: dto,
  });
}
