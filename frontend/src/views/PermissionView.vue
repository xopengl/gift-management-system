<template>
  <div class="permission-management">
    <el-card class="page-header">
      <template #header>
        <div class="card-header">
          <span>权限管理</span>
          <el-button type="primary" @click="showRoleDialog = true" v-if="permissionStore.isAdmin">
            <el-icon><Plus /></el-icon>新增角色
          </el-button>
        </div>
      </template>
      <el-tabs v-model="activeTab">
        <el-tab-pane label="角色管理" name="roles">
          <RoleManagement />
        </el-tab-pane>
        <el-tab-pane label="权限配置" name="permissions">
          <PermissionConfig />
        </el-tab-pane>
        <el-tab-pane label="用户项目分配" name="user-projects">
          <UserProjectAssignment />
        </el-tab-pane>
        <el-tab-pane label="操作日志" name="logs">
          <PermissionLogs />
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 新增角色对话框 -->
    <el-dialog v-model="showRoleDialog" title="新增角色" width="500px">
      <el-form :model="roleForm" :rules="roleRules" ref="roleFormRef" label-width="100px">
        <el-form-item label="角色编码" prop="roleCode">
          <el-input v-model="roleForm.roleCode" placeholder="请输入角色编码" />
        </el-form-item>
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="roleForm.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色描述" prop="description">
          <el-input v-model="roleForm.description" type="textarea" placeholder="请输入角色描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRoleDialog = false">取消</el-button>
        <el-button type="primary" @click="handleCreateRole" :loading="creating">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { usePermissionStore } from '@/stores/permission'
import * as permissionApi from '@/api/permission'
import RoleManagement from '@/components/permission/RoleManagement.vue'
import PermissionConfig from '@/components/permission/PermissionConfig.vue'
import UserProjectAssignment from '@/components/permission/UserProjectAssignment.vue'
import PermissionLogs from '@/components/permission/PermissionLogs.vue'

const permissionStore = usePermissionStore()

// 当前激活的标签页
const activeTab = ref('roles')

// 角色对话框
const showRoleDialog = ref(false)
const creating = ref(false)
const roleFormRef = ref<FormInstance>()

const roleForm = reactive({
  roleCode: '',
  roleName: '',
  description: ''
})

const roleRules: FormRules = {
  roleCode: [{ required: true, message: '请输入角色编码', trigger: 'blur' }],
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }]
}

// 创建角色
const handleCreateRole = async () => {
  if (!roleFormRef.value) return

  await roleFormRef.value.validate(async (valid) => {
    if (valid) {
      creating.value = true
      try {
        await permissionApi.createRole(roleForm)
        ElMessage.success('创建角色成功')
        showRoleDialog.value = false
        // 重置表单
        roleForm.roleCode = ''
        roleForm.roleName = ''
        roleForm.description = ''
      } catch (error) {
        console.error('创建角色失败:', error)
        ElMessage.error('创建角色失败')
      } finally {
        creating.value = false
      }
    }
  })
}
</script>

<style scoped>
.permission-management {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
