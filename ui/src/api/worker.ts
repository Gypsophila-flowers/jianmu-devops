import { restProxy } from '@/api/index';
import { IWorkerVo } from '@/api/dto/worker';

/** Worker管理相关API的基础URL */
export const baseUrl = '/frontend/workers';

/**
 * 获取worker类型列表
 * @returns 返回所有可用的worker类型字符串数组
 */
export function listType(): Promise<string[]> {
  return restProxy({
    url: `${baseUrl}/types`,
    method: 'get',
    auth: true,
  });
}

/**
 * 获取worker列表
 * @returns 返回所有已注册的worker信息数组
 */
export function fetchWorkerList(): Promise<IWorkerVo[]> {
  return restProxy({
    url: `${baseUrl}`,
    method: 'get',
    auth: true,
  });
}

/**
 * 删除指定worker
 * @param id worker的唯一标识
 * @returns 返回Promise，操作成功时resolve为void
 */
export function deleteWorker(id: string): Promise<void> {
  return restProxy({
    url: `${baseUrl}/${id}`,
    method: 'delete',
    auth: true,
  });
}
