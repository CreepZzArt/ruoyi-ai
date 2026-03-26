import request from '@/utils/request'
import type { AiApiConfig, ApiConfigQueryParams } from '@/types/api/ai/apiconfig'
import type { AjaxResult, TableDataInfo } from '@/types'

/**
 * 查询API配置列表
 */
export function listApiConfig(query: ApiConfigQueryParams): Promise<TableDataInfo<AiApiConfig[]>> {
    return request({
        url: '/ai/apiconfig/list',
        method: 'get',
        params: query
    })
}

/**
 * 根据厂商ID查询可用的API配置（用于下拉框）
 */
export function getAvailableApiConfig(factoryId: number): Promise<AjaxResult<AiApiConfig[]>> {
    return request({
        url: `/ai/apiconfig/available/${factoryId}`,
        method: 'get'
    })
}

/**
 * 查询API配置详情
 */
export function getApiConfig(id: number): Promise<AjaxResult<AiApiConfig>> {
    return request({
        url: `/ai/apiconfig/${id}`,
        method: 'get'
    })
}

/**
 * 新增API配置
 */
export function addApiConfig(data: AiApiConfig): Promise<AjaxResult> {
    return request({
        url: '/ai/apiconfig',
        method: 'post',
        data: data
    })
}

/**
 * 修改API配置
 */
export function updateApiConfig(data: AiApiConfig): Promise<AjaxResult> {
    return request({
        url: '/ai/apiconfig',
        method: 'put',
        data: data
    })
}

/**
 * 删除API配置
 */
export function delApiConfig(ids: number | number[]): Promise<AjaxResult> {
    return request({
        url: `/ai/apiconfig/${ids}`,
        method: 'delete'
    })
}

/**
 * 导出API配置
 */
export function exportApiConfig(query: ApiConfigQueryParams) {
    return request({
        url: '/ai/apiconfig/export',
        method: 'post',
        params: query,
        responseType: 'blob'
    })
}

/**
 * 获取所有API配置（下拉框用）
 */
export function getAllApiConfigs(): Promise<AjaxResult<AiApiConfig[]>> {
    return request({
        url: '/ai/apiconfig/list',
        method: 'get'
    })
}