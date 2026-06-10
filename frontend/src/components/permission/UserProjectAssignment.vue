<template>
  <div class="user-project-assignment">
    <el-row :gutter="20">
      <!-- 用户列表 -->
      <el-col :span="8">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>用户列表</span>
              <el-input
                v-model="userSearch"
                placeholder="搜索用户"
                clearable
                size="small"
                style="width: 150px"
              />
            </div>
          </template>
          <el-table
            :data="filteredUsers"
            highlight-current-row
            @current-change="handleUserSelect"
            v-loading="userLoading"
            height="400"
          >
            <el-table-column prop="username" label="用户名" />
            <el-table-column prop="realName" label="姓名" />
          </el-table>
        </el-card>
      </el-col>

      <!-- 项目分配 -->
      <el-col :span="16">
        <el-card v-if="selectedUser">
          <template #header>
            <div class="card-header">
              <span>{{ selectedUser.realName }} 的项目权限</span>
              <el-button type="primary" size="small" @click="showAssignDialog = true">
                <el-icon><Plus /></el-icon>分配项目
              </el-button>
            </div>
          </template>
          <el-table :data="userProjects" v-loading="projectLoading" border>
            <el-table-column prop="projectName" label="项目名称">
              <template #default="{ row }">
                {{ getProjectName(row.projectId) }}
              </template>
            </el-table-column>
            <el-table-column prop="roleType" label="角色类型" width="120">
              <template #default="{ row }">
                <el-tag :type="row.roleType === 'ADMIN' ? 'danger' : 'primary'">
                  {{ row.roleType === 'ADMIN' ? '项目管理员' : '项目操作员' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'danger'">
                  {{ row.status === 1 ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="grantTime" label="授权时间" width="180">
              <template #default="{ row }">
                {{ formatDate(row.grantTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link @click="handleModifyRole(row)">修改</el-button>
                <el-button type="danger" link @click="handleRevoke(row)">撤销</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
        <el-empty v-else description="请选择用户" />
      </el-col>
    </el-row>

    <!-- 分配项目对话框 -->
    <el-dialog v-model="showAssignDialog" title="分配项目权限" width="500px">
      <el-form :model="assignForm" :rules="assignRules" ref="assignFormRef" label-width="100px">
        <el-form-item label="选择项目" prop="projectId">
          <el-select v-model="assignForm.projectId" placeholder="请选择项目" style="width: 100%">
            <el-option
              v-for="project in availableProjects"
              :key="project.id"
              :label="project.projectName"
              :value="project.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="角色类型" prop="roleType">
          <el-radio-group v-model="assignForm.roleType">
            <el-radio value="ADMIN">项目管理员</el-radio>
            <el-radio value="USER">项目操作员</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAssignDialog = false">取消</el-button>
        <el-button type="primary" @click="handleAssign" :loading="assigning">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import * as permissionApi from '@/api/permission'
import * as projectApi from '@/api/project'
import * as userApi from '@/api/user'
import type { UserProject } from '@/api/permission'
import type { Project } from '@/api/project'
import type { User } from '@/api/user'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

// 用户列表
const userLoading = ref(false)
const users = ref<User[]>([])
const userSearch = ref('')
const selectedUser = ref<User | null>(null)

// 项目列表
const allProjects = ref<Project[]>([])

// 用户项目关联
const projectLoading = ref(false)
const userProjects = ref<UserProject[]>([])

// 分配对话框
const showAssignDialog = ref(false)
const assigning = ref(false)
const assignFormRef = ref<FormInstance>()
const assignForm = reactive({
  projectId: null as number | null,
  roleType: 'USER'
})

const assignRules: FormRules = {
  projectId: [{ required: true, message: '请选择项目', trigger: 'change' }],
  roleType: [{ required: true, message: '请选择角色类型', trigger: 'change' }]
}

// 过滤用户
const filteredUsers = computed(() => {
  if (!userSearch.value) return users.value
  const keyword = userSearch.value.toLowerCase()
  return users.value.filter(
    (u) =>
      u.username.toLowerCase().includes(keyword) ||
      u.realName.toLowerCase().includes(keyword)
  )
})

// 可用项目（排除已分配的）
const availableProjects = computed(() => {
  const assignedIds = userProjects.value.map((up) => up.projectId)
  return allProjects.value.filter((p) => !assignedIds.includes(p.id))
})

// 加载用户列表
const loadUsers = async () => {
  userLoading.value = true
  try {
    const res = await userApi.getUserList({ current: 1, size: 1000 })
    // 响应拦截器已经返回 res.data，所以直接使用 res
    users.value = res.records || []
  } catch (error) {
    console.error('加载用户列表失败:', error)
    ElMessage.error('加载用户列表失败')
  } finally {
    userLoading.value = false
  }
}

// 加载项目列表
const loadProjects = async () => {
  try {
    const res = await projectApi.getProjectList({ current: 1, size: 1000 })
    // 响应拦截器已经返回 res.data，所以直接使用 res
    allProjects.value = res.records || []
  } catch (error) {
    console.error('加载项目列表失败:', error)
  }
}

// 加载用户项目关联
const loadUserProjects = async (userId: number) => {
  projectLoading.value = true
  try {
    const res = await permissionApi.getUserProjectDetails(userId)
    userProjects.value = res || []
  } catch (error) {
    console.error('加载用户项目权限失败:', error)
    ElMessage.error('加载用户项目权限失败')
  } finally {
    projectLoading.value = false
  }
}

// 选择用户
const handleUserSelect = (user: User) => {
  selectedUser.value = user
  if (user) {
    loadUserProjects(user.id)
  }
}

// 获取项目名称
const getProjectName = (projectId: number) => {
  const project = allProjects.value.find((p) => p.id === projectId)
  return project?.projectName || '未知项目'
}

// 格式化日期
const formatDate = (dateStr: string) => {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString()
}

// 分配项目
const handleAssign = async () => {
  if (!assignFormRef.value || !selectedUser.value) return

  await assignFormRef.value.validate(async (valid) => {
    if (valid) {
      assigning.value = true
      try {
        await permissionApi.assignProjectToUser(
          selectedUser.value.id,
          assignForm.projectId!,
          assignForm.roleType,
          userStore.userInfo?.id || 0
        )
        ElMessage.success('分配项目权限成功')
        showAssignDialog.value = false
        loadUserProjects(selectedUser.value.id)
        // 重置表单
        assignForm.projectId = null
        assignForm.roleType = 'USER'
      } catch (error) {
        console.error('分配项目权限失败:', error)
        ElMessage.error('分配项目权限失败')
      } finally {
        assigning.value = false
      }
    }
  })
}

// 修改角色
const handleModifyRole = async (row: UserProject) => {
  if (!selectedUser.value) return

  const newRoleType = row.roleType === 'ADMIN' ? 'USER' : 'ADMIN'
  try {
    await permissionApi.assignProjectToUser(
      selectedUser.value.id,
      row.projectId,
      newRoleType,
      userStore.userInfo?.id || 0
    )
    ElMessage.success('修改角色成功')
    loadUserProjects(selectedUser.value.id)
  } catch (error) {
    console.error('修改角色失败:', error)
    ElMessage.error('修改角色失败')
  }
}

// 撤销权限
const handleRevoke = async (row: UserProject) => {
  if (!selectedUser.value) return

  try {
    await ElMessageBox.confirm('确定要撤销该用户的项目权限吗？', '提示', {
      type: 'warning'
    })
    await permissionApi.revokeProjectFromUser(
      selectedUser.value.id,
      row.projectId,
      userStore.userInfo?.id || 0
    )
    ElMessage.success('撤销权限成功')
    loadUserProjects(selectedUser.value.id)
  } catch (error) {
    if (error !== 'cancel') {
      console.error('撤销权限失败:', error)
      ElMessage.error('撤销权限失败')
    }
  }
}

onMounted(() => {
  loadUsers()
  loadProjects()
})
</script>

<style scoped>
.user-project-assignment {
  padding: 10px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
