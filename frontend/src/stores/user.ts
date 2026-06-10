import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { UserInfo } from '@/types'
import { login as loginApi, getUserInfo } from '@/api/user'

export const useUserStore = defineStore('user', () => {
  // 用户信息
  const userInfo = ref<UserInfo | null>(null)
  const token = ref<string>('')
  
  // 是否已登录
  const isLoggedIn = computed(() => !!token.value)
  
  // 初始化
  const init = () => {
    const savedToken = localStorage.getItem('token')
    const savedUserInfo = localStorage.getItem('userInfo')
    
    if (savedToken) {
      token.value = savedToken
    }
    
    if (savedUserInfo) {
      try {
        userInfo.value = JSON.parse(savedUserInfo)
      } catch (e) {
        console.error('解析用户信息失败', e)
      }
    }
  }
  
  // 登录
  const login = async (username: string, password: string) => {
    const res = await loginApi({ username, password })
    token.value = res.token
    userInfo.value = res.userInfo
    
    localStorage.setItem('token', res.token)
    localStorage.setItem('userInfo', JSON.stringify(res.userInfo))
    
    return res
  }
  
  // 登出
  const logout = () => {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }
  
  // 获取用户信息
  const fetchUserInfo = async () => {
    const res = await getUserInfo()
    userInfo.value = res
    localStorage.setItem('userInfo', JSON.stringify(res))
    return res
  }
  
  // 检查是否有权限
  const hasPermission = (permission: string) => {
    if (!userInfo.value) return false
    if (userInfo.value.roleCode === 'admin') return true
    return userInfo.value.permissions?.includes(permission) || false
  }
  
  return {
    userInfo,
    token,
    isLoggedIn,
    init,
    login,
    logout,
    fetchUserInfo,
    hasPermission,
  }
})
