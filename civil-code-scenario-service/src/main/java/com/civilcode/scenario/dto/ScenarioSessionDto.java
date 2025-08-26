package com.civilcode.scenario.dto;

import com.civilcode.scenario.entity.ScenarioSession;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 场景会话DTO
 * 如法律案件的档案，完整记录场景学习的全过程
 */
@Data
public class ScenarioSessionDto {
    
    /**
     * 会话ID
     */
    private String id;
    
    /**
     * 会话唯一标识
     */
    private String sessionUuid;
    
    /**
     * 用户ID
     */
    private String userId;
    
    /**
     * 场景ID
     */
    private String scenarioId;
    
    /**
     * 会话状态
     */
    private ScenarioSession.SessionStatus sessionStatus;
    
    /**
     * 当前步骤
     */
    private Integer currentStep;
    
    /**
     * 总步骤数
     */
    private Integer totalSteps;
    
    /**
     * 完成度（0-100）
     */
    private Integer completionRate;
    
    /**
     * 学习评分（0-100）
     */
    private Integer learningScore;
    
    /**
     * 当前分数
     */
    private Integer score;
    
    /**
     * 进度百分比
     */
    private Double progress;
    
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    
    /**
     * 完成时间
     */
    private LocalDateTime completedAt;
    
    /**
     * 暂停时间
     */
    private LocalDateTime pausedAt;
    
    /**
     * 恢复时间
     */
    private LocalDateTime resumedAt;
    
    /**
     * 会话数据
     */
    private Map<String, Object> sessionData;
    
    /**
     * 正确率（0-100）
     */
    private Integer accuracyRate;
    
    /**
     * 开始时间
     */
    private LocalDateTime startedAt;
    
    /**
     * 结束时间
     */
    private LocalDateTime endedAt;
    
    /**
     * 总耗时（秒）
     */
    private Long totalDuration;
    
    /**
     * 用户反馈
     */
    private String userFeedback;
    
    /**
     * 反馈评分（1-5分）
     */
    private Integer feedbackRating;
    
    /**
     * 是否收藏
     */
    private Boolean isBookmarked;
    
    /**
     * 重试次数
     */
    private Integer retryCount;
    
    /**
     * 提示使用次数
     */
    private Integer hintUsedCount;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    
    // 扩展字段，用于前端显示
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 场景标题
     */
    private String scenarioTitle;
    
    /**
     * 场景类别
     */
    private String scenarioCategory;
    
    /**
     * 会话状态描述
     */
    private String statusDescription;
    
    /**
     * 学习成果摘要
     */
    private String learningOutcomesSummary;
    
    /**
     * 当前状态数据
     */
    private Map<String, Object> currentStateData;
}