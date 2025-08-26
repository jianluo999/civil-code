package com.civilcode.cases.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 案例学习建议DTO
 */
@Data
@Builder
public class CaseLearningDto {
    private Long caseId;
    private Long userId;
    private String learningAdvice;
    private String difficulty;
}