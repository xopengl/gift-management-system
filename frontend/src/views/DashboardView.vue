<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="statistics-row">
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card income-card" :style="incomeCardStyle">
          <div class="stat-icon">
            <el-icon><Wallet /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-label">今日收入</div>
            <div class="stat-value">¥{{ formatAmount(todayIncome) }}</div>
            <div class="stat-count">{{ todayIncomeCount }} 笔</div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card expense-card" :style="expenseCardStyle">
          <div class="stat-icon">
            <el-icon><ShoppingCart /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-label">今日支出</div>
            <div class="stat-value">¥{{ formatAmount(todayExpense) }}</div>
            <div class="stat-count">{{ todayExpenseCount }} 笔</div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card total-income-card" :style="totalIncomeCardStyle">
          <div class="stat-icon">
            <el-icon><Money /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-label">累计收入</div>
            <div class="stat-value">¥{{ formatAmount(totalIncome) }}</div>
            <div class="stat-count">{{ totalIncomeCount }} 笔</div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card balance-card" :style="balanceCardStyle">
          <div class="stat-icon">
            <el-icon><Coin /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-label">结余</div>
            <div class="stat-value">¥{{ formatAmount(balance) }}</div>
            <div class="stat-count">收支差额</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 快捷操作 -->
    <el-row :gutter="20" class="quick-actions">
      <el-col :span="24">
        <el-card>
          <template #header>
            <span>快捷操作</span>
          </template>
          <div class="action-buttons">
            <el-button type="primary" size="large" @click="goToGiftIncome">
              <el-icon><Plus /></el-icon>
              新增礼金
            </el-button>
            <el-button type="danger" size="large" @click="goToExpense">
              <el-icon><Plus /></el-icon>
              新增支出
            </el-button>
            <el-button type="success" size="large" @click="goToPublic">
              <el-icon><Monitor /></el-icon>
              查看公示
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 最近记录 -->
    <el-row :gutter="20" class="recent-records">
      <el-col :xs="24" :lg="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>最近礼金收入</span>
              <el-button text @click="goToGiftIncome">查看更多</el-button>
            </div>
          </template>
          <el-table :data="recentIncomes" stripe style="width: 100%">
            <el-table-column prop="guestName" label="客人姓名" width="100" />
            <el-table-column prop="relationship" label="关系" width="80" />
            <el-table-column prop="amount" label="金额" width="100">
              <template #default="{ row }">
                <span style="color: #67C23A; font-weight: bold;">¥{{ formatAmount(row.amount) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="recordTime" label="时间" width="140">
              <template #default="{ row }">
                {{ formatDateTime(row.recordTime) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      
      <el-col :xs="24" :lg="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>最近办事支出</span>
              <el-button text @click="goToExpense">查看更多</el-button>
            </div>
          </template>
          <el-table :data="recentExpenses" stripe style="width: 100%">
            <el-table-column prop="purpose" label="用途" width="120" />
            <el-table-column prop="payee" label="领用人" width="100" />
            <el-table-column prop="amount" label="金额" width="100">
              <template #default="{ row }">
                <span style="color: #F56C6C; font-weight: bold;">¥{{ formatAmount(row.amount) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="expenseTime" label="时间" width="140">
              <template #default="{ row }">
                {{ formatDateTime(row.expenseTime) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { Wallet, ShoppingCart, Money, Coin, Plus, Monitor } from '@element-plus/icons-vue'
import { useThemeStore } from '@/stores/theme'
import { useProjectStore } from '@/stores/project'
import { useUserStore } from '@/stores/user'
import { getTodayIncomeStatistics, getTotalIncomeStatistics, getGiftIncomePage } from '@/api/giftIncome'
import { getTodayExpenseStatistics, getTotalExpenseStatistics, getExpensePage } from '@/api/expense'
import type { GiftIncome, Expense } from '@/types'
import dayjs from 'dayjs'

const router = useRouter()
const themeStore = useThemeStore()
const projectStore = useProjectStore()
const userStore = useUserStore()

// 统计数据
const todayIncome = ref(0)
const todayIncomeCount = ref(0)
const todayExpense = ref(0)
const todayExpenseCount = ref(0)
const totalIncome = ref(0)
const totalIncomeCount = ref(0)
const totalExpense = ref(0)
const totalExpenseCount = ref(0)

// 最近记录
const recentIncomes = ref<GiftIncome[]>([])
const recentExpenses = ref<Expense[]>([])

// 计算结余
const balance = computed(() => totalIncome.value - totalExpense.value)

// 卡片样式
const incomeCardStyle = computed(() => ({
  background: `linear-gradient(135deg, ${themeStore.themeConfig.secondary}20, ${themeStore.themeConfig.secondary}40)`,
  borderLeft: `4px solid ${themeStore.themeConfig.secondary}`,
}))

const expenseCardStyle = computed(() => ({
  background: `linear-gradient(135deg, ${themeStore.themeConfig.accent}20, ${themeStore.themeConfig.accent}40)`,
  borderLeft: `4px solid ${themeStore.themeConfig.accent}`,
}))

const totalIncomeCardStyle = computed(() => ({
  background: `linear-gradient(135deg, ${themeStore.themeConfig.primary}20, ${themeStore.themeConfig.primary}40)`,
  borderLeft: `4px solid ${themeStore.themeConfig.primary}`,
}))

const balanceCardStyle = computed(() => ({
  background: `linear-gradient(135deg, #E6A23C20, #E6A23C40)`,
  borderLeft: `4px solid #E6A23C`,
}))

// 格式化金额
const formatAmount = (amount: number) => {
  return amount.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

// 格式化日期时间
const formatDateTime = (datetime: string) => {
  return dayjs(datetime).format('MM-DD HH:mm')
}

// 获取当前项目ID（用于数据过滤）
const getCurrentProjectId = () => {
  // 非系统管理员只显示当前选中项目的数据
  if (userStore.userInfo?.roleCode !== 'admin' && projectStore.currentProject) {
    return projectStore.currentProject.id
  }
  return undefined
}

// 加载统计数据
const loadStatistics = async () => {
  try {
    const projectId = getCurrentProjectId()
    
    const [incomeToday, incomeTotal, expenseToday, expenseTotal] = await Promise.all([
      getTodayIncomeStatistics(projectId),
      getTotalIncomeStatistics(projectId),
      getTodayExpenseStatistics(projectId),
      getTotalExpenseStatistics(projectId),
    ])

    todayIncome.value = incomeToday.amount || 0
    todayIncomeCount.value = incomeToday.count || 0
    totalIncome.value = incomeTotal.amount || 0
    totalIncomeCount.value = incomeTotal.count || 0

    todayExpense.value = expenseToday.amount || 0
    todayExpenseCount.value = expenseToday.count || 0
    totalExpense.value = expenseTotal.amount || 0
    totalExpenseCount.value = expenseTotal.count || 0
  } catch (error) {
    console.error('加载统计数据失败', error)
  }
}

// 加载最近记录
const loadRecentRecords = async () => {
  try {
    const projectId = getCurrentProjectId()
    
    // 加载最近5条礼金收入
    const incomeResult = await getGiftIncomePage({ current: 1, size: 5, projectId })
    recentIncomes.value = incomeResult.records || []

    // 加载最近5条支出
    const expenseResult = await getExpensePage({ current: 1, size: 5, projectId })
    recentExpenses.value = expenseResult.records || []
  } catch (error) {
    console.error('加载最近记录失败', error)
  }
}

// 导航
const goToGiftIncome = () => router.push('/gift-income')
const goToExpense = () => router.push('/expense')
const goToPublic = () => router.push('/public-display')

onMounted(() => {
  loadStatistics()
  loadRecentRecords()
})
</script>

<style scoped lang="scss">
.dashboard {
  .statistics-row {
    margin-bottom: 20px;
    
    .stat-card {
      display: flex;
      align-items: center;
      padding: 20px;
      
      .stat-icon {
        width: 60px;
        height: 60px;
        border-radius: 50%;
        background: rgba(255, 255, 255, 0.3);
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 15px;
        
        .el-icon {
          font-size: 30px;
          color: #fff;
        }
      }
      
      .stat-content {
        flex: 1;
        
        .stat-label {
          font-size: 14px;
          color: #666;
          margin-bottom: 5px;
        }
        
        .stat-value {
          font-size: 24px;
          font-weight: bold;
          color: #333;
          margin-bottom: 5px;
        }
        
        .stat-count {
          font-size: 12px;
          color: #999;
        }
      }
    }
  }
  
  .quick-actions {
    margin-bottom: 20px;
    
    .action-buttons {
      display: flex;
      gap: 15px;
      
      .el-button {
        display: flex;
        align-items: center;
        gap: 5px;
      }
    }
  }
  
  .recent-records {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }
}
</style>
