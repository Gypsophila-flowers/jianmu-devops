import rest, { IRequest } from '@/utils/rest';

/**
 * REST API统一代理方法
 * 封装底层rest调用，作为所有API请求的统一入口
 * @template T 响应数据的类型，默认为any
 * @param request 请求配置对象，包含url、method、payload等信息
 * @returns 返回Promise，resolve为响应数据
 */
export async function restProxy<T = any>(request: IRequest): Promise<T> {
  return await rest(request);
}
