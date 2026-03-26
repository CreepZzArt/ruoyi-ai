<template>
  <div
      ref="dialogRef"
      class="assistant-dialog"
      :class="{ 'is-dragging': isDraggingDialog }"
      :style="dialogStyle"
  >
    <div
        class="dialog-header"
        @mousedown.stop="$emit('start-drag-dialog', $event)"
        @touchstart.stop.passive="$emit('start-drag-dialog', $event)"
    >
      <div class="header-info">
        <div class="assistant-avatar">
          <img :src="assistantAvatarUrl" alt="assistant avatar" />
        </div>
        <div class="header-text">
          <h3>{{ assistantDisplayName }}</h3>
          <p class="session-info">剩余对话次数：{{ remainingMessages }}</p>
        </div>
      </div>

      <div class="header-actions">
        <button
            class="header-btn"
            type="button"
            title="清空会话"
            @click="$emit('clear-session')"
        >
          <svg viewBox="0 0 24 24" fill="none">
            <path
                d="M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z"
                fill="currentColor"
            />
          </svg>
        </button>

        <button
            class="header-btn close-btn"
            type="button"
            title="关闭"
            @click="$emit('close')"
        >
          <svg viewBox="0 0 24 24" fill="none">
            <path
                d="M19 6.41L17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z"
                fill="currentColor"
            />
          </svg>
        </button>
      </div>
    </div>

    <AIMessageList
        ref="messageListRef"
        :messages="messages"
        :assistant-display-name="assistantDisplayName"
        :assistant-avatar-url="assistantAvatarUrl"
        :remaining-messages="remainingMessages"
    />

    <AIInputBox
        ref="inputBoxRef"
        :model-value="inputMessage"
        :loading="isStreaming"
        :disabled="!enabled"
        :remaining-messages="remainingMessages"
        @update:modelValue="$emit('update:inputMessage', $event)"
        @submit="$emit('submit')"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, defineExpose } from 'vue'
import AIMessageList from './AIMessageList.vue'
import AIInputBox from './AIInputBox.vue'
import type { AssistantMessage } from '../types'

defineProps<{
  assistantDisplayName: string
  assistantAvatarUrl: string
  remainingMessages: number
  messages: AssistantMessage[]
  inputMessage: string
  isStreaming: boolean
  enabled: boolean
  isDraggingDialog: boolean
  dialogStyle: Record<string, any>
}>()

defineEmits<{
  close: []
  'clear-session': []
  submit: []
  'update:inputMessage': [value: string]
  'start-drag-dialog': [event: MouseEvent | TouchEvent]
}>()

const dialogRef = ref<HTMLElement | null>(null)
const messageListRef = ref<InstanceType<typeof AIMessageList> | null>(null)
const inputBoxRef = ref<InstanceType<typeof AIInputBox> | null>(null)

defineExpose({
  dialogRef,
  messageListRef,
  inputBoxRef
})
</script>

<style scoped>
.assistant-dialog {
  width: min(420px, 100vw - 32px);
  height: min(720px, 100vh - 32px);
  background: #f8fafc;
  border: 1px solid rgba(255, 255, 255, 0.8);
  border-radius: 20px;
  box-shadow:
      0 24px 48px rgba(0, 0, 0, 0.15),
      0 0 0 1px rgba(255, 255, 255, 0.5) inset;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  touch-action: none;
}

.assistant-dialog.is-dragging {
  cursor: grabbing;
  opacity: 0.95;
}

.dialog-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px;
  color: #fff;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  cursor: grab;
  user-select: none;
}

.dialog-header:active {
  cursor: grabbing;
}

.header-info {
  display: flex;
  align-items: center;
  gap: 14px;
}

.assistant-avatar {
  width: 44px;
  height: 44px;
  border-radius: 14px;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  flex-shrink: 0;
}

.assistant-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.header-text h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
}

.session-info {
  margin: 4px 0 0;
  font-size: 12px;
  opacity: 0.85;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.header-btn {
  width: 36px;
  height: 36px;
  border: none;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  background: rgba(255, 255, 255, 0.15);
  cursor: pointer;
  transition: all 0.2s ease;
}

.header-btn:hover {
  background: rgba(255, 255, 255, 0.25);
  transform: translateY(-1px);
}

.close-btn:hover {
  background: #ef4444;
}

.header-btn svg {
  width: 20px;
  height: 20px;
}
</style>