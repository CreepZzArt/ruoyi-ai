<template>
  <div class="app-container elegant-bg">
    <div class="elegant-card search-card">
      <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" class="elegant-form">
        <el-form-item label="模型搜索" prop="modelName">
          <el-input
              v-model="queryParams.modelName"
              placeholder="名称或名称片断"
              clearable
              class="custom-input"
              @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="所属厂商" prop="factoryId">
          <el-select v-model="queryParams.factoryId" placeholder="全部厂商" clearable style="width: 160px">
            <el-option
                v-for="item in factoryList"
                :key="item.id"
                :label="item.factoryName"
                :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="能力类型" prop="modelType">
          <el-select v-model="queryParams.modelType" placeholder="模型能力" clearable style="width: 120px">
            <el-option label="文本 (NLP)" value="1" />
            <el-option label="图像 (Vision)" value="2" />
            <el-option label="语音 (Audio)" value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" class="btn-gradient" @click="handleQuery">过滤</el-button>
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
              v-hasPermi="['ai:model:add']"
          >定义新模型</el-button>
        </el-col>
        <el-col :span="1.5">
          <el-button
              type="warning"
              plain
              icon="Download"
              @click="handleExport"
              v-hasPermi="['ai:model:export']"
          >导出清单</el-button>
        </el-col>
        <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
      </el-row>

      <el-table
          v-loading="loading"
          :data="modelList"
          @selection-change="handleSelectionChange"
          class="elegant-table"
          :header-cell-style="{ background: '#f8fafc', color: '#475569' }"
      >
        <el-table-column type="selection" width="55" align="center" />

        <el-table-column label="核心标识" min-width="200">
          <template #default="scope">
            <div class="model-info-cell">
              <span class="main-text">{{ scope.row.modelName }}</span>
              <span class="sub-text code-tag">{{ scope.row.modelCode }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="厂商与架构" width="160" align="center">
          <template #default="scope">
            <div class="flex-col-cell">
              <span class="factory-label">{{ scope.row.factory?.factoryName }}</span>
              <el-tag
                  size="small"
                  :type="scope.row.modelType === '1' ? '' : 'warning'"
                  effect="plain"
                  class="type-tag"
              >
                {{ getModelTypeText(scope.row.modelType) }}
              </el-tag>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="计费单价 (每1K Tokens)" min-width="180" align="center">
          <template #default="scope">
            <div class="price-container">
              <div class="price-item in">
                <span class="p-label">入</span>
                <span class="p-value">¥{{ formatPrice(scope.row.inputPrice) }}</span>
              </div>
              <div class="price-divider"></div>
              <div class="price-item out">
                <span class="p-label">出</span>
                <span class="p-value">¥{{ formatPrice(scope.row.outputPrice) }}</span>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="能力窗口" width="130" align="center">
          <template #default="scope">
            <div class="capability-cell">
              <el-icon class="icon-spin"><Compass /></el-icon>
              <span class="context-value">{{ formatNumber(scope.row.maxContext) }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="更新日期" prop="createTime" align="center" width="160">
          <template #default="scope">
            <span class="date-text">{{ scope.row.createTime?.substring(0, 10) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" align="center" width="140" fixed="right">
          <template #default="scope">
            <el-button link type="primary" class="action-btn" @click="handleUpdate(scope.row)">配置</el-button>
            <el-button link type="danger" class="action-btn action-btn-danger" @click="handleDelete(scope.row)">移除</el-button>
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
        width="650px"
        @close="handleDialogClose"
        class="elegant-dialog"
    >
      <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          class="dialog-form"
      >
        <el-row :gutter="25">
          <el-col :span="12">
            <el-form-item label="模型显示名称" prop="modelName">
              <el-input v-model="form.modelName" placeholder="如：GPT-4o (最新版)" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属底层厂商" prop="factoryId">
              <el-select v-model="form.factoryId" placeholder="选择厂商" style="width: 100%" @change="handleFactoryChange">
                <el-option
                    v-for="item in factoryList"
                    :key="item.id"
                    :label="item.factoryName"
                    :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="25">
          <el-col :span="12">
            <el-form-item label="API 模型编码" prop="modelCode">
              <el-input v-model="form.modelCode" placeholder="对应官方接口的 model 参数" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="模型模态" prop="modelType">
              <el-segmented v-model="form.modelType" :options="typeOptions" block />
            </el-form-item>
          </el-col>
        </el-row>

        <div class="param-card technical-specs">
          <h4 class="specs-title">性能与计费参数</h4>
          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="最大上下文" prop="maxContext">
                <el-input-number v-model="form.maxContext" :min="1" :step="1024" controls-position="right" style="width: 100%" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="输入单价 (¥)" prop="inputPrice">
                <el-input-number v-model="form.inputPrice" :min="0" :precision="6" controls-position="right" style="width: 100%" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="输出单价 (¥)" prop="outputPrice">
                <el-input-number v-model="form.outputPrice" :min="0" :precision="6" controls-position="right" style="width: 100%" />
              </el-form-item>
            </el-col>
          </el-row>
          <div class="specs-tip">价格单位为 1,000 Tokens 的人民币价格</div>
        </div>

        <el-form-item label="模型备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="填写该模型的能力特点或限制条件..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel" class="btn-ghost">暂存草稿</el-button>
          <el-button type="primary" @click="submitForm" :loading="submitLoading" class="btn-gradient">保存配置</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { Compass } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox, FormInstance, FormRules } from 'element-plus'
import { listModel, addModel, updateModel, delModel, exportModel } from '@/api/ai/model'
import { getAllFactory } from '@/api/ai/factory'
import type { AiModel, ModelQueryParams, AiFactory } from '@/types/api/ai/model'

// ==================== 状态管理 ====================
const loading = ref(false)
const submitLoading = ref(false)
const showSearch = ref(true)
const multiple = ref(false)
const total = ref(0)
const modelList = ref<AiModel[]>([])
const factoryList = ref<AiFactory[]>([])
const dialogVisible = ref(false)
const dialogTitle = ref('')

const typeOptions = [
  { label: '文本', value: '1' },
  { label: '图像', value: '2' },
  { label: '语音', value: '3' }
]

const queryParams = reactive<ModelQueryParams>({
  modelName: '',
  modelCode: '',
  factoryId: undefined,
  modelType: '',
  pageNum: 1,
  pageSize: 10
})

const form = reactive<AiModel>({
  modelName: '',
  modelCode: '',
  factoryId: undefined,
  modelType: '1',
  inputPrice: 0,
  outputPrice: 0,
  maxContext: 4096,
  status: '0',
  remark: ''
})

const ids = ref<number[]>([])
const formRef = ref<FormInstance>()
const queryRef = ref()

// ==================== 辅助方法 ====================
const formatPrice = (p: number) => p === 0 ? '0.00' : p.toFixed(5)
const formatNumber = (n: number) => n >= 1000 ? `${(n / 1024).toFixed(0)}K` : n
const getModelTypeText = (t: string) => ({ '1': '文本', '2': '图像', '3': '语音' }[t] || '未知')

// ==================== 核心逻辑 ====================
const getFactoryList = async () => { factoryList.value = (await getAllFactory())?.rows || [] }
const getList = async () => {
  loading.value = true
  try {
    const data = await listModel(queryParams)
    modelList.value = data?.rows || []
    total.value = data?.total || 0
  } finally {
    loading.value = false
  }
}

const handleQuery = () => { queryParams.pageNum = 1; getList() }
const resetQuery = () => { queryRef.value?.resetFields(); handleQuery() }
const handleSelectionChange = (s: AiModel[]) => { ids.value = s.map(i => i.id!); multiple.value = !s.length }

const handleAdd = () => { resetForm(); dialogTitle.value = '接入新模型元数据'; dialogVisible.value = true }
const handleUpdate = (row: AiModel) => { resetForm(); Object.assign(form, row); dialogTitle.value = '配置模型技术参数'; dialogVisible.value = true }

const handleDelete = (row?: AiModel) => {
  const deleteIds = row ? [row.id!] : ids.value
  ElMessageBox.confirm('确定要删除选中的模型定义吗？此操作不可逆。', '安全警告', {
    type: 'error',
    confirmButtonText: '立即删除'
  }).then(async () => {
    await delModel(deleteIds)
    ElMessage.success('操作成功')
    getList()
  })
}

const handleFactoryChange = (val: number) => {
  const factory = factoryList.value.find(f => f.id === val)
  if (factory?.factoryCode === 'openai' && !form.modelCode) {
    form.modelCode = 'gpt-4o'
    form.maxContext = 128000
  } else if (factory?.factoryCode === 'deepseek') {
    form.modelCode = 'deepseek-chat'
    form.maxContext = 32768
  }
}

const resetForm = () => {
  formRef.value?.resetFields()
  Object.assign(form, { id: undefined, modelType: '1', inputPrice: 0, outputPrice: 0, maxContext: 4096 })
}

const submitForm = async () => {
  await formRef.value?.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        form.id ? await updateModel(form) : await addModel(form)
        ElMessage.success('模型配置已生效')
        dialogVisible.value = false
        getList()
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const cancel = () => { dialogVisible.value = false }
const handleDialogClose = () => { resetForm() }
const handleExport = () => { /* 导出逻辑 */ }

onMounted(() => { getFactoryList(); getList() })

const rules = reactive<FormRules<AiModel>>({
  modelName: [{ required: true, message: '必填', trigger: 'blur' }],
  modelCode: [{ required: true, message: '必填', trigger: 'blur' }],
  factoryId: [{ required: true, message: '请选择厂商', trigger: 'change' }]
})
</script>

<style scoped>
/* 延续极简背景 */
.elegant-bg { background-color: #f1f5f9; min-height: calc(100vh - 84px); padding: 20px; }
.elegant-card {
  background: #ffffff; border-radius: 12px;
  box-shadow: 0 4px 16px rgba(148, 163, 184, 0.08);
  border: 1px solid rgba(226, 232, 240, 0.8);
  margin-bottom: 16px; padding: 20px;
}

/* 模型信息展示 */
.model-info-cell { display: flex; flex-direction: column; gap: 4px; }
.main-text { font-weight: 600; color: #1e293b; font-size: 14px; }
.code-tag {
  font-family: 'JetBrains Mono', monospace; font-size: 11px; color: #64748b;
  background: #f8fafc; padding: 2px 6px; border-radius: 4px; width: fit-content;
  border: 1px solid #e2e8f0;
}

/* 计费组合 */
.price-container {
  display: flex; align-items: center; justify-content: center; gap: 10px;
  background: #f1f5f9; padding: 6px 12px; border-radius: 8px;
}
.price-item { display: flex; align-items: baseline; gap: 4px; }
.p-label { font-size: 10px; color: #94a3b8; font-weight: bold; }
.p-value { font-family: 'Inter', sans-serif; font-weight: 600; color: #334155; font-size: 13px; }
.price-divider { width: 1px; height: 14px; background: #cbd5e1; }

/* 能力指标 */
.capability-cell {
  display: flex; align-items: center; justify-content: center; gap: 6px; color: #3b82f6;
  font-weight: 700; font-size: 14px;
}
.icon-spin { font-size: 16px; }

/* 弹窗特有 */
.technical-specs {
  background: #f8fafc; border-radius: 10px; padding: 20px; margin: 20px 0;
  border: 1px dashed #cbd5e1;
}
.specs-title { margin-top: 0; margin-bottom: 15px; font-size: 13px; color: #475569; }
.specs-tip { font-size: 11px; color: #94a3b8; text-align: right; margin-top: 8px; }

/* 按钮及标签 */
.btn-gradient { background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%); border: none; color: white; }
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
.type-tag { border-radius: 4px; font-size: 10px; height: 20px; padding: 0 5px; }
.factory-label { font-size: 13px; color: #334155; margin-bottom: 2px; }
</style>