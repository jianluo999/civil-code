package com.civilcode.learning.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 学习进度DTO
 */
@Data
public class LearningProgressDto {
    
    /**
     * 进度ID
     */
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 章节代码
     */
    private String chapterCode;
    
    /**
     * 章节名称
     */
    private String chapterName;
    
    /**
     * 学习进度（0-100）
     */
    private Integer progress;
    
    /**
     * 是否完成
     */
    private Boolean completed;
    
    /**
     * 学习时长（分钟）
     */
    private Integer studyDuration;
    
    /**
     * 最后学习时间
     */
    private LocalDateTime lastStudyTime;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}