package com.civilcode.cases.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 案例分类统计DTO - 如法典目录的统计信息
 * 
 * 展现各类案例的分布情况，
 * 如星座图般清晰地显示，
 * 法理世界的结构之美。
 * 
 * @author 法律美学架构师
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "案例分类统计信息")
public class CaseCategoryStatsDto {

    @Schema(description = "分类名称", example = "物权纠纷")
    private String category;

    @Schema(description = "案例数量", example = "1250")
    private Integer count;

    @Schema(description = "占比百分比", example = "25.5")
    private Double percentage;

    @Schema(description = "分类描述", example = "涉及物权确认、物权保护等纠纷")
    private String description;

    @Schema(description = "分类图标", example = "🏠")
    private String icon;

    @Schema(description = "分类颜色", example = "#3b82f6")
    private String color;

    @Schema(description = "趋势变化", example = "上升", allowableValues = {"上升", "下降", "持平"})
    private String trend;

    @Schema(description = "月增长率", example = "5.2")
    private Double monthlyGrowthRate;
}