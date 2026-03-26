<template>
  <div class="app-container elegant-bg">
    <div class="elegant-card search-card">
      <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="80px" class="elegant-form">
        <el-form-item label="助手名称" prop="assistantName">
          <el-input
              v-model="queryParams.assistantName"
              placeholder="请输入助手名称"
              clearable
              class="custom-input"
              @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="助手编码" prop="assistantCode">
          <el-input
              v-model="queryParams.assistantCode"
              placeholder="请输入助手编码"
              clearable
              class="custom-input"
              @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="状态" prop="enabled">
          <el-select
              v-model="queryParams.enabled"
              placeholder="状态"
              clearable
              class="custom-input"
              style="width: 120px"
          >
            <el-option label="启用" value="0" />
            <el-option label="停用" value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" class="btn-gradient" @click="handleQuery">搜索</el-button>
          <el-button icon="Refresh" class="btn-ghost" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="elegant-card content-card">
      <el-row :gutter="10" class="toolbar-row" style="margin-bottom: 16px;">
        <el-col :span="1.5">
          <el-button
              type="primary"
              icon="Plus"
              class="btn-gradient-light"
              @click="handleAdd"
              v-hasPermi="['ai:assistant:add']"
          >创建新助手</el-button>
        </el-col>
        <el-col :span="1.5">
          <el-button
              type="warning"
              plain
              icon="Download"
              @click="handleExport"
              v-hasPermi="['ai:assistant:export']"
          >导出记录</el-button>
        </el-col>
        <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
      </el-row>

      <el-table
          v-loading="loading"
          :data="assistantList"
          @selection-change="handleSelectionChange"
          class="elegant-table"
          :header-cell-style="{ background: '#f8fafc', color: '#475569', fontWeight: '600' }"
      >
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="助手信息" min-width="180">
          <template #default="scope">
            <div class="flex-col-cell">
              <span class="main-text">{{ scope.row.assistantName }}</span>
              <span class="sub-text">{{ scope.row.assistantCode }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="模型/配置" min-width="180">
          <template #default="scope">
            <div class="flex-col-cell">
              <span class="tag-text blue-tag">{{ scope.row.model?.modelName }}</span>
              <span class="sub-text italic"><el-icon><Connection /></el-icon> {{ scope.row.apiConfig?.configName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="运行参数" align="center" width="180">
          <template #default="scope">
            <div class="param-group">
              <el-tooltip content="温度 (Temperature)">
                <span class="param-item">
                  <el-icon><Odometer /></el-icon> {{ scope.row.temperature }}
                </span>
              </el-tooltip>
              <el-divider direction="vertical" />
              <el-tooltip content="最大 Token (Max Tokens)">
                <span class="param-item">
                  <el-icon><Cpu /></el-icon> {{ scope.row.maxTokens }}
                </span>
              </el-tooltip>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="运行状态" align="center" width="100">
          <template #default="scope">
            <el-tag
                :type="scope.row.enabled === '0' ? 'success' : 'info'"
                :class="['status-tag', scope.row.enabled === '0' ? 'is-active' : 'is-disabled']"
                effect="plain"
                round
            >
              {{ scope.row.enabled === '0' ? '运行中' : '已停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" prop="createTime" align="center" width="160" />
        <el-table-column label="操作" align="center" width="150" fixed="right">
          <template #default="scope">
            <el-button
                link
                type="primary"
                icon="Edit"
                class="action-btn"
                @click="handleUpdate(scope.row)"
                v-hasPermi="['ai:assistant:edit']"
            >编辑</el-button>
            <el-button
                link
                type="danger"
                icon="Delete"
                class="action-btn action-btn-danger"
                @click="handleDelete(scope.row)"
                v-hasPermi="['ai:assistant:remove']"
            >删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <pagination
            v-show="total > 0"
            :total="total"
            v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize"
            @pagination="getList"
        />
      </div>
    </div>

    <el-dialog
        :title="dialogTitle"
        v-model="dialogVisible"
        width="760px"
        @close="handleDialogClose"
        class="elegant-dialog assistant-dialog"
    >
      <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          class="dialog-form"
      >
        <el-row :gutter="30">
          <el-col :span="12">
            <el-form-item label="助手名称" prop="assistantName">
              <el-input v-model="form.assistantName" placeholder="例如：智能编程导师" maxlength="100" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="助手编码" prop="assistantCode">
              <el-input v-model="form.assistantCode" placeholder="unique_assistant_id" maxlength="50" />
              <div class="form-tip">用于 API 调用的唯一标识符</div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="30">
          <el-col :span="12">
            <el-form-item label="关联模型" prop="modelId">
              <el-select v-model="form.modelId" placeholder="选择对话底层模型" style="width: 100%" @change="handleModelChange">
                <el-option
                    v-for="item in modelList"
                    :key="item.id"
                    :label="`${item.modelName} (${item.modelCode})`"
                    :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="API 配置接口" prop="apiConfigId">
              <el-select v-model="form.apiConfigId" placeholder="选择请求端点" style="width: 100%">
                <el-option
                    v-for="item in apiConfigList"
                    :key="item.id"
                    :label="item.configName"
                    :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="系统设定 (System Prompt)" prop="promptTemplate">
          <el-input
              v-model="form.promptTemplate"
              type="textarea"
              :rows="4"
              placeholder="你是一个专业的架构师，请用简洁的语言回答..."
          />
          <div class="form-tip">Prompt 将作为角色的核心指令（System Message）注入对话。</div>
        </el-form-item>

        <el-form-item label="欢迎语" prop="welcomeMsg">
          <el-input v-model="form.welcomeMsg" placeholder="你好！我是你的 AI 助手，有什么可以帮你的吗？" />
        </el-form-item>

        <div class="param-card">
          <el-row :gutter="40">
            <el-col :span="14">
              <el-form-item label="创造力温度 (Temperature)" prop="temperature">
                <el-slider
                    v-model="form.temperature"
                    :min="0"
                    :max="1.5"
                    :step="0.1"
                    show-stops
                    class="custom-slider"
                />
                <div class="flex justify-between text-xs text-slate-400 mt-1">
                  高=创意随机，低=严谨确定。推荐0.7
                </div>
              </el-form-item>
            </el-col>
            <el-col :span="10">
              <el-form-item label="最大响应长度" prop="maxTokens">
                <el-input-number
                    v-model="form.maxTokens"
                    :min="1"
                    :max="32000"
                    controls-position="right"
                    style="width: 100%"
                />
              </el-form-item>
            </el-col>
          </el-row>
        </div>

        <el-form-item label="发布状态" prop="enabled">
          <el-radio-group v-model="form.enabled" class="custom-radio">
            <el-radio value="0" border>即刻上线</el-radio>
            <el-radio value="1" border>暂存草稿</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel" class="btn-ghost">暂不保存</el-button>
          <el-button type="primary" @click="submitForm" :loading="submitLoading" class="btn-gradient">
            完成配置并发布
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { Connection, Odometer, Cpu } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox, FormInstance, FormRules } from 'element-plus'
import { listAssistant, addAssistant, updateAssistant, updateAssistantStatus, delAssistant, exportAssistant } from '@/api/ai/assistant'
import { getAllModels } from '@/api/ai/model'
import { getAllApiConfigs } from '@/api/ai/apiconfig'
import type { AiAssistant, AssistantQueryParams, AiModel, AiApiConfig } from '@/types/api/ai/assistant'

// ==================== 状态定义 ====================
const loading = ref(false)
const submitLoading = ref(false)
const showSearch = ref(true)
const multiple = ref(false)
const total = ref(0)
const assistantList = ref<AiAssistant[]>([])
const modelList = ref<AiModel[]>([])
const apiConfigList = ref<AiApiConfig[]>([])
const dialogVisible = ref(false)
const dialogTitle = ref('')

// 查询参数
const queryParams = reactive<AssistantQueryParams>({
  assistantName: '',
  assistantCode: '',
  enabled: '',
  pageNum: 1,
  pageSize: 10
})

// 表单数据
const form = reactive<AiAssistant>({
  assistantName: '',
  assistantCode: '',
  enabled: '0',
  promptTemplate: '',
  modelId: undefined,
  apiConfigId: undefined,
  maxTokens: 2000,
  temperature: 0.7,
  welcomeMsg: ''
})

const ids = ref<number[]>([])
const formRef = ref<FormInstance>()
const queryRef = ref()

// ==================== 表单验证 ====================
const rules = reactive<FormRules<AiAssistant>>({
  assistantName: [{ required: true, message: '请输入助手名称', trigger: 'blur' }],
  assistantCode: [{ required: true, message: '请输入助手编码', trigger: 'blur' }, { pattern: /^[a-zA-Z0-9_]+$/, message: '仅限英文/数字/下划线', trigger: 'blur' }],
  modelId: [{ required: true, message: '请选择模型', trigger: 'change' }],
  apiConfigId: [{ required: true, message: '请选择接口配置', trigger: 'change' }]
})

// ==================== 接口方法 ====================
const getModelList = async () => { modelList.value = (await getAllModels())?.rows || [] }
const getApiConfigList = async () => { apiConfigList.value = (await getAllApiConfigs())?.rows || [] }
const getList = async () => {
  loading.value = true
  try {
    const data = await listAssistant(queryParams)
    assistantList.value = data?.rows || []
    total.value = data?.total || 0
  } finally {
    loading.value = false
  }
}

const handleQuery = () => { queryParams.pageNum = 1; getList() }
const resetQuery = () => { queryRef.value?.resetFields(); handleQuery() }
const handleSelectionChange = (selection: AiAssistant[]) => { ids.value = selection.map(i => i.id!); multiple.value = !selection.length }

const handleStatusChange = async (row: AiAssistant) => {
  try {
    await updateAssistantStatus(row.id!, row.enabled)
    ElMessage.success(`状态已切换`)
  } catch {
    row.enabled = row.enabled === '0' ? '1' : '0'
  }
}

const handleAdd = () => { resetForm(); dialogTitle.value = '配置新助手'; dialogVisible.value = true }
const handleUpdate = (row: AiAssistant) => { resetForm(); dialogTitle.value = '编辑助手配置'; Object.assign(form, row); dialogVisible.value = true }

const handleDelete = (row?: AiAssistant) => {
  const deleteIds = row ? [row.id!] : ids.value
  ElMessageBox.confirm('确定要移除该助手吗？移除后相关对话路由将失效。', '安全提示', {
    type: 'warning',
    confirmButtonText: '确定移除',
    customClass: 'elegant-message-box'
  }).then(async () => {
    await delAssistant(deleteIds)
    ElMessage.success('移除成功')
    getList()
  })
}

const handleExport = async () => {
  const res = await exportAssistant(queryParams)
  const link = document.createElement('a')
  link.href = URL.createObjectURL(new Blob([res.data]))
  link.download = `Assistant_Export_${Date.now()}.xlsx`
  link.click()
}

const handleModelChange = (val: number) => {
  // 模型切换逻辑...
}

const resetForm = () => {
  formRef.value?.resetFields()
  Object.assign(form, { id: undefined, enabled: '0', maxTokens: 2000, temperature: 0.7 })
}

const submitForm = async () => {
  await formRef.value?.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        form.id ? await updateAssistant(form) : await addAssistant(form)
        ElMessage.success('保存成功')
        dialogVisible.value = false
        getList()
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const cancel = () => { dialogVisible.value = false }

onMounted(() => { getModelList(); getApiConfigList(); getList() })
</script>

<style scoped>
/* 复用 API 配置页面的优雅背景与卡片基础样式 */
.elegant-bg { background-color: #f1f5f9; min-height: calc(100vh - 84px); padding: 20px; }
.elegant-card {
  background: #ffffff; border-radius: 12px;
  box-shadow: 0 4px 16px rgba(148, 163, 184, 0.08);
  border: 1px solid rgba(226, 232, 240, 0.8);
  margin-bottom: 16px; padding: 20px;
}

/* 表格增强 */
.flex-col-cell { display: flex; flex-direction: column; gap: 4px; }
.main-text { font-weight: 600; color: #1e293b; font-size: 14px; }
.sub-text { font-size: 12px; color: #94a3b8; font-family: monospace; }
.tag-text { font-size: 12px; padding: 2px 8px; border-radius: 4px; width: fit-content; }
.blue-tag { background: #eff6ff; color: #3b82f6; border: 1px solid #dbeafe; }

.param-group { display: flex; align-items: center; justify-content: center; gap: 8px; color: #64748b; font-size: 13px; }
.param-item { display: flex; align-items: center; gap: 4px; }

/* 按钮美化 */
.btn-gradient { background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%); border: none; color: white; box-shadow: 0 4px 10px rgba(59, 130, 246, 0.3); }
.btn-gradient-light {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  border: none;
  color: white;
  box-shadow: 0 4px 10px rgba(16, 185, 129, 0.2);
}
.btn-gradient-light:hover {
  background: linear-gradient(135deg, #34d399 0%, #10b981 100%);
  color: white;
  box-shadow: 0 6px 14px rgba(16, 185, 129, 0.3);
  transform: translateY(-1px);
}
.btn-ghost { border: 1px solid #cbd5e1; color: #475569; }

/* 弹窗特有样式 */
:deep(.assistant-dialog .el-dialog__body) { padding-top: 10px; }
.param-card {
  background: #f8fafc; border-radius: 10px; padding: 20px;
  margin: 20px 0; border: 1px solid #f1f5f9;
}
.form-tip { font-size: 12px; color: #94a3b8; margin-top: 4px; }

/* 单选框美化 */
.custom-radio .el-radio { border-radius: 8px; transition: all 0.3s; }
.custom-radio .el-radio.is-bordered.is-checked { background: #eff6ff; }
</style>