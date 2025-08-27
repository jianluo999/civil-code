/**
 * 场景服务API - 虚拟法律世界的交互引擎
 * 如场景编剧，精心编排每一个法律学习的剧情
 */

import { request, ApiResponse, PageResponse } from './index'

// 场景相关类型定义
export interface ScenarioDto {
  id: number
  title: string
  description: string
  category: string
  difficulty: string
  estimatedTime: number
  learningObjectives: string[]
  tags: string[]
  isAvailable: boolean
  createdAt: string
  updatedAt: string
}

export interface ScenarioSessionDto {
  id: number
  sessionUuid: string
  userId: number
  scenarioId: number
  scenarioTitle: string
  sessionStatus: string
  currentStep: number
  totalSteps: number
  score: number
  progress: number
  startTime: string
  completedAt?: string
  pausedAt?: string
  resumedAt?: string
  sessionData: Record<string, any>
  createdAt: string
  updatedAt: string
}

export interface ScenarioChoiceDto {
  id: number
  scenarioId: number
  choiceCode: string
  choiceText: string
  description: string
  choiceType: string
  sortOrder: number
  isCorrect: boolean
  legalBasis: string
  consequences: Record<string, any>
  experienceReward: number
  reputationImpact: number
  createdAt: string
}

export interface ChoiceRequestDto {
  choiceId: number
  sessionData?: Record<string, any>
  timestamp: number
}

export interface ChoiceResponseDto {
  choiceId: number
  choiceText: string
  isCorrect: boolean
  legalBasis: string
  consequences: Record<string, any>
  experienceGained: number
  reputationChange: number
  result: string
  message: string
  nextChoices?: ScenarioChoiceDto[]
}

// 场景分类DTO
export interface ScenarioCategoryDto {
  code: string
  name: string
  description?: string
  icon?: string
  color?: string
  parentCode?: string
  sortOrder: number
  scenarioCount: number
}

export interface ScenarioStateDto {
  sessionId: string
  currentState: string
  currentStep: number
  totalSteps: number
  completionRate: number
  stateData: Record<string, any>
  availableChoices: any[]
}

export interface ScenarioStatistics {
  totalScenarios: number
  completedSessions: number
  averageScore: number
  popularCategories: string[]
  recentActivity: any[]
}

/**
 * 场景API服务类
 * 如虚拟法庭的智能管家，管理所有的场景交互
 */
export class ScenarioApi {
  
  /**
   * 开始场景体验
   * 如踏入法律剧场，开启沉浸式学习之旅
   */
  static startScenario(userId: number, scenarioId: number): Promise<ApiResponse<ScenarioSessionDto>> {
    return request.post(`/scenario/scenarios/${scenarioId}/start`, { userId })
  }
  
  /**
   * 获取场景列表
   * 如法律图书馆的场景索引
   */
  static getScenarios(params?: {
    page?: number
    size?: number
    category?: string
    difficulty?: string
    keyword?: string
  }): Promise<ApiResponse<PageResponse<ScenarioDto>>> {
    return request.get('/scenario/scenarios', params)
  }
  
  /**
   * 获取场景详情
   * 如深入了解某个法律案例的背景
   */
  static getScenarioDetail(scenarioId: number): Promise<ApiResponse<ScenarioDto>> {
    return request.get(`/scenarios/${scenarioId}`)
  }
  
  /**
   * 获取场景分类统计
   * 如查看场景库的分类分布
   */
  static getCategories(): Promise<ApiResponse<ScenarioCategoryDto[]>> {
    return request.get('/scenarios/categories')
  }
  
  /**
   * 获取场景选择项
   * 如查看法律剧本中的分支选择
   */
  static getScenarioChoices(scenarioId: number): Promise<ApiResponse<ScenarioChoiceDto[]>> {
    return request.get(`/scenarios/${scenarioId}/choices`)
  }
  
  /**
   * 处理用户选择
   * 如在法庭上做出关键决定
   */
  static processChoice(sessionId: number, choiceRequest: ChoiceRequestDto): Promise<ApiResponse<ChoiceResponseDto>> {
    return request.post(`/scenarios/sessions/${sessionId}/choice`, choiceRequest)
  }
  
  /**
   * 获取场景当前状态
   * 如查看案件审理的当前进度
   */
  static getCurrentState(sessionId: string): Promise<ApiResponse<ScenarioStateDto>> {
    return request.get(`/scenarios/sessions/${sessionId}/state`)
  }
  
  /**
   * 获取可用选择项
   * 如查看当前阶段可以采取的法律行动
   */
  static getAvailableChoices(sessionId: string): Promise<ApiResponse<any[]>> {
    return request.get(`/scenarios/sessions/${sessionId}/choices`)
  }
  
  /**
   * 暂停场景
   * 如案件审理的中止
   */
  static pauseScenario(sessionId: number): Promise<ApiResponse<ScenarioSessionDto>> {
    return request.post(`/scenarios/sessions/${sessionId}/pause`)
  }
  
  /**
   * 恢复场景
   * 如案件审理的恢复
   */
  static resumeScenario(sessionId: number): Promise<ApiResponse<ScenarioSessionDto>> {
    return request.post(`/scenarios/sessions/${sessionId}/resume`)
  }
  
  /**
   * 完成场景
   * 如案件的结案，生成学习总结
   */
  static completeScenario(sessionId: number, finalScore: number, completionData?: Record<string, any>): Promise<ApiResponse<ScenarioSessionDto>> {
    return request.post(`/scenarios/sessions/${sessionId}/complete`, {
      finalScore,
      completionData
    })
  }
  
  /**
   * 获取用户场景会话列表
   * 如查看用户的场景学习历史
   */
  static getUserSessions(userId: number, params?: {
    page?: number
    size?: number
    status?: string
  }): Promise<ApiResponse<PageResponse<ScenarioSessionDto>>> {
    return request.get(`/scenarios/users/${userId}/sessions`, params)
  }
  
  /**
   * 获取用户活跃会话
   * 如查看用户当前正在进行的所有场景学习
   */
  static getUserActiveSessions(userId: number): Promise<ApiResponse<ScenarioSessionDto[]>> {
    return request.get(`/scenarios/users/${userId}/active-sessions`)
  }
  
  /**
   * 搜索场景
   * 如在案例库中搜索相关场景
   */
  static searchScenarios(params: {
    keyword?: string
    category?: string
    difficulty?: string
    page?: number
    size?: number
  }): Promise<ApiResponse<PageResponse<ScenarioDto>>> {
    return request.get('/scenarios/search', params)
  }
  
  /**
   * 获取热门场景
   * 如查看最受欢迎的法律学习场景
   */
  static getPopularScenarios(limit: number = 10, period: string = 'week'): Promise<ApiResponse<ScenarioDto[]>> {
    return request.get('/scenarios/popular', { limit, period })
  }
  
  /**
   * 获取场景统计
   * 如查看场景的整体学习统计数据
   */
  static getScenarioStatistics(): Promise<ApiResponse<ScenarioStatistics>> {
    return request.get('/scenarios/statistics')
  }
  
  /**
   * 获取用户场景统计
   * 如查看用户的场景学习统计数据
   */
  static getUserScenarioStatistics(userId: number): Promise<ApiResponse<Record<string, any>>> {
    return request.get(`/scenarios/users/${userId}/statistics`)
  }
  
  /**
   * 获取场景提示
   * 如法律顾问的专业建议
   */
  static getScenarioHint(sessionId: string, hintType: string): Promise<ApiResponse<string>> {
    return request.get(`/scenarios/sessions/${sessionId}/hint`, { hintType })
  }
  
  /**
   * 重新开始场景
   * 如重新审理案件
   */
  static restartScenario(sessionId: string): Promise<ApiResponse<ScenarioSessionDto>> {
    return request.post(`/scenarios/sessions/${sessionId}/restart`)
  }
  
  /**
   * 收藏场景
   * 如将优秀案例加入个人收藏
   */
  static bookmarkScenario(sessionId: string): Promise<ApiResponse<void>> {
    return request.post(`/scenarios/sessions/${sessionId}/bookmark`)
  }
  
  /**
   * 分享场景
   * 如分享学习心得给朋友
   */
  static shareScenario(sessionId: string, shareOptions: Record<string, any>): Promise<ApiResponse<string>> {
    return request.post(`/scenarios/sessions/${sessionId}/share`, shareOptions)
  }
  
  /**
   * 提交场景反馈
   * 如对法律学习内容的评价建议
   */
  static submitFeedback(sessionId: string, feedback: string, rating: number): Promise<ApiResponse<void>> {
    return request.post(`/scenarios/sessions/${sessionId}/feedback`, {
      feedback,
      rating
    })
  }
}

export default ScenarioApi