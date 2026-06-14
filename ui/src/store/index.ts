import { ActionContext, createStore } from 'vuex';
import { IRootState, IScrollOffset } from '@/model';
import { IVersionVo } from '@/api/dto/common';
import { fetchVersion } from '@/api/view-no-auth';
import { RouteLocationNormalized } from 'vue-router';
import { IThirdPartyTypeVo } from '@/api/dto/session';
import { fetchThirdPartyType } from '@/api/session';

/**
 * 创建Vuex全局状态管理Store
 * 管理应用的版本信息、登录方式、Worker类型、参数类型、路由来源、滚动偏移等全局状态
 */
const store = createStore<IRootState>({
  // 开发环境开启严格模式，在严格模式下，无论何时发生了状态变更且不是由 mutation 函数引起的，将会抛出错误
  strict: process.env.NODE_ENV !== 'production',
  // 根状态
  state: {
    versions: [],
    thirdPartyType: '',
    authMode: 'readonly',
    workerTypes: [],
    parameterTypes: [],
    fromRoute: {
      path: '/',
      fullPath: '/',
    },
    scrollbarOffset: {},
  },
  // 根mutation
  mutations: {
    /**
     * 更新版本列表
     * @param state 根状态
     * @param payload 从远程API获取的版本信息数组
     */
    mutateVersions(state: IRootState, payload: IVersionVo[]): void {
      state.versions = payload;
    },
    /**
     * 更新第三方登录方式配置
     * @param state 根状态
     * @param payload 第三方登录方式信息，包含thirdPartyType和authMode
     */
    mutateThirdPartyType(state: IRootState, payload: IThirdPartyTypeVo): void {
      state.thirdPartyType = payload.thirdPartyType;
      state.authMode = payload.authMode;
    },
    /**
     * 更新Worker类型列表
     * @param state 根状态
     * @param payload Worker类型字符串数组
     */
    mutateWorkerTypes(state: IRootState, payload: string[]): void {
      state.workerTypes = payload;
    },

    /**
     * 更新参数类型列表
     * @param state 根状态
     * @param payload 参数类型字符串数组
     */
    mutateParameterTypes(state: IRootState, payload: string[]): void {
      state.parameterTypes = payload;
    },

    /**
     * 记录路由来源信息
     * 用于页面导航时的"返回"功能，过滤重复路由和登录页来源
     * @param state 根状态
     * @param param1 包含to（目标路由）和from（来源路由）的对象
     */
    mutateFromRoute(
      state: IRootState,
      {
        to,
        from,
      }: {
        to: RouteLocationNormalized;
        from: RouteLocationNormalized;
      },
    ): void {
      if (to.path === from.path) {
        // 忽略重复
        return;
      }

      if (from.path === '/login') {
        // 过滤来源
        state.fromRoute = { path: '/', fullPath: '/' };
        return;
      }

      const { path, fullPath } = from;
      state.fromRoute = { path, fullPath };
    },
    /**
     * 记录页面滚动条偏移量
     * 用于页面切换后恢复滚动位置
     * @param state 根状态
     * @param param1 包含fullPath（路由完整路径）、left和top（滚动偏移量）
     */
    mutateScrollbarOffset(
      state: IRootState,
      {
        fullPath,
        left,
        top,
      }: {
        fullPath: string;
      } & IScrollOffset,
    ) {
      const { scrollbarOffset } = state;
      scrollbarOffset[fullPath] = { left, top };
    },
  },
  // 根action
  actions: {
    /**
     * 应用初始化
     * 在应用启动时调用，加载版本信息和第三方登录方式等全局配置
     * @param param0 ActionContext，包含state和commit
     */
    async initialize({ state, commit }: ActionContext<IRootState, IRootState>): Promise<void> {
      if (state.versions.length === 0) {
        try {
          // 初始化版本
          commit('mutateVersions', await fetchVersion());
        } catch (err) {
          console.debug('fetch version failed', err.message);
        }
      }

      // 初始化平台登录方式
      try {
        commit('mutateThirdPartyType', await fetchThirdPartyType());
      } catch (err) {
        console.log('fetch third party type failed', err.message);
      }

      // if (state.workerTypes.length === 0) {
      //   // 初始化worker类型
      //   commit('mutateWorkerTypes', await listWorkerType());
      // }
      //
      // if (state.parameterTypes.length === 0) {
      //   // 初始化参数类型
      //   commit('mutateParameterTypes', await listParameterType());
      // }
    },
  },
});

/**
 * 动态加载并注册所有Vuex子模块
 * 自动扫描 ./modules/ 目录下的所有.ts文件，提取默认导出和namespace进行注册
 */
Object.values(import.meta.globEager('./modules/*.ts')).forEach(({ default: module, namespace }) =>
  store.registerModule(namespace, module),
);

export default store;
