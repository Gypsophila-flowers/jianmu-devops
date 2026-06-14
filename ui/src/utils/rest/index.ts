import axios, { AxiosResponse, AxiosTransformer, Method } from 'axios';
import qs from 'qs';
import { HttpError, TimeoutError } from '@/utils/rest/error';
import _store from '@/store';
import { namespace as sessionNs } from '@/store/modules/session';
import { IState as ISessionState } from '@/model/modules/session';

/**
 * 创建axios实例，配置基础URL
 * baseURL从环境变量VITE_AXIOS_BASE_URL中获取
 */
const instance = axios.create({
  // `baseURL` will be prepended to `url` unless `url` is absolute.
  // baseURL: 'http://xxx.xxx.xxx.xxx/',
  baseURL: import.meta.env.VITE_AXIOS_BASE_URL as string | undefined,
  // default is `0` (no timeout)
  // timeout: 10 * 1000,
});

/**
 * 请求拦截器
 * 在每次发送请求前，将当前页面的URL记录到请求头中
 * 用于后续判断响应返回时页面是否已发生跳转
 */
instance.interceptors.request.use(
  config => {
    // 发送请求时记录当前的路由地址
    config.headers.locationHref = window.location.href;
    return config;
  },
  error => {
    return Promise.reject(error);
  },
);

/** 请求体类型枚举：form-data表单、json数据、file文件上传 */
type PayloadType = 'form-data' | 'json' | 'file';

/**
 * REST请求配置接口
 */
export interface IRequest {
  /** 请求URL地址 */
  url: string;
  /** HTTP请求方法 */
  method: Method;
  /** 自定义请求头 */
  headers?: {
    [key: string]: string;
  };
  /** 请求载荷（GET/DELETE时作为query参数，POST/PUT/PATCH时作为请求体） */
  payload?: any;
  /** 请求体编码类型，默认为json */
  payloadType?: PayloadType;
  /** 是否需要认证（自动注入Authorization头） */
  auth?: boolean;
  /** 下载进度回调函数 */
  onDownloadProgress?: (event: any) => void;
  /** 请求超时时间（毫秒），默认20秒 */
  timeout?: number;
}

/**
 * 统一REST请求方法
 * 根据请求方法类型自动处理参数序列化、Content-Type设置、认证token注入等
 * @param options 请求配置对象
 * @param options.url 请求地址
 * @param options.method HTTP方法
 * @param options.headers 自定义请求头
 * @param options.payload 请求数据
 * @param options.payloadType 请求体编码格式
 * @param options.auth 是否注入认证信息
 * @param options.onDownloadProgress 下载进度回调
 * @param options.timeout 超时时间（毫秒）
 * @returns 返回响应数据，具体类型取决于响应Content-Type
 * @throws {TimeoutError} 请求超时时抛出
 * @throws {HttpError} HTTP请求出错时抛出（包含response信息）
 */
export default async function rest({
  url,
  method,
  headers = {},
  payload = {},
  payloadType = 'json',
  auth = false,
  onDownloadProgress,
  timeout,
}: IRequest): Promise<any> {
  const m = method.toLocaleLowerCase();
  let contentType: string | undefined;
  let transformRequest: AxiosTransformer | undefined;
  // let params: object | undefined;
  // let data: object | undefined;
  let params: Record<string, unknown> | undefined;
  let data: Record<string, unknown> | undefined;
  if (m === 'get' || m === 'delete' || m === 'head') {
    // eslint-disable-next-line prefer-const
    params = payload;
  } else if (m === 'post' || m === 'put' || m === 'patch') {
    switch (payloadType) {
      case 'form-data':
        contentType = 'application/x-www-form-urlencoded';
        // eslint-disable-next-line prefer-const
        transformRequest = data => qs.stringify(data, { indices: false });
        break;
      case 'file':
        contentType = 'multipart/form-data';
        break;
      default:
        contentType = 'application/json; charset=utf-8';
        break;
    }

    // eslint-disable-next-line prefer-const
    data = payload;
  } else {
    throw new Error(`Invalid supported method (value: ${method})`);
  }

  if (contentType) {
    headers['Content-Type'] = contentType;
  }

  const store = _store as any;
  const { session } = store.state[sessionNs] as ISessionState;

  if (session) {
    // 统一注入Authorization
    headers['Authorization'] = `${session.type} ${session.token}`;
  }

  let res;

  try {
    // eslint-disable-next-line prefer-const
    res = await instance.request({
      url,
      method: m,
      headers,
      params,
      paramsSerializer: (params: any) => qs.stringify(params, { indices: false }),
      data,
      transformRequest,
      onDownloadProgress,
      // 设置20秒超时
      timeout: onDownloadProgress ? 0 : timeout || 20 * 1000,
    });
  } catch (err) {
    if (err.message.startsWith('timeout of')) {
      throw new TimeoutError(err.message);
    }

    throw new HttpError(err.response, err.message);
  }

  const newToken = res.headers['x-authorization-token'];

  if (newToken) {
    // 更新认证
    store.commit(`${sessionNs}/mutateToken`, newToken);
  }

  if (m === 'head') {
    return res.headers;
  }

  const resContentType = res.headers['content-type'];

  if (resContentType && resContentType.includes('text/plain') && typeof res.data === 'object') {
    return res.request.responseText;
  }

  return res.data;
}

/**
 * 控制调用接口后，响应出错过程中是否存在页面路由变化
 * 用于避免在用户已离开当前页面后仍执行错误页面跳转
 * @param res 响应出错时的AxiosResponse信息
 * @returns 如果页面未发生路由变化返回true，否则返回false
 */
export function checkLocation(res: AxiosResponse): boolean {
  return window.location.href === res.config.headers.locationHref;
}
