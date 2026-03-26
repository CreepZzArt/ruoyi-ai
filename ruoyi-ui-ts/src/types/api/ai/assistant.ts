/**
 * AI助手管理类型定义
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
/** 助手实体 */
export interface AiAssistant {
    /** 助手ID */
    id?: number
    /** 助手名称 */
    assistantName: string
    /** 助手编码（唯一） */
    assistantCode: string
    /** 是否启用（0启用 1停用） */
    enabled: string
    /** 系统提示词 */
    promptTemplate?: string
    /** 使用的模型ID */
    modelId: number
    /** 模型名称（关联查询返回） */
    modelName?: string
    /** 使用的API配置ID */
    apiConfigId: number
    /** API配置名称（关联查询返回） */
    configName?: string
    /** 最大输出token数 */
    maxTokens: number
    /** 温度参数 */
    temperature: number
    /** 欢迎语 */
    welcomeMsg?: string
    /** 创建时间 */
    createTime?: string
    /** 更新时间 */
    updateTime?: string
    /** 创建者 */
    createBy?: string
    /** 更新者 */
    updateBy?: string
}

/** 助手查询参数 */
export interface AssistantQueryParams {
    /** 助手名称 */
    assistantName?: string
    /** 助手编码 */
    assistantCode?: string
    /** 状态 */
    enabled?: string
    /** 模型ID */
    modelId?: number
    /** 页码 */
    pageNum?: number
    /** 每页条数 */
    pageSize?: number
}

/** 模型实体（用于下拉框） */
export interface AiModel {
    id: number
    modelName: string
    modelCode: string
    factoryId: number
}

/** API配置实体（用于下拉框） */
export interface AiApiConfig {
    id: number
    configName: string
    factoryId: number
}