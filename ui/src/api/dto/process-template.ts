import { IPageDto } from '@/api/dto/common';
import { DslTypeEnum, NodeTypeEnum } from './enumeration';

/**
 * 流程模版分类值对象
 * 用于展示流程模版的分类信息
 */
export interface ICategoriesVo
  extends Readonly<{
    /** 分类唯一标识 */
    id: number;
    /** 分类名称 */
    name: string;
    /** 分类图标URL（可选） */
    icon?: string;
  }> {}

/**
 * 流程模版查询DTO
 * 用于分页查询流程模版列表，支持按名称和分类过滤
 */
export interface IWorkflowTemplateViewingDto
  extends Readonly<
    IPageDto & {
      /** 模版名称过滤（模糊匹配） */
      name?: string;
      /** 模版分类ID过滤 */
      templateCategoryId?: number;
    }
  > {}

/**
 * 流程模版内容值对象
 * 包含模版的DSL定义和使用的节点定义信息
 */
export interface IContentVo
  extends Readonly<{
    /** 模版唯一标识 */
    id: number;
    /** 模版名称 */
    name: string;
    /** DSL类型（工作流/管道） */
    type: DslTypeEnum;
    /** DSL定义文本 */
    dsl: string;
    /** 模版中使用的节点定义列表 */
    nodeDefs: {
      /** 节点名称 */
      name: string;
      /** 节点描述 */
      description?: string;
      /** 节点类型 */
      type: string;
      /** 节点图标 */
      icon?: string;
      /** 节点拥有者引用 */
      ownerRef: string;
      /** 源代码链接 */
      sourceLink?: string;
      /** 文档链接 */
      documentLink?: string;
      /** Worker类型 */
      workerType: NodeTypeEnum;
    }[];
  }> {}

/**
 * 流程模版分页列表值对象
 * 包含分页信息和模版内容列表
 */
export interface ITemplateListVo
  extends Readonly<{
    /** 总记录数 */
    totalElements: number;
    /** 总页数 */
    totalPages: number;
    /** 当前页码 */
    pageNum: number;
    /** 当前页大小 */
    size: number;
    /** 模版内容列表 */
    content: IContentVo[];
  }> {}
