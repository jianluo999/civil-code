package com.civilcode.cases.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 案例详情DTO - 如完整的判决书般详尽
 * 
 * 这里记录着法律故事的每一个细节，
 * 从争议的起源到正义的实现，
 * 每个字段都承载着法理的深意。
 * 
 * @author 法律美学架构师
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "案例详细信息")
public class CaseDetailDto {

    @Schema(description = "案例ID", example = "1")
    private Long id;

    @Schema(description = "案例编号", example = "CASE-2024-001")
    private String caseNumber;

    @Schema(description = "案例标题", example = "小区停车位归属纠纷案")
    private String title;

    @Schema(description = "案例类型", example = "物权纠纷")
    private String caseType;

    @Schema(description = "案例摘要", example = "业主与物业公司就小区停车位归属产生争议...")
    private String summary;

    @Schema(description = "案例背景")
    private CaseBackgroundDto background;

    @Schema(description = "当事人详细信息")
    private List<PartyDetailDto> parties;

    @Schema(description = "争议焦点")
    private List<String> legalIssues;

    @Schema(description = "适用法律")
    private List<ApplicableLawDto> applicableLaws;

    @Schema(description = "判决结果")
    private JudgmentResultDto judgmentResult;

    @Schema(description = "生活启示")
    private List<String> lifeInsights;

    @Schema(description = "相关案例")
    private List<String> relatedCases;

    @Schema(description = "多媒体内容")
    private MultimediaContentDto multimedia;

    @Schema(description = "案例分析")
    private CaseAnalysisDetailDto analysis;

    @Schema(description = "学习要点")
    private List<LearningPointDto> learningPoints;

    @Schema(description = "案例难度等级", example = "中级")
    private String difficultyLevel;

    @Schema(description = "案例标签")
    private List<String> tags;

    @Schema(description = "判决日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime judgmentDate;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    @Schema(description = "浏览次数", example = "1250")
    private Integer viewCount;

    @Schema(description = "收藏次数", example = "89")
    private Integer favoriteCount;

    @Schema(description = "案例评分", example = "4.5")
    private Double rating;

    /**
     * 案例背景信息
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "案例背景信息")
    public static class CaseBackgroundDto {
        
        @Schema(description = "案例概述")
        private String summary;
        
        @Schema(description = "关键事实")
        private List<String> keyFacts;
        
        @Schema(description = "争议起因")
        private String disputeOrigin;
        
        @Schema(description = "社会背景")
        private String socialContext;
    }

    /**
     * 当事人详细信息
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "当事人详细信息")
    public static class PartyDetailDto {
        
        @Schema(description = "当事人类型", example = "原告")
        private String partyType;
        
        @Schema(description = "当事人名称", example = "张某")
        private String name;
        
        @Schema(description = "当事人描述", example = "小区业主")
        private String description;
        
        @Schema(description = "诉讼请求或答辩意见")
        private List<String> claims;
    }

    /**
     * 适用法律信息
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "适用法律信息")
    public static class ApplicableLawDto {
        
        @Schema(description = "法条编号", example = "第275条")
        private String article;
        
        @Schema(description = "法条内容")
        private String content;
        
        @Schema(description = "适用相关性", example = "直接适用")
        private String relevance;
        
        @Schema(description = "法理解释")
        private String explanation;
    }

    /**
     * 判决结果信息
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "判决结果信息")
    public static class JudgmentResultDto {
        
        @Schema(description = "判决主文")
        private String ruling;
        
        @Schema(description = "判决理由")
        private String reasoning;
        
        @Schema(description = "赔偿或补偿")
        private String compensation;
        
        @Schema(description = "执行情况")
        private String executionStatus;
    }

    /**
     * 多媒体内容信息
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "多媒体内容信息")
    public static class MultimediaContentDto {
        
        @Schema(description = "图片列表")
        private List<String> images;
        
        @Schema(description = "视频列表")
        private List<String> videos;
        
        @Schema(description = "动画列表")
        private List<String> animations;
        
        @Schema(description = "音频列表")
        private List<String> audios;
        
        @Schema(description = "文档列表")
        private List<String> documents;
    }

    /**
     * 案例分析详情
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "案例分析详情")
    public static class CaseAnalysisDetailDto {
        
        @Schema(description = "法理分析")
        private String legalAnalysis;
        
        @Schema(description = "社会影响")
        private String socialImpact;
        
        @Schema(description = "典型意义")
        private String typicalSignificance;
        
        @Schema(description = "实务指导")
        private String practicalGuidance;
        
        @Schema(description = "风险提示")
        private List<String> riskWarnings;
    }

    /**
     * 学习要点信息
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "学习要点信息")
    public static class LearningPointDto {
        
        @Schema(description = "要点标题")
        private String title;
        
        @Schema(description = "要点内容")
        private String content;
        
        @Schema(description = "重要程度", example = "高")
        private String importance;
        
        @Schema(description = "相关法条")
        private List<String> relatedArticles;
    }
}