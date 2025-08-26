/**
 * 法律服务API - 程序正义的数字化实现
 * 如法律程序的执行者，确保每一个诉讼环节都符合规范
 */

import { request, ApiResponse, PageResponse } from './index'

// 法律服务相关类型定义
export interface LitigationProcessDto {
  id: number
  userId: number
  caseTitle: string
  caseType: string
  currentStage: string
  simulationMode: string
  processStatus: string
  stageProgress: Record<string, any>
  stageHistory: any[]
  litigationFee: number
  estimatedDuration: number
  startTime: string
  endTime?: string
  createdAt: string
  updatedAt: string
}

export interface LegalDocumentDto {
  id: number
  litigationId: number
  documentType: string
  title: string
  content: string
  templateId?: number
  documentData: Record<string, any>
  status: string
  createdBy: number
  reviewedBy?: number
  createdAt: string
  reviewedAt?: string
}

export interface StageGuidanceDto {
  stage: string
  title: string
  description: string
  requirements: string[]
  documents: string[]
  timeLimit: number
  tips: string[]
  relatedArticles: string[]
}

export interface DocumentTemplate {
  id: number
  name: string
  category: string
  description: string
  template: string
  variables: Record<string, any>
  isActive: boolean
}

export interface FeeCalculationDto {
  totalFee: number
  feeDetails: Record<string, number>
  calculation: string
}

/**
 * 法律服务API类
 * 如法律程序的执行者，确保每一个诉讼环节都符合规范
 */
export class LegalApi {
  
  /**
   * 创建诉讼案件
   * 如启动一个新的法庭模拟程序
   */
  static createLitigation(litigationData: {
    userId: number
    caseTitle: string
    caseType: string
    simulationMode: string
    description?: string
  }): Promise<ApiResponse<LitigationProcessDto>> {
    return request.post('/legal/litigation-simulation/create', litigationData)
  }
  
  /**
   * 获取用户诉讼历史
   * 如查看用户的法庭体验记录
   */
  static getUserLitigationHistory(userId: number, params?: {
    page?: number
    size?: number
    status?: string
  }): Promise<ApiResponse<PageResponse<LitigationProcessDto>>> {
    return request.get(`/legal/litigation-simulation/user/${userId}/history`, params)
  }
  
  /**
   * 获取诉讼详情
   * 如查看特定案件的详细信息
   */
  static getLitigationDetail(litigationId: number): Promise<ApiResponse<LitigationProcessDto>> {
    return request.get(`/legal/litigation-simulation/${litigationId}`)
  }
  
  /**
   * 推进诉讼阶段
   * 如进入下一个法庭程序阶段
   */
  static advanceStage(litigationId: number, data: {
    nextStage: string
    stageData: Record<string, any>
  }): Promise<ApiResponse<LitigationProcessDto>> {
    return request.post(`/legal/litigation-simulation/${litigationId}/advance`, data)
  }
  
  /**
   * 获取阶段指导
   * 如获取当前阶段的操作指南
   */
  static getStageGuidance(litigationId: number): Promise<ApiResponse<StageGuidanceDto>> {
    return request.get(`/legal/litigation-simulation/${litigationId}/guidance`)
  }
  
  /**
   * 生成法律文书
   * 如根据模板生成标准法律文书
   */
  static generateDocument(litigationId: number, data: {
    documentType: string
    documentParams: Record<string, any>
  }): Promise<ApiResponse<LegalDocumentDto>> {
    return request.post(`/legal/litigation-simulation/${litigationId}/generate-document`, data)
  }
  
  /**
   * 获取文书列表
   * 如查看案件相关的所有文书
   */
  static getDocuments(litigationId: number): Promise<ApiResponse<LegalDocumentDto[]>> {
    return request.get(`/legal/litigation-simulation/${litigationId}/documents`)
  }
  
  /**
   * 计算诉讼费用
   * 如计算案件的各项法庭费用
   */
  static calculateFees(litigationId: number): Promise<ApiResponse<FeeCalculationDto>> {
    return request.get(`/legal/litigation-simulation/${litigationId}/calculate-fees`)
  }
  
  /**
   * 模拟庭审
   * 如进入虚拟法庭进行庭审体验
   */
  static simulateTrial(litigationId: number, trialData: {
    participants: any[]
    evidence: any[]
    arguments: any[]
  }): Promise<ApiResponse<{
    trialRecord: any
    judgment: any
    nextSteps: string[]
  }>> {
    return request.post(`/legal/litigation-simulation/${litigationId}/simulate-hearing`, trialData)
  }
  
  /**
   * 生成判决书
   * 如基于庭审过程生成判决文书
   */
  static generateJudgment(litigationId: number, judgmentData: {
    facts: string
    reasoning: string
    conclusion: string
  }): Promise<ApiResponse<LegalDocumentDto>> {
    return request.post(`/legal/litigation-simulation/${litigationId}/generate-judgment`, judgmentData)
  }
  
  /**
   * 执行判决
   * 如模拟判决执行过程
   */
  static executeJudgment(litigationId: number, executionData: {
    executionMethod: string
    executionPlan: Record<string, any>
  }): Promise<ApiResponse<LitigationProcessDto>> {
    return request.post(`/legal/litigation-simulation/${litigationId}/execute-judgment`, executionData)
  }
  
  /**
   * 暂停诉讼
   * 如中止诉讼程序
   */
  static pauseLitigation(litigationId: number, reason: string): Promise<ApiResponse<LitigationProcessDto>> {
    return request.post(`/legal/litigation-simulation/${litigationId}/suspend`, { reason })
  }
  
  /**
   * 恢复诉讼
   * 如重新启动中止的诉讼程序
   */
  static resumeLitigation(litigationId: number): Promise<ApiResponse<LitigationProcessDto>> {
    return request.post(`/legal/litigation-simulation/${litigationId}/resume`)
  }
  
  /**
   * 结束诉讼
   * 如正式结束整个诉讼流程
   */
  static terminateLitigation(litigationId: number, reason: string): Promise<ApiResponse<LitigationProcessDto>> {
    return request.post(`/legal/litigation-simulation/${litigationId}/terminate`, { reason })
  }
  
  /**
   * 获取文书模板
   * 如获取各类法律文书的标准模板
   */
  static getDocumentTemplates(category?: string): Promise<ApiResponse<DocumentTemplate[]>> {
    return request.get('/legal/litigation-simulation/document-template', { category })
  }
  
  /**
   * 获取诉讼统计
   * 如查看诉讼模拟的整体数据
   */
  static getLitigationStatistics(): Promise<ApiResponse<Record<string, any>>> {
    return request.get('/legal/litigation-simulation/statistics')
  }
}