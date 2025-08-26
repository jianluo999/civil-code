package com.civilcode.cases.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 案例查询DTO - 如法律检索般精准定位
 * 
 * 通过多维度的查询条件，
 * 在浩瀚的案例海洋中，
 * 精准找到所需的法律智慧。
 * 
 * @author 法律美学架构师
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "案例查询条件")
public class CaseQueryDto {

    @Schema(description = "案例类型", example = "物权纠纷")
    private String caseType;

    @Schema(description = "法条编号", example = "第275条")
    private String articleNumber;

    @Schema(description = "关键词搜索", example = "停车位")
    private String keyword;

    @Schema(description = "难度等级", example = "中级", allowableValues = {"初级", "中级", "高级", "专家"})
    private String difficultyLevel;

    @Schema(description = "案例标签")
    private List<String> tags;

    @Schema(description = "当事人类型", example = "个人")
    private String partyType;

    @Schema(description = "判决结果类型", example = "支持")
    private String judgmentType;

    @Schema(description = "判决日期开始")
    private LocalDateTime judgmentDateStart;

    @Schema(description = "判决日期结束")
    private LocalDateTime judgmentDateEnd;

    @Schema(description = "案例状态", example = "已发布")
    private String status;

    @Schema(description = "是否有多媒体", example = "true")
    private Boolean hasMultimedia;

    @Schema(description = "最小评分", example = "4.0")
    private Double minRating;

    @Schema(description = "最小浏览次数", example = "100")
    private Integer minViewCount;

    @Schema(description = "排序字段", example = "judgmentDate", 
            allowableValues = {"judgmentDate", "createdAt", "viewCount", "rating", "favoriteCount"})
    private String sortBy;

    @Schema(description = "排序方向", example = "DESC", allowableValues = {"ASC", "DESC"})
    private String sortDirection;

    @Schema(description = "地区", example = "北京市")
    private String region;

    @Schema(description = "法院级别", example = "中级人民法院")
    private String courtLevel;

    @Schema(description = "案例来源", example = "最高人民法院")
    private String source;

    @Schema(description = "是否为典型案例", example = "true")
    private Boolean isTypical;

    @Schema(description = "是否为指导性案例", example = "false")
    private Boolean isGuidance;
}