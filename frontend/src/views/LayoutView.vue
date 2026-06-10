<template>
  <el-container class="layout-container">
    <!-- 移动端遮罩层 -->
    <div v-if="isMobile && !isCollapse" class="mobile-mask" @click="toggleCollapse"></div>
    
    <!-- 侧边栏 -->
    <el-aside :width="isMobile ? (isCollapse ? '0' : '200px') : (isCollapse ? '64px' : '200px')" class="sidebar" :class="{ 'mobile-sidebar': isMobile, 'open': !isCollapse }">
      <div class="logo">
        <span v-if="!isCollapse">资金管理系统</span>
        <el-icon v-else><Money /></el-icon>
      </div>
      
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        router
        :background-color="themeConfig.primary"
        text-color="#fff"
        :active-text-color="themeConfig.secondary"
      >
        <el-menu-item index="/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <template #title>首页</template>
        </el-menu-item>
        
        <el-menu-item index="/gift-income">
          <el-icon><Wallet /></el-icon>
          <template #title>礼金收入</template>
        </el-menu-item>
        
        <el-menu-item index="/expense">
          <el-icon><ShoppingCart /></el-icon>
          <template #title>办事支出</template>
        </el-menu-item>
        
        <el-menu-item index="/public-display">
          <el-icon><Monitor /></el-icon>
          <template #title>数据公示</template>
        </el-menu-item>
        
        <el-menu-item index="/statistics">
          <el-icon><TrendCharts /></el-icon>
          <template #title>统计报表</template>
        </el-menu-item>
        
        <el-menu-item index="/settings">
          <el-icon><Setting /></el-icon>
          <template #title>系统设置</template>
        </el-menu-item>

        <el-menu-item index="/projects">
          <el-icon><Folder /></el-icon>
          <template #title>项目管理</template>
        </el-menu-item>

        <el-menu-item v-if="isSystemAdmin" index="/permission">
          <el-icon><Lock /></el-icon>
          <template #title>权限管理</template>
        </el-menu-item>

        <el-menu-item v-if="isSystemAdmin" index="/users">
          <el-icon><User /></el-icon>
          <template #title>用户管理</template>
        </el-menu-item>
      </el-menu>
    </el-aside>
    
    <el-container>
      <!-- 顶部导航 -->
      <el-header class="header" :style="headerStyle">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="toggleCollapse">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
        </div>
        
        <div class="header-right">
          <!-- 项目选择器 -->
          <ProjectSelector class="project-selector" />

          <!-- 主题切换 -->
          <el-dropdown @command="handleThemeChange">
            <span class="theme-selector">
              <el-icon><Brush /></el-icon>
              {{ themeName }}
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="red">喜庆红事主题</el-dropdown-item>
                <el-dropdown-item command="white">肃穆白事主题</el-dropdown-item>
                <el-dropdown-item command="general">典雅通用主题</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>

          <!-- 用户信息 -->
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" :icon="UserFilled" />
              <span class="username">{{ userStore.userInfo?.realName }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="password">修改密码</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <!-- 主内容区 -->
      <el-main class="main-content" :style="mainStyle">
        <router-view />
      </el-main>
    </el-container>
    
    <!-- 移动端菜单按钮 -->
    <div v-if="isMobile" class="mobile-menu-btn" @click="toggleCollapse">
      <el-icon><Expand v-if="isCollapse" /><Fold v-else /></el-icon>
    </div>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  HomeFilled,
  Wallet,
  ShoppingCart,
  Monitor,
  TrendCharts,
  Setting,
  Money,
  Fold,
  Expand,
  UserFilled,
  Brush,
  ArrowDown,
  Lock,
  User,
  Folder,
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { useThemeStore } from '@/stores/theme'
import type { ThemeType } from '@/types'
import ProjectSelector from '@/components/ProjectSelector.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const themeStore = useThemeStore()

// 移动端检测
const isMobile = ref(false)
const checkMobile = () => {
  isMobile.value = window.innerWidth <= 768
  if (isMobile.value) {
    isCollapse.value = true
  }
}

// 页面加载时刷新用户信息，确保权限信息是最新的
onMounted(() => {
  userStore.fetchUserInfo().catch(() => {
    // 如果获取用户信息失败，可能是token过期，不做处理
  })
  checkMobile()
  window.addEventListener('resize', checkMobile)
})

const isCollapse = ref(false)

const activeMenu = computed(() => route.path)
const themeConfig = computed(() => themeStore.themeConfig)
const themeName = computed(() => themeStore.themeName)

// 是否为系统管理员（只有系统管理员才能看到用户管理和权限管理菜单）
const isSystemAdmin = computed(() => userStore.userInfo?.roleCode === 'admin')

const headerStyle = computed(() => ({
  backgroundColor: themeConfig.value.background,
  borderBottom: `1px solid ${themeConfig.value.border}`,
}))

const mainStyle = computed(() => ({
  backgroundColor: themeConfig.value.background,
}))

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

const handleThemeChange = (theme: string) => {
  themeStore.setTheme(theme as ThemeType)
  ElMessage.success(`已切换到${themeStore.themeName}`)
}

const handleCommand = (command: string) => {
  switch (command) {
    case 'profile':
      router.push('/settings')
      break
    case 'password':
      // TODO: 打开修改密码对话框
      break
    case 'logout':
      ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }).then(() => {
        userStore.logout()
        router.push('/login')
        ElMessage.success('已退出登录')
      })
      break
  }
}
</script>

<style scoped lang="scss">
.layout-container {
  height: 100vh;
  
  .sidebar {
    background-color: $color-primary;
    transition: width 0.3s;
    
    .logo {
      height: 60px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      font-size: 18px;
      font-weight: bold;
      border-bottom: 1px solid rgba(255, 255, 255, 0.1);
    }
    
    :deep(.el-menu) {
      border-right: none;
    }
  }
  
  .header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 20px;
    
    .header-left {
      display: flex;
      align-items: center;
      
      .collapse-btn {
        font-size: 20px;
        cursor: pointer;
        margin-right: 15px;
        color: $color-text;
        
        &:hover {
          color: $color-primary;
        }
      }
    }
    
    .header-right {
      display: flex;
      align-items: center;
      gap: 20px;

      .project-selector {
        margin-right: 10px;
      }

      .theme-selector {
        display: flex;
        align-items: center;
        gap: 5px;
        cursor: pointer;
        color: $color-text;

        &:hover {
          color: $color-primary;
        }
      }

      .user-info {
        display: flex;
        align-items: center;
        gap: 10px;
        cursor: pointer;
        
        .username {
          color: $color-text;
        }
      }
    }
  }
  
  .main-content {
    padding: 20px;
    overflow-y: auto;
  }
  
  // 移动端样式
  @media screen and (max-width: 768px) {
    .mobile-mask {
      position: fixed;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      background: rgba(0, 0, 0, 0.5);
      z-index: 998;
    }
    
    .sidebar {
      position: fixed;
      left: 0;
      top: 0;
      bottom: 0;
      z-index: 999;
      transform: translateX(-100%);
      transition: transform 0.3s;
      
      &.open {
        transform: translateX(0);
      }
    }
    
    .header {
      padding: 0 10px;
      
      .header-left {
        .collapse-btn {
          display: none;
        }
      }
      
      .header-right {
        gap: 10px;
        
        .project-selector {
          margin-right: 5px;
        }
        
        .theme-selector {
          display: none;
        }
        
        .user-info {
          .username {
            display: none;
          }
        }
      }
    }
    
    .main-content {
      padding: 10px;
      padding-bottom: 70px;
    }
  }
}

// 移动端菜单按钮
.mobile-menu-btn {
  display: none;
  position: fixed;
  bottom: 20px;
  right: 20px;
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: var(--el-color-primary);
  color: #fff;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.2);
  z-index: 1000;
  cursor: pointer;
  
  @media screen and (max-width: 768px) {
    display: flex;
  }
}
</style>
