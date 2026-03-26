import request from '@/utils/request'
import type { AiChatMessage, AiChatSession, StatsQueryParams, AjaxResult, TableDataInfo } from '@/types/api/ai/chatmessage'

/**
 * 获取会话历史
 */
export function getChatHistory(sessionId: string): Promise<AjaxResult<AiChatMessage[]>> {
    return request({
        url: `/ai/chat/message/history/${sessionId}`,
        method: 'get'
    })
}

/**
 * 获取用户会话列表
 */
export function getUserSessions(): Promise<AjaxResult<AiChatSession[]>> {
    return request({
        url: '/ai/chat/message/sessions',
        method: 'get'
    })
}

/**
 * 获取会话详情（包含消息）
 */
export function getSessionDetail(sessionId: string): Promise<AjaxResult<AiChatSession>> {
    return request({
        url: `/ai/chat/message/session/${sessionId}`,
        method: 'get'
    })
}

/**
 * 统计Token使用量
 */
export function getTokenStats(params: StatsQueryParams): Promise<AjaxResult<any[]>> {
    return request({
        url: '/ai/chat/message/stats/tokens',
        method: 'get',
        params
    })
}

/**
 * 统计总费用
 */
export function getTotalCost(params: StatsQueryParams): Promise<AjaxResult<{ totalCost: number }>> {
    return request({
        url: '/ai/chat/message/stats/cost',
        method: 'get',
        params
    })
}

/**
 * 获取所有分表
 */
export function listTables(): Promise<AjaxResult<string[]>> {
    return request({
        url: '/ai/chat/message/tables',
        method: 'get'
    })
}

/**
 * 创建下个月分表
 */
export function createNextTable(): Promise<AjaxResult> {
    return request({
        url: '/ai/chat/message/create-next-table',
        method: 'post'
    })
}