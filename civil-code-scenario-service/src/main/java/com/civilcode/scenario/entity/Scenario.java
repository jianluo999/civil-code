package com.civilcode.scenario.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 生活场景实体类
 * 如生活中的法律情境，每个场景都是一个法理教学的舞台
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Document(collection = "scenarios")
public class Scenario {
    
    /**
     * 场景ID - 如戏剧编号般唯一标识
     */
    @Id
    private String id;
    
    /**
     * 场景编码 - 如法条编号般精确标识
     */
    @NotBlank(message = "场景编码不能为空")
    @Size(max = 50, message = "场景编码长度不能超过50个字符")
    @Indexed(unique = true)
    private String code;
    
    /**
     * 场景标题 - 如戏剧名称般吸引人
     */
    @NotBlank(message = "场景标题不能为空")
    @Size(max = 200, message = "场景标题长度不能超过200个字符")
    private String title;
    
    /**
     * 场景描述 - 详细的背景介绍
     */
    @Size(max = 1000, message = "场景描述长度不能超过1000个字符")
    private String description;
    
    /**
     * 场景类别 - 按生活领域分类
     */
    @Indexed
    private ScenarioCategory category;
    
    /**
     * 场景难度等级
     */
    @Field("difficulty_level")
    private DifficultyLevel difficultyLevel;
    
    /**
     * 场景状态
     */
    @Indexed
    private ScenarioStatus status = ScenarioStatus.DRAFT;
    
    /**
     * 场景位置配置 - JSON格式存储
     */
    @Field("location_config")
    private Map<String, Object> locationConfig;
    
    /**
     * 触发条件 - JSON格式存储
     */
    @Field("trigger_conditions")
    private Map<String, Object> triggerConditions;
    
    /**
     * 背景故事 - 场景的详细背景
     */
    @Field("background_story")
    private String backgroundStory;
    
    /**
     * 学习目标 - JSON数组格式存储
     */
    @Field("learning_objectives")
    private List<String> learningObjectives;
    
    /**
     * 相关法条 - JSON数组格式存储
     */
    @Field("related_articles")
    private List<String> relatedArticles;
    
    /**
     * 预计完成时间（分钟）
     */
    @Field("estimated_duration")
    private Integer estimatedDuration;
    
    /**
     * 总步骤数
     */
    @Field("total_steps")
    private Integer totalSteps;
    
    /**
     * 参与人数限制
     */
    @Field("participant_limit")
    private Integer participantLimit;
    
    /**
     * 场景标签 - JSON数组格式存储
     */
    private List<String> tags;
    
    /**
     * 多媒体资源 - JSON格式存储
     */
    @Field("multimedia_resources")
    private Map<String, Object> multimediaResources;
    
    /**
     * 创建者ID
     */
    @Field("creator_id")
    private Long creatorId;
    
    /**
     * 审核者ID
     */
    @Field("reviewer_id")
    private Long reviewerId;
    
    /**
     * 审核时间
     */
    @Field("reviewed_at")
    private LocalDateTime reviewedAt;
    
    /**
     * 发布时间
     */
    @Field("published_at")
    private LocalDateTime publishedAt;
    
    /**
     * 排序号
     */
    @Field("sort_order")
    private Integer sortOrder = 0;
    
    /**
     * 是否推荐
     */
    @Field("is_recommended")
    private Boolean isRecommended = false;
    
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
     * 场景选择项 - 存储选择项ID列表
     */
    @Field("choice_ids")
    private List<String> choiceIds;
    
    /**
     * 场景类别枚举
     */
    public enum ScenarioCategory {
        PROPERTY_RIGHTS("物权法"),
        CONTRACT_LAW("合同法"),
        PERSONALITY_RIGHTS("人格权"),
        MARRIAGE_FAMILY("婚姻家庭"),
        INHERITANCE("继承法"),
        TORT_LIABILITY("侵权责任"),
        GENERAL_PROVISIONS("总则"),
        DAILY_LIFE("日常生活"),
        WORKPLACE("职场纠纷"),
        NEIGHBORHOOD("邻里关系"),
        CONSUMER_RIGHTS("消费者权益"),
        INTERNET_RIGHTS("网络权益");
        
        private final String description;
        
        ScenarioCategory(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 难度等级枚举
     */
    public enum DifficultyLevel {
        BEGINNER("初级"),
        INTERMEDIATE("中级"),
        ADVANCED("高级"),
        EXPERT("专家级");
        
        private final String description;
        
        DifficultyLevel(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 场景状态枚举
     */
    public enum ScenarioStatus {
        DRAFT("草稿"),
        PENDING_REVIEW("待审核"),
        APPROVED("已审核"),
        PUBLISHED("已发布"),
        SUSPENDED("已暂停"),
        ARCHIVED("已归档");
        
        private final String description;
        
        ScenarioStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 检查场景是否已发布
     */
    public boolean isPublished() {
        return ScenarioStatus.PUBLISHED.equals(status);
    }
    
    /**
     * 检查场景是否可以参与
     */
    public boolean isAvailable() {
        return ScenarioStatus.PUBLISHED.equals(status) && publishedAt != null;
    }
    
    /**
     * 获取场景的完整标识
     */
    public String getFullIdentifier() {
        return category.name() + "_" + code;
    }
    
    /**
     * 获取总步骤数
     */
    public Integer getTotalSteps() {
        if (totalSteps != null && totalSteps > 0) {
            return totalSteps;
        }
        // 如果没有设置，根据选择项数量估算
        if (choiceIds != null && !choiceIds.isEmpty()) {
            return Math.max(choiceIds.size() / 2, 5);
        }
        return 5; // 默认值
    }
    
    /**
     * 获取难度等级字符串
     */
    public String getDifficulty() {
        return difficultyLevel != null ? difficultyLevel.name() : "BEGINNER";
    }
}