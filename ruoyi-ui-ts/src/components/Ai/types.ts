import type { AiAssistant } from '@/types/api/ai/assistant'
import type { Message as BaseMessage } from '@/types/api/ai/chat'

export interface AssistantMessage extends BaseMessage {
    id?: string
    isTyping?: boolean
    requestId?: string
    responseTime?: number
}

export interface AssistantProps {
    assistantCode: string
    assistantName?: string
    draggable?: boolean
    initialPosition?: { x: number; y: number }
    maxMessagesPerSession?: number
    persistSessionId?: boolean
    assistantAvatar?: string
}

export interface AssistantStatusChangePayload {
    enabled: boolean
    config: AiAssistant | null
}

export interface StreamResult {
    content: string
    tokens?: number
    cost?: number
    requestId?: string
    responseTime?: number
}

export interface SessionHistoryItem {
    question?: string
    answer?: string
    createTime?: string
}

export interface DragPosition {
    x: number
    y: number
}

export interface DialogPosition {
    x: number | null
    y: number | null
}