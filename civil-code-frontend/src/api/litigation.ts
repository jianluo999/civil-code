import { request } from './index'

export interface LitigationProcess {
  id: number
  caseNumber: string
  caseTitle: string
  caseType: string
  simulationMode: string
  userId: number
  currentStage: string
  processStatus: string
  trialProcedure: string
  courtName: string
  completionRate: number
  litigationFee?: number
  judgmentResult?: string
  executionStatus?: any
  learningScore?: number
  processSteps: any[]
  partiesInfo: any[]
  startTime: string
  endTime?: string
  createdAt: string
  updatedAt: string
}

export interface LegalDocument {
  id: number
  litigationId: number
  documentType: string
  title: string
  content: string
  documentParams: any
  status: string
  creatorRole: string
  reviewComments?: string
  reviewTime?: string
  createdAt: string
  updatedAt: string
}

export const LitigationApi = {
  /**
   * 创建诉讼模拟
   */
  async createLitigation(params: {
    userId: number
    caseTitle: string
    caseType: string
    simulationMode?: string
  }) {
    const queryParams = new URLSearchParams()
    queryParams.append('userId', String(params.userId))
    queryParams.append('caseTitle', params.caseTitle)
    queryParams.append('caseType', params.caseType)
    if (params.simulationMode) {
      queryParams.append('simulationMode', params.simulationMode)
    }
    
    return request.post<LitigationProcess>(`/api/litigation-simulation/create?${queryParams.toString()}`)
  },

  /**
   * 推进诉讼阶段
   */
  async advanceStage(litigationId: number, nextStage: string, stageData?: any) {
    const queryParams = new URLSearchParams()
    queryParams.append('nextStage', nextStage)
    
    return request.post<LitigationProcess>(
      `/api/litigation-simulation/${litigationId}/advance?${queryParams.toString()}`,
      stageData || {}
    )
  },

  /**
   * 获取阶段指南
   */
  async getStageGuidance(litigationId: number) {
    return request.get<{
      stage: string
      stageDescription: string
      instructions: string[]
      requiredDocuments: string[]
      nextSteps: string[]
      timeLimit: string
      tips: string[]
    }>(`/api/litigation-simulation/${litigationId}/guidance`)
  },

  /**
   * 提交阶段任务
   */
  async submitTask(litigationId: number, taskType: string, taskData: any) {
    const queryParams = new URLSearchParams()
    queryParams.append('taskType', taskType)
    
    return request.post<{
      success: boolean
      message: string
      [key: string]: any
    }>(`/api/litigation-simulation/${litigationId}/submit-task?${queryParams.toString()}`, taskData)
  },

  /**
   * 生成法律文书
   */
  async generateDocument(litigationId: number, documentType: string, documentParams: any) {
    const queryParams = new URLSearchParams()
    queryParams.append('documentType', documentType)
    
    return request.post<LegalDocument>(
      `/api/litigation-simulation/${litigationId}/generate-document?${queryParams.toString()}`,
      documentParams
    )
  },

  /**
   * 审核法律文书
   */
  async reviewDocument(documentId: number, approved: boolean, comments?: string) {
    const queryParams = new URLSearchParams()
    queryParams.append('approved', String(approved))
    if (comments) {
      queryParams.append('comments', comments)
    }
    
    return request.post<boolean>(`/api/litigation-simulation/documents/${documentId}/review?${queryParams.toString()}`)
  },

  /**
   * 计算诉讼费用
   */
  async calculateFees(litigationId: number) {
    return request.get<{
      baseFee: number
      additionalFee: number
      totalFee: number
      feeBreakdown: any
    }>(`/api/litigation-simulation/${litigationId}/calculate-fees`)
  },

  /**
   * 模拟庭审
   */
  async simulateHearing(litigationId: number, hearingData: any) {
    return request.post<{
      courtSession: any
      evidencePresentation: any
      witnessTestimony: any
      debate: any
      finalStatement: any
    }>(`/api/litigation-simulation/${litigationId}/simulate-hearing`, hearingData)
  },

  /**
   * 生成判决
   */
  async generateJudgment(litigationId: number, judgmentData: any) {
    return request.post<{
      factAnalysis: string
      applicableLaws: string[]
      reasoning: string
      result: string
      judgmentDate: string
    }>(`/api/litigation-simulation/${litigationId}/generate-judgment`, judgmentData)
  },

  /**
   * 执行判决
   */
  async executeJudgment(litigationId: number, executionData: any) {
    return request.post<{
      executionPlan: any
      assetInvestigation: any
      enforcementActions: any
      executionStatus: string
      executionDate: string
    }>(`/api/litigation-simulation/${litigationId}/execute-judgment`, executionData)
  },

  /**
   * 获取诉讼详情
   */
  async getLitigationDetails(litigationId: number) {
    return request.get<LitigationProcess>(`/api/litigation-simulation/${litigationId}`)
  },

  /**
   * 获取用户诉讼历史
   */
  async getUserHistory(userId: number) {
    return request.get<LitigationProcess[]>(`/api/litigation-simulation/user/${userId}/history`)
  },

  /**
   * 评估用户表现
   */
  async evaluatePerformance(litigationId: number) {
    return request.get<{
      procedureScore: number
      documentScore: number
      timeScore: number
      overallScore: number
      feedback: string
      improvements: string[]
    }>(`/api/litigation-simulation/${litigationId}/evaluate`)
  },

  /**
   * 获取统计信息
   */
  async getStatistics() {
    return request.get<{
      totalProcesses: number
      completedProcesses: number
      activeProcesses: number
      completionRate: number
      caseTypeDistribution: Record<string, number>
    }>('/api/litigation-simulation/statistics')
  },

  /**
   * 重置诉讼流程
   */
  async resetProcess(litigationId: number, resetToStage?: string) {
    const queryParams = new URLSearchParams()
    if (resetToStage) {
      queryParams.append('resetToStage', resetToStage)
    }
    
    return request.post<boolean>(`/api/litigation-simulation/${litigationId}/reset?${queryParams.toString()}`)
  },

  /**
   * 暂停诉讼流程
   */
  async suspendProcess(litigationId: number, reason?: string) {
    const queryParams = new URLSearchParams()
    if (reason) {
      queryParams.append('reason', reason)
    }
    
    return request.post<boolean>(`/api/litigation-simulation/${litigationId}/suspend?${queryParams.toString()}`)
  },

  /**
   * 恢复诉讼流程
   */
  async resumeProcess(litigationId: number) {
    return request.post<boolean>(`/api/litigation-simulation/${litigationId}/resume`)
  },

  /**
   * 获取文书模板
   */
  async getDocumentTemplate(documentType: string, caseType: string) {
    const queryParams = new URLSearchParams()
    queryParams.append('documentType', documentType)
    queryParams.append('caseType', caseType)
    
    return request.get<string>(`/api/litigation-simulation/document-template?${queryParams.toString()}`)
  },

  /**
   * 验证流程步骤
   */
  async validateStep(litigationId: number, stepData: any) {
    return request.post<{
      valid: boolean
      errors: string[]
      warnings: string[]
      suggestions: string[]
    }>(`/api/litigation-simulation/${litigationId}/validate-step`, stepData)
  },

  /**
   * 获取相关法条
   */
  async getRelevantArticles(litigationId: number, currentStage?: string) {
    const queryParams = new URLSearchParams()
    if (currentStage) {
      queryParams.append('currentStage', currentStage)
    }
    
    return request.get<Array<{
      articleNumber: string
      content: string
      relevance: string
      application: string
    }>>(`/api/litigation-simulation/${litigationId}/legal-articles?${queryParams.toString()}`)
  }
}