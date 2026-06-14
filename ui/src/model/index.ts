import { IVersionVo } from '@/api/dto/common';

/**
 * 滚动偏移量
 * 记录页面滚动条的水平和垂直位置
 */
export interface IScrollOffset {
  /** 水平滚动偏移量（像素） */
  left: number;
  /** 垂直滚动偏移量（像素） */
  top: number;
}

/**
 * Vuex根状态接口
 * 定义应用全局共享的状态结构
 */
export interface IRootState {
  /** 建木版本列表（从远程API获取） */
  versions: IVersionVo[];
  /** 第三方登录方式标识（如gitee、github等） */
  thirdPartyType: string;
  /** 认证模式（readonly: 只读模式，不需要登录即可查看） */
  authMode: string;
  /** 可用的Worker类型列表 */
  workerTypes: string[];
  /** 可用的参数类型列表 */
  parameterTypes: string[];
  /** 路由来源信息，用于实现"返回"功能 */
  fromRoute: {
    path: string;
    fullPath: string;
  };
  /** 各页面的滚动偏移量缓存，key为路由完整路径 */
  scrollbarOffset: {
    [fullPath: string]: IScrollOffset;
  };
}
