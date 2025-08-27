/**
 * 案例服务API - 智慧法库的数字化管理
 * 如法学研究者的得力助手，精准分析每一个案例的法理价值
 */

import { request, ApiResponse, PageResponse } from './index'

// 案例相关类型定义
export interface LegalCaseDto {
  id: number
  caseNumber: string
  title: string
  caseType: string
  caseNature: string
  disputeAmount: number
  caseSummary: string
  caseAnalysis: string
  legalBasis: string
  judgmentResult: string
  keyPoints: string[]
  relatedArticles: string[]
  parties: PartyDto[]
  caseStatus: string
  createdAt: string
  updatedAt: string
}

export interface PartyDto {
  id: number
  name: string
  type: string
  role: string
  description: string
}

export interface CaseAnalysisDto {
  id: number
  caseId: number
  keyFactors: string
  legalAnalysis: string
  judgmentReasoning: string
  relatedLegalProvisions: string
  caseTags: string
  analysisScore: number
  analysisVersion: string
  analysisTime: string
  isLatest: boolean
}

export interface JudgmentDocumentDto {
  id: number
  caseId: number
  title: string
  documentType: string
  fileType: string
  fileSize: number
  fullText: string
  structuredData: Record<string, any>
  status: string
  parseConfidence: number
  parseTime: string
  createdAt: string
}

export interface JudgmentAnalysisDto {
  documentId: number
  analysisTime: string
  caseBasicInfo: CaseBasicInfo
  partiesAnalysis: PartyAnalysis[]
  disputePoints: DisputePoint[]
  judgeOpinions: JudgeOpinion[]
  legalReferences: LegalArticleReference[]
  judgmentLogic: JudgmentLogic
  extractedKeywords: string[]
  emotionalAnalysis: EmotionalAnalysis
  similarCases: SimilarCaseRecommendation[]
  qualityAssessment: QualityAssessment
}

export interface CaseBasicInfo {
  caseNumber: string
  title: string
  courtName: string
  caseType: string
  trialProcedure: string
  judgmentDate: string
  caseCategory: string
}

export interface PartyAnalysis {
  name: string
  role: string
  type: string
  description: string
  claims: string[]
  legalStatus: string
}

export interface DisputePoint {
  title: string
  description: string
  category: string
  relatedArticles: string[]
  resolution: string
  importance: number
}

export interface JudgeOpinion {
  topic: string
  content: string
  reasoning: string
  legalBasis: string[]
  conclusion: string
  confidence: number
}

export interface LegalArticleReference {
  articleNumber: string
  articleContent: string
  citationContext: string
  applicationType: string
  interpretation: string
  citationCount: number
}

export interface JudgmentLogic {
  majorPremise: string
  minorPremise: string
  conclusion: string
  reasoningSteps: string[]
  logicType: string
  logicStrength: number
}

export interface EmotionalAnalysis {
  overallTone: string
  objectivity: number
  severity: number
  empathy: number
  emotionScores: Record<string, number>
  emotionalKeywords: string[]
}

export interface SimilarCaseRecommendation {
  caseId: number
  caseTitle: string
  similarity: number
  similarityReason: string
  commonPoints: string[]
  differences: string[]
}

export interface QualityAssessment {
  overallScore: number
  completeness: number
  accuracy: number
  consistency: number
  readability: number
  issues: string[]
  suggestions: string[]
}

export interface CaseStatistics {
  totalCases: number
  casesByType: Record<string, number>
  casesByStatus: Record<string, number>
  averageAnalysisScore: number
  recentAnalyses: number
  popularKeywords: string[]
}

/**
 * 案例API服务类
 * 如法律图书馆的智能管理员，处理所有案例相关的操作
 */
export class CaseApi {
  
  /**
   * 获取案例列表
   * 如浏览法律案例库
   */
  static getCases(params?: {
    page?: number
    size?: number
    caseType?: string
    status?: string
    keyword?: string
    sortBy?: string
    sortDirection?: string
  }): Promise<ApiResponse<PageResponse<LegalCaseDto>>> {
    return request.get('/case/cases', params)
  }
  
  /**
   * 获取案例详情
   * 如深入研究某个具体案例
   */
  static getCaseDetail(caseId: number): Promise<ApiResponse<LegalCaseDto>> {
    return request.get(`/case/cases/${caseId}`)
  }
  
  /**
   * 获取案例分类统计
   * 如查看案例库的分类分布
   */
  static getCategories(): Promise<ApiResponse<any[]>> {
    return request.get('/case/cases/categories')
  }
  
  /**
   * 创建新案例
   * 如录入新的法律案例
   */
  static createCase(caseData: Partial<LegalCaseDto>): Promise<ApiResponse<LegalCaseDto>> {
    return request.post('/cases', caseData)
  }
  
  /**
   * 更新案例
   * 如修订案例信息
   */
  static updateCase(caseId: number, caseData: Partial<LegalCaseDto>): Promise<ApiResponse<LegalCaseDto>> {
    return request.put(`/cases/${caseId}`, caseData)
  }
  
  /**
   * 删除案例
   * 如移除过期或错误的案例
   */
  static deleteCase(caseId: number): Promise<ApiResponse<void>> {
    return request.delete(`/cases/${caseId}`)
  }
  
  /**
   * 分析案例
   * 如启动AI智能分析引擎
   */
  static analyzeCase(caseId: number): Promise<ApiResponse<CaseAnalysisDto>> {
    return request.post(`/case-analysis/${caseId}/analyze`)
  }
  
  /**
   * 获取最新分析结果
   * 如查看案例的最新分析报告
   */
  static getLatestAnalysis(caseId: number): Promise<ApiResponse<CaseAnalysisDto>> {
    return request.get(`/case-analysis/${caseId}/latest`)
  }
  
  /**
   * 获取分析历史
   * 如查看案例的分析变迁历史
   */
  static getAnalysisHistory(caseId: number): Promise<ApiResponse<CaseAnalysisDto[]>> {
    return request.get(`/case-analysis/${caseId}/history`)
  }
  
  /**
   * 比较分析结果
   * 如对比不同版本的分析报告
   */
  static compareAnalysis(analysisId1: number, analysisId2: number): Promise<ApiResponse<Record<string, any>>> {
    return request.get(`/case-analysis/compare/${analysisId1}/${analysisId2}`)
  }
  
  /**
   * 搜索案例
   * 如在海量案例中精准查找
   */
  static searchCases(params: {
    keyword?: string
    caseType?: string
    dateRange?: string[]
    court?: string
    parties?: string
    page?: number
    size?: number
  }): Promise<ApiResponse<PageResponse<LegalCaseDto>>> {
    return request.get('/cases/search', params)
  }
  
  /**
   * 获取相似案例
   * 如查找类似的法律案例
   */
  static getSimilarCases(caseId: number, limit: number = 10): Promise<ApiResponse<LegalCaseDto[]>> {
    return request.get(`/cases/${caseId}/similar`, { limit })
  }
  
  /**
   * 获取案例统计
   * 如查看案例库的整体统计信息
   */
  static getCaseStatistics(): Promise<ApiResponse<CaseStatistics>> {
    return request.get('/cases/statistics')
  }
  
  /**
   * 收藏案例
   * 如将重要案例加入个人收藏
   */
  static favoriteCase(caseId: number): Promise<ApiResponse<void>> {
    return request.post(`/cases/${caseId}/favorite`)
  }
  
  /**
   * 取消收藏
   * 如移除收藏的案例
   */
  static unfavoriteCase(caseId: number): Promise<ApiResponse<void>> {
    return request.delete(`/cases/${caseId}/favorite`)
  }
  
  /**
   * 评价案例
   * 如对案例质量给出专业评价
   */
  static rateCase(caseId: number, rating: number, comment?: string): Promise<ApiResponse<void>> {
    return request.post(`/cases/${caseId}/rate`, { rating, comment })
  }
}

/**
 * 裁判文书分析API服务类
 * 如文书解读专家，深度分析每一份法律文书
 */
export class JudgmentAnalysisApi {
  
  /**
   * 上传并解析裁判文书
   * 如将纸质文书转化为数字智慧
   */
  static uploadAndParseDocument(file: File, caseId?: number): Promise<ApiResponse<JudgmentDocumentDto>> {
    const formData = new FormData()
    formData.append('file', file)
    if (caseId) {
      formData.append('caseId', caseId.toString())
    }
    return request.post('/case/judgment-analysis/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
  
  /**
   * 分析文书内容
   * 如启动AI文书分析引擎
   */
  static analyzeDocument(documentId: number): Promise<ApiResponse<JudgmentAnalysisDto>> {
    return request.post(`/judgment-analysis/analyze/${documentId}`)
  }
  
  /**
   * 获取分析结果
   * 如查看文书的智能分析报告
   */
  static getAnalysisResult(documentId: number): Promise<ApiResponse<JudgmentAnalysisDto>> {
    return request.get(`/judgment-analysis/result/${documentId}`)
  }
  
  /**
   * 重新分析文书
   * 如基于新算法重新解读文书
   */
  static reanalyzeDocument(documentId: number): Promise<ApiResponse<JudgmentAnalysisDto>> {
    return request.post(`/judgment-analysis/reanalyze/${documentId}`)
  }
  
  /**
   * 批量分析文书
   * 如大规模处理多份文书
   */
  static batchAnalyzeDocuments(documentIds: number[]): Promise<ApiResponse<Record<number, JudgmentAnalysisDto>>> {
    return request.post('/judgment-analysis/batch-analyze', { documentIds })
  }
  
  /**
   * 获取文书列表
   * 如浏览已上传的文书库
   */
  static getDocuments(params?: {
    page?: number
    size?: number
    status?: string
    caseId?: number
  }): Promise<ApiResponse<PageResponse<JudgmentDocumentDto>>> {
    return request.get('/judgment-analysis/documents', params)
  }
  
  /**
   * 高亮显示法条引用
   * 如可视化展示文书中的法律依据
   */
  static highlightLegalReferences(documentId: number): Promise<ApiResponse<string>> {
    return request.get(`/judgment-analysis/${documentId}/highlight`)
  }
  
  /**
   * 生成文书摘要
   * 如提取文书的核心要点
   */
  static generateSummary(documentId: number, maxLength: number = 500): Promise<ApiResponse<string>> {
    return request.get(`/judgment-analysis/${documentId}/summary`, { maxLength })
  }
  
  /**
   * 获取分析统计
   * 如查看文书分析的整体数据
   */
  static getAnalysisStatistics(): Promise<ApiResponse<Record<string, any>>> {
    return request.get('/judgment-analysis/statistics')
  }
  
  /**
   * 验证文书格式
   * 如检查文书是否符合解析要求
   */
  static validateDocumentFormat(file: File): Promise<ApiResponse<boolean>> {
    const formData = new FormData()
    formData.append('file', file)
    return request.post('/judgment-analysis/validate', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
}

export default CaseApi