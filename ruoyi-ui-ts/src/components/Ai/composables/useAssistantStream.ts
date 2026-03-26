import { ref, nextTick, type Ref } from 'vue'
import { sendStreamChat } from '@/api/ai/chat'
import type { AiChatRequest } from '@/types/api/ai/chat'
import type { AssistantMessage } from '../types'
import { createMessage } from '../utils/message'

interface UseAssistantStreamOptions {
    assistantCode: string
    currentSessionId: Ref<string>
    messages: Ref<AssistantMessage[]>
    onMessageSent?: (message: string) => void
    onMessageReceived?: (response: string) => void
    onAfterMessage?: () => void
    scrollToBottom?: (behavior?: ScrollBehavior) => Promise<void> | void
}

export function useAssistantStream(options: UseAssistantStreamOptions) {
    const isStreaming = ref(false)
    const inputMessage = ref('')
    let abortController: AbortController | null = null
    let scrollTimeout: number | null = null

    async function scrollSafe(behavior: ScrollBehavior = 'smooth') {
        await nextTick()
        await options.scrollToBottom?.(behavior)
    }

    function throttledScrollToBottom() {
        if (scrollTimeout) return
        scrollTimeout = window.setTimeout(() => {
            options.scrollToBottom?.('auto')
            scrollTimeout = null
        }, 80)
    }

    function stopCurrentStream() {
        abortController?.abort()
    }

    async function sendMessage() {
        const message = inputMessage.value.trim()
        if (!message || isStreaming.value) return

        options.messages.value.push(createMessage('user', message))
        inputMessage.value = ''
        options.onMessageSent?.(message)

        options.messages.value.push(
            createMessage('assistant', '', { isTyping: true })
        )

        const assistantMessage =
            options.messages.value[options.messages.value.length - 1]

        isStreaming.value = true
        abortController = new AbortController()
        const timeoutId = window.setTimeout(() => abortController?.abort(), 60000)

        await scrollSafe('smooth')

        try {
            const requestData: AiChatRequest = {
                sessionId: options.currentSessionId.value,
                assistantCode: options.assistantCode,
                message,
                stream: true
            }

            const response = await sendStreamChat(requestData)
            if (!response.ok) throw new Error(`HTTP ${response.status}`)

            const reader = response.body?.getReader()
            if (!reader) throw new Error('无法获取响应流')

            const decoder = new TextDecoder('utf-8')
            let buffer = ''
            let totalTokens = 0
            let totalCost = 0
            let gotAnyChunk = false

            while (true) {
                const { done, value } = await reader.read()
                if (done) break
                if (!value) continue

                gotAnyChunk = true
                buffer += decoder.decode(value, { stream: true })
                const lines = buffer.split('\n')
                buffer = lines.pop() || ''

                for (const line of lines) {
                    const trimmedLine = line.trim()
                    if (!trimmedLine || !trimmedLine.startsWith('data:')) continue

                    const dataStr = trimmedLine.slice(5).trim()
                    if (dataStr === '[DONE]') continue

                    try {
                        const payload = JSON.parse(dataStr)
                        const token = payload.content || payload.delta || ''

                        if (token) {
                            assistantMessage.content += token
                            throttledScrollToBottom()
                        }

                        totalTokens += payload.completionTokens || 0
                        totalCost += payload.cost || 0

                        assistantMessage.tokens = totalTokens || undefined
                        assistantMessage.cost = totalCost || undefined
                        assistantMessage.requestId = payload.requestId || assistantMessage.requestId
                        assistantMessage.responseTime = payload.responseTime || assistantMessage.responseTime
                    } catch (err) {
                        console.warn('SSE 片段解析失败:', err)
                    }
                }
            }

            assistantMessage.isTyping = false

            if (!assistantMessage.content.trim()) {
                assistantMessage.content = gotAnyChunk ? '抱歉，响应内容为空。' : '抱歉，没有返回有效内容。'
            }

            options.onAfterMessage?.()
            options.onMessageReceived?.(assistantMessage.content)
            await scrollSafe('smooth')
        } catch (error: any) {
            assistantMessage.isTyping = false
            assistantMessage.content = `❌ 错误：${error?.message || '网络异常，请重试'}`
            console.error('Stream error:', error)
        } finally {
            window.clearTimeout(timeoutId)
            abortController = null
            isStreaming.value = false

            if (scrollTimeout) {
                window.clearTimeout(scrollTimeout)
                scrollTimeout = null
            }
        }
    }

    return {
        isStreaming,
        inputMessage,
        sendMessage,
        stopCurrentStream
    }
}