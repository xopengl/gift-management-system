import request from '@/utils/request'
import type { GiftIncome, PageResult } from '@/types'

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

// 支付方式统计
export interface PaymentTypeStatistics {
  paymentType: number
  paymentTypeName: string
  amount: number
  count: number
}

// 关系统计
export interface RelationshipStatistics {
  relationship: string
  amount: number
  count: number
}

// 新增礼金记录
export const addGiftIncome = (data: GiftIncome): Promise<void> => {
  return request.post('/gift-income', data)
}

// 修改礼金记录
export const updateGiftIncome = (id: number, data: GiftIncome): Promise<void> => {
  return request.put(`/gift-income/${id}`, data)
}

// 删除礼金记录
export const deleteGiftIncome = (id: number): Promise<void> => {
  return request.delete(`/gift-income/${id}`)
}

// 根据ID查询
export const getGiftIncomeById = (id: number): Promise<GiftIncome> => {
  return request.get(`/gift-income/${id}`)
}

// 分页查询礼金记录列表
export const getGiftIncomePage = (params: {
  current?: number
  size?: number
  startDate?: string
  endDate?: string
  guestName?: string
  relationship?: string
  paymentType?: number
  receiver?: string
  projectId?: number
}): Promise<PageResult<GiftIncome>> => {
  return request.get('/gift-income/page', { params })
}

// 获取今日收入统计
export const getTodayIncomeStatistics = (projectId?: number): Promise<TodayStatistics> => {
  return request.get('/gift-income/statistics/today', { params: projectId ? { projectId } : {} })
}

// 获取总收入统计
export const getTotalIncomeStatistics = (projectId?: number): Promise<TotalStatistics> => {
  return request.get('/gift-income/statistics/total', { params: projectId ? { projectId } : {} })
}

// 按支付方式统计
export const statisticsByPaymentType = (params?: { projectId?: number }): Promise<PaymentTypeStatistics[]> => {
  return request.get('/gift-income/statistics/by-payment-type', { params })
}

// 按关系统计
export const statisticsByRelationship = (params?: { projectId?: number }): Promise<RelationshipStatistics[]> => {
  return request.get('/gift-income/statistics/by-relationship', { params })
}

// 导出礼金收入Excel
export const exportGiftIncomeExcel = (params: {
  startDate?: string
  endDate?: string
  guestName?: string
  relationship?: string
  paymentType?: number
  receiver?: string
}): Promise<Blob> => {
  return request.get('/gift-income/export', {
    params,
    responseType: 'blob'
  })
}
