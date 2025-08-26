package com.civilcode.cases.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 案例比较结果DTO
 */
@Data
@Builder
public class CaseComparisonDto {
    private Long caseId1;
    private Long caseId2;
    private Double similarity;
    private String comparisonResult;
}