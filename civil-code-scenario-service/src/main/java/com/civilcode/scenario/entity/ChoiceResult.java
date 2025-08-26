package com.civilcode.scenario.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 用户选择结果实体类
 * 如判决书般记录每一次选择的法律后果
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Document(collection = "choice_results")
public class ChoiceResult {
    
    /**
     * 结果ID
     */
    @Id
    private String id;
    
    /**
     * 用户ID
     */
    @Indexed
    @Field("user_id")
    private Long userId;
    
    /**
     * 会话ID
     */
    @Indexed
    @Field("session_id")
    private String sessionId;
    
    /**
     * 场景ID
     */
    @Indexed
    @Field("scenario_id")
    private String scenarioId;
    
    /**
     * 选择ID
     */
    @Indexed
    @Field("choice_id")
    private String choiceId;
    
    /**
     * 选择结果类型
     */
    @Indexed
    @Field("result_type")
    private ResultType resultType;
    
    /**
     * 选择后果 - JSON格式存储详细后果
     */
    @Field("consequences")
    private Map<String, Object> consequences;
    
    /**
     * 法律分析 - JSON格式存储法律解释
     */
    @Field("legal_analysis")
    private Map<String, Object> legalAnalysis;
    
    /**
     * 得分
     */
    @Field("score")
    private Integer score = 0;
    
    /**
     * 经验值
     */
    @Field("experience_points")
    private Integer experiencePoints = 0;
    
    /**
     * 奖励信息 - JSON格式
     */
    @Field("rewards")
    private Map<String, Object> rewards;
    
    /**
     * 是否正确
     */
    @Field("is_correct")
    private Boolean isCorrect = false;
    
    /**
     * 道德评分
     */
    @Field("moral_score")
    private Double moralScore = 0.0;
    
    /**
     * 法律风险等级
     */
    @Field("legal_risk_level")
    private String legalRiskLevel;
    
    /**
     * 创建时间
     */
    @CreatedDate
    @Field("created_at")
    private LocalDateTime createdAt;
    
    /**
     * 选择结果类型枚举
     */
    public enum ResultType {
        SUCCESS("成功"),
        FAILURE("失败"),
        PARTIAL_SUCCESS("部分成功"),
        LEGAL_VIOLATION("违法"),
        MORAL_ISSUE("道德问题"),
        LEARNING_OPPORTUNITY("学习机会");
        
        private final String description;
        
        ResultType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}