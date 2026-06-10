import request from '@/utils/request'
import type { Expense, PageResult, ExpenseCategory } from '@/types'

// 今日统计
export interface TodayStatistics {
  amount: number
  count: number
}

// 总统计
export interface TotalStatistics {
  amount: number
  count: number
}

// 分类统计
export interface CategoryStatistics {
  categoryId: number
  categoryName: string
  amount: number
  count: number
}

// 新增支出记录
export const addExpense = (data: Expense): Promise<void> => {
  return request.post('/expense', data)
}

// 修改支出记录
export const updateExpense = (id: number, data: Expense): Promise<void> => {
  return request.put(`/expense/${id}`, data)
}

// 删除支出记录
export const deleteExpense = (id: number): Promise<void> => {
  return request.delete(`/expense/${id}`)
}

// 根据ID查询
export const getExpenseById = (id: number): Promise<Expense> => {
  return request.get(`/expense/${id}`)
}

// 分页查询支出记录列表
export const getExpensePage = (params: {
  current?: number
  size?: number
  startDate?: string
  endDate?: string
  purpose?: string
  categoryId?: number
  payee?: string
  paymentMethod?: number
  projectId?: number
}): Promise<PageResult<Expense>> => {
  return request.get('/expense/page', { params })
}

// 获取今日支出统计
export const getTodayExpenseStatistics = (projectId?: number): Promise<TodayStatistics> => {
  return request.get('/expense/statistics/today', { params: projectId ? { projectId } : {} })
}

// 获取总支出统计
export const getTotalExpenseStatistics = (projectId?: number): Promise<TotalStatistics> => {
  return request.get('/expense/statistics/total', { params: projectId ? { projectId } : {} })
}

// 按用途分类统计
export const statisticsByCategory = (params?: { projectId?: number }): Promise<CategoryStatistics[]> => {
  return request.get('/expense/statistics/by-category', { params })
}

// 获取支出分类列表
export const getExpenseCategories = (): Promise<ExpenseCategory[]> => {
  return request.get('/expense/categories')
}

// 导出办事支出Excel
export const exportExpenseExcel = (params: {
  startDate?: string
  endDate?: string
  purpose?: string
  categoryId?: number
  payee?: string
  paymentMethod?: number
}): Promise<Blob> => {
  return request.get('/expense/export', {
    params,
    responseType: 'blob'
  })
}
