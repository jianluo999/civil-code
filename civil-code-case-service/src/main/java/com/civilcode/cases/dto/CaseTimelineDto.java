package com.civilcode.cases.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 案例时间轴DTO
 */
@Data
@Builder
public class CaseTimelineDto {
    private Long caseId;
    private List<TimelineEvent> events;
    
    @Data
    @Builder
    public static class TimelineEvent {
        private String eventType;
        private String description;
        private LocalDateTime eventTime;
    }
}