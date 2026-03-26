<template>
  <div class="input-area">
    <div v-if="remainingMessages <= 3 && remainingMessages > 0" class="remaining-warning">
      ⚠️ 剩余对话次数不多了：{{ remainingMessages }}
    </div>

    <div v-if="remainingMessages === 0" class="remaining-warning warning">
      🚫 今日对话次数已用完，请明天再来
    </div>

    <div class="input-wrapper" :class="{ 'is-focused': isInputFocused }">
      <textarea
          ref="textareaRef"
          :value="modelValue"
          :placeholder="remainingMessages > 0 ? '输入你想了解的问题...' : '对话次数已用完'"
          :disabled="disabled || remainingMessages === 0"
          rows="1"
          @input="handleInput"
          @focus="isInputFocused = true"
          @blur="isInputFocused = false"
          @keydown="handleKeydown"
      ></textarea>

      <button
          type="button"
          :disabled="disabled || !modelValue.trim() || remainingMessages === 0"
          @click="$emit('submit')"
      >
        <svg v-if="!loading" viewBox="0 0 24 24" fill="none">
          <path d="M2.01 21L23 12 2.01 3 2 10l15 2-15 2z" fill="currentColor"/>
        </svg>
        <div v-else class="button-spinner"></div>
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { nextTick, ref } from 'vue'

const props = defineProps<{
  modelValue: string
  loading: boolean
  disabled?: boolean
  remainingMessages: number
}>()

const emit = defineEmits<{
  'update:modelValue': [value: string]
  submit: []
}>()

const textareaRef = ref<HTMLTextAreaElement | null>(null)
const isInputFocused = ref(false)

function autoResizeTextarea() {
  const textarea = textareaRef.value
  if (!textarea) return
  textarea.style.height = 'auto'
  textarea.style.height = `${Math.min(textarea.scrollHeight, 120)}px`
}

function handleInput(event: Event) {
  const value = (event.target as HTMLTextAreaElement).value
  emit('update:modelValue', value)
  nextTick(autoResizeTextarea)
}

function handleKeydown(event: KeyboardEvent) {
  if (event.key === 'Enter' && !event.shiftKey) {
    event.preventDefault()
    emit('submit')
  }
}

defineExpose({
  textareaRef,
  autoResizeTextarea
})
</script>

<style scoped>
.input-area {
  padding: 16px 20px 20px;
  background: #fff;
  border-top: 1px solid #e2e8f0;
}

.remaining-warning {
  margin-bottom: 10px;
  padding: 10px 12px;
  font-size: 13px;
  color: #92400e;
  background: #fffbeb;
  border: 1px solid #fde68a;
  border-radius: 12px;
}

.remaining-warning.warning {
  color: #991b1b;
  background: #fef2f2;
  border-color: #fecaca;
}

.input-wrapper {
  display: flex;
  gap: 12px;
  align-items: center;
  padding: 10px;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  transition: all 0.2s ease;
}

.input-wrapper.is-focused {
  border-color: #818cf8;
  box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.12);
}

textarea {
  flex: 1;
  resize: none;
  min-height: 24px;
  max-height: 120px;
  padding: 6px 4px;
  border: none;
  outline: none;
  background: transparent;
  font-size: 14px;
  line-height: 1.6;
  color: #0f172a;
}

textarea::placeholder {
  color: #94a3b8;
}

button {
  width: 42px;
  height: 42px;
  border: none;
  border-radius: 14px;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  color: #fff;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transition: transform 0.2s ease, opacity 0.2s ease;
}

button:hover:not(:disabled) {
  transform: translateY(-1px);
}

button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

button svg {
  width: 20px;
  height: 20px;
}

.button-spinner {
  width: 18px;
  height: 18px;
  border: 3px solid rgba(255, 255, 255, 0.25);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}
</style>