package com.civilcode.cases.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 案例分析结果实体
 * 存储对法律案例的智能分析结果
 */
@Data
@Entity
@Table(name = "case_analysis")
public class CaseAnalysis {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_id", nullable = false)
    private LegalCase legalCase;

    /**
     * 案例关键要素提取
     */
    @Column(columnDefinition = "TEXT")
    private String keyFactors;

    /**
     * 法律适用分析
     */
    @Column(columnDefinition = "TEXT")
    private String legalAnalysis;

    /**
     * 裁判理由分析
     */
    @Column(columnDefinition = "TEXT")
    private String judgmentReasoning;

    /**
     * 相关法条引用
     */
    @Column(columnDefinition = "TEXT")
    private String relatedLegalProvisions;

    /**
     * 案例特征标签
     */
    @Column(columnDefinition = "TEXT")
    private String caseTags;

    /**
     * 智能分析得分（0-100）
     */
    private Integer analysisScore;

    /**
     * 分析时间
     */
    private LocalDateTime analysisTime;

    /**
     * 分析版本号
     */
    private String analysisVersion;

    /**
     * 是否为最新分析
     */
    private Boolean isLatest;

    @PrePersist
    protected void onCreate() {
        analysisTime = LocalDateTime.now();
        isLatest = true;
    }
}
