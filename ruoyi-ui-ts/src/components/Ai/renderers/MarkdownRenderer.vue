<template>
  <div class="markdown-body" v-html="safeHtml"></div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { renderMarkdown } from '../utils/markdown'
import '../styles/markdown.css'

const props = defineProps<{
  content: string
}>()

const safeHtml = computed(() => renderMarkdown(props.content || ''))
</script>