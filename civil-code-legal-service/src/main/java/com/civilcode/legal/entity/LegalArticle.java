package com.civilcode.legal.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 法律条文实体类
 * 如法律的基因，每一条都承载着立法者的智慧和社会的期望
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "legal_articles", indexes = {
    @Index(name = "idx_article_number", columnList = "article_number"),
    @Index(name = "idx_article_category", columnList = "category"),
    @Index(name = "idx_effective_date", columnList = "effective_date")
})
public class LegalArticle {
    
    /**
     * 法条ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 法条编号 - 如门牌号般精确定位
     */
    @NotBlank(message = "法条编号不能为空")
    @Size(max = 50, message = "法条编号长度不能超过50个字符")
    @Column(name = "article_number", unique = true, nullable = false, length = 50)
    private String articleNumber;
    
    /**
     * 法条标题 - 简洁明了的概括
     */
    @Size(max = 200, message = "法条标题长度不能超过200个字符")
    @Column(length = 200)
    private String title;
    
    /**
     * 法条内容 - 法律的具体规定
     */
    @NotBlank(message = "法条内容不能为空")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;
    
    /**
     * 法条分类 - 按民法典编章分类
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ArticleCategory category;
    
    /**
     * 法条章节 - 具体的章节位置
     */
    @Size(max = 100, message = "法条章节长度不能超过100个字符")
    @Column(length = 100)
    private String chapter;
    
    /**
     * 法条节次 - 更细的分类
     */
    @Size(max = 100, message = "法条节次长度不能超过100个字符")
    @Column(length = 100)
    private String section;
    
    /**
     * 关键词 - JSON数组格式存储
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "keywords", columnDefinition = "JSON")
    private List<String> keywords;
    
    /**
     * 法条解释 - 通俗易懂的说明
     */
    @Column(name = "explanation", columnDefinition = "TEXT")
    private String explanation;
    
    /**
     * 立法背景 - 制定该法条的历史背景
     */
    @Column(name = "legislative_background", columnDefinition = "TEXT")
    private String legislativeBackground;
    
    /**
     * 适用场景 - JSON数组格式存储
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "applicable_scenarios", columnDefinition = "JSON")
    private List<String> applicableScenarios;
    
    /**
     * 相关法条 - JSON数组格式存储
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "related_articles", columnDefinition = "JSON")
    private List<String> relatedArticles;
    
    /**
     * 司法解释 - JSON格式存储相关司法解释
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "judicial_interpretations", columnDefinition = "JSON")
    private List<Map<String, Object>> judicialInterpretations;
    
    /**
     * 典型案例 - JSON数组格式存储相关案例ID
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "typical_cases", columnDefinition = "JSON")
    private List<String> typicalCases;
    
    /**
     * 法理诗句 - 富有诗意的法理表达
     */
    @Size(max = 500, message = "法理诗句长度不能超过500个字符")
    @Column(name = "legal_poetry", length = 500)
    private String legalPoetry;
    
    /**
     * 古代智慧 - 相关的古代法理思想
     */
    @Size(max = 1000, message = "古代智慧长度不能超过1000个字符")
    @Column(name = "ancient_wisdom", length = 1000)
    private String ancientWisdom;
    
    /**
     * 生效日期
     */
    @Column(name = "effective_date")
    private LocalDate effectiveDate;
    
    /**
     * 废止日期
     */
    @Column(name = "abolished_date")
    private LocalDate abolishedDate;
    
    /**
     * 法条状态
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ArticleStatus status = ArticleStatus.EFFECTIVE;
    
    /**
     * 重要程度（1-10分）
     */
    @Column(name = "importance_level")
    private Integer importanceLevel;
    
    /**
     * 使用频率（1-10分）
     */
    @Column(name = "usage_frequency")
    private Integer usageFrequency;
    
    /**
     * 理解难度（1-10分）
     */
    @Column(name = "difficulty_level")
    private Integer difficultyLevel;
    
    /**
     * 查看次数
     */
    @Column(name = "view_count", nullable = false)
    private Long viewCount = 0L;
    
    /**
     * 引用次数
     */
    @Column(name = "citation_count", nullable = false)
    private Long citationCount = 0L;
    
    /**
     * 收藏次数
     */
    @Column(name = "favorite_count", nullable = false)
    private Long favoriteCount = 0L;
    
    /**
     * 是否为核心条文
     */
    @Column(name = "is_core", nullable = false)
    private Boolean isCore = false;
    
    /**
     * 是否推荐学习
     */
    @Column(name = "is_recommended", nullable = false)
    private Boolean isRecommended = false;
    
    /**
     * 创建时间
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    /**
     * 法条分类枚举（按民法典编章）
     */
    public enum ArticleCategory {
        GENERAL_PROVISIONS("总则编"),
        PROPERTY_RIGHTS("物权编"),
        CONTRACTS("合同编"),
        PERSONALITY_RIGHTS("人格权编"),
        MARRIAGE_FAMILY("婚姻家庭编"),
        INHERITANCE("继承编"),
        TORT_LIABILITY("侵权责任编"),
        SUPPLEMENTARY_PROVISIONS("附则");
        
        private final String description;
        
        ArticleCategory(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 法条状态枚举
     */
    public enum ArticleStatus {
        EFFECTIVE("有效"),
        AMENDED("已修正"),
        ABOLISHED("已废止"),
        SUSPENDED("暂停执行");
        
        private final String description;
        
        ArticleStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 检查法条是否有效
     */
    public boolean isEffective() {
        return ArticleStatus.EFFECTIVE.equals(status) && 
               (effectiveDate == null || !effectiveDate.isAfter(LocalDate.now())) &&
               (abolishedDate == null || abolishedDate.isAfter(LocalDate.now()));
    }
    
    /**
     * 检查法条是否为核心条文
     */
    public boolean isCoreArticle() {
        return Boolean.TRUE.equals(isCore);
    }
    
    /**
     * 计算法条的综合重要性评分
     */
    public double calculateImportanceScore() {
        double score = 0.0;
        int factors = 0;
        
        if (importanceLevel != null) {
            score += importanceLevel * 0.4;
            factors++;
        }
        if (usageFrequency != null) {
            score += usageFrequency * 0.3;
            factors++;
        }
        if (citationCount != null) {
            score += Math.min(citationCount / 100.0, 10.0) * 0.2;
            factors++;
        }
        if (viewCount != null) {
            score += Math.min(viewCount / 1000.0, 10.0) * 0.1;
            factors++;
        }
        
        return factors > 0 ? score / factors * 10 : 0.0;
    }
    
    /**
     * 增加查看次数
     */
    public void incrementViewCount() {
        this.viewCount++;
    }
    
    /**
     * 增加引用次数
     */
    public void incrementCitationCount() {
        this.citationCount++;
    }
    
    /**
     * 增加收藏次数
     */
    public void incrementFavoriteCount() {
        this.favoriteCount++;
    }
    
    /**
     * 获取法条的完整标识
     */
    public String getFullIdentifier() {
        return category.name() + "_" + articleNumber;
    }
}