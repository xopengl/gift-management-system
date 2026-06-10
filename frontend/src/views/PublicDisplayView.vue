<template>
  <div class="public-display-page">
    <!-- 统计概览 -->
    <el-row :gutter="20" class="statistics-row">
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card income">
          <div class="stat-icon">
            <el-icon><Wallet /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">¥{{ formatAmount(totalIncome) }}</div>
            <div class="stat-label">累计收入</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card expense">
          <div class="stat-icon">
            <el-icon><ShoppingCart /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">¥{{ formatAmount(totalExpense) }}</div>
            <div class="stat-label">累计支出</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card balance">
          <div class="stat-icon">
            <el-icon><Coin /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">¥{{ formatAmount(balance) }}</div>
            <div class="stat-label">结余</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card count">
          <div class="stat-icon">
            <el-icon><User /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ totalCount }}</div>
            <div class="stat-label">记录总数</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 数据公示表格 -->
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>收支明细公示</span>
              <div class="header-actions">
                <el-radio-group v-model="displayType" @change="handleDisplayTypeChange">
                  <el-radio-button value="all">全部</el-radio-button>
                  <el-radio-button value="income">收入</el-radio-button>
                  <el-radio-button value="expense">支出</el-radio-button>
                </el-radio-group>
                <el-button type="primary" @click="refreshData">
                  <el-icon><Refresh /></el-icon>
                  刷新
                </el-button>
              </div>
            </div>
          </template>

          <!-- 滚动表格容器 -->
          <div class="scroll-table-container" ref="scrollContainerRef">
            <el-table
              v-loading="loading"
              :data="scrollDisplayData"
              stripe
              border
              style="width: 100%"
              :show-header="true"
              class="scroll-table"
            >
              <el-table-column type="index" label="序号" width="60" align="center" />
              <el-table-column label="类型" width="80" align="center">
                <template #default="{ row }">
                  <el-tag :type="row.type === 'income' ? 'success' : 'danger'">
                    {{ row.type === 'income' ? '收入' : '支出' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="time" label="时间" width="160">
                <template #default="{ row }">
                  {{ formatDateTime(row.time) }}
                </template>
              </el-table-column>
              <el-table-column prop="name" label="名称" min-width="120">
                <template #default="{ row }">
                  {{ row.type === 'income' ? row.guestName : row.purpose }}
                </template>
              </el-table-column>
              <el-table-column prop="category" label="分类/关系" width="120">
                <template #default="{ row }">
                  {{ row.type === 'income' ? row.relationship : row.categoryName }}
                </template>
              </el-table-column>
            <el-table-column prop="amount" label="金额" width="150">
              <template #default="{ row }">
                <span
                  :style="{
                    color: row.type === 'income' ? '#67C23A' : '#F56C6C',
                    fontWeight: 'bold',
                    fontSize: '16px'
                  }"
                >
                  {{ row.type === 'income' ? '+' : '-' }}¥{{ formatAmount(row.amount) }}
                </span>
              </template>
            </el-table-column>
              <el-table-column prop="payee" label="经手人/领用人" width="120" />
              <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
            </el-table>
          </div>

          <!-- 分页信息 -->
          <div class="scroll-info">
            <span>共 {{ pagination.total }} 条记录，当前显示最新 {{ Math.min(10, pagination.total) }} 条，滚动循环展示</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 分类统计 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :lg="12">
        <el-card>
          <template #header>收入按支付方式统计</template>
          <div ref="incomeChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="12">
        <el-card>
          <template #header>支出按分类统计</template>
          <div ref="expenseChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted, computed, nextTick, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Wallet, ShoppingCart, Coin, User, Refresh } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getGiftIncomePage, statisticsByPaymentType } from '@/api/giftIncome'
import { getExpensePage, statisticsByCategory } from '@/api/expense'
import { useProjectStore } from '@/stores/project'
import type { GiftIncome, Expense } from '@/types'
import dayjs from 'dayjs'

// 项目状态管理
const projectStore = useProjectStore()

// 统计数据
const totalIncome = ref(0)
const totalExpense = ref(0)
const totalCount = ref(0)

// 计算结余
const balance = computed(() => totalIncome.value - totalExpense.value)

// 显示类型
const displayType = ref('all')

// 表格数据
const loading = ref(false)
const incomeData = ref<GiftIncome[]>([])
const expenseData = ref<Expense[]>([])
const displayData = ref<any[]>([])

// 滚动相关
const scrollContainerRef = ref<HTMLElement>()
const scrollDisplayData = ref<any[]>([])
const scrollIndex = ref(0)
const scrollTimer = ref<number | null>(null)
const SCROLL_INTERVAL = 3000 // 滚动间隔 3秒
const DISPLAY_COUNT = 10 // 显示条数

const pagination = reactive({
  current: 1,
  size: 20,
  total: 0,
})

// 图表引用
const incomeChartRef = ref<HTMLElement>()
const expenseChartRef = ref<HTMLElement>()
let incomeChart: echarts.ECharts | null = null
let expenseChart: echarts.ECharts | null = null

// 格式化金额
const formatAmount = (amount: number) => {
  return amount.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

// 格式化日期时间
const formatDateTime = (datetime: string) => {
  return dayjs(datetime).format('YYYY-MM-DD HH:mm')
}

// 加载收入数据
const loadIncomeData = async () => {
  try {
    const params: any = { current: 1, size: 1000 }
    if (projectStore.currentProjectId) {
      params.projectId = projectStore.currentProjectId
    }
    const res = await getGiftIncomePage(params)
    incomeData.value = res.records || []
    totalIncome.value = incomeData.value.reduce((sum, item) => sum + item.amount, 0)
  } catch (error) {
    console.error('加载收入数据失败', error)
  }
}

// 加载支出数据
const loadExpenseData = async () => {
  try {
    const params: any = { current: 1, size: 1000 }
    if (projectStore.currentProjectId) {
      params.projectId = projectStore.currentProjectId
    }
    const res = await getExpensePage(params)
    expenseData.value = res.records || []
    totalExpense.value = expenseData.value.reduce((sum, item) => sum + item.amount, 0)
  } catch (error) {
    console.error('加载支出数据失败', error)
  }
}

// 合并数据
const mergeData = () => {
  const merged: any[] = []

  incomeData.value.forEach(item => {
    merged.push({
      type: 'income',
      time: item.recordTime,
      guestName: item.guestName,
      relationship: item.relationship,
      amount: item.amount,
      payee: item.receiver,
      remark: item.remark,
    })
  })

  expenseData.value.forEach(item => {
    merged.push({
      type: 'expense',
      time: item.expenseTime,
      purpose: item.purpose,
      categoryName: item.categoryName,
      amount: item.amount,
      payee: item.payee,
      remark: item.remark,
    })
  })

  // 按时间排序
  merged.sort((a, b) => new Date(b.time).getTime() - new Date(a.time).getTime())

  return merged
}

// 过滤数据
const filterData = () => {
  const merged = mergeData()
  let filtered = merged

  if (displayType.value === 'income') {
    filtered = merged.filter(item => item.type === 'income')
  } else if (displayType.value === 'expense') {
    filtered = merged.filter(item => item.type === 'expense')
  }

  pagination.total = filtered.length
  totalCount.value = filtered.length

  // 保存全部数据用于滚动
  displayData.value = filtered
  
  // 启动滚动
  startScroll()
}

// 启动滚动
const startScroll = () => {
  // 清除旧定时器
  if (scrollTimer.value) {
    clearInterval(scrollTimer.value)
    scrollTimer.value = null
  }
  
  scrollIndex.value = 0
  updateScrollDisplay()
  
  // 如果数据超过显示数量，启动滚动
  if (displayData.value.length > DISPLAY_COUNT) {
    scrollTimer.value = window.setInterval(() => {
      scrollIndex.value++
      if (scrollIndex.value >= displayData.value.length) {
        scrollIndex.value = 0
      }
      updateScrollDisplay()
    }, SCROLL_INTERVAL)
  }
}

// 更新滚动显示数据
const updateScrollDisplay = () => {
  const data = displayData.value
  const result = []
  
  for (let i = 0; i < DISPLAY_COUNT; i++) {
    const index = (scrollIndex.value + i) % data.length
    result.push({
      ...data[index],
      _scrollIndex: index + 1
    })
  }
  
  scrollDisplayData.value = result
}

// 停止滚动
const stopScroll = () => {
  if (scrollTimer.value) {
    clearInterval(scrollTimer.value)
    scrollTimer.value = null
  }
}

// 加载所有数据
const loadAllData = async () => {
  loading.value = true
  try {
    await Promise.all([loadIncomeData(), loadExpenseData()])
    filterData()
    initCharts()
  } finally {
    loading.value = false
  }
}

// 显示类型切换
const handleDisplayTypeChange = () => {
  pagination.current = 1
  filterData()
}

// 刷新数据
const refreshData = () => {
  loadAllData()
  ElMessage.success('数据已刷新')
}

// 初始化图表
const initCharts = async () => {
  await nextTick()

  // 收入支付方式统计
  if (incomeChartRef.value) {
    incomeChart = echarts.init(incomeChartRef.value)
    const params: any = {}
    if (projectStore.currentProjectId) {
      params.projectId = projectStore.currentProjectId
    }
    const paymentStats = await statisticsByPaymentType(params)
    const paymentData = paymentStats || []

    incomeChart.setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: '5%' },
      series: [
        {
          type: 'pie',
          radius: ['40%', '70%'],
          center: ['50%', '45%'],
          data: paymentData.map((item: any) => ({
            name: item.payment_type_name,
            value: item.total_amount,
          })),
          label: {
            formatter: '{b}: ¥{c}',
          },
        },
      ],
    })
  }

  // 支出分类统计
  if (expenseChartRef.value) {
    expenseChart = echarts.init(expenseChartRef.value)
    const categoryParams: any = {}
    if (projectStore.currentProjectId) {
      categoryParams.projectId = projectStore.currentProjectId
    }
    const categoryStats = await statisticsByCategory(categoryParams)
    const categoryData = categoryStats || []

    expenseChart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: {
        type: 'category',
        data: categoryData.map((item: any) => item.category_name),
        axisLabel: { rotate: 45 },
      },
      yAxis: { type: 'value' },
      series: [
        {
          type: 'bar',
          data: categoryData.map((item: any) => item.total_amount),
          itemStyle: {
            color: '#F56C6C',
          },
        },
      ],
      grid: {
        left: '3%',
        right: '4%',
        bottom: '15%',
        containLabel: true,
      },
    })
  }
}

// 窗口大小变化时重新渲染图表
window.addEventListener('resize', () => {
  incomeChart?.resize()
  expenseChart?.resize()
})

// 监听项目切换
watch(() => projectStore.currentProjectId, () => {
  loadAllData()
})

// 监听显示类型变化
watch(() => displayType.value, () => {
  scrollIndex.value = 0
  startScroll()
})

onMounted(() => {
  loadAllData()
})

onUnmounted(() => {
  stopScroll()
})
</script>

<style scoped lang="scss">
.public-display-page {
  .statistics-row {
    margin-bottom: 20px;

    .stat-card {
      display: flex;
      align-items: center;
      padding: 20px;
      border-radius: $border-radius-base;
      color: #fff;

      &.income {
        background: linear-gradient(135deg, #67C23A, #85ce61);
      }

      &.expense {
        background: linear-gradient(135deg, #F56C6C, #f89898);
      }

      &.balance {
        background: linear-gradient(135deg, #E6A23C, #ebb563);
      }

      &.count {
        background: linear-gradient(135deg, #409EFF, #79bbff);
      }

      .stat-icon {
        width: 60px;
        height: 60px;
        border-radius: 50%;
        background: rgba(255, 255, 255, 0.2);
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 15px;

        .el-icon {
          font-size: 30px;
        }
      }

      .stat-content {
        .stat-value {
          font-size: 24px;
          font-weight: bold;
          margin-bottom: 5px;
        }

        .stat-label {
          font-size: 14px;
          opacity: 0.9;
        }
      }
    }
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .header-actions {
      display: flex;
      gap: 15px;
    }
  }

  .pagination-wrapper {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
  
  // 滚动表格样式
  .scroll-table-container {
    height: 440px; // 10行数据的高度
    overflow: hidden;
    position: relative;
    
    .scroll-table {
      :deep(.el-table__body-wrapper) {
        overflow: hidden;
      }
      
      // 添加平滑过渡动画
      :deep(.el-table__body) {
        tr {
          transition: background-color 0.3s;
        }
      }
    }
  }
  
  .scroll-info {
    margin-top: 15px;
    padding: 10px;
    background: #f5f7fa;
    border-radius: 4px;
    text-align: center;
    color: #606266;
    font-size: 14px;
  }

  .chart-row {
    margin-top: 20px;

    .chart-container {
      height: 300px;
    }
  }
  
  // 移动端适配
  @media screen and (max-width: 768px) {
    .statistics-row {
      .stat-card {
        padding: 15px;
        
        .stat-icon {
          width: 45px;
          height: 45px;
          
          .el-icon {
            font-size: 22px;
          }
        }
        
        .stat-content {
          .stat-value {
            font-size: 18px;
          }
          
          .stat-label {
            font-size: 12px;
          }
        }
      }
    }
    
    .card-header {
      flex-direction: column;
      gap: 10px;
      align-items: flex-start;
      
      .header-actions {
        width: 100%;
        flex-wrap: wrap;
      }
    }
    
    .scroll-table-container {
      height: 400px;
      overflow-x: auto;
    }
  }
}
</style>
