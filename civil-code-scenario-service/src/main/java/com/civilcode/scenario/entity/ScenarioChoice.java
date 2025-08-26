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
 * 场景选择项实体类
 * 如人生的十字路口，每个选择都承载着法律的重量和道德的考量
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Document(collection = "scenario_choices")
public class ScenarioChoice {
    
    /**
     * 选择项ID
     */
    @Id
    private String id;
    
    /**
     * 所属场景ID - 引用关系
     */
    @Indexed
    @Field("scenario_id")
    private String scenarioId;
    
    /**
     * 选择项文本 - 用户看到的选择内容
     */
    @NotBlank(message = "选择项文本不能为空")
    @Size(max = 500, message = "选择项文本长度不能超过500个字符")
    @Field("choice_text")
    private String choiceText;
    
    /**
     * 法律依据 - 该选择的法理基础
     */
    @Size(max = 1000, message = "法律依据长度不能超过1000个字符")
    @Field("legal_basis")
    private String legalBasis;
    
    /**
     * 选择后果 - JSON格式存储各种可能的结果
     */
    private Map<String, Object> consequences;
    
    /**
     * 是否为正确选择
     */
    @Field("is_correct")
    private Boolean isCorrect = false;
    
    /**
     * 选择类型
     */
    @Field("choice_type")
    private ChoiceType choiceType;
    
    /**
     * 道德权重 - 该选择的道德分量
     */
    @Field("moral_weight")
    private Double moralWeight = 0.0;
    
    /**
     * 选择权重 - 该选择的得分影响
     */
    @Field("weight")
    private Integer weight = 0;
    
    /**
     * 步骤条件 - 显示此选择的步骤要求
     */
    @Field("step_condition")
    private Integer stepCondition;
    
    /**
     * 前置条件 - JSON数组格式存储
     */
    private List<String> prerequisites;
    
    /**
     * 互斥条件 - JSON数组格式存储
     */
    private List<String> exclusions;
    
    /**
     * 所需等级 - 用户需要达到的等级
     */
    @Field("required_level")
    private Integer requiredLevel;
    
    /**
     * 法律风险等级
     */
    @Field("legal_risk_level")
    private LegalRiskLevel legalRiskLevel;
    
    /**
     * 显示顺序
     */
    @Indexed
    @Field("order_index")
    private Integer orderIndex = 0;
    
    /**
     * 选择提示 - 给用户的温馨提示
     */
    @Size(max = 300, message = "选择提示长度不能超过300个字符")
    @Field("choice_hint")
    private String choiceHint;
    
    /**
     * 相关法条 - JSON数组格式存储
     */
    @Field("related_articles")
    private List<String> relatedArticles;
    
    /**
     * 选择条件 - JSON格式存储显示该选择的条件
     */
    @Field("display_conditions")
    private Map<String, Object> displayConditions;
    
    /**
     * 后续场景ID - 选择后跳转的场景
     */
    @Field("next_scenario_id")
    private String nextScenarioId;
    
    /**
     * 经验值奖励
     */
    @Field("experience_reward")
    private Integer experienceReward = 0;
    
    /**
     * 声望值影响
     */
    @Field("reputation_impact")
    private Integer reputationImpact = 0;
    
    /**
     * 是否启用
     */
    @Field("is_enabled")
    private Boolean isEnabled = true;
    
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
     * 选择结果记录ID列表 - 引用关系
     */
    @Field("result_ids")
    private List<String> resultIds;
    
    /**
     * 选择类型枚举
     */
    public enum ChoiceType {
        LEGAL_COMPLIANT("合法合规"),
        LEGAL_RISKY("法律风险"),
        MORAL_DILEMMA("道德两难"),
        PRACTICAL_WISDOM("实用智慧"),
        EMERGENCY_RESPONSE("应急处理");
        
        private final String description;
        
        ChoiceType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 法律风险等级枚举
     */
    public enum LegalRiskLevel {
        NONE("无风险"),
        LOW("低风险"),
        MEDIUM("中等风险"),
        HIGH("高风险"),
        CRITICAL("严重风险");
        
        private final String description;
        
        LegalRiskLevel(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 检查选择是否可用
     */
    public boolean isAvailable() {
        return Boolean.TRUE.equals(isEnabled);
    }
    
    /**
     * 获取风险等级的数值
     */
    public int getRiskLevelValue() {
        if (legalRiskLevel == null) return 0;
        return legalRiskLevel.ordinal();
    }
    
    /**
     * 计算选择的综合评分
     */
    public double calculateScore() {
        double score = 0.0;
        
        // 正确性加分
        if (Boolean.TRUE.equals(isCorrect)) {
            score += 50.0;
        }
        
        // 道德权重加分
        if (moralWeight != null) {
            score += moralWeight * 30.0;
        }
        
        // 风险等级扣分
        if (legalRiskLevel != null) {
            score -= getRiskLevelValue() * 10.0;
        }
        
        return Math.max(0.0, score);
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
}