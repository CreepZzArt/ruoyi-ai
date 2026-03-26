<template>
  <div ref="chatAreaRef" class="chat-area">
    <div v-if="displayMessages.length === 0" class="empty-state">
      <div class="empty-icon">✨</div>
      <p>你好！我是 {{ assistantDisplayName }}</p>
      <p class="empty-hint">有什么可以帮你的吗？ (剩余 {{ remainingMessages }} 次)</p>
    </div>

    <AIMessageItem
        v-for="(msg, idx) in displayMessages"
        :key="msg.id || `${msg.role}-${idx}-${msg.time || idx}`"
        :message="msg"
        :assistant-avatar-url="assistantAvatarUrl"
    />
  </div>
</template>

<script setup lang="ts">
import { computed, ref, defineExpose } from 'vue'
import AIMessageItem from './AIMessageItem.vue'
import type { AssistantMessage } from '../types'

const props = defineProps<{
  messages: AssistantMessage[]
  assistantDisplayName: string
  assistantAvatarUrl: string
  remainingMessages: number
}>()

const chatAreaRef = ref<HTMLElement | null>(null)

const displayMessages = computed(() =>
    props.messages.filter((msg) => (msg.content || '').trim().length > 0 || msg.isTyping)
)

async function scrollToBottom(behavior: ScrollBehavior = 'smooth') {
  if (!chatAreaRef.value) return
  chatAreaRef.value.scrollTo({
    top: chatAreaRef.value.scrollHeight,
    behavior
  })
}

defineExpose({
  chatAreaRef,
  scrollToBottom
})
</script>

<style scoped>
.chat-area {
  flex: 1;
  overflow-y: auto;
  padding: 24px 20px;
  background: #f8fafc;
  scroll-behavior: smooth;
}

.chat-area::-webkit-scrollbar {
  width: 6px;
}

.chat-area::-webkit-scrollbar-track {
  background: transparent;
}

.chat-area::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 10px;
}

.chat-area::-webkit-scrollbar-thumb:hover {
  background: #94a3b8;
}

.empty-state {
  padding: 60px 20px;
  text-align: center;
  color: #475569;
  animation: fadeIn 0.4s ease-out;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
  filter: drop-shadow(0 4px 6px rgba(0, 0, 0, 0.05));
}

.empty-state p {
  margin: 0;
  font-size: 15px;
  font-weight: 500;
}

.empty-hint {
  margin-top: 8px !important;
  font-size: 13px !important;
  color: #94a3b8;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}
</style>