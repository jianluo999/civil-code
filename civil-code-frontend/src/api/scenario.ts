import { request } from './index'

export interface ScenarioQuery {
  page?: number
  size?: number
  category?: string
  keyword?: string
  difficulty?: string
  sort?: string
  order?: string
}

export interface ScenarioDto {
  id: string
  code: string
  title: string
  description: string
  category: string
  difficultyLevel: string
  estimatedDuration: number
  totalSteps: number
  status: string
  createdAt: string
  updatedAt: string
}

export interface ScenarioSessionDto {
  id: string
  userId: string
  scenarioId: string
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
  sessionData: any
  createdAt: string
  updatedAt: string
}

export interface ScenarioChoiceDto {
  id: string
  scenarioId: string
  choiceText: string
  choiceOrder: number
  legalBasis: string
  consequenceDescription: string
  scoreImpact: number
  nextScenarioId?: string
  createdAt: string
  updatedAt: string
}

export const ScenarioApi = {
  /**
   * 获取场景列表
   */
  async getScenarios(params: ScenarioQuery = {}) {
    const queryParams = new URLSearchParams()
    
    if (params.page !== undefined) queryParams.append('page', String(params.page + 1)) // 后端从1开始
    if (params.size !== undefined) queryParams.append('size', String(params.size))
    if (params.category) queryParams.append('category', params.category)
    if (params.keyword) queryParams.append('keyword', params.keyword)
    if (params.sort) queryParams.append('sort', params.sort)
    if (params.order) queryParams.append('order', params.order)
    
    return request.get<{
      content: ScenarioDto[]
      totalElements: number
      totalPages: number
      size: number
      number: number
    }>(`/api/scenarios?${queryParams.toString()}`)
  },

  /**
   * 获取场景详情
   */
  async getScenarioDetails(scenarioId: string) {
    return request.get<ScenarioDto>(`/api/scenarios/${scenarioId}`)
  },

  /**
   * 搜索场景
   */
  async searchScenarios(params: {
    keyword: string
    category?: string
    difficulty?: string
    page?: number
    size?: number
  }) {
    const queryParams = new URLSearchParams()
    queryParams.append('keyword', params.keyword)
    
    if (params.category) queryParams.append('category', params.category)
    if (params.difficulty) queryParams.append('difficulty', params.difficulty)
    if (params.page !== undefined) queryParams.append('page', String(params.page))
    if (params.size !== undefined) queryParams.append('size', String(params.size))
    
    return request.get<{
      content: ScenarioDto[]
      totalElements: number
      totalPages: number
    }>(`/api/scenarios/search?${queryParams.toString()}`)
  },

  /**
   * 获取热门场景
   */
  async getPopularScenarios(limit: number = 10, period: string = 'week') {
    return request.get<ScenarioDto[]>(`/api/scenarios/popular?limit=${limit}&period=${period}`)
  },

  /**
   * 获取场景分类统计
   */
  async getCategories() {
    return request.get<Array<{
      category: string
      name: string
      count: number
    }>>('/api/scenarios/categories')
  },

  /**
   * 开始场景体验
   */
  async startScenario(scenarioId: string) {
    return request.post<ScenarioSessionDto>(`/api/scenarios/${scenarioId}/start`)
  },

  /**
   * 处理用户选择
   */
  async makeChoice(sessionId: string, choiceId: string, additionalData?: any) {
    const params = new URLSearchParams()
    params.append('choiceId', choiceId)
    
    return request.post<ScenarioSessionDto>(
      `/api/scenarios/sessions/${sessionId}/choice?${params.toString()}`,
      additionalData || {}
    )
  },

  /**
   * 获取场景状态
   */
  async getScenarioState(sessionId: string) {
    return request.get<{
      currentStep: number
      totalSteps: number
      progress: number
      availableChoices: ScenarioChoiceDto[]
      currentContext: any
    }>(`/api/scenarios/sessions/${sessionId}/state`)
  },

  /**
   * 暂停场景会话
   */
  async pauseSession(sessionId: string) {
    return request.post<ScenarioSessionDto>(`/api/scenarios/sessions/${sessionId}/pause`)
  },

  /**
   * 恢复场景会话
   */
  async resumeSession(sessionId: string) {
    return request.post<ScenarioSessionDto>(`/api/scenarios/sessions/${sessionId}/resume`)
  },

  /**
   * 获取用户场景会话
   */
  async getUserSessions(params: { page?: number; size?: number } = {}) {
    const queryParams = new URLSearchParams()
    if (params.page !== undefined) queryParams.append('page', String(params.page))
    if (params.size !== undefined) queryParams.append('size', String(params.size))
    
    return request.get<{
      content: ScenarioSessionDto[]
      totalElements: number
      totalPages: number
    }>(`/api/scenarios/sessions?${queryParams.toString()}`)
  },

  /**
   * 获取用户活跃会话
   */
  async getUserActiveSessions() {
    return request.get<ScenarioSessionDto[]>('/api/scenarios/sessions/active')
  },

  /**
   * 获取场景选择
   */
  async getScenarioChoices(scenarioId: string) {
    return request.get<ScenarioChoiceDto[]>(`/api/scenarios/${scenarioId}/choices`)
  },

  /**
   * 获取场景统计
   */
  async getScenarioStatistics() {
    return request.get<{
      totalScenarios: number
      publishedScenarios: number
      categoryStats: Record<string, number>
      difficultyStats: Record<string, number>
    }>('/api/scenarios/statistics')
  },

  /**
   * 获取用户场景统计
   */
  async getUserScenarioStatistics() {
    return request.get<{
      totalSessions: number
      completedSessions: number
      activeSessions: number
      pausedSessions: number
      averageScore: number
      completionRate: number
    }>('/api/scenarios/user/statistics')
  }
}