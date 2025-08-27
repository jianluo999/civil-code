import { request } from './index'

export interface LegalArticle {
  id: number
  articleNumber: string
  title?: string
  content: string
  category: string
  chapter: string
  section: string
  keywords: string
  explanation: string
  importanceLevel: number
  difficultyLevel: number
  usageFrequency: number
  effectiveDate: string
  status: string
  viewCount: number
  citationCount: number
  favoriteCount: number
  isCore: boolean
  isRecommended: boolean
  createdAt: string
  updatedAt: string
}

export interface ArticleQuery {
  page?: number
  size?: number
  keyword?: string
  category?: string
  chapter?: string
  importanceLevel?: number
  difficultyLevel?: number
  isCore?: boolean
  isRecommended?: boolean
  sort?: string
  order?: string
}

export const CivilCodeApi = {
  /**
   * 获取法条列表
   */
  async getArticles(params: ArticleQuery = {}) {
    const queryParams = new URLSearchParams()
    
    if (params.page !== undefined) queryParams.append('page', String(params.page))
    if (params.size !== undefined) queryParams.append('size', String(params.size))
    if (params.keyword) queryParams.append('keyword', params.keyword)
    if (params.category) queryParams.append('category', params.category)
    if (params.chapter) queryParams.append('chapter', params.chapter)
    if (params.importanceLevel !== undefined) queryParams.append('importanceLevel', String(params.importanceLevel))
    if (params.difficultyLevel !== undefined) queryParams.append('difficultyLevel', String(params.difficultyLevel))
    if (params.isCore !== undefined) queryParams.append('isCore', String(params.isCore))
    if (params.isRecommended !== undefined) queryParams.append('isRecommended', String(params.isRecommended))
    if (params.sort) queryParams.append('sort', params.sort)
    if (params.order) queryParams.append('order', params.order)
    
    return request.get<{
      content: LegalArticle[]
      totalElements: number
      totalPages: number
      size: number
      number: number
    }>(`/api/legal/articles?${queryParams.toString()}`)
  },

  /**
   * 获取法条详情
   */
  async getArticleById(id: number) {
    return request.get<LegalArticle>(`/api/legal/articles/${id}`)
  },

  /**
   * 根据法条编号获取法条
   */
  async getArticleByNumber(articleNumber: string) {
    return request.get<LegalArticle>(`/api/legal/articles/number/${encodeURIComponent(articleNumber)}`)
  },

  /**
   * 搜索法条
   */
  async searchArticles(params: {
    keyword: string
    category?: string
    page?: number
    size?: number
  }) {
    const queryParams = new URLSearchParams()
    queryParams.append('keyword', params.keyword)
    
    if (params.category) queryParams.append('category', params.category)
    if (params.page !== undefined) queryParams.append('page', String(params.page))
    if (params.size !== undefined) queryParams.append('size', String(params.size))
    
    return request.get<{
      content: LegalArticle[]
      totalElements: number
      totalPages: number
    }>(`/api/legal/articles/search?${queryParams.toString()}`)
  },

  /**
   * 获取推荐法条
   */
  async getRecommendedArticles(limit: number = 10) {
    return request.get<LegalArticle[]>(`/api/legal/articles/recommended?limit=${limit}`)
  },

  /**
   * 获取核心法条
   */
  async getCoreArticles(limit: number = 20) {
    return request.get<LegalArticle[]>(`/api/legal/articles/core?limit=${limit}`)
  },

  /**
   * 获取法条统计信息
   */
  async getArticleStatistics() {
    return request.get<{
      totalArticles: number
      coreArticles: number
      recommendedArticles: number
      categoryStats: Record<string, number>
      importanceStats: Record<string, number>
      difficultyStats: Record<string, number>
    }>('/api/legal/articles/statistics')
  },

  /**
   * 获取法条分类
   */
  async getCategories() {
    return request.get<Array<{
      category: string
      name: string
      count: number
      description: string
    }>>('/api/legal/articles/categories')
  },

  /**
   * 获取章节列表
   */
  async getChapters(category?: string) {
    const queryParams = new URLSearchParams()
    if (category) queryParams.append('category', category)
    
    return request.get<Array<{
      chapter: string
      count: number
      category: string
    }>>(`/api/legal/articles/chapters?${queryParams.toString()}`)
  },

  /**
   * 收藏法条
   */
  async favoriteArticle(articleId: number) {
    return request.post<boolean>(`/api/legal/articles/${articleId}/favorite`)
  },

  /**
   * 取消收藏法条
   */
  async unfavoriteArticle(articleId: number) {
    return request.delete<boolean>(`/api/legal/articles/${articleId}/favorite`)
  },

  /**
   * 获取用户收藏的法条
   */
  async getFavoriteArticles(params: { page?: number; size?: number } = {}) {
    const queryParams = new URLSearchParams()
    if (params.page !== undefined) queryParams.append('page', String(params.page))
    if (params.size !== undefined) queryParams.append('size', String(params.size))
    
    return request.get<{
      content: LegalArticle[]
      totalElements: number
      totalPages: number
    }>(`/api/legal/articles/favorites?${queryParams.toString()}`)
  },

  /**
   * 增加法条查看次数
   */
  async incrementViewCount(articleId: number) {
    return request.post<boolean>(`/api/legal/articles/${articleId}/view`)
  },

  /**
   * 获取相关法条
   */
  async getRelatedArticles(articleId: number, limit: number = 5) {
    return request.get<LegalArticle[]>(`/api/legal/articles/${articleId}/related?limit=${limit}`)
  }
}