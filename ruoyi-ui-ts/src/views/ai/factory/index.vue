<template>
  <div class="app-container elegant-bg">
    <div class="elegant-card search-card">
      <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" class="elegant-form">
        <el-form-item label="厂商名称" prop="factoryName">
          <el-input
              v-model="queryParams.factoryName"
              placeholder="搜索厂商..."
              clearable
              class="custom-input"
              @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="厂商编码" prop="factoryCode">
          <el-input
              v-model="queryParams.factoryCode"
              placeholder="例如：openai"
              clearable
              class="custom-input"
              @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" class="btn-gradient" @click="handleQuery">查询</el-button>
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
              v-hasPermi="['ai:factory:add']"
          >新增厂商</el-button>
        </el-col>
        <el-col :span="1.5">
          <el-button
              type="info"
              plain
              icon="Sort"
              @click="handleSort"
              v-hasPermi="['ai:factory:edit']"
          >优先级排序</el-button>
        </el-col>
        <el-col :span="1.5">
          <el-button
              type="warning"
              plain
              icon="Download"
              @click="handleExport"
              v-hasPermi="['ai:factory:export']"
          >导出</el-button>
        </el-col>
        <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
      </el-row>

      <el-table
          v-loading="loading"
          :data="factoryList"
          @selection-change="handleSelectionChange"
          class="elegant-table"
          :header-cell-style="{ background: '#f8fafc', color: '#475569' }"
      >
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="厂商信息" min-width="180">
          <template #default="scope">
            <div class="factory-info-cell">
              <div class="factory-avatar">
                {{ scope.row.factoryName.charAt(0).toUpperCase() }}
              </div>
              <div class="factory-meta">
                <span class="main-text">{{ scope.row.factoryName }}</span>
                <span class="sub-text">{{ scope.row.factoryCode }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="排序权重" width="120" align="center">
          <template #default="scope">
            <span class="order-badge">{{ scope.row.orderNum }}</span>
          </template>
        </el-table-column>
        <el-table-column label="厂商备注" prop="remark" min-width="200" show-overflow-tooltip>
          <template #default="scope">
            <span class="remark-text">{{ scope.row.remark || '无备注' }}</span>
          </template>
        </el-table-column>
<!--        <el-table-column label="状态" align="center" width="100">-->
<!--          <template #default="scope">-->
<!--            <el-switch-->
<!--                v-model="scope.row.status"-->
<!--                active-value="0"-->
<!--                inactive-value="1"-->
<!--                inline-prompt-->
<!--                active-text="正"-->
<!--                inactive-text="停"-->
<!--                @change="handleStatusChange(scope.row)"-->
<!--                v-hasPermi="['ai:factory:edit']"-->
<!--            />-->
<!--          </template>-->
<!--        </el-table-column>-->
        <el-table-column label="更新时间" prop="createTime" align="center" width="160" />
        <el-table-column label="操作" align="center" width="150" fixed="right">
          <template #default="scope">
            <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['ai:factory:edit']">编辑</el-button>
            <el-button link type="danger" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['ai:factory:remove']">删除</el-button>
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
        width="480px"
        @close="handleDialogClose"
        class="elegant-dialog"
    >
      <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          class="compact-form"
      >
        <el-form-item label="厂商正式名称" prop="factoryName">
          <el-input v-model="form.factoryName" placeholder="如：DeepSeek" maxlength="100" show-word-limit />
        </el-form-item>

        <el-form-item label="厂商唯一编码" prop="factoryCode">
          <el-input v-model="form.factoryCode" placeholder="英文小写标识，如：deepseek" maxlength="50" />
          <div class="form-tip">用于系统内部逻辑分发，创建后不建议随意修改</div>
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="14">
            <el-form-item label="显示优先级" prop="orderNum">
              <el-input-number
                  v-model="form.orderNum"
                  :min="0"
                  :max="999"
                  controls-position="right"
                  style="width: 100%"
              />
            </el-form-item>
          </el-col>
<!--          <el-col :span="10">-->
<!--            <el-form-item label="初始状态" prop="status">-->
<!--              <el-radio-group v-model="form.status" class="custom-radio-group">-->
<!--                <el-radio-button value="0">正常</el-radio-button>-->
<!--                <el-radio-button value="1">停用</el-radio-button>-->
<!--              </el-radio-group>-->
<!--            </el-form-item>-->
<!--          </el-col>-->
        </el-row>

        <el-form-item label="补充描述" prop="remark">
          <el-input
              v-model="form.remark"
              type="textarea"
              :rows="3"
              placeholder="厂商相关说明..."
              maxlength="500"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel" class="btn-ghost">取消</el-button>
          <el-button type="primary" @click="submitForm" :loading="submitLoading" class="btn-gradient">保存厂商信息</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog
        title="调整厂商权重"
        v-model="sortDialogVisible"
        width="520px"
        class="elegant-dialog"
    >
      <div class="sort-helper-tip">数值越小，在助手配置及前端展示时越靠前。</div>
      <el-table :data="sortList" class="compact-table">
        <el-table-column label="厂商名称" prop="factoryName" />
        <el-table-column label="当前权重" align="center" width="150">
          <template #default="scope">
            <el-input-number
                v-model="scope.row.newOrderNum"
                :min="0"
                :max="999"
                size="small"
                controls-position="right"
            />
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="sortDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitSort" :loading="sortLoading" class="btn-gradient">更新排序</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ElMessage, ElMessageBox, FormInstance, FormRules } from 'element-plus'
import { listFactory, addFactory, updateFactory, delFactory, exportFactory, getAllFactory } from '@/api/ai/factory'
import type { AiFactory, FactoryQueryParams } from '@/types/api/ai/factory'

// ==================== 逻辑处理（保留核心逻辑，优化交互反馈） ====================
const loading = ref(false)
const submitLoading = ref(false)
const sortLoading = ref(false)
const showSearch = ref(true)
const multiple = ref(false)
const total = ref(0)
const factoryList = ref<AiFactory[]>([])
const sortList = ref<(AiFactory & { newOrderNum?: number })[]>([])
const dialogVisible = ref(false)
const sortDialogVisible = ref(false)
const dialogTitle = ref('')

const queryParams = reactive<FactoryQueryParams>({
  factoryName: '',
  factoryCode: '',
  status: '',
  pageNum: 1,
  pageSize: 10
})

const form = reactive<AiFactory>({
  factoryName: '',
  factoryCode: '',
  status: '0',
  orderNum: 0,
  remark: ''
})

const ids = ref<number[]>([])
const formRef = ref<FormInstance>()
const queryRef = ref()

const rules = reactive<FormRules<AiFactory>>({
  factoryName: [{ required: true, message: '厂商名称不能为空', trigger: 'blur' }],
  factoryCode: [
    { required: true, message: '厂商编码不能为空', trigger: 'blur' },
    { pattern: /^[a-z0-9_]+$/, message: '仅支持小写字母、数字和下划线', trigger: 'blur' }
  ]
})

const getList = async () => {
  loading.value = true
  try {
    const data = await listFactory(queryParams)
    factoryList.value = data?.rows || []
    total.value = data?.total || 0
  } finally {
    loading.value = false
  }
}

const handleStatusChange = async (row: AiFactory) => {
  try {
    await updateFactory(row)
    ElMessage.success('状态已更新')
  } catch {
    row.status = row.status === '0' ? '1' : '0'
  }
}

const handleQuery = () => { queryParams.pageNum = 1; getList() }
const resetQuery = () => { queryRef.value?.resetFields(); handleQuery() }
const handleSelectionChange = (selection: AiFactory[]) => {
  ids.value = selection.map(item => item.id!)
  multiple.value = !selection.length
}

const handleAdd = () => { resetForm(); dialogTitle.value = '接入新模型厂商'; dialogVisible.value = true }
const handleUpdate = (row: AiFactory) => { resetForm(); Object.assign(form, row); dialogTitle.value = '编辑厂商配置'; dialogVisible.value = true }

const handleDelete = (row?: AiFactory) => {
  // 获取要删除的ID
  const deleteIds = row ? [row.id!] : ids.value
  if (deleteIds.length === 0) {
    ElMessage.warning('请至少选择一条数据')
    return
  }

  const msg = row ? `确认删除厂商"${row.factoryName}"吗？` : '确认删除选中的厂商吗？'

  ElMessageBox.confirm(msg, '删除提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      // 关键：将数组转为逗号分隔的字符串
      const idStr = deleteIds.join(',')
      console.log('删除ID:', idStr)  // 输出应为 "2" 或 "1,2,3"
      await delFactory(idStr)
      ElMessage.success('删除成功')
      getList()
    } catch (error) {
      console.error('删除失败:', error)
    }
  })
}

const handleSort = async () => {
  const data = await getAllFactory()
  sortList.value = (data || []).map(item => ({ ...item, newOrderNum: item.orderNum }))
  sortDialogVisible.value = true
}

const submitSort = async () => {
  sortLoading.value = true
  try {
    for (const item of sortList.value) {
      if (item.newOrderNum !== item.orderNum) {
        await updateFactory({ id: item.id, orderNum: item.newOrderNum } as AiFactory)
      }
    }
    ElMessage.success('优先级已重置')
    sortDialogVisible.value = false
    getList()
  } finally {
    sortLoading.value = false
  }
}

const resetForm = () => {
  formRef.value?.resetFields()
  Object.assign(form, { id: undefined, status: '0', orderNum: 0, remark: '' })
}

const submitForm = async () => {
  await formRef.value?.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        form.id ? await updateFactory(form) : await addFactory(form)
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
const handleDialogClose = () => { resetForm() }
const handleExport = () => { /* 导出逻辑 */ }

onMounted(() => { getList() })
</script>

<style scoped>
/* 延续 Elegant Minimalism 风格 */
.elegant-bg { background-color: #f1f5f9; min-height: calc(100vh - 84px); padding: 20px; }
.elegant-card {
  background: #ffffff; border-radius: 12px;
  box-shadow: 0 4px 16px rgba(148, 163, 184, 0.08);
  border: 1px solid rgba(226, 232, 240, 0.8);
  margin-bottom: 16px; padding: 20px;
}

/* 厂商单元格美化 */
.factory-info-cell { display: flex; align-items: center; gap: 12px; }
.factory-avatar {
  width: 36px; height: 36px; border-radius: 8px;
  background: linear-gradient(135deg, #6366f1 0%, #4f46e5 100%);
  color: white; display: flex; align-items: center; justify-content: center;
  font-weight: bold; font-size: 18px;
}
.factory-meta { display: flex; flex-direction: column; }
.main-text { font-weight: 600; color: #1e293b; font-size: 14px; }
.sub-text { font-size: 12px; color: #94a3b8; font-family: 'JetBrains Mono', monospace; }

/* 排序徽章 */
.order-badge {
  background: #f8fafc; border: 1px solid #e2e8f0;
  color: #64748b; padding: 2px 10px; border-radius: 20px;
  font-size: 12px; font-weight: 600;
}

/* 按钮及交互 */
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

.remark-text { color: #64748b; font-size: 13px; }

.form-tip { font-size: 12px; color: #94a3b8; margin-top: 4px; line-height: 1.4; }
.sort-helper-tip { background: #eff6ff; color: #3b82f6; padding: 10px; border-radius: 8px; margin-bottom: 15px; font-size: 13px; }

:deep(.custom-radio-group .el-radio-button__inner) { border-radius: 6px !important; margin-right: 8px; border: 1px solid #dcdfe6 !important; box-shadow: none !important; }
</style>