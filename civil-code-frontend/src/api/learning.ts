import { apiClient } from './index'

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
  studyTime: number
}

export interface Article {
  id: string
  title: string
  content: string
  category: string
  difficulty: 'beginner' | 'intermediate' | 'advanced'
  estimatedTime: number
  tags: string[]
  createdAt: Date
  updatedAt: Date
}

export interface StudyPlan {
  id: string
  userId: string
  title: string
  description: string
  articles: string[]
  targetDate: Date
  progress: number
  createdAt: Date
}

export const LearningApi = {
  // 获取学习记录
  async getLearningRecords(userId: string): Promise<LearningRecord[]> {
    try {
      const response = await apiClient.get(`/learning/records/${userId}`)
      return response.data
    } catch (error) {
      console.error('获取学习记录失败:', error)
      // 返回模拟数据
      return [
        {
          id: '1',
          userId,
          articleId: 'article-1',
          progress: 100,
          completedAt: new Date('2024-01-15'),
          score: 85
        },
        {
          id: '2',
          userId,
          articleId: 'article-2',
          progress: 60,
          score: 78
        }
      ]
    }
  },

  // 获取学习进度
  async getLearningProgress(userId: string): Promise<LearningProgress> {
    try {
      const response = await apiClient.get(`/learning/progress/${userId}`)
      return response.data
    } catch (error) {
      console.error('获取学习进度失败:', error)
      // 返回模拟数据
      return {
        totalArticles: 50,
        completedArticles: 12,
        totalScore: 960,
        averageScore: 80,
        studyTime: 240
      }
    }
  },

  // 更新学习记录
  async updateLearningRecord(record: Partial<LearningRecord>): Promise<LearningRecord> {
    try {
      const response = await apiClient.put('/learning/records', record)
      return response.data
    } catch (error) {
      console.error('更新学习记录失败:', error)
      // 返回模拟数据
      return {
        id: record.id || Date.now().toString(),
        userId: record.userId || '',
        articleId: record.articleId || '',
        progress: record.progress || 0,
        completedAt: record.completedAt,
        score: record.score
      }
    }
  },

  // 标记文章完成
  async markArticleCompleted(userId: string, articleId: string, score: number): Promise<LearningRecord> {
    try {
      const response = await apiClient.post('/learning/complete', {
        userId,
        articleId,
        score
      })
      return response.data
    } catch (error) {
      console.error('标记文章完成失败:', error)
      // 返回模拟数据
      return {
        id: Date.now().toString(),
        userId,
        articleId,
        progress: 100,
        completedAt: new Date(),
        score
      }
    }
  },

  // 获取文章列表
  async getArticles(category?: string, difficulty?: string): Promise<Article[]> {
    try {
      const params = new URLSearchParams()
      if (category) params.append('category', category)
      if (difficulty) params.append('difficulty', difficulty)
      
      const response = await apiClient.get(`/learning/articles?${params}`)
      return response.data
    } catch (error) {
      console.error('获取文章列表失败:', error)
      // 返回模拟数据
      return [
        {
          id: 'article-1',
          title: '民法典总则编概述',
          content: '民法典总则编是民法典的开篇...',
          category: '总则',
          difficulty: 'beginner',
          estimatedTime: 15,
          tags: ['基础', '总则', '民法典'],
          createdAt: new Date('2024-01-01'),
          updatedAt: new Date('2024-01-01')
        },
        {
          id: 'article-2',
          title: '物权法基本原理',
          content: '物权是指权利人依法对特定的物...',
          category: '物权',
          difficulty: 'intermediate',
          estimatedTime: 25,
          tags: ['物权', '所有权', '用益物权'],
          createdAt: new Date('2024-01-02'),
          updatedAt: new Date('2024-01-02')
        }
      ]
    }
  },

  // 获取文章详情
  async getArticleById(id: string): Promise<Article | null> {
    try {
      const response = await apiClient.get(`/learning/articles/${id}`)
      return response.data
    } catch (error) {
      console.error('获取文章详情失败:', error)
      return null
    }
  },

  // 获取学习计划
  async getStudyPlans(userId: string): Promise<StudyPlan[]> {
    try {
      const response = await apiClient.get(`/learning/plans/${userId}`)
      return response.data
    } catch (error) {
      console.error('获取学习计划失败:', error)
      // 返回模拟数据
      return [
        {
          id: 'plan-1',
          userId,
          title: '民法典基础学习计划',
          description: '系统学习民法典基础知识',
          articles: ['article-1', 'article-2'],
          targetDate: new Date('2024-03-01'),
          progress: 40,
          createdAt: new Date('2024-01-01')
        }
      ]
    }
  },

  // 创建学习计划
  async createStudyPlan(plan: Omit<StudyPlan, 'id' | 'createdAt'>): Promise<StudyPlan> {
    try {
      const response = await apiClient.post('/learning/plans', plan)
      return response.data
    } catch (error) {
      console.error('创建学习计划失败:', error)
      // 返回模拟数据
      return {
        ...plan,
        id: Date.now().toString(),
        createdAt: new Date()
      }
    }
  }
}