package com.civilcode.scenario.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 场景会话实体类
 * 如法律案件的审理过程，记录用户参与场景的完整历程
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Document(collection = "scenario_sessions")
public class ScenarioSession {
    
    /**
     * 会话ID
     */
    @Id
    private String id;
    
    /**
     * 会话唯一标识
     */
    @Field("session_uuid")
    @Indexed(unique = true)
    @NotNull
    @Size(max = 100)
    private String sessionUuid;
    
    /**
     * 用户ID
     */
    @Field("user_id")
    @Indexed
    @NotNull
    private String userId;
    
    /**
     * 场景ID
     */
    @Field("scenario_id")
    @Indexed
    @NotNull
    private String scenarioId;
    
    /**
     * 会话状态
     */
    @Field("session_status")
    @Indexed
    private SessionStatus sessionStatus = SessionStatus.ACTIVE;
    
    /**
     * 当前分数
     */
    @Field("score")
    private Integer score = 0;
    
    /**
     * 进度百分比
     */
    @Field("progress")
    private Double progress = 0.0;
    
    /**
     * 开始时间
     */
    @Field("start_time")
    private LocalDateTime startTime = LocalDateTime.now();
    
    /**
     * 完成时间
     */
    @Field("completed_at")
    private LocalDateTime completedAt;
    
    /**
     * 恢复时间
     */
    @Field("resumed_at")
    private LocalDateTime resumedAt;
    
    /**
     * 当前步骤
     */
    @Field("current_step")
    private Integer currentStep = 1;
    
    /**
     * 总步骤数
     */
    @Field("total_steps")
    private Integer totalSteps;
    
    /**
     * 会话数据 - JSON格式存储会话过程中的所有数据
     */
    @Field("session_data")
    private Map<String, Object> sessionData;
    
    /**
     * 用户选择历史 - JSON格式存储用户的所有选择
     */
    @Field("choice_history")
    private Map<String, Object> choiceHistory;
    
    /**
     * 当前状态数据 - JSON格式存储当前状态的详细信息
     */
    @Field("current_state")
    private Map<String, Object> currentState;
    
    /**
     * 学习成果 - JSON格式存储学习过程中的收获
     */
    @Field("learning_outcomes")
    private Map<String, Object> learningOutcomes;
    
    /**
     * 法律知识点 - JSON格式存储涉及的法律知识
     */
    @Field("legal_knowledge")
    private Map<String, Object> legalKnowledge;
    
    /**
     * 开始时间
     */
    @Field("started_at")
    private LocalDateTime startedAt = LocalDateTime.now();
    
    /**
     * 结束时间
     */
    @Field("ended_at")
    private LocalDateTime endedAt;
    
    /**
     * 暂停时间
     */
    @Field("paused_at")
    private LocalDateTime pausedAt;
    
    /**
     * 总耗时（秒）
     */
    @Field("total_duration")
    private Long totalDuration;
    
    /**
     * 最后活动时间
     */
    @Field("last_activity_at")
    @Indexed
    private LocalDateTime lastActivityAt = LocalDateTime.now();
    
    /**
     * 完成度（0-100）
     */
    @Field("completion_rate")
    private Integer completionRate = 0;
    
    /**
     * 学习评分（0-100）
     */
    @Field("learning_score")
    private Integer learningScore;
    
    /**
     * 正确率（0-100）
     */
    @Field("accuracy_rate")
    private Integer accuracyRate;
    
    /**
     * 用户反馈
     */
    @Field("user_feedback")
    @Size(max = 1000)
    private String userFeedback;
    
    /**
     * 反馈评分（1-5分）
     */
    @Field("feedback_rating")
    private Integer feedbackRating;
    
    /**
     * 是否收藏
     */
    @Field("is_bookmarked")
    private Boolean isBookmarked = false;
    
    /**
     * 重试次数
     */
    @Field("retry_count")
    private Integer retryCount = 0;
    
    /**
     * 提示使用次数
     */
    @Field("hint_used_count")
    private Integer hintUsedCount = 0;
    
    /**
     * 创建时间
     */
    @CreatedDate
    @Field("created_at")
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @LastModifiedDate
    @Field("updated_at")
    private LocalDateTime updatedAt;
    
    /**
     * 会话状态枚举
     */
    public enum SessionStatus {
        ACTIVE("活跃"),
        IN_PROGRESS("进行中"),
        PAUSED("已暂停"),
        COMPLETED("已完成"),
        ABANDONED("已放弃"),
        EXPIRED("已过期"),
        ERROR("出错");
        
        private final String description;
        
        SessionStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 检查会话是否活跃
     */
    public boolean isActive() {
        return SessionStatus.ACTIVE.equals(sessionStatus) || 
               SessionStatus.IN_PROGRESS.equals(sessionStatus);
    }
    
    /**
     * 检查会话是否已完成
     */
    public boolean isCompleted() {
        return SessionStatus.COMPLETED.equals(sessionStatus);
    }
    
    /**
     * 检查会话是否已暂停
     */
    public boolean isPaused() {
        return SessionStatus.PAUSED.equals(sessionStatus);
    }
    
    /**
     * 更新最后活动时间
     */
    public void updateLastActivity() {
        this.lastActivityAt = LocalDateTime.now();
    }
    
    /**
     * 计算会话持续时间
     */
    public long calculateDuration() {
        if (endedAt != null) {
            return java.time.Duration.between(startedAt, endedAt).getSeconds();
        } else {
            return java.time.Duration.between(startedAt, LocalDateTime.now()).getSeconds();
        }
    }
    
    /**
     * 完成会话
     */
    public void complete() {
        this.sessionStatus = SessionStatus.COMPLETED;
        this.endedAt = LocalDateTime.now();
        this.totalDuration = calculateDuration();
        this.completionRate = 100;
        updateLastActivity();
    }
    
    /**
     * 暂停会话
     */
    public void pause() {
        this.sessionStatus = SessionStatus.PAUSED;
        this.pausedAt = LocalDateTime.now();
        updateLastActivity();
    }
    
    /**
     * 恢复会话
     */
    public void resume() {
        this.sessionStatus = SessionStatus.IN_PROGRESS;
        this.pausedAt = null;
        updateLastActivity();
    }
    
    /**
     * 放弃会话
     */
    public void abandon() {
        this.sessionStatus = SessionStatus.ABANDONED;
        this.endedAt = LocalDateTime.now();
        this.totalDuration = calculateDuration();
        updateLastActivity();
    }
    
    /**
     * 增加重试次数
     */
    public void incrementRetryCount() {
        this.retryCount++;
        updateLastActivity();
    }
    
    /**
     * 增加提示使用次数
     */
    public void incrementHintUsedCount() {
        this.hintUsedCount++;
        updateLastActivity();
    }
    
    /**
     * 更新完成度
     */
    public void updateCompletionRate() {
        if (totalSteps != null && totalSteps > 0) {
            this.completionRate = (int) ((double) currentStep / totalSteps * 100);
        }
    }
    
    /**
     * 进入下一步
     */
    public void nextStep() {
        this.currentStep++;
        updateCompletionRate();
        updateLastActivity();
    }
    
    /**
     * 检查是否超时
     */
    public boolean isExpired(int timeoutMinutes) {
        return lastActivityAt.isBefore(LocalDateTime.now().minusMinutes(timeoutMinutes));
    }
    
    /**
     * 获取场景对象 - 为了向后兼容，返回一个包含ID的Scenario对象
     */
    public Scenario getScenario() {
        if (scenarioId != null) {
            Scenario scenario = new Scenario();
            scenario.setId(scenarioId);
            return scenario;
        }
        return null;
    }
    
    /**
     * 设置场景对象 - 为了向后兼容，从Scenario对象中提取ID
     */
    public void setScenario(Scenario scenario) {
        if (scenario != null) {
            this.scenarioId = scenario.getId();
        }
    }
}