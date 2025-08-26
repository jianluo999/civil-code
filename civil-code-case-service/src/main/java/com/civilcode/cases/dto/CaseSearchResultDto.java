package com.civilcode.cases.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 案例搜索结果DTO
 */
@Data
@Builder
public class CaseSearchResultDto {
    
    /**
     * 案例ID
     */
    private Long id;
    
    /**
     * 案例标题
     */
    private String title;
    
    /**
     * 案例类型
     */
    private String caseType;
    
    /**
     * 匹配度
     */
    private Double matchScore;
    
    /**
     * 相关法条
     */
    private List<String> relatedArticles;
    
    /**
     * 判决时间
     */
    private LocalDateTime judgmentDate;
    
    /**
     * 高亮片段
     */
    private List<String> highlights;
}