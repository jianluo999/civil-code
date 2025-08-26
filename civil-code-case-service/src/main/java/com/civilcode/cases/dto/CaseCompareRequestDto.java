package com.civilcode.cases.dto;

import lombok.Data;

/**
 * 案例比较请求DTO
 */
@Data
public class CaseCompareRequestDto {
    private Long caseId1;
    private Long caseId2;
    private String compareType;
}