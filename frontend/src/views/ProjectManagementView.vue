<template>
  <div class="project-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">项目管理</span>
          <el-button type="primary" @click="handleCreate">
            <el-icon><plus /></el-icon>
            新建项目
          </el-button>
        </div>
      </template>

      <!-- 搜索筛选 -->
      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="项目类型">
          <el-select v-model="searchForm.projectType" placeholder="全部类型" clearable style="width: 120px">
            <el-option label="红事" :value="1" />
            <el-option label="白事" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="项目状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 120px">
            <el-option label="进行中" :value="1" />
            <el-option label="已归档" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="项目名称/编码"
            clearable
            style="width: 200px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><search /></el-icon>
            查询
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 项目列表 -->
      <el-table
        v-loading="loading"
        :data="projectList"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column prop="projectCode" label="项目编码" width="140" />
        <el-table-column prop="projectName" label="项目名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="projectType" label="类型" width="80">
          <template #default="{ row }">
            <el-tag :type="row.projectType === 1 ? 'danger' : 'info'">
              {{ row.projectType === 1 ? '红事' : '白事' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="日期范围" width="180">
          <template #default="{ row }">
            {{ formatDateRange(row.startDate, row.endDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '进行中' : '已归档' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdTime" label="创建时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.createdTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">
              查看
            </el-button>
            <el-button
              v-if="row.status === 1"
              type="primary"
              link
              size="small"
              @click="handleEdit(row)"
            >
              编辑
            </el-button>
            <el-button type="primary" link size="small" @click="handleOverview(row)">
              概览
            </el-button>
            <el-button
              v-if="row.status === 1"
              type="warning"
              link
              size="small"
              @click="handleArchive(row)"
            >
              归档
            </el-button>
            <el-button
              v-if="row.status === 0"
              type="success"
              link
              size="small"
              @click="handleUnarchive(row)"
            >
              撤回归档
            </el-button>
            <el-button
              v-if="row.status === 1 && isSystemAdmin"
              type="danger"
              link
              size="small"
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新建/编辑项目弹窗 -->
    <ProjectFormDialog
      v-model:visible="formDialogVisible"
      :project="currentProject"
      @success="handleFormSuccess"
    />

    <!-- 归档/撤回归档弹窗 -->
    <ArchiveDialog
      v-model:visible="archiveDialogVisible"
      :project="currentProject"
      :is-archive="isArchiveAction"
      @success="handleArchiveSuccess"
    />

    <!-- 项目概览弹窗 -->
    <ProjectOverviewDialog
      v-model:visible="overviewDialogVisible"
      :project-id="currentProject?.id"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { getProjectPage, deleteProject, type Project } from '@/api/project'
import ProjectFormDialog from '@/components/ProjectFormDialog.vue'
import ArchiveDialog from '@/components/ArchiveDialog.vue'
import ProjectOverviewDialog from '@/components/ProjectOverviewDialog.vue'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

// 是否为系统管理员（只有系统管理员才能删除项目）
const isSystemAdmin = computed(() => userStore.userInfo?.roleCode === 'admin')

// 加载状态
const loading = ref(false)

// 项目列表
const projectList = ref<Project[]>([])

// 搜索表单
const searchForm = reactive({
  projectType: undefined as number | undefined,
  status: undefined as number | undefined,
  keyword: ''
})

// 分页
const pagination = reactive({
  current: 1,
  size: 20,
  total: 0
})

// 弹窗显示状态
const formDialogVisible = ref(false)
const archiveDialogVisible = ref(false)
const overviewDialogVisible = ref(false)

// 当前操作的项目
const currentProject = ref<Project>()

// 是否为归档操作（false为撤回归档）
const isArchiveAction = ref(true)

// 加载项目列表
const loadProjectList = async () => {
  loading.value = true
  try {
    const res = await getProjectPage(
      pagination.current,
      pagination.size,
      searchForm.status,
      searchForm.projectType,
      searchForm.keyword
    )
    projectList.value = res.records
    pagination.total = res.total
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  loadProjectList()
}

// 重置
const handleReset = () => {
  searchForm.projectType = undefined
  searchForm.status = undefined
  searchForm.keyword = ''
  pagination.current = 1
  loadProjectList()
}

// 分页大小变化
const handleSizeChange = (val: number) => {
  pagination.size = val
  loadProjectList()
}

// 页码变化
const handleCurrentChange = (val: number) => {
  pagination.current = val
  loadProjectList()
}

// 新建项目
const handleCreate = () => {
  currentProject.value = undefined
  formDialogVisible.value = true
}

// 编辑项目
const handleEdit = (row: Project) => {
  currentProject.value = row
  formDialogVisible.value = true
}

// 查看项目
const handleView = (row: Project) => {
  // TODO: 跳转到项目详情页
  ElMessage.info('项目详情功能开发中')
}

// 项目概览
const handleOverview = (row: Project) => {
  currentProject.value = row
  overviewDialogVisible.value = true
}

// 归档项目
const handleArchive = (row: Project) => {
  currentProject.value = row
  isArchiveAction.value = true
  archiveDialogVisible.value = true
}

// 撤回归档
const handleUnarchive = (row: Project) => {
  currentProject.value = row
  isArchiveAction.value = false
  archiveDialogVisible.value = true
}

// 删除项目
const handleDelete = (row: Project) => {
  ElMessageBox.confirm(
    `确定要删除项目 "${row.projectName}" 吗？删除后不可恢复！`,
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteProject(row.id)
      ElMessage.success('删除成功')
      loadProjectList()
    } catch (error) {
      console.error('删除项目失败:', error)
    }
  }).catch(() => {
    // 取消删除
  })
}

// 表单提交成功
const handleFormSuccess = () => {
  loadProjectList()
}

// 归档/撤回归档成功
const handleArchiveSuccess = () => {
  loadProjectList()
}

// 格式化日期范围
const formatDateRange = (start?: string, end?: string) => {
  if (!start && !end) return '-'
  if (start && !end) return start
  if (!start && end) return `至 ${end}`
  return `${start} ~ ${end}`
}

// 格式化日期时间
const formatDateTime = (datetime?: string) => {
  if (!datetime) return '-'
  return datetime.replace('T', ' ').substring(0, 16)
}

// 组件挂载时加载数据
onMounted(() => {
  loadProjectList()
})
</script>

<style scoped lang="scss">
.project-management {
  padding: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .title {
      font-size: 18px;
      font-weight: bold;
    }
  }

  .search-form {
    margin-bottom: 20px;
  }

  .pagination {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>
