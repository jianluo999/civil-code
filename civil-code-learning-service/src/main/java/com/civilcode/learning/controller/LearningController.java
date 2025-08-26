package com.civilcode.learning.controller;

import com.civilcode.common.result.Result;
import com.civilcode.learning.dto.LearningRecordDto;
import com.civilcode.learning.service.LearningService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 学习管理控制器
 * 如教育管理系统，为每个学习者提供完整的学习服务
 */
@Slf4j
@RestController
@RequestMapping("/api/learning")
@RequiredArgsConstructor
@Validated
@Tag(name = "学习管理", description = "学习记录、进度跟踪、统计分析等功能")
public class LearningController {
    
    private final LearningService learningService;
    
    /**
     * 开始学习
     * 如入学注册，开启知识获取的旅程
     */
    @PostMapping("/start")
    @Operation(summary = "开始学习", description = "创建新的学习记录，开始学习过程")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS')")
    public Result<LearningRecordDto> startLearning(
            @Parameter(hidden = true) @RequestAttribute("userId") Long userId,
            @RequestParam @NotBlank String contentType,
            @RequestParam @NotNull Long contentId,
            @RequestParam @NotBlank String contentTitle) {
        log.info("开始学习: 用户ID={}, 内容类型={}, 内容ID={}", userId, contentType, contentId);
        
        LearningRecordDto record = learningService.startLearning(userId, contentType, contentId, contentTitle);
        
        return Result.success("学习开始成功，祝您学习愉快！", record);
    }
    
    /**
     * 更新学习进度
     * 如学习日志，记录知识积累的过程
     */
    @PutMapping("/{recordId}/progress")
    @Operation(summary = "更新学习进度", description = "更新学习记录的进度信息")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS')")
    public Result<LearningRecordDto> updateProgress(
            @PathVariable @NotNull Long recordId,
            @RequestParam @NotNull Integer progress,
            @RequestParam(defaultValue = "0") Integer studyDuration,
            @RequestBody(required = false) Map<String, Object> learningData) {
        log.info("更新学习进度: 记录ID={}, 进度={}", recordId, progress);
        
        LearningRecordDto record = learningService.updateProgress(recordId, progress, studyDuration, learningData);
        
        return Result.success("学习进度更新成功", record);
    }
    
    /**
     * 完成学习
     * 如毕业典礼，标志着学习阶段的完成
     */
    @PutMapping("/{recordId}/complete")
    @Operation(summary = "完成学习", description = "标记学习记录为已完成状态")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS')")
    public Result<LearningRecordDto> completeLearning(
            @PathVariable @NotNull Long recordId,
            @RequestParam(defaultValue = "0") Integer score,
            @RequestParam(defaultValue = "0.0") Double accuracy,
            @RequestParam(required = false) String notes) {
        log.info("完成学习: 记录ID={}, 得分={}", recordId, score);
        
        LearningRecordDto record = learningService.completeLearning(recordId, score, accuracy, notes);
        
        return Result.success("恭喜您完成学习！", record);
    }
    
    /**
     * 暂停学习
     * 如课间休息，暂时中断学习过程
     */
    @PutMapping("/{recordId}/pause")
    @Operation(summary = "暂停学习", description = "暂停当前的学习过程")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS')")
    public Result<LearningRecordDto> pauseLearning(@PathVariable @NotNull Long recordId) {
        log.info("暂停学习: 记录ID={}", recordId);
        
        LearningRecordDto record = learningService.pauseLearning(recordId);
        
        return Result.success("学习已暂停", record);
    }
    
    /**
     * 恢复学习
     * 如重新上课，继续中断的学习过程
     */
    @PutMapping("/{recordId}/resume")
    @Operation(summary = "恢复学习", description = "恢复暂停的学习过程")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS')")
    public Result<LearningRecordDto> resumeLearning(@PathVariable @NotNull Long recordId) {
        log.info("恢复学习: 记录ID={}", recordId);
        
        LearningRecordDto record = learningService.resumeLearning(recordId);
        
        return Result.success("学习已恢复", record);
    }
    
    /**
     * 放弃学习
     * 如退学申请，终止学习过程
     */
    @PutMapping("/{recordId}/abandon")
    @Operation(summary = "放弃学习", description = "放弃当前的学习过程")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS')")
    public Result<Void> abandonLearning(@PathVariable @NotNull Long recordId) {
        log.info("放弃学习: 记录ID={}", recordId);
        
        learningService.abandonLearning(recordId);
        
        return Result.success("学习已放弃", null);
    }
    
    /**
     * 获取学习记录详情
     * 如查阅学籍档案
     */
    @GetMapping("/{recordId}")
    @Operation(summary = "获取学习记录详情", description = "根据ID获取学习记录的详细信息")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS')")
    public Result<LearningRecordDto> getLearningRecord(@PathVariable @NotNull Long recordId) {
        log.info("获取学习记录详情: 记录ID={}", recordId);
        
        LearningRecordDto record = learningService.findById(recordId)
            .orElseThrow(() -> new RuntimeException("学习记录不存在"));
        
        return Result.success(record);
    }
    
    /**
     * 获取用户学习记录列表
     * 如查看个人学习档案
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "获取用户学习记录", description = "分页获取指定用户的学习记录")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS') or #userId == authentication.principal.id")
    public Result<Page<LearningRecordDto>> getUserLearningRecords(
            @PathVariable @NotNull Long userId,
            @PageableDefault(size = 20) Pageable pageable) {
        log.info("获取用户学习记录: 用户ID={}", userId);
        
        Page<LearningRecordDto> records = learningService.findByUserId(userId, pageable);
        
        return Result.success(records);
    }
    
    /**
     * 获取当前用户学习记录
     * 如查看个人学习档案
     */
    @GetMapping("/my-records")
    @Operation(summary = "获取当前用户学习记录", description = "分页获取当前登录用户的学习记录")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS')")
    public Result<Page<LearningRecordDto>> getMyLearningRecords(
            @Parameter(hidden = true) @RequestAttribute("userId") Long userId,
            @PageableDefault(size = 20) Pageable pageable) {
        log.info("获取当前用户学习记录: 用户ID={}", userId);
        
        Page<LearningRecordDto> records = learningService.findByUserId(userId, pageable);
        
        return Result.success(records);
    }
    
    /**
     * 获取用户特定内容类型的学习记录
     * 如查看某门课程的学习情况
     */
    @GetMapping("/user/{userId}/content/{contentType}")
    @Operation(summary = "获取用户特定内容的学习记录", description = "获取用户在特定内容类型下的学习记录")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS') or #userId == authentication.principal.id")
    public Result<List<LearningRecordDto>> getUserContentLearningRecords(
            @PathVariable @NotNull Long userId,
            @PathVariable @NotBlank String contentType) {
        log.info("获取用户特定内容学习记录: 用户ID={}, 内容类型={}", userId, contentType);
        
        List<LearningRecordDto> records = learningService.findByUserIdAndContentType(userId, contentType);
        
        return Result.success(records);
    }
    
    /**
     * 获取用户正在进行的学习
     * 如查看当前课程表
     */
    @GetMapping("/user/{userId}/active")
    @Operation(summary = "获取用户正在进行的学习", description = "获取用户当前正在进行的学习记录")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS') or #userId == authentication.principal.id")
    public Result<List<LearningRecordDto>> getUserActiveLearning(@PathVariable @NotNull Long userId) {
        log.info("获取用户正在进行的学习: 用户ID={}", userId);
        
        List<LearningRecordDto> records = learningService.findActiveByUserId(userId);
        
        return Result.success(records);
    }
    
    /**
     * 获取用户已完成的学习
     * 如查看毕业证书
     */
    @GetMapping("/user/{userId}/completed")
    @Operation(summary = "获取用户已完成的学习", description = "获取用户已完成的学习记录")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS') or #userId == authentication.principal.id")
    public Result<List<LearningRecordDto>> getUserCompletedLearning(@PathVariable @NotNull Long userId) {
        log.info("获取用户已完成的学习: 用户ID={}", userId);
        
        List<LearningRecordDto> records = learningService.findCompletedByUserId(userId);
        
        return Result.success(records);
    }
    
    /**
     * 获取用户学习统计
     * 如成绩单，展示学习成果
     */
    @GetMapping("/user/{userId}/statistics")
    @Operation(summary = "获取用户学习统计", description = "获取用户的学习统计数据")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS') or #userId == authentication.principal.id")
    public Result<Map<String, Object>> getUserLearningStatistics(@PathVariable @NotNull Long userId) {
        log.info("获取用户学习统计: 用户ID={}", userId);
        
        Map<String, Object> statistics = learningService.getUserLearningStatistics(userId);
        
        return Result.success(statistics);
    }
    
    /**
     * 获取用户学习概览
     * 如学习仪表盘，一目了然的进度展示
     */
    @GetMapping("/user/{userId}/overview")
    @Operation(summary = "获取用户学习概览", description = "获取用户学习的概览信息")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS') or #userId == authentication.principal.id")
    public Result<Map<String, Object>> getUserLearningOverview(@PathVariable @NotNull Long userId) {
        log.info("获取用户学习概览: 用户ID={}", userId);
        
        Map<String, Object> overview = learningService.getUserLearningOverview(userId);
        
        return Result.success(overview);
    }
    
    /**
     * 获取用户学习时长统计
     * 如学时统计，记录投入的时间
     */
    @GetMapping("/user/{userId}/study-time")
    @Operation(summary = "获取用户学习时长统计", description = "获取用户在指定时间段的学习时长统计")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS') or #userId == authentication.principal.id")
    public Result<Map<String, Object>> getUserStudyTimeStatistics(
            @PathVariable @NotNull Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        log.info("获取用户学习时长统计: 用户ID={}, 开始日期={}, 结束日期={}", userId, startDate, endDate);
        
        Map<String, Object> timeStats = learningService.getUserStudyTimeStatistics(userId, startDate, endDate);
        
        return Result.success(timeStats);
    }
    
    /**
     * 获取用户成绩分析
     * 如成绩分析报告，了解学习效果
     */
    @GetMapping("/user/{userId}/score-analysis")
    @Operation(summary = "获取用户成绩分析", description = "获取用户的成绩分析数据")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS') or #userId == authentication.principal.id")
    public Result<Map<String, Object>> getUserScoreAnalysis(@PathVariable @NotNull Long userId) {
        log.info("获取用户成绩分析: 用户ID={}", userId);
        
        Map<String, Object> scoreAnalysis = learningService.getUserScoreAnalysis(userId);
        
        return Result.success(scoreAnalysis);
    }
    
    /**
     * 获取用户学习建议
     * 如学习指导，提供个性化建议
     */
    @GetMapping("/user/{userId}/recommendations")
    @Operation(summary = "获取用户学习建议", description = "获取基于用户学习情况的个性化建议")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS') or #userId == authentication.principal.id")
    public Result<List<String>> getUserLearningRecommendations(@PathVariable @NotNull Long userId) {
        log.info("获取用户学习建议: 用户ID={}", userId);
        
        List<String> recommendations = learningService.getUserLearningRecommendations(userId);
        
        return Result.success(recommendations);
    }
    
    /**
     * 获取热门学习内容
     * 如热门课程排行榜
     */
    @GetMapping("/popular-content")
    @Operation(summary = "获取热门学习内容", description = "获取指定类型的热门学习内容")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS')")
    public Result<List<Map<String, Object>>> getPopularContent(
            @RequestParam @NotBlank String contentType,
            @RequestParam(defaultValue = "10") int limit) {
        log.info("获取热门学习内容: 内容类型={}, 限制数量={}", contentType, limit);
        
        List<Map<String, Object>> popularContent = learningService.getPopularContent(contentType, limit);
        
        return Result.success(popularContent);
    }
    
    /**
     * 获取学习排行榜
     * 如学霸榜，激励学习积极性
     */
    @GetMapping("/leaderboard")
    @Operation(summary = "获取学习排行榜", description = "获取指定周期的学习排行榜")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS')")
    public Result<List<Map<String, Object>>> getLearningLeaderboard(
            @RequestParam(defaultValue = "week") String period,
            @RequestParam(defaultValue = "10") int limit) {
        log.info("获取学习排行榜: 周期={}, 限制数量={}", period, limit);
        
        List<Map<String, Object>> leaderboard = learningService.getLearningLeaderboard(period, limit);
        
        return Result.success(leaderboard);
    }
    
    /**
     * 搜索学习记录
     * 如档案检索，快速找到相关记录
     */
    @GetMapping("/search")
    @Operation(summary = "搜索学习记录", description = "根据关键词搜索学习记录")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS')")
    public Result<Page<LearningRecordDto>> searchLearningRecords(
            @RequestParam @NotBlank String keyword,
            @PageableDefault(size = 20) Pageable pageable) {
        log.info("搜索学习记录: 关键词={}", keyword);
        
        Page<LearningRecordDto> records = learningService.searchLearningRecords(keyword, pageable);
        
        return Result.success(records);
    }
    
    /**
     * 导出学习报告
     * 如学习证明，生成正式的学习报告
     */
    @GetMapping("/user/{userId}/export-report")
    @Operation(summary = "导出学习报告", description = "导出用户指定时间段的学习报告")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS') or #userId == authentication.principal.id")
    public Result<byte[]> exportLearningReport(
            @PathVariable @NotNull Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        log.info("导出学习报告: 用户ID={}, 开始日期={}, 结束日期={}", userId, startDate, endDate);
        
        byte[] reportData = learningService.exportLearningReport(userId, startDate, endDate);
        
        return Result.success(reportData, "学习报告导出成功");
    }
    
    /**
     * 批量导入学习记录
     * 如成绩录入，批量处理学习数据
     */
    @PostMapping("/batch-import")
    @Operation(summary = "批量导入学习记录", description = "批量导入学习记录数据")
    @PreAuthorize("hasAuthority('SYSTEM:LEARNING:IMPORT')")
    public Result<List<LearningRecordDto>> batchImportRecords(@Valid @RequestBody List<LearningRecordDto> records) {
        log.info("批量导入学习记录: 数量={}", records.size());
        
        List<LearningRecordDto> importedRecords = learningService.batchImportRecords(records);
        
        return Result.success(importedRecords, "学习记录批量导入成功");
    }
    
    /**
     * 删除学习记录
     * 如档案销毁，清除学习痕迹
     */
    @DeleteMapping("/{recordId}")
    @Operation(summary = "删除学习记录", description = "删除指定的学习记录")
    @PreAuthorize("hasAuthority('SYSTEM:LEARNING:DELETE')")
    public Result<Void> deleteLearningRecord(@PathVariable @NotNull Long recordId) {
        log.info("删除学习记录: 记录ID={}", recordId);
        
        learningService.deleteLearningRecord(recordId);
        
        return Result.success(null, "学习记录删除成功");
    }
    
    /**
     * 获取系统学习统计
     * 如教育统计，了解整体学习情况
     */
    @GetMapping("/system/statistics")
    @Operation(summary = "获取系统学习统计", description = "获取系统整体的学习统计数据")
    @PreAuthorize("hasAuthority('SYSTEM:LEARNING:VIEW')")
    public Result<Map<String, Object>> getSystemLearningStatistics() {
        log.info("获取系统学习统计");
        
        Map<String, Object> systemStats = learningService.getSystemLearningStatistics();
        
        return Result.success(systemStats);
    }
}