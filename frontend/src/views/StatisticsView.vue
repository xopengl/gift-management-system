<template>
  <div class="statistics-page">
    <!-- 时间筛选 -->
    <el-card class="filter-card">
      <el-form :model="filterForm" inline>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="filterForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
          <el-button type="success" @click="handleExport">
            <el-icon><Download /></el-icon>
            导出报表
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 汇总统计 -->
    <el-row :gutter="20" class="summary-row">
      <el-col :xs="24" :sm="12" :md="6">
        <el-statistic title="总收入" :value="summary.totalIncome" prefix="¥" :precision="2" />
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-statistic title="总支出" :value="summary.totalExpense" prefix="¥" :precision="2" />
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-statistic title="结余" :value="summary.balance" prefix="¥" :precision="2" />
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-statistic title="收支比" :value="summary.ratio" suffix="%" :precision="2" />
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="24">
        <el-card>
          <template #header>收支趋势图</template>
          <div ref="trendChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :lg="12">
        <el-card>
          <template #header>收入按关系统计</template>
          <div ref="relationshipChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="12">
        <el-card>
          <template #header>支出按分类统计</template>
          <div ref="categoryChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 详细数据表格 -->
    <el-row :gutter="20" class="table-row">
      <el-col :xs="24" :lg="12">
        <el-card>
          <template #header>收入明细汇总</template>
          <el-table :data="incomeSummary" stripe style="width: 100%">
            <el-table-column prop="relationship" label="关系" />
            <el-table-column prop="count" label="笔数" align="center" />
            <el-table-column prop="amount" label="金额" align="right">
              <template #default="{ row }">
                <span style="color: #67C23A; font-weight: bold;">¥{{ formatAmount(row.amount) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="percentage" label="占比" align="right">
              <template #default="{ row }">
                {{ row.percentage }}%
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="12">
        <el-card>
          <template #header>支出明细汇总</template>
          <el-table :data="expenseSummary" stripe style="width: 100%">
            <el-table-column prop="categoryName" label="分类" />
            <el-table-column prop="count" label="笔数" align="center" />
            <el-table-column prop="amount" label="金额" align="right">
              <template #default="{ row }">
                <span style="color: #F56C6C; font-weight: bold;">¥{{ formatAmount(row.amount) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="percentage" label="占比" align="right">
              <template #default="{ row }">
                {{ row.percentage }}%
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Download } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getGiftIncomePage, statisticsByRelationship } from '@/api/giftIncome'
import { getExpensePage, statisticsByCategory } from '@/api/expense'
import { useProjectStore } from '@/stores/project'
import type { GiftIncome, Expense } from '@/types'
import dayjs from 'dayjs'

// 项目状态管理
const projectStore = useProjectStore()

// 筛选表单
const filterForm = reactive({
  dateRange: [] as string[],
})

// 原始数据
const incomeData = ref<GiftIncome[]>([])
const expenseData = ref<Expense[]>([])

// 汇总数据
const summary = reactive({
  totalIncome: 0,
  totalExpense: 0,
  balance: 0,
  ratio: 0,
})

// 汇总表格数据
const incomeSummary = ref<any[]>([])
const expenseSummary = ref<any[]>([])

// 图表引用
const trendChartRef = ref<HTMLElement>()
const relationshipChartRef = ref<HTMLElement>()
const categoryChartRef = ref<HTMLElement>()
let trendChart: echarts.ECharts | null = null
let relationshipChart: echarts.ECharts | null = null
let categoryChart: echarts.ECharts | null = null

// 格式化金额
const formatAmount = (amount: number) => {
  return amount.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

// 加载数据
const loadData = async () => {
  try {
    const params: any = { current: 1, size: 10000 }
    if (projectStore.currentProjectId) {
      params.projectId = projectStore.currentProjectId
    }
    const [incomeRes, expenseRes] = await Promise.all([
      getGiftIncomePage(params),
      getExpensePage(params),
    ])

    incomeData.value = incomeRes.records || []
    expenseData.value = expenseRes.records || []

    calculateSummary()
    initCharts()
  } catch (error) {
    console.error('加载数据失败', error)
  }
}

// 计算汇总数据
const calculateSummary = () => {
  // 根据时间范围筛选
  let filteredIncome = incomeData.value
  let filteredExpense = expenseData.value

  if (filterForm.dateRange && filterForm.dateRange.length === 2) {
    const startDate = dayjs(filterForm.dateRange[0])
    const endDate = dayjs(filterForm.dateRange[1])

    filteredIncome = incomeData.value.filter(item => {
      const date = dayjs(item.recordTime)
      return date.isAfter(startDate.subtract(1, 'day')) && date.isBefore(endDate.add(1, 'day'))
    })

    filteredExpense = expenseData.value.filter(item => {
      const date = dayjs(item.expenseTime)
      return date.isAfter(startDate.subtract(1, 'day')) && date.isBefore(endDate.add(1, 'day'))
    })
  }

  // 计算汇总
  summary.totalIncome = filteredIncome.reduce((sum, item) => sum + item.amount, 0)
  summary.totalExpense = filteredExpense.reduce((sum, item) => sum + item.amount, 0)
  summary.balance = summary.totalIncome - summary.totalExpense
  summary.ratio = summary.totalIncome > 0 ? (summary.totalExpense / summary.totalIncome * 100) : 0

  // 按关系汇总收入
  const relationshipMap = new Map<string, { count: number; amount: number }>()
  filteredIncome.forEach(item => {
    const key = item.relationship || '其他'
    const current = relationshipMap.get(key) || { count: 0, amount: 0 }
    relationshipMap.set(key, {
      count: current.count + 1,
      amount: current.amount + item.amount,
    })
  })

  incomeSummary.value = Array.from(relationshipMap.entries()).map(([relationship, data]) => ({
    relationship,
    count: data.count,
    amount: data.amount,
    percentage: summary.totalIncome > 0 ? (data.amount / summary.totalIncome * 100).toFixed(2) : '0.00',
  })).sort((a, b) => b.amount - a.amount)

  // 按分类汇总支出
  const categoryMap = new Map<string, { count: number; amount: number }>()
  filteredExpense.forEach(item => {
    const key = item.categoryName || '其他'
    const current = categoryMap.get(key) || { count: 0, amount: 0 }
    categoryMap.set(key, {
      count: current.count + 1,
      amount: current.amount + item.amount,
    })
  })

  expenseSummary.value = Array.from(categoryMap.entries()).map(([categoryName, data]) => ({
    categoryName,
    count: data.count,
    amount: data.amount,
    percentage: summary.totalExpense > 0 ? (data.amount / summary.totalExpense * 100).toFixed(2) : '0.00',
  })).sort((a, b) => b.amount - a.amount)
}

// 初始化图表
const initCharts = async () => {
  await nextTick()

  // 趋势图
  if (trendChartRef.value) {
    trendChart = echarts.init(trendChartRef.value)

    // 按日期分组
    const dateMap = new Map<string, { income: number; expense: number }>()

    incomeData.value.forEach(item => {
      const date = dayjs(item.recordTime).format('MM-DD')
      const current = dateMap.get(date) || { income: 0, expense: 0 }
      dateMap.set(date, { ...current, income: current.income + item.amount })
    })

    expenseData.value.forEach(item => {
      const date = dayjs(item.expenseTime).format('MM-DD')
      const current = dateMap.get(date) || { income: 0, expense: 0 }
      dateMap.set(date, { ...current, expense: current.expense + item.amount })
    })

    const dates = Array.from(dateMap.keys()).sort()
    const incomeValues = dates.map(date => dateMap.get(date)?.income || 0)
    const expenseValues = dates.map(date => dateMap.get(date)?.expense || 0)

    trendChart.setOption({
      tooltip: { trigger: 'axis' },
      legend: { data: ['收入', '支出'] },
      xAxis: { type: 'category', data: dates },
      yAxis: { type: 'value' },
      series: [
        {
          name: '收入',
          type: 'line',
          data: incomeValues,
          smooth: true,
          itemStyle: { color: '#67C23A' },
          areaStyle: { opacity: 0.2 },
        },
        {
          name: '支出',
          type: 'line',
          data: expenseValues,
          smooth: true,
          itemStyle: { color: '#F56C6C' },
          areaStyle: { opacity: 0.2 },
        },
      ],
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    })
  }

  // 收入按关系统计图
  if (relationshipChartRef.value) {
    relationshipChart = echarts.init(relationshipChartRef.value)

    const relationshipParams: any = {}
    if (projectStore.currentProjectId) {
      relationshipParams.projectId = projectStore.currentProjectId
    }
    const relationshipStats = await statisticsByRelationship(relationshipParams)
    const data = relationshipStats || []

    relationshipChart.setOption({
      tooltip: { trigger: 'item' },
      series: [
        {
          type: 'pie',
          radius: '60%',
          data: data.map((item: any) => ({
            name: item.relationship,
            value: item.total_amount,
          })),
          label: { formatter: '{b}: ¥{c}' },
        },
      ],
    })
  }

  // 支出按分类统计图
  if (categoryChartRef.value) {
    categoryChart = echarts.init(categoryChartRef.value)

    const categoryParams: any = {}
    if (projectStore.currentProjectId) {
      categoryParams.projectId = projectStore.currentProjectId
    }
    const categoryStats = await statisticsByCategory(categoryParams)
    const data = categoryStats || []

    categoryChart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      xAxis: {
        type: 'category',
        data: data.map((item: any) => item.category_name),
        axisLabel: { rotate: 45 },
      },
      yAxis: { type: 'value' },
      series: [
        {
          type: 'bar',
          data: data.map((item: any) => item.total_amount),
          itemStyle: { color: '#F56C6C' },
        },
      ],
      grid: { left: '3%', right: '4%', bottom: '15%', containLabel: true },
    })
  }
}

// 搜索
const handleSearch = () => {
  calculateSummary()
}

// 重置
const handleReset = () => {
  filterForm.dateRange = []
  calculateSummary()
}

// 导出
const handleExport = () => {
  ElMessage.info('导出功能开发中...')
}

// 窗口大小变化时重新渲染图表
window.addEventListener('resize', () => {
  trendChart?.resize()
  relationshipChart?.resize()
  categoryChart?.resize()
})

// 监听项目切换
watch(() => projectStore.currentProjectId, () => {
  loadData()
})

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.statistics-page {
  .filter-card {
    margin-bottom: 20px;
  }

  .summary-row {
    margin-bottom: 20px;

    :deep(.el-statistic__content) {
      font-size: 24px;
      font-weight: bold;
      color: $color-primary;
    }
  }

  .chart-row {
    margin-bottom: 20px;

    .chart-container {
      height: 350px;
    }
  }

  .table-row {
    margin-bottom: 20px;
  }
}
</style>
