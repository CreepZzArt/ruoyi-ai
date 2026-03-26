/**
 * AI API配置管理类型定义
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

/** API配置实体 */
export interface AiApiConfig {
    /** 配置ID */
    id?: number
    /** 配置名称 */
    configName: string
    /** 所属厂商ID */
    factoryId: number
    /** 厂商名称 */
    factoryName?: string
    /** API密钥 */
    apiKey: string
    /** API地址 */
    baseUrl?: string
    /** 每分钟请求限制 */
    rateLimit: number
    /** 轮询权重 */
    weight: number
    /** 状态 */
    status: string
    /** 备注 */
    remark?: string
    /** 创建时间 */
    createTime?: string
    /** 更新时间 */
    updateTime?: string
}

/** API配置查询参数 */
export interface ApiConfigQueryParams {
    /** 配置名称 */
    configName?: string
    /** 厂商ID */
    factoryId?: number
    /** 状态 */
    status?: string
    /** 页码 */
    pageNum?: number
    /** 每页条数 */
    pageSize?: number
}