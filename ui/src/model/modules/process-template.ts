import { IWorkflowTemplateViewingDto } from '@/api/dto/process-template';
import { Mutable } from '@/utils/lib';

/**
 * 流程模版查询表单接口
 * 将IWorkflowTemplateViewingDto的只读属性转为可写，用于表单绑定
 */
export interface IWorkflowTemplateViewingForm extends Mutable<IWorkflowTemplateViewingDto> {}

/**
 * 模版分类点击数据接口
 * 记录用户点击流程模版分类时的相关数据
 */
export interface ITemplatesCLickData {
  /** 分类ID */
  classifyId?: number;
  /** 模版ID */
  templateId?: number;
  /** 模版名称 */
  templateName: string;
}

/**
 * 流程模版搜索表单接口
 */
export interface IProcessTemplatesForm {
  /** 搜索的流程模版名称 */
  processTemplatesName: string;
}
