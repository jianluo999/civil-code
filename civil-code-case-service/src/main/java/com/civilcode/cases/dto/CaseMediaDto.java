package com.civilcode.cases.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 案例媒体DTO
 */
@Data
@Builder
public class CaseMediaDto {
    private Long id;
    private Long caseId;
    private String mediaType;
    private String fileName;
    private Long fileSize;
    private String description;
    private LocalDateTime uploadTime;
}