import { NodeTypeEnum, OwnerTypeEnum } from './enumeration';

/**
 * 创建节点DTO
 * 用于向节点库中添加新的本地节点定义
 */
export interface INodeCreatingDto
  extends Readonly<{
    /** 节点名称 */
    name: string;
    /** 节点描述（可选） */
    description?: string;
    /** 节点DSL定义内容 */
    dsl: string;
  }> {}

/**
 * 节点库节点值对象
 * 包含节点的完整信息，用于节点列表展示
 */
export interface INodeVo
  extends Readonly<{
    /** 节点图标URL */
    icon: string;
    /** 节点名称 */
    name: string;
    /** 拥有者名称 */
    ownerName: string;
    /** 拥有者类型（个人/组织/本地） */
    ownerType: OwnerTypeEnum;
    /** 拥有者唯一引用标识 */
    ownerRef: string;
    /** 创建者名称 */
    creatorName: string;
    /** 创建者唯一引用标识 */
    creatorRef: string;
    /** 节点类型（Docker/Shell等） */
    type: NodeTypeEnum;
    /** 节点描述 */
    description: string;
    /** 节点唯一引用标识 */
    ref: string;
    /** 源代码链接 */
    sourceLink: string;
    /** 文档链接 */
    documentLink: string;
    /** 可用版本列表 */
    versions: string[];
    /** 是否已废弃 */
    deprecated: boolean;
  }> {}
