import request from '@/utils/request'
import type { AiChatRequest, AiResponse, AjaxResult, TableDataInfo } from '@/types/api/ai/chat'
import { getToken } from "@/utils/auth"
/**
 * 发送普通对话
 */
export function sendChat(data: AiChatRequest): Promise<AjaxResult<AiResponse>> {
    return request({
        url: '/ai/chat/send',
        method: 'post',
        data: data
    })
}

/**
 * 发送流式对话（返回fetch响应，用于逐字读取）
 */
export function sendStreamChat(data: AiChatRequest): Promise<Response> {
    return fetch('/dev-api/ai/chat/stream', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': 'Bearer ' + getToken()
        },
        body: JSON.stringify(data)
    })
}

/**
 * 获取会话列表
 */
export function getSessionList(params?: { pageNum?: number; pageSize?: number }): Promise<AjaxResult<any[]>> {
    return request({
        url: '/ai/chat/message/sessions',
        method: 'get',
        params: params
    })
}

/**
 * 获取会话历史消息
 */
export function getSessionHistory(sessionId: string): Promise<AjaxResult<any[]>> {
    return request({
        url: `/ai/chat/message/history/${sessionId}`,
        method: 'get'
    })
}

/**
 * 获取会话详情（包含统计信息）
 */
export function getSessionDetail(sessionId: string): Promise<AjaxResult<any>> {
    return request({
        url: `/ai/chat/message/session/${sessionId}`,
        method: 'get'
    })
}

/**
 * 删除会话
 */
export function deleteSession(sessionId: string): Promise<AjaxResult> {
    return request({
        url: `/ai/chat/message/session/${sessionId}`,
        method: 'delete'
    })
}
