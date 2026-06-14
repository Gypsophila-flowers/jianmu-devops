import { restProxy } from '@/api/index';
import {
  IAsyncTaskInstanceVo,
  ITaskExecutionRecordVo,
  ITaskParamVo,
  IWorkflowExecutionRecordVo,
} from '@/api/dto/workflow-execution-record';
import { IProcessTemplateVo, IProjectDetailVo, IProjectQueryingDto, IProjectVo, IWorkflowVo } from '@/api/dto/project';
import { INamespaceDetailVo, INamespacesVo } from '@/api/dto/secret-key';
import { IHubNodePageVo, IPageDto, IPageVo, IVersionVo } from '@/api/dto/common';
import { INodeVo } from '@/api/dto/node-library';
import { ITriggerEventVo, ITriggerWebhookVo } from '@/api/dto/trigger';
import { IProjectGroupVo } from '@/api/dto/project-group';
import { INodeDefinitionSearchingDto, INodeDefinitionVo } from '@/api/dto/node-definitions';
import { IProjectCacheVo, INodeCacheVo } from '@/api/dto/cache';

/**
 * 无需认证的视图查询API基础URL配置
 * 这些接口不要求用户登录即可调用
 */
export const baseUrl = {
  projectGroup: '/view/projects/groups',
  project: '/view/projects',
  // TODO 待改善，与/view/projects合并
  projectV2: '/view/v2/projects',
  workflow: '/view/workflow_instances',
  asyncTasks: '/view/async_task_instances',
  // tasks: '/view/task_instances',
  tasksV2: '/view/v2/task_instances',
  task: '/view/task_instance',
  log: '/view/logs',
  dsl: '/view/workflow',
  processLog: '/view/logs/workflow',
  secretKey: '/view/namespaces',
  library: '/view/nodes',
  parameter: '/view/parameters',
  triggerEvent: '/view/trigger_events',
  trigger: '/view/trigger',
  version: 'https://api.jianmu.dev/versions/ci',
  cache: '/view/caches',
};
const hubUrl = import.meta.env.VITE_JIANMU_HUB_API_BASE_URL;
/** 建木Hub远程API基础URL */
const baseHubUrl = {
  processTemplate: '/hub/view/workflow_templates',
  node_definitions: '/hub/view/node_definitions',
};

/**
 * 获取官方节点定义列表（从建木Hub）
 * @param dto 搜索参数，包含分页、名称过滤等条件
 * @returns 返回分页的官方节点定义列表
 */
export function getOfficialNodes(dto: INodeDefinitionSearchingDto): Promise<IHubNodePageVo<INodeDefinitionVo>> {
  return restProxy({
    url: `${hubUrl}${baseHubUrl.node_definitions}/search`,
    method: 'get',
    payload: dto,
  });
}

/**
 * 查询项目组列表
 * @returns 返回所有项目组信息的数组
 */
export function queryProjectGroup(): Promise<IProjectGroupVo[]> {
  return restProxy({
    url: baseUrl.projectGroup,
    method: 'get',
  });
}

/**
 * 查询项目列表（分页）
 * @param dto 查询参数，包含分页信息、项目组ID、名称过滤、排序方式等
 * @returns 返回分页的项目列表
 */
export function queryProject(dto: IProjectQueryingDto): Promise<IPageVo<IProjectVo>> {
  return restProxy({
    url: baseUrl.projectV2,
    method: 'get',
    payload: dto,
  });
}

/**
 * 获取流程模版详情（从建木Hub）
 * @param dto 流程模版ID
 * @returns 返回流程模版详情，包含DSL和节点定义信息
 */
export function getProcessTemplate(dto: number): Promise<IProcessTemplateVo> {
  return restProxy({
    url: `${hubUrl}${baseHubUrl.processTemplate}/${dto}`,
    method: 'get',
  });
}

/**
 * 获取项目详情
 * @param projectId 项目唯一标识
 * @returns 返回项目详情，包含DSL、工作流引用等信息
 */
export function fetchProjectDetail(projectId: string): Promise<IProjectDetailVo> {
  return restProxy({
    url: `${baseUrl.project}/${projectId}`,
    method: 'get',
  });
}

/**
 * 获取流程执行记录列表
 * @param workflowRef 工作流唯一引用标识
 * @returns 返回该工作流的所有执行记录数组
 */
export function listWorkflowExecutionRecord(workflowRef: string): Promise<IWorkflowExecutionRecordVo[]> {
  return restProxy<IWorkflowExecutionRecordVo[]>({
    url: `${baseUrl.workflow}/${workflowRef}`,
    method: 'get',
  });
}

/**
 * 获取异步任务实例列表
 * @param triggerId 触发器ID
 * @returns 返回该触发器关联的所有异步任务实例
 */
export function listAsyncTaskInstance(triggerId: string): Promise<IAsyncTaskInstanceVo[]> {
  return restProxy<IAsyncTaskInstanceVo[]>({
    url: `${baseUrl.asyncTasks}/${triggerId}`,
    method: 'get',
  });
}

/**
 * 获取任务实例列表
 * @param businessId 业务ID（异步任务实例ID）
 * @returns 返回该异步任务关联的所有任务执行记录
 */
export function listTaskInstance(businessId: string): Promise<ITaskExecutionRecordVo[]> {
  return restProxy<ITaskExecutionRecordVo[]>({
    url: `${baseUrl.tasksV2}/${businessId}`,
    method: 'get',
  });
}

/**
 * 获取任务参数列表
 * @param taskId 任务实例ID
 * @returns 返回该任务的所有参数（输入/输出）
 */
export function listTaskParam(taskId: string): Promise<ITaskParamVo[]> {
  return restProxy<ITaskParamVo[]>({
    url: `${baseUrl.task}/${taskId}/parameters`,
    method: 'get',
  });
}

/**
 * 获取工作流DSL定义
 * @param workflowRef 工作流唯一引用标识
 * @param workflowVersion 工作流版本号
 * @returns 返回工作流DSL文本和节点定义列表
 */
export function fetchWorkflow(workflowRef: string, workflowVersion: string): Promise<IWorkflowVo> {
  return restProxy<IWorkflowVo>({
    url: `${baseUrl.dsl}/${workflowRef}/${workflowVersion}`,
    method: 'get',
  });
}

/**
 * 获取命名空间列表（密钥管理）
 * @returns 返回凭证管理器类型和命名空间列表
 */
export function listNamespace(): Promise<INamespacesVo> {
  return restProxy<INamespacesVo>({
    url: baseUrl.secretKey,
    method: 'get',
  });
}

/**
 * 获取命名空间详情（密钥管理）
 * @param name 命名空间名称
 * @returns 返回命名空间详情
 */
export function fetchNamespaceDetail(name: string): Promise<INamespaceDetailVo> {
  return restProxy<INamespaceDetailVo>({
    url: `${baseUrl.secretKey}/${name}`,
    method: 'get',
  });
}

/**
 * 获取指定命名空间下的密钥列表
 * @param namespace 命名空间名称
 * @returns 返回该命名空间下所有密钥名称数组
 */
export function listSecretKey(namespace: string): Promise<string[]> {
  return restProxy<string[]>({
    url: `${baseUrl.secretKey}/${namespace}/keys`,
    method: 'get',
  });
}

/**
 * 获取节点库列表（分页）
 * @param dto 分页查询参数
 * @returns 返回分页的节点库列表
 */
export function fetchNodeLibraryList(dto: IPageDto): Promise<IPageVo<INodeVo>> {
  return restProxy<IPageVo<INodeVo>>({
    url: `${baseUrl.library}`,
    method: 'get',
    payload: dto,
  });
}

/**
 * 获取参数类型列表
 * @returns 返回所有可用的参数类型字符串数组
 */
export function fetchParameterType(): Promise<string[]> {
  return restProxy({
    url: `${baseUrl.parameter}/types`,
    method: 'get',
  });
}

/**
 * 获取触发器事件详情
 * @param triggerId 触发器ID
 * @returns 返回触发器事件，包含payload和参数信息
 */
export function fetchTriggerEvent(triggerId: string): Promise<ITriggerEventVo> {
  return restProxy<ITriggerEventVo>({
    url: `${baseUrl.triggerEvent}/${triggerId}`,
    method: 'get',
  });
}

/**
 * 获取触发器Webhook地址
 * @param projectId 项目ID
 * @returns 返回Webhook URL地址
 */
export function fetchTriggerWebhook(projectId: string): Promise<ITriggerWebhookVo> {
  return restProxy({
    url: `${baseUrl.trigger}/webhook/${projectId}`,
    method: 'get',
  });
}

/**
 * 获取建木CI版本列表（从远程API）
 * 该请求有1秒超时限制，网络不佳时可能失败
 * @returns 返回版本信息数组，包含版本号和发布链接
 */
export function fetchVersion(): Promise<IVersionVo[]> {
  return restProxy({
    url: `${baseUrl.version}`,
    method: 'get',
    timeout: 1000,
  });
}

/**
 * 获取项目组列表
 * @returns 返回所有项目组信息的数组
 */
export function listProjectGroup(): Promise<IProjectGroupVo[]> {
  return restProxy<IProjectGroupVo[]>({
    url: `${baseUrl.projectGroup}`,
    method: 'get',
  });
}

/**
 * 查询项目组详情
 * @param projectGroupId 项目组唯一标识
 * @returns 返回项目组详情信息
 */
export function getProjectGroupDetail(projectGroupId: string): Promise<IProjectGroupVo> {
  return restProxy({
    url: `${baseUrl.projectGroup}/${projectGroupId}`,
    method: 'get',
  });
}

/**
 * 获取节点库详情
 * @param ownerRef 节点拥有者引用标识
 * @param ref 节点引用标识
 * @returns 返回节点完整信息
 */
export function fetchNodeLibrary(ownerRef: string, ref: string): Promise<INodeVo> {
  return restProxy<INodeVo>({
    url: `${baseUrl.library}/${ownerRef}/${ref}`,
    method: 'get',
  });
}

/**
 * 获取项目缓存信息
 * @param workflowRef 工作流引用标识
 * @returns 返回项目缓存详情，包含节点缓存列表
 */
export function fetchProjectCache(workflowRef: string) {
  return restProxy<IProjectCacheVo>({
    url: `${baseUrl.cache}/${workflowRef}`,
    method: 'post',
  });
}

/**
 * 获取节点缓存信息
 * @param asyncTaskId 异步任务实例ID
 * @returns 返回该异步任务的所有节点缓存数组
 */
export function fetchNodeCache(asyncTaskId: string) {
  return restProxy<INodeCacheVo[]>({
    url: `${baseUrl.cache}/async_task_instances/${asyncTaskId}`,
    method: 'post',
  });
}
