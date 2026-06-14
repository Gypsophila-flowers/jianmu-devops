import { INodeCreatingDto, INodeVo } from '@/api/dto/node-library';
import { Mutable } from '@/utils/lib';

/**
 * 创建节点表单接口
 * 将INodeCreatingDto的只读属性转为可写，用于表单绑定
 */
export interface ICreateNodeForm extends Mutable<INodeCreatingDto> {}

/**
 * 节点库节点扩展接口
 * 在INodeVo基础上增加前端UI控制属性
 */
export interface INode extends INodeVo {
  /** 版本列表展开方向是否向下 */
  isDirectionDown?: boolean;
  /** 是否正在同步中 */
  isSync?: boolean;
  /** 是否正在删除中 */
  isDel?: boolean;
}
