package com.civilcode.learning.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 学习记录实体类
 * 如成长的足迹，记录每一次与法律智慧的邂逅
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "learning_records", indexes = {
    @Index(name = "idx_learning_user", columnList = "user_id"),
    @Index(name = "idx_learning_type", columnList = "learning_type"),
    @Index(name = "idx_learning_date", columnList = "learned_at"),
    @Index(name = "idx_learning_article", columnList = "article_id")
})
public class LearningRecord {
    
    /**
     * 学习记录ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 用户ID - 学习者的标识
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    /**
     * 法条ID - 学习的法条
     */
    @Column(name = "article_id")
    private Long articleId;
    
    /**
     * 案例ID - 学习的案例
     */
    @Column(name = "case_id")
    private Long caseId;
    
    /**
     * 场景ID - 学习的场景
     */
    @Column(name = "scenario_id")
    private Long scenarioId;
    
    /**
     * 学习类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "learning_type", nullable = false, length = 30)
    private LearningType learningType;
    
    /**
     * 学习方式
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "learning_method", nullable = false, length = 30)
    private LearningMethod learningMethod;
    
    /**
     * 学习进度数据 - JSON格式存储详细进度
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "progress_data", columnDefinition = "JSON")
    private Map<String, Object> progressData;
    
    /**
     * 学习成果评分（0-100分）
     */
    @Column(name = "score")
    private Integer score;
    
    /**
     * 学习时长（分钟）
     */
    @Column(name = "duration_minutes")
    private Integer durationMinutes;
    
    /**
     * 学习状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "learning_status", nullable = false, length = 20)
    private LearningStatus learningStatus;
    
    /**
     * 掌握程度
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "mastery_level", length = 20)
    private MasteryLevel masteryLevel;
    
    /**
     * 学习笔记
     */
    @Column(name = "notes", length = 2000)
    private String notes;
    
    /**
     * 学习心得
     */
    @Column(name = "reflection", length = 1000)
    private String reflection;
    
    /**
     * 错误记录 - JSON格式存储学习中的错误
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "mistakes", columnDefinition = "JSON")
    private Map<String, Object> mistakes;
    
    /**
     * 知识点掌握情况 - JSON格式存储
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "knowledge_points", columnDefinition = "JSON")
    private Map<String, Object> knowledgePoints;
    
    /**
     * 获得的经验值
     */
    @Column(name = "experience_gained", nullable = false)
    private Integer experienceGained = 0;
    
    /**
     * 获得的成就 - JSON数组格式存储
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "achievements", columnDefinition = "JSON")
    private Map<String, Object> achievements;
    
    /**
     * 学习设备类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "device_type", length = 20)
    private DeviceType deviceType;
    
    /**
     * 学习环境 - 如在家、在校、在路上等
     */
    @Column(name = "learning_environment", length = 50)
    private String learningEnvironment;
    
    /**
     * 是否完成学习目标
     */
    @Column(name = "objective_completed", nullable = false)
    private Boolean objectiveCompleted = false;
    
    /**
     * 复习次数
     */
    @Column(name = "review_count", nullable = false)
    private Integer reviewCount = 0;
    
    /**
     * 最后复习时间
     */
    @Column(name = "last_reviewed_at")
    private LocalDateTime lastReviewedAt;
    
    /**
     * 下次复习时间
     */
    @Column(name = "next_review_at")
    private LocalDateTime nextReviewAt;
    
    /**
     * 学习时间
     */
    @Column(name = "learned_at", nullable = false)
    private LocalDateTime learnedAt;
    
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
    
    // 以下为新增字段，用于支持DTO转换
    /**
     * 学习进度（0-100）
     */
    @Transient
    private Integer progress;
    
    /**
     * 学习时长（分钟）
     */
    @Transient
    private Integer studyDuration;
    
    /**
     * 正确率
     */
    @Transient
    private Double accuracy;
    
    /**
     * 开始时间
     */
    @Transient
    private LocalDateTime startTime;
    
    /**
     * 完成时间
     */
    @Transient
    private LocalDateTime completedTime;
    
    /**
     * 内容类型
     */
    @Transient
    private String contentType;
    
    /**
     * 内容ID
     */
    @Transient
    private Long contentId;
    
    /**
     * 内容标题
     */
    @Transient
    private String contentTitle;
    
    /**
     * 学习数据（JSON格式）
     */
    @Transient
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> learningData;
    
    /**
     * 学习标签
     */
    @Transient
    private String[] tags;
    
    /**
     * 学习类型枚举
     */
    public enum LearningType {
        ARTICLE_STUDY("法条学习"),
        CASE_ANALYSIS("案例分析"),
        SCENARIO_PRACTICE("场景练习"),
        QUIZ_PRACTICE("题目练习"),
        VIDEO_LEARNING("视频学习"),
        DISCUSSION("讨论交流"),
        SIMULATION("模拟演练");
        
        private final String description;
        
        LearningType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 学习方式枚举
     */
    public enum LearningMethod {
        SELF_STUDY("自主学习"),
        GUIDED_LEARNING("引导学习"),
        INTERACTIVE_LEARNING("互动学习"),
        COLLABORATIVE_LEARNING("协作学习"),
        GAMIFIED_LEARNING("游戏化学习"),
        IMMERSIVE_LEARNING("沉浸式学习");
        
        private final String description;
        
        LearningMethod(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 学习状态枚举
     */
    public enum LearningStatus {
        IN_PROGRESS("学习中"),
        COMPLETED("已完成"),
        PAUSED("已暂停"),
        ABANDONED("已放弃"),
        REVIEWING("复习中");
        
        private final String description;
        
        LearningStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 掌握程度枚举
     */
    public enum MasteryLevel {
        UNKNOWN("未知"),
        BEGINNER("初学"),
        BASIC("基础"),
        INTERMEDIATE("中级"),
        ADVANCED("高级"),
        EXPERT("专家");
        
        private final String description;
        
        MasteryLevel(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 设备类型枚举
     */
    public enum DeviceType {
        PC("电脑"),
        MOBILE("手机"),
        TABLET("平板"),
        OTHER("其他");
        
        private final String description;
        
        DeviceType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 检查学习是否完成
     */
    public boolean isCompleted() {
        return LearningStatus.COMPLETED.equals(learningStatus);
    }
    
    /**
     * 检查是否需要复习
     */
    public boolean needsReview() {
        return nextReviewAt != null && nextReviewAt.isBefore(LocalDateTime.now());
    }
    
    /**
     * 计算学习效率（经验值/时长）
     */
    public double calculateEfficiency() {
        if (durationMinutes == null || durationMinutes == 0) {
            return 0.0;
        }
        return (double) experienceGained / durationMinutes;
    }
    
    /**
     * 增加复习次数
     */
    public void incrementReviewCount() {
        this.reviewCount++;
        this.lastReviewedAt = LocalDateTime.now();
    }
    
    /**
     * 设置下次复习时间（基于遗忘曲线）
     */
    public void scheduleNextReview() {
        if (reviewCount == 0) {
            // 第一次复习：1天后
            this.nextReviewAt = LocalDateTime.now().plusDays(1);
        } else if (reviewCount == 1) {
            // 第二次复习：3天后
            this.nextReviewAt = LocalDateTime.now().plusDays(3);
        } else if (reviewCount == 2) {
            // 第三次复习：7天后
            this.nextReviewAt = LocalDateTime.now().plusDays(7);
        } else {
            // 后续复习：间隔逐渐延长
            long interval = Math.min(30, (long) Math.pow(2, reviewCount - 2) * 7);
            this.nextReviewAt = LocalDateTime.now().plusDays(interval);
        }
    }
}