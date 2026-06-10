<template>
  <div class="public-view" :style="containerStyle">
    <div class="public-header">
      <h1 class="title">红白事资金收支出公示</h1>
      <p class="subtitle">公开透明 · 实时更新</p>
    </div>

    <div class="public-content">
      <!-- 统计概览 -->
      <div class="statistics-bar">
        <div class="stat-item">
          <div class="stat-label">累计收入</div>
          <div class="stat-value income">¥{{ formatAmount(totalIncome) }}</div>
        </div>
        <div class="stat-item">
          <div class="stat-label">累计支出</div>
          <div class="stat-value expense">¥{{ formatAmount(totalExpense) }}</div>
        </div>
        <div class="stat-item">
          <div class="stat-label">结余</div>
          <div class="stat-value balance">¥{{ formatAmount(balance) }}</div>
        </div>
      </div>

      <!-- 数据表格 -->
      <div class="data-table-wrapper">
        <h2 class="section-title">收支明细</h2>
        <el-table
          v-loading="loading"
          :data="displayData"
          stripe
          border
          style="width: 100%"
          :header-cell-style="headerCellStyle"
        >
          <el-table-column type="index" label="序号" width="60" align="center" />
          <el-table-column label="类型" width="80" align="center">
            <template #default="{ row }">
              <el-tag :type="row.type === 'income' ? 'success' : 'danger'" size="small">
                {{ row.type === 'income' ? '收入' : '支出' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="time" label="时间" width="140">
            <template #default="{ row }">
              {{ formatDateTime(row.time) }}
            </template>
          </el-table-column>
          <el-table-column prop="name" label="名称" min-width="100">
            <template #default="{ row }">
              {{ row.type === 'income' ? row.guestName : row.purpose }}
            </template>
          </el-table-column>
          <el-table-column prop="category" label="分类/关系" width="100">
            <template #default="{ row }">
              {{ row.type === 'income' ? row.relationship : row.categoryName }}
            </template>
          </el-table-column>
          <el-table-column prop="amount" label="金额" width="120">
            <template #default="{ row }">
              <span
                :style="{
                  color: row.type === 'income' ? '#67C23A' : '#F56C6C',
                  fontWeight: 'bold',
                }"
              >
                {{ row.type === 'income' ? '+' : '-' }}¥{{ formatAmount(row.amount) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="payee" label="经手人" width="100" />
          <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
        </el-table>

        <!-- 分页 -->
        <div class="pagination-wrapper">
          <el-pagination
            v-model:current-page="pagination.current"
            v-model:page-size="pagination.size"
            :total="pagination.total"
            :page-sizes="[20, 50, 100]"
            layout="total, prev, pager, next"
            @current-change="handleCurrentChange"
          />
        </div>
      </div>

      <!-- 分类统计 -->
      <div class="charts-section">
        <el-row :gutter="20">
          <el-col :xs="24" :md="12">
            <div class="chart-card">
              <h3 class="chart-title">收入按支付方式统计</h3>
              <div ref="incomeChartRef" class="chart"></div>
            </div>
          </el-col>
          <el-col :xs="24" :md="12">
            <div class="chart-card">
              <h3 class="chart-title">支出按分类统计</h3>
              <div ref="expenseChartRef" class="chart"></div>
            </div>
          </el-col>
        </el-row>
      </div>
    </div>

    <div class="public-footer">
      <p>数据更新时间：{{ updateTime }}</p>
      <p>本页面仅供查看，如需操作请登录系统</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getGiftIncomePage, statisticsByPaymentType } from '@/api/giftIncome'
import { getExpensePage, statisticsByCategory } from '@/api/expense'
import type { GiftIncome, Expense } from '@/types'
import dayjs from 'dayjs'

// 统计数据
const totalIncome = ref(0)
const totalExpense = ref(0)
const updateTime = ref('')

// 计算结余
const balance = computed(() => totalIncome.value - totalExpense.value)

// 表格数据
const loading = ref(false)
const incomeData = ref<GiftIncome[]>([])
const expenseData = ref<Expense[]>([])
const displayData = ref<any[]>([])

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

// 容器样式
const containerStyle = computed(() => ({
  background: 'linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%)',
  minHeight: '100vh',
}))

// 表头样式
const headerCellStyle = {
  background: '#f5f7fa',
  color: '#606266',
  fontWeight: 'bold',
}

// 格式化金额
const formatAmount = (amount: number) => {
  return amount.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

// 格式化日期时间
const formatDateTime = (datetime: string) => {
  return dayjs(datetime).format('MM-DD HH:mm')
}

// 加载收入数据
const loadIncomeData = async () => {
  try {
    const res = await getGiftIncomePage({ current: 1, size: 1000 })
    incomeData.value = res.records || []
    totalIncome.value = incomeData.value.reduce((sum, item) => sum + item.amount, 0)
  } catch (error) {
    console.error('加载收入数据失败', error)
  }
}

// 加载支出数据
const loadExpenseData = async () => {
  try {
    const res = await getExpensePage({ current: 1, size: 1000 })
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
  pagination.total = merged.length

  // 分页
  const start = (pagination.current - 1) * pagination.size
  const end = start + pagination.size
  displayData.value = merged.slice(start, end)
}

// 加载所有数据
const loadAllData = async () => {
  loading.value = true
  try {
    await Promise.all([loadIncomeData(), loadExpenseData()])
    filterData()
    updateTime.value = dayjs().format('YYYY-MM-DD HH:mm:ss')
    initCharts()
  } finally {
    loading.value = false
  }
}

// 分页
const handleCurrentChange = (val: number) => {
  pagination.current = val
  filterData()
}

// 初始化图表
const initCharts = async () => {
  await nextTick()

  // 收入支付方式统计
  if (incomeChartRef.value) {
    incomeChart = echarts.init(incomeChartRef.value)
    const paymentStats = await statisticsByPaymentType()
    const paymentData = paymentStats || []

    incomeChart.setOption({
      tooltip: { trigger: 'item' },
      series: [
        {
          type: 'pie',
          radius: ['40%', '70%'],
          data: paymentData.map((item: any) => ({
            name: item.payment_type_name,
            value: item.total_amount,
          })),
          label: {
            formatter: '{b}\n¥{c}',
          },
        },
      ],
    })
  }

  // 支出分类统计
  if (expenseChartRef.value) {
    expenseChart = echarts.init(expenseChartRef.value)
    const categoryStats = await statisticsByCategory()
    const categoryData = categoryStats || []

    expenseChart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: {
        type: 'category',
        data: categoryData.map((item: any) => item.category_name),
        axisLabel: { rotate: 45, fontSize: 10 },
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

// 定时刷新
let refreshTimer: NodeJS.Timeout | null = null

onMounted(() => {
  loadAllData()
  // 每30秒自动刷新
  refreshTimer = setInterval(() => {
    loadAllData()
  }, 30000)
})

// 组件卸载时清除定时器
onUnmounted(() => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
  }
})

import { onUnmounted } from 'vue'
</script>

<style scoped lang="scss">
.public-view {
  padding: 40px 20px;

  .public-header {
    text-align: center;
    margin-bottom: 30px;

    .title {
      font-size: 32px;
      color: $color-primary;
      margin-bottom: 10px;
    }

    .subtitle {
      font-size: 16px;
      color: #909399;
    }
  }

  .public-content {
    max-width: 1200px;
    margin: 0 auto;

    .statistics-bar {
      display: flex;
      justify-content: center;
      gap: 40px;
      margin-bottom: 30px;
      padding: 20px;
      background: #fff;
      border-radius: 8px;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);

      .stat-item {
        text-align: center;

        .stat-label {
          font-size: 14px;
          color: #606266;
          margin-bottom: 8px;
        }

        .stat-value {
          font-size: 24px;
          font-weight: bold;

          &.income {
            color: #67C23A;
          }

          &.expense {
            color: #F56C6C;
          }

          &.balance {
            color: #E6A23C;
          }
        }
      }
    }

    .data-table-wrapper {
      background: #fff;
      padding: 20px;
      border-radius: 8px;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
      margin-bottom: 20px;

      .section-title {
        font-size: 18px;
        color: $color-text;
        margin-bottom: 15px;
        padding-bottom: 10px;
        border-bottom: 2px solid $color-primary;
      }

      .pagination-wrapper {
        margin-top: 20px;
        display: flex;
        justify-content: center;
      }
    }

    .charts-section {
      .chart-card {
        background: #fff;
        padding: 20px;
        border-radius: 8px;
        box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
        margin-bottom: 20px;

        .chart-title {
          font-size: 16px;
          color: $color-text;
          margin-bottom: 15px;
          text-align: center;
        }

        .chart {
          height: 280px;
        }
      }
    }
  }

  .public-footer {
    text-align: center;
    margin-top: 30px;
    padding: 20px;
    color: #909399;
    font-size: 12px;

    p {
      margin: 5px 0;
    }
  }
}
</style>
