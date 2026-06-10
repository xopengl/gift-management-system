import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { Project } from '@/api/project'
import { getActiveProjects, getProjectById } from '@/api/project'
import { useUserStore } from './user'

export const useProjectStore = defineStore('project', () => {
  // 当前选中的项目
  const currentProject = ref<Project | null>(null)
  // 进行中项目列表（原始数据）
  const allActiveProjects = ref<Project[]>([])
  // 加载状态
  const loading = ref(false)

  // 当前项目ID
  const currentProjectId = computed(() => currentProject.value?.id)

  // 当前项目是否可编辑
  const isCurrentProjectEditable = computed(() => {
    return currentProject.value?.status === 1
  })

  // 当前项目是否已归档
  const isCurrentProjectArchived = computed(() => {
    return currentProject.value?.status === 0
  })

  // 根据用户权限过滤后的项目列表
  const activeProjects = computed(() => {
    const userStore = useUserStore()
    const userInfo = userStore.userInfo

    // 未登录或没有用户信息，返回空数组
    if (!userInfo) {
      return []
    }

    // 系统管理员可以查看所有项目
    if (userInfo.roleCode === 'admin') {
      return allActiveProjects.value
    }

    // 项目管理员/操作员只能查看关联的项目
    // 如果没有分配项目，返回空数组
    if (!userInfo.projectIds || userInfo.projectIds.length === 0) {
      return []
    }

    return allActiveProjects.value.filter(project =>
      userInfo.projectIds?.includes(project.id)
    )
  })

  // 是否为项目专属用户（非系统管理员，且已分配项目）
  const isProjectUser = computed(() => {
    const userStore = useUserStore()
    const userInfo = userStore.userInfo
    // 必须是项目管理员或项目操作员角色
    return userInfo && (userInfo.roleCode === 'project_admin' || userInfo.roleCode === 'project_operator')
  })

  // 加载进行中项目列表
  const loadActiveProjects = async () => {
    loading.value = true
    try {
      const res = await getActiveProjects()
      allActiveProjects.value = res

      // 根据用户权限过滤
      const userStore = useUserStore()
      const userInfo = userStore.userInfo
      let filteredProjects = res

      if (userInfo && userInfo.roleCode !== 'admin' && userInfo.projectIds && userInfo.projectIds.length > 0) {
        filteredProjects = res.filter(project =>
          userInfo.projectIds?.includes(project.id)
        )
      }

      // 如果没有选中项目且有权限访问的项目，默认选中第一个
      if (!currentProject.value && filteredProjects.length > 0) {
        currentProject.value = filteredProjects[0]
      } else if (filteredProjects.length === 0) {
        // 如果没有权限访问任何项目，清空当前项目
        currentProject.value = null
      }
    } finally {
      loading.value = false
    }
  }

  // 设置当前项目
  const setCurrentProject = (project: Project | null) => {
    currentProject.value = project
  }

  // 根据ID设置当前项目
  const setCurrentProjectById = async (id: number) => {
    const project = activeProjects.value.find(p => p.id === id)
    if (project) {
      currentProject.value = project
    } else {
      // 从服务器获取
      try {
        const res = await getProjectById(id)
        currentProject.value = res
      } catch (error) {
        console.error('获取项目失败:', error)
      }
    }
  }

  // 刷新当前项目
  const refreshCurrentProject = async () => {
    if (currentProject.value?.id) {
      try {
        const res = await getProjectById(currentProject.value.id)
        currentProject.value = res
      } catch (error) {
        console.error('刷新项目失败:', error)
      }
    }
  }

  // 清空当前项目
  const clearCurrentProject = () => {
    currentProject.value = null
  }

  return {
    currentProject,
    activeProjects,
    allActiveProjects,
    loading,
    currentProjectId,
    isCurrentProjectEditable,
    isCurrentProjectArchived,
    isProjectUser,
    loadActiveProjects,
    setCurrentProject,
    setCurrentProjectById,
    refreshCurrentProject,
    clearCurrentProject
  }
})
