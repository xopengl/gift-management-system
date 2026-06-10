<template>
  <div class="project-selector">
    <!-- 系统管理员：显示下拉选择器 -->
    <el-dropdown v-if="!isProjectUser" trigger="click" @command="handleCommand">
      <div class="current-project">
        <el-tag :type="currentProjectType" size="small" class="project-type-tag">
          {{ currentProjectTypeName }}
        </el-tag>
        <span class="project-name">{{ currentProjectName }}</span>
        <el-icon class="dropdown-icon"><arrow-down /></el-icon>
      </div>
      <template #dropdown>
        <el-dropdown-menu class="project-dropdown-menu">
          <div class="project-search">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索项目..."
              size="small"
              clearable
              :prefix-icon="Search"
            />
          </div>
          <el-dropdown-item
            v-for="project in filteredProjects"
            :key="project.id"
            :command="project.id"
            :class="{ 'is-active': project.id === currentProjectId }"
          >
            <div class="project-item">
              <el-tag :type="getProjectType(project.projectType)" size="small">
                {{ getProjectTypeName(project.projectType) }}
              </el-tag>
              <span class="item-name">{{ project.projectName }}</span>
              <el-tag
                :type="project.status === 1 ? 'success' : 'info'"
                size="small"
                effect="plain"
                class="status-tag"
              >
                {{ project.status === 1 ? '进行中' : '已归档' }}
              </el-tag>
              <el-icon v-if="project.id === currentProjectId" class="check-icon"><check /></el-icon>
            </div>
            <div class="project-code">{{ project.projectCode }}</div>
          </el-dropdown-item>
          <el-dropdown-item v-if="filteredProjects.length === 0" disabled>
            <div class="no-project">暂无匹配项目</div>
          </el-dropdown-item>
          <el-dropdown-item divided command="create">
            <el-icon><plus /></el-icon>
            <span>新建项目</span>
          </el-dropdown-item>
          <el-dropdown-item command="manage">
            <el-icon><setting /></el-icon>
            <span>项目管理</span>
          </el-dropdown-item>
        </el-dropdown-menu>
      </template>
    </el-dropdown>

    <!-- 项目专属用户：只显示当前项目，不可切换 -->
    <div v-else class="current-project project-user-view">
      <el-tag :type="currentProjectType" size="small" class="project-type-tag">
        {{ currentProjectTypeName }}
      </el-tag>
      <span class="project-name">{{ currentProjectName }}</span>
      <el-tag size="small" type="warning" class="role-tag">{{ userRoleName }}</el-tag>
    </div>

    <!-- 新建项目弹窗 -->
    <ProjectFormDialog
      v-model:visible="createDialogVisible"
      @success="handleCreateSuccess"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowDown, Check, Plus, Setting, Search } from '@element-plus/icons-vue'
import { useProjectStore } from '@/stores/project'
import { useUserStore } from '@/stores/user'
import { getProjectTypeName } from '@/api/project'
import ProjectFormDialog from './ProjectFormDialog.vue'

const router = useRouter()
const projectStore = useProjectStore()
const userStore = useUserStore()

// 搜索关键词
const searchKeyword = ref('')

// 新建项目弹窗显示状态
const createDialogVisible = ref(false)

// 当前项目信息
const currentProjectId = computed(() => projectStore.currentProjectId)
const currentProjectName = computed(() => projectStore.currentProject?.projectName || '请选择项目')
const currentProjectType = computed(() => {
  const type = projectStore.currentProject?.projectType
  return type === 1 ? 'danger' : type === 2 ? 'info' : ''
})
const currentProjectTypeName = computed(() => {
  return getProjectTypeName(projectStore.currentProject?.projectType || 0)
})

// 是否为项目专属用户（非系统管理员，只能访问指定项目）
const isProjectUser = computed(() => projectStore.isProjectUser)

// 用户角色名称
const userRoleName = computed(() => userStore.userInfo?.roleName || '')

// 过滤后的项目列表
const filteredProjects = computed(() => {
  const keyword = searchKeyword.value.trim().toLowerCase()
  if (!keyword) {
    return projectStore.activeProjects
  }
  return projectStore.activeProjects.filter(project =>
    project.projectName.toLowerCase().includes(keyword) ||
    project.projectCode.toLowerCase().includes(keyword)
  )
})

// 获取项目类型样式
const getProjectType = (type: number) => {
  return type === 1 ? 'danger' : type === 2 ? 'info' : ''
}

// 处理下拉菜单命令
const handleCommand = (command: string | number) => {
  if (command === 'create') {
    createDialogVisible.value = true
  } else if (command === 'manage') {
    router.push('/projects')
  } else {
    // 切换项目
    projectStore.setCurrentProjectById(Number(command))
  }
}

// 处理创建成功
const handleCreateSuccess = () => {
  projectStore.loadActiveProjects()
}

// 组件挂载时加载项目列表
onMounted(() => {
  projectStore.loadActiveProjects()
})
</script>

<style scoped lang="scss">
.project-selector {
  .current-project {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 6px 12px;
    border-radius: 4px;
    cursor: pointer;
    transition: background-color 0.3s;

    &:hover {
      background-color: rgba(255, 255, 255, 0.1);
    }

    .project-type-tag {
      font-size: 12px;
    }

    .project-name {
      color: #fff;
      font-size: 14px;
      max-width: 150px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .dropdown-icon {
      color: #fff;
      font-size: 12px;
    }

    &.project-user-view {
      cursor: default;

      &:hover {
        background-color: transparent;
      }

      .role-tag {
        font-size: 11px;
        margin-left: 8px;
      }
    }
  }
}

.project-dropdown-menu {
  min-width: 280px;

  .project-search {
    padding: 8px 12px;
    border-bottom: 1px solid #e4e7ed;
  }

  .project-item {
    display: flex;
    align-items: center;
    gap: 8px;
    width: 100%;

    .item-name {
      flex: 1;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .status-tag {
      font-size: 11px;
    }

    .check-icon {
      color: #67c23a;
      font-size: 14px;
    }
  }

  .project-code {
    font-size: 12px;
    color: #909399;
    margin-top: 4px;
    padding-left: 52px;
  }

  .no-project {
    text-align: center;
    color: #909399;
    padding: 20px;
  }

  :deep(.el-dropdown-menu__item) {
    padding: 8px 16px;
    flex-direction: column;
    align-items: flex-start;

    &.is-active {
      background-color: #ecf5ff;
    }

    &:hover {
      background-color: #f5f7fa;
    }
  }
}
</style>
