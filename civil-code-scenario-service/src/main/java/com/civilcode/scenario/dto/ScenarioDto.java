package com.civilcode.scenario.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 场景DTO
 * 如剧本大纲，描述每一个法律生活场景的精彩内容
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class ScenarioDto {
    
    /**
     * 场景ID
     */
    private String id;
    
    /**
     * 场景编码
     */
    @NotBlank(message = "场景编码不能为空")
    private String code;
    
    /**
     * 场景标题
     */
    @NotBlank(message = "场景标题不能为空")
    private String title;
    
    /**
     * 场景描述
     */
    private String description;
    
    /**
     * 场景分类
     */
    @NotBlank(message = "场景分类不能为空")
    private String category;
    
    /**
     * 场景类型
     */
    @NotBlank(message = "场景类型不能为空")
    private String scenarioType;
    
    /**
     * 难度等级
     */
    @NotBlank(message = "难度等级不能为空")
    private String difficultyLevel;
    
    /**
     * 预计时长（分钟）
     */
    @NotNull(message = "预计时长不能为空")
    private Integer estimatedDuration;
    
    /**
     * 学习目标
     */
    private List<String> learningObjectives;
    
    /**
     * 相关法条
     */
    private List<String> relatedArticles;
    
    /**
     * 场景内容
     */
    private Map<String, Object> content;
    
    /**
     * 场景配置
     */
    private Map<String, Object> configuration;
    
    /**
     * 触发条件
     */
    private Map<String, Object> triggerConditions;
    
    /**
     * 是否可用
     */
    private Boolean available;
    
    /**
     * 是否推荐
     */
    private Boolean recommended;
    
    /**
     * 推荐权重
     */
    private Integer recommendWeight;
    
    /**
     * 标签
     */
    private List<String> tags;
    
    /**
     * 封面图片URL
     */
    private String coverImageUrl;
    
    /**
     * 创建者ID
     */
    private Long creatorId;
    
    /**
     * 创建者名称
     */
    private String creatorName;
    
    /**
     * 参与人数
     */
    private Long participantCount;
    
    /**
     * 完成人数
     */
    private Long completionCount;
    
    /**
     * 平均评分
     */
    private Double averageRating;
    
    /**
     * 平均完成时长
     */
    private Double averageCompletionTime;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    
    /**
     * 场景选择列表
     */
    private List<ScenarioChoiceDto> choices;
    
    /**
     * 是否已参与
     */
    private Boolean participated;
    
    /**
     * 是否已完成
     */
    private Boolean completed;
    
    /**
     * 用户最佳得分
     */
    private Integer userBestScore;
    
    /**
     * 用户参与次数
     */
    private Integer userParticipationCount;
    
    /**
     * 总步骤数
     */
    private Integer totalSteps;
    
    /**
     * 场景状态
     */
    private String status;
}
