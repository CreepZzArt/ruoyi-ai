<template>
  <div class="app-container home">
    <el-row :gutter="20">
      <el-col :sm="24" :lg="12" style="padding-left: 20px">
        <h2 class="welcome-title">智能助手管理平台</h2>
        <p class="subtitle">
          基于 RuoYi 框架的企业级 AI 助手管理系统，统一管理多家 AI 厂商，
          实现模型配置、API 密钥轮询、对话计费、流量控制等核心功能。
        </p>

        <!-- 核心指标 -->
        <el-row :gutter="20" class="stats-row">
          <el-col :span="8">
            <div class="stat-card">
              <div class="stat-number">5+</div>
              <div class="stat-label">核心模块</div>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="stat-card">
              <div class="stat-number">∞</div>
              <div class="stat-label">AI 对话</div>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="stat-card">
              <div class="stat-number">实时</div>
              <div class="stat-label">流式输出</div>
            </div>
          </el-col>
        </el-row>

        <div class="info-section">
          <h3>✨ 核心特性</h3>
          <ul class="feature-list">
            <li><el-icon><Check /></el-icon> 多厂商接入 - 支持 DeepSeek、OpenAI 等主流 AI 厂商</li>
            <li><el-icon><ChatDotRound /></el-icon> 流式对话 - SSE 技术实现逐字输出，体验更流畅</li>
            <li><el-icon><Coin /></el-icon> 精确计费 - 基于 Token 的自动费用计算，成本透明可控</li>
            <li><el-icon><Refresh /></el-icon> 多 Key 轮询 - 支持多 API 密钥配置，自动加权轮询</li>
            <li><el-icon><DataAnalysis /></el-icon> 完整监控 - 调用次数、Token 消耗、费用统计，数据一目了然</li>
            <li><el-icon><Lock /></el-icon> 安全可靠 - API 密钥加密存储，权限控制完善</li>
          </ul>
        </div>

        <div class="info-section">
          <h3>📊 技术栈</h3>
          <el-row :gutter="20">
            <el-col :span="12">
              <h4>后端技术</h4>
              <ul class="tech-list">
                <li>Java 17+ / Spring Boot 4.0.3</li>
                <li>Spring Security + JWT</li>
                <li>MyBatis + MySQL</li>
                <li>Redis + Caffeine 多级缓存</li>
                <li>Jasypt 加密工具</li>
                <li>SSE 流式输出</li>
              </ul>
            </el-col>
            <el-col :span="12">
              <h4>前端技术</h4>
              <ul class="tech-list">
                <li>Vue 3 + TypeScript</li>
                <li>Element Plus UI 组件库</li>
                <li>ECharts 图表库</li>
                <li>markdown-it Markdown 渲染</li>
                <li>Axios 请求封装</li>
              </ul>
            </el-col>
          </el-row>
        </div>

        <div class="action-buttons">
          <el-button type="primary" size="large" @click="goToAiChat">
            <el-icon><ChatDotRound /></el-icon>
            开始对话
          </el-button>
          <el-button size="large" @click="goToAssistant">
            <el-icon><Setting /></el-icon>
            管理助手
          </el-button>
          <el-button size="large" @click="goToGithub">
            <el-icon><Star /></el-icon>
            Gitee
          </el-button>
        </div>
      </el-col>

      <el-col :sm="24" :lg="12" style="padding-left: 50px">
        <el-card class="feature-card">
          <template #header>
            <div class="card-header">
              <span>🚀 快速开始</span>
            </div>
          </template>
          <div class="quick-start">
            <h4>1. 配置厂商</h4>
            <p>添加 AI 服务提供商（如 DeepSeek、OpenAI）</p>
            <el-tag size="small">示例: deepseek-chat</el-tag>

            <h4 style="margin-top: 16px">2. 配置 API 密钥</h4>
            <p>添加 API 密钥，支持多 Key 轮询和限流</p>
            <el-tag size="small">密钥自动加密存储</el-tag>

            <h4 style="margin-top: 16px">3. 创建助手</h4>
            <p>绑定模型和 API 配置，设置系统提示词</p>
            <el-tag size="small">支持温度、最大 Token 调节</el-tag>

            <h4 style="margin-top: 16px">4. 开始对话</h4>
            <p>实时流式对话，体验 AI 智能问答</p>
            <el-tag size="small">支持 Markdown 渲染</el-tag>
          </div>
        </el-card>

        <el-card class="feature-card" style="margin-top: 20px">
          <template #header>
            <div class="card-header">
              <span>📈 系统统计</span>
            </div>
          </template>
          <div class="stats-info">
            <el-row :gutter="20">
              <el-col :span="12">
                <div class="stat-item">
                  <div class="stat-value">0</div>
                  <div class="stat-label">总调用次数</div>
                </div>
              </el-col>
              <el-col :span="12">
                <div class="stat-item">
                  <div class="stat-value">0</div>
                  <div class="stat-label">总 Token 消耗</div>
                </div>
              </el-col>
            </el-row>
            <el-row :gutter="20" style="margin-top: 16px">
              <el-col :span="12">
                <div class="stat-item">
                  <div class="stat-value">0元</div>
                  <div class="stat-label">总费用</div>
                </div>
              </el-col>
              <el-col :span="12">
                <div class="stat-item">
                  <div class="stat-value">0</div>
                  <div class="stat-label">已配置模型</div>
                </div>
              </el-col>
            </el-row>
          </div>
        </el-card>

        <el-card class="feature-card" style="margin-top: 20px">
          <template #header>
            <div class="card-header">
              <span>📝 更新日志</span>
            </div>
          </template>
          <el-collapse accordion>
            <el-collapse-item title="v1.0.0 - 2026-03-24">
              <ol>
                <li>🎉 智能助手管理平台正式发布</li>
                <li>🤖 支持 DeepSeek、OpenAI 多厂商接入</li>
                <li>💬 实现 SSE 流式对话，逐字输出</li>
                <li>💰 基于 Token 的自动费用计算</li>
                <li>🔄 多 API 密钥轮询，提高可用性</li>
                <li>⚡ Caffeine + Redis 多级缓存</li>
                <li>📊 完整的统计报表和监控</li>
                <li>🎨 开箱即用的后台管理页面</li>
              </ol>
            </el-collapse-item>
          </el-collapse>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { Check, ChatDotRound, Coin, Refresh, DataAnalysis, Lock, Setting, Star } from '@element-plus/icons-vue'

const router = useRouter()

// 页面跳转
const goToAiChat = () => {
  router.push('/ai/chat')
}

const goToAssistant = () => {
  router.push('/ai/assistant')
}

const goToGithub = () => {
  window.open('https://gitee.com/creepzzart/ruoyi-ai', '_blank')
}
</script>

<style scoped lang="scss">
.home {
  padding: 24px;

  .welcome-title {
    font-size: 32px;
    font-weight: 600;
    background: linear-gradient(135deg, #409EFF, #67C23A);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
    margin-bottom: 16px;
  }

  .subtitle {
    font-size: 16px;
    color: #606266;
    line-height: 1.6;
    margin-bottom: 32px;
  }

  .stats-row {
    margin-bottom: 32px;

    .stat-card {
      text-align: center;
      padding: 16px;
      background: #f5f7fa;
      border-radius: 12px;

      .stat-number {
        font-size: 28px;
        font-weight: bold;
        color: #409EFF;
        line-height: 1.2;
      }

      .stat-label {
        font-size: 14px;
        color: #909399;
        margin-top: 8px;
      }
    }
  }

  .info-section {
    margin-bottom: 24px;

    h3 {
      font-size: 18px;
      font-weight: 600;
      margin-bottom: 16px;
      color: #303133;
    }

    h4 {
      font-size: 14px;
      font-weight: 600;
      margin: 8px 0;
      color: #409EFF;
    }

    .feature-list {
      list-style: none;
      padding: 0;

      li {
        display: flex;
        align-items: center;
        gap: 8px;
        padding: 8px 0;
        color: #606266;

        .el-icon {
          color: #67C23A;
          font-size: 16px;
        }
      }
    }

    .tech-list {
      list-style: none;
      padding: 0;

      li {
        padding: 6px 0;
        color: #606266;
        font-size: 13px;
      }
    }
  }

  .action-buttons {
    display: flex;
    gap: 16px;
    margin-top: 32px;

    .el-button {
      padding: 12px 24px;
      font-size: 16px;

      .el-icon {
        margin-right: 8px;
      }
    }
  }

  .feature-card {
    .card-header {
      font-weight: 600;
      color: #303133;
    }

    .quick-start {
      h4 {
        font-weight: 600;
        margin: 0 0 8px 0;
        color: #409EFF;
      }

      p {
        margin: 0 0 8px 0;
        color: #606266;
        font-size: 13px;
      }

      .el-tag {
        font-size: 12px;
      }
    }

    .stats-info {
      .stat-item {
        text-align: center;
        padding: 12px;
        background: #f5f7fa;
        border-radius: 8px;

        .stat-value {
          font-size: 24px;
          font-weight: bold;
          color: #409EFF;
        }

        .stat-label {
          font-size: 12px;
          color: #909399;
          margin-top: 4px;
        }
      }
    }

    ol {
      padding-left: 20px;
      margin: 0;

      li {
        padding: 4px 0;
        color: #606266;
        font-size: 13px;
      }
    }
  }
}

@media (max-width: 768px) {
  .home {
    padding: 16px;

    .action-buttons {
      flex-direction: column;

      .el-button {
        width: 100%;
      }
    }
  }
}
</style>