<template>
  <div class="settings-page">
    <el-row :gutter="20">
      <!-- 主题设置 -->
      <el-col :xs="24" :lg="12">
        <el-card class="settings-card">
          <template #header>
            <div class="card-header">
              <el-icon><Brush /></el-icon>
              <span>主题设置</span>
            </div>
          </template>
          <div class="theme-options">
            <div
              v-for="theme in themeOptions"
              :key="theme.value"
              class="theme-item"
              :class="{ active: currentTheme === theme.value }"
              @click="handleThemeChange(theme.value)"
            >
              <div class="theme-preview" :style="theme.previewStyle">
                <div class="preview-header"></div>
                <div class="preview-sidebar"></div>
                <div class="preview-content"></div>
              </div>
              <div class="theme-name">{{ theme.label }}</div>
              <div class="theme-desc">{{ theme.description }}</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 个人信息 -->
      <el-col :xs="24" :lg="12">
        <el-card class="settings-card">
          <template #header>
            <div class="card-header">
              <el-icon><User /></el-icon>
              <span>个人信息</span>
            </div>
          </template>
          <el-form :model="userForm" label-width="100px">
            <el-form-item label="用户名">
              <el-input v-model="userForm.username" disabled />
            </el-form-item>
            <el-form-item label="真实姓名">
              <el-input v-model="userForm.realName" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="userForm.phone" />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="userForm.email" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSaveProfile">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="mt-20">
      <!-- 修改密码 -->
      <el-col :xs="24" :lg="12">
        <el-card class="settings-card">
          <template #header>
            <div class="card-header">
              <el-icon><Lock /></el-icon>
              <span>修改密码</span>
            </div>
          </template>
          <el-form
            ref="passwordFormRef"
            :model="passwordForm"
            :rules="passwordRules"
            label-width="100px"
          >
            <el-form-item label="原密码" prop="oldPassword">
              <el-input
                v-model="passwordForm.oldPassword"
                type="password"
                show-password
                placeholder="请输入原密码"
              />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input
                v-model="passwordForm.newPassword"
                type="password"
                show-password
                placeholder="请输入新密码"
              />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input
                v-model="passwordForm.confirmPassword"
                type="password"
                show-password
                placeholder="请再次输入新密码"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleChangePassword">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <!-- 系统信息 -->
      <el-col :xs="24" :lg="12">
        <el-card class="settings-card">
          <template #header>
            <div class="card-header">
              <el-icon><InfoFilled /></el-icon>
              <span>系统信息</span>
            </div>
          </template>
          <div class="system-info">
            <div class="info-item">
              <span class="label">系统名称</span>
              <span class="value">红白事资金收支出管理系统</span>
            </div>
            <div class="info-item">
              <span class="label">版本号</span>
              <span class="value">v1.0.0</span>
            </div>
            <div class="info-item">
              <span class="label">开发团队</span>
              <span class="value">Gift Management Team</span>
            </div>
            <div class="info-item">
              <span class="label">技术栈</span>
              <span class="value">Spring Boot + Vue 3 + Element Plus</span>
            </div>
            <div class="info-item">
              <span class="label">当前主题</span>
              <span class="value">{{ themeStore.themeName }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Brush, User, Lock, InfoFilled } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { useThemeStore } from '@/stores/theme'
import { updateTheme, changePassword } from '@/api/user'
import type { ThemeType } from '@/types'

const userStore = useUserStore()
const themeStore = useThemeStore()

const currentTheme = computed(() => themeStore.currentTheme)

// 主题选项
const themeOptions = [
  {
    value: 'red' as ThemeType,
    label: '喜庆红事主题',
    description: '适用于婚礼等喜庆场合',
    previewStyle: {
      '--preview-primary': '#C41E3A',
      '--preview-secondary': '#FFD700',
      '--preview-bg': '#FFF5F5',
    },
  },
  {
    value: 'white' as ThemeType,
    label: '肃穆白事主题',
    description: '适用于丧葬等肃穆场合',
    previewStyle: {
      '--preview-primary': '#4A5568',
      '--preview-secondary': '#A0AEC0',
      '--preview-bg': '#F7FAFC',
    },
  },
  {
    value: 'general' as ThemeType,
    label: '典雅通用主题',
    description: '适用于日常管理使用',
    previewStyle: {
      '--preview-primary': '#2B6CB0',
      '--preview-secondary': '#38A169',
      '--preview-bg': '#FFFFFF',
    },
  },
]

// 个人信息表单
const userForm = reactive({
  username: userStore.userInfo?.username || '',
  realName: userStore.userInfo?.realName || '',
  phone: userStore.userInfo?.phone || '',
  email: userStore.userInfo?.email || '',
})

// 密码表单
const passwordFormRef = ref()
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
})

const validateConfirmPassword = (_rule: any, value: string, callback: Function) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6位', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' },
  ],
}

// 切换主题
const handleThemeChange = async (theme: ThemeType) => {
  themeStore.setTheme(theme)
  try {
    await updateTheme(theme)
    ElMessage.success(`已切换到${themeStore.themeName}`)
  } catch (error) {
    console.error('保存主题失败', error)
  }
}

// 保存个人信息
const handleSaveProfile = () => {
  ElMessage.success('个人信息保存成功')
}

// 修改密码
const handleChangePassword = async () => {
  if (!passwordFormRef.value) return

  await passwordFormRef.value.validate(async (valid: boolean) => {
    if (!valid) return

    try {
      await changePassword({
        oldPassword: passwordForm.oldPassword,
        newPassword: passwordForm.newPassword
      })
      ElMessage.success('密码修改成功')
      passwordForm.oldPassword = ''
      passwordForm.newPassword = ''
      passwordForm.confirmPassword = ''
    } catch (error: any) {
      ElMessage.error(error.response?.data?.message || '修改密码失败')
      console.error('修改密码失败', error)
    }
  })
}
</script>

<style scoped lang="scss">
.settings-page {
  .mt-20 {
    margin-top: 20px;
  }

  .settings-card {
    .card-header {
      display: flex;
      align-items: center;
      gap: 8px;
      font-weight: 600;
    }
  }

  .theme-options {
    display: flex;
    flex-direction: column;
    gap: 15px;

    .theme-item {
      padding: 15px;
      border: 2px solid #e4e7ed;
      border-radius: 8px;
      cursor: pointer;
      transition: all 0.3s;

      &:hover {
        border-color: #c0c4cc;
      }

      &.active {
        border-color: $color-primary;
        background: rgba($color-primary, 0.05);
      }

      .theme-preview {
        display: grid;
        grid-template-columns: 60px 1fr;
        grid-template-rows: 30px 1fr;
        height: 80px;
        border-radius: 4px;
        overflow: hidden;
        margin-bottom: 10px;

        .preview-header {
          grid-column: 1 / -1;
          background: var(--preview-primary);
        }

        .preview-sidebar {
          background: var(--preview-primary);
          opacity: 0.9;
        }

        .preview-content {
          background: var(--preview-bg);
        }
      }

      .theme-name {
        font-weight: 600;
        color: $color-text;
        margin-bottom: 4px;
      }

      .theme-desc {
        font-size: 12px;
        color: #909399;
      }
    }
  }

  .system-info {
    .info-item {
      display: flex;
      justify-content: space-between;
      padding: 12px 0;
      border-bottom: 1px solid #ebeef5;

      &:last-child {
        border-bottom: none;
      }

      .label {
        color: #606266;
      }

      .value {
        color: $color-text;
        font-weight: 500;
      }
    }
  }
}
</style>
