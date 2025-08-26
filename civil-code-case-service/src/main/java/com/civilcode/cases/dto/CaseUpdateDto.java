package com.civilcode.cases.dto;

import lombok.Data;

/**
 * 案例更新DTO
 */
@Data
public class CaseUpdateDto {
    private String title;
    private String caseType;
    private String summary;
}