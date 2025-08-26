package com.civilcode.learning.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 学习记录实体
 */
@Data
@Entity
@Table(name = "learning_records")
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = false)
public class LearningRecord {
    
    /**
     * 学习状态枚举
     */
    public enum LearningStatus {
        IN_PROGRESS("学习中"),
        PAUSED("暂停"),
        COMPLETED("已完成"),
        ABANDONED("已放弃");
        
        private final String description;
        
        LearningStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 用户ID
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    /**
     * 内容类型
     */
    @Column(name = "content_type", nullable = false, length = 50)
    private String contentType;
    
    /**
     * 内容ID
     */
    @Column(name = "content_id", nullable = false)
    private Long contentId;
    
    /**
     * 内容标题
     */
    @Column(name = "content_title", length = 200)
    private String contentTitle;
    
    /**
     * 学习状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "learning_status", nullable = false)
    private LearningStatus learningStatus;
    
    /**
     * 学习进度（0-100）
     */
    @Column(name = "progress")
    private Integer progress;
    
    /**
     * 学习时长（分钟）
     */
    @Column(name = "study_duration")
    private Integer studyDuration;
    
    /**
     * 得分
     */
    @Column(name = "score")
    private Integer score;
    
    /**
     * 准确率
     */
    @Column(name = "accuracy")
    private Double accuracy;
    
    /**
     * 学习笔记
     */
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
    
    /**
     * 开始时间
     */
    @Column(name = "start_time")
    private LocalDateTime startTime;
    
    /**
     * 完成时间
     */
    @Column(name = "completed_time")
    private LocalDateTime completedTime;
    
    /**
     * 创建时间
     */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
