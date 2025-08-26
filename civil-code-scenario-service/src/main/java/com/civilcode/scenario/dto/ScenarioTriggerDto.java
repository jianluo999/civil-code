package com.civilcode.scenario.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 场景触发DTO
 * 如法律事件的发生记录，详细记录每一次场景触发的来龙去脉
 */
@Data
public class ScenarioTriggerDto {
    
    /**
     * 触发记录ID
     */
    private String id;
    
    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private String userId;
    
    /**
     * 场景ID
     */
    @NotNull(message = "场景ID不能为空")
    private String scenarioId;
    
    /**
     * 触发类型
     */
    @NotNull(message = "触发类型不能为空")
    private String triggerType;
    
    /**
     * 触发时间
     */
    @NotNull(message = "触发时间不能为空")
    private LocalDateTime triggerTime;
    
    /**
     * 触发位置信息
     */
    private UserLocationDto triggerLocation;
    
    /**
     * 触发条件数据
     */
    private Map<String, Object> triggerConditions;
    
    /**
     * 触发结果
     */
    private String triggerResult;
    
    /**
     * 用户响应
     */
    private String userResponse;
    
    /**
     * 场景完成状态
     */
    private Boolean scenarioCompleted;
    
    /**
     * 完成时间
     */
    private LocalDateTime completionTime;
    
    /**
     * 学习效果评分
     */
    private Integer learningScore;
    
    /**
     * 用户反馈
     */
    private String userFeedback;
    
    /**
     * 触发源信息
     */
    private Map<String, Object> triggerSource;
    
    /**
     * 扩展数据
     */
    private Map<String, Object> extensionData;
    
    // 扩展字段，用于统计和分析
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 场景名称
     */
    private String scenarioTitle;
    
    /**
     * 场景类别
     */
    private String scenarioCategory;
    
    /**
     * 触发类型描述
     */
    private String triggerTypeDescription;
    
    /**
     * 触发成功标志
     */
    private Boolean triggerSuccess;
    
    /**
     * 错误信息（如果触发失败）
     */
    private String errorMessage;
}