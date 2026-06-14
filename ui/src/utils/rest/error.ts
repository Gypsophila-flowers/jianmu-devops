import { AxiosResponse } from 'axios';

/**
 * 超时错误
 * 当HTTP请求超过设定的超时时间未得到响应时抛出
 */
export class TimeoutError extends Error {
  /** 超时时对应的axios响应对象 */
  response: AxiosResponse;

  /**
   * 构造超时错误实例
   * @param response axios响应对象，包含请求配置等信息
   * @param message 可选的错误描述信息
   */
  constructor(response: AxiosResponse, message?: string) {
    super(message);
    this.name = 'TimeoutError';
    this.response = response;
  }
}

/**
 * HTTP错误
 * 当HTTP请求返回非2xx状态码时抛出，携带完整的响应信息
 */
export class HttpError extends Error {
  /** HTTP响应对象，包含status、data等信息 */
  response: AxiosResponse;

  /**
   * 构造HTTP错误实例
   * @param response axios响应对象，包含HTTP状态码和响应体
   * @param message 可选的错误描述信息
   */
  constructor(response: AxiosResponse, message?: string) {
    super(message);
    this.name = 'HttpError';
    this.response = response;
  }
}
