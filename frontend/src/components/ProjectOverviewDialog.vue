<template>
  <el-dialog
    title="项目概览"
    v-model="dialogVisible"
    width="800px"
    :close-on-click-modal="false"
  >
    <div v-loading="loading" class="project-overview">
      <!-- 项目基本信息 -->
      <el-card class="info-card" shadow="never">
        <template #header>
          <div class="card-header">
            <span class="project-title">
              <el-tag :type="overview?.project?.projectType === 1 ? 'danger' : 'info'" size="small">
                {{ overview?.project?.projectType === 1 ? '红事' : '白事' }}
              </el-tag>
              {{ overview?.project?.projectName }}
            </span>
            <el-tag :type="overview?.project?.status === 1 ? 'success' : 'info'">
              {{ overview?.project?.status === 1 ? '进行中' : '已归档' }}
            </el-tag>
          </div>
        </template>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="项目编码">{{ overview?.project?.projectCode }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ formatDateTime(overview?.project?.createdTime) }}</el-descriptions-item>
          <el-descriptions-item label="开始日期">{{ overview?.project?.startDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="结束日期">{{ overview?.project?.endDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="创建人">{{ overview?.project?.createdBy }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ formatDateTime(overview?.project?.updatedTime) }}</el-descriptions-item>
        </el-descriptions>
        <div v-if="overview?.project?.description" class="project-description">
          <el-divider content-position="left">项目描述</el-divider>
          <p>{{ overview.project.description }}</p>
        </div>
      </el-card>

      <!-- 财务统计 -->
      <el-row :gutter="20" class="statistics-row">
        <el-col :span="8">
          <el-card class="stat-card income" shadow="hover">
            <div class="stat-label">礼金收入</div>
            <div class="stat-value">{{ formatAmount(overview?.totalIncome) }}</div>
            <div class="stat-count">{{ overview?.incomeCount || 0 }} 笔</div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card class="stat-card expense" shadow="hover">
            <div class="stat-label">办事支出</div>
            <div class="stat-value">{{ formatAmount(overview?.totalExpense) }}</div>
            <div class="stat-count">{{ overview?.expenseCount || 0 }} 笔</div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card class="stat-card balance" shadow="hover">
            <div class="stat-label">收支结余</div>
            <div class="stat-value" :class="{ 'negative': (overview?.balance || 0) < 0 }">
              {{ formatAmount(overview?.balance) }}
            </div>
            <div class="stat-count">
              {{ (overview?.balance || 0) >= 0 ? '盈余' : '亏损' }}
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 最近记录 -->
      <el-row :gutter="20" class="records-row">
        <el-col :span="12">
          <el-card shadow="never">
            <template #header>
              <div class="card-header">
                <span>最近礼金收入</span>
                <el-button type="primary" link size="small" @click="goToIncome">
                  查看更多
                </el-button>
              </div>
            </template>
            <el-table :data="overview?.recentIncomes || []" size="small" :show-header="false">
              <el-table-column prop="guestName" label="客人" width="80" />
              <el-table-column prop="amount" label="金额" width="80">
                <template #default="{ row }">
                  <span class="amount-income">{{ formatAmount(row.amount) }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="recordTime" label="时间">
                <template #default="{ row }">
                  {{ formatDateTime(row.recordTime) }}
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-if="!overview?.recentIncomes?.length" description="暂无记录" :image-size="60" />
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card shadow="never">
            <template #header>
              <div class="card-header">
                <span>最近办事支出</span>
                <el-button type="primary" link size="small" @click="goToExpense">
                  查看更多
                </el-button>
              </div>
            </template>
            <el-table :data="overview?.recentExpenses || []" size="small" :show-header="false">
              <el-table-column prop="purpose" label="用途" width="100" show-overflow-tooltip />
              <el-table-column prop="amount" label="金额" width="80">
                <template #default="{ row }">
                  <span class="amount-expense">{{ formatAmount(row.amount) }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="expenseTime" label="时间">
                <template #default="{ row }">
                  {{ formatDateTime(row.expenseTime) }}
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-if="!overview?.recentExpenses?.length" description="暂无记录" :image-size="60" />
          </el-card>
        </el-col>
      </el-row>
    </div>

    <template #footer>
      <el-button @click="dialogVisible = false">关闭</el-button>
      <el-button type="primary" @click="goToDetail">查看详情</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { getProjectOverview, type ProjectOverview } from '@/api/project'

interface Props {
  visible: boolean
  projectId?: number
}

const props = withDefaults(defineProps<Props>(), {
  visible: false
})

const emit = defineEmits<{
  'update:visible': [value: boolean]
}>()

const router = useRouter()

// 弹窗显示状态
const dialogVisible = computed({
  get: () => props.visible,
  set: (val) => emit('update:visible', val)
})

// 加载状态
const loading = ref(false)

// 概览数据
const overview = ref<ProjectOverview>()

// 加载概览数据
const loadOverview = async () => {
  if (!props.projectId) return
  loading.value = true
  try {
    const res = await getProjectOverview(props.projectId)
    overview.value = res
  } catch (error) {
    console.error('加载项目概览失败:', error)
  } finally {
    loading.value = false
  }
}

// 监听弹窗显示和项目ID变化
watch(() => [props.visible, props.projectId], ([visible]) => {
  if (visible && props.projectId) {
    loadOverview()
  }
}, { immediate: true })

// 格式化金额
const formatAmount = (amount?: number) => {
  if (amount === undefined || amount === null) return '¥0.00'
  return '¥' + amount.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

// 格式化日期时间
const formatDateTime = (datetime?: string) => {
  if (!datetime) return '-'
  return datetime.replace('T', ' ').substring(0, 16)
}

// 跳转到礼金收入
const goToIncome = () => {
  dialogVisible.value = false
  router.push('/gift-income')
}

// 跳转到办事支出
const goToExpense = () => {
  dialogVisible.value = false
  router.push('/expense')
}

// 查看详情
const goToDetail = () => {
  dialogVisible.value = false
  // TODO: 跳转到项目详情页
}
</script>

<style scoped lang="scss">
.project-overview {
  .info-card {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .project-title {
        display: flex;
        align-items: center;
        gap: 8px;
        font-size: 16px;
        font-weight: bold;
      }
    }

    .project-description {
      margin-top: 16px;

      p {
        color: #606266;
        line-height: 1.6;
        margin: 0;
      }
    }
  }

  .statistics-row {
    margin-bottom: 20px;

    .stat-card {
      text-align: center;

      &.income {
        border-top: 3px solid #67c23a;
      }

      &.expense {
        border-top: 3px solid #f56c6c;
      }

      &.balance {
        border-top: 3px solid #409eff;
      }

      .stat-label {
        color: #909399;
        font-size: 14px;
        margin-bottom: 8px;
      }

      .stat-value {
        font-size: 24px;
        font-weight: bold;
        color: #303133;
        margin-bottom: 4px;

        &.negative {
          color: #f56c6c;
        }
      }

      .stat-count {
        color: #909399;
        font-size: 12px;
      }
    }
  }

  .records-row {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .amount-income {
      color: #67c23a;
      font-weight: bold;
    }

    .amount-expense {
      color: #f56c6c;
      font-weight: bold;
    }
  }
}
</style>
