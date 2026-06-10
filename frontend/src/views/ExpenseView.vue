<template>
  <div class="expense-page">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :model="searchForm" inline class="search-form">
        <el-row :gutter="10">
          <el-col :xs="24" :sm="12" :md="8" :lg="6">
            <el-form-item label="时间范围" class="full-width">
              <el-date-picker
                v-model="searchForm.dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                value-format="YYYY-MM-DD"
                class="full-width"
              />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12" :md="8" :lg="6">
            <el-form-item label="用途" class="full-width">
              <el-input v-model="searchForm.purpose" placeholder="请输入" clearable class="full-width" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12" :md="8" :lg="6">
            <el-form-item label="分类" class="full-width">
              <el-select v-model="searchForm.categoryId" placeholder="请选择" clearable class="full-width">
                <el-option
                  v-for="item in categoryList"
                  :key="item.id"
                  :label="item.categoryName"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12" :md="8" :lg="6">
            <el-form-item label="领用人" class="full-width">
              <el-input v-model="searchForm.payee" placeholder="请输入" clearable class="full-width" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12" :md="8" :lg="6">
            <el-form-item class="full-width">
              <el-button type="primary" @click="handleSearch" class="full-width">
                <el-icon><Search /></el-icon>
                查询
              </el-button>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12" :md="8" :lg="6">
            <el-form-item class="full-width">
              <el-button @click="handleReset" class="full-width">
                <el-icon><Refresh /></el-icon>
                重置
              </el-button>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </el-card>

    <!-- 操作栏 -->
    <el-card class="table-card">
      <template #header>
        <div class="table-header">
          <div class="header-left">
            <span>办事支出列表</span>
            <el-tag
              v-if="projectStore.currentProject"
              :type="projectStore.currentProject.projectType === 1 ? 'danger' : 'info'"
              size="small"
              class="project-tag"
            >
              {{ projectStore.currentProject.projectName }}
            </el-tag>
            <el-tag
              v-if="projectStore.isCurrentProjectArchived"
              type="info"
              size="small"
              effect="dark"
            >
              已归档
            </el-tag>
          </div>
          <div class="header-actions">
            <el-button
              type="danger"
              :disabled="!projectStore.isCurrentProjectEditable"
              @click="handleAdd"
            >
              <el-icon><Plus /></el-icon>
              新增支出
            </el-button>
            <el-button @click="handleExport">
              <el-icon><Download /></el-icon>
              导出Excel
            </el-button>
          </div>
        </div>
      </template>

      <!-- 数据表格 -->
      <el-table
        v-loading="loading"
        :data="tableData"
        stripe
        border
        style="width: 100%"
      >
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="expenseTime" label="支出时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.expenseTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="purpose" label="用途" min-width="120" />
        <el-table-column prop="categoryName" label="分类" width="120" />
        <el-table-column prop="amount" label="金额" width="120">
          <template #default="{ row }">
            <span style="color: #F56C6C; font-weight: bold;">¥{{ formatAmount(row.amount) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="payee" label="领用人" width="100" />
        <el-table-column prop="paymentMethodName" label="支付方式" width="100" />
        <el-table-column prop="supplier" label="供应商" width="120" show-overflow-tooltip />
        <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              link
              :disabled="!projectStore.isCurrentProjectEditable"
              @click="handleEdit(row)"
            >
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button
              type="danger"
              link
              :disabled="!projectStore.isCurrentProjectEditable"
              @click="handleDelete(row)"
            >
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="支出时间" prop="expenseTime">
          <el-date-picker
            v-model="formData.expenseTime"
            type="datetime"
            placeholder="选择日期时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="用途" prop="purpose">
          <el-input v-model="formData.purpose" placeholder="请输入用途" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="formData.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option
              v-for="item in categoryList"
              :key="item.id"
              :label="item.categoryName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="金额" prop="amount">
          <el-input-number
            v-model="formData.amount"
            :precision="2"
            :min="0"
            :step="100"
            style="width: 100%"
            placeholder="请输入金额"
          />
        </el-form-item>
        <el-form-item label="支付方式" prop="paymentMethod">
          <el-radio-group v-model="formData.paymentMethod">
            <el-radio :value="1">现金</el-radio>
            <el-radio :value="2">转账</el-radio>
            <el-radio :value="3">刷卡</el-radio>
            <el-radio :value="4">其他</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="领用人" prop="payee">
          <el-input v-model="formData.payee" placeholder="请输入领用人" />
        </el-form-item>
        <el-form-item label="供应商" prop="supplier">
          <el-input v-model="formData.supplier" placeholder="请输入供应商（可选）" />
        </el-form-item>
        <el-form-item label="发票信息" prop="invoiceInfo">
          <el-input v-model="formData.invoiceInfo" placeholder="请输入发票信息（可选）" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="formData.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注（可选）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Download, Edit, Delete } from '@element-plus/icons-vue'
import {
  getExpensePage,
  addExpense,
  updateExpense,
  deleteExpense,
  getExpenseCategories,
  exportExpenseExcel,
} from '@/api/expense'
import type { Expense, ExpenseCategory } from '@/types'
import dayjs from 'dayjs'
import { useProjectStore } from '@/stores/project'

// 项目状态管理
const projectStore = useProjectStore()

// 搜索表单
const searchForm = reactive({
  dateRange: [] as string[],
  purpose: '',
  categoryId: undefined as number | undefined,
  payee: '',
})

// 表格数据
const loading = ref(false)
const tableData = ref<Expense[]>([])
const pagination = reactive({
  current: 1,
  size: 20,
  total: 0,
})

// 分类列表
const categoryList = ref<ExpenseCategory[]>([])

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('新增支出')
const formRef = ref()
const submitLoading = ref(false)
const isEdit = ref(false)
const currentId = ref<number>()

const formData = reactive<Expense>({
  expenseTime: dayjs().format('YYYY-MM-DD HH:mm:ss'),
  purpose: '',
  categoryId: undefined,
  amount: 0,
  paymentMethod: 1,
  payee: '',
  supplier: '',
  invoiceInfo: '',
  remark: '',
})

const formRules = {
  expenseTime: [{ required: true, message: '请选择支出时间', trigger: 'change' }],
  purpose: [{ required: true, message: '请输入用途', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  amount: [{ required: true, message: '请输入金额', trigger: 'blur' }],
  paymentMethod: [{ required: true, message: '请选择支付方式', trigger: 'change' }],
  payee: [{ required: true, message: '请输入领用人', trigger: 'blur' }],
}

// 格式化金额
const formatAmount = (amount: number) => {
  return amount.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

// 格式化日期时间
const formatDateTime = (datetime: string) => {
  return dayjs(datetime).format('YYYY-MM-DD HH:mm')
}

// 加载分类列表
const loadCategories = async () => {
  try {
    const res = await getExpenseCategories()
    categoryList.value = res || []
  } catch (error) {
    console.error('加载分类失败', error)
  }
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const params: any = {
      current: pagination.current,
      size: pagination.size,
      purpose: searchForm.purpose || undefined,
      categoryId: searchForm.categoryId,
      payee: searchForm.payee || undefined,
      projectId: projectStore.currentProjectId,
    }

    if (searchForm.dateRange && searchForm.dateRange.length === 2) {
      params.startDate = searchForm.dateRange[0]
      params.endDate = searchForm.dateRange[1]
    }

    const res = await getExpensePage(params)
    tableData.value = res.records || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('加载数据失败', error)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  loadData()
}

// 重置
const handleReset = () => {
  searchForm.dateRange = []
  searchForm.purpose = ''
  searchForm.categoryId = undefined
  searchForm.payee = ''
  handleSearch()
}

// 新增
const handleAdd = () => {
  if (!projectStore.currentProjectId) {
    ElMessage.warning('请先选择项目')
    return
  }

  if (!projectStore.isCurrentProjectEditable) {
    ElMessage.warning('当前项目已归档，无法新增记录')
    return
  }

  isEdit.value = false
  currentId.value = undefined
  dialogTitle.value = '新增支出'

  Object.assign(formData, {
    expenseTime: dayjs().format('YYYY-MM-DD HH:mm:ss'),
    purpose: '',
    categoryId: undefined,
    amount: 0,
    paymentMethod: 1,
    payee: '',
    supplier: '',
    invoiceInfo: '',
    remark: '',
    projectId: projectStore.currentProjectId,
  })

  dialogVisible.value = true
}

// 编辑
const handleEdit = (row: Expense) => {
  isEdit.value = true
  currentId.value = row.id
  dialogTitle.value = '编辑支出'

  // 确保日期格式正确，补齐秒数
  let expenseTime = row.expenseTime
  if (expenseTime && expenseTime.length === 16) {
    // 如果是 "2026-05-26 12:03" 格式，补齐秒
    expenseTime = expenseTime + ':00'
  }

  Object.assign(formData, {
    expenseTime: expenseTime,
    purpose: row.purpose,
    categoryId: row.categoryId,
    amount: row.amount,
    paymentMethod: row.paymentMethod,
    payee: row.payee,
    supplier: row.supplier || '',
    invoiceInfo: row.invoiceInfo || '',
    remark: row.remark || '',
  })

  dialogVisible.value = true
}

// 删除
const handleDelete = (row: Expense) => {
  ElMessageBox.confirm('确定要删除这条记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(async () => {
    try {
      await deleteExpense(row.id!)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      console.error('删除失败', error)
    }
  })
}

// 提交
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return

    submitLoading.value = true
    try {
      if (isEdit.value && currentId.value) {
        await updateExpense(currentId.value, formData)
        ElMessage.success('更新成功')
      } else {
        await addExpense(formData)
        ElMessage.success('新增成功')
      }

      dialogVisible.value = false
      loadData()
    } catch (error) {
      console.error('提交失败', error)
    } finally {
      submitLoading.value = false
    }
  })
}

// 导出
const handleExport = async () => {
  try {
    ElMessage.info('正在导出，请稍候...')

    const params: any = {
      projectId: projectStore.currentProjectId,
    }
    if (searchForm.dateRange && searchForm.dateRange.length === 2) {
      params.startDate = searchForm.dateRange[0]
      params.endDate = searchForm.dateRange[1]
    }
    if (searchForm.purpose) params.purpose = searchForm.purpose
    if (searchForm.categoryId) params.categoryId = searchForm.categoryId
    if (searchForm.payee) params.payee = searchForm.payee

    const blob = await exportExpenseExcel(params)

    // 创建下载链接
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `办事支出_${dayjs().format('YYYYMMDD_HHmmss')}.xlsx`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)

    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败', error)
    ElMessage.error('导出失败')
  }
}

// 分页
const handleSizeChange = (val: number) => {
  pagination.size = val
  loadData()
}

const handleCurrentChange = (val: number) => {
  pagination.current = val
  loadData()
}

// 监听项目变化，重新加载数据
watch(() => projectStore.currentProjectId, () => {
  pagination.current = 1
  loadData()
})

onMounted(() => {
  loadCategories()
  loadData()
})
</script>

<style scoped lang="scss">
.expense-page {
  .search-card {
    margin-bottom: 20px;
    
    .search-form {
      .full-width {
        width: 100%;
      }
      
      :deep(.el-form-item) {
        margin-bottom: 10px;
      }
      
      :deep(.el-date-editor) {
        width: 100%;
      }
    }
  }

  .table-card {
    .table-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      flex-wrap: wrap;
      gap: 10px;

      .header-left {
        display: flex;
        align-items: center;
        gap: 10px;
        flex-wrap: wrap;

        .project-tag {
          margin-left: 8px;
        }
      }

      .header-actions {
        display: flex;
        gap: 10px;
        flex-wrap: wrap;
      }
    }

    .pagination-wrapper {
      margin-top: 20px;
      display: flex;
      justify-content: flex-end;
    }
  }
  
  // 移动端适配
  @media screen and (max-width: 768px) {
    .search-card {
      :deep(.el-card__body) {
        padding: 10px;
      }
    }
    
    .table-card {
      :deep(.el-card__header) {
        padding: 10px;
      }
      
      :deep(.el-card__body) {
        padding: 10px;
        overflow-x: auto;
      }
      
      .table-header {
        flex-direction: column;
        align-items: flex-start;
        
        .header-actions {
          width: 100%;
          
          .el-button {
            flex: 1;
          }
        }
      }
      
      .pagination-wrapper {
        justify-content: center;
      }
    }
  }
}
</style>
