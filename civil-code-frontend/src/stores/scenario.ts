import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { 
  Scenario, 
  ScenarioCategory,
  ScenarioSession,
  ScenarioChoice,
  ChoiceRequest,
  ChoiceResponse
} from '@/types/scenario'
import { ScenarioApi } from '@/api/scenario'

/**
 * 场景状态管理 - 如智慧的法官引导每个法律学习场景
 */
export const useScenarioStore = defineStore('scenario', () => {
  // 状态
  const scenarios = ref<Scenario[]>([])
  const categories = ref<ScenarioCategory[]>([])
  const currentScenario = ref<Scenario | null>(null)
  const currentSession = ref<ScenarioSession | null>(null)
  const sessionHistory = ref<ScenarioSession[]>([])
  const availableChoices = ref<ScenarioChoice[]>([])
  const isLoading = ref(false)
  const error = ref<string | null>(null)

  // 分页状态
  const currentPage = ref(1)
  const pageSize = ref(12)
  const totalPages = ref(0)
  const totalCount = ref(0)

  // 筛选状态
  const selectedCategory = ref<string>('')
  const searchKeyword = ref<string>('')
  const sortBy = ref<string>('updateTime')
  const sortOrder = ref<'asc' | 'desc'>('desc')

  // 计算属性
  const isInSession = computed(() => !!currentSession.value)
  const sessionProgress = computed(() => {
    if (!currentSession.value) return 0
    return currentSession.value.completionRate || 0
  })
  const canContinueSession = computed(() => {
    return currentSession.value?.status === 'IN_PROGRESS' || 
           currentSession.value?.status === 'PAUSED'
  })

  // 操作方法
  const loadScenarios = async (params?: {
    page?: number
    size?: number
    category?: string
    keyword?: string
    sort?: string
    order?: 'asc' | 'desc'
  }) => {
    try {
      isLoading.value = true
      error.value = null
      
      const requestParams = {
        page: params?.page || currentPage.value,
        size: params?.size || pageSize.value,
        category: params?.category || selectedCategory.value,
        keyword: params?.keyword || searchKeyword.value,
        sort: params?.sort || sortBy.value,
        order: params?.order || sortOrder.value
      }
      
      const response = await ScenarioApi.getScenarios(requestParams)
      
      scenarios.value = response.content
      currentPage.value = response.page
      totalPages.value = response.totalPages
      totalCount.value = response.total
      
      return response
    } catch (err: any) {
      error.value = err.message || '加载场景失败'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  const loadCategories = async () => {
    try {
      const response = await ScenarioApi.getCategories()
      categories.value = response
      return response
    } catch (err: any) {
      console.error('加载场景分类失败', err)
      return []
    }
  }

  const getScenarioById = async (id: number) => {
    try {
      isLoading.value = true
      const scenario = await ScenarioApi.getScenarioById(id)
      currentScenario.value = scenario
      return scenario
    } catch (err: any) {
      error.value = err.message || '获取场景详情失败'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  const startScenario = async (scenarioId: number) => {
    try {
      isLoading.value = true
      error.value = null
      
      const session = await ScenarioApi.startScenario(scenarioId)
      currentSession.value = session
      
      // 获取可用选择项
      await loadAvailableChoices(session.sessionUuid)
      
      return session
    } catch (err: any) {
      error.value = err.message || '启动场景失败'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  const makeChoice = async (choice: ChoiceRequest) => {
    try {
      if (!currentSession.value) {
        throw new Error('当前没有活跃的场景会话')
      }
      
      isLoading.value = true
      const response = await ScenarioApi.makeChoice(
        currentSession.value.sessionUuid, 
        choice
      )
      
      // 更新会话状态
      await getSessionState(currentSession.value.sessionUuid)
      
      // 更新可用选择项
      await loadAvailableChoices(currentSession.value.sessionUuid)
      
      return response
    } catch (err: any) {
      error.value = err.message || '处理选择失败'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  const getSessionState = async (sessionUuid: string) => {
    try {
      const state = await ScenarioApi.getSessionState(sessionUuid)
      
      // 更新当前会话状态
      if (currentSession.value?.sessionUuid === sessionUuid) {
        currentSession.value = { ...currentSession.value, ...state }
      }
      
      return state
    } catch (err: any) {
      console.error('获取会话状态失败', err)
      throw err
    }
  }

  const loadAvailableChoices = async (sessionUuid: string) => {
    try {
      const choices = await ScenarioApi.getAvailableChoices(sessionUuid)
      availableChoices.value = choices
      return choices
    } catch (err: any) {
      console.error('加载可用选择失败', err)
      availableChoices.value = []
      return []
    }
  }

  const pauseSession = async () => {
    try {
      if (!currentSession.value) return
      
      await ScenarioApi.pauseSession(currentSession.value.sessionUuid)
      currentSession.value.status = 'PAUSED'
    } catch (err: any) {
      error.value = err.message || '暂停会话失败'
      throw err
    }
  }

  const resumeSession = async () => {
    try {
      if (!currentSession.value) return
      
      await ScenarioApi.resumeSession(currentSession.value.sessionUuid)
      currentSession.value.status = 'IN_PROGRESS'
    } catch (err: any) {
      error.value = err.message || '恢复会话失败'
      throw err
    }
  }

  const endSession = async () => {
    try {
      if (!currentSession.value) return
      
      const result = await ScenarioApi.endSession(currentSession.value.sessionUuid)
      
      // 保存到历史记录
      if (currentSession.value) {
        sessionHistory.value.unshift(currentSession.value)
      }
      
      // 清空当前状态
      currentSession.value = null
      availableChoices.value = []
      currentScenario.value = null
      
      return result
    } catch (err: any) {
      error.value = err.message || '结束会话失败'
      throw err
    }
  }

  const getSessionHistory = async () => {
    try {
      const history = await ScenarioApi.getSessionHistory()
      sessionHistory.value = history
      return history
    } catch (err: any) {
      console.error('获取会话历史失败', err)
      return []
    }
  }

  const getHint = async (hintType: string) => {
    try {
      if (!currentSession.value) return ''
      
      const hint = await ScenarioApi.getHint(
        currentSession.value.sessionUuid, 
        hintType
      )
      return hint
    } catch (err: any) {
      console.error('获取提示失败', err)
      return '暂无提示信息'
    }
  }

  // 筛选和搜索
  const setCategory = (category: string) => {
    selectedCategory.value = category
    currentPage.value = 1
  }

  const setKeyword = (keyword: string) => {
    searchKeyword.value = keyword
    currentPage.value = 1
  }

  const setSorting = (field: string, order: 'asc' | 'desc' = 'desc') => {
    sortBy.value = field
    sortOrder.value = order
    currentPage.value = 1
  }

  const clearFilters = () => {
    selectedCategory.value = ''
    searchKeyword.value = ''
    currentPage.value = 1
  }

  const goToPage = (page: number) => {
    if (page >= 1 && page <= totalPages.value) {
      currentPage.value = page
    }
  }

  return {
    // 状态
    scenarios,
    categories,
    currentScenario,
    currentSession,
    sessionHistory,
    availableChoices,
    isLoading,
    error,
    
    // 分页状态
    currentPage,
    pageSize,
    totalPages,
    totalCount,
    
    // 筛选状态
    selectedCategory,
    searchKeyword,
    sortBy,
    sortOrder,
    
    // 计算属性
    isInSession,
    sessionProgress,
    canContinueSession,
    
    // 操作方法
    loadScenarios,
    loadCategories,
    getScenarioById,
    startScenario,
    makeChoice,
    getSessionState,
    loadAvailableChoices,
    pauseSession,
    resumeSession,
    endSession,
    getSessionHistory,
    getHint,
    
    // 筛选和搜索
    setCategory,
    setKeyword,
    setSorting,
    clearFilters,
    goToPage
  }
})