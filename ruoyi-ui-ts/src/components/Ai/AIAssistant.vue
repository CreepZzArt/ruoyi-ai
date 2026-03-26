<template>
  <div v-if="isAssistantEnabled" class="ai-assistant-wrapper">
    <div
        v-if="!isOpen"
        ref="dragButtonRef"
        class="assistant-button"
        :class="{ 'is-dragging': isDragging, 'is-disabled-drag': !draggable }"
        :style="buttonStyle"
        @mousedown="(e) => startDrag(e, isOpen)"
        @touchstart.passive="(e) => startDrag(e, isOpen)"
        @click="handleButtonClick"
    >
      <div class="button-content">
        <svg v-if="!isStreaming" class="icon" viewBox="0 0 24 24" fill="none">
          <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2z" fill="currentColor"/>
          <path d="M12 6c-3.31 0-6 2.69-6 6s2.69 6 6 6 6-2.69 6-6-2.69-6-6-6z" fill="currentColor"/>
        </svg>
        <div v-else class="thinking-spinner"></div>

        <span v-if="unreadCount > 0" class="unread-badge">
          {{ unreadCount > 99 ? '99+' : unreadCount }}
        </span>
      </div>
    </div>

    <Teleport to="body">
      <Transition name="dialog-fade">
        <div v-if="isOpen" class="assistant-dialog-overlay" @click.self="closeDialog">
          <AIChatPanel
              ref="chatPanelRef"
              :assistant-display-name="assistantDisplayName"
              :assistant-avatar-url="assistantAvatarUrl"
              :remaining-messages="remainingMessages"
              :messages="messages"
              :input-message="inputMessage"
              :is-streaming="isStreaming"
              :enabled="remainingMessages > 0 && isAssistantEnabled"
              :is-dragging-dialog="isDraggingDialog"
              :dialog-style="dialogStyle"
              @update:input-message="(val) => (inputMessage = val)"
              @submit="handleSendMessage"
              @close="closeDialog"
              @clear-session="handleClearSession"
              @start-drag-dialog="startDragDialog"
          />
        </div>
      </Transition>
    </Teleport>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, onMounted, onUnmounted, ref } from 'vue'
import { getAssistantByCode } from '@/api/ai/assistant'
import type { AiAssistant } from '@/types/api/ai/assistant'
import AIChatPanel from './panel/AIChatPanel.vue'
import { useAssistantSession } from './composables/useAssistantSession'
import { useAssistantStream } from './composables/useAssistantStream'
import { useAssistantDrag } from './composables/useAssistantDrag'
import { useUnreadCount } from './composables/useUnreadCount'
import type { AssistantProps } from './types'

const props = withDefaults(defineProps<AssistantProps>(), {
  draggable: true,
  initialPosition: () => ({ x: 24, y: window.innerHeight - 104 }),
  maxMessagesPerSession: 10,
  persistSessionId: true,
  assistantAvatar: 'https://api.dicebear.com/7.x/bottts/svg?seed=assistant'
})

const emit = defineEmits<{
  'session-exhausted': [sessionId: string]
  'message-sent': [message: string]
  'message-received': [response: string]
  'assistant-status-change': [enabled: boolean, config: any]
}>()

const isAssistantEnabled = ref(false)
const isLoadingConfig = ref(true)
const assistantConfigData = ref<AiAssistant | null>(null)
const isOpen = ref(false)

const dragButtonRef = ref<HTMLElement | null>(null)
const chatPanelRef = ref<InstanceType<typeof AIChatPanel> | null>(null)

const assistantDisplayName = computed(
    () => assistantConfigData.value?.assistantName || props.assistantName || '智能助手'
)
const assistantAvatarUrl = computed(() => props.assistantAvatar)
const draggable = computed(() => props.draggable)

const {
  currentSessionId,
  messages,
  remainingMessages,
  updateRemainingMessages,
  initSession,
  clearSession
} = useAssistantSession({
  assistantCode: props.assistantCode,
  maxMessagesPerSession: props.maxMessagesPerSession,
  persistSessionId: props.persistSessionId,
  assistantDisplayName: () => assistantDisplayName.value,
  getWelcomeMsg: () => assistantConfigData.value?.welcomeMsg
})

const {
  isStreaming,
  inputMessage,
  sendMessage,
  stopCurrentStream
} = useAssistantStream({
  assistantCode: props.assistantCode,
  currentSessionId,
  messages,
  onMessageSent: (message) => emit('message-sent', message),
  onMessageReceived: (response) => emit('message-received', response),
  onAfterMessage: () => {
    updateRemainingMessages()
    if (remainingMessages.value === 0 && currentSessionId.value) {
      emit('session-exhausted', currentSessionId.value)
    }
  },
  scrollToBottom: async (behavior = 'smooth') => {
    await nextTick()
    await chatPanelRef.value?.messageListRef?.scrollToBottom?.(behavior)
  }
})

const {
  isDragging,
  isDraggingDialog,
  buttonStyle,
  dialogStyle,
  hasButtonMoved,
  startDrag,
  onDrag,
  stopDrag,
  startDragDialog,
  onDragDialog,
  stopDragDialog,
  handleResize
} = useAssistantDrag({
  draggable,
  initialPosition: props.initialPosition,
  dragButtonRef,
  dialogRef: computed(() => chatPanelRef.value?.dialogRef || null) as any
})

const { unreadCount, resetUnread } = useUnreadCount(messages, isOpen)

async function loadAssistantConfig() {
  isLoadingConfig.value = true
  try {
    const res = await getAssistantByCode(props.assistantCode)

    if (res.code === 200 && res.data) {
      assistantConfigData.value = res.data
      const isEnabled = res.data.enabled === '0'
      isAssistantEnabled.value = isEnabled
      emit('assistant-status-change', isEnabled, res.data)

      if (!isEnabled) return
      await initSession()
    } else {
      isAssistantEnabled.value = false
      emit('assistant-status-change', false, null)
    }
  } catch (error) {
    console.error('加载助手配置失败:', error)
    isAssistantEnabled.value = false
    emit('assistant-status-change', false, null)
  } finally {
    isLoadingConfig.value = false
  }
}

function handleButtonClick() {
  if (isDragging.value || hasButtonMoved()) return
  isOpen.value = true
  resetUnread()

  nextTick(() => {
    chatPanelRef.value?.inputBoxRef?.autoResizeTextarea?.()
    chatPanelRef.value?.messageListRef?.scrollToBottom?.('auto')
  })
}

function closeDialog() {
  isOpen.value = false
}

async function handleSendMessage() {
  if (!isAssistantEnabled.value || remainingMessages.value === 0 || isStreaming.value) return
  await sendMessage()
}

function handleClearSession() {
  if (isStreaming.value) stopCurrentStream()
  clearSession()
  nextTick(() => {
    chatPanelRef.value?.messageListRef?.scrollToBottom?.('auto')
  })
}

onMounted(() => {
  loadAssistantConfig()
  window.addEventListener('resize', handleResize)
  window.addEventListener('mousemove', onDrag)
  window.addEventListener('mouseup', stopDrag)
  window.addEventListener('mousemove', onDragDialog)
  window.addEventListener('mouseup', stopDragDialog)
  window.addEventListener('touchmove', onDrag)
  window.addEventListener('touchend', stopDrag)
  window.addEventListener('touchmove', onDragDialog)
  window.addEventListener('touchend', stopDragDialog)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  window.removeEventListener('mousemove', onDrag)
  window.removeEventListener('mouseup', stopDrag)
  window.removeEventListener('mousemove', onDragDialog)
  window.removeEventListener('mouseup', stopDragDialog)
  window.removeEventListener('touchmove', onDrag)
  window.removeEventListener('touchend', stopDrag)
  window.removeEventListener('touchmove', onDragDialog)
  window.removeEventListener('touchend', stopDragDialog)
})
</script>

<script lang="ts">
export default {
  name: 'AIAssistant'
}
</script>

<style scoped>
.ai-assistant-wrapper {
  position: relative;
  z-index: 9999;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif;
}

.assistant-button {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  box-shadow: 0 10px 25px rgba(99, 102, 241, 0.4), inset 0 2px 4px rgba(255, 255, 255, 0.3);
  backdrop-filter: blur(12px);
  display: flex;
  align-items: center;
  justify-content: center;
  transition: transform 0.25s cubic-bezier(0.34, 1.56, 0.64, 1), box-shadow 0.2s ease;
  z-index: 10000;
  user-select: none;
  touch-action: none;
}

.assistant-button:hover:not(.is-disabled-drag):not(.is-dragging) {
  transform: translateY(-4px) scale(1.05);
  box-shadow: 0 14px 30px rgba(99, 102, 241, 0.5), inset 0 2px 4px rgba(255, 255, 255, 0.4);
}

.assistant-button.is-dragging {
  transform: scale(0.95);
  opacity: 0.9;
  transition: none;
}

.button-content {
  position: relative;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.icon,
.thinking-spinner {
  width: 28px;
  height: 28px;
  color: #fff;
}

.thinking-spinner {
  border: 3px solid rgba(255, 255, 255, 0.25);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

.unread-badge {
  position: absolute;
  top: 0;
  right: 0;
  min-width: 20px;
  height: 20px;
  padding: 0 6px;
  border-radius: 10px;
  background: #ef4444;
  color: #fff;
  font-size: 11px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 0 0 2px #fff;
}

.assistant-dialog-overlay {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.35);
  backdrop-filter: blur(6px);
  z-index: 10001;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 16px;
}

.dialog-fade-enter-active,
.dialog-fade-leave-active {
  transition: opacity 0.2s ease;
}

.dialog-fade-enter-from,
.dialog-fade-leave-to {
  opacity: 0;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}
</style>