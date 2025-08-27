import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { 
  User, 
  UserProfile, 
  LoginRequest, 
  RegisterRequest,
  UserStats 
} from '@/types/user'
import { UserApi } from '@/api/user'

/**
 * 用户状态管理 - 如法官般公正地管理用户信息
 */
export const useUserStore = defineStore('user', () => {
  // 状态
  const currentUser = ref<User | null>(null)
  const userProfile = ref<UserProfile | null>(null)
  const userStats = ref<UserStats | null>(null)
  const token = ref<string | null>(localStorage.getItem('token'))
  const refreshToken = ref<string | null>(localStorage.getItem('refreshToken'))
  const isLoading = ref(false)
  const error = ref<string | null>(null)

  // 计算属性
  const isLoggedIn = computed(() => !!currentUser.value && !!token.value)
  const userName = computed(() => currentUser.value?.username || '游客')
  const userLevel = computed(() => userProfile.value?.level || 1)
  const legalLiteracy = computed(() => userStats.value?.legalLiteracy || 0)
  const hasRole = computed(() => (roleName: string) => {
    return currentUser.value?.roles?.some(role => role.name === roleName) || false
  })

  // 操作方法
  const login = async (loginData: LoginRequest) => {
    try {
      isLoading.value = true
      error.value = null
      
      const response = await UserApi.login(loginData)
      
      // 保存token
      token.value = response.data.accessToken
      refreshToken.value = response.data.refreshToken
      localStorage.setItem('token', response.data.accessToken)
      localStorage.setItem('refreshToken', response.data.refreshToken)
      
      // 获取用户信息
      await fetchUserInfo()
      
      return response
    } catch (err: any) {
      error.value = err.message || '登录失败'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  const register = async (registerData: RegisterRequest) => {
    try {
      isLoading.value = true
      error.value = null
      
      const response = await UserApi.register(registerData)
      return response
    } catch (err: any) {
      error.value = err.message || '注册失败'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  const logout = async () => {
    try {
      if (token.value) {
        await UserApi.logout()
      }
    } catch (err) {
      console.warn('退出登录接口调用失败', err)
    } finally {
      // 清空状态
      currentUser.value = null
      userProfile.value = null
      userStats.value = null
      token.value = null
      refreshToken.value = null
      error.value = null
      
      // 清空本地存储
      localStorage.removeItem('token')
      localStorage.removeItem('refreshToken')
    }
  }

  const fetchUserInfo = async () => {
    try {
      if (!token.value) return
      
      const [userResponse, profileResponse, statsResponse] = await Promise.all([
        UserApi.getCurrentUser(),
        UserApi.getUserProfile(),
        UserApi.getUserStats()
      ])
      
      currentUser.value = userResponse.data
      userProfile.value = profileResponse.data
      userStats.value = statsResponse.data
    } catch (err: any) {
      console.error('获取用户信息失败', err)
      // 如果token无效，自动退出登录
      if (err.status === 401) {
        await logout()
      }
    }
  }

  const updateProfile = async (profileData: Partial<UserProfile>) => {
    try {
      isLoading.value = true
      const updatedProfile = await UserApi.updateProfile(profileData)
      userProfile.value = { ...userProfile.value, ...updatedProfile }
      return updatedProfile
    } catch (err: any) {
      error.value = err.message || '更新资料失败'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  const refreshUserToken = async () => {
    try {
      if (!refreshToken.value) {
        throw new Error('无刷新令牌')
      }
      
      const response = await UserApi.refreshToken(refreshToken.value)
      token.value = response.accessToken
      localStorage.setItem('token', response.accessToken)
      
      if (response.refreshToken) {
        refreshToken.value = response.refreshToken
        localStorage.setItem('refreshToken', response.refreshToken)
      }
      
      return response
    } catch (err) {
      // 刷新失败，退出登录
      await logout()
      throw err
    }
  }

  const checkPermission = (permission: string): boolean => {
    if (!currentUser.value?.roles) return false
    
    return currentUser.value.roles.some(role => 
      role.permissions?.some(perm => perm.code === permission)
    )
  }

  // 初始化时检查登录状态
  const initializeAuth = async () => {
    if (token.value) {
      try {
        await fetchUserInfo()
      } catch (err) {
        console.warn('初始化认证失败', err)
        await logout()
      }
    }
  }

  return {
    // 状态
    currentUser,
    userProfile,
    userStats,
    token,
    isLoading,
    error,
    
    // 计算属性
    isLoggedIn,
    userName,
    userLevel,
    legalLiteracy,
    hasRole,
    
    // 操作方法
    login,
    register,
    logout,
    fetchUserInfo,
    updateProfile,
    refreshUserToken,
    checkPermission,
    initializeAuth
  }
})