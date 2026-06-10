<template>
  <el-dialog
    :title="isEdit ? '编辑项目' : '新建项目'"
    v-model="dialogVisible"
    width="500px"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="100px"
    >
      <el-form-item label="项目名称" prop="projectName">
        <el-input
          v-model="form.projectName"
          placeholder="请输入项目名称，如：张府婚礼"
          maxlength="100"
          show-word-limit
        />
      </el-form-item>

      <el-form-item label="项目类型" prop="projectType">
        <el-radio-group v-model="form.projectType">
          <el-radio-button :value="1">
            <el-icon><Cherry /></el-icon>
            红事
          </el-radio-button>
          <el-radio-button :value="2">
            <el-icon><Cloudy /></el-icon>
            白事
          </el-radio-button>
        </el-radio-group>
      </el-form-item>

      <el-form-item label="开始日期" prop="startDate">
        <el-date-picker
          v-model="form.startDate"
          type="date"
          placeholder="选择开始日期"
          value-format="YYYY-MM-DD"
          style="width: 100%"
        />
      </el-form-item>

      <el-form-item label="结束日期" prop="endDate">
        <el-date-picker
          v-model="form.endDate"
          type="date"
          placeholder="选择结束日期（可选）"
          value-format="YYYY-MM-DD"
          style="width: 100%"
        />
      </el-form-item>

      <el-form-item label="项目描述" prop="description">
        <el-input
          v-model="form.description"
          type="textarea"
          :rows="3"
          placeholder="请输入项目描述（可选）"
          maxlength="500"
          show-word-limit
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">
        {{ isEdit ? '保存' : '创建' }}
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { Cherry, Cloudy } from '@element-plus/icons-vue'
import { createProject, updateProject, type Project } from '@/api/project'

interface Props {
  visible: boolean
  project?: Project
}

const props = withDefaults(defineProps<Props>(), {
  visible: false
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

// 是否为编辑模式
const isEdit = computed(() => !!props.project)

// 表单引用
const formRef = ref<FormInstance>()

// 提交状态
const submitting = ref(false)

// 表单数据
const form = ref({
  projectName: '',
  projectType: 1,
  startDate: '',
  endDate: '',
  description: ''
})

// 表单校验规则
const rules: FormRules = {
  projectName: [
    { required: true, message: '请输入项目名称', trigger: 'blur' },
    { min: 2, max: 100, message: '项目名称长度应在2-100个字符之间', trigger: 'blur' }
  ],
  projectType: [
    { required: true, message: '请选择项目类型', trigger: 'change' }
  ]
}

// 重置表单
const resetForm = () => {
  form.value = {
    projectName: '',
    projectType: 1,
    startDate: '',
    endDate: '',
    description: ''
  }
}

// 监听项目数据变化
watch(() => props.project, (newVal) => {
  if (newVal) {
    form.value = {
      projectName: newVal.projectName,
      projectType: newVal.projectType,
      startDate: newVal.startDate || '',
      endDate: newVal.endDate || '',
      description: newVal.description || ''
    }
  } else {
    resetForm()
  }
}, { immediate: true })

// 关闭弹窗
const handleClose = () => {
  dialogVisible.value = false
  resetForm()
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    // 校验日期逻辑
    if (form.value.startDate && form.value.endDate) {
      if (form.value.startDate > form.value.endDate) {
        ElMessage.error('开始日期不能晚于结束日期')
        return
      }
    }

    submitting.value = true
    try {
      if (isEdit.value && props.project) {
        await updateProject(props.project.id, form.value)
        ElMessage.success('项目更新成功')
      } else {
        await createProject(form.value)
        ElMessage.success('项目创建成功')
      }
      emit('success')
      handleClose()
    } catch (error) {
      console.error('保存项目失败:', error)
    } finally {
      submitting.value = false
    }
  })
}
</script>

<style scoped lang="scss">
:deep(.el-radio-button__inner) {
  display: flex;
  align-items: center;
  gap: 4px;
}
</style>
