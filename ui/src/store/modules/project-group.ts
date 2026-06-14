import { IState } from '@/model/modules/project-group';
import { Module } from 'vuex';
import { IRootState } from '@/model';
import { getStorage, setStorage } from '@/utils/storage';

/**
 * 命名空间
 */
export const namespace = 'project-group';

/** 项目组模块的默认状态（空对象，即所有项目组默认展开） */
const DEFAULT_STATE: IState = {};

/**
 * 从localStorage中获取项目组模块的持久化状态
 * @returns 返回保存的项目组折叠状态映射，如果不存在则返回默认状态
 */
function getState(): IState {
  return getStorage<IState>(namespace) || DEFAULT_STATE;
}

export default {
  namespaced: true,
  /**
   * 状态工厂函数
   * 从localStorage恢复各项目组的折叠/展开状态
   */
  state: () => {
    return getState();
  },
  mutations: {
    /**
     * 更新指定项目组的折叠状态
     * 同时将状态持久化到localStorage，保证页面刷新后状态不丢失
     * @param state 当前项目组模块状态
     * @param payload 包含id（项目组ID）和status（折叠状态，true为折叠）
     */
    mutate(state: IState, payload: { id: string; status: boolean }) {
      const { id, status } = payload;
      // 根据项目组id存入对应的折叠状态
      state[id] = status;
      setStorage(namespace, state);
    },
  },
} as Module<IState, IRootState>;
