/**
 * JSON数据类型枚举
 * 描述JSON节点的类型
 */
export enum JsonDataType {
  /** 数组类型 */
  ARRAY = 'array',
  /** 基础值类型（字符串、数字、布尔值等） */
  VALUE = 'value',
  /** 对象类型 */
  OBJECT = 'object',
}

/**
 * JSON数据基础接口
 * 所有JSON节点类型的公共属性
 */
interface JsonDataBase {
  /** 节点键名 */
  key: string;
  /** 节点数据类型 */
  type: JsonDataType;
  /** 节点深度（从0开始） */
  depth: number;
  /** 节点路径（如 $.user.name） */
  path: string;
}

/**
 * JSON数据联合类型
 */
export type JsonData = JsonDataArray | JsonDataObject | JsonDataValue;

/**
 * JSON数组类型节点
 */
export interface JsonDataArray extends JsonDataBase {
  type: JsonDataType.ARRAY;
  /** 数组长度 */
  length: number;
  /** 子节点列表 */
  children: Array<JsonData>;
}

/**
 * JSON对象类型节点
 */
export interface JsonDataObject extends JsonDataBase {
  type: JsonDataType.OBJECT;
  /** 对象属性数量 */
  length: number;
  /** 子节点列表 */
  children: Array<JsonData>;
}

/**
 * JSON基础值类型节点
 */
export interface JsonDataValue extends JsonDataBase {
  type: JsonDataType.VALUE;
  /** 节点值 */
  value?: any;
}

/**
 * 选中的JSON数据
 * 用于复制和展示选中的节点信息
 */
export interface SelectedJsonData {
  /** 节点键名 */
  key: string;
  /** 节点值（字符串形式） */
  value: string;
  /** 节点路径 */
  path: string;
}

/**
 * 颜色模式枚举
 * 控制JSON查看器的主题
 */
export enum ColorMode {
  /** 亮色主题 */
  LIGHT = 'light',
  /** 暗色主题 */
  DARK = 'dark',
}
