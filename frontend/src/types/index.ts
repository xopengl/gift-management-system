// 通用类型定义

// 响应结果
export interface Result<T = any> {
  code: number
  message: string
  data: T
  timestamp: number
}

// 分页结果
export interface PageResult<T = any> {
  total: number
  records: T[]
  current: number
  size: number
  pages: number
}

// 礼金收入
export interface GiftIncome {
  id?: number
  projectId?: number
  recordTime: string
  guestName: string
  relationship: string
  amount: number
  paymentType: number
  paymentTypeName?: string
  receiver: string
  remark?: string
  createTime?: string
}

// 办事支出
export interface Expense {
  id?: number
  projectId?: number
  expenseTime: string
  amount: number
  purpose: string
  categoryId?: number
  categoryName?: string
  payee: string
  paymentMethod: number
  paymentMethodName?: string
  supplier?: string
  invoiceInfo?: string
  remark?: string
  createTime?: string
}

// 用户信息
export interface UserInfo {
  id: number
  username: string
  realName: string
  phone?: string
  email?: string
  roleId: number
  roleName: string
  roleCode: string
  permissions: string[]
  status: number
  theme?: string
  /**
   * 用户关联的项目ID列表（项目管理员/操作员专属）
   */
  projectIds?: number[]
}

// 支出分类
export interface ExpenseCategory {
  id: number
  categoryCode: string
  categoryName: string
  description?: string
  sortOrder: number
  status: number
}

// 统计数据
export interface Statistics {
  totalIncome: number
  totalExpense: number
  balance: number
  incomeCount: number
  expenseCount: number
  todayIncome: number
  todayExpense: number
  todayIncomeCount: number
  todayExpenseCount: number
  incomeByPaymentType?: any[]
  incomeByRelationship?: any[]
  expenseByCategory?: any[]
  trendByDate?: any[]
}

// 主题类型
export type ThemeType = 'red' | 'white' | 'general'

// 主题配置
export interface ThemeConfig {
  primary: string
  secondary: string
  background: string
  accent: string
  text: string
  border: string
}
