import request from '@/utils/request'
import type { AiFactory, AjaxResult, TableDataInfo } from '@/types'
import {FactoryQueryParams} from "@/types/api/ai/factory";

/**
 * 查询厂商列表
 */
export function listFactory(params: any): Promise<TableDataInfo<AiFactory[]>> {
    return request({
        url: '/ai/factory/list',
        method: 'get',
        params
    })
}

/**
 * 查询所有厂商（用于下拉框）
 */
export function getAllFactory(): Promise<TableDataInfo<AiFactory[]>> {
    return request({
        url: '/ai/factory/list',
        method: 'get'
    })
}


/**
 * 查询厂商详情
 */
export function getFactory(id: number): Promise<AjaxResult<AiFactory>> {
    return request({
        url: `/ai/factory/${id}`,
        method: 'get'
    })
}

/**
 * 新增厂商
 */
export function addFactory(data: AiFactory): Promise<AjaxResult> {
    return request({
        url: '/ai/factory',
        method: 'post',
        data: data
    })
}

/**
 * 修改厂商
 */
export function updateFactory(data: AiFactory): Promise<AjaxResult> {
    return request({
        url: '/ai/factory',
        method: 'put',
        data: data
    })
}

/**
 * 删除厂商
 * @param ids 逗号分隔的ID字符串，如 "1" 或 "1,2,3"
 */
export function delFactory(ids: string): Promise<AjaxResult> {
    return request({
        url: `/ai/factory/${ids}`,
        method: 'delete'
    })
}

/**
 * 导出厂商
 */
export function exportFactory(query: FactoryQueryParams) {
    return request({
        url: '/ai/factory/export',
        method: 'post',
        params: query,
        responseType: 'blob'
    })
}
