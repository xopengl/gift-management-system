<template>
  <el-dialog
    :title="isArchive ? '归档项目' : '撤回归档'"
    v-model="dialogVisible"
    width="450px"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <el-alert
      :title="isArchive ? '归档后项目将进入只读状态' : '撤回后项目将恢复可编辑状态'"
      :type="isArchive ? 'warning' : 'info'"
      :description="alertDescription"
      show-icon
      :closable="false"
      style="margin-bottom: 20px"
    />

    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="100px"
    >
      <el-form-item label="项目名称">
        <el-input :model-value="project?.projectName" disabled />
      </el-form-item>

      <el-form-item label="管理员密码" prop="password">
        <el-input
          v-model="form.password"
          type="password"
          placeholder="请输入管理员密码"
          show-password
        />
      </el-form-item>

      <el-form-item :label="isArchive ? '归档原因' : '撤回原因'" prop="reason">
        <el-input
          v-model="form.reason"
          type="textarea"
          :rows="3"
          :placeholder="isArchive ? '请输入归档原因' : '请输入撤回归档原因'"
          maxlength="255"
          show-word-limit
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button
        :type="isArchive ? 'warning' : 'success'"
        :loading="submitting"
        @click="handleSubmit"
      >
        {{ isArchive ? '确认归档' : '确认撤回' }}
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { archiveProject, unarchiveProject, type Project } from '@/api/project'

interface Props {
  visible: boolean
  project?: Project
  isArchive: boolean
}

const props = withDefaults(defineProps<Props>(), {
  visible: false,
  isArchive: true
})

const emit = defineEmits<{
  'update:visible': [value: boolean]
  success: []
}>()

// 弹窗显示状态
const dialogVisible = computed({
  get: () => props.visible,
  set: (val) => emit('update:visible', val)
})

// 警告描述
const alertDescription = computed(() => {
  if (props.isArchive) {
    return '归档后，该项目下的礼金收入和办事支出记录将无法修改、删除或新增。如需修改，请先执行撤回归档操作。'
  } else {
    return '撤回归档后，该项目将恢复为进行中状态，可以正常进行数据录入和修改操作。'
  }
})

// 表单引用
const formRef = ref<FormInstance>()

// 提交状态
const submitting = ref(false)

// 表单数据
const form = ref({
  password: '',
  reason: ''
})

// 表单校验规则
const rules: FormRules = {
  password: [
    { required: true, message: '请输入管理员密码', trigger: 'blur' }
  ],
  reason: [
    { required: true, message: '请输入操作原因', trigger: 'blur' },
    { min: 2, max: 255, message: '原因长度应在2-255个字符之间', trigger: 'blur' }
  ]
}

// 监听弹窗显示状态
watch(() => props.visible, (val) => {
  if (val) {
    resetForm()
  }
})

// 重置表单
const resetForm = () => {
  form.value = {
    password: '',
    reason: ''
  }
}

// 关闭弹窗
const handleClose = () => {
  dialogVisible.value = false
  resetForm()
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value || !props.project) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitting.value = true
    try {
      if (props.isArchive) {
        await archiveProject(props.project.id, form.value)
        ElMessage.success('项目归档成功')
      } else {
        await unarchiveProject(props.project.id, form.value)
        ElMessage.success('撤回归档成功')
      }
      emit('success')
      handleClose()
    } catch (error: any) {
      if (error?.response?.data?.message) {
        ElMessage.error(error.response.data.message)
      } else {
        ElMessage.error(props.isArchive ? '归档失败' : '撤回失败')
      }
    } finally {
      submitting.value = false
    }
  })
}
</script>
