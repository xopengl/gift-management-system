<template>
  <div class="gift-income-page">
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
            <el-form-item label="客人姓名" class="full-width">
              <el-input v-model="searchForm.guestName" placeholder="请输入" clearable class="full-width" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12" :md="8" :lg="6">
            <el-form-item label="关系" class="full-width">
              <el-select v-model="searchForm.relationship" placeholder="请选择" clearable class="full-width">
                <el-option label="亲戚" value="亲戚" />
                <el-option label="朋友" value="朋友" />
                <el-option label="同事" value="同事" />
                <el-option label="邻居" value="邻居" />
                <el-option label="其他" value="其他" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12" :md="8" :lg="6">
            <el-form-item label="支付方式" class="full-width">
              <el-select v-model="searchForm.paymentType" placeholder="请选择" clearable class="full-width">
                <el-option label="现金" :value="1" />
                <el-option label="转账" :value="2" />
                <el-option label="其他" :value="3" />
              </el-select>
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
            <span>礼金收入列表</span>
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
              type="primary"
              :disabled="!projectStore.isCurrentProjectEditable"
              @click="handleAdd"
            >
              <el-icon><Plus /></el-icon>
              新增礼金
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
        <el-table-column prop="recordTime" label="记录时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.recordTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="guestName" label="客人姓名" width="100" />
        <el-table-column prop="relationship" label="关系" width="80" />
        <el-table-column prop="amount" label="金额" width="120">
          <template #default="{ row }">
            <span style="color: #67C23A; font-weight: bold;">¥{{ formatAmount(row.amount) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="paymentTypeName" label="支付方式" width="100" />
        <el-table-column prop="receiver" label="经手人" width="100" />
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
        <el-form-item label="记录时间" prop="recordTime">
          <el-date-picker
            v-model="formData.recordTime"
            type="datetime"
            placeholder="选择日期时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="客人姓名" prop="guestName">
          <el-input v-model="formData.guestName" placeholder="请输入客人姓名" />
        </el-form-item>
        <el-form-item label="关系" prop="relationship">
          <el-select v-model="formData.relationship" placeholder="请选择关系" style="width: 100%">
            <el-option label="亲戚" value="亲戚" />
            <el-option label="朋友" value="朋友" />
            <el-option label="同事" value="同事" />
            <el-option label="邻居" value="邻居" />
            <el-option label="其他" value="其他" />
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
        <el-form-item label="支付方式" prop="paymentType">
          <el-radio-group v-model="formData.paymentType">
            <el-radio :value="1">现金</el-radio>
            <el-radio :value="2">转账</el-radio>
            <el-radio :value="3">其他</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="经手人" prop="receiver">
          <el-input v-model="formData.receiver" placeholder="请输入经手人" />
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
  getGiftIncomePage,
  addGiftIncome,
  updateGiftIncome,
  deleteGiftIncome,
  exportGiftIncomeExcel,
} from '@/api/giftIncome'
import type { GiftIncome } from '@/types'
import dayjs from 'dayjs'
import { useProjectStore } from '@/stores/project'

// 项目状态管理
const projectStore = useProjectStore()

// 搜索表单
const searchForm = reactive({
  dateRange: [] as string[],
  guestName: '',
  relationship: '',
  paymentType: undefined as number | undefined,
})

// 表格数据
const loading = ref(false)
const tableData = ref<GiftIncome[]>([])
const pagination = reactive({
  current: 1,
  size: 20,
  total: 0,
})

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('新增礼金')
const formRef = ref()
const submitLoading = ref(false)
const isEdit = ref(false)
const currentId = ref<number>()

const formData = reactive<GiftIncome>({
  recordTime: dayjs().format('YYYY-MM-DD HH:mm:ss'),
  guestName: '',
  relationship: '',
  amount: 0,
  paymentType: 1,
  receiver: '',
  remark: '',
})

const formRules = {
  recordTime: [{ required: true, message: '请选择记录时间', trigger: 'change' }],
  guestName: [{ required: true, message: '请输入客人姓名', trigger: 'blur' }],
  relationship: [{ required: true, message: '请选择关系', trigger: 'change' }],
  amount: [{ required: true, message: '请输入金额', trigger: 'blur' }],
  paymentType: [{ required: true, message: '请选择支付方式', trigger: 'change' }],
  receiver: [{ required: true, message: '请输入经手人', trigger: 'blur' }],
}

// 格式化金额
const formatAmount = (amount: number) => {
  return amount.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

// 格式化日期时间
const formatDateTime = (datetime: string) => {
  return dayjs(datetime).format('YYYY-MM-DD HH:mm')
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const params: any = {
      current: pagination.current,
      size: pagination.size,
      guestName: searchForm.guestName || undefined,
      relationship: searchForm.relationship || undefined,
      paymentType: searchForm.paymentType,
      projectId: projectStore.currentProjectId,
    }

    if (searchForm.dateRange && searchForm.dateRange.length === 2) {
      params.startDate = searchForm.dateRange[0]
      params.endDate = searchForm.dateRange[1]
    }

    const res = await getGiftIncomePage(params)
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
  searchForm.guestName = ''
  searchForm.relationship = ''
  searchForm.paymentType = undefined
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
  dialogTitle.value = '新增礼金'

  Object.assign(formData, {
    recordTime: dayjs().format('YYYY-MM-DD HH:mm:ss'),
    guestName: '',
    relationship: '',
    amount: 0,
    paymentType: 1,
    receiver: '',
    remark: '',
    projectId: projectStore.currentProjectId,
  })

  dialogVisible.value = true
}

// 编辑
const handleEdit = (row: GiftIncome) => {
  if (!projectStore.isCurrentProjectEditable) {
    ElMessage.warning('当前项目已归档，无法编辑记录')
    return
  }

  isEdit.value = true
  currentId.value = row.id
  dialogTitle.value = '编辑礼金'

  // 确保日期格式正确，补齐秒数
  let recordTime = row.recordTime
  if (recordTime && recordTime.length === 16) {
    // 如果是 "2026-05-26 12:03" 格式，补齐秒
    recordTime = recordTime + ':00'
  }

  Object.assign(formData, {
    recordTime: recordTime,
    guestName: row.guestName,
    relationship: row.relationship,
    amount: row.amount,
    paymentType: row.paymentType,
    receiver: row.receiver,
    remark: row.remark || '',
    projectId: row.projectId,
  })

  dialogVisible.value = true
}

// 删除
const handleDelete = (row: GiftIncome) => {
  if (!projectStore.isCurrentProjectEditable) {
    ElMessage.warning('当前项目已归档，无法删除记录')
    return
  }

  ElMessageBox.confirm('确定要删除这条记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(async () => {
    try {
      await deleteGiftIncome(row.id!)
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
        await updateGiftIncome(currentId.value, formData)
        ElMessage.success('更新成功')
      } else {
        await addGiftIncome(formData)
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
    
    const params: any = {}
    if (searchForm.dateRange && searchForm.dateRange.length === 2) {
      params.startDate = searchForm.dateRange[0]
      params.endDate = searchForm.dateRange[1]
    }
    if (searchForm.guestName) params.guestName = searchForm.guestName
    if (searchForm.relationship) params.relationship = searchForm.relationship
    if (searchForm.paymentType) params.paymentType = searchForm.paymentType
    
    const blob = await exportGiftIncomeExcel(params)
    
    // 创建下载链接
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `礼金收入_${dayjs().format('YYYYMMDD_HHmmss')}.xlsx`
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

onMounted(() => {
  loadData()
})

// 监听项目变化，重新加载数据
watch(() => projectStore.currentProjectId, () => {
  pagination.current = 1
  loadData()
})
</script>

<style scoped lang="scss">
.gift-income-page {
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
