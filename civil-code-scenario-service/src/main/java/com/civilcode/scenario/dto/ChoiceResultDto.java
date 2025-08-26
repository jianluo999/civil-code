package com.civilcode.scenario.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 选择结果DTO
 * 如法律后果的详细说明，每一个选择都有其相应的结果
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class ChoiceResultDto {
    
    /**
     * 结果ID
     */
    private Long id;
    
    /**
     * 选择ID
     */
    @NotNull(message = "选择ID不能为空")
    private String choiceId;
    
    /**
     * 结果类型
     */
    @NotBlank(message = "结果类型不能为空")
    private String resultType;
    
    /**
     * 结果标题
     */
    @NotBlank(message = "结果标题不能为空")
    private String title;
    
    /**
     * 结果描述
     */
    private String description;
    
    /**
     * 结果内容
     */
    private String content;
    
    /**
     * 法律分析
     */
    private String legalAnalysis;
    
    /**
     * 得分影响
     */
    private Integer scoreImpact;
    
    /**
     * 经验值奖励
     */
    private Integer experienceReward;
    
    /**
     * 情感影响
     */
    private String emotionalImpact;
    
    /**
     * 社会影响
     */
    private String socialImpact;
    
    /**
     * 经济影响
     */
    private String economicImpact;
    
    /**
     * 结果数据
     */
    private Map<String, Object> resultData;
    
    /**
     * 触发条件
     */
    private Map<String, Object> triggerConditions;
    
    /**
     * 是否立即生效
     */
    private Boolean immediateEffect;
    
    /**
     * 延迟时间（秒）
     */
    private Integer delaySeconds;
    
    /**
     * 持续时间（秒）
     */
    private Integer durationSeconds;
    
    /**
     * 结果权重
     */
    private Integer weight;
    
    /**
     * 是否可见
     */
    private Boolean visible;
    
    /**
     * 显示顺序
     */
    private Integer displayOrder;
    
    /**
     * 相关媒体URL
     */
    private String mediaUrl;
    
    /**
     * 媒体类型
     */
    private String mediaType;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}