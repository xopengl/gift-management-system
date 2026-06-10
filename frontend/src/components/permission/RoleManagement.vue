<template>
  <div class="role-management">
    <el-table :data="roles" v-loading="loading" border>
      <el-table-column prop="roleCode" label="角色编码" width="150" />
      <el-table-column prop="roleName" label="角色名称" width="150" />
      <el-table-column prop="description" label="角色描述" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button type="danger" link @click="handleDelete(row)" v-if="!isSystemRole(row.roleCode)">
            删除
          </el-button>
          <el-button type="info" link @click="handleConfigPermission(row)">配置权限</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 编辑角色对话框 -->
    <el-dialog v-model="showEditDialog" title="编辑角色" width="500px">
      <el-form :model="editForm" :rules="editRules" ref="editFormRef" label-width="100px">
        <el-form-item label="角色编码">
          <el-input v-model="editForm.roleCode" disabled />
        </el-form-item>
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="editForm.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色描述" prop="description">
          <el-input v-model="editForm.description" type="textarea" placeholder="请输入角色描述" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="editForm.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" @click="handleUpdateRole" :loading="updating">确定</el-button>
      </template>
    </el-dialog>

    <!-- 配置权限对话框 -->
    <el-dialog v-model="showPermissionDialog" title="配置权限" width="600px">
      <el-transfer
        v-model="selectedPermissions"
        :data="permissionList"
        :titles="['未分配权限', '已分配权限']"
        :props="{ key: 'id', label: 'permissionName' }"
        filterable
        :filter-method="filterPermission"
        filter-placeholder="请输入权限名称"
      />
      <template #footer>
        <el-button @click="showPermissionDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSavePermissions" :loading="savingPermissions">
          保存
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import * as permissionApi from '@/api/permission'
import type { Role, Permission } from '@/api/permission'

const loading = ref(false)
const roles = ref<Role[]>([])

// 编辑角色
const showEditDialog = ref(false)
const updating = ref(false)
const editFormRef = ref<FormInstance>()
const editForm = reactive({
  id: 0,
  roleCode: '',
  roleName: '',
  description: '',
  status: 1
})

const editRules: FormRules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }]
}

// 配置权限
const showPermissionDialog = ref(false)
const savingPermissions = ref(false)
const permissionList = ref<Permission[]>([])
const selectedPermissions = ref<number[]>([])
const currentRoleId = ref<number>(0)

// 加载角色列表
const loadRoles = async () => {
  loading.value = true
  try {
    const res = await permissionApi.getAllRoles()
    // 响应拦截器已经返回 res.data，所以直接使用 res
    roles.value = res || []
  } catch (error) {
    console.error('加载角色列表失败:', error)
    ElMessage.error('加载角色列表失败')
  } finally {
    loading.value = false
  }
}

// 判断是否为系统预设角色
const isSystemRole = (roleCode: string) => {
  return ['ADMIN', 'PROJECT_ADMIN', 'PROJECT_USER'].includes(roleCode)
}

// 编辑角色
const handleEdit = (row: Role) => {
  editForm.id = row.id
  editForm.roleCode = row.roleCode
  editForm.roleName = row.roleName
  editForm.description = row.description || ''
  editForm.status = row.status
  showEditDialog.value = true
}

// 更新角色
const handleUpdateRole = async () => {
  if (!editFormRef.value) return

  await editFormRef.value.validate(async (valid) => {
    if (valid) {
      updating.value = true
      try {
        await permissionApi.updateRole(editForm.id, editForm)
        ElMessage.success('更新角色成功')
        showEditDialog.value = false
        loadRoles()
      } catch (error) {
        console.error('更新角色失败:', error)
        ElMessage.error('更新角色失败')
      } finally {
        updating.value = false
      }
    }
  })
}

// 删除角色
const handleDelete = async (row: Role) => {
  try {
    await ElMessageBox.confirm('确定要删除该角色吗？', '提示', {
      type: 'warning'
    })
    await permissionApi.deleteRole(row.id)
    ElMessage.success('删除角色成功')
    loadRoles()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除角色失败:', error)
      ElMessage.error('删除角色失败')
    }
  }
}

// 配置权限
const handleConfigPermission = async (row: Role) => {
  currentRoleId.value = row.id
  try {
    // 加载所有权限
    const permRes = await permissionApi.getAllPermissions()
    permissionList.value = permRes.data || []

    // 加载角色已有权限
    // 这里需要后端提供查询角色权限的接口，暂时模拟
    selectedPermissions.value = []

    showPermissionDialog.value = true
  } catch (error) {
    console.error('加载权限列表失败:', error)
    ElMessage.error('加载权限列表失败')
  }
}

// 权限搜索过滤
const filterPermission = (query: string, item: Permission) => {
  return item.permissionName.includes(query) || item.permissionCode.includes(query)
}

// 保存权限配置
const handleSavePermissions = async () => {
  savingPermissions.value = true
  try {
    // 这里需要调用后端API保存角色权限关联
    // 暂时模拟成功
    ElMessage.success('保存权限配置成功')
    showPermissionDialog.value = false
  } catch (error) {
    console.error('保存权限配置失败:', error)
    ElMessage.error('保存权限配置失败')
  } finally {
    savingPermissions.value = false
  }
}

onMounted(() => {
  loadRoles()
})
</script>

<style scoped>
.role-management {
  padding: 10px;
}
</style>
