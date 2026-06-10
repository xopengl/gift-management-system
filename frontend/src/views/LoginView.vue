<template>
  <div class="login-page">
    <!-- 左侧展示区域 -->
    <div class="login-left">
      <div class="left-content">
        <div class="brand-section">
          <div class="logo">
            <el-icon :size="48"><Wallet /></el-icon>
          </div>
          <h1 class="brand-title">红白事资金管理系统</h1>
          <p class="brand-subtitle">传统与现代结合 · 资金管理新体验</p>
        </div>
        
        <div class="features">
          <div class="feature-item">
            <div class="feature-icon red">
              <el-icon><Present /></el-icon>
            </div>
            <div class="feature-text">
              <h3>红事管理</h3>
              <p>喜庆祥和，礼金收支一目了然</p>
            </div>
          </div>
          <div class="feature-item">
            <div class="feature-icon blue">
              <el-icon><Document /></el-icon>
            </div>
            <div class="feature-text">
              <h3>白事管理</h3>
              <p>庄重肃穆，费用明细清晰可查</p>
            </div>
          </div>
          <div class="feature-item">
            <div class="feature-icon green">
              <el-icon><DataLine /></el-icon>
            </div>
            <div class="feature-text">
              <h3>数据统计</h3>
              <p>多维度分析，图表直观展示</p>
            </div>
          </div>
        </div>
        
        <div class="left-footer">
          <p>© 2026 红白事资金管理系统 · 专为农村红白喜事设计</p>
        </div>
      </div>
    </div>
    
    <!-- 右侧登录区域 -->
    <div class="login-right">
      <div class="login-box">
        <div class="login-header">
          <h2 class="title">欢迎登录</h2>
          <p class="subtitle">请使用您的账号密码登录系统</p>
        </div>
        
        <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="loginRules"
          class="login-form"
          @keyup.enter="handleLogin"
        >
          <el-form-item prop="username">
            <el-input
              v-model="loginForm.username"
              placeholder="请输入用户名"
              size="large"
              :prefix-icon="User"
              clearable
            />
          </el-form-item>
          
          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码"
              size="large"
              :prefix-icon="Lock"
              show-password
              clearable
            />
          </el-form-item>
          
          <div class="form-options">
            <el-checkbox v-model="rememberMe">记住我</el-checkbox>
            <el-link type="primary" :underline="false" @click="handleForgotPassword">
              忘记密码？
            </el-link>
          </div>
          
          <el-form-item>
            <el-button
              type="primary"
              size="large"
              class="login-btn"
              :loading="loading"
              @click="handleLogin"
            >
              登 录
            </el-button>
          </el-form-item>
        </el-form>
        
        <el-divider>
          <span class="divider-text">测试账号</span>
        </el-divider>
        
        <div class="test-accounts">
          <el-tag type="info" size="small" class="account-tag">
            <el-icon><User /></el-icon>
            admin / admin123
          </el-tag>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Wallet, Present, Document, DataLine } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const loginFormRef = ref()
const loading = ref(false)
const rememberMe = ref(false)

const loginForm = reactive({
  username: '',
  password: '',
})

const loginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
  ],
}

const handleLogin = async () => {
  if (!loginFormRef.value) return
  
  await loginFormRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    
    loading.value = true
    try {
      await userStore.login(loginForm.username, loginForm.password)
      ElMessage.success('登录成功')
      router.push('/')
    } catch (error) {
      // 错误已在请求拦截器中处理
    } finally {
      loading.value = false
    }
  })
}

const handleForgotPassword = () => {
  ElMessage.info('请联系系统管理员重置密码')
}
</script>

<style scoped lang="scss">
.login-page {
  width: 100vw;
  height: 100vh;
  display: flex;
  overflow: hidden;
}

// 左侧展示区域
.login-left {
  flex: 1;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px;
  position: relative;
  
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: url('data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"><circle cx="50" cy="50" r="40" fill="none" stroke="rgba(255,255,255,0.1)" stroke-width="0.5"/></svg>');
    background-size: 100px 100px;
    opacity: 0.3;
  }
  
  .left-content {
    max-width: 500px;
    color: #fff;
    z-index: 1;
  }
  
  .brand-section {
    margin-bottom: 60px;
    
    .logo {
      width: 80px;
      height: 80px;
      background: rgba(255, 255, 255, 0.2);
      border-radius: 20px;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-bottom: 24px;
      backdrop-filter: blur(10px);
      border: 1px solid rgba(255, 255, 255, 0.3);
    }
    
    .brand-title {
      font-size: 36px;
      font-weight: 700;
      margin-bottom: 12px;
      letter-spacing: 1px;
    }
    
    .brand-subtitle {
      font-size: 16px;
      opacity: 0.9;
      letter-spacing: 2px;
    }
  }
  
  .features {
    margin-bottom: 60px;
    
    .feature-item {
      display: flex;
      align-items: center;
      margin-bottom: 24px;
      
      .feature-icon {
        width: 48px;
        height: 48px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 16px;
        font-size: 24px;
        
        &.red {
          background: rgba(244, 67, 54, 0.2);
          color: #ffcdd2;
        }
        
        &.blue {
          background: rgba(33, 150, 243, 0.2);
          color: #bbdefb;
        }
        
        &.green {
          background: rgba(76, 175, 80, 0.2);
          color: #c8e6c9;
        }
      }
      
      .feature-text {
        h3 {
          font-size: 18px;
          font-weight: 600;
          margin-bottom: 4px;
        }
        
        p {
          font-size: 14px;
          opacity: 0.8;
        }
      }
    }
  }
  
  .left-footer {
    font-size: 13px;
    opacity: 0.7;
  }
}

// 右侧登录区域
.login-right {
  width: 480px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  
  .login-box {
    width: 100%;
    max-width: 360px;
  }
  
  .login-header {
    margin-bottom: 40px;
    text-align: center;
    
    .title {
      font-size: 28px;
      font-weight: 600;
      color: #1a1a1a;
      margin-bottom: 8px;
    }
    
    .subtitle {
      font-size: 14px;
      color: #666;
    }
  }
  
  .login-form {
    .el-input {
      :deep(.el-input__wrapper) {
        border-radius: 8px;
        box-shadow: 0 0 0 1px #dcdfe6 inset;
        
        &.is-focus {
          box-shadow: 0 0 0 1px #667eea inset;
        }
      }
    }
    
    .form-options {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 24px;
      
      .el-checkbox {
        font-size: 13px;
      }
      
      .el-link {
        font-size: 13px;
      }
    }
    
    .login-btn {
      width: 100%;
      height: 44px;
      border-radius: 8px;
      font-size: 16px;
      font-weight: 500;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      border: none;
      transition: all 0.3s ease;
      
      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 8px 20px rgba(102, 126, 234, 0.4);
      }
      
      &:active {
        transform: translateY(0);
      }
    }
  }
  
  .el-divider {
    margin: 30px 0;
    
    .divider-text {
      font-size: 12px;
      color: #999;
      padding: 0 16px;
    }
  }
  
  .test-accounts {
    text-align: center;
    
    .account-tag {
      font-size: 12px;
      padding: 8px 16px;
      border-radius: 20px;
      
      .el-icon {
        margin-right: 4px;
        vertical-align: middle;
      }
    }
  }
}

// 响应式设计
@media screen and (max-width: 992px) {
  .login-left {
    display: none;
  }
  
  .login-right {
    width: 100%;
  }
}

@media screen and (max-width: 576px) {
  .login-right {
    padding: 20px;
    
    .login-box {
      max-width: 100%;
    }
  }
}
</style>
