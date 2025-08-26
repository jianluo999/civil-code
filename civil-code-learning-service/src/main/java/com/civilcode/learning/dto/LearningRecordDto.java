package com.civilcode.learning.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 学习记录DTO
 */
@Data
public class LearningRecordDto {
    
    /**
     * 记录ID
     */
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 内容类型
     */
    private String contentType;
    
    /**
     * 内容ID
     */
    private Long contentId;
    
    /**
     * 内容标题
     */
    private String contentTitle;
    
    /**
     * 学习状态：LEARNING-学习中, PAUSED-暂停, COMPLETED-已完成, ABANDONED-已放弃
     */
    private String status;
    
    /**
     * 学习进度（0-100）
     */
    private Integer progress;
    
    /**
     * 学习时长（分钟）
     */
    private Integer studyDuration;
    
    /**
     * 得分
     */
    private Integer score;
    
    /**
     * 准确率
     */
    private Double accuracy;
    
    /**
     * 学习笔记
     */
    private String notes;
    
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    
    /**
     * 结束时间
     */
    private LocalDateTime endTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}