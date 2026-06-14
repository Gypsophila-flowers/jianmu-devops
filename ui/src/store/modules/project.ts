import { IState } from '@/model/modules/project';
import { Module } from 'vuex';
import { IRootState } from '@/model';
import { SortTypeEnum } from '@/api/dto/enumeration';
import { getStorage, setStorage } from '@/utils/storage';

/**
 * 命名空间
 */
export const namespace = 'project';

/** 项目模块的默认状态，默认使用默认排序 */
const DEFAULT_STATE: IState = { sortType: SortTypeEnum.DEFAULT_SORT };

/**
 * 从localStorage中获取项目模块的持久化状态
 * @returns 返回持久化的状态对象，如果不存在则返回默认状态
 */
function getState(): IState {
  return getStorage<IState>(namespace) || DEFAULT_STATE;
}

export default {
  namespaced: true,
  /**
   * 状态工厂函数
   * 从localStorage恢复项目列表的排序方式偏好
   */
  state: () => {
    return getState();
  },
  mutations: {
    /**
     * 更新项目列表的排序方式
     * 同时将新的排序方式持久化到localStorage
     * @param state 当前项目模块状态
     * @param payload 新的排序方式枚举值
     */
    mutate(state: IState, payload: SortTypeEnum) {
      // 改变项目组列表的排序方式
      state.sortType = payload;
      setStorage(namespace, { sortType: payload });
    },
  },
} as Module<IState, IRootState>;
