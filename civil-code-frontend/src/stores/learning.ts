import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { LearningApi } from '@/api/learning'

export interface LearningRecord {
  id: string
  userId: string
  articleId: string
  progress: number
  completedAt?: Date
  score?: number
}

export interface LearningProgress {
  totalArticles: number
  completedArticles: number
  totalScore: number
  averageScore: number
  studyTime: number // 学习时长（分钟）
}

export const useLearningStore = defineStore('learning', () => {
  // 状态
  const learningRecords = ref<LearningRecord[]>([])
  const currentProgress = ref<LearningProgress>({
    totalArticles: 0,
    completedArticles: 0,
    totalScore: 0,
    averageScore: 0,
    studyTime: 0
  })
  const isLoading = ref(false)

  // 计算属性
  const completionRate = computed(() => {
    if (currentProgress.value.totalArticles === 0) return 0
    return (currentProgress.value.completedArticles / currentProgress.value.totalArticles) * 100
  })

  const studyLevel = computed(() => {
    const score = currentProgress.value.averageScore
    if (score >= 90) return '法律专家'
    if (score >= 80) return '法律达人'
    if (score >= 70) return '法律学者'
    if (score >= 60) return '法律新手'
    return '初学者'
  })

  // 方法
  const fetchLearningRecords = async (userId: string) => {
    try {
      isLoading.value = true
      const records = await LearningApi.getLearningRecords(userId)
      learningRecords.value = records
    } catch (error) {
      console.error('获取学习记录失败:', error)
    } finally {
      isLoading.value = false
    }
  }

  const fetchLearningProgress = async (userId: string) => {
    try {
      isLoading.value = true
      const progress = await LearningApi.getLearningProgress(userId)
      currentProgress.value = progress
    } catch (error) {
      console.error('获取学习进度失败:', error)
    } finally {
      isLoading.value = false
    }
  }

  const updateLearningRecord = async (record: Partial<LearningRecord>) => {
    try {
      const updatedRecord = await LearningApi.updateLearningRecord(record)
      const index = learningRecords.value.findIndex(r => r.id === updatedRecord.id)
      if (index !== -1) {
        learningRecords.value[index] = updatedRecord
      } else {
        learningRecords.value.push(updatedRecord)
      }
      return updatedRecord
    } catch (error) {
      console.error('更新学习记录失败:', error)
      throw error
    }
  }

  const markArticleCompleted = async (userId: string, articleId: string, score: number) => {
    try {
      const record = await LearningApi.markArticleCompleted(userId, articleId, score)
      await updateLearningRecord(record)
      await fetchLearningProgress(userId)
      return record
    } catch (error) {
      console.error('标记文章完成失败:', error)
      throw error
    }
  }

  const resetProgress = () => {
    learningRecords.value = []
    currentProgress.value = {
      totalArticles: 0,
      completedArticles: 0,
      totalScore: 0,
      averageScore: 0,
      studyTime: 0
    }
  }

  return {
    // 状态
    learningRecords,
    currentProgress,
    isLoading,
    
    // 计算属性
    completionRate,
    studyLevel,
    
    // 方法
    fetchLearningRecords,
    fetchLearningProgress,
    updateLearningRecord,
    markArticleCompleted,
    resetProgress
  }
})