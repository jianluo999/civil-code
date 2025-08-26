package com.civilcode.cases.dto;

import lombok.Data;

/**
 * 案例创建DTO
 */
@Data
public class CaseCreateDto {
    private String title;
    private String caseType;
    private String summary;
}