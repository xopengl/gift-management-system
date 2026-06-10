<template>
  <div class="permission-config">
    <el-alert
      title="权限说明"
      description="系统采用RBAC权限模型，权限分为菜单权限、按钮权限和API权限三类。请谨慎配置权限，确保权限分配符合最小权限原则。"
      type="info"
      show-icon
      :closable="false"
      style="margin-bottom: 20px"
    />

    <el-table :data="permissions" v-loading="loading" border>
      <el-table-column prop="permissionCode" label="权限编码" width="200" />
      <el-table-column prop="permissionName" label="权限名称" width="150" />
      <el-table-column prop="permissionType" label="权限类型" width="100">
        <template #default="{ row }">
          <el-tag :type="getTypeTagType(row.permissionType)">
            {{ getTypeLabel(row.permissionType) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="path" label="权限路径" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as permissionApi from '@/api/permission'
import type { Permission } from '@/api/permission'

const loading = ref(false)
const permissions = ref<Permission[]>([])

// 获取权限类型标签样式
const getTypeTagType = (type: string) => {
  switch (type) {
    case 'MENU':
      return 'primary'
    case 'BUTTON':
      return 'warning'
    case 'API':
      return 'info'
    default:
      return ''
  }
}

// 获取权限类型标签文本
const getTypeLabel = (type: string) => {
  switch (type) {
    case 'MENU':
      return '菜单'
    case 'BUTTON':
      return '按钮'
    case 'API':
      return '接口'
    default:
      return type
  }
}

// 加载权限列表
const loadPermissions = async () => {
  loading.value = true
  try {
    const res = await permissionApi.getAllPermissions()
    // 响应拦截器已经返回 res.data，所以直接使用 res
    permissions.value = res || []
  } catch (error) {
    console.error('加载权限列表失败:', error)
    ElMessage.error('加载权限列表失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadPermissions()
})
</script>

<style scoped>
.permission-config {
  padding: 10px;
}
</style>
