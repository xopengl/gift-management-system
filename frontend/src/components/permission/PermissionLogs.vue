<template>
  <div class="permission-logs">
    <el-form :inline="true" :model="searchForm" class="search-form">
      <el-form-item label="操作人">
        <el-input v-model="searchForm.operatorId" placeholder="操作人ID" clearable />
      </el-form-item>
      <el-form-item label="目标用户">
        <el-input v-model="searchForm.targetUserId" placeholder="目标用户ID" clearable />
      </el-form-item>
      <el-form-item label="项目">
        <el-input v-model="searchForm.projectId" placeholder="项目ID" clearable />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>查询
        </el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="logs" v-loading="loading" border>
      <el-table-column prop="id" label="日志ID" width="80" />
      <el-table-column prop="operationType" label="操作类型" width="100">
        <template #default="{ row }">
          <el-tag :type="getOperationTypeTag(row.operationType)">
            {{ getOperationTypeLabel(row.operationType) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="operatorId" label="操作人" width="100" />
      <el-table-column prop="targetUserId" label="目标用户" width="100" />
      <el-table-column prop="projectId" label="项目ID" width="100">
        <template #default="{ row }">
          {{ row.projectId || '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="roleId" label="角色ID" width="100">
        <template #default="{ row }">
          {{ row.roleId || '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="reason" label="操作原因" show-overflow-tooltip />
      <el-table-column prop="operationIp" label="操作IP" width="130" />
      <el-table-column prop="operationTime" label="操作时间" width="180">
        <template #default="{ row }">
          {{ formatDate(row.operationTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="result" label="结果" width="80">
        <template #default="{ row }">
          <el-tag :type="row.result === 1 ? 'success' : 'danger'">
            {{ row.result === 1 ? '成功' : '失败' }}
          </el-tag>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-model:current-page="pagination.current"
      v-model:page-size="pagination.size"
      :total="pagination.total"
      :page-sizes="[10, 20, 50, 100]"
      layout="total, sizes, prev, pager, next"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      style="margin-top: 20px; justify-content: flex-end"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import * as permissionApi from '@/api/permission'
import type { PermissionLog } from '@/api/permission'

const loading = ref(false)
const logs = ref<PermissionLog[]>([])

// 搜索表单
const searchForm = reactive({
  operatorId: '',
  targetUserId: '',
  projectId: ''
})

// 分页
const pagination = reactive({
  current: 1,
  size: 20,
  total: 0
})

// 获取操作类型标签样式
const getOperationTypeTag = (type: string) => {
  switch (type) {
    case 'GRANT':
      return 'success'
    case 'REVOKE':
      return 'danger'
    case 'MODIFY':
      return 'warning'
    default:
      return ''
  }
}

// 获取操作类型标签文本
const getOperationTypeLabel = (type: string) => {
  switch (type) {
    case 'GRANT':
      return '授权'
    case 'REVOKE':
      return '撤销'
    case 'MODIFY':
      return '修改'
    default:
      return type
  }
}

// 格式化日期
const formatDate = (dateStr: string) => {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString()
}

// 加载日志
const loadLogs = async () => {
  loading.value = true
  try {
    const params: any = {}
    if (searchForm.operatorId) {
      params.operatorId = Number(searchForm.operatorId)
    }
    if (searchForm.targetUserId) {
      params.targetUserId = Number(searchForm.targetUserId)
    }
    if (searchForm.projectId) {
      params.projectId = Number(searchForm.projectId)
    }

    const res = await permissionApi.getPermissionLogs(params)
    // 响应拦截器已经返回 res.data，所以直接使用 res
    logs.value = res || []
    pagination.total = logs.value.length
  } catch (error) {
    console.error('加载权限日志失败:', error)
    ElMessage.error('加载权限日志失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  loadLogs()
}

// 重置
const handleReset = () => {
  searchForm.operatorId = ''
  searchForm.targetUserId = ''
  searchForm.projectId = ''
  handleSearch()
}

// 分页大小变化
const handleSizeChange = (size: number) => {
  pagination.size = size
  loadLogs()
}

// 页码变化
const handleCurrentChange = (current: number) => {
  pagination.current = current
  loadLogs()
}

onMounted(() => {
  loadLogs()
})
</script>

<style scoped>
.permission-logs {
  padding: 10px;
}

.search-form {
  margin-bottom: 20px;
}
</style>
