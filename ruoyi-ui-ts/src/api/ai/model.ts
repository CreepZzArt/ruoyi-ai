import request from '@/utils/request'
import type { AiModel, AjaxResult } from '@/types/api/ai/assistant'
import {TableDataInfo} from "@/types";
import {ModelQueryParams} from "@/types/api/ai/model";

/**
 * 获取所有模型（下拉框用）
 */
export function getAllModels(): Promise<AjaxResult<AiModel[]>> {
    return request({
        url: '/ai/model/list',
        method: 'get'
    })
}

/**
 * 根据厂商ID获取模型
 */
export function getModelsByFactory(factoryId: number): Promise<AjaxResult<AiModel[]>> {
    return request({
        url: `/ai/model/listByFactory/${factoryId}`,
        method: 'get'
    })
}

/**
 * 查询模型列表
 */
export function listModel(query: ModelQueryParams): Promise<TableDataInfo<AiModel[]>> {
    return request({
        url: '/ai/model/list',
        method: 'get',
        params: query
    })
}


/**
 * 查询模型详情
 */
export function getModel(id: number): Promise<AjaxResult<AiModel>> {
    return request({
        url: `/ai/model/${id}`,
        method: 'get'
    })
}

/**
 * 新增模型
 */
export function addModel(data: AiModel): Promise<AjaxResult> {
    return request({
        url: '/ai/model',
        method: 'post',
        data: data
    })
}

/**
 * 修改模型
 */
export function updateModel(data: AiModel): Promise<AjaxResult> {
    return request({
        url: '/ai/model',
        method: 'put',
        data: data
    })
}

/**
 * 删除模型
 */
export function delModel(ids: number | number[]): Promise<AjaxResult> {
    return request({
        url: `/ai/model/${ids}`,
        method: 'delete'
    })
}

/**
 * 导出模型
 */
export function exportModel(query: ModelQueryParams) {
    return request({
        url: '/ai/model/export',
        method: 'post',
        params: query,
        responseType: 'blob'
    })
}