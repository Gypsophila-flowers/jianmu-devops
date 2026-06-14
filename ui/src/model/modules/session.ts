import { Mutable } from '@/utils/lib';
import { ISessionCreatingDto, ISessionVo } from '@/api/dto/session';

/**
 * 用户设置接口
 * 预留的用户个性化设置扩展点
 */
export interface IUserSettings {}

/**
 * 会话模块的Vuex状态接口
 * 管理用户登录会话的完整生命周期状态
 */
export interface IState {
  /** 登录用户名 */
  username: string;
  /** 是否记住用户名 */
  remember: boolean;
  /** 用户个性化设置 */
  userSettings: IUserSettings;
  /** 当前会话凭证信息，undefined表示未登录 */
  session?: ISessionVo;
}

/**
 * localStorage中的会话存储结构
 * key为用户标识，value为对应的状态
 */
export interface IStorage {
  [key: string]: IState;
}

/**
 * 登录表单接口
 * 继承自会话创建DTO，增加"记住用户名"选项
 */
export interface ILoginForm extends Mutable<ISessionCreatingDto> {
  remember: boolean;
}
