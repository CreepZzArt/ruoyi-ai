<template>
  <div :class="classObj" class="app-wrapper" :style="{ '--current-color': theme }">
    <!-- 只有当助手启用时才显示 -->
    <AIAssistant
        assistant-code="test01"
        assistant-name="智能助手"
        :draggable="true"
        :initial-position="{ x: 24, y: 500 }"
        :max-messages-per-session="10"
        :persist-session-id="true"
    />

    <div v-if="device === 'mobile' && sidebar.opened" class="drawer-bg" @click="handleClickOutside"/>
    <sidebar v-if="!sidebar.hide" class="sidebar-container" />
    <div :class="{ hasTagsView: needTagsView, sidebarHide: sidebar.hide }" class="main-container">
      <div :class="{ 'fixed-header': fixedHeader }">
        <navbar @setLayout="setLayout" />
        <tags-view v-if="needTagsView" />
      </div>
      <app-main />
      <settings ref="settingRef" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { useWindowSize } from '@vueuse/core'
import Sidebar from './components/Sidebar/index.vue'
import { AppMain, Navbar, Settings, TagsView } from './components'
import useAppStore from '@/store/modules/app'
import useSettingsStore from '@/store/modules/settings'
import AIAssistant from '@/components/Ai/AIAssistant.vue'
import { getAssistantByCode } from '@/api/ai/assistant'

const settingsStore = useSettingsStore()
const theme = computed(() => settingsStore.theme)
const sidebar = computed(() => useAppStore().sidebar)
const device = computed(() => useAppStore().device)
const needTagsView = computed(() => settingsStore.tagsView)
const fixedHeader = computed(() => settingsStore.fixedHeader)

// 助手启用状态
const isAssistantEnabled = ref(false)
const isLoadingAssistant = ref(true)

// 动态计算助手位置
const { width, height } = useWindowSize()

const assistantPosition = computed(() => {
  const sidebarWidth = sidebar.value.opened ? (device.value === 'mobile' ? 0 : 230) : 54
  const rightMargin = 20
  const bottomMargin = 20
  const buttonSize = 56

  return {
    x: Math.max(0, width.value - buttonSize - rightMargin),
    y: Math.max(0, height.value - buttonSize - bottomMargin)
  }
})


const classObj = computed(() => ({
  hideSidebar: !sidebar.value.opened,
  openSidebar: sidebar.value.opened,
  withoutAnimation: sidebar.value.withoutAnimation,
  mobile: device.value === 'mobile'
}))

const WIDTH = 992

// 检查助手配置
async function checkAssistantConfig() {
  isLoadingAssistant.value = true
  try {
    const res = await getAssistantByCode('test01')
    if (res.code === 200 && res.data) {
      // enabled === '0' 表示启用
      isAssistantEnabled.value = res.data.enabled === '0'
    } else {
      isAssistantEnabled.value = false
    }
  } catch (error) {
    console.error('检查助手配置失败:', error)
    isAssistantEnabled.value = false
  } finally {
    isLoadingAssistant.value = false
  }
}

// 定期检查助手配置（可选，用于动态更新）
let checkInterval: NodeJS.Timeout | null = null

// 启动定期检查（例如每5分钟检查一次）
function startConfigCheck() {
  if (checkInterval) {
    clearInterval(checkInterval)
  }
  checkInterval = setInterval(() => {
    checkAssistantConfig()
  }, 10 * 60 * 1000) // 5分钟检查一次
}

// 停止定期检查
function stopConfigCheck() {
  if (checkInterval) {
    clearInterval(checkInterval)
    checkInterval = null
  }
}

watch(() => device.value, () => {
  if (device.value === 'mobile' && sidebar.value.opened) {
    useAppStore().closeSideBar({ withoutAnimation: false })
  }
})

watchEffect(() => {
  if (width.value - 1 < WIDTH) {
    useAppStore().toggleDevice('mobile')
    useAppStore().closeSideBar({ withoutAnimation: true })
  } else {
    useAppStore().toggleDevice('desktop')
  }
})

function handleClickOutside(): void {
  useAppStore().closeSideBar({ withoutAnimation: false })
}

const settingRef = ref(null)
function setLayout() {
  settingRef.value.openSetting()
}

function handleAssistantStatusChange(enabled: boolean, config: any) {
  if (!enabled) {
    console.log(`助手 test01 已被禁用，不显示`)
  } else {
    console.log(`助手 test01 已启用，名称: ${config?.assistantName}`)
  }
}

function handleSessionExhausted(sessionId: string) {
  console.log('会话次数已用完:', sessionId)
  // 可以显示提示
  // ElMessage.warning('今日对话次数已用完，请明天再来')
}

// 生命周期
onMounted(() => {
  checkAssistantConfig()
  startConfigCheck()
})

onUnmounted(() => {
  stopConfigCheck()
})
</script>

<style lang="scss" scoped>
@use "@/assets/styles/mixin.scss" as mix;
@use "@/assets/styles/variables.module.scss" as vars;

.app-wrapper {
  @include mix.clearfix;
  position: relative;
  height: 100%;
  width: 100%;

  &.mobile.openSidebar {
    position: fixed;
    top: 0;
  }
}

.main-container:has(.fixed-header) {
  height: 100vh;
  overflow: hidden;
}

.drawer-bg {
  background: #000;
  opacity: 0.3;
  width: 100%;
  top: 0;
  height: 100%;
  position: absolute;
  z-index: 999;
}

.fixed-header {
  position: fixed;
  top: 0;
  right: 0;
  z-index: 9;
  width: calc(100% - #{vars.$base-sidebar-width});
  transition: width 0.28s;
}

.hideSidebar .fixed-header {
  width: calc(100% - 54px);
}

.sidebarHide .fixed-header {
  width: 100%;
}

.mobile .fixed-header {
  width: 100%;
}
</style>