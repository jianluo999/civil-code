/**
 * 场景相关类型定义 - 如法律情境般生动具体
 */

// 场景基础信息
export interface Scenario {
  id: number
  title: string
  description: string
  category: string
  categoryName?: string
  difficulty: 'BEGINNER' | 'INTERMEDIATE' | 'ADVANCED' | 'EXPERT'
  estimatedDuration: number // 分钟
  tags: string[]
  thumbnail?: string
  isActive: boolean
  isRecommended: boolean
  viewCount: number
  completionCount: number
  rating: number
  ratingCount: number
  createTime: string
  updateTime: string
  author?: string
  legalAreas: string[]
  prerequisites?: string[]
  learningObjectives: string[]
}

// 场景分类
export interface ScenarioCategory {
  code: string
  name: string
  description?: string
  icon?: string
  color?: string
  parentCode?: string
  sortOrder: number
  scenarioCount: number
}

// 场景选择项
export interface ScenarioChoice {
  id: number
  scenarioId: number
  parentChoiceId?: number
  choiceText: string
  choiceHint?: string
  choiceType: 'DECISION' | 'ACTION' | 'STATEMENT' | 'QUESTION'
  orderIndex: number
  isCorrect: boolean
  isEnabled: boolean
  legalBasis?: string
  consequences?: Record<string, any>
  experienceReward: number
  reputationImpact: number
  legalRiskLevel: 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL'
  moralWeight: number
  prerequisites?: string[]
  exclusions?: string[]
  stepCondition?: number
  requiredLevel?: number
}

// 场景会话
export interface ScenarioSession {
  id: number
  sessionUuid: string
  scenarioId: number
  userId: number
  status: 'CREATED' | 'IN_PROGRESS' | 'PAUSED' | 'COMPLETED' | 'ABANDONED' | 'FAILED'
  currentStep: number
  totalSteps: number
  completionRate: number
  score: number
  startTime: string
  endTime?: string
  lastActivityTime: string
  retryCount: number
  hintUsedCount: number
  currentState?: Record<string, any>
  sessionData?: Record<string, any>
  learningOutcomes?: Record<string, any>
}

// 场景状态DTO
export interface ScenarioStateDto {
  sessionId: string
  currentState: string
  currentStep: number
  totalSteps: number
  completionRate: number
  stateData: Record<string, any>
  availableChoices: any[]
}

// 选择请求
export interface ChoiceRequest {
  choiceId: number
  reasoning?: string
  confidence?: number
  timeSpent?: number
}

// 选择响应
export interface ChoiceResponse {
  choiceId: number
  choiceText: string
  isCorrect: boolean
  legalBasis?: string
  consequences: Record<string, any>
  experienceGained: number
  reputationChange: number
  result: 'SUCCESS' | 'FAILURE' | 'LEARNING_OPPORTUNITY' | 'NEUTRAL'
  message: string
  explanation?: string
  relatedArticles?: string[]
  nextChoices?: ScenarioChoice[]
}

// 场景搜索参数
export interface ScenarioSearchParams {
  keyword?: string
  category?: string
  difficulty?: string
  tags?: string[]
  page?: number
  size?: number
  sort?: string
  order?: 'asc' | 'desc'
  isRecommended?: boolean
  isActive?: boolean
}

// 场景列表响应
export interface ScenarioListResponse {
  content: Scenario[]
  page: number
  size: number
  total: number
  totalPages: number
  first: boolean
  last: boolean
}

// 场景统计信息
export interface ScenarioStats {
  scenarioId: number
  totalSessions: number
  completedSessions: number
  averageScore: number
  averageCompletionTime: number
  popularChoices: Array<{
    choiceId: number
    choiceText: string
    selectionCount: number
    successRate: number
  }>
  difficultyDistribution: Record<string, number>
  categoryDistribution: Record<string, number>
}

// 场景学习成果
export interface ScenarioLearningOutcome {
  sessionId: string
  scenarioId: number
  totalChoices: number
  correctChoices: number
  accuracy: number
  completionTime: number
  knowledgePointsLearned: string[]
  skillsImproved: string[]
  recommendedNextSteps: string[]
  certificates?: string[]
}

// 场景触发条件
export interface ScenarioTrigger {
  id: number
  scenarioId: number
  triggerType: 'LOCATION' | 'TIME' | 'EVENT' | 'PROGRESS' | 'MANUAL'
  conditions: Record<string, any>
  priority: number
  isActive: boolean
  description?: string
}

// 虚拟城市位置
export interface VirtualLocation {
  id: number
  name: string
  type: 'BUILDING' | 'AREA' | 'LANDMARK'
  coordinates: {
    x: number
    y: number
    z?: number
  }
  description?: string
  availableScenarios: number[]
  requirements?: Record<string, any>
}

// 场景历史记录
export interface ScenarioHistory {
  sessionId: string
  scenarioId: number
  scenarioTitle: string
  status: string
  score: number
  completionRate: number
  startTime: string
  endTime?: string
  duration: number
  choicesMade: number
  hintsUsed: number
  retryCount: number
}

// 场景推荐
export interface ScenarioRecommendation {
  scenario: Scenario
  reason: 'PERSONALIZED' | 'POPULAR' | 'DIFFICULTY_MATCH' | 'TOPIC_RELATED' | 'SEQUENTIAL'
  explanation: string
  confidence: number
  estimatedSuccessRate: number
}