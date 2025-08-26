import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { 
  LearningRecord,
  LearningStats,
  Achievement,
  StudyPlan,
  KnowledgePoint
} from '@/types/learning'
import { LearningApi } from '@/api/learning'

/**
 * 学习状态管理 - 如贤师般记录并引导每一步学习足迹
 */
export const useLearningStore = defineStore('learning', () => {
  // 状态
  const learningRecords = ref<LearningRecord[]>([])
  const learningStats = ref<LearningStats | null>(null)
  const achievements = ref<Achievement[]>([])
  const currentStudyPlan = ref<StudyPlan | null>(null)
  const knowledgePoints = ref<KnowledgePoint[]>([])
  const recentLearning = ref<LearningRecord[]>([])
  const isLoading = ref(false)
  const error = ref<string | null>(null)

  // 学习统计状态
  const totalStudyTime = ref(0)
  const weeklyStudyTime = ref(0)
  const completedCases = ref(0)
  const completedScenarios = ref(0)
  const currentStreak = ref(0)
  const legalLiteracyLevel = ref(1)

  // 计算属性
  const hasLearningData = computed(() => learningRecords.value.length > 0)
  const learningProgress = computed(() => {
    if (!currentStudyPlan.value) return 0
    const completed = currentStudyPlan.value.completedModules || 0
    const total = currentStudyPlan.value.totalModules || 1
    return Math.round((completed / total) * 100)
  })
  
  const todayStudyTime = computed(() => {
    const today = new Date().toDateString()
    return learningRecords.value
      .filter(record => new Date(record.studyDate).toDateString() === today)
      .reduce((total, record) => total + (record.studyDuration || 0), 0)
  })

  const recentAchievements = computed(() => {
    return achievements.value
      .filter(achievement => achievement.unlockedDate)
      .sort((a, b) => new Date(b.unlockedDate!).getTime() - new Date(a.unlockedDate!).getTime())
      .slice(0, 5)
  })

  const masteredKnowledgePoints = computed(() => {
    return knowledgePoints.value.filter(kp => kp.masteryLevel >= 80)
  })

  // 操作方法
  const loadLearningRecords = async (params?: {
    page?: number
    size?: number
    startDate?: string
    endDate?: string
    contentType?: string
  }) => {
    try {
      isLoading.value = true
      error.value = null
      
      const response = await LearningApi.getLearningRecords(params)
      learningRecords.value = response.content
      
      return response
    } catch (err: any) {
      error.value = err.message || '加载学习记录失败'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  const loadLearningStats = async () => {
    try {
      const stats = await LearningApi.getLearningStats()
      learningStats.value = stats
      
      // 更新统计数据
      totalStudyTime.value = stats.totalStudyTime || 0
      weeklyStudyTime.value = stats.weeklyStudyTime || 0
      completedCases.value = stats.completedCases || 0
      completedScenarios.value = stats.completedScenarios || 0
      currentStreak.value = stats.currentStreak || 0
      legalLiteracyLevel.value = stats.legalLiteracyLevel || 1
      
      return stats
    } catch (err: any) {
      console.error('加载学习统计失败', err)
      return null
    }
  }

  const loadAchievements = async () => {
    try {
      const achievementList = await LearningApi.getAchievements()
      achievements.value = achievementList
      return achievementList
    } catch (err: any) {
      console.error('加载成就列表失败', err)
      return []
    }
  }

  const loadCurrentStudyPlan = async () => {
    try {
      const plan = await LearningApi.getCurrentStudyPlan()
      currentStudyPlan.value = plan
      return plan
    } catch (err: any) {
      console.warn('加载学习计划失败', err)
      return null
    }
  }

  const loadKnowledgePoints = async () => {
    try {
      const points = await LearningApi.getKnowledgePoints()
      knowledgePoints.value = points
      return points
    } catch (err: any) {
      console.error('加载知识点失败', err)
      return []
    }
  }

  const recordLearning = async (recordData: {
    contentType: string
    contentId: number
    studyDuration: number
    completionRate: number
    score?: number
    knowledgePoints?: string[]
  }) => {
    try {
      const record = await LearningApi.recordLearning(recordData)
      
      // 添加到记录列表
      learningRecords.value.unshift(record)
      recentLearning.value.unshift(record)
      
      // 保持最近学习记录在合理数量
      if (recentLearning.value.length > 10) {
        recentLearning.value = recentLearning.value.slice(0, 10)
      }
      
      // 刷新统计数据
      await loadLearningStats()
      
      return record
    } catch (err: any) {
      error.value = err.message || '记录学习失败'
      throw err
    }
  }

  const updateKnowledgePointMastery = async (pointId: number, masteryLevel: number) => {
    try {
      const updatedPoint = await LearningApi.updateKnowledgePointMastery(pointId, masteryLevel)
      
      // 更新本地状态
      const index = knowledgePoints.value.findIndex(kp => kp.id === pointId)
      if (index !== -1) {
        knowledgePoints.value[index] = updatedPoint
      }
      
      return updatedPoint
    } catch (err: any) {
      error.value = err.message || '更新知识点掌握度失败'
      throw err
    }
  }

  const createStudyPlan = async (planData: {
    title: string
    description?: string
    targetDuration: number
    modules: string[]
  }) => {
    try {
      isLoading.value = true
      const plan = await LearningApi.createStudyPlan(planData)
      currentStudyPlan.value = plan
      return plan
    } catch (err: any) {
      error.value = err.message || '创建学习计划失败'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  const updateStudyPlan = async (planId: number, updateData: Partial<StudyPlan>) => {
    try {
      isLoading.value = true
      const updatedPlan = await LearningApi.updateStudyPlan(planId, updateData)
      
      if (currentStudyPlan.value?.id === planId) {
        currentStudyPlan.value = updatedPlan
      }
      
      return updatedPlan
    } catch (err: any) {
      error.value = err.message || '更新学习计划失败'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  const getRecommendedContent = async () => {
    try {
      const recommendations = await LearningApi.getRecommendedContent()
      return recommendations
    } catch (err: any) {
      console.error('获取推荐内容失败', err)
      return []
    }
  }

  const checkNewAchievements = async () => {
    try {
      const newAchievements = await LearningApi.checkNewAchievements()
      
      // 将新成就添加到列表
      newAchievements.forEach(achievement => {
        const existingIndex = achievements.value.findIndex(a => a.id === achievement.id)
        if (existingIndex !== -1) {
          achievements.value[existingIndex] = achievement
        } else {
          achievements.value.push(achievement)
        }
      })
      
      return newAchievements
    } catch (err: any) {
      console.error('检查新成就失败', err)
      return []
    }
  }

  const getWeeklyReport = async () => {
    try {
      const report = await LearningApi.getWeeklyReport()
      return report
    } catch (err: any) {
      console.error('获取周报失败', err)
      return null
    }
  }

  // 初始化学习数据
  const initializeLearningData = async () => {
    try {
      await Promise.all([
        loadLearningStats(),
        loadAchievements(),
        loadCurrentStudyPlan(),
        loadKnowledgePoints()
      ])
      
      // 加载最近的学习记录
      const recentRecords = await loadLearningRecords({ size: 10 })
      recentLearning.value = recentRecords.content.slice(0, 10)
      
    } catch (err) {
      console.error('初始化学习数据失败', err)
    }
  }

  // 重置状态
  const resetLearningState = () => {
    learningRecords.value = []
    learningStats.value = null
    achievements.value = []
    currentStudyPlan.value = null
    knowledgePoints.value = []
    recentLearning.value = []
    totalStudyTime.value = 0
    weeklyStudyTime.value = 0
    completedCases.value = 0
    completedScenarios.value = 0
    currentStreak.value = 0
    legalLiteracyLevel.value = 1
    error.value = null
  }

  return {
    // 状态
    learningRecords,
    learningStats,
    achievements,
    currentStudyPlan,
    knowledgePoints,
    recentLearning,
    isLoading,
    error,
    
    // 统计状态
    totalStudyTime,
    weeklyStudyTime,
    completedCases,
    completedScenarios,
    currentStreak,
    legalLiteracyLevel,
    
    // 计算属性
    hasLearningData,
    learningProgress,
    todayStudyTime,
    recentAchievements,
    masteredKnowledgePoints,
    
    // 操作方法
    loadLearningRecords,
    loadLearningStats,
    loadAchievements,
    loadCurrentStudyPlan,
    loadKnowledgePoints,
    recordLearning,
    updateKnowledgePointMastery,
    createStudyPlan,
    updateStudyPlan,
    getRecommendedContent,
    checkNewAchievements,
    getWeeklyReport,
    initializeLearningData,
    resetLearningState
  }
})