/**
 * AI对话消息类型定义
 */
/** 通用返回结果 */
export interface AjaxResult<T = any> {
    code: number
    msg: string
    data?: T
}

/** 表格数据返回结果 */
export interface TableDataInfo<T> {
    code: number
    msg: string
    total: number
    rows: T
}
/** 对话消息实体 */
export interface AiChatMessage {
    /** 消息ID */
    id?: number
    /** 会话ID */
    sessionId: string
    /** 助手ID */
    assistantId?: number
    /** 助手名称 */
    assistantName?: string
    /** 用户ID */
    userId?: number
    /** 用户名 */
    userName?: string
    /** 模型ID */
    modelId?: number
    /** 模型名称 */
    modelName?: string
    /** API配置ID */
    apiConfigId?: number
    /** 用户提问 */
    question?: string
    /** AI回答 */
    answer?: string
    /** 提示token数 */
    promptTokens?: number
    /** 补全token数 */
    completionTokens?: number
    /** 总token数 */
    totalTokens?: number
    /** 费用 */
    cost?: number
    /** 消息时间 */
    messageTime?: string
    /** IP地址 */
    ipaddr?: string
    /** 状态 */
    status?: string
    /** 错误信息 */
    errorMsg?: string
    /** 创建时间 */
    createTime?: string
}

/** 会话实体 */
export interface AiChatSession {
    /** 会话ID */
    sessionId: string
    /** 助手ID */
    assistantId?: number
    /** 助手名称 */
    assistantName?: string
    /** 用户ID */
    userId?: number
    /** 用户名 */
    userName?: string
    /** 开始时间 */
    startTime?: string
    /** 最后消息时间 */
    lastTime?: string
    /** 消息数量 */
    messageCount?: number
    /** 最后一条消息预览 */
    lastMessage?: string
    /** 总token数 */
    totalTokens?: number
    /** 总费用 */
    totalCost?: number
}

/** 统计查询参数 */
export interface StatsQueryParams {
    /** 表名 */
    tableName?: string
    /** 开始时间 */
    startTime?: string
    /** 结束时间 */
    endTime?: string
    /** 助手ID */
    assistantId?: number
}