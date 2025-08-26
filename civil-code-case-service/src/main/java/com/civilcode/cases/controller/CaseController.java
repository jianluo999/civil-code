package com.civilcode.cases.controller;

import com.civilcode.cases.dto.*;
import com.civilcode.cases.entity.LegalCase;
import com.civilcode.cases.service.CaseService;
import com.civilcode.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 案例管理控制器 - 如法官般公正地处理每一个案例
 * 
 * 在这里，每个案例都是法律智慧的结晶，
 * 每次查询都是对正义的追寻，
 * 每个分类都体现着法理的层次之美。
 * 
 * @author 法律美学架构师
 * @since 2024-01-01
 */
@Slf4j
@RestController
@RequestMapping("/api/cases")
@RequiredArgsConstructor
@Tag(name = "案例管理", description = "真实案例的管理和展示，让法理在故事中传承")
public class CaseController {

    private final CaseService caseService;

    /**
     * 获取案例列表 - 如翻阅法典般浏览案例
     */
    @GetMapping
    @Operation(summary = "获取案例列表", description = "分页查询案例，支持多种筛选条件")
    public Result<Page<CaseListDto>> getCases(
            @Parameter(description = "案例类型") @RequestParam(required = false) String caseType,
            @Parameter(description = "法条编号") @RequestParam(required = false) String articleNumber,
            @Parameter(description = "关键词搜索") @RequestParam(required = false) String keyword,
            @Parameter(description = "难度等级") @RequestParam(required = false) String difficultyLevel,
            @Parameter(description = "分页信息") Pageable pageable) {
        
        log.info("查询案例列表 - 类型: {}, 法条: {}, 关键词: {}", caseType, articleNumber, keyword);
        
        CaseQueryDto queryDto = CaseQueryDto.builder()
                .caseType(caseType)
                .articleNumber(articleNumber)
                .keyword(keyword)
                .difficultyLevel(difficultyLevel)
                .build();
                
        Page<CaseListDto> cases = caseService.getCases(queryDto, pageable);
        
        return Result.success("案例列表获取成功，每个案例都是法律智慧的体现", cases);
    }

    /**
     * 获取案例详情 - 如深入研读判决书般详细
     */
    @GetMapping("/{caseId}")
    @Operation(summary = "获取案例详情", description = "获取案例的完整信息，包括判决书、分析等")
    public Result<CaseDetailDto> getCaseDetail(
            @Parameter(description = "案例ID") @PathVariable Long caseId) {
        
        log.info("获取案例详情 - ID: {}", caseId);
        
        CaseDetailDto caseDetail = caseService.getCaseDetail(caseId);
        
        return Result.success("案例详情获取成功，愿这个故事能启发您的法律思考", caseDetail);
    }

    /**
     * 获取案例分类统计 - 如法典目录般清晰分类
     */
    @GetMapping("/categories")
    @Operation(summary = "获取案例分类统计", description = "获取各类案例的数量统计")
    public Result<List<CaseCategoryStatsDto>> getCaseCategories() {
        
        log.info("获取案例分类统计");
        
        List<CaseCategoryStatsDto> categories = caseService.getCaseCategories();
        
        return Result.success("案例分类统计获取成功，法理的分类如星座般有序", categories);
    }

    /**
     * 获取相关案例推荐 - 如法理脉络般关联
     */
    @GetMapping("/{caseId}/related")
    @Operation(summary = "获取相关案例", description = "基于法条、案例类型等推荐相关案例")
    public Result<List<RelatedCaseDto>> getRelatedCases(
            @Parameter(description = "案例ID") @PathVariable Long caseId,
            @Parameter(description = "推荐数量") @RequestParam(defaultValue = "5") Integer limit) {
        
        log.info("获取相关案例推荐 - 案例ID: {}, 数量: {}", caseId, limit);
        
        List<RelatedCaseDto> relatedCases = caseService.getRelatedCases(caseId, limit);
        
        return Result.success("相关案例推荐成功，法理如网络般相互关联", relatedCases);
    }

    /**
     * 案例可视化分析 - 如图表般直观展示
     */
    @GetMapping("/{caseId}/analysis")
    @Operation(summary = "案例可视化分析", description = "生成案例的可视化分析数据")
    public Result<CaseAnalysisDto> getCaseAnalysis(
            @Parameter(description = "案例ID") @PathVariable Long caseId) {
        
        log.info("获取案例可视化分析 - ID: {}", caseId);
        
        CaseAnalysisDto analysis = caseService.getCaseAnalysis(caseId);
        
        return Result.success("案例分析生成成功，让数据诉说法理的故事", analysis);
    }

    /**
     * 搜索案例 - 如在法海中寻找明珠
     */
    @PostMapping("/search")
    @Operation(summary = "智能搜索案例", description = "基于多种条件智能搜索案例")
    public Result<Page<CaseSearchResultDto>> searchCases(
            @Valid @RequestBody CaseSearchDto searchDto,
            Pageable pageable) {
        
        log.info("智能搜索案例 - 搜索条件: {}", searchDto);
        
        Page<CaseSearchResultDto> searchResults = caseService.searchCases(searchDto, pageable);
        
        return Result.success("案例搜索完成，在法理的海洋中为您找到了珍珠", searchResults);
    }

    /**
     * 获取案例时间线 - 如历史长河般展现发展脉络
     */
    @GetMapping("/{caseId}/timeline")
    @Operation(summary = "获取案例时间线", description = "获取案例从起诉到执行的完整时间线")
    public Result<CaseTimelineDto> getCaseTimeline(
            @Parameter(description = "案例ID") @PathVariable Long caseId) {
        
        log.info("获取案例时间线 - ID: {}", caseId);
        
        CaseTimelineDto timeline = caseService.getCaseTimeline(caseId);
        
        return Result.success("案例时间线获取成功，见证正义实现的每一个时刻", timeline);
    }

    /**
     * 获取案例统计数据 - 如法理大数据般洞察
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取案例统计数据", description = "获取案例的各种统计分析数据")
    public Result<CaseStatisticsDto> getCaseStatistics(
            @Parameter(description = "统计类型") @RequestParam(defaultValue = "overview") String type,
            @Parameter(description = "时间范围") @RequestParam(required = false) String timeRange) {
        
        log.info("获取案例统计数据 - 类型: {}, 时间范围: {}", type, timeRange);
        
        CaseStatisticsDto statistics = caseService.getCaseStatistics(type, timeRange);
        
        return Result.success("案例统计数据获取成功，数字背后是法理的智慧", statistics);
    }

    /**
     * 上传案例多媒体文件 - 如为案例添加生动的注解
     */
    @PostMapping("/{caseId}/media")
    @Operation(summary = "上传案例多媒体", description = "为案例上传图片、视频等多媒体文件")
    public Result<CaseMediaDto> uploadCaseMedia(
            @Parameter(description = "案例ID") @PathVariable Long caseId,
            @Parameter(description = "媒体文件") @RequestParam("file") MultipartFile file,
            @Parameter(description = "媒体类型") @RequestParam String mediaType,
            @Parameter(description = "媒体描述") @RequestParam(required = false) String description) {
        
        log.info("上传案例多媒体 - 案例ID: {}, 文件名: {}, 类型: {}", 
                caseId, file.getOriginalFilename(), mediaType);
        
        CaseMediaDto media = caseService.uploadCaseMedia(caseId, file, mediaType, description);
        
        return Result.success("多媒体上传成功，为案例增添了生动的色彩", media);
    }

    /**
     * 获取案例学习建议 - 如法理导师般指导
     */
    @GetMapping("/{caseId}/learning-suggestions")
    @Operation(summary = "获取案例学习建议", description = "基于用户水平和案例特点生成学习建议")
    public Result<CaseLearningDto> getCaseLearningAdvice(
            @Parameter(description = "案例ID") @PathVariable Long caseId,
            @Parameter(description = "用户ID") @RequestParam(required = false) Long userId) {
        
        log.info("获取案例学习建议 - 案例ID: {}, 用户ID: {}", caseId, userId);
        
        CaseLearningDto learningAdvice = caseService.getCaseLearningAdvice(caseId, userId);
        
        return Result.success("学习建议生成成功，愿这些指导助您深入理解法理", learningAdvice);
    }

    /**
     * 比较案例 - 如对比判例般深入分析
     */
    @PostMapping("/compare")
    @Operation(summary = "比较案例", description = "对比分析多个案例的异同点")
    public Result<CaseComparisonDto> compareCases(
            @Valid @RequestBody CaseCompareRequestDto compareRequest) {
        
        log.info("比较案例 - 案例1 ID: {}, 案例2 ID: {}", compareRequest.getCaseId1(), compareRequest.getCaseId2());
        
        CaseComparisonDto comparison = caseService.compareCases(compareRequest);
        
        return Result.success("案例比较完成，在对比中发现法理的精妙", comparison);
    }
}