/**
 * 可变类型工具
 * 将类型T中的所有readonly属性转换为可写属性
 * 常用于将DTO接口转换为可编辑的表单接口
 * @template T 原始类型（通常包含readonly属性）
 */
export type Mutable<T> = {
  -readonly [P in keyof T]: T[P];
};
