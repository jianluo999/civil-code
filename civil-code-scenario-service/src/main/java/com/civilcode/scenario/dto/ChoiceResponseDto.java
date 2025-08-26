package com.civilcode.scenario.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 选择响应DTO
 * 如法官的判决书，详细说明用户选择的结果和后果
 */
@Data
public class ChoiceResponseDto {
    
    /**
     * 选择项ID
     */
    private String choiceId;
    
    /**
     * 选择项文本
     */
    private String choiceText;
    
    /**
     * 是否为正确选择
     */
    private Boolean isCorrect;
    
    /**
     * 法律依据
     */
    private String legalBasis;
    
    /**
     * 选择后果
     */
    private Map<String, Object> consequences;
    
    /**
     * 结果类型
     */
    private String result;
    
    /**
     * 结果消息
     */
    private String message;
    
    /**
     * 详细解释
     */
    private String explanation;
    
    /**
     * 获得的经验值
     */
    private Integer experienceGained;
    
    /**
     * 声望变化
     */
    private Integer reputationChange;
    
    /**
     * 解锁的知识点
     */
    private List<String> unlockedKnowledge;
    
    /**
     * 相关法条
     */
    private List<String> relatedArticles;
    
    /**
     * 下一步提示
     */
    private String nextStepHint;
    
    /**
     * 是否触发特殊事件
     */
    private Boolean triggeredSpecialEvent;
    
    /**
     * 特殊事件数据
     */
    private Map<String, Object> specialEventData;
    
    /**
     * 学习建议
     */
    private List<String> learningAdvice;
    
    /**
     * 推荐的后续学习内容
     */
    private List<Map<String, Object>> recommendedContent;
    
    /**
     * 选择评分（0-100）
     */
    private Integer choiceScore;
    
    /**
     * 道德评价
     */
    private String moralEvaluation;
    
    /**
     * 实用性评价
     */
    private String practicalEvaluation;
    
    /**
     * 是否需要进入下一个场景
     */
    private Boolean needNextScenario;
    
    /**
     * 下一个场景ID
     */
    private String nextScenarioId;
}