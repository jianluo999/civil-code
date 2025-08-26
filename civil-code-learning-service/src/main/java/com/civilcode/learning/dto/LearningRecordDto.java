package com.civilcode.learning.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 学习记录DTO
 * 如学习档案，记录每一次法律知识的获得
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class LearningRecordDto {
    
    /**
     * 记录ID
     */
    private Long id;
    
    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    /**
     * 学习内容类型
     */
    @NotNull(message = "学习内容类型不能为空")
    private String contentType;
    
    /**
     * 内容ID
     */
    @NotNull(message = "内容ID不能为空")
    private Long contentId;
    
    /**
     * 内容标题
     */
    private String contentTitle;
    
    /**
     * 学习状态
     */
    private String learningStatus;
    
    /**
     * 学习进度（0-100）
     */
    @Min(value = 0, message = "学习进度不能小于0")
    @Max(value = 100, message = "学习进度不能大于100")
    private Integer progress;
    
    /**
     * 学习时长（分钟）
     */
    @Min(value = 0, message = "学习时长不能小于0")
    private Integer studyDuration;
    
    /**
     * 学习得分
     */
    @Min(value = 0, message = "学习得分不能小于0")
    @Max(value = 100, message = "学习得分不能大于100")
    private Integer score;
    
    /**
     * 正确率
     */
    @Min(value = 0, message = "正确率不能小于0")
    @Max(value = 100, message = "正确率不能大于100")
    private Double accuracy;
    
    /**
     * 学习笔记
     */
    private String notes;
    
    /**
     * 学习标签
     */
    private String[] tags;
    
    /**
     * 学习数据（JSON格式）
     */
    private Map<String, Object> learningData;
    
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    
    /**
     * 完成时间
     */
    private LocalDateTime completedTime;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}