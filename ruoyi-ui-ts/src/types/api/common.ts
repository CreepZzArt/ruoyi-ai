/** API 通用响应类型 */
export interface AjaxResult<T = any> {
  /** 状态码 */
  code: number
  /** 返回内容 */
  msg: string
  /** 数据对象 */
  data?: T
}

/** API 表格响应类型 */
export interface TableDataInfo<T = any> {
  /** 状态码 */
  code: number
  /** 返回内容 */
  msg: string
  /** 总记录数 */
  total: number
  /** 列表数据 */
  rows: T[]
}

/** 分页参数类型 */
export interface PageDomain {
  /** 当前记录起始索引 */
  pageNum?: number
  /** 每页显示记录数 */
  pageSize?: number
  /** 排序列 */
  orderByColumn?: string
  /** 排序的方向desc或者asc */
  isAsc?: string
  /** 分页参数合理化 */
  reasonable?: boolean
}

/** Entity基类 */
export interface BaseEntity {
  /** 搜索值 */
  searchValue?: string
  /** 创建者 */
  createBy?: string
  /** 创建时间 */
  createTime?: string
  /** 更新者 */
  updateBy?: string
  /** 更新时间 */
  updateTime?: string
  /** 备注 */
  remark?: string
  /** 请求参数 */
  params?: Record<string, any>
}

/** Treeselect树结构类型 */
export interface TreeSelect {
  /** 节点ID */
  id?: number
  /** 节点名称 */
  label?: string
  /** 节点禁用 */
  disabled: boolean
  /** 子节点 */
  children: TreeSelect[]
}

/** 显隐列信息 */
export interface TableShowColumns {
  // 显示名称
  label: string
  // 是否显示
  visible: boolean
}

/** 文件上传响应数据 */
export interface UploadFileResult extends AjaxResult {
  /** 文件名称（包含路径） */
  fileName: string
  /** 文件名称（不含路径） */
  newFileName: string
  /** 完整URL地址 */
  url: string
  /** 原始文件名称 */
  originalFilename: string
}

export interface AiApiConfig {
  id?: number
  configName?: string
  factoryId?: number
  apiKey?: string
  apiUrl?: string
  status?: string
  remark?: string
  createTime?: string
}

export interface AiApiConfigQueryParams {
  configName?: string
  factoryId?: number
  status?: string
  pageNum?: number
  pageSize?: number
}

export interface AiAssistant {
  id?: number
  assistantName?: string
  assistantCode?: string
  modelId?: number
  apiConfigId?: number
  promptTemplate?: string
  temperature?: number
  maxTokens?: number
  enabled?: string
  remark?: string
  createTime?: string
}

export interface AiAssistantQueryParams {
  assistantName?: string
  assistantCode?: string
  enabled?: string
  pageNum?: number
  pageSize?: number
}

/**
 * 聊天请求
 */
export interface AiChatRequest {
  assistantCode?: string
  message: string

  // 会话控制（非常关键）
  sessionId?: string

  // 是否流式
  stream?: boolean

  // 可扩展参数（预留）
  temperature?: number
  maxTokens?: number

  // 后端自动填充
  userId?: number
  userName?: string
  ipaddr?: string
}

/**
 * 聊天响应
 */
export interface AiResponse {
  sessionId?: string
  answer?: string

  // token统计（你后面一定会用到）
  promptTokens?: number
  completionTokens?: number
  totalTokens?: number
  cost?: number

  // 模型信息
  modelName?: string

  // 扩展字段
  finishReason?: string
}

export interface AiFactory {
  id?: number
  factoryName?: string
  factoryCode?: string

  // 可扩展字段（强烈建议你有）
  apiBaseUrl?: string
  apiType?: string   // openai / deepseek / qwen / custom

  status?: string
  remark?: string
  createTime?: string
}

export interface AiFactoryQueryParams {
  factoryName?: string
  factoryCode?: string
  status?: string
  pageNum?: number
  pageSize?: number
}

export interface AiModel {
  id?: number
  modelName?: string
  modelCode?: string

  // 关键字段
  factoryId?: number

  // 模型能力参数（强烈建议你有）
  maxTokens?: number
  contextLength?: number
  supportStream?: string

  // 计费/类型（后面很有用）
  modelType?: string   // chat / embedding / image
  priceInput?: number
  priceOutput?: number

  status?: string
  remark?: string
  createTime?: string
}

export interface AiModelQueryParams {
  modelName?: string
  modelCode?: string
  factoryId?: number
  status?: string
  pageNum?: number
  pageSize?: number
}