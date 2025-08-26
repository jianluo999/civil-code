package com.civilcode.cases.dto;

import lombok.Builder;
import lombok.Data;
import java.util.Map;

/**
 * 案例统计DTO
 */
@Data
@Builder
public class CaseStatisticsDto {
    private String type;
    private String timeRange;
    private Long totalCases;
    private Map<String, Object> statistics;
}