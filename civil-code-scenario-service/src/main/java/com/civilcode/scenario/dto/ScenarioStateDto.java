package com.civilcode.scenario.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 场景状态DTO
 * 如法庭的实时状况报告，展示场景学习的当前状态
 */
@Data
public class ScenarioStateDto {
    
    /**
     * 会话ID
     */
    private String sessionId;
    
    /**
     * 当前状态名称
     */
    private String currentState;
    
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
     * 状态数据
     */
    private Map<String, Object> stateData;
    
    /**
     * 当前可用的选择项
     */
    private List<Object> availableChoices;
    
    /**
     * 当前场景描述
     */
    private String currentDescription;
    
    /**
     * 当前角色对话
     */
    private List<Map<String, Object>> currentDialogue;
    
    /**
     * 背景信息
     */
    private Map<String, Object> backgroundInfo;
    
    /**
     * 相关法条提示
     */
    private List<String> legalHints;
    
    /**
     * 当前学习目标
     */
    private List<String> currentObjectives;
    
    /**
     * 已完成的目标
     */
    private List<String> completedObjectives;
    
    /**
     * 当前得分
     */
    private Integer currentScore;
    
    /**
     * 正确率
     */
    private Double accuracyRate;
    
    /**
     * 剩余时间（如果有时间限制）
     */
    private Integer remainingTime;
    
    /**
     * 是否可以使用提示
     */
    private Boolean canUseHint;
    
    /**
     * 已使用的提示次数
     */
    private Integer usedHintCount;
    
    /**
     * 最大提示次数
     */
    private Integer maxHintCount;
    
    /**
     * 是否可以撤销上一步
     */
    private Boolean canUndo;
    
    /**
     * 是否可以暂停
     */
    private Boolean canPause;
    
    /**
     * 是否可以重新开始
     */
    private Boolean canRestart;
    
    /**
     * 状态历史
     */
    private List<Map<String, Object>> stateHistory;
    
    /**
     * 用户选择历史
     */
    private List<Map<String, Object>> choiceHistory;
    
    /**
     * 当前环境信息
     */
    private Map<String, Object> environmentInfo;
    
    /**
     * 特殊状态标记
     */
    private List<String> specialFlags;
}