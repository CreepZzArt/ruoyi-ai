import type { AssistantMessage } from '../types'

export function createMessage(
    role: 'user' | 'assistant',
    content = '',
    options: Partial<AssistantMessage> = {}
): AssistantMessage {
    return {
        id: `${role}-${Date.now()}-${Math.random().toString(36).slice(2, 8)}`,
        role,
        content,
        time: options.time ?? new Date().toISOString(),
        tokens: options.tokens,
        cost: options.cost,
        isTyping: options.isTyping ?? false,
        requestId: options.requestId,
        responseTime: options.responseTime
    }
}

export function formatTime(timeStr?: string) {
    if (!timeStr) return ''
    const date = new Date(timeStr)
    if (Number.isNaN(date.getTime())) return ''

    const now = new Date()
    const isToday = date.toDateString() === now.toDateString()

    return isToday
        ? date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
        : date.toLocaleString('zh-CN', {
            month: '2-digit',
            day: '2-digit',
            hour: '2-digit',
            minute: '2-digit'
        })
}

export function countUserMessages(messages: AssistantMessage[]) {
    return messages.filter((m) => m.role === 'user').length
}