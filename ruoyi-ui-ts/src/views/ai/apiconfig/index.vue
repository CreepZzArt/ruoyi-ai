<template>
  <div class="app-container elegant-bg">
    <div class="elegant-card search-card">
      <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="80px" class="elegant-form">
        <el-form-item label="配置名称" prop="configName">
          <el-input
              v-model="queryParams.configName"
              placeholder="请输入配置名称"
              clearable
              class="custom-input"
              @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="所属厂商" prop="factoryId">
          <el-select
              v-model="queryParams.factoryId"
              placeholder="请选择厂商"
              clearable
              class="custom-input"
          >
            <el-option
                v-for="item in factoryList"
                :key="item.id"
                :label="item.factoryName"
                :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select
              v-model="queryParams.status"
              placeholder="请选择状态"
              clearable
              class="custom-input"
          >
            <el-option label="正常" value="0" />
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
      <el-row :gutter="10" class="toolbar-row">
        <el-col :span="1.5">
          <el-button
              type="primary"
              icon="Plus"
              class="btn-gradient-light"
              @click="handleAdd"
              v-hasPermi="['ai:apiconfig:add']"
          >新增配置</el-button>
        </el-col>
        <el-col :span="1.5">
          <el-button
              type="warning"
              plain
              icon="Download"
              @click="handleExport"
              v-hasPermi="['ai:apiconfig:export']"
          >导出数据</el-button>
        </el-col>
        <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
      </el-row>

      <el-table
          v-loading="loading"
          :data="configList"
          @selection-change="handleSelectionChange"
          class="elegant-table"
          :header-cell-style="{ background: '#f8fafc', color: '#475569', fontWeight: '600', borderBottom: '1px solid #e2e8f0' }"
      >
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="ID" prop="id" width="60" align="center" />
        <el-table-column label="配置名称" prop="configName" min-width="160" show-overflow-tooltip>
          <template #default="scope">
            <span class="font-medium text-gray-800">{{ scope.row.configName }}</span>
          </template>
        </el-table-column>
        <el-table-column label="所属厂商" prop="factory.factoryName" align="center" width="130">
          <template #default="scope">
            <el-tag effect="plain" type="info" round class="factory-tag">
              {{ scope.row.factory?.factoryName || '未知' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="API地址" prop="baseUrl" min-width="220" show-overflow-tooltip>
          <template #default="scope">
            <div class="api-url-box">
              <el-icon class="mr-1 text-gray-400"><Link /></el-icon>
              {{ scope.row.baseUrl || '使用厂商默认路由' }}
            </div>
          </template>
        </el-table-column>
        <el-table-column label="请求限制" prop="rateLimit" align="center" width="120">
          <template #default="scope">
            <span class="rate-limit-text">{{ scope.row.rateLimit }}<small>/min</small></span>
          </template>
        </el-table-column>
        <el-table-column label="权重" prop="weight" align="center" width="80" />
<!--        <el-table-column label="状态" align="center" width="90">-->
<!--          <template #default="scope">-->
<!--            <el-tag :type="scope.row.status === '0' ? 'success' : 'danger'" effect="light" round>-->
<!--              <span class="flex items-center gap-1">-->
<!--                <span :class="['status-dot', scope.row.status === '0' ? 'bg-success' : 'bg-danger']"></span>-->
<!--                {{ scope.row.status === '0' ? '正常' : '停用' }}-->
<!--              </span>-->
<!--            </el-tag>-->
<!--          </template>-->
<!--        </el-table-column>-->
        <el-table-column label="操作" align="center" width="160" fixed="right">
          <template #default="scope">
            <el-button
                link
                type="primary"
                icon="Edit"
                class="action-btn"
                @click="handleUpdate(scope.row)"
                v-hasPermi="['ai:apiconfig:edit']"
            >修改</el-button>
            <el-button
                link
                type="danger"
                icon="Delete"
                class="action-btn action-btn-danger"
                @click="handleDelete(scope.row)"
                v-hasPermi="['ai:apiconfig:remove']"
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
        width="640px"
        @close="handleDialogClose"
        class="elegant-dialog"
        destroy-on-close
    >
      <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="90px"
          class="dialog-form"
      >
        <el-form-item label="配置名称" prop="configName">
          <el-input v-model="form.configName" placeholder="如：DeepSeek 生产环境主节点" maxlength="100" show-word-limit />
        </el-form-item>

        <el-form-item label="所属厂商" prop="factoryId">
          <el-select
              v-model="form.factoryId"
              placeholder="请选择此配置归属的大模型厂商"
              @change="handleFactoryChange"
              style="width: 100%"
          >
            <el-option
                v-for="item in factoryList"
                :key="item.id"
                :label="item.factoryName"
                :value="item.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="API地址" prop="baseUrl">
          <el-input
              v-model="form.baseUrl"
              placeholder="例如：https://api.deepseek.com"
          >
            <template #prefix>
              <el-icon><Position /></el-icon>
            </template>
          </el-input>
          <div class="form-tip">若采用默认公有云服务可留空；私有化部署请填写完整基础 URL。</div>
        </el-form-item>

        <el-form-item label="API密钥" prop="apiKey">
          <el-input
              v-model="form.apiKey"
              type="password"
              placeholder="sk-xxxxxxxxxxxxxxxxxxxxxxxx"
              show-password
          >
            <template #prefix>
              <el-icon><Key /></el-icon>
            </template>
          </el-input>
          <div class="form-tip">密钥将在入库前自动进行脱敏及加密存储，请放心填写。</div>
        </el-form-item>

        <div class="flex-row-wrapper">
          <el-form-item label="请求限制" prop="rateLimit" class="flex-item">
            <el-input-number
                v-model="form.rateLimit"
                :min="1"
                :max="10000"
                controls-position="right"
                style="width: 100%"
            />
            <div class="form-tip">RPM (Requests Per Minute)</div>
          </el-form-item>

          <el-form-item label="调度权重" prop="weight" class="flex-item">
            <el-input-number
                v-model="form.weight"
                :min="1"
                :max="100"
                controls-position="right"
                style="width: 100%"
            />
            <div class="form-tip">数值越大，负载均衡被选中的概率越高</div>
          </el-form-item>
        </div>

<!--        <el-form-item label="状态" prop="status">-->
<!--          <el-radio-group v-model="form.status" class="custom-radio">-->
<!--            <el-radio value="0" border>正常运行</el-radio>-->
<!--            <el-radio value="1" border>暂不启用</el-radio>-->
<!--          </el-radio-group>-->
<!--        </el-form-item>-->

        <el-form-item label="备注" prop="remark">
          <el-input
              v-model="form.remark"
              type="textarea"
              :rows="3"
              placeholder="可以在这里记录该 Key 的用途或申请人..."
              maxlength="500"
              show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel" class="btn-ghost">取消操作</el-button>
          <el-button type="primary" @click="submitForm" :loading="submitLoading" class="btn-gradient">
            {{ form.id ? '保存修改' : '确认新增' }}
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { Link, Position, Key } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox, FormInstance, FormRules } from 'element-plus'
import { listApiConfig, addApiConfig, updateApiConfig, delApiConfig, exportApiConfig } from '@/api/ai/apiconfig'
import { getAllFactory } from '@/api/ai/factory'
import type { AiApiConfig, ApiConfigQueryParams } from '@/types/api/ai/apiconfig'
import type { AiFactory } from '@/types/api/ai/factory'

// ==================== 状态定义 ====================
const loading = ref(false)
const submitLoading = ref(false)
const showSearch = ref(true)
const multiple = ref(false)
const total = ref(0)
const configList = ref<AiApiConfig[]>([])
const factoryList = ref<AiFactory[]>([])
const dialogVisible = ref(false)
const dialogTitle = ref('')

// 查询参数
const queryParams = reactive<ApiConfigQueryParams>({
  configName: '',
  factoryId: undefined,
  status: '',
  pageNum: 1,
  pageSize: 10
})

// 表单数据
const form = reactive<AiApiConfig>({
  configName: '',
  factoryId: undefined,
  apiKey: '',
  baseUrl: '',
  rateLimit: 60,
  weight: 1,
  status: '0',
  remark: ''
})

// 选中的行ID
const ids = ref<number[]>([])

// 表单引用
const formRef = ref<FormInstance>()
const queryRef = ref()

// ==================== 表单验证规则 ====================
const rules = reactive<FormRules<AiApiConfig>>({
  configName: [
    { required: true, message: '配置名称不能为空', trigger: 'blur' },
    { max: 100, message: '配置名称不能超过100个字符', trigger: 'blur' }
  ],
  factoryId: [
    { required: true, message: '请选择所属厂商', trigger: 'change' }
  ],
  apiKey: [
    { required: true, message: 'API密钥不能为空', trigger: 'blur' }
  ],
  rateLimit: [
    { required: true, message: '请求限制不能为空', trigger: 'blur' }
  ],
  weight: [
    { required: true, message: '权重不能为空', trigger: 'blur' }
  ]
})

// ==================== 方法定义 ====================
/** 获取厂商列表 */
const getFactoryList = async () => {
  try {
    const data = await getAllFactory()
    factoryList.value = data?.rows || []
  } catch (error) {
    console.error('获取厂商列表失败:', error)
  }
}

/** 获取API配置列表 */
const getList = async () => {
  loading.value = true
  try {
    const data  = await listApiConfig(queryParams)
    configList.value = data?.rows || []
    total.value = data?.total || 0
  } catch (error) {
    console.error('获取API配置列表失败:', error)
  } finally {
    loading.value = false
  }
}

/** 搜索 */
const handleQuery = () => {
  queryParams.pageNum = 1
  getList()
}

/** 重置搜索 */
const resetQuery = () => {
  queryRef.value?.resetFields()
  queryParams.configName = ''
  queryParams.factoryId = undefined
  queryParams.status = ''
  handleQuery()
}

/** 多选选中事件 */
const handleSelectionChange = (selection: AiApiConfig[]) => {
  ids.value = selection.map(item => item.id!)
  multiple.value = !selection.length
}

/** 新增按钮 */
const handleAdd = () => {
  resetForm()
  dialogTitle.value = '新增 API 节点配置'
  dialogVisible.value = true
}

/** 修改按钮 */
const handleUpdate = (row: AiApiConfig) => {
  resetForm()
  dialogTitle.value = '修改 API 节点配置'
  Object.assign(form, row)
  // 清空密码框显示（修改时密码字段不显示原值）
  form.apiKey = ''
  dialogVisible.value = true
}

/** 删除按钮 */
const handleDelete = (row?: AiApiConfig) => {
  const deleteIds = row ? [row.id!] : ids.value
  if (deleteIds.length === 0) {
    ElMessage.warning('请至少选择一条数据')
    return
  }
  const msg = row ? `确认删除配置 "${row.configName}" 吗？该操作不可逆转。` : '确认删除选中的配置吗？该操作不可逆转。'

  ElMessageBox.confirm(msg, '高危操作确认', {
    confirmButtonText: '确定删除',
    cancelButtonText: '取消',
    type: 'error',
    customClass: 'elegant-message-box'
  }).then(async () => {
    try {
      await delApiConfig(deleteIds)
      ElMessage.success('删除成功')
      getList()
    } catch (error) {
      console.error('删除失败:', error)
    }
  })
}

/** 导出 */
const handleExport = async () => {
  try {
    const res = await exportApiConfig(queryParams)
    const blob = new Blob([res.data], { type: 'application/vnd.ms-excel' })
    const link = document.createElement('a')
    link.href = URL.createObjectURL(blob)
    link.download = `AI大模型厂商配置数据_${new Date().getTime()}.xlsx`
    link.click()
    URL.revokeObjectURL(link.href)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
  }
}

/** 厂商切换事件 - 自动填充默认API地址 */
const handleFactoryChange = (val: number) => {
  const factory = factoryList.value.find(f => f.id === val)
  if (factory) {
    const defaultUrls: Record<string, string> = {
      openai: 'https://api.openai.com',
      deepseek: 'https://api.deepseek.com',
      zhipu: 'https://open.bigmodel.cn/api/paas/v4',
      qwen: 'https://dashscope.aliyuncs.com/compatible-mode/v1'
    }
    if (factory.factoryCode && defaultUrls[factory.factoryCode]) {
      form.baseUrl = defaultUrls[factory.factoryCode]
    }
  }
}

/** 重置表单 */
const resetForm = () => {
  formRef.value?.resetFields()
  form.id = undefined
  form.configName = ''
  form.factoryId = undefined
  form.apiKey = ''
  form.baseUrl = ''
  form.rateLimit = 60
  form.weight = 1
  form.status = '0'
  form.remark = ''
}

/** 弹窗关闭回调 */
const handleDialogClose = () => {
  resetForm()
}

/** 提交表单 */
const submitForm = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        if (form.id) {
          const updateData = { ...form }
          if (!updateData.apiKey) {
            delete updateData.apiKey
          }
          await updateApiConfig(updateData)
          ElMessage.success('修改已保存')
        } else {
          await addApiConfig(form)
          ElMessage.success('配置已生效')
        }
        dialogVisible.value = false
        getList()
      } catch (error) {
        console.error('保存失败:', error)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

// ==================== 生命周期 ====================
onMounted(() => {
  getFactoryList()
  getList()
})
</script>

<style scoped>
/* ========== 全局与背景 ========== */
.elegant-bg {
  background-color: #f1f5f9; /* 非常淡的蓝灰色背景，让纯白卡片更凸显 */
  min-height: calc(100vh - 84px);
  padding: 20px;
}

/* ========== 卡片核心样式 ========== */
.elegant-card {
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(148, 163, 184, 0.08);
  border: 1px solid rgba(226, 232, 240, 0.8);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  margin-bottom: 16px;
  padding: 20px;
}
.elegant-card:hover {
  box-shadow: 0 8px 24px rgba(148, 163, 184, 0.12);
  transform: translateY(-2px);
}

.search-card {
  padding-bottom: 4px; /* 微调搜索区底部间距 */
}

/* ========== 按钮美化 (柔和渐变与微交互) ========== */
.btn-gradient {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  border: none;
  box-shadow: 0 4px 10px rgba(59, 130, 246, 0.3);
  transition: all 0.2s ease;
}
.btn-gradient:hover {
  background: linear-gradient(135deg, #60a5fa 0%, #3b82f6 100%);
  box-shadow: 0 6px 14px rgba(59, 130, 246, 0.4);
  transform: translateY(-1px);
}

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

.btn-ghost {
  border: 1px solid #cbd5e1;
  color: #475569;
  background: transparent;
  transition: all 0.2s ease;
}
.btn-ghost:hover {
  border-color: #94a3b8;
  color: #1e293b;
  background: #f8fafc;
}

/* 表格内文字按钮悬浮强化 */
.action-btn {
  font-weight: 500;
  transition: opacity 0.2s;
}
.action-btn:hover {
  opacity: 0.8;
}

/* ========== 表格美化 ========== */
.toolbar-row {
  margin-bottom: 16px;
}
.elegant-table {
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid #e2e8f0;
}
:deep(.el-table__inner-wrapper::before) {
  display: none; /* 移除底部默认白线 */
}
:deep(.el-table tr:hover > td.el-table__cell) {
  background-color: #f8fafc !important; /* 极简的悬浮高亮色 */
}

/* 单元格内容精细化 */
.font-medium { font-weight: 500; }
.text-gray-800 { color: #1f2937; }
.api-url-box {
  display: inline-flex;
  align-items: center;
  background: #f1f5f9;
  padding: 4px 10px;
  border-radius: 6px;
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace;
  font-size: 13px;
  color: #475569;
}
.rate-limit-text {
  font-weight: 600;
  color: #3b82f6;
}
.rate-limit-text small {
  font-weight: 400;
  color: #94a3b8;
  font-size: 12px;
  margin-left: 2px;
}

/* 状态圆点 */
.status-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  display: inline-block;
}
.bg-success { background-color: #10b981; }
.bg-danger { background-color: #ef4444; }

/* ========== 弹窗与表单美化 ========== */
:deep(.elegant-dialog) {
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 20px 40px rgba(0,0,0,0.1);
}
:deep(.elegant-dialog .el-dialog__header) {
  margin-right: 0;
  padding: 24px 24px 20px;
  border-bottom: 1px solid #f1f5f9;
  font-weight: 600;
}
:deep(.elegant-dialog .el-dialog__body) {
  padding: 24px 32px;
}
:deep(.elegant-dialog .el-dialog__footer) {
  padding: 16px 24px;
  border-top: 1px solid #f1f5f9;
  background: #f8fafc;
}

/* 两列表单布局 */
.flex-row-wrapper {
  display: flex;
  gap: 24px;
}
.flex-item {
  flex: 1;
}

/* 表单辅助文字 */
.form-tip {
  font-size: 12px;
  color: #94a3b8;
  line-height: 1.6;
  margin-top: 6px;
}

/* 单选框美化 */
.custom-radio .el-radio {
  margin-right: 16px;
  border-radius: 8px;
}
.custom-radio .el-radio.is-bordered.is-checked {
  border-color: #3b82f6;
  background: #eff6ff;
}

/* 分页器外边距 */
.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>