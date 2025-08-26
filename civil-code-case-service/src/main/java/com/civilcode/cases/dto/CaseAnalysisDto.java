package com.civilcode.cases.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 案例分析DTO - 如法理解析般深入透彻
 * 
 * 通过数据可视化的方式，
 * 将复杂的法律关系，
 * 转化为直观的图表和分析。
 * 
 * @author 法律美学架构师
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "案例可视化分析数据")
public class CaseAnalysisDto {

    @Schema(description = "案例ID", example = "1")
    private Long caseId;
    
    @Schema(description = "复杂度评分")
    private Double complexityScore;
    
    @Schema(description = "法律领域")
    private List<String> legalAreas;
    
    @Schema(description = "关键法条")
    private List<String> keyArticles;
    
    @Schema(description = "难度等级")
    private String difficultyLevel;

    @Schema(description = "法条关联分析")
    private LegalArticleAnalysisDto legalArticleAnalysis;

    @Schema(description = "当事人关系图")
    private PartyRelationshipDto partyRelationship;

    @Schema(description = "时间线分析")
    private TimelineAnalysisDto timelineAnalysis;

    @Schema(description = "争议焦点分析")
    private DisputeAnalysisDto disputeAnalysis;

    @Schema(description = "判决结果分析")
    private JudgmentAnalysisDto judgmentAnalysis;

    @Schema(description = "相似案例对比")
    private SimilarCaseComparisonDto similarCaseComparison;

    @Schema(description = "法理要点提取")
    private List<LegalPointDto> legalPoints;

    @Schema(description = "风险评估")
    private RiskAssessmentDto riskAssessment;

    /**
     * 法条关联分析
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "法条关联分析")
    public static class LegalArticleAnalysisDto {
        
        @Schema(description = "主要法条")
        private List<String> primaryArticles;
        
        @Schema(description = "次要法条")
        private List<String> secondaryArticles;
        
        @Schema(description = "法条关联图数据")
        private Map<String, Object> relationshipGraph;
        
        @Schema(description = "法条适用频率")
        private Map<String, Integer> articleFrequency;
    }

    /**
     * 当事人关系图
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "当事人关系图")
    public static class PartyRelationshipDto {
        
        @Schema(description = "节点数据")
        private List<PartyNodeDto> nodes;
        
        @Schema(description = "关系数据")
        private List<PartyEdgeDto> edges;
        
        @Schema(description = "关系类型统计")
        private Map<String, Integer> relationshipTypes;
    }

    /**
     * 当事人节点
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "当事人节点")
    public static class PartyNodeDto {
        
        @Schema(description = "节点ID")
        private String id;
        
        @Schema(description = "节点名称")
        private String name;
        
        @Schema(description = "节点类型")
        private String type;
        
        @Schema(description = "节点大小")
        private Integer size;
        
        @Schema(description = "节点颜色")
        private String color;
    }

    /**
     * 当事人关系边
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "当事人关系边")
    public static class PartyEdgeDto {
        
        @Schema(description = "源节点")
        private String source;
        
        @Schema(description = "目标节点")
        private String target;
        
        @Schema(description = "关系类型")
        private String relationship;
        
        @Schema(description = "关系强度")
        private Double strength;
    }

    /**
     * 时间线分析
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "时间线分析")
    public static class TimelineAnalysisDto {
        
        @Schema(description = "关键时间点")
        private List<TimePointDto> keyTimePoints;
        
        @Schema(description = "案件持续时间")
        private Integer durationDays;
        
        @Schema(description = "各阶段耗时分析")
        private Map<String, Integer> stageAnalysis;
    }

    /**
     * 时间点
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "时间点")
    public static class TimePointDto {
        
        @Schema(description = "时间")
        private String date;
        
        @Schema(description = "事件")
        private String event;
        
        @Schema(description = "重要程度")
        private String importance;
        
        @Schema(description = "事件类型")
        private String eventType;
    }

    /**
     * 争议焦点分析
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "争议焦点分析")
    public static class DisputeAnalysisDto {
        
        @Schema(description = "争议焦点列表")
        private List<String> disputePoints;
        
        @Schema(description = "焦点重要性权重")
        private Map<String, Double> pointWeights;
        
        @Schema(description = "焦点解决情况")
        private Map<String, String> resolutionStatus;
    }

    /**
     * 判决结果分析
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "判决结果分析")
    public static class JudgmentAnalysisDto {
        
        @Schema(description = "判决类型")
        private String judgmentType;
        
        @Schema(description = "胜诉方")
        private String winner;
        
        @Schema(description = "败诉方")
        private String loser;
        
        @Schema(description = "赔偿金额")
        private Double compensationAmount;
        
        @Schema(description = "判决理由关键词")
        private List<String> reasoningKeywords;
    }

    /**
     * 相似案例对比
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "相似案例对比")
    public static class SimilarCaseComparisonDto {
        
        @Schema(description = "相似案例列表")
        private List<SimilarCaseDto> similarCases;
        
        @Schema(description = "相似度分析")
        private Map<String, Double> similarityScores;
    }

    /**
     * 相似案例
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "相似案例")
    public static class SimilarCaseDto {
        
        @Schema(description = "案例ID")
        private Long caseId;
        
        @Schema(description = "案例标题")
        private String title;
        
        @Schema(description = "相似度")
        private Double similarity;
        
        @Schema(description = "相似原因")
        private List<String> similarityReasons;
    }

    /**
     * 法理要点
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "法理要点")
    public static class LegalPointDto {
        
        @Schema(description = "要点标题")
        private String title;
        
        @Schema(description = "要点内容")
        private String content;
        
        @Schema(description = "重要程度")
        private String importance;
        
        @Schema(description = "相关法条")
        private List<String> relatedArticles;
    }

    /**
     * 风险评估
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "风险评估")
    public static class RiskAssessmentDto {
        
        @Schema(description = "总体风险等级")
        private String overallRiskLevel;
        
        @Schema(description = "风险因素")
        private List<RiskFactorDto> riskFactors;
        
        @Schema(description = "风险建议")
        private List<String> riskAdvice;
    }

    /**
     * 风险因素
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "风险因素")
    public static class RiskFactorDto {
        
        @Schema(description = "风险类型")
        private String riskType;
        
        @Schema(description = "风险等级")
        private String riskLevel;
        
        @Schema(description = "风险描述")
        private String description;
        
        @Schema(description = "预防措施")
        private String preventionMeasure;
    }
}