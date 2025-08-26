package com.civilcode.cases.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 相关案例DTO
 */
@Data
@Builder
public class RelatedCaseDto {
    
    /**
     * 案例ID
     */
    private Long id;
    
    /**
     * 案例标题
     */
    private String title;
    
    /**
     * 相似度
     */
    private Double similarity;
    
    /**
     * 案例类型
     */
    private String caseType;
    
    /**
     * 推荐原因
     */
    private String reason;
}