import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { 
  LegalCase, 
  CaseCategory,
  CaseAnalysis,
  JudgmentDocument,
  JudgmentAnalysis
} from '@/types/case'
import { CaseApi } from '@/api/case'

/**
 * 案例状态管理 - 如智慧的学者深度解析每一个法律案例
 */
export const useCaseStore = defineStore('case', () => {
  // 状态
  const cases = ref<LegalCase[]>([])
  const categories = ref<CaseCategory[]>([])
  const currentCase = ref<LegalCase | null>(null)
  const currentAnalysis = ref<CaseAnalysis | null>(null)
  const recommendedCases = ref<LegalCase[]>([])
  const judgmentDocuments = ref<JudgmentDocument[]>([])
  const isLoading = ref(false)
  const error = ref<string | null>(null)
  const uploadProgress = ref(0)

  // 分页状态
  const currentPage = ref(1)
  const pageSize = ref(10)
  const totalPages = ref(0)
  const totalCount = ref(0)

  // 筛选状态
  const selectedCategory = ref<string>('')
  const selectedCaseType = ref<string>('')
  const searchKeyword = ref<string>('')
  const sortBy = ref<string>('createTime')
  const sortOrder = ref<'asc' | 'desc'>('desc')
  const dateRange = ref<[string, string] | null>(null)

  // 计算属性
  const hasCurrentCase = computed(() => !!currentCase.value)
  const hasAnalysis = computed(() => !!currentAnalysis.value)
  const isAnalyzing = computed(() => currentAnalysis.value?.status === 'ANALYZING')
  
  const filteredCases = computed(() => {
    let filtered = [...cases.value]
    
    if (selectedCategory.value) {
      filtered = filtered.filter(c => c.category === selectedCategory.value)
    }
    
    if (selectedCaseType.value) {
      filtered = filtered.filter(c => c.caseType === selectedCaseType.value)
    }
    
    if (searchKeyword.value) {
      const keyword = searchKeyword.value.toLowerCase()
      filtered = filtered.filter(c => 
        c.title?.toLowerCase().includes(keyword) ||
        c.caseNumber?.toLowerCase().includes(keyword) ||
        c.summary?.toLowerCase().includes(keyword)
      )
    }
    
    return filtered
  })

  // 操作方法
  const loadCases = async (params?: {
    page?: number
    size?: number
    category?: string
    caseType?: string
    keyword?: string
    sort?: string
    order?: 'asc' | 'desc'
    startDate?: string
    endDate?: string
  }) => {
    try {
      isLoading.value = true
      error.value = null
      
      const requestParams = {
        page: params?.page || currentPage.value,
        size: params?.size || pageSize.value,
        category: params?.category || selectedCategory.value,
        caseType: params?.caseType || selectedCaseType.value,
        keyword: params?.keyword || searchKeyword.value,
        sort: params?.sort || sortBy.value,
        order: params?.order || sortOrder.value,
        startDate: params?.startDate || dateRange.value?.[0],
        endDate: params?.endDate || dateRange.value?.[1]
      }
      
      const response = await CaseApi.getCases(requestParams)
      
      cases.value = response.content
      currentPage.value = response.page
      totalPages.value = response.totalPages
      totalCount.value = response.total
      
      return response
    } catch (err: any) {
      error.value = err.message || '加载案例失败'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  const loadCategories = async () => {
    try {
      const response = await CaseApi.getCategories()
      categories.value = response
      return response
    } catch (err: any) {
      console.error('加载案例分类失败', err)
      return []
    }
  }

  const getCaseById = async (id: number) => {
    try {
      isLoading.value = true
      const caseData = await CaseApi.getCaseById(id)
      currentCase.value = caseData
      
      // 同时加载案例分析
      await getLatestAnalysis(id)
      
      // 加载推荐案例
      await loadRecommendedCases(id)
      
      return caseData
    } catch (err: any) {
      error.value = err.message || '获取案例详情失败'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  const getLatestAnalysis = async (caseId: number) => {
    try {
      const analysis = await CaseApi.getLatestAnalysis(caseId)
      currentAnalysis.value = analysis
      return analysis
    } catch (err: any) {
      console.warn('获取案例分析失败', err)
      currentAnalysis.value = null
      return null
    }
  }

  const analyzeCase = async (caseId: number) => {
    try {
      isLoading.value = true
      const analysis = await CaseApi.analyzeCase(caseId)
      currentAnalysis.value = analysis
      return analysis
    } catch (err: any) {
      error.value = err.message || '分析案例失败'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  const loadRecommendedCases = async (caseId: number) => {
    try {
      const recommended = await CaseApi.getRecommendedCases(caseId)
      recommendedCases.value = recommended
      return recommended
    } catch (err: any) {
      console.warn('加载推荐案例失败', err)
      recommendedCases.value = []
      return []
    }
  }

  const uploadJudgmentDocument = async (file: File, title?: string) => {
    try {
      uploadProgress.value = 0
      isLoading.value = true
      
      const document = await CaseApi.uploadJudgmentDocument(
        file, 
        title,
        (progress) => {
          uploadProgress.value = progress
        }
      )
      
      // 添加到文书列表
      judgmentDocuments.value.unshift(document)
      
      return document
    } catch (err: any) {
      error.value = err.message || '上传文书失败'
      throw err
    } finally {
      isLoading.value = false
      uploadProgress.value = 0
    }
  }

  const analyzeJudgmentDocument = async (documentId: number) => {
    try {
      isLoading.value = true
      const analysis = await CaseApi.analyzeJudgmentDocument(documentId)
      
      // 更新文书状态
      const docIndex = judgmentDocuments.value.findIndex(d => d.id === documentId)
      if (docIndex !== -1) {
        judgmentDocuments.value[docIndex].status = 'PARSED'
        judgmentDocuments.value[docIndex].analysis = analysis
      }
      
      return analysis
    } catch (err: any) {
      error.value = err.message || '分析文书失败'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  const getJudgmentDocuments = async () => {
    try {
      const documents = await CaseApi.getJudgmentDocuments()
      judgmentDocuments.value = documents
      return documents
    } catch (err: any) {
      console.error('获取裁判文书失败', err)
      return []
    }
  }

  const searchSimilarCases = async (caseId: number) => {
    try {
      isLoading.value = true
      const similarCases = await CaseApi.searchSimilarCases(caseId)
      return similarCases
    } catch (err: any) {
      error.value = err.message || '搜索相似案例失败'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  const addToFavorites = async (caseId: number) => {
    try {
      await CaseApi.addToFavorites(caseId)
      
      // 更新案例状态
      if (currentCase.value?.id === caseId) {
        currentCase.value.isFavorited = true
      }
      
      const caseIndex = cases.value.findIndex(c => c.id === caseId)
      if (caseIndex !== -1) {
        cases.value[caseIndex].isFavorited = true
      }
    } catch (err: any) {
      error.value = err.message || '收藏失败'
      throw err
    }
  }

  const removeFromFavorites = async (caseId: number) => {
    try {
      await CaseApi.removeFromFavorites(caseId)
      
      // 更新案例状态
      if (currentCase.value?.id === caseId) {
        currentCase.value.isFavorited = false
      }
      
      const caseIndex = cases.value.findIndex(c => c.id === caseId)
      if (caseIndex !== -1) {
        cases.value[caseIndex].isFavorited = false
      }
    } catch (err: any) {
      error.value = err.message || '取消收藏失败'
      throw err
    }
  }

  // 筛选和搜索
  const setCategory = (category: string) => {
    selectedCategory.value = category
    currentPage.value = 1
  }

  const setCaseType = (caseType: string) => {
    selectedCaseType.value = caseType
    currentPage.value = 1
  }

  const setKeyword = (keyword: string) => {
    searchKeyword.value = keyword
    currentPage.value = 1
  }

  const setDateRange = (range: [string, string] | null) => {
    dateRange.value = range
    currentPage.value = 1
  }

  const setSorting = (field: string, order: 'asc' | 'desc' = 'desc') => {
    sortBy.value = field
    sortOrder.value = order
    currentPage.value = 1
  }

  const clearFilters = () => {
    selectedCategory.value = ''
    selectedCaseType.value = ''
    searchKeyword.value = ''
    dateRange.value = null
    currentPage.value = 1
  }

  const goToPage = (page: number) => {
    if (page >= 1 && page <= totalPages.value) {
      currentPage.value = page
    }
  }

  // 清空当前状态
  const clearCurrentCase = () => {
    currentCase.value = null
    currentAnalysis.value = null
    recommendedCases.value = []
  }

  return {
    // 状态
    cases,
    categories,
    currentCase,
    currentAnalysis,
    recommendedCases,
    judgmentDocuments,
    isLoading,
    error,
    uploadProgress,
    
    // 分页状态
    currentPage,
    pageSize,
    totalPages,
    totalCount,
    
    // 筛选状态
    selectedCategory,
    selectedCaseType,
    searchKeyword,
    sortBy,
    sortOrder,
    dateRange,
    
    // 计算属性
    hasCurrentCase,
    hasAnalysis,
    isAnalyzing,
    filteredCases,
    
    // 操作方法
    loadCases,
    loadCategories,
    getCaseById,
    getLatestAnalysis,
    analyzeCase,
    loadRecommendedCases,
    uploadJudgmentDocument,
    analyzeJudgmentDocument,
    getJudgmentDocuments,
    searchSimilarCases,
    addToFavorites,
    removeFromFavorites,
    
    // 筛选和搜索
    setCategory,
    setCaseType,
    setKeyword,
    setDateRange,
    setSorting,
    clearFilters,
    goToPage,
    clearCurrentCase
  }
})