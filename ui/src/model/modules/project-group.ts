import { IProjectGroupAddingDto, IProjectGroupCreatingDto, IProjectGroupEditingDto } from '@/api/dto/project-group';
import { Mutable } from '@/utils/lib';

/**
 * 项目组创建表单接口
 * 将IProjectGroupCreatingDto的只读属性转为可写，用于表单双向绑定
 */
export interface IProjectGroupCreateFrom extends Mutable<IProjectGroupCreatingDto> {}

/**
 * 项目组编辑表单接口
 * 将IProjectGroupEditingDto的只读属性转为可写，用于表单双向绑定
 */
export interface IProjectGroupEditFrom extends Mutable<IProjectGroupEditingDto> {}

/**
 * 项目组添加项目表单接口
 * 将IProjectGroupAddingDto的只读属性转为可写，用于表单双向绑定
 */
export interface IProjectGroupAddingForm extends Mutable<IProjectGroupAddingDto> {}

/**
 * 项目组模块的Vuex状态接口
 * key为项目组ID，value为该项目组的折叠状态（true为折叠）
 */
export interface IState {
  [key: string]: boolean;
}
