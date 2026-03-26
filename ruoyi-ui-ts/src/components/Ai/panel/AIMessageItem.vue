<template>
  <div :class="['message', message.role]">
    <div class="message-avatar">
      <img v-if="message.role === 'assistant'" :src="assistantAvatarUrl" alt="AI" />
      <div v-else class="user-avatar">我</div>
    </div>

    <div class="message-content-wrapper">
      <div class="message-bubble">
        <template v-if="message.role === 'assistant'">
          <MarkdownRenderer :content="message.content" />
        </template>
        <template v-else>
          <div class="plain-text">{{ message.content }}</div>
        </template>

        <span v-if="message.isTyping" class="typing-cursor"></span>
      </div>

      <div v-if="message.tokens || message.cost || message.time" class="message-meta">
        <span v-if="message.tokens">⚡ {{ message.tokens }} tokens</span>
        <span v-if="message.cost">💰 ¥{{ Number(message.cost).toFixed(6) }}</span>
        <span v-if="message.time">🕒 {{ formatTime(message.time) }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import MarkdownRenderer from '../renderers/MarkdownRenderer.vue'
import { formatTime } from '../utils/message'
import type { AssistantMessage } from '../types'

defineProps<{
  message: AssistantMessage
  assistantAvatarUrl: string
}>()
</script>

<style scoped>
.message {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
  animation: fadeSlideUp 0.3s cubic-bezier(0.16, 1, 0.3, 1);
}

.message.user {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 36px;
  height: 36px;
  border-radius: 12px;
  overflow: hidden;
  flex-shrink: 0;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.05);
}

.message-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-avatar {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #6366f1 0%, #4f46e5 100%);
  color: #fff;
  font-size: 13px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
}

.message-content-wrapper {
  max-width: calc(100% - 48px);
}

.message-bubble {
  position: relative;
  padding: 12px 16px;
  border-radius: 18px;
  font-size: 14.5px;
  line-height: 1.6;
  word-break: break-word;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.02);
}

.message.assistant .message-bubble {
  background: #fff;
  color: #0f172a;
  border-top-left-radius: 6px;
}

.message.user .message-bubble {
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  color: #fff;
  border-top-right-radius: 6px;
}

.plain-text {
  white-space: pre-wrap;
  word-break: break-word;
}

.message-meta {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 8px;
  padding: 0 4px;
  font-size: 12px;
  color: #64748b;
}

.typing-cursor {
  display: inline-block;
  width: 8px;
  margin-left: 3px;
  border-right: 2px solid currentColor;
  animation: blink 0.9s steps(1) infinite;
}

@keyframes blink {
  50% {
    opacity: 0;
  }
}

@keyframes fadeSlideUp {
  from {
    opacity: 0;
    transform: translateY(6px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>