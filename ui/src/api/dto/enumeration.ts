/**
 * 流程执行记录状态枚举
 * 描述工作流/管道实例的运行状态
 */
export enum WorkflowExecutionRecordStatusEnum {
  /** 待启动 */
  INIT = 'INIT',
  /** 执行中 */
  RUNNING = 'RUNNING',
  /** 已完成 */
  FINISHED = 'FINISHED',
  /** 已终止（手动停止） */
  TERMINATED = 'TERMINATED',
  /** 已挂起（等待手动干预） */
  SUSPENDED = 'SUSPENDED',
}

/**
 * 项目状态枚举
 * 描述项目（流程/管道）最后一次执行的状态
 */
export enum ProjectStatusEnum {
  /** 待启动 */
  INIT = 'INIT',
  /** 执行中 */
  RUNNING = 'RUNNING',
  /** 执行失败 */
  FAILED = 'FAILED',
  /** 执行成功 */
  SUCCEEDED = 'SUCCEEDED',
  /** 已挂起 */
  SUSPENDED = 'SUSPENDED',
}

/**
 * 任务状态枚举
 * 描述流程中单个任务节点的执行状态
 */
export enum TaskStatusEnum {
  /** 待启动 */
  INIT = 'INIT',
  /** 排队中（等待Worker资源） */
  WAITING = 'WAITING',
  /** 执行中 */
  RUNNING = 'RUNNING',
  /** 已跳过 */
  SKIPPED = 'SKIPPED',
  /** 执行失败 */
  FAILED = 'FAILED',
  /** 执行成功 */
  SUCCEEDED = 'SUCCEEDED',
  /** 已挂起 */
  SUSPENDED = 'SUSPENDED',
  /** 已忽略（失败后被忽略） */
  IGNORED = 'IGNORED',
}

/**
 * 项目导入类型枚举
 * 描述Git仓库的访问协议类型
 */
export enum ProjectImporterTypeEnum {
  /** SSH协议 */
  SSH = 'SSH',
  /** HTTPS协议 */
  HTTPS = 'HTTPS',
}

/**
 * DSL来源枚举
 * 描述项目DSL定义的来源
 */
export enum DslSourceEnum {
  /** 从Git仓库同步 */
  GIT = 'GIT',
  /** 本地存储 */
  LOCAL = 'LOCAL',
}

/**
 * DSL类型枚举
 * 描述流程定义的类型
 */
export enum DslTypeEnum {
  /** 工作流（有向无环图） */
  WORKFLOW = 'WORKFLOW',
  /** 管道（线性执行） */
  PIPELINE = 'PIPELINE',
}

/**
 * 任务参数类型枚举
 * 描述任务是输入参数还是输出参数
 */
export enum TaskParamTypeEnum {
  /** 输入参数 */
  INPUT = 'INPUT',
  /** 输出参数 */
  OUTPUT = 'OUTPUT',
}

/**
 * 触发类型枚举
 * 描述项目的触发方式
 */
export enum TriggerTypeEnum {
  /** Webhook触发（HTTP回调） */
  WEBHOOK = 'WEBHOOK',
  /** Cron定时触发 */
  CRON = 'CRON',
  /** 手动触发 */
  MANUAL = 'MANUAL',
}

/**
 * 节点类型枚举
 * 描述节点执行所需的Worker类型
 */
export enum NodeTypeEnum {
  /** Docker容器节点 */
  DOCKER = 'DOCKER',
  /** Shell脚本节点 */
  SHELL = 'SHELL',
  /** 本地节点 */
  LOCAL = 'LOCAL',
  /** 社区节点 */
  COMMUNITY = 'COMMUNITY',
}

/**
 * 归属类型枚举
 * 描述节点或资源的归属范围
 */
export enum OwnerTypeEnum {
  /** 个人所有 */
  PERSONAL = 'PERSONAL',
  /** 组织所有 */
  ORGANIZATION = 'ORGANIZATION',
  /** 本地所有 */
  LOCAL = 'LOCAL',
}

/**
 * 密钥管理器类型枚举
 * 描述密钥存储的后端实现
 */
export enum CredentialManagerTypeEnum {
  /** 本地存储 */
  LOCAL = 'local',
  /** HashiCorp Vault */
  VAULT = 'vault',
}

/**
 * Webhook请求状态枚举
 * 描述Webhook请求的处理结果
 */
export enum WebhookRequstStateEnum {
  /** 请求成功 */
  OK = 'OK',
  /** 请求不被接受（参数不匹配等） */
  NOT_ACCEPTABLE = 'NOT_ACCEPTABLE',
  /** 未授权（认证失败） */
  UNAUTHORIZED = 'UNAUTHORIZED',
  /** 未找到（资源不存在） */
  NOT_FOUND = 'NOT_FOUND',
  /** 未知状态 */
  UNKNOWN = 'UNKNOWN',
}

/**
 * 参数类型枚举
 * 描述特殊参数类型
 */
export enum ParamTypeEnum {
  /** 密钥类型参数（敏感信息） */
  SECRET = 'SECRET',
}

/**
 * 项目排序枚举
 * 描述项目列表的排序方式
 */
export enum SortTypeEnum {
  /** 默认排序（创建时间倒序） */
  DEFAULT_SORT = 'DEFAULT_SORT',
  /** 按最后修改时间排序 */
  LAST_MODIFIED_TIME = 'LAST_MODIFIED_TIME',
  /** 按最后执行时间排序 */
  LAST_EXECUTION_TIME = 'LAST_EXECUTION_TIME',
}

/**
 * 失败处理模式枚举
 * 描述任务执行失败时的处理策略
 */
export enum FailureModeEnum {
  /** 忽略失败，继续执行后续任务 */
  IGNORE = 'IGNORE',
  /** 挂起流程，等待手动处理 */
  SUSPEND = 'SUSPEND',
}

/**
 * 节点定义可见类型枚举
 * 描述节点定义的可见范围
 */
export enum VisibleTypeEnum {
  /** 公开（所有人可见） */
  PUBLIC = 'PUBLIC',
  /** 私有（仅创建者可见） */
  PRIVATE = 'PRIVATE',
  /** 组织内可见 */
  ORGANIZATION_VISIBLE = 'ORGANIZATION_VISIBLE',
}

/**
 * Worker类型枚举
 * 描述执行任务的工作节点类型
 */
export enum WorkerTypeEnum {
  /** 嵌入式Worker（与主应用同进程） */
  EMBEDDED = 'EMBEDDED',
  /** Docker Worker */
  DOCKER = 'DOCKER',
  /** Kubernetes Worker */
  KUBERNETES = 'KUBERNETES',
  /** Shell Worker */
  SHELL = 'SHELL',
}

/**
 * Worker状态枚举
 * 描述Worker的在线状态
 */
export enum WorkerStatusEnum {
  /** 在线 */
  ONLINE = 'ONLINE',
  /** 离线 */
  OFFLINE = 'OFFLINE',
}
