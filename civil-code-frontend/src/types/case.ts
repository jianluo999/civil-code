/**
 * 案例相关类型定义 - 如法律文书般严谨精准
 */

// 法律案例
export interface LegalCase {
  id: number
  caseNumber: string
  title: string
  summary: string
  category: string
  categoryName?: string
  caseType: 'CIVIL' | 'CRIMINAL' | 'ADMINISTRATIVE' | 'OTHER'
  caseNature: string
  court: string
  courtLevel: 'BASIC' | 'INTERMEDIATE' | 'HIGH' | 'SUPREME'
  judge: string
  caseDate: string
  judgmentDate?: string
  status: 'PENDING' | 'JUDGED' | 'APPEALED' | 'FINAL' | 'EXECUTED'
  parties: CaseParty[]
  disputeAmount?: number
  tags: string[]
  difficulty: 'BEGINNER' | 'INTERMEDIATE' | 'ADVANCED' | 'EXPERT'
  viewCount: number
  favoriteCount: number
  rating: number
  ratingCount: number
  isFavorited?: boolean
  isPublic: boolean
  createTime: string
  updateTime: string
  attachments?: CaseAttachment[]
  relatedArticles?: string[]
  legalProvisions?: string[]
}

// 案例当事人
export interface CaseParty {
  id: number
  caseId: number
  name: string
  type: 'PLAINTIFF' | 'DEFENDANT' | 'THIRD_PARTY' | 'WITNESS' | 'EXPERT'
  partyType: 'INDIVIDUAL' | 'ORGANIZATION' | 'GOVERNMENT'
  description?: string
  claims?: string[]
  legalStatus: string
  contact?: string
}

// 案例附件
export interface CaseAttachment {
  id: number
  caseId: number
  fileName: string
  fileType: string
  fileSize: number
  filePath: string
  description?: string
  uploadTime: string
  uploader: string
}

// 案例分类
export interface CaseCategory {
  code: string
  name: string
  description?: string
  parentCode?: string
  icon?: string
  color?: string
  sortOrder: number
  caseCount: number
}

// 案例分析
export interface CaseAnalysis {
  id: number
  caseId: number
  analysisType: 'AUTO' | 'MANUAL' | 'HYBRID'
  status: 'PENDING' | 'ANALYZING' | 'COMPLETED' | 'FAILED'
  keyFactors: string
  legalAnalysis: string
  judgmentReasoning: string
  relatedLegalProvisions: string
  caseTags: string
  analysisScore: number
  analysisVersion: string
  analysisTime: string
  isLatest: boolean
  confidence: number
  reviewStatus: 'PENDING' | 'APPROVED' | 'REJECTED'
  reviewer?: string
  reviewTime?: string
  reviewComments?: string
}

// 裁判文书
export interface JudgmentDocument {
  id: number
  title: string
  caseNumber: string
  court: string
  documentType: 'JUDGMENT' | 'RULING' | 'DECISION' | 'ORDER' | 'MEDIATION'
  originalFileName: string
  fileSize: number
  uploadTime: string
  status: 'UPLOADED' | 'PARSING' | 'PARSED' | 'FAILED'
  parseTime?: string
  parseConfidence?: number
  fullText?: string
  structuredData?: Record<string, any>
  analysis?: JudgmentAnalysis
  uploadedBy: string
  isPublic: boolean
  tags: string[]
}

// 裁判文书分析
export interface JudgmentAnalysis {
  documentId: number
  basicInfo: {
    caseNumber: string
    court: string
    caseType: string
    judgmentDate: string
    caseCategory: string
  }
  parties: {
    plaintiffs: CasePartyInfo[]
    defendants: CasePartyInfo[]
    thirdParties: CasePartyInfo[]
  }
  disputeFocus: {
    mainDisputes: DisputePoint[]
    totalDisputes: number
  }
  judicialOpinions: {
    opinions: JudicialOpinion[]
    totalOpinions: number
  }
  legalProvisions: {
    citedArticles: LegalProvision[]
    totalCitations: number
  }
  reasoning: {
    majorPremise: string
    minorPremise: string
    conclusion: string
    reasoningSteps: string[]
    logicType: string
    logicStrength: number
  }
  contentAnalysis: {
    wordFrequency: Record<string, number>
    sentiment: {
      objectivity: number
      severity: number
      confidence: number
    }
    keyTerms: string[]
    abstractiveness: number
  }
  qualityAssessment: {
    overallScore: number
    completeness: number
    clarity: number
    logicalConsistency: number
    legalSoundness: number
    factors: QualityFactor[]
  }
  similarCases: SimilarCase[]
  analysisTime: string
  processingTime: number
  confidence: number
}

// 案例当事人信息
export interface CasePartyInfo {
  name: string
  type: string
  description: string
  claims: string[]
  legalStatus: string
}

// 争议焦点
export interface DisputePoint {
  title: string
  description: string
  category: string
  relatedArticles: string[]
  resolution: string
  importance: number
}

// 法官观点
export interface JudicialOpinion {
  topic: string
  reasoning: string
  legalBasis: string[]
  conclusion: string
  confidence: number
}

// 法律条文
export interface LegalProvision {
  lawName: string
  articleNumber: string
  content: string
  context: string
  applicationType: string
  interpretation: string
  citationFrequency: number
}

// 质量因子
export interface QualityFactor {
  name: string
  score: number
  weight: number
  description: string
  suggestions: string[]
}

// 相似案例
export interface SimilarCase {
  caseId: number
  title: string
  similarity: number
  matchingFactors: string[]
  court: string
  judgmentDate: string
}

// 案例搜索参数
export interface CaseSearchParams {
  keyword?: string
  category?: string
  caseType?: string
  court?: string
  courtLevel?: string
  judge?: string
  startDate?: string
  endDate?: string
  tags?: string[]
  difficulty?: string
  status?: string
  isPublic?: boolean
  page?: number
  size?: number
  sort?: string
  order?: 'asc' | 'desc'
}

// 案例列表响应
export interface CaseListResponse {
  content: LegalCase[]
  page: number
  size: number
  total: number
  totalPages: number
  first: boolean
  last: boolean
}

// 案例统计
export interface CaseStatistics {
  totalCases: number
  totalViews: number
  totalFavorites: number
  averageRating: number
  categoryDistribution: Record<string, number>
  typeDistribution: Record<string, number>
  courtLevelDistribution: Record<string, number>
  difficultyDistribution: Record<string, number>
  monthlyTrends: Array<{
    month: string
    caseCount: number
    viewCount: number
  }>
}

// 案例推荐
export interface CaseRecommendation {
  case: LegalCase
  reason: 'SIMILAR_CONTENT' | 'SAME_CATEGORY' | 'DIFFICULTY_MATCH' | 'POPULAR' | 'RECENT'
  explanation: string
  confidence: number
  relevanceScore: number
}

// 文书上传响应
export interface DocumentUploadResponse {
  document: JudgmentDocument
  uploadId: string
  success: boolean
  message: string
}

// 文书分析请求
export interface DocumentAnalysisRequest {
  documentId: number
  analysisType?: 'FULL' | 'BASIC' | 'CUSTOM'
  options?: {
    extractParties?: boolean
    extractDisputes?: boolean
    extractProvisions?: boolean
    generateSummary?: boolean
    findSimilarCases?: boolean
  }
}

// 原有的分析类型
export interface CaseAnalysis {
  keyFactors: {
    caseType: string;
    courtLevel: string;
    dates: string[];
    amounts: string[];
    parties: {
      plaintiffs: string[];
      defendants: string[];
      thirdParties: string[];
    };
    claims: string[];
    facts: string[];
    evidence: string[];
  };

  legalAnalysis: {
    legalProvisions: string[];
    provisionContexts: Record<string, string>;
    factRelevance: number;
    completeness: {
      factCoverage: number;
      claimCoverage: number;
    };
    logicalRelations: string[];
  };

  reasoningAnalysis: {
    structure: {
      mainArgument: string;
      subArguments: string[];
      hierarchy: {
        firstLevel: string[];
        secondLevel: string[];
        thirdLevel: string[];
      };
      logicalConnections: string[];
    };
    argumentationMethods: {
      [key: string]: string[];
    };
    quality: {
      structureScore: number;
      methodScore: number;
      logicScore: number;
      totalScore: number;
      improvementSuggestions: string[];
    };
  };
}
