import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

/**
 * 应用全局状态管理 - 如审判庭般庄严而有序地管理应用状态
 */
export const useAppStore = defineStore('app', () => {
  // 主题和布局状态
  const theme = ref<'light' | 'dark'>('light')
  const sidebarCollapsed = ref(false)
  const mobileMenuVisible = ref(false)
  const isMobile = ref(false)
  
  // 加载状态
  const globalLoading = ref(false)
  const loadingText = ref('加载中...')
  
  // 通知状态
  const notifications = ref<Array<{
    id: string
    type: 'success' | 'warning' | 'info' | 'error'
    title: string
    message: string
    duration?: number
    timestamp: number
  }>>([])
  
  // 页面状态
  const pageTitle = ref('民法典生活游戏')
  const breadcrumbs = ref<Array<{
    label: string
    path?: string
  }>>([])
  
  // 系统配置
  const systemConfig = ref({
    version: '1.0.0',
    apiBaseUrl: '/api',
    wsBaseUrl: '/ws',
    enableDebug: false,
    pageSize: 12,
    maxFileSize: 10 * 1024 * 1024, // 10MB
    allowedFileTypes: ['pdf', 'doc', 'docx', 'txt', 'jpg', 'png']
  })
  
  // 用户偏好设置
  const userPreferences = ref({
    language: 'zh-CN',
    autoSave: true,
    soundEnabled: true,
    animationEnabled: true,
    highContrast: false,
    fontSize: 'medium' as 'small' | 'medium' | 'large'
  })

  // 计算属性
  const isDarkTheme = computed(() => theme.value === 'dark')
  const hasUnreadNotifications = computed(() => 
    notifications.value.some(n => !n.read)
  )
  const unreadNotificationCount = computed(() => 
    notifications.value.filter(n => !n.read).length
  )

  // 主题和布局操作
  const toggleTheme = () => {
    theme.value = theme.value === 'light' ? 'dark' : 'light'
    localStorage.setItem('theme', theme.value)
    
    // 更新HTML类名
    document.documentElement.classList.toggle('dark', theme.value === 'dark')
  }

  const setTheme = (newTheme: 'light' | 'dark') => {
    theme.value = newTheme
    localStorage.setItem('theme', newTheme)
    document.documentElement.classList.toggle('dark', newTheme === 'dark')
  }

  const toggleSidebar = () => {
    sidebarCollapsed.value = !sidebarCollapsed.value
    localStorage.setItem('sidebarCollapsed', String(sidebarCollapsed.value))
  }

  const setSidebarCollapsed = (collapsed: boolean) => {
    sidebarCollapsed.value = collapsed
    localStorage.setItem('sidebarCollapsed', String(collapsed))
  }

  const toggleMobileMenu = () => {
    mobileMenuVisible.value = !mobileMenuVisible.value
  }

  const setMobileMenuVisible = (visible: boolean) => {
    mobileMenuVisible.value = visible
  }

  const setMobileMode = (mobile: boolean) => {
    isMobile.value = mobile
    
    // 移动端自动收起侧边栏
    if (mobile) {
      sidebarCollapsed.value = true
    }
  }

  // 加载状态操作
  const showGlobalLoading = (text = '加载中...') => {
    globalLoading.value = true
    loadingText.value = text
  }

  const hideGlobalLoading = () => {
    globalLoading.value = false
    loadingText.value = '加载中...'
  }

  // 通知操作
  const addNotification = (notification: {
    type: 'success' | 'warning' | 'info' | 'error'
    title: string
    message: string
    duration?: number
  }) => {
    const id = `notification_${Date.now()}_${Math.random().toString(36).substr(2, 9)}`
    const newNotification = {
      id,
      ...notification,
      timestamp: Date.now(),
      read: false
    }
    
    notifications.value.unshift(newNotification)
    
    // 自动移除通知
    if (notification.duration !== 0) {
      const duration = notification.duration || 5000
      setTimeout(() => {
        removeNotification(id)
      }, duration)
    }
    
    return id
  }

  const removeNotification = (id: string) => {
    const index = notifications.value.findIndex(n => n.id === id)
    if (index !== -1) {
      notifications.value.splice(index, 1)
    }
  }

  const markNotificationAsRead = (id: string) => {
    const notification = notifications.value.find(n => n.id === id)
    if (notification) {
      notification.read = true
    }
  }

  const markAllNotificationsAsRead = () => {
    notifications.value.forEach(n => n.read = true)
  }

  const clearAllNotifications = () => {
    notifications.value = []
  }

  // 便捷的通知方法
  const showSuccess = (title: string, message: string, duration?: number) => {
    return addNotification({ type: 'success', title, message, duration })
  }

  const showError = (title: string, message: string, duration?: number) => {
    return addNotification({ type: 'error', title, message, duration })
  }

  const showWarning = (title: string, message: string, duration?: number) => {
    return addNotification({ type: 'warning', title, message, duration })
  }

  const showInfo = (title: string, message: string, duration?: number) => {
    return addNotification({ type: 'info', title, message, duration })
  }

  // 页面状态操作
  const setPageTitle = (title: string) => {
    pageTitle.value = title
    document.title = `${title} - 民法典生活游戏`
  }

  const setBreadcrumbs = (crumbs: Array<{ label: string; path?: string }>) => {
    breadcrumbs.value = crumbs
  }

  const addBreadcrumb = (crumb: { label: string; path?: string }) => {
    breadcrumbs.value.push(crumb)
  }

  const clearBreadcrumbs = () => {
    breadcrumbs.value = []
  }

  // 用户偏好操作
  const updateUserPreferences = (preferences: Partial<typeof userPreferences.value>) => {
    userPreferences.value = { ...userPreferences.value, ...preferences }
    localStorage.setItem('userPreferences', JSON.stringify(userPreferences.value))
  }

  const resetUserPreferences = () => {
    userPreferences.value = {
      language: 'zh-CN',
      autoSave: true,
      soundEnabled: true,
      animationEnabled: true,
      highContrast: false,
      fontSize: 'medium'
    }
    localStorage.removeItem('userPreferences')
  }

  // 初始化应用状态
  const initializeAppState = () => {
    // 恢复主题设置
    const savedTheme = localStorage.getItem('theme') as 'light' | 'dark'
    if (savedTheme) {
      setTheme(savedTheme)
    }
    
    // 恢复侧边栏状态
    const savedSidebarState = localStorage.getItem('sidebarCollapsed')
    if (savedSidebarState !== null) {
      sidebarCollapsed.value = savedSidebarState === 'true'
    }
    
    // 恢复用户偏好设置
    const savedPreferences = localStorage.getItem('userPreferences')
    if (savedPreferences) {
      try {
        userPreferences.value = { ...userPreferences.value, ...JSON.parse(savedPreferences) }
      } catch (e) {
        console.warn('解析用户偏好设置失败', e)
      }
    }
    
    // 检测移动端
    const checkMobile = () => {
      setMobileMode(window.innerWidth < 768)
    }
    
    checkMobile()
    window.addEventListener('resize', checkMobile)
    
    // 返回清理函数
    return () => {
      window.removeEventListener('resize', checkMobile)
    }
  }

  return {
    // 状态
    theme,
    sidebarCollapsed,
    mobileMenuVisible,
    isMobile,
    globalLoading,
    loadingText,
    notifications,
    pageTitle,
    breadcrumbs,
    systemConfig,
    userPreferences,
    
    // 计算属性
    isDarkTheme,
    hasUnreadNotifications,
    unreadNotificationCount,
    
    // 主题和布局操作
    toggleTheme,
    setTheme,
    toggleSidebar,
    setSidebarCollapsed,
    toggleMobileMenu,
    setMobileMenuVisible,
    setMobileMode,
    
    // 加载状态操作
    showGlobalLoading,
    hideGlobalLoading,
    
    // 通知操作
    addNotification,
    removeNotification,
    markNotificationAsRead,
    markAllNotificationsAsRead,
    clearAllNotifications,
    showSuccess,
    showError,
    showWarning,
    showInfo,
    
    // 页面状态操作
    setPageTitle,
    setBreadcrumbs,
    addBreadcrumb,
    clearBreadcrumbs,
    
    // 用户偏好操作
    updateUserPreferences,
    resetUserPreferences,
    
    // 初始化
    initializeAppState
  }
})