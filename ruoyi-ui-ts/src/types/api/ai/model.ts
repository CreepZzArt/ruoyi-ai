/**
 * AI模型管理类型定义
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
/** 模型实体 */
export interface AiModel {
    /** 模型ID */
    id?: number
    /** 模型显示名称 */
    modelName: string
    /** 模型调用代码 */
    modelCode: string
    /** 所属厂商ID */
    factoryId: number
    /** 厂商名称（关联查询返回） */
    factoryName?: string
    /** 模型类型（1=文本 2=图像 3=语音） */
    modelType: string
    /** 输入价格（每千token） */
    inputPrice: number
    /** 输出价格（每千token） */
    outputPrice: number
    /** 最大上下文长度 */
    maxContext: number
    /** 状态（0正常 1停用） */
    status: string
    /** 备注 */
    remark?: string
    /** 创建时间 */
    createTime?: string
    /** 更新时间 */
    updateTime?: string
    /** 创建者 */
    createBy?: string
    /** 更新者 */
    updateBy?: string
}

/** 模型查询参数 */
export interface ModelQueryParams {
    /** 模型名称 */
    modelName?: string
    /** 模型编码 */
    modelCode?: string
    /** 厂商ID */
    factoryId?: number
    /** 模型类型 */
    modelType?: string
    /** 状态 */
    status?: string
    /** 页码 */
    pageNum?: number
    /** 每页条数 */
    pageSize?: number
}

/** 厂商实体（用于下拉框） */
export interface AiFactory {
    id: number
    factoryName: string
    factoryCode: string
}