import request from '@/utils/request'

// 项目类型
export interface Project {
  id: number
  projectCode: string
  projectName: string
  projectType: number
  startDate: string
  endDate: string
  description: string
  status: number
  archiveTime: string
  archiveBy: string
  archiveReason: string
  createdBy: string
  createdTime: string
  updatedBy: string
  updatedTime: string
}

// 项目操作日志
export interface ProjectOperationLog {
  id: number
  projectId: number
  operationType: string
  operationBy: string
  operationTime: string
  operationIp: string
  reason: string
}

// 项目概览
export interface ProjectOverview {
  project: Project
  totalIncome: number
  incomeCount: number
  totalExpense: number
  expenseCount: number
  balance: number
  recentIncomes: any[]
  recentExpenses: any[]
}

// 创建项目请求
export interface CreateProjectRequest {
  projectName: string
  projectType: number
  startDate?: string
  endDate?: string
  description?: string
}

// 更新项目请求
export interface UpdateProjectRequest {
  projectName: string
  projectType: number
  startDate?: string
  endDate?: string
  description?: string
}

// 归档/撤回归档请求
export interface ArchiveProjectRequest {
  password: string
  reason: string
}

// 分页响应
export interface PageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}

// 项目类型选项
export const PROJECT_TYPE_OPTIONS = [
  { label: '红事', value: 1 },
  { label: '白事', value: 2 }
]

// 项目状态选项
export const PROJECT_STATUS_OPTIONS = [
  { label: '已归档', value: 0 },
  { label: '进行中', value: 1 }
]

// 获取项目类型名称
export function getProjectTypeName(type: number): string {
  const option = PROJECT_TYPE_OPTIONS.find(item => item.value === type)
  return option?.label || '未知'
}

// 获取项目状态名称
export function getProjectStatusName(status: number): string {
  const option = PROJECT_STATUS_OPTIONS.find(item => item.value === status)
  return option?.label || '未知'
}

// 创建项目
export function createProject(data: CreateProjectRequest) {
  return request<Project>({
    url: '/project',
    method: 'post',
    data
  })
}

// 更新项目
export function updateProject(id: number, data: UpdateProjectRequest) {
  return request<Project>({
    url: `/project/${id}`,
    method: 'put',
    data
  })
}

// 删除项目
export function deleteProject(id: number) {
  return request<void>({
    url: `/project/${id}`,
    method: 'delete'
  })
}

// 根据ID查询项目
export function getProjectById(id: number) {
  return request<Project>({
    url: `/project/${id}`,
    method: 'get'
  })
}

// 分页查询项目列表
export function getProjectPage(
  current: number = 1,
  size: number = 20,
  status?: number,
  projectType?: number,
  keyword?: string
) {
  return request<PageResult<Project>>({
    url: '/project/page',
    method: 'get',
    params: { current, size, status, projectType, keyword }
  })
}

// 获取项目列表（兼容旧接口）
export function getProjectList(params: { current?: number; size?: number; [key: string]: any }) {
  return request<PageResult<Project>>({
    url: '/project/page',
    method: 'get',
    params: { current: params.current || 1, size: params.size || 1000 }
  })
}

// 查询所有进行中项目
export function getActiveProjects() {
  return request<Project[]>({
    url: '/project/list/active',
    method: 'get'
  })
}

// 归档项目
export function archiveProject(id: number, data: ArchiveProjectRequest) {
  return request<void>({
    url: `/project/${id}/archive`,
    method: 'post',
    data
  })
}

// 撤回归档
export function unarchiveProject(id: number, data: ArchiveProjectRequest) {
  return request<void>({
    url: `/project/${id}/unarchive`,
    method: 'post',
    data
  })
}

// 获取项目操作日志
export function getProjectOperationLogs(id: number) {
  return request<ProjectOperationLog[]>({
    url: `/project/${id}/logs`,
    method: 'get'
  })
}

// 获取项目概览
export function getProjectOverview(id: number) {
  return request<ProjectOverview>({
    url: `/project/${id}/overview`,
    method: 'get'
  })
}

// 检查项目是否可编辑
export function isProjectEditable(id: number) {
  return request<boolean>({
    url: `/project/${id}/editable`,
    method: 'get'
  })
}
