/**
 * 用户相关类型定义 - 如法律主体般权责明确
 */

// 用户基础信息
export interface User {
  id: number
  username: string
  email: string
  phone?: string
  avatar?: string
  status: 'ACTIVE' | 'INACTIVE' | 'LOCKED' | 'DELETED'
  roles: Role[]
  createTime: string
  lastLoginTime?: string
  isEmailVerified: boolean
  isPhoneVerified: boolean
}

// 角色信息
export interface Role {
  id: number
  name: string
  code: string
  description?: string
  permissions: Permission[]
}

// 权限信息
export interface Permission {
  id: number
  name: string
  code: string
  resource: string
  action: string
  description?: string
}

// 用户详细资料
export interface UserProfile {
  id: number
  userId: number
  realName?: string
  nickname?: string
  gender?: 'MALE' | 'FEMALE' | 'OTHER'
  birthDate?: string
  occupation?: string
  education?: string
  location?: string
  bio?: string
  level: number
  experience: number
  legalLiteracy: number
  preferences?: Record<string, any>
  tags?: string[]
  createTime: string
  updateTime: string
}

// 用户统计信息
export interface UserStats {
  userId: number
  totalStudyTime: number
  studyDays: number
  completedScenarios: number
  completedCases: number
  currentStreak: number
  maxStreak: number
  totalPoints: number
  legalLiteracy: number
  level: number
  rank: number
  achievements: number
  badges: string[]
}

// 登录请求
export interface LoginRequest {
  username: string
  password: string
  rememberMe?: boolean
  captcha?: string
}

// 登录响应
export interface LoginResponse {
  accessToken: string
  refreshToken: string
  tokenType: string
  expiresIn: number
  user: User
}

// 注册请求
export interface RegisterRequest {
  username: string
  email: string
  password: string
  confirmPassword: string
  phone?: string
  captcha: string
  agreementAccepted: boolean
}

// 注册响应
export interface RegisterResponse {
  success: boolean
  message: string
  userId?: number
}

// 用户配置
export interface UserSettings {
  id: number
  userId: number
  theme: 'light' | 'dark' | 'auto'
  language: string
  timezone: string
  notificationSettings: {
    email: boolean
    sms: boolean
    push: boolean
    inApp: boolean
  }
  privacySettings: {
    profileVisible: boolean
    statisticsVisible: boolean
    rankingVisible: boolean
  }
  studySettings: {
    dailyGoal: number
    reminderTime?: string
    autoSave: boolean
    soundEnabled: boolean
  }
}

// 密码重置请求
export interface PasswordResetRequest {
  email: string
  captcha: string
}

// 密码更新请求
export interface PasswordUpdateRequest {
  oldPassword: string
  newPassword: string
  confirmPassword: string
}

// 用户搜索参数
export interface UserSearchParams {
  keyword?: string
  status?: string
  role?: string
  level?: number
  page?: number
  size?: number
  sort?: string
  order?: 'asc' | 'desc'
}

// 用户列表响应
export interface UserListResponse {
  content: User[]
  page: number
  size: number
  total: number
  totalPages: number
  first: boolean
  last: boolean
}

// 刷新令牌请求
export interface RefreshTokenRequest {
  refreshToken: string
}

// 刷新令牌响应
export interface RefreshTokenResponse {
  accessToken: string
  refreshToken?: string
  tokenType: string
  expiresIn: number
}