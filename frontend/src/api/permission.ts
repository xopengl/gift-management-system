import request from '@/utils/request'

/**
 * 权限管理API
 */

// 角色类型定义
export interface Role {
  id: number
  roleCode: string
  roleName: string
  description: string
  status: number
  createTime: string
  updateTime: string
}

// 权限类型定义
export interface Permission {
  id: number
  permissionCode: string
  permissionName: string
  permissionType: string
  parentId: number
  path: string
  sortOrder: number
  status: number
  createTime: string
}

// 用户项目关联类型定义
export interface UserProject {
  id: number
  userId: number
  projectId: number
  roleType: string
  status: number
  grantBy: number
  grantTime: string
  expireTime: string
  createTime: string
}

// 权限日志类型定义
export interface PermissionLog {
  id: number
  operationType: string
  operatorId: number
  targetUserId: number
  projectId: number
  roleId: number
  reason: string
  operationIp: string
  operationTime: string
  result: number
  errorMsg: string
}

// 当前用户权限信息
export interface CurrentUserPermission {
  isAdmin: boolean
  roles: Role[]
  permissions: string[]
  projectIds: number[]
}

/**
 * 获取当前用户权限信息
 */
export const getCurrentUserPermission = (userId: number) => {
  return request<CurrentUserPermission>({
    url: `/permission/current/${userId}`,
    method: 'get'
  })
}

/**
 * 获取用户角色列表
 */
export const getUserRoles = (userId: number) => {
  return request<Role[]>({
    url: `/permission/user/roles/${userId}`,
    method: 'get'
  })
}

/**
 * 获取用户权限列表
 */
export const getUserPermissions = (userId: number) => {
  return request<string[]>({
    url: `/permission/user/permissions/${userId}`,
    method: 'get'
  })
}

/**
 * 检查用户是否有指定权限
 */
export const checkPermission = (userId: number, permissionCode: string) => {
  return request<boolean>({
    url: '/permission/check',
    method: 'get',
    params: { userId, permissionCode }
  })
}

/**
 * 检查用户是否为管理员
 */
export const checkAdmin = (userId: number) => {
  return request<boolean>({
    url: `/permission/check/admin/${userId}`,
    method: 'get'
  })
}

/**
 * 获取用户有权限的项目列表
 */
export const getUserProjects = (userId: number) => {
  return request<number[]>({
    url: `/permission/user/projects/${userId}`,
    method: 'get'
  })
}

/**
 * 获取用户的项目关联详情列表
 */
export const getUserProjectDetails = (userId: number) => {
  return request<UserProject[]>({
    url: `/permission/user/project-details/${userId}`,
    method: 'get'
  })
}

/**
 * 检查用户是否有项目权限
 */
export const checkProjectPermission = (userId: number, projectId: number) => {
  return request<boolean>({
    url: '/permission/check/project',
    method: 'get',
    params: { userId, projectId }
  })
}

/**
 * 检查用户是否为项目管理员
 */
export const checkProjectAdmin = (userId: number, projectId: number) => {
  return request<boolean>({
    url: '/permission/check/project-admin',
    method: 'get',
    params: { userId, projectId }
  })
}

/**
 * 获取所有角色列表
 */
export const getAllRoles = () => {
  return request<Role[]>({
    url: '/permission/roles',
    method: 'get'
  })
}

/**
 * 创建角色
 */
export const createRole = (data: Partial<Role>) => {
  return request<number>({
    url: '/permission/roles',
    method: 'post',
    data
  })
}

/**
 * 更新角色
 */
export const updateRole = (id: number, data: Partial<Role>) => {
  return request<void>({
    url: `/permission/roles/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除角色
 */
export const deleteRole = (id: number) => {
  return request<void>({
    url: `/permission/roles/${id}`,
    method: 'delete'
  })
}

/**
 * 获取所有权限列表
 */
export const getAllPermissions = () => {
  return request<Permission[]>({
    url: '/permission/permissions',
    method: 'get'
  })
}

/**
 * 创建权限
 */
export const createPermission = (data: Partial<Permission>) => {
  return request<number>({
    url: '/permission/permissions',
    method: 'post',
    data
  })
}

/**
 * 分配角色给用户
 */
export const assignRoleToUser = (userId: number, roleId: number, operatorId: number) => {
  return request<boolean>({
    url: '/permission/assign-role',
    method: 'post',
    params: { userId, roleId, operatorId }
  })
}

/**
 * 撤销用户角色
 */
export const revokeRoleFromUser = (userId: number, roleId: number, operatorId: number) => {
  return request<boolean>({
    url: '/permission/revoke-role',
    method: 'post',
    params: { userId, roleId, operatorId }
  })
}

/**
 * 分配项目给用户
 */
export const assignProjectToUser = (
  userId: number,
  projectId: number,
  roleType: string,
  operatorId: number
) => {
  return request<boolean>({
    url: '/permission/assign-project',
    method: 'post',
    params: { userId, projectId, roleType, operatorId }
  })
}

/**
 * 撤销用户项目权限
 */
export const revokeProjectFromUser = (userId: number, projectId: number, operatorId: number) => {
  return request<boolean>({
    url: '/permission/revoke-project',
    method: 'post',
    params: { userId, projectId, operatorId }
  })
}

/**
 * 获取项目的用户列表
 */
export const getProjectUsers = (projectId: number) => {
  return request<UserProject[]>({
    url: `/permission/project/users/${projectId}`,
    method: 'get'
  })
}

/**
 * 获取权限操作日志
 */
export const getPermissionLogs = (params?: {
  operatorId?: number
  targetUserId?: number
  projectId?: number
}) => {
  return request<PermissionLog[]>({
    url: '/permission/logs',
    method: 'get',
    params
  })
}
