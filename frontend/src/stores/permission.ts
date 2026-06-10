import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import * as permissionApi from '@/api/permission'
import type { Role, Permission, CurrentUserPermission } from '@/api/permission'

/**
 * 权限管理Store
 */
export const usePermissionStore = defineStore('permission', () => {
  // State
  const userId = ref<number | null>(null)
  const isAdmin = ref(false)
  const roles = ref<Role[]>([])
  const permissions = ref<string[]>([])
  const projectIds = ref<number[]>([])
  const loading = ref(false)

  // Getters
  const hasPermission = computed(() => {
    return (permissionCode: string) => {
      if (isAdmin.value) return true
      return permissions.value.includes(permissionCode)
    }
  })

  const hasAnyPermission = computed(() => {
    return (permissionCodes: string[]) => {
      if (isAdmin.value) return true
      return permissionCodes.some(code => permissions.value.includes(code))
    }
  })

  const hasAllPermissions = computed(() => {
    return (permissionCodes: string[]) => {
      if (isAdmin.value) return true
      return permissionCodes.every(code => permissions.value.includes(code))
    }
  })

  const hasProjectPermission = computed(() => {
    return (projectId: number) => {
      if (isAdmin.value) return true
      return projectIds.value.length === 0 || projectIds.value.includes(projectId)
    }
  })

  const isProjectAdmin = computed(() => {
    return (projectId: number) => {
      // 这里需要额外检查是否为项目管理员
      // 简化处理，实际应该调用API检查
      return isAdmin.value
    }
  })

  // Actions
  /**
   * 初始化用户权限
   */
  const initUserPermission = async (id: number) => {
    loading.value = true
    try {
      const res = await permissionApi.getCurrentUserPermission(id)
      if (res.data) {
        userId.value = id
        isAdmin.value = res.data.isAdmin
        roles.value = res.data.roles
        permissions.value = res.data.permissions
        projectIds.value = res.data.projectIds
      }
    } catch (error) {
      console.error('初始化用户权限失败:', error)
    } finally {
      loading.value = false
    }
  }

  /**
   * 清除用户权限
   */
  const clearUserPermission = () => {
    userId.value = null
    isAdmin.value = false
    roles.value = []
    permissions.value = []
    projectIds.value = []
  }

  /**
   * 刷新用户权限
   */
  const refreshUserPermission = async () => {
    if (userId.value) {
      await initUserPermission(userId.value)
    }
  }

  /**
   * 检查是否有指定权限
   */
  const checkPermission = (permissionCode: string): boolean => {
    return hasPermission.value(permissionCode)
  }

  /**
   * 检查是否有任意一个权限
   */
  const checkAnyPermission = (permissionCodes: string[]): boolean => {
    return hasAnyPermission.value(permissionCodes)
  }

  /**
   * 检查是否有项目权限
   */
  const checkProjectAccess = (projectId: number): boolean => {
    return hasProjectPermission.value(projectId)
  }

  return {
    // State
    userId,
    isAdmin,
    roles,
    permissions,
    projectIds,
    loading,

    // Getters
    hasPermission,
    hasAnyPermission,
    hasAllPermissions,
    hasProjectPermission,
    isProjectAdmin,

    // Actions
    initUserPermission,
    clearUserPermission,
    refreshUserPermission,
    checkPermission,
    checkAnyPermission,
    checkProjectAccess
  }
})
