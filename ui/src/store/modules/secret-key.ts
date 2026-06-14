import { ActionContext, Module } from 'vuex';
import { IRootState } from '@/model';
import { IState } from '@/model/modules/secret-key';
import { listNamespace } from '@/api/view-no-auth';
import { INamespacesVo } from '@/api/dto/secret-key';
import { CredentialManagerTypeEnum } from '@/api/dto/enumeration';

/**
 * 命名空间
 */
export const namespace = 'secret-key';

export default {
  namespaced: true,
  /**
   * 状态工厂函数
   * 初始化密钥管理模块的状态，默认使用本地凭证管理器
   */
  state: () => {
    return {
      credentialManagerType: CredentialManagerTypeEnum.LOCAL,
      namespaces: [],
    };
  },
  mutations: {
    /**
     * 更新命名空间列表
     * @param state 当前密钥模块状态
     * @param param1 包含credentialManagerType（凭证管理器类型）和list（命名空间列表）
     */
    mutateNamespaces(state: IState, { credentialManagerType, list }: INamespacesVo) {
      state.credentialManagerType = credentialManagerType;
      state.namespaces = list;
    },
    /**
     * 从列表中移除指定命名空间
     * @param state 当前密钥模块状态
     * @param name 要删除的命名空间名称
     */
    mutateNamespaceDeletion(state: IState, name: string) {
      const index = state.namespaces.findIndex(item => item.name === name);
      state.namespaces.splice(index, 1);
    },
  },
  actions: {
    /**
     * 获取并刷新命名空间列表
     * 从服务端获取最新的命名空间数据并更新到state中
     * @param param0 ActionContext
     */
    async listNamespace({ commit }: ActionContext<IState, IRootState>): Promise<void> {
      commit('mutateNamespaces', await listNamespace());
    },
  },
} as Module<IState, IRootState>;
