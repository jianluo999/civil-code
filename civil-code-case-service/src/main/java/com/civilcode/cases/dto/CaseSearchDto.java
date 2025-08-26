package com.civilcode.cases.dto;

import lombok.Data;

/**
 * 案例搜索DTO
 */
@Data
public class CaseSearchDto {
    
    /**
     * 搜索关键词
     */
    private String keyword;
    
    /**
     * 案例类型
     */
    private String caseType;
    
    /**
     * 法条范围
     */
    private String articleRange;
    
    /**
     * 难度级别
     */
    private String difficultyLevel;
}