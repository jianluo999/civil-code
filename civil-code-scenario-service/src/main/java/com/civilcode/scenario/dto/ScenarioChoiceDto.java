package com.civilcode.scenario.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 场景选择DTO
 * 如剧本中的选择分支，每一个决定都影响着故事的走向
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class ScenarioChoiceDto {
    
    /**
     * 选择ID
     */
    private Long id;
    
    /**
     * 场景ID
     */
    @NotNull(message = "场景ID不能为空")
    private Long scenarioId;
    
    /**
     * 选择编码
     */
    @NotBlank(message = "选择编码不能为空")
    private String choiceCode;
    
    /**
     * 选择文本
     */
    @NotBlank(message = "选择文本不能为空")
    private String choiceText;
    
    /**
     * 选择描述
     */
    private String description;
    
    /**
     * 选择类型
     */
    @NotBlank(message = "选择类型不能为空")
    private String choiceType;
    
    /**
     * 选择顺序
     */
    @NotNull(message = "选择顺序不能为空")
    private Integer sortOrder;
    
    /**
     * 是否正确选择
     */
    private Boolean isCorrect;
    
    /**
     * 选择权重
     */
    private Integer weight;
    
    /**
     * 法律依据
     */
    private String legalBasis;
    
    /**
     * 相关法条
     */
    private List<String> relatedArticles;
    
    /**
     * 选择条件
     */
    private Map<String, Object> conditions;
    
    /**
     * 选择结果
     */
    private List<ChoiceResultDto> results;
    
    /**
     * 下一步场景ID
     */
    private Long nextScenarioId;
    
    /**
     * 下一步状态
     */
    private String nextState;
    
    /**
     * 是否可用
     */
    private Boolean available;
    
    /**
     * 提示信息
     */
    private String hint;
    
    /**
     * 解释说明
     */
    private String explanation;
    
    /**
     * 选择统计
     */
    private Long selectionCount;
    
    /**
     * 选择率
     */
    private Double selectionRate;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}