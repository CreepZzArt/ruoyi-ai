import { computed, ref } from 'vue'
import { getSessionHistory } from '@/api/ai/chat'
import type { AssistantMessage, SessionHistoryItem } from '../types'
import { countUserMessages, createMessage } from '../utils/message'

interface UseAssistantSessionOptions {
    assistantCode: string
    maxMessagesPerSession: number
    persistSessionId: boolean
    assistantDisplayName: () => string
    getWelcomeMsg: () => string | undefined
}

export function useAssistantSession(options: UseAssistantSessionOptions) {
    const currentSessionId = ref('')
    const messages = ref<AssistantMessage[]>([])
    const remainingMessages = ref(options.maxMessagesPerSession)

    const storageKeys = computed(() => ({
        sessionId: `ai_assistant_session_${options.assistantCode}`,
        messageCount: `ai_assistant_message_count_${options.assistantCode}`
    }))

    function generateSessionId() {
        return `session-${Date.now()}-${Math.random().toString(36).slice(2, 11)}`
    }

    function getStoredSessionId() {
        if (!options.persistSessionId) return null
        return localStorage.getItem(storageKeys.value.sessionId)
    }

    function saveSessionId(sessionId: string) {
        if (!options.persistSessionId) return
        localStorage.setItem(storageKeys.value.sessionId, sessionId)
    }

    function clearSessionId() {
        if (!options.persistSessionId) return
        localStorage.removeItem(storageKeys.value.sessionId)
    }

    function getStoredMessageCount() {
        if (!options.persistSessionId) return 0
        return parseInt(localStorage.getItem(storageKeys.value.messageCount) || '0', 10)
    }

    function saveMessageCount(count: number) {
        if (!options.persistSessionId) return
        localStorage.setItem(storageKeys.value.messageCount, String(count))
    }

    function clearStoredMessageCount() {
        if (!options.persistSessionId) return
        localStorage.removeItem(storageKeys.value.messageCount)
    }

    function updateRemainingMessages() {
        const used = countUserMessages(messages.value)
        remainingMessages.value = Math.max(0, options.maxMessagesPerSession - used)
        saveMessageCount(used)
    }

    function createWelcomeMessage() {
        const welcome =
            options.getWelcomeMsg() || `你好！我是${options.assistantDisplayName()}，有什么可以帮你的吗？`

        messages.value = [createMessage('assistant', welcome)]
        updateRemainingMessages()
    }

    function createNewSession() {
        currentSessionId.value = generateSessionId()
        saveSessionId(currentSessionId.value)
        clearStoredMessageCount()
        createWelcomeMessage()
    }

    function clearSession() {
        clearSessionId()
        clearStoredMessageCount()
        createNewSession()
    }

    async function initSession() {
        const storedSessionId = getStoredSessionId()
        const storedMessageCount = getStoredMessageCount()

        if (storedSessionId && storedMessageCount < options.maxMessagesPerSession) {
            currentSessionId.value = storedSessionId

            try {
                const res = await getSessionHistory(storedSessionId)
                if (res.code === 200 && Array.isArray(res.data)) {
                    const formattedMessages: AssistantMessage[] = []
                    ;(res.data as SessionHistoryItem[]).forEach((item) => {
                        if (item.question) formattedMessages.push(createMessage('user', item.question))
                        if (item.answer) formattedMessages.push(createMessage('assistant', item.answer))
                    })

                    if (formattedMessages.length > 0) {
                        messages.value = formattedMessages
                        updateRemainingMessages()
                        return
                    }
                }
            } catch (error) {
                console.error('加载历史消息失败:', error)
            }
        }

        createNewSession()
    }

    return {
        currentSessionId,
        messages,
        remainingMessages,
        updateRemainingMessages,
        initSession,
        clearSession,
        createNewSession
    }
}