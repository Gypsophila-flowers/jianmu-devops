import { ActionContext, Module } from 'vuex';
import { ILoginForm, IState } from '@/model/modules/session';
import { IRootState } from '@/model';
import { authLogin, create } from '@/api/session';
import { IOauth2LoggingDto, ISessionVo } from '@/api/dto/session';
import { getStorage, setStorage } from '@/utils/storage';
import dynamicRender from '@/utils/dynamic-render';

/**
 * 命名空间
 */
export const namespace = 'session';

/** localStorage中默认状态的存储键名 */
const DEFAULT_STATE_KEY = '_default';

/** 会话模块的默认初始状态 */
const DEFAULT_STATE: IState = {
  username: '',
  remember: false,
  userSettings: {},
  session: undefined,
};

/**
 * 从localStorage中获取会话状态
 * 支持按用户名获取不同用户的历史状态（用于"记住用户名"功能）
 * @param username 可选，指定用户名获取对应的历史状态
 * @returns 返回用户的会话状态，如果不存在则返回默认状态
 */
function getState(username?: string): IState {
  let storage = getStorage<Record<string, IState>>(namespace);
  if (!storage) {
    storage = {
      [DEFAULT_STATE_KEY]: DEFAULT_STATE,
    };
  }
  return storage[username ? `${namespace}_${username}` : DEFAULT_STATE_KEY];
}

/**
 * 将会话状态持久化到localStorage
 * 同时备份当前用户名对应的状态，用于下次登录时恢复
 * @param state 需要保存的会话状态对象
 */
function saveState(state: IState): void {
  let storage = getStorage<Record<string, IState>>(namespace) as Record<string, IState>;
  if (!storage) {
    storage = {};
  }
  storage[DEFAULT_STATE_KEY] = state;
  // 备份，用于下次使用
  storage[`${namespace}_${state.username}`] = state;

  setStorage(namespace, storage);
}

export default {
  namespaced: true,
  /**
   * 状态工厂函数
   * 从localStorage中恢复上次的会话状态
   */
  state: () => {
    return getState();
  },
  mutations: {
    /**
     * 登录成功后更新会话状态
     * 将session信息和登录表单数据合并到state中，同时恢复用户的历史设置
     * @param state 当前会话状态
     * @param param1 包含session（会话凭证）和loginForm（登录表单）的对象
     */
    mutate(
      state: IState,
      {
        session,
        loginForm: { username, remember },
      }: {
        session: ISessionVo;
        loginForm: ILoginForm;
      },
    ) {
      const previousState: IState = getState(username);

      state.username = username;
      state.remember = remember;
      if (previousState && previousState.userSettings) {
        // 恢复用户设置
        state.userSettings = previousState.userSettings;
      } else {
        // 数据被认为篡改场景
        // 默认用户设置
        state.userSettings = DEFAULT_STATE.userSettings;
      }
      state.session = session;

      saveState(state);
    },

    /**
     * OAuth第三方登录成功后更新会话状态
     * @param state 当前会话状态
     * @param session OAuth登录返回的会话信息
     */
    oauthMutate(state: IState, session: ISessionVo) {
      state.session = session;
      state.username = session.username;
      saveState(state);
    },

    /**
     * 更新认证token
     * 当服务端返回新token时（通过响应头x-authorization-token），更新本地存储的token
     * @param state 当前会话状态
     * @param token 新的认证token
     */
    mutateToken(state: IState, token: string) {
      (state.session as any).token = token;

      saveState(state);
    },

    /**
     * 清除会话（退出登录）
     * 将session置为undefined，实现登出效果
     * @param state 当前会话状态
     */
    mutateDeletion(state: IState) {
      // 直接将session重置，避免出现调用方法后session值还在的情况
      state.session = undefined;
      saveState(state);
    },
  },
  actions: {
    /**
     * 用户名密码登录
     * 调用登录API创建会话，成功后通过mutation更新状态
     * @param param0 ActionContext
     * @param loginForm 登录表单数据，包含username、password、remember
     */
    async create({ commit, state }: ActionContext<IState, IRootState>, loginForm: ILoginForm): Promise<void> {
      const session = await create({
        username: loginForm.username,
        password: loginForm.password,
      });

      commit('mutate', { session, loginForm });
    },
    /**
     * OAuth第三方登录
     * 支持普通OAuth登录和Git仓库关联的OAuth登录两种场景
     * @param param0 ActionContext
     * @param payload OAuth登录参数，包含code、thirdPartyType、redirectUri等
     */
    async oauthLogin({ commit }: ActionContext<IState, IRootState>, payload: IOauth2LoggingDto): Promise<void> {
      const session =
        payload.gitRepo && payload.gitRepoOwner
          ? await authLogin({
            code: payload.code,
            thirdPartyType: payload.thirdPartyType,
            redirectUri: payload.redirectUri,
            gitRepo: payload.gitRepo,
            gitRepoOwner: payload.gitRepoOwner,
          })
          : await authLogin({
            code: payload.code,
            thirdPartyType: payload.thirdPartyType,
            redirectUri: payload.redirectUri,
          });
      commit('oauthMutate', session);
    },
    /**
     * 打开认证对话框
     * 在用户未登录或token过期时，动态渲染登录验证弹窗
     * @param param0 ActionContext
     * @param param1 包含appContext（Vue应用上下文）和LoginVerify（登录验证组件）
     */
    async openAuthDialog({ rootState }: ActionContext<IState, IRootState>, { appContext, LoginVerify }) {
      dynamicRender(LoginVerify, appContext);
    },
  },
} as Module<IState, IRootState>;
