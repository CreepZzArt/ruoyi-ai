import request from '@/utils/request'
import type { AiAssistant, AssistantQueryParams, AjaxResult, TableDataInfo } from '@/types/api/ai/assistant'

/**
 * 查询助手列表
 */
export function listAssistant(query: AssistantQueryParams): Promise<TableDataInfo<AiAssistant[]>> {
    return request({
        url: '/ai/assistant/list',
        method: 'get',
        params: query
    })
}

/**
 * 查询所有启用的助手（用于下拉框）
 */
export function getEnabledAssistants(): Promise<AjaxResult<AiAssistant[]>> {
    return request({
        url: '/ai/assistant/enabled',
        method: 'get'
    })
}

/**
 * 查询助手详情
 */
export function getAssistant(id: number): Promise<AjaxResult<AiAssistant>> {
    return request({
        url: `/ai/assistant/${id}`,
        method: 'get'
    })
}

/**
 * 根据编码查询助手
 */
export function getAssistantByCode(code: string): Promise<AjaxResult<AiAssistant>> {
    return request({
        url: `/ai/assistant/code/${code}`,
        method: 'get'
    })
}

/**
 * 新增助手
 */
export function addAssistant(data: AiAssistant): Promise<AjaxResult> {
    return request({
        url: '/ai/assistant',
        method: 'post',
        data: data
    })
}

/**
 * 修改助手
 */
export function updateAssistant(data: AiAssistant): Promise<AjaxResult> {
    return request({
        url: '/ai/assistant',
        method: 'put',
        data: data
    })
}

/**
 * 修改助手状态
 */
export function updateAssistantStatus(id: number, enabled: string): Promise<AjaxResult> {
    return request({
        url: '/ai/assistant/status',
        method: 'put',
        data: { id, enabled }
    })
}

/**
 * 删除助手
 */
export function delAssistant(ids: number | number[]): Promise<AjaxResult> {
    return request({
        url: `/ai/assistant/${ids}`,
        method: 'delete'
    })
}

/**
 * 导出助手
 */
export function exportAssistant(query: AssistantQueryParams) {
    return request({
        url: '/ai/assistant/export',
        method: 'post',
        params: query,
        responseType: 'blob'
    })
}