package com.civilcode.scenario.controller;

import com.civilcode.common.result.Result;
import com.civilcode.scenario.dto.*;
import com.civilcode.scenario.entity.Scenario;
import com.civilcode.scenario.entity.ScenarioSession;
import com.civilcode.scenario.repository.ScenarioSessionRepository;
import com.civilcode.scenario.service.ScenarioInteractionService;
import com.civilcode.scenario.service.ScenarioStateMachine;
import com.civilcode.scenario.service.ScenarioTriggerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * 场景管理控制器
 * 如法律剧场的导演，精心编排每一个生活法律场景
 */
@Slf4j
@RestController
@RequestMapping("/api/scenarios")
@RequiredArgsConstructor
@Validated
@Tag(name = "场景管理", description = "法律场景体验、互动学习等功能")
public class ScenarioController {
    
    private final ScenarioInteractionService scenarioInteractionService;
    private final ScenarioStateMachine scenarioStateMachine;
    private final ScenarioTriggerService scenarioTriggerService;
    private final ScenarioSessionRepository scenarioSessionRepository;
    
    /**
     * 获取场景列表
     * 如查看剧场节目单
     */
    @GetMapping
    @Operation(summary = "获取场景列表", description = "分页获取法律场景列表")
    public Result<Page<ScenarioDto>> getScenarios(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "updateTime") String sort,
            @RequestParam(defaultValue = "desc") String order) {
        log.info("获取场景列表: page={}, size={}, category={}, keyword={}, sort={}, order={}", 
                page, size, category, keyword, sort, order);
        
        // 创建分页参数
        Pageable pageable = org.springframework.data.domain.PageRequest.of(
            page - 1, size, 
            "desc".equals(order) ? 
                org.springframework.data.domain.Sort.by(sort).descending() : 
                org.springframework.data.domain.Sort.by(sort).ascending()
        );
        
        Page<ScenarioDto> scenarios;
        if (keyword != null && !keyword.trim().isEmpty()) {
            // 如果有关键词，使用搜索功能
            scenarios = scenarioInteractionService.searchScenarios(keyword, category, null, pageable);
        } else {
            // 否则获取所有场景
            scenarios = scenarioInteractionService.getAllScenarios(category, pageable);
        }
        
        return Result.success(scenarios);
    }

    /**
     * 开始场景体验
     * 如进入法律剧场，开始沉浸式学习
     */
    @PostMapping("/{scenarioId}/start")
    @Operation(summary = "开始场景体验", description = "为用户启动指定的法律场景体验")
    public Result<ScenarioSessionDto> startScenario(
            @Parameter(hidden = true) @RequestAttribute(value = "userId", required = false) String userId,
            @PathVariable @NotNull String scenarioId) {
        log.info("开始场景体验: 用户ID={}, 场景ID={}", userId, scenarioId);
        
        // 如果没有用户ID，使用默认值
        if (userId == null) {
            userId = "anonymous-" + System.currentTimeMillis();
        }
        
        ScenarioSessionDto session = scenarioInteractionService.startScenarioSession(userId, scenarioId);
        
        return Result.success("场景体验开始，欢迎进入法律世界！", session);
    }
    
    /**
     * 处理用户选择
     * 如在法庭上做出关键决定
     */
    @PostMapping("/sessions/{sessionId}/choice")
    @Operation(summary = "处理用户选择", description = "处理用户在场景中的选择并推进场景")
    public Result<ScenarioSessionDto> makeChoice(
            @PathVariable @NotNull String sessionId,
            @RequestParam @NotNull String choiceId,
            @RequestBody(required = false) Map<String, Object> additionalData) {
        log.info("处理用户选择: 会话ID={}, 选择ID={}", sessionId, choiceId);
        
        ScenarioSessionDto session = scenarioInteractionService.processUserChoice(sessionId, choiceId, additionalData);
        
        return Result.success("选择已处理，场景继续推进", session);
    }
    
    /**
     * 获取场景状态
     * 如查看当前剧情进展
     */
    @GetMapping("/sessions/{sessionId}/state")
    @Operation(summary = "获取场景状态", description = "获取场景会话的当前状态")
    public Result<ScenarioStateDto> getScenarioState(@PathVariable @NotNull String sessionId) {
        log.info("获取场景状态: 会话ID={}", sessionId);
        
        ScenarioSession session = scenarioSessionRepository.findById(sessionId)
            .orElseThrow(() -> new RuntimeException("场景会话不存在"));
        
        ScenarioStateDto state = scenarioStateMachine.getCurrentState(session);
        
        return Result.success(state);
    }
    
    /**
     * 获取场景详情
     * 如查看剧本简介
     */
    @GetMapping("/{scenarioId}")
    @Operation(summary = "获取场景详情", description = "获取指定场景的详细信息")
    public Result<ScenarioDto> getScenarioDetails(@PathVariable @NotNull String scenarioId) {
        log.info("获取场景详情: 场景ID={}", scenarioId);
        
        ScenarioDto scenario = scenarioInteractionService.getScenarioDetails(scenarioId);
        
        return Result.success(scenario);
    }
    
    /**
     * 搜索场景
     * 如在剧目库中查找
     */
    @GetMapping("/search")
    @Operation(summary = "搜索场景", description = "根据关键词搜索法律场景")
    public Result<Page<ScenarioDto>> searchScenarios(
            @RequestParam String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String difficulty,
            @PageableDefault(size = 20) Pageable pageable) {
        log.info("搜索场景: 关键词={}, 分类={}, 难度={}", keyword, category, difficulty);
        
        Page<ScenarioDto> scenarios = scenarioInteractionService.searchScenarios(keyword, category, difficulty, pageable);
        
        return Result.success(scenarios);
    }
    
    /**
     * 获取热门场景
     * 如查看剧场热门剧目
     */
    @GetMapping("/popular")
    @Operation(summary = "获取热门场景", description = "获取最受欢迎的法律场景")
    public Result<List<ScenarioDto>> getPopularScenarios(
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "week") String period) {
        log.info("获取热门场景: 限制数量={}, 周期={}", limit, period);
        
        List<ScenarioDto> scenarios = scenarioInteractionService.getPopularScenarios(limit, period);
        
        return Result.success(scenarios);
    }
    
    /**
     * 获取场景分类统计
     * 如查看剧目库的分类分布
     */
    @GetMapping("/categories")
    @Operation(summary = "获取场景分类统计", description = "获取各类场景的数量统计")
    public Result<List<Map<String, Object>>> getScenarioCategories() {
        log.info("获取场景分类统计");
        
        // TODO: 实现分类统计逻辑
        List<Map<String, Object>> categories = scenarioInteractionService.getScenarioCategories();
        
        return Result.success(categories);
    }
    
    /**
     * 转换Scenario为ScenarioDto
     */
    private ScenarioDto convertToScenarioDto(Scenario scenario) {
        ScenarioDto dto = new ScenarioDto();
        dto.setId(scenario.getId());
        dto.setCode(scenario.getCode());
        dto.setTitle(scenario.getTitle());
        dto.setDescription(scenario.getDescription());
        dto.setCategory(scenario.getCategory().name());
        dto.setDifficultyLevel(scenario.getDifficultyLevel().name());
        dto.setEstimatedDuration(scenario.getEstimatedDuration());
        dto.setCreatedAt(scenario.getCreatedAt());
        dto.setUpdatedAt(scenario.getUpdatedAt());
        return dto;
    }
}