package com.civilcode.cases.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 裁判文书分析结果DTO
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JudgmentAnalysisDto {
    
    /**
     * 文书ID
     */
    private Long documentId;
    
    /**
     * 案件基本信息
     */
    private CaseBasicInfo caseBasicInfo;
    
    /**
     * 当事人分析
     */
    private List<PartyAnalysis> partiesAnalysis;
    
    /**
     * 争议焦点分析
     */
    private List<DisputePoint> disputePoints;
    
    /**
     * 法官观点提取
     */
    private List<JudgeOpinion> judgeOpinions;
    
    /**
     * 法条引用分析
     */
    private List<LegalArticleReference> legalReferences;
    
    /**
     * 关键词提取
     */
    private List<String> extractedKeywords;
    
    /**
     * 情感分析
     */
    private EmotionalAnalysis emotionalAnalysis;
    
    /**
     * 相似案例推荐
     */
    private List<SimilarCaseRecommendation> similarCases;
    
    /**
     * 判决逻辑分析
     */
    private JudgmentLogic judgmentLogic;
    
    /**
     * 质量评估
     */
    private QualityAssessment qualityAssessment;
    
    /**
     * 分析时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime analysisTime;
    
    // qualityAssessment字段的setter方法
    public void setQualityAssessment(QualityAssessment qualityAssessment) {
        this.qualityAssessment = qualityAssessment;
    }
    
    // qualityAssessment字段的getter方法
    public QualityAssessment getQualityAssessment() {
        return this.qualityAssessment;
    }
    
    /**
     * 案件基本信息
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CaseBasicInfo {
        private String caseNumber;
        private String title;
        private String courtName;
        private String caseType;
        private String trialProcedure;
        private LocalDateTime judgmentDate;
        private String caseCategory;
    }
    
    /**
     * 当事人分析
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PartyAnalysis {
        private String name;
        private String role;
        private String type;
        private String description;
        private List<String> claims;
        private String legalStatus;
    }
    
    /**
     * 争议焦点
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DisputePoint {
        private String title;
        private String description;
        private String category;
        private List<String> relatedArticles;
        private String resolution;
        private Double importance;
    }
    
    /**
     * 法官观点
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class JudgeOpinion {
        private String topic;
        private String content;
        private String reasoning;
        private List<String> legalBasis;
        private String conclusion;
        private Double confidence;
    }
    
    /**
     * 法条引用分析
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LegalArticleReference {
        private String articleNumber;
        private String articleContent;
        private String citationContext;
        private String applicationType;
        private String interpretation;
        private Integer citationCount;
    }
    
    /**
     * 情感分析
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class EmotionalAnalysis {
        private String overallTone;
        private Double objectivity;
        private Double severity;
        private Double empathy;
        private Map<String, Double> emotionScores;
        private List<String> emotionalKeywords;
    }
    
    /**
     * 相似案例推荐
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SimilarCaseRecommendation {
        private Long caseId;
        private String title;
        private Double similarity;
        private String reason;
        private LocalDateTime judgmentDate;
    }
    
    /**
     * 判决逻辑分析
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class JudgmentLogic {
        private String majorPremise;
        private String minorPremise;
        private String conclusion;
        private List<String> reasoningSteps;
        private String logicType;
        private Double logicStrength;
    }
    
    /**
     * 解析质量评估
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class QualityAssessment {
        private Double overallScore;
        private Map<String, Double> dimensionScores;
        private List<String> strengths;
        private List<String> weaknesses;
        private String recommendation;
    }
}