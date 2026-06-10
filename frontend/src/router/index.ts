import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/LoginView.vue'),
      meta: { public: true },
    },
    {
      path: '/',
      name: 'Layout',
      component: () => import('@/views/LayoutView.vue'),
      redirect: '/dashboard',
      children: [
        {
          path: 'dashboard',
          name: 'Dashboard',
          component: () => import('@/views/DashboardView.vue'),
          meta: { title: '首页' },
        },
        {
          path: 'gift-income',
          name: 'GiftIncome',
          component: () => import('@/views/GiftIncomeView.vue'),
          meta: { title: '礼金收入管理' },
        },
        {
          path: 'expense',
          name: 'Expense',
          component: () => import('@/views/ExpenseView.vue'),
          meta: { title: '办事支出管理' },
        },
        {
          path: 'public-display',
          name: 'PublicDisplay',
          component: () => import('@/views/PublicDisplayView.vue'),
          meta: { title: '数据公示' },
        },
        {
          path: 'statistics',
          name: 'Statistics',
          component: () => import('@/views/StatisticsView.vue'),
          meta: { title: '统计报表' },
        },
        {
          path: 'settings',
          name: 'Settings',
          component: () => import('@/views/SettingsView.vue'),
          meta: { title: '系统设置' },
        },
        {
          path: 'projects',
          name: 'Projects',
          component: () => import('@/views/ProjectManagementView.vue'),
          meta: { title: '项目管理' },
        },
        {
          path: 'permission',
          name: 'Permission',
          component: () => import('@/views/PermissionView.vue'),
          meta: { title: '权限管理', requireAdmin: true },
        },
        {
          path: 'users',
          name: 'Users',
          component: () => import('@/views/UserManagementView.vue'),
          meta: { title: '用户管理', requireAdmin: true },
        },
      ],
    },
    {
      path: '/public',
      name: 'Public',
      component: () => import('@/views/PublicView.vue'),
      meta: { public: true },
    },
  ],
})

// 路由守卫
router.beforeEach((to, _from, next) => {
  const userStore = useUserStore()

  // 初始化用户信息
  if (!userStore.token) {
    userStore.init()
  }

  // 公开页面直接放行
  if (to.meta.public) {
    next()
    return
  }

  // 需要登录的页面
  if (!userStore.isLoggedIn) {
    next('/login')
    return
  }

  // 需要管理员权限的页面
  if (to.meta.requireAdmin && userStore.userInfo?.roleCode !== 'admin') {
    next('/dashboard')
    return
  }

  next()
})

export default router
