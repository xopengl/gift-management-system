import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { ThemeType, ThemeConfig } from '@/types'

// 主题配置
const themeConfigs: Record<ThemeType, ThemeConfig> = {
  // 喜庆红事主题
  red: {
    primary: '#C41E3A',
    secondary: '#FFD700',
    background: '#FFF5F5',
    accent: '#FF6B6B',
    text: '#333333',
    border: '#FFE4E1',
  },
  // 肃穆白事主题
  white: {
    primary: '#4A5568',
    secondary: '#A0AEC0',
    background: '#F7FAFC',
    accent: '#718096',
    text: '#2D3748',
    border: '#E2E8F0',
  },
  // 典雅通用主题
  general: {
    primary: '#2B6CB0',
    secondary: '#38A169',
    background: '#FFFFFF',
    accent: '#E53E3E',
    text: '#1A202C',
    border: '#E2E8F0',
  },
}

export const useThemeStore = defineStore('theme', () => {
  // 当前主题
  const currentTheme = ref<ThemeType>('general')
  
  // 主题配置
  const themeConfig = computed(() => themeConfigs[currentTheme.value])
  
  // 主题名称
  const themeName = computed(() => {
    const names: Record<ThemeType, string> = {
      red: '喜庆红事主题',
      white: '肃穆白事主题',
      general: '典雅通用主题',
    }
    return names[currentTheme.value]
  })
  
  // 初始化主题
  const initTheme = () => {
    const savedTheme = localStorage.getItem('theme') as ThemeType
    if (savedTheme && themeConfigs[savedTheme]) {
      setTheme(savedTheme)
    } else {
      setTheme('general')
    }
  }
  
  // 设置主题
  const setTheme = (theme: ThemeType) => {
    currentTheme.value = theme
    localStorage.setItem('theme', theme)
    applyTheme(themeConfigs[theme])
  }
  
  // 应用主题到CSS变量
  const applyTheme = (config: ThemeConfig) => {
    const root = document.documentElement
    root.style.setProperty('--theme-primary', config.primary)
    root.style.setProperty('--theme-secondary', config.secondary)
    root.style.setProperty('--theme-background', config.background)
    root.style.setProperty('--theme-accent', config.accent)
    root.style.setProperty('--theme-text', config.text)
    root.style.setProperty('--theme-border', config.border)
  }
  
  return {
    currentTheme,
    themeConfig,
    themeName,
    initTheme,
    setTheme,
  }
})
