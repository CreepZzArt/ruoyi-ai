/**
 * AI对话类型定义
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
/** 对话请求 */
export interface AiChatRequest {
    /** 会话ID */
    sessionId?: string
    /** 助手编码 */
    assistantCode: string
    /** 消息内容 */
    message: string
    /** 用户ID */
    userId?: number
    /** 用户名 */
    userName?: string
    /** IP地址 */
    ipaddr?: string
    /** 是否流式 */
    stream?: boolean
}

/** 对话响应 */
export interface AiResponse {
    /** 回答内容 */
    content: string
    /** 输入token数 */
    promptTokens?: number
    /** 输出token数 */
    completionTokens?: number
    /** 总token数 */
    totalTokens?: number
    /** 费用 */
    cost?: number
    /** 请求ID */
    requestId?: string
    /** 响应时间 */
    responseTime?: number
}

/** 消息实体 */
export interface Message {
    /** 角色（user/assistant） */
    role: string
    /** 内容 */
    content: string
    /** 时间 */
    time?: string
    /** token数 */
    tokens?: number
    /** 费用 */
    cost?: number
}