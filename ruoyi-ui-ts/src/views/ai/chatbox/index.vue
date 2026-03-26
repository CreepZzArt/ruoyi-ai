<template>
  <div class="container">
    <div class="header">
      <h1>✨ AI 流式对话 · 真正逐字打印</h1>
      <div class="session-info" v-if="currentSessionId">
        <span>会话ID: {{ currentSessionId }}</span>
        <button class="new-session-btn" @click="createNewSession">新会话</button>
      </div>
    </div>

    <div class="chat-area" ref="chatAreaRef">
      <div v-if="loadingAssistant" class="loading-assistant">
        <div class="loading-spinner"></div>
        <span>正在加载助手配置...</span>
      </div>
      <div v-for="(msg, idx) in messages" :key="idx" :class="['message', msg.role]">
        <div class="message-content" :class="{ 'typing-cursor': msg.isTyping }">
          {{ msg.content }}
        </div>
        <div class="message-meta" v-if="msg.tokens || msg.cost">
          <span v-if="msg.tokens">🔢 {{ msg.tokens }} tokens</span>
          <span v-if="msg.cost">💰 ¥{{ msg.cost?.toFixed(6) }}</span>
          <span v-if="msg.time">⏰ {{ formatTime(msg.time) }}</span>
        </div>
      </div>
    </div>

    <div class="input-area">
      <input
          v-model="inputMessage"
          type="text"
          :placeholder="assistantName ? `向 ${assistantName} 提问...` : '输入消息，享受真正的逐字打印效果...'"
          autocomplete="off"
          :disabled="isStreaming || loadingAssistant"
          @keypress="handleKeyPress"
      />
      <button :disabled="isStreaming || !inputMessage.trim() || loadingAssistant" @click="sendMessage">
        发送
      </button>
      <button class="clear-btn" :disabled="isStreaming || loadingAssistant" @click="clearChat">
        清空
      </button>
    </div>
    <div class="status" :class="{ 'status-error': statusError }">
      {{ statusText }}
    </div>
  </div>
</template>

<script setup lang="ts">
import { sendStreamChat, getSessionHistory } from '@/api/ai/chat'
import { getAssistantByCode } from '@/api/ai/assistant'
import type { AiChatRequest } from '@/types/api/ai/chat'

// ==================== 类型定义 ====================
interface Message {
  role: 'user' | 'assistant'
  content: string
  isTyping?: boolean
  tokens?: number
  cost?: number
  time?: string
}

// 后端返回的历史记录项
interface HistoryItem {
  id: number
  sessionId: string
  question: string
  answer: string
  promptTokens: number
  completionTokens: number
  totalTokens: number
  cost: number
  createTime: string
  userName: string
  userId: number
  assistantName: string
  modelName: string
  status: string
  [key: string]: any
}

// 助手配置
interface AiAssistant {
  id: number
  assistantCode: string
  assistantName: string
  welcomeMsg: string
  modelId: number
  apiConfigId: number
  temperature: number
  maxTokens: number
  promptTemplate: string | null
  enabled: string
  remark: string | null
  createTime: string
  updateTime: string
  model: {
    id: number
    modelCode: string
    modelName: string
    inputPrice: number
    outputPrice: number
    maxContext: number
  }
  factory: {
    id: number
    factoryCode: string
    factoryName: string
  }
  apiConfig: {
    id: number
    configName: string
    baseUrl: string | null
    apiKey: string
  }
}

// ==================== 响应式状态 ====================
const messages = ref<Message[]>([])
const inputMessage = ref('')
const isStreaming = ref(false)
const loadingAssistant = ref(true)
const statusText = ref('🔄 正在加载助手配置...')
const statusError = ref(false)
const currentSessionId = ref<string>('')
const assistantConfig = ref<AiAssistant | null>(null)
const assistantCode = ref('test01') // 可以从路由参数或配置中获取

// DOM 引用
const chatAreaRef = ref<HTMLElement>()
// 用于直接操作 DOM 实现逐字打印
let currentAssistantDOMElement: HTMLElement | null = null
let currentAssistantMessageRef: Message | null = null

// 流式控制
let abortController: AbortController | null = null
let accumulatedText = ''
let accumulatedTokens = 0
let accumulatedCost = 0

// ==================== 辅助函数 ====================
/** 格式化时间 */
function formatTime(timeStr: string): string {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  const now = new Date()
  const diff = now.getTime() - date.getTime()

  if (diff < 24 * 60 * 60 * 1000 && date.getDate() === now.getDate()) {
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  }
  return date.toLocaleString('zh-CN', { month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
}

/** 更新底部状态栏 */
function updateStatus(text: string, isError = false) {
  statusText.value = isError ? `⚠️ ${text}` : `✅ ${text}`
  statusError.value = isError
}

/** 滚动聊天区域到底部 */
async function scrollToBottom() {
  await nextTick()
  if (chatAreaRef.value) {
    chatAreaRef.value.scrollTo({
      top: chatAreaRef.value.scrollHeight,
      behavior: 'smooth'
    })
  }
}

/** 生成新的会话ID */
function generateSessionId(): string {
  return `session-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`
}

/** 创建新会话 */
function createNewSession() {
  if (isStreaming.value) {
    updateStatus('正在生成回答，请稍后', true)
    return
  }

  currentSessionId.value = generateSessionId()
  messages.value = [
    {
      role: 'assistant',
      content: assistantConfig.value?.welcomeMsg || '✨ 新会话已创建！开始聊天吧～',
      isTyping: false
    }
  ]
  updateStatus('新会话已创建')
}

/** 加载会话历史 */
async function loadSessionHistory(sessionId: string) {
  try {
    const res = await getSessionHistory(sessionId)
    if (res.code === 200 && res.data && Array.isArray(res.data)) {
      const historyItems = res.data as HistoryItem[]
      const formattedMessages: Message[] = []

      for (const item of historyItems) {
        if (item.question) {
          formattedMessages.push({
            role: 'user',
            content: item.question,
            tokens: item.promptTokens,
            cost: item.cost,
            time: item.createTime
          })
        }

        if (item.answer) {
          formattedMessages.push({
            role: 'assistant',
            content: item.answer,
            tokens: item.completionTokens,
            cost: item.cost,
            time: item.createTime,
            isTyping: false
          })
        }
      }

      if (formattedMessages.length > 0) {
        messages.value = formattedMessages
        await scrollToBottom()
        updateStatus(`已加载会话历史，共 ${formattedMessages.length} 条消息`)
        return true
      }
    }
  } catch (error) {
    console.error('加载会话历史失败:', error)
  }
  return false
}

/** 加载助手配置 */
async function loadAssistantConfig() {
  loadingAssistant.value = true
  updateStatus('正在加载助手配置...')

  try {
    const res = await getAssistantByCode(assistantCode.value)
    if (res.code === 200 && res.data) {
      assistantConfig.value = res.data
      updateStatus(`已加载助手: ${assistantConfig.value.assistantName}`)

      // 设置欢迎消息
      const welcomeMsg = assistantConfig.value.welcomeMsg || `你好！我是${assistantConfig.value.assistantName}，有什么可以帮你的吗？`
      messages.value = [{ role: 'assistant', content: welcomeMsg, isTyping: false }]

      return true
    } else {
      throw new Error(res.msg || '加载助手配置失败')
    }
  } catch (error: any) {
    console.error('加载助手配置失败:', error)
    updateStatus(`加载助手配置失败: ${error.message}`, true)
    // 使用默认欢迎消息
    messages.value = [{ role: 'assistant', content: '👋 你好！我是智能助手，支持真正的流式逐字输出～', isTyping: false }]
    return false
  } finally {
    loadingAssistant.value = false
  }
}

/** 添加新消息 */
function addMessage(role: 'user' | 'assistant', content: string, options?: { tokens?: number; cost?: number; time?: string }): { message: Message; element: HTMLElement | null } {
  const newMsg: Message = {
    role,
    content,
    isTyping: role === 'assistant',
    tokens: options?.tokens,
    cost: options?.cost,
    time: options?.time
  }
  messages.value.push(newMsg)

  setTimeout(() => {
    scrollToBottom()
  }, 50)

  return { message: newMsg, element: null }
}

/** 获取最后一个消息的 DOM 元素 */
async function getLastMessageElement(): Promise<HTMLElement | null> {
  await nextTick()
  const chatArea = chatAreaRef.value
  if (!chatArea) return null
  const messageDivs = chatArea.querySelectorAll('.message')
  const lastMessage = messageDivs[messageDivs.length - 1]
  if (!lastMessage) return null
  return lastMessage.querySelector('.message-content') as HTMLElement
}

/** 直接更新 DOM 实现逐字打印 */
function updateDOMContentImmediately(fullText: string) {
  if (!currentAssistantDOMElement) return

  currentAssistantDOMElement.textContent = fullText
  currentAssistantDOMElement.classList.add('typing-cursor')

  if (chatAreaRef.value) {
    chatAreaRef.value.scrollTop = chatAreaRef.value.scrollHeight
  }
}

/** 结束流式输出 */
function finalizeStreamingMessage(tokens?: number, cost?: number) {
  if (currentAssistantDOMElement) {
    currentAssistantDOMElement.classList.remove('typing-cursor')
  }
  if (currentAssistantMessageRef) {
    currentAssistantMessageRef.isTyping = false
    currentAssistantMessageRef.content = accumulatedText
    if (tokens !== undefined) currentAssistantMessageRef.tokens = tokens
    if (cost !== undefined) currentAssistantMessageRef.cost = cost
    currentAssistantMessageRef.time = new Date().toISOString()
  }
  currentAssistantDOMElement = null
  currentAssistantMessageRef = null
}

/** 清空对话 */
function clearChat() {
  if (isStreaming.value) {
    updateStatus('正在生成回答，请稍后', true)
    return
  }

  if (abortController) {
    abortController.abort()
    abortController = null
  }

  const welcomeMsg = assistantConfig.value?.welcomeMsg || '✨ 对话已清空！继续聊天吧～'
  messages.value = [{ role: 'assistant', content: welcomeMsg, isTyping: false }]
  currentAssistantDOMElement = null
  currentAssistantMessageRef = null
  accumulatedText = ''
  accumulatedTokens = 0
  accumulatedCost = 0
  updateStatus('对话已清空')
}

// ==================== 核心流式请求 ====================
async function sendMessage() {
  const message = inputMessage.value.trim()
  if (!message) {
    updateStatus('请输入消息内容', true)
    return
  }
  if (isStreaming.value) {
    updateStatus('AI 正在输出中，请稍后再发送', true)
    return
  }
  if (!assistantConfig.value) {
    updateStatus('助手配置未加载完成', true)
    return
  }

  // 如果没有会话ID，创建一个新的
  if (!currentSessionId.value) {
    currentSessionId.value = generateSessionId()
  }

  // 1. 添加用户消息
  addMessage('user', message)
  inputMessage.value = ''

  // 2. 创建助手消息占位
  const { message: assistantMsg } = addMessage('assistant', '')
  currentAssistantMessageRef = assistantMsg

  await nextTick()
  currentAssistantDOMElement = await getLastMessageElement()

  accumulatedText = ''
  accumulatedTokens = 0
  accumulatedCost = 0
  isStreaming.value = true
  updateStatus(`${assistantConfig.value.assistantName} 正在逐字生成中...`)

  abortController = new AbortController()
  const signal = abortController.signal

  const timeoutId = setTimeout(() => {
    if (isStreaming.value && abortController) {
      abortController.abort()
      handleError('请求超时')
    }
  }, 60000)

  try {
    const requestData: AiChatRequest = {
      sessionId: currentSessionId.value,
      assistantCode: assistantConfig.value.assistantCode,
      message: message,
      stream: true,
    }

    const response = await sendStreamChat(requestData)

    if (!response.ok) {
      throw new Error(`HTTP ${response.status}: ${response.statusText}`)
    }

    const reader = response.body?.getReader()
    if (!reader) throw new Error('无法获取响应流')

    const decoder = new TextDecoder('utf-8')
    let buffer = ''
    let currentEvent: string | null = null
    let lastUpdateTime = 0
    const MIN_UPDATE_INTERVAL = 0

    while (true) {
      const { done, value } = await reader.read()
      if (done) break

      buffer += decoder.decode(value, { stream: true })
      const lines = buffer.split('\n')
      buffer = lines.pop() || ''

      for (const line of lines) {
        const trimmedLine = line.trim()
        if (trimmedLine === '') continue

        if (trimmedLine.startsWith('event:')) {
          currentEvent = trimmedLine.substring(6).trim()
          continue
        }

        if (trimmedLine.startsWith('data:')) {
          const dataStr = trimmedLine.substring(5).trim()

          if (dataStr === '[DONE]') {
            continue
          }

          try {
            const jsonData = JSON.parse(dataStr)

            let token = ''
            let tokens = 0
            let cost = 0

            if (currentEvent === 'message') {
              token = jsonData.content || jsonData.delta || ''
              tokens = jsonData.completionTokens || jsonData.tokens || 0
              cost = jsonData.cost || 0
            } else if (currentEvent === 'error') {
              throw new Error(jsonData.message || '服务端错误')
            } else {
              token = jsonData.content || jsonData.delta || jsonData.text || ''
              tokens = jsonData.completionTokens || jsonData.tokens || 0
              cost = jsonData.cost || 0
            }

            if (token && typeof token === 'string') {
              accumulatedText += token
              accumulatedTokens += tokens
              accumulatedCost += cost

              const now = Date.now()
              if (now - lastUpdateTime >= MIN_UPDATE_INTERVAL) {
                updateDOMContentImmediately(accumulatedText)
                lastUpdateTime = now
                await new Promise(resolve => setTimeout(resolve, 0))
              } else {
                updateDOMContentImmediately(accumulatedText)
              }
            }
          } catch (parseErr) {
            console.warn('Parse error:', dataStr, parseErr)
          }
        }
      }
    }

    clearTimeout(timeoutId)

    if (accumulatedText === '') {
      updateDOMContentImmediately('⚠️ 未收到回复内容')
      accumulatedText = '⚠️ 未收到回复内容'
    }

    finalizeStreamingMessage(accumulatedTokens, accumulatedCost)
    updateStatus(`逐字打印完成 (${accumulatedTokens} tokens, ¥${accumulatedCost.toFixed(6)})`)
  } catch (error: any) {
    clearTimeout(timeoutId)
    console.error('Stream error:', error)

    let errorMsg = error.message || '网络异常'
    if (error.name === 'AbortError') {
      errorMsg = '请求已中止'
      if (accumulatedText) {
        updateDOMContentImmediately(`${accumulatedText}\n\n⏸️ [已中止]`)
        accumulatedText = `${accumulatedText}\n\n⏸️ [已中止]`
      } else {
        updateDOMContentImmediately('⏸️ 请求已中止')
        accumulatedText = '⏸️ 请求已中止'
      }
    } else {
      if (errorMsg.includes('Failed to fetch') || errorMsg.includes('NetworkError')) {
        errorMsg = '无法连接后端服务，请检查网络连接'
      }
      if (accumulatedText) {
        updateDOMContentImmediately(`${accumulatedText}\n\n❌ 错误: ${errorMsg}`)
        accumulatedText = `${accumulatedText}\n\n❌ 错误: ${errorMsg}`
      } else {
        updateDOMContentImmediately(`❌ 连接错误: ${errorMsg}`)
        accumulatedText = `❌ 连接错误: ${errorMsg}`
      }
    }

    finalizeStreamingMessage()
    updateStatus(errorMsg, true)
  } finally {
    abortController = null
    isStreaming.value = false
    accumulatedText = ''
    accumulatedTokens = 0
    accumulatedCost = 0

    setTimeout(() => {
      if (!isStreaming.value && assistantConfig.value) {
        updateStatus(`就绪，正在与 ${assistantConfig.value.assistantName} 对话`)
      }
    }, 1000)
  }
}

function handleError(msg: string) {
  if (currentAssistantDOMElement) {
    updateDOMContentImmediately(accumulatedText || `❌ ${msg}`)
    finalizeStreamingMessage()
  }
  updateStatus(msg, true)
  isStreaming.value = false
}

function handleKeyPress(e: KeyboardEvent) {
  if (e.key === 'Enter' && !isStreaming.value && inputMessage.value.trim() && !loadingAssistant.value) {
    sendMessage()
  }
}

// 从 URL 参数获取会话ID和助手编码
const getUrlParams = () => {
  const params = new URLSearchParams(window.location.search)
  return {
    sessionId: params.get('sessionId'),
    assistantCode: params.get('assistantCode')
  }
}

// 组件挂载时加载
onMounted(async () => {
  const { sessionId, assistantCode: urlAssistantCode } = getUrlParams()

  // 如果 URL 中有助手编码，使用它
  if (urlAssistantCode) {
    assistantCode.value = urlAssistantCode
  }

  // 先加载助手配置
  await loadAssistantConfig()

  // 如果有会话ID，加载历史记录
  if (sessionId) {
    currentSessionId.value = sessionId
    const hasHistory = await loadSessionHistory(sessionId)
    if (!hasHistory && assistantConfig.value) {
      // 没有历史记录，显示欢迎消息
      messages.value = [{
        role: 'assistant',
        content: assistantConfig.value.welcomeMsg || `你好！我是${assistantConfig.value.assistantName}，有什么可以帮你的吗？`,
        isTyping: false
      }]
    }
  } else {
    // 没有会话ID，创建新会话
    currentSessionId.value = generateSessionId()
  }
})
</script>

<style scoped>
/* 原有样式保持不变，添加加载动画 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.container {
  max-width: 850px;
  width: 100%;
  margin: 0 auto;
  background: white;
  border-radius: 28px;
  box-shadow: 0 20px 35px -12px rgba(0, 0, 0, 0.15);
  overflow: hidden;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'Roboto', sans-serif;
}

.header {
  background: linear-gradient(135deg, #1e2b3c, #0f1a24);
  color: white;
  padding: 18px 24px;
  text-align: center;
  position: relative;
}

.header h1 {
  font-size: 1.5rem;
  font-weight: 600;
  margin-bottom: 8px;
}

.session-info {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  font-size: 0.75rem;
  opacity: 0.9;
}

.new-session-btn {
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: white;
  padding: 4px 12px;
  border-radius: 16px;
  cursor: pointer;
  font-size: 0.7rem;
  transition: all 0.2s;
}

.new-session-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}

.chat-area {
  height: 460px;
  overflow-y: auto;
  padding: 20px 18px;
  background: #f8fafd;
  position: relative;
}

.loading-assistant {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 40px;
  color: #8a99aa;
  font-size: 0.9rem;
}

.loading-spinner {
  width: 20px;
  height: 20px;
  border: 2px solid #e2e8f0;
  border-top-color: #1e6fdf;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.message {
  margin-bottom: 20px;
  display: flex;
  flex-direction: column;
  animation: fadeSlideUp 0.2s ease-out;
}

@keyframes fadeSlideUp {
  from {
    opacity: 0;
    transform: translateY(8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.message.user {
  align-items: flex-end;
}

.message.assistant {
  align-items: flex-start;
}

.message-content {
  max-width: 78%;
  padding: 12px 18px;
  border-radius: 24px;
  word-wrap: break-word;
  white-space: pre-wrap;
  line-height: 1.55;
  font-size: 0.95rem;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.user .message-content {
  background: #1e6fdf;
  color: white;
  border-bottom-right-radius: 6px;
}

.assistant .message-content {
  background: white;
  border: 1px solid #e2edf2;
  color: #1e2a3e;
  border-bottom-left-radius: 6px;
}

.message-meta {
  font-size: 0.65rem;
  color: #8a99aa;
  margin-top: 4px;
  display: flex;
  gap: 12px;
}

.user .message-meta {
  justify-content: flex-end;
}

.typing-cursor::after {
  content: '▊';
  display: inline-block;
  animation: blink 1s step-end infinite;
  margin-left: 2px;
  color: #1e6fdf;
  font-weight: normal;
}

@keyframes blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0; }
}

.input-area {
  padding: 16px 20px 20px;
  border-top: 1px solid #e9edf2;
  background: white;
  display: flex;
  gap: 12px;
  align-items: center;
}

.input-area input {
  flex: 1;
  padding: 12px 18px;
  border: 1.5px solid #e2e8f0;
  border-radius: 40px;
  font-size: 0.95rem;
  outline: none;
  transition: all 0.2s;
  background: #ffffff;
}

.input-area input:focus {
  border-color: #1e6fdf;
  box-shadow: 0 0 0 3px rgba(30, 111, 223, 0.1);
}

.input-area input:disabled {
  background: #f5f7fa;
  cursor: not-allowed;
}

.input-area button {
  padding: 10px 24px;
  background: #1e6fdf;
  color: white;
  border: none;
  border-radius: 40px;
  cursor: pointer;
  font-size: 0.9rem;
  font-weight: 500;
  transition: all 0.2s;
}

.input-area button:hover:not(:disabled) {
  background: #0f5bc2;
  transform: scale(0.98);
}

.input-area button:disabled {
  background: #a5c9ff;
  cursor: not-allowed;
  opacity: 0.7;
}

.clear-btn {
  background: #f1f5f9;
  color: #475569;
  border: 1px solid #e2e8f0;
}

.clear-btn:hover:not(:disabled) {
  background: #e6edf4;
  color: #1e293b;
  transform: scale(0.98);
}

.status {
  font-size: 0.75rem;
  padding: 10px 20px;
  border-top: 1px solid #eff3f8;
  background: #ffffff;
  color: #4b5565;
  transition: color 0.2s;
}

.status-error {
  color: #d1453b;
}
</style>