package com.civilcode.cases.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 案例列表DTO - 如法典目录般简洁明了
 * 
 * 每个案例都是法律智慧的结晶，
 * 在列表中展现其核心要素，
 * 如星辰般点亮法理的夜空。
 * 
 * @author 法律美学架构师
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "案例列表信息")
public class CaseListDto {

    @Schema(description = "案例ID", example = "1")
    private Long id;

    @Schema(description = "案例编号", example = "CASE-2024-001")
    private String caseNumber;

    @Schema(description = "案例标题", example = "小区停车位归属纠纷案")
    private String title;

    @Schema(description = "案例类型", example = "物权纠纷")
    private String caseType;

    @Schema(description = "案例摘要", example = "业主与物业公司就小区停车位归属产生争议...")
    private String summary;

    @Schema(description = "涉及法条", example = "[\"第275条\", \"第276条\"]")
    private List<String> relatedArticles;

    @Schema(description = "当事人信息")
    private CasePartyDto parties;

    @Schema(description = "判决结果", example = "支持原告诉讼请求")
    private String judgmentResult;

    @Schema(description = "案例难度等级", example = "中级", allowableValues = {"初级", "中级", "高级", "专家"})
    private String difficultyLevel;

    @Schema(description = "案例标签")
    private List<String> tags;

    @Schema(description = "判决日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime judgmentDate;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    @Schema(description = "案例状态", example = "已发布", allowableValues = {"草稿", "审核中", "已发布", "已下架"})
    private String status;

    @Schema(description = "浏览次数", example = "1250")
    private Integer viewCount;

    @Schema(description = "收藏次数", example = "89")
    private Integer favoriteCount;

    @Schema(description = "案例评分", example = "4.5")
    private Double rating;

    @Schema(description = "是否有多媒体内容", example = "true")
    private Boolean hasMultimedia;

    @Schema(description = "缩略图URL", example = "/images/cases/case-001-thumb.jpg")
    private String thumbnailUrl;

    /**
     * 当事人信息内部类
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "当事人信息")
    public static class CasePartyDto {
        
        @Schema(description = "原告", example = "张某")
        private String plaintiff;
        
        @Schema(description = "被告", example = "某物业公司")
        private String defendant;
        
        @Schema(description = "第三人", example = "某开发商")
        private String thirdParty;
    }
}