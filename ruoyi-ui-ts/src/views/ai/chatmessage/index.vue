
<template>
  <div class="app-shell">
    <section class="hero-section">
      <div class="hero-content">
        <span class="hero-badge">AI Chat Console</span>
        <h1 class="hero-title">会话监控中心</h1>
        <p class="hero-desc">
          集中查看会话列表、聊天详情与 Token 统计，整体视觉更轻盈，信息层级更清晰。
        </p>
      </div>
      <div class="hero-metrics">
        <div class="hero-metric-card">
          <span class="hero-metric-label">会话总数</span>
          <strong class="hero-metric-value">{{ sessionsTotal }}</strong>
        </div>
        <div class="hero-metric-card">
          <span class="hero-metric-label">当前选中</span>
          <strong class="hero-metric-value ellipsis-text">
            {{ currentSession?.assistantName || '未选择会话' }}
          </strong>
        </div>
      </div>
    </section>

    <el-tabs
        v-model="activeTab"
        type="card"
        class="dashboard-tabs"
        @tab-click="handleTabClick"
    >
      <el-tab-pane label="会话列表" name="sessions">
        <div class="panel-card">
          <div class="panel-toolbar">
            <div>
              <div class="panel-title">会话列表</div>
              <div class="panel-subtitle">支持按会话 ID、助手名称、用户进行快速筛选</div>
            </div>

            <div class="toolbar-actions">
              <el-input
                  v-model="searchKeyword"
                  :prefix-icon="Search"
                  clearable
                  placeholder="搜索会话ID / 助手名称 / 用户"
                  class="search-input"
              />
              <el-button :icon="Refresh" plain class="toolbar-btn" @click="getSessionList">
                刷新
              </el-button>
            </div>
          </div>

          <div class="session-overview">
            <div class="overview-chip">
              <span>筛选结果</span>
              <strong>{{ sessionsTotal }}</strong>
            </div>
          </div>

          <el-table
              v-loading="sessionsLoading"
              :data="pagedSessionList"
              border
              stripe
              highlight-current-row
              class="session-table"
              @row-click="handleSessionClick"
          >
            <el-table-column label="会话信息" min-width="300">
              <template #default="scope">
                <div class="session-id-cell">
                  <div class="session-id-title">{{ scope.row.sessionId }}</div>
                  <div class="session-id-sub">点击可查看完整对话详情</div>
                </div>
              </template>
            </el-table-column>

            <el-table-column label="助手名称" prop="assistantName" width="170">
              <template #default="scope">
                <el-tag effect="light" round type="primary">
                  {{ scope.row.assistantName || '-' }}
                </el-tag>
              </template>
            </el-table-column>

            <el-table-column label="用户" prop="userName" width="140">
              <template #default="scope">
                <div class="user-cell">
                  <el-icon class="user-cell-icon"><User /></el-icon>
                  <span>{{ scope.row.userName || '-' }}</span>
                </div>
              </template>
            </el-table-column>

            <el-table-column label="消息数量" prop="messageCount" width="120" align="center">
              <template #default="scope">
                <div class="metric-pill primary-pill">{{ scope.row.messageCount || 0 }}</div>
              </template>
            </el-table-column>

            <el-table-column label="最后消息时间" prop="lastTime" width="180">
              <template #default="scope">
                <div class="time-cell">
                  <el-icon><Calendar /></el-icon>
                  <span>{{ scope.row.lastTime || '-' }}</span>
                </div>
              </template>
            </el-table-column>

            <el-table-column label="操作" width="120" align="center" fixed="right">
              <template #default="scope">
                <el-button
                    link
                    type="primary"
                    :icon="View"
                    class="action-btn"
                    @click.stop="viewSessionDetail(scope.row)"
                >
                  查看详情
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination-container">
            <pagination
                v-show="sessionsTotal > 0"
                v-model:page="sessionParams.pageNum"
                v-model:limit="sessionParams.pageSize"
                :total="sessionsTotal"
                background
            />
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="对话详情" name="detail" :disabled="!currentSession">
        <div v-if="currentSession" class="detail-layout">
          <aside class="detail-side panel-card">
            <div class="detail-card-head">
              <div>
                <div class="panel-title">会话概览</div>
                <div class="panel-subtitle">快速查看当前会话关键指标</div>
              </div>
              <el-tag type="success" effect="light" round>已选中</el-tag>
            </div>

            <div class="summary-grid">
              <div class="summary-item summary-item-wide">
                <span class="summary-label">会话ID</span>
                <strong class="summary-value break-all">{{ currentSession.sessionId }}</strong>
              </div>
              <div class="summary-item">
                <span class="summary-label">助手名称</span>
                <strong class="summary-value">{{ currentSession.assistantName || '-' }}</strong>
              </div>
              <div class="summary-item">
                <span class="summary-label">用户</span>
                <strong class="summary-value">{{ currentSession.userName || '-' }}</strong>
              </div>
              <div class="summary-item">
                <span class="summary-label">消息数量</span>
                <strong class="summary-value accent-primary">{{ currentSession.messageCount || 0 }}</strong>
              </div>
              <div class="summary-item">
                <span class="summary-label">总 Token</span>
                <strong class="summary-value accent-info">{{ formatNumber(currentSession.totalTokens || 0) }}</strong>
              </div>
              <div class="summary-item">
                <span class="summary-label">总费用</span>
                <strong class="summary-value accent-warning">{{ formatCost(currentSession.totalCost || 0) }}</strong>
              </div>
            </div>
          </aside>

          <section class="detail-main panel-card">
            <div class="detail-card-head">
              <div>
                <div class="panel-title">对话流</div>
                <div class="panel-subtitle">按时间顺序查看用户与助手的完整消息</div>
              </div>
            </div>

            <div class="message-list" v-loading="messagesLoading">
              <template v-if="messageList.length">
                <div
                    v-for="(msg, index) in messageList"
                    :key="`${msg.role}-${index}`"
                    :class="['message-item', msg.role === 'user' ? 'user-message' : 'assistant-message']"
                >
                  <div class="message-avatar-wrap">
                    <el-avatar
                        :icon="msg.role === 'user' ? User : ChatDotRound"
                        :size="40"
                        class="message-avatar"
                    >
                      {{ msg.role === 'user' ? '用' : '助' }}
                    </el-avatar>
                  </div>

                  <div class="message-bubble-wrap">
                    <div class="message-meta">
                      <span class="message-role">{{ msg.role === 'user' ? '用户' : '助手' }}</span>
                      <span class="message-time">{{ msg.time || '-' }}</span>
                    </div>
                    <div class="message-bubble">
                      {{ msg.content }}
                    </div>
                    <div v-if="msg.tokens || msg.cost" class="message-footer">
                      <el-tag size="small" effect="light" type="info">
                        Token：{{ formatNumber(msg.tokens || 0) }}
                      </el-tag>
                      <el-tag size="small" effect="light" type="warning">
                        费用：{{ formatCost(msg.cost || 0) }}
                      </el-tag>
                    </div>
                  </div>
                </div>
              </template>

              <el-empty v-else description="暂无消息" :image-size="90" />
            </div>
          </section>
        </div>

        <el-empty
            v-else
            description="请先从会话列表选择一个会话"
            :image-size="110"
            class="empty-state"
        />
      </el-tab-pane>

      <el-tab-pane label="统计报表" name="stats">
        <div class="stats-layout">
          <div class="panel-card filter-card">
            <div class="detail-card-head margin-bottom-20">
              <div>
                <div class="panel-title">统计筛选</div>
                <div class="panel-subtitle">按照表名与时间范围查看 Token 使用情况</div>
              </div>
            </div>

            <el-form :model="statsParams" inline class="stats-form">
              <el-form-item label="表名">
                <el-select v-model="statsParams.tableName" clearable placeholder="请选择表名" style="width: 220px">
                  <el-option v-for="table in tableList" :key="table" :label="table" :value="table" />
                </el-select>
              </el-form-item>

              <el-form-item label="开始时间">
                <el-date-picker
                    v-model="statsParams.startTime"
                    type="datetime"
                    placeholder="选择开始时间"
                    format="YYYY-MM-DD HH:mm:ss"
                    value-format="YYYY-MM-DD HH:mm:ss"
                    style="width: 240px"
                />
              </el-form-item>

              <el-form-item label="结束时间">
                <el-date-picker
                    v-model="statsParams.endTime"
                    type="datetime"
                    placeholder="选择结束时间"
                    format="YYYY-MM-DD HH:mm:ss"
                    value-format="YYYY-MM-DD HH:mm:ss"
                    style="width: 240px"
                />
              </el-form-item>

              <el-form-item>
                <el-button type="primary" :icon="Search" class="solid-btn" @click="loadStats">
                  查询
                </el-button>
                <el-button :icon="Refresh" plain @click="resetStats">重置</el-button>
              </el-form-item>
            </el-form>
          </div>

          <el-row :gutter="20" class="stats-card-row">
            <el-col :xs="24" :sm="12" :md="12" :lg="6">
              <el-card shadow="hover" class="stats-card stats-card-blue">
                <div class="stats-card-body">
                  <div class="stats-card-icon"><el-icon><DataAnalysis /></el-icon></div>
                  <div class="stats-card-label">总 Token</div>
                  <div class="stats-card-value">{{ formatNumber(totalStats.totalTokens) }}</div>
                </div>
              </el-card>
            </el-col>

            <el-col :xs="24" :sm="12" :md="12" :lg="6">
              <el-card shadow="hover" class="stats-card stats-card-gold">
                <div class="stats-card-body">
                  <div class="stats-card-icon"><el-icon><Money /></el-icon></div>
                  <div class="stats-card-label">总费用</div>
                  <div class="stats-card-value">{{ formatCost(totalStats.totalCost) }}</div>
                </div>
              </el-card>
            </el-col>

            <el-col :xs="24" :sm="12" :md="12" :lg="6">
              <el-card shadow="hover" class="stats-card stats-card-green">
                <div class="stats-card-body">
                  <div class="stats-card-icon"><el-icon><Phone /></el-icon></div>
                  <div class="stats-card-label">总请求数</div>
                  <div class="stats-card-value">{{ formatNumber(totalStats.totalCalls) }}</div>
                </div>
              </el-card>
            </el-col>

            <el-col :xs="24" :sm="12" :md="12" :lg="6">
              <el-card shadow="hover" class="stats-card stats-card-purple">
                <div class="stats-card-body">
                  <div class="stats-card-icon"><el-icon><Key /></el-icon></div>
                  <div class="stats-card-label">平均 Token / 请求</div>
                  <div class="stats-card-value">{{ formatNumber(totalStats.avgTokens) }}</div>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <el-card class="panel-card chart-panel" shadow="never">
            <template #header>
              <div class="chart-header">
                <div>
                  <div class="panel-title">Token 使用趋势</div>
                  <div class="panel-subtitle">折线 + 柱状双轴展示 Token 与费用变化</div>
                </div>
                <el-button text :icon="Refresh" @click="refreshChart">刷新图表</el-button>
              </div>
            </template>
            <div ref="tokenChartRef" class="chart-container"></div>
          </el-card>

          <el-card class="panel-card table-panel" shadow="never">
            <template #header>
              <div>
                <div class="panel-title">每日明细</div>
                <div class="panel-subtitle">查看每日输入 / 输出 Token 与费用统计</div>
              </div>
            </template>

            <el-table
                v-loading="statsLoading"
                :data="dailyStats"
                border
                stripe
                class="daily-table"
            >
              <el-table-column label="日期" prop="date" width="130" />
              <el-table-column label="输入 Token" prop="total_prompt_tokens" align="right">
                <template #default="scope">
                  {{ formatNumber(scope.row.total_prompt_tokens || 0) }}
                </template>
              </el-table-column>
              <el-table-column label="输出 Token" prop="total_completion_tokens" align="right">
                <template #default="scope">
                  {{ formatNumber(scope.row.total_completion_tokens || 0) }}
                </template>
              </el-table-column>
              <el-table-column label="总 Token" prop="total_tokens" align="right">
                <template #default="scope">
                  <span class="total-token">{{ formatNumber(scope.row.total_tokens || 0) }}</span>
                </template>
              </el-table-column>
              <el-table-column label="费用" prop="total_cost" align="right">
                <template #default="scope">
                  <span class="total-cost">{{ formatCost(scope.row.total_cost || 0) }}</span>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import type { TabsPaneContext } from 'element-plus'
import * as echarts from 'echarts'
import {
  Calendar,
  ChatDotRound,
  DataAnalysis,
  Key,
  Money,
  Phone,
  Refresh,
  Search,
  User,
  View
} from '@element-plus/icons-vue'
import { getUserSessions, getChatHistory, getTokenStats, listTables } from '@/api/ai/chatmessage'
import type { AiChatSession, AiChatMessage } from '@/types/api/ai/chatmessage'

interface MessageBubble {
  role: 'user' | 'assistant'
  content: string
  time?: string
  tokens?: number
  cost?: number
}

const activeTab = ref('sessions')
const sessionsLoading = ref(false)
const messagesLoading = ref(false)
const statsLoading = ref(false)

const sessionList = ref<AiChatSession[]>([])
const currentSession = ref<AiChatSession | null>(null)
const messageList = ref<MessageBubble[]>([])
const tableList = ref<string[]>([])
const dailyStats = ref<any[]>([])
const tokenChartRef = ref<HTMLElement>()
const searchKeyword = ref('')

let tokenChart: echarts.ECharts | null = null
const chartResizeHandler = () => tokenChart?.resize()

const sessionParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const statsParams = reactive({
  tableName: '',
  startTime: '',
  endTime: ''
})

const totalStats = reactive({
  totalTokens: 0,
  totalCost: 0,
  totalCalls: 0,
  avgTokens: 0
})

const filteredSessionList = computed(() => {
  const keyword = searchKeyword.value.trim().toLowerCase()
  if (!keyword) return sessionList.value

  return sessionList.value.filter(item =>
      (item.sessionId && item.sessionId.toLowerCase().includes(keyword)) ||
      (item.assistantName && item.assistantName.toLowerCase().includes(keyword)) ||
      (item.userName && item.userName.toLowerCase().includes(keyword))
  )
})

const sessionsTotal = computed(() => filteredSessionList.value.length)

const pagedSessionList = computed(() => {
  const start = (sessionParams.pageNum - 1) * sessionParams.pageSize
  const end = start + sessionParams.pageSize
  return filteredSessionList.value.slice(start, end)
})

watch(searchKeyword, () => {
  sessionParams.pageNum = 1
})

const formatNumber = (num: number) => {
  if (!num) return '0'
  if (num >= 1000000) return `${(num / 1000000).toFixed(1)}M`
  if (num >= 10000) return `${(num / 1000).toFixed(1)}K`
  return num.toLocaleString('zh-CN')
}

const formatCost = (cost: number) => {
  if (!cost) return '0.0000元'
  if (cost < 0.001) return '< 0.001元'
  return `${cost.toFixed(4)}元`
}

const refreshChart = () => {
  renderChart()
  ElMessage.success('图表已刷新')
}

const getSessionList = async () => {
  sessionsLoading.value = true
  try {
    const { data } = await getUserSessions()
    sessionList.value = data || []
  } catch (error) {
    console.error('获取会话列表失败:', error)
    ElMessage.error('获取会话列表失败')
  } finally {
    sessionsLoading.value = false
  }
}

const openSessionDetail = (row: AiChatSession) => {
  currentSession.value = row
  activeTab.value = 'detail'
  loadSessionMessages(row.sessionId)
}

const handleSessionClick = (row: AiChatSession) => {
  openSessionDetail(row)
}

const viewSessionDetail = (row: AiChatSession) => {
  openSessionDetail(row)
}

const loadSessionMessages = async (sessionId: string) => {
  messagesLoading.value = true
  try {
    const { data } = await getChatHistory(sessionId)
    const messages: MessageBubble[] = []

    let totalTokens = 0
    let totalCost = 0

    data?.forEach((item: AiChatMessage) => {
      // 累加 Token 和费用
      if (item.totalTokens) {
        totalTokens += item.totalTokens
      }
      if (item.cost) {
        totalCost += item.cost
      }

      if (item.question) {
        messages.push({
          role: 'user',
          content: item.question,
          time: item.messageTime,
          tokens: item.promptTokens,
          cost: item.cost
        })
      }

      if (item.answer) {
        messages.push({
          role: 'assistant',
          content: item.answer,
          time: item.messageTime,
          tokens: item.completionTokens,
          cost: item.cost
        })
      }
    })

    messageList.value = messages

    // 更新当前会话的统计数据
    if (currentSession.value) {
      currentSession.value.totalTokens = totalTokens
      currentSession.value.totalCost = totalCost
    }

    // 同时也更新 sessionList 中对应会话的统计数据，保持一致性
    const sessionIndex = sessionList.value.findIndex(s => s.sessionId === sessionId)
    if (sessionIndex !== -1) {
      sessionList.value[sessionIndex].totalTokens = totalTokens
      sessionList.value[sessionIndex].totalCost = totalCost
    }

  } catch (error) {
    console.error('获取会话消息失败:', error)
    ElMessage.error('获取会话消息失败')
  } finally {
    messagesLoading.value = false
  }
}

const getTableList = async () => {
  try {
    const { data } = await listTables()
    tableList.value = data || []
    if (tableList.value.length > 0 && !statsParams.tableName) {
      statsParams.tableName = tableList.value[0]
    }
  } catch (error) {
    console.error('获取表列表失败:', error)
    ElMessage.error('获取表列表失败')
  }
}

const loadStats = async () => {
  if (statsParams.startTime && statsParams.endTime && statsParams.startTime > statsParams.endTime) {
    ElMessage.warning('开始时间不能晚于结束时间')
    return
  }

  statsLoading.value = true
  try {
    const { data } = await getTokenStats({
      tableName: statsParams.tableName,
      startTime: statsParams.startTime,
      endTime: statsParams.endTime
    })

    dailyStats.value = data || []

    let totalTokens = 0
    let totalCost = 0
    let totalCalls = 0

    dailyStats.value.forEach(day => {
      totalTokens += day.total_tokens || 0
      totalCost += day.total_cost || 0
      totalCalls += day.call_count || 1
    })

    totalStats.totalTokens = totalTokens
    totalStats.totalCost = totalCost
    totalStats.totalCalls = totalCalls
    totalStats.avgTokens = totalCalls > 0 ? Math.round(totalTokens / totalCalls) : 0

    await nextTick()
    renderChart()
    ElMessage.success('统计数据加载成功')
  } catch (error) {
    console.error('加载统计数据失败:', error)
    ElMessage.error('加载统计数据失败')
  } finally {
    statsLoading.value = false
  }
}

const renderChart = () => {
  if (!tokenChartRef.value) return

  if (!tokenChart) {
    tokenChart = echarts.init(tokenChartRef.value, undefined, {
      renderer: 'canvas',
      useDirtyRect: false
    })
  }

  const dates = dailyStats.value.map(item => item.date)
  const tokens = dailyStats.value.map(item => item.total_tokens || 0)
  const costs = dailyStats.value.map(item => Number(((item.total_cost || 0) * 1000).toFixed(4)))

  tokenChart.setOption({
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(10, 18, 33, 0.88)',
      borderWidth: 0,
      textStyle: { color: '#ffffff' },
      padding: [12, 16],
      borderRadius: 12
    },
    legend: {
      data: ['Token使用量', '费用(分)'],
      top: 8,
      itemGap: 24,
      textStyle: {
        color: '#5b6475',
        fontSize: 13
      }
    },
    grid: {
      containLabel: true,
      left: 20,
      right: 20,
      top: 70,
      bottom: 30
    },
    xAxis: {
      type: 'category',
      data: dates,
      boundaryGap: false,
      axisLine: {
        lineStyle: { color: '#d8dfeb' }
      },
      axisTick: { show: false },
      axisLabel: {
        color: '#6b7485',
        margin: 14
      }
    },
    yAxis: [
      {
        type: 'value',
        name: 'Token数',
        nameTextStyle: {
          color: '#6b7485',
          padding: [0, 0, 8, 0]
        },
        axisLabel: { color: '#6b7485' },
        splitLine: {
          lineStyle: {
            color: '#eef2f8',
            type: 'dashed'
          }
        }
      },
      {
        type: 'value',
        name: '费用(分)',
        nameTextStyle: {
          color: '#6b7485',
          padding: [0, 0, 8, 0]
        },
        axisLabel: { color: '#6b7485' },
        splitLine: { show: false }
      }
    ],
    series: [
      {
        name: 'Token使用量',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 7,
        data: tokens,
        lineStyle: {
          width: 3,
          color: '#5b8cff'
        },
        itemStyle: {
          color: '#5b8cff',
          borderColor: '#ffffff',
          borderWidth: 2
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(91, 140, 255, 0.28)' },
            { offset: 1, color: 'rgba(91, 140, 255, 0.02)' }
          ])
        },
        emphasis: {
          focus: 'series'
        }
      },
      {
        name: '费用(分)',
        type: 'bar',
        yAxisIndex: 1,
        barWidth: 18,
        data: costs,
        itemStyle: {
          borderRadius: [10, 10, 0, 0],
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#f6b73c' },
            { offset: 1, color: '#ff8a4c' }
          ])
        }
      }
    ]
  })
}

const resetStats = () => {
  statsParams.tableName = tableList.value[0] || ''
  statsParams.startTime = ''
  statsParams.endTime = ''
  loadStats()
  ElMessage.info('查询条件已重置')
}

const handleTabClick = (tab: TabsPaneContext) => {
  if (tab.paneName === 'stats' && dailyStats.value.length === 0) {
    loadStats()
  }

  if (tab.paneName === 'stats' && dailyStats.value.length > 0) {
    nextTick(() => tokenChart?.resize())
  }
}

onMounted(() => {
  getSessionList()
  getTableList()
  window.addEventListener('resize', chartResizeHandler)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', chartResizeHandler)
  tokenChart?.dispose()
  tokenChart = null
})
</script>

<style scoped>
.app-shell {
  min-height: calc(100vh - 40px);
  padding: 24px;
  background:
      radial-gradient(circle at top left, rgba(91, 140, 255, 0.18), transparent 32%),
      radial-gradient(circle at top right, rgba(129, 230, 217, 0.16), transparent 28%),
      linear-gradient(180deg, #f4f7fb 0%, #eef3f9 100%);
}

.hero-section {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 20px;
  padding: 28px 32px;
  border-radius: 24px;
  background: linear-gradient(135deg, rgba(16, 24, 40, 0.95), rgba(45, 63, 106, 0.92));
  box-shadow: 0 20px 50px rgba(23, 31, 56, 0.18);
  overflow: hidden;
  position: relative;
}

.hero-section::after {
  content: '';
  position: absolute;
  right: -40px;
  top: -40px;
  width: 220px;
  height: 220px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.16), rgba(255, 255, 255, 0));
}

.hero-content,
.hero-metrics {
  position: relative;
  z-index: 1;
}

.hero-badge {
  display: inline-flex;
  align-items: center;
  padding: 6px 12px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.12);
  color: #d6e4ff;
  font-size: 12px;
  letter-spacing: 0.08em;
}

.hero-title {
  margin: 14px 0 10px;
  font-size: 30px;
  font-weight: 700;
  color: #ffffff;
}

.hero-desc {
  max-width: 620px;
  margin: 0;
  color: rgba(255, 255, 255, 0.72);
  line-height: 1.75;
}

.hero-metrics {
  display: grid;
  grid-template-columns: repeat(2, minmax(180px, 1fr));
  gap: 14px;
  min-width: 360px;
}

.hero-metric-card {
  padding: 18px 20px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.12);
  backdrop-filter: blur(8px);
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.hero-metric-label {
  display: block;
  margin-bottom: 8px;
  color: rgba(255, 255, 255, 0.66);
  font-size: 13px;
}

.hero-metric-value {
  display: block;
  color: #ffffff;
  font-size: 22px;
  font-weight: 700;
}

.ellipsis-text {
  max-width: 220px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.dashboard-tabs :deep(.el-tabs__header) {
  margin-bottom: 16px;
}

.dashboard-tabs :deep(.el-tabs__nav-wrap) {
  padding: 8px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.72);
  box-shadow: inset 0 0 0 1px rgba(131, 145, 162, 0.12);
}

.dashboard-tabs :deep(.el-tabs__nav) {
  border: none;
  gap: 8px;
}

.dashboard-tabs :deep(.el-tabs__item) {
  height: 42px;
  padding: 0 20px;
  border: none !important;
  border-radius: 14px;
  color: #5c667a;
  font-weight: 600;
  transition: all 0.25s ease;
}

.dashboard-tabs :deep(.el-tabs__item.is-active) {
  color: #ffffff;
  background: linear-gradient(135deg, #5b8cff, #7a5cff);
  box-shadow: 0 12px 24px rgba(91, 140, 255, 0.26);
}

.dashboard-tabs :deep(.el-tab-pane) {
  padding: 0;
}

.panel-card {
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.82);
  border: 1px solid rgba(213, 220, 232, 0.7);
  box-shadow: 0 18px 40px rgba(17, 24, 39, 0.06);
  backdrop-filter: blur(10px);
}

.panel-toolbar,
.detail-card-head,
.chart-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.panel-toolbar {
  padding: 24px 24px 18px;
}

.panel-title {
  color: #1f2a44;
  font-size: 18px;
  font-weight: 700;
  line-height: 1.2;
}

.panel-subtitle {
  margin-top: 6px;
  color: #7c8798;
  font-size: 13px;
}

.toolbar-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.search-input {
  width: 320px;
}

.toolbar-btn,
.solid-btn {
  height: 40px;
  border-radius: 12px;
}

.session-overview {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  padding: 0 24px 18px;
}

.overview-chip {
  min-width: 120px;
  padding: 12px 16px;
  border-radius: 16px;
  background: linear-gradient(180deg, #ffffff, #f5f8fd);
  border: 1px solid #e9eef6;
}

.overview-chip span {
  display: block;
  margin-bottom: 6px;
  color: #7a8495;
  font-size: 12px;
}

.overview-chip strong {
  color: #1f2a44;
  font-size: 18px;
}

.session-table {
  margin: 0 24px 24px;
  border-radius: 18px;
  overflow: hidden;
  --el-table-border-color: #edf2f8;
  --el-table-header-bg-color: #f7faff;
  --el-table-row-hover-bg-color: #f2f7ff;
}

.session-table :deep(th.el-table__cell) {
  color: #334155;
  font-weight: 700;
}

.session-table :deep(.el-table__cell) {
  padding: 16px 0;
}

.session-id-cell {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.session-id-title {
  color: #1e293b;
  font-weight: 600;
  line-height: 1.4;
}

.session-id-sub {
  color: #94a3b8;
  font-size: 12px;
}

.user-cell,
.time-cell {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: #475569;
}

.user-cell-icon {
  color: #5b8cff;
}

.metric-pill {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 44px;
  padding: 6px 12px;
  border-radius: 999px;
  font-weight: 700;
}

.primary-pill {
  background: rgba(91, 140, 255, 0.1);
  color: #3b73ff;
}

.action-btn {
  font-weight: 600;
}

.pagination-container {
  display: flex;
  justify-content: center;
  padding: 0 24px 24px;
}

.detail-layout {
  display: grid;
  grid-template-columns: 320px minmax(0, 1fr);
  gap: 20px;
}

.detail-side,
.detail-main,
.filter-card,
.chart-panel,
.table-panel {
  padding: 24px;
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
  margin-top: 22px;
}

.summary-item {
  padding: 16px;
  border-radius: 18px;
  background: linear-gradient(180deg, #ffffff, #f7faff);
  border: 1px solid #edf2f8;
}

.summary-item-wide {
  grid-column: span 2;
}

.summary-label {
  display: block;
  margin-bottom: 10px;
  color: #7b8798;
  font-size: 12px;
}

.summary-value {
  color: #1f2a44;
  font-size: 15px;
  font-weight: 700;
  line-height: 1.6;
}

.break-all {
  word-break: break-all;
}

.accent-primary {
  color: #5b8cff;
}

.accent-info {
  color: #06b6d4;
}

.accent-warning {
  color: #f59e0b;
}

.message-list {
  margin-top: 22px;
  max-height: 760px;
  overflow-y: auto;
  padding: 6px;
}

.message-item {
  display: flex;
  gap: 14px;
  margin-bottom: 22px;
}

.message-avatar-wrap {
  flex-shrink: 0;
}

.message-avatar {
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.08);
}

.message-bubble-wrap {
  max-width: min(74%, 860px);
}

.message-meta {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
  color: #7c8798;
  font-size: 12px;
}

.message-role {
  padding: 4px 10px;
  border-radius: 999px;
  font-weight: 700;
}

.message-bubble {
  padding: 16px 18px;
  border-radius: 20px;
  line-height: 1.8;
  white-space: pre-wrap;
  word-break: break-word;
  box-shadow: 0 16px 30px rgba(18, 25, 38, 0.06);
}

.message-footer {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 10px;
}

.user-message {
  flex-direction: row-reverse;
}

.user-message .message-bubble-wrap {
  margin-left: auto;
}

.user-message .message-meta {
  justify-content: flex-end;
}

.user-message .message-role {
  color: #ffffff;
  background: rgba(91, 140, 255, 0.9);
}

.user-message .message-bubble {
  color: #ffffff;
  background: linear-gradient(135deg, #5b8cff, #6f7bf7);
  border-top-right-radius: 8px;
}

.assistant-message .message-role {
  color: #18a058;
  background: rgba(24, 160, 88, 0.12);
}

.assistant-message .message-bubble {
  color: #244362;
  background: linear-gradient(180deg, #ffffff, #f5fbf7);
  border: 1px solid #e8f5eb;
  border-top-left-radius: 8px;
}

.empty-state {
  padding: 72px 0;
}

.stats-layout {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.margin-bottom-20 {
  margin-bottom: 20px;
}

.stats-form {
  display: flex;
  flex-wrap: wrap;
  gap: 4px 0;
}

.stats-card-row {
  margin: 0 !important;
}

.stats-card {
  border: none;
  border-radius: 22px;
  overflow: hidden;
}

.stats-card :deep(.el-card__body) {
  padding: 0;
}

.stats-card-body {
  padding: 24px 22px;
  min-height: 154px;
  color: #ffffff;
}

.stats-card-icon {
  width: 52px;
  height: 52px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 16px;
  margin-bottom: 18px;
  font-size: 22px;
  background: rgba(255, 255, 255, 0.18);
}

.stats-card-label {
  font-size: 13px;
  opacity: 0.86;
}

.stats-card-value {
  margin-top: 10px;
  font-size: 28px;
  font-weight: 700;
  line-height: 1.25;
}

.stats-card-blue {
  background: linear-gradient(135deg, #4f7cff, #679dff);
}

.stats-card-gold {
  background: linear-gradient(135deg, #f59e0b, #f97316);
}

.stats-card-green {
  background: linear-gradient(135deg, #10b981, #34d399);
}

.stats-card-purple {
  background: linear-gradient(135deg, #7c3aed, #8b5cf6);
}

.chart-panel :deep(.el-card__header),
.table-panel :deep(.el-card__header) {
  padding: 0 0 20px;
  border-bottom: none;
}

.chart-panel :deep(.el-card__body),
.table-panel :deep(.el-card__body) {
  padding: 0;
}

.chart-container {
  width: 100%;
  height: 420px;
}

.daily-table {
  border-radius: 18px;
  overflow: hidden;
  --el-table-border-color: #edf2f8;
  --el-table-header-bg-color: #f7faff;
  --el-table-row-hover-bg-color: #f5f9ff;
}

.daily-table :deep(th.el-table__cell) {
  color: #334155;
  font-weight: 700;
}

.total-token {
  font-weight: 700;
  color: #4f7cff;
}

.total-cost {
  font-weight: 700;
  color: #f59e0b;
}

:deep(.el-input__wrapper),
:deep(.el-select__wrapper),
:deep(.el-textarea__inner),
:deep(.el-date-editor.el-input__wrapper) {
  min-height: 40px;
  border-radius: 12px;
  box-shadow: 0 0 0 1px #e7edf6 inset !important;
}

:deep(.el-button) {
  border-radius: 12px;
}

:deep(.el-tag) {
  border-radius: 999px;
}

@media (max-width: 1280px) {
  .hero-section {
    flex-direction: column;
    align-items: flex-start;
  }

  .hero-metrics {
    width: 100%;
    min-width: 0;
  }

  .detail-layout {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .app-shell {
    padding: 14px;
  }

  .hero-section {
    padding: 22px 18px;
    border-radius: 20px;
  }

  .hero-title {
    font-size: 24px;
  }

  .hero-metrics {
    grid-template-columns: 1fr;
  }

  .panel-toolbar,
  .detail-card-head,
  .chart-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .toolbar-actions {
    width: 100%;
    flex-direction: column;
    align-items: stretch;
  }

  .search-input {
    width: 100%;
  }

  .session-table {
    margin: 0 14px 20px;
  }

  .pagination-container,
  .session-overview {
    padding-left: 14px;
    padding-right: 14px;
  }

  .detail-side,
  .detail-main,
  .filter-card,
  .chart-panel,
  .table-panel {
    padding: 18px;
  }

  .summary-grid {
    grid-template-columns: 1fr;
  }

  .summary-item-wide {
    grid-column: span 1;
  }

  .message-bubble-wrap {
    max-width: calc(100% - 54px);
  }

  .chart-container {
    height: 320px;
  }
}
</style>