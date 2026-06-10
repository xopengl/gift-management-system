import request from '@/utils/request'
import type { UserInfo } from '@/types'

// 登录响应
export interface LoginResponse {
  token: string
  userInfo: UserInfo
}

// 用户类型
export interface User {
  id: number
  username: string
  realName: string
  phone: string
  email: string
  status: number
  lastLoginTime: string
  createTime: string
}

// 分页响应
export interface PageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
}

// 分页请求参数
export interface PageParams {
  current?: number
  size?: number
  [key: string]: any
}

// 登录
export const login = (data: { username: string; password: string }): Promise<LoginResponse> => {
  return request.post('/auth/login', data)
}

// 获取用户信息
export const getUserInfo = (): Promise<UserInfo> => {
  return request.get('/auth/info')
}

// 登出
export const logout = (): Promise<void> => {
  return request.post('/auth/logout')
}

// 修改密码
export const changePassword = (data: { oldPassword: string; newPassword: string }): Promise<void> => {
  return request.put('/auth/password', data)
}

// 更新主题
export const updateTheme = (theme: string): Promise<void> => {
  return request.put('/auth/theme', { theme })
}

// 获取用户列表
export const getUserList = (params: PageParams): Promise<PageResult<User>> => {
  return request.get('/user', { params })
}

// 创建用户
export const createUser = (data: Partial<User> & { password: string }): Promise<void> => {
  return request.post('/user', data)
}

// 更新用户
export const updateUser = (id: number, data: Partial<User>): Promise<void> => {
  return request.put(`/user/${id}`, data)
}

// 删除用户
export const deleteUser = (id: number): Promise<void> => {
  return request.delete(`/user/${id}`)
}

// 重置密码
export const resetPassword = (id: number, newPassword: string): Promise<void> => {
  return request.put(`/user/${id}/password`, { newPassword })
}
