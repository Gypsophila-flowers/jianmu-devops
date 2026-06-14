import { WorkerTypeEnum, WorkerStatusEnum } from '@/api/dto/enumeration';

/**
 * Worker值对象
 * 描述已注册Worker的完整信息
 */
export interface IWorkerVo {
  /** Worker唯一标识 */
  id: string;
  /** Worker名称 */
  name: string;
  /** Worker标签 */
  tags: string;
  /** Worker容量（可并行执行的任务数） */
  capacity: number;
  /** 操作系统 */
  os: string;
  /** CPU架构 */
  arch: string;
  /** Worker类型（嵌入式/Docker/Kubernetes/Shell） */
  type: WorkerTypeEnum;
  /** Worker状态（在线/离线） */
  status: WorkerStatusEnum;
  /** 注册时间 */
  createdTime: string;
}
