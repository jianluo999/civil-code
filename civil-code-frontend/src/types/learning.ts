/**
 * 学习相关类型定义 - 如智慧积累般有序记录
 */

// 学习记录
export interface LearningRecord {
  id: number
  userId: number
  contentType: 'SCENARIO' | 'CASE' | 'ARTICLE' | 'VIDEO' | 'QUIZ' | 'READING'
  contentId: number
  contentTitle: string
  studyDate: string
  studyDuration: number // 秒
  completionRate: number // 百分比
  score?: number
  maxScore?: number
  accuracy?: number
  attempts: number
  isCompleted: boolean
  knowledgePoints: string[]
  skillsImproved: string[]
  difficulty: 'BEGINNER' | 'INTERMEDIATE' | 'ADVANCED' | 'EXPERT'
  feedback?: string
  notes?: string
  tags?: string[]
  createTime: string
  updateTime: string
}

// 学习统计
export interface LearningStats {
  userId: number
  totalStudyTime: number // 总学习时间（秒）
  weeklyStudyTime: number // 本周学习时间
  monthlyStudyTime: number // 本月学习时间
  dailyAverageTime: number // 日均学习时间
  studyDays: number // 学习天数
  currentStreak: number // 当前连续学习天数
  maxStreak: number // 最长连续学习天数
  completedCases: number // 完成案例数
  completedScenarios: number // 完成场景数
  completedQuizzes: number // 完成测试数
  totalScore: number // 总分
  averageScore: number // 平均分
  accuracy: number // 正确率
  legalLiteracyLevel: number // 法律素养等级
  level: number // 用户等级
  experience: number // 经验值
  nextLevelExperience: number // 下一等级所需经验
  rank: number // 排名
  rankPercentile: number // 排名百分位
  improvementRate: number // 进步率
  weakAreas: string[] // 薄弱领域
  strongAreas: string[] // 强项领域
  recentTrends: LearningTrend[]
}

// 学习趋势
export interface LearningTrend {
  date: string
  studyTime: number
  score: number
  completedItems: number
  accuracy: number
}

// 成就
export interface Achievement {
  id: number
  code: string
  name: string
  description: string
  icon?: string
  category: 'STUDY_TIME' | 'ACCURACY' | 'STREAK' | 'COMPLETION' | 'SPECIAL' | 'MILESTONE'
  difficulty: 'BRONZE' | 'SILVER' | 'GOLD' | 'PLATINUM' | 'DIAMOND'
  points: number
  requirements: Record<string, any>
  isUnlocked: boolean
  unlockedDate?: string
  progress?: number
  maxProgress?: number
  rarity: number // 获得此成就的用户比例
}

// 学习计划
export interface StudyPlan {
  id: number
  userId: number
  title: string
  description?: string
  targetDuration: number // 计划持续时间（天）
  startDate: string
  endDate: string
  status: 'ACTIVE' | 'PAUSED' | 'COMPLETED' | 'CANCELLED'
  totalModules: number
  completedModules: number
  progressPercentage: number
  modules: StudyModule[]
  dailyGoal: number // 每日学习时间目标（分钟）
  weeklyGoal: number // 每周学习时间目标
  priority: 'LOW' | 'MEDIUM' | 'HIGH'
  reminders: StudyReminder[]
  createTime: string
  updateTime: string
}

// 学习模块
export interface StudyModule {
  id: number
  planId: number
  title: string
  description?: string
  contentType: 'SCENARIO' | 'CASE' | 'ARTICLE' | 'VIDEO' | 'QUIZ'
  contentIds: number[]
  estimatedDuration: number // 预计学习时间（分钟）
  difficulty: 'BEGINNER' | 'INTERMEDIATE' | 'ADVANCED' | 'EXPERT'
  prerequisites: number[] // 前置模块ID
  orderIndex: number
  isCompleted: boolean
  completedDate?: string
  score?: number
  feedback?: string
}

// 学习提醒
export interface StudyReminder {
  id: number
  userId: number
  planId?: number
  title: string
  message: string
  reminderTime: string
  frequency: 'ONCE' | 'DAILY' | 'WEEKLY' | 'MONTHLY'
  isActive: boolean
  lastSent?: string
  nextSend?: string
}

// 知识点
export interface KnowledgePoint {
  id: number
  code: string
  name: string
  description?: string
  category: string
  difficulty: 'BEGINNER' | 'INTERMEDIATE' | 'ADVANCED' | 'EXPERT'
  parentId?: number
  children?: KnowledgePoint[]
  relatedArticles: string[]
  relatedCases: number[]
  relatedScenarios: number[]
  masteryLevel: number // 掌握程度（0-100）
  studyCount: number // 学习次数
  lastStudied?: string
  averageScore: number
  timeSpent: number // 累计学习时间
  isImportant: boolean
  tags: string[]
}

// 学习建议
export interface LearningRecommendation {
  type: 'CONTENT' | 'SCHEDULE' | 'METHOD' | 'REVIEW'
  priority: 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT'
  title: string
  description: string
  actionItems: string[]
  contentIds?: number[]
  contentType?: string
  estimatedTime?: number
  reason: string
  confidence: number
  validUntil?: string
}

// 学习报告
export interface LearningReport {
  period: 'DAILY' | 'WEEKLY' | 'MONTHLY' | 'QUARTERLY' | 'YEARLY'
  startDate: string
  endDate: string
  summary: {
    totalStudyTime: number
    averageSessionTime: number
    completedItems: number
    averageScore: number
    accuracy: number
    improvement: number
    consistency: number
  }
  breakdown: {
    byContentType: Record<string, number>
    byDifficulty: Record<string, number>
    byCategory: Record<string, number>
    byDay: Array<{ date: string; time: number; score: number }>
  }
  achievements: Achievement[]
  milestones: Array<{
    date: string
    description: string
    type: 'ACHIEVEMENT' | 'LEVEL_UP' | 'STREAK' | 'COMPLETION'
  }>
  recommendations: LearningRecommendation[]
  nextGoals: string[]
}

// 学习搜索参数
export interface LearningSearchParams {
  contentType?: string
  category?: string
  difficulty?: string
  startDate?: string
  endDate?: string
  isCompleted?: boolean
  page?: number
  size?: number
  sort?: string
  order?: 'asc' | 'desc'
}

// 学习记录列表响应
export interface LearningRecordListResponse {
  content: LearningRecord[]
  page: number
  size: number
  total: number
  totalPages: number
  first: boolean
  last: boolean
}

// 个性化推荐内容
export interface PersonalizedContent {
  id: number
  contentType: 'SCENARIO' | 'CASE' | 'ARTICLE' | 'VIDEO' | 'QUIZ'
  title: string
  description: string
  difficulty: string
  estimatedTime: number
  relevanceScore: number
  reason: string
  thumbnail?: string
  tags: string[]
  isNew: boolean
  isTrending: boolean
}