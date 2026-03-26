/**
 * 厂商管理类型定义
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
export interface AiFactory {
    /** 厂商ID */
    id?: number
    /** 厂商名称 */
    factoryName: string
    /** 厂商编码（唯一） */
    factoryCode: string
    /** 状态（0正常 1停用） */
    status: string
    /** 显示顺序 */
    orderNum: number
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

/** 厂商查询参数 */
export interface FactoryQueryParams {
    /** 厂商名称 */
    factoryName?: string
    /** 厂商编码 */
    factoryCode?: string
    /** 状态 */
    status?: string
    /** 页码 */
    pageNum?: number
    /** 每页条数 */
    pageSize?: number
}
