/**
 * 用户服务API - 数字法律世界的身份管理
 * 如户籍管理员，精确记录每个用户的法律学习历程
 */

import { request, ApiResponse, PageResponse } from './index'

// 用户相关类型定义
export interface UserDto {
  id: number
  username: string
  email: string
  nickname: string
  avatar: string
  roles: string[]
  permissions: string[]
  profile: UserProfileDto
  isActive: boolean
  lastLoginTime: string
  createdAt: string
  updatedAt: string
}

export interface UserProfileDto {
  realName: string
  phoneNumber: string
  idCard: string
  birthDate: string
  gender: string
  education: string
  profession: string
  workUnit: string
  address: string
  maritalStatus: string
  emergencyContact: string
  learningPreferences: Record<string, any>
  privacySettings: Record<string, any>
}

export interface LoginRequest {
  username: string
  password: string
  captcha?: string
}

export interface RegisterRequest {
  username: string
  password: string
  email: string
  nickname: string
  captcha: string
}

export interface AuthResponse {
  accessToken: string
  refreshToken: string
  user: UserDto
  expiresIn: number
}

/**
 * 用户API服务类
 * 如用户服务中心，管理所有用户相关操作
 */
export class UserApi {
  
  /**
   * 用户登录
   * 如进入法律学习世界的身份验证
   */
  static login(loginData: LoginRequest): Promise<ApiResponse<AuthResponse>> {
    return request.post('/user/auth/login', loginData)
  }
  
  /**
   * 用户注册
   * 如在法律世界建立新的身份档案
   */
  static register(registerData: RegisterRequest): Promise<ApiResponse<UserDto>> {
    return request.post('/user/auth/register', registerData)
  }
  
  /**
   * 刷新令牌
   * 如延长在法律世界的通行证有效期
   */
  static refreshToken(refreshToken: string): Promise<ApiResponse<AuthResponse>> {
    return request.post('/auth/refresh', { refreshToken })
  }
  
  /**
   * 用户登出
   * 如安全退出法律学习环境
   */
  static logout(): Promise<ApiResponse<void>> {
    return request.post('/auth/logout')
  }
  
  /**
   * 获取当前用户信息
   * 如查看个人在法律世界的档案
   */
  static getCurrentUser(): Promise<ApiResponse<UserDto>> {
    return request.get('/user/users/profile')
  }
  
  /**
   * 获取用户详细资料
   * 如查看用户的详细档案信息
   */
  static getUserProfile(): Promise<ApiResponse<UserProfileDto>> {
    return request.get('/user/users/profile/detail')
  }
  
  /**
   * 获取用户统计信息
   * 如查看用户的学习统计数据
   */
  static getUserStats(): Promise<ApiResponse<any>> {
    return request.get('/user/users/stats')
  }
  
  /**
   * 更新用户信息
   * 如修改个人档案信息
   */
  static updateProfile(profileData: Partial<UserProfileDto>): Promise<ApiResponse<UserDto>> {
    return request.put('/users/profile', profileData)
  }
  
  /**
   * 修改密码
   * 如更新法律世界的安全密钥
   */
  static changePassword(oldPassword: string, newPassword: string): Promise<ApiResponse<void>> {
    return request.put('/users/password', { oldPassword, newPassword })
  }
  
  /**
   * 上传头像
   * 如更新个人形象照片
   */
  static uploadAvatar(file: File): Promise<ApiResponse<string>> {
    return request.upload('/users/avatar', file)
  }
  
  /**
   * 获取用户列表（管理员功能）
   * 如查看所有用户档案
   */
  static getUsers(params?: {
    page?: number
    size?: number
    keyword?: string
    role?: string
    status?: string
  }): Promise<ApiResponse<PageResponse<UserDto>>> {
    return request.get('/admin/users', params)
  }
  
  /**
   * 获取用户详情（管理员功能）
   * 如查看特定用户的详细档案
   */
  static getUserDetail(userId: number): Promise<ApiResponse<UserDto>> {
    return request.get(`/admin/users/${userId}`)
  }
}

// 诉讼模拟相关类型定义
export interface LitigationProcessDto {
  id: number
  userId: number
  caseTitle: string
  caseType: string
  currentStage: string
  simulationMode: string
  processStatus: string
  stageProgress: Record<string, any>
  stageHistory: any[]
  litigationFee: number
  estimatedDuration: number
  startTime: string
  endTime?: string
  createdAt: string
  updatedAt: string
}

export interface LegalDocumentDto {
  id: number
  litigationId: number
  documentType: string
  title: string
  content: string
  templateId?: number
  documentData: Record<string, any>
  status: string
  createdBy: number
  reviewedBy?: number
  createdAt: string
  reviewedAt?: string
}

export interface StageGuidanceDto {
  stage: string
  title: string
  description: string
  requirements: string[]
  documents: string[]
  timeLimit: number
  tips: string[]
  relatedArticles: string[]
}

export interface DocumentTemplate {
  id: number
  name: string
  category: string
  description: string
  template: string
  variables: Record<string, any>
  isActive: boolean
}

/**
 * 诉讼模拟API服务类
 * 如虚拟法庭的程序管理员，指导用户完成完整的诉讼体验
 */
export class LitigationApi {
  
  /**
   * 创建诉讼案件
   * 如启动一个新的法庭模拟程序
   */
  static createLitigation(litigationData: {
    userId: number
    caseTitle: string
    caseType: string
    simulationMode: string
    description?: string
  }): Promise<ApiResponse<LitigationProcessDto>> {
    return request.post('/litigation-simulation/create', litigationData)
  }
  
  /**
   * 获取用户诉讼历史
   * 如查看用户的法庭体验记录
   */
  static getUserLitigationHistory(userId: number, params?: {
    page?: number
    size?: number
    status?: string
  }): Promise<ApiResponse<PageResponse<LitigationProcessDto>>> {
    return request.get(`/litigation-simulation/user/${userId}/history`, params)
  }
  
  /**
   * 获取诉讼详情
   * 如查看特定案件的详细信息
   */
  static getLitigationDetail(litigationId: number): Promise<ApiResponse<LitigationProcessDto>> {
    return request.get(`/litigation-simulation/${litigationId}`)
  }
  
  /**
   * 推进诉讼阶段
   * 如进入下一个法庭程序阶段
   */
  static advanceStage(litigationId: number, data: {
    nextStage: string
    stageData: Record<string, any>
  }): Promise<ApiResponse<LitigationProcessDto>> {
    return request.post(`/litigation-simulation/${litigationId}/advance`, data)
  }
  
  /**
   * 获取阶段指导
   * 如获取当前阶段的操作指南
   */
  static getStageGuidance(litigationId: number): Promise<ApiResponse<StageGuidanceDto>> {
    return request.get(`/litigation-simulation/${litigationId}/guidance`)
  }
  
  /**
   * 生成法律文书
   * 如根据模板生成标准法律文书
   */
  static generateDocument(litigationId: number, data: {
    documentType: string
    documentParams: Record<string, any>
  }): Promise<ApiResponse<LegalDocumentDto>> {
    return request.post(`/litigation-simulation/${litigationId}/generate-document`, data)
  }
  
  /**
   * 获取文书列表
   * 如查看案件相关的所有文书
   */
  static getDocuments(litigationId: number): Promise<ApiResponse<LegalDocumentDto[]>> {
    return request.get(`/litigation-simulation/${litigationId}/documents`)
  }
  
  /**
   * 计算诉讼费用
   * 如计算案件的各项法庭费用
   */
  static calculateFees(litigationId: number): Promise<ApiResponse<{
    totalFee: number
    feeDetails: Record<string, number>
    calculation: string
  }>> {
    return request.get(`/litigation-simulation/${litigationId}/calculate-fees`)
  }
  
  /**
   * 模拟庭审
   * 如进入虚拟法庭进行庭审体验
   */
  static simulateTrial(litigationId: number, trialData: {
    participants: any[]
    evidence: any[]
    arguments: any[]
  }): Promise<ApiResponse<{
    trialRecord: any
    judgment: any
    nextSteps: string[]
  }>> {
    return request.post(`/litigation-simulation/${litigationId}/simulate-trial`, trialData)
  }
  
  /**
   * 生成判决书
   * 如基于庭审过程生成判决文书
   */
  static generateJudgment(litigationId: number, judgmentData: {
    facts: string
    reasoning: string
    conclusion: string
  }): Promise<ApiResponse<LegalDocumentDto>> {
    return request.post(`/litigation-simulation/${litigationId}/generate-judgment`, judgmentData)
  }
  
  /**
   * 执行判决
   * 如模拟判决执行过程
   */
  static executeJudgment(litigationId: number, executionData: {
    executionMethod: string
    executionPlan: Record<string, any>
  }): Promise<ApiResponse<LitigationProcessDto>> {
    return request.post(`/litigation-simulation/${litigationId}/execute`, executionData)
  }
  
  /**
   * 暂停诉讼
   * 如中止诉讼程序
   */
  static pauseLitigation(litigationId: number, reason: string): Promise<ApiResponse<LitigationProcessDto>> {
    return request.post(`/litigation-simulation/${litigationId}/pause`, { reason })
  }
  
  /**
   * 恢复诉讼
   * 如重新启动中止的诉讼程序
   */
  static resumeLitigation(litigationId: number): Promise<ApiResponse<LitigationProcessDto>> {
    return request.post(`/litigation-simulation/${litigationId}/resume`)
  }
  
  /**
   * 结束诉讼
   * 如正式结束整个诉讼流程
   */
  static terminateLitigation(litigationId: number, reason: string): Promise<ApiResponse<LitigationProcessDto>> {
    return request.post(`/litigation-simulation/${litigationId}/terminate`, { reason })
  }
  
  /**
   * 获取文书模板
   * 如获取各类法律文书的标准模板
   */
  static getDocumentTemplates(category?: string): Promise<ApiResponse<DocumentTemplate[]>> {
    return request.get('/litigation-simulation/templates', { category })
  }
  
  /**
   * 获取诉讼统计
   * 如查看诉讼模拟的整体数据
   */
  static getLitigationStatistics(): Promise<ApiResponse<Record<string, any>>> {
    return request.get('/litigation-simulation/statistics')
  }
}

