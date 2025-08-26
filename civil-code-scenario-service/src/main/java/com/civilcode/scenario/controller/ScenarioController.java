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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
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
     * 开始场景体验
     * 如进入法律剧场，开始沉浸式学习
     */
    @PostMapping("/{scenarioId}/start")
    @Operation(summary = "开始场景体验", description = "为用户启动指定的法律场景体验")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS')")
    public Result<ScenarioSessionDto> startScenario(
            @Parameter(hidden = true) @RequestAttribute("userId") Long userId,
            @PathVariable @NotNull String scenarioId) {
        log.info("开始场景体验: 用户ID={}, 场景ID={}", userId, scenarioId);
        
        ScenarioSessionDto session = scenarioInteractionService.startScenarioSession(String.valueOf(userId), scenarioId);
        
        return Result.success("场景体验开始，欢迎进入法律世界！", session);
    }
    
    /**
     * 处理用户选择
     * 如在法庭上做出关键决定
     */
    @PostMapping("/sessions/{sessionId}/choice")
    @Operation(summary = "处理用户选择", description = "处理用户在场景中的选择并推进场景")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS')")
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
    @PreAuthorize("hasAuthority('LEARNING:ACCESS')")
    public Result<ScenarioStateDto> getScenarioState(@PathVariable @NotNull String sessionId) {
        log.info("获取场景状态: 会话ID={}", sessionId);
        
        ScenarioSession session = scenarioSessionRepository.findById(sessionId)
            .orElseThrow(() -> new RuntimeException("场景会话不存在"));
        
        ScenarioStateDto state = scenarioStateMachine.getCurrentState(session);
        
        return Result.success(state);
    }
    
    /**
     * 暂停场景
     * 如剧场中场休息
     */
    @PostMapping("/sessions/{sessionId}/pause")
    @Operation(summary = "暂停场景", description = "暂停当前的场景体验")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS')")
    public Result<ScenarioSessionDto> pauseScenario(@PathVariable @NotNull String sessionId) {
        log.info("暂停场景: 会话ID={}", sessionId);
        
        ScenarioSessionDto session = scenarioInteractionService.pauseScenarioSession(sessionId);
        
        return Result.success("场景已暂停", session);
    }
    
    /**
     * 恢复场景
     * 如剧场重新开演
     */
    @PostMapping("/sessions/{sessionId}/resume")
    @Operation(summary = "恢复场景", description = "恢复暂停的场景体验")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS')")
    public Result<ScenarioSessionDto> resumeScenario(@PathVariable @NotNull String sessionId) {
        log.info("恢复场景: 会话ID={}", sessionId);
        
        ScenarioSessionDto session = scenarioInteractionService.resumeScenarioSession(sessionId);
        
        return Result.success("场景已恢复", session);
    }
    
    /**
     * 完成场景
     * 如剧终谢幕
     */
    @PostMapping("/sessions/{sessionId}/complete")
    @Operation(summary = "完成场景", description = "标记场景体验为已完成")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS')")
    public Result<ScenarioSessionDto> completeScenario(
            @PathVariable @NotNull String sessionId,
            @RequestParam(defaultValue = "0") Integer finalScore,
            @RequestBody(required = false) Map<String, Object> completionData) {
        log.info("完成场景: 会话ID={}, 最终得分={}", sessionId, finalScore);
        
        ScenarioSessionDto session = scenarioInteractionService.completeScenarioSession(sessionId, finalScore, completionData);
        
        return Result.success("恭喜您完成场景体验！", session);
    }
    
    /**
     * 获取用户场景会话列表
     * 如查看个人剧场记录
     */
    @GetMapping("/user/{userId}/sessions")
    @Operation(summary = "获取用户场景会话", description = "获取指定用户的场景体验记录")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS') or #userId == authentication.principal.id")
    public Result<Page<ScenarioSessionDto>> getUserScenarioSessions(
            @PathVariable @NotNull Long userId,
            @PageableDefault(size = 20) Pageable pageable) {
        log.info("获取用户场景会话: 用户ID={}", userId);
        
        Page<ScenarioSessionDto> sessions = scenarioInteractionService.getUserScenarioSessions(String.valueOf(userId), pageable);
        
        return Result.success(sessions);
    }
    
    /**
     * 获取用户当前活跃会话
     * 如查看正在进行的剧目
     */
    @GetMapping("/user/{userId}/active-sessions")
    @Operation(summary = "获取用户活跃会话", description = "获取用户当前正在进行的场景会话")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS') or #userId == authentication.principal.id")
    public Result<List<ScenarioSessionDto>> getUserActiveSessions(@PathVariable @NotNull Long userId) {
        log.info("获取用户活跃会话: 用户ID={}", userId);
        
        List<ScenarioSessionDto> sessions = scenarioInteractionService.getUserActiveSessions(String.valueOf(userId));
        
        return Result.success(sessions);
    }
    
    /**
     * 获取推荐场景
     * 如剧场推荐今日好戏
     */
    @GetMapping("/user/{userId}/recommendations")
    @Operation(summary = "获取推荐场景", description = "为用户推荐合适的法律场景")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS') or #userId == authentication.principal.id")
    public Result<List<ScenarioDto>> getRecommendedScenarios(
            @PathVariable @NotNull Long userId,
            @RequestParam(defaultValue = "10") int limit) {
        log.info("获取推荐场景: 用户ID={}, 限制数量={}", userId, limit);
        
        List<Scenario> scenarios = scenarioTriggerService.getRecommendedScenarios(String.valueOf(userId), limit);
        
        // 转换为DTO列表
        List<ScenarioDto> scenarioDtos = scenarios.stream()
            .map(this::convertToScenarioDto)
            .collect(java.util.stream.Collectors.toList());
        
        return Result.success(scenarioDtos);
    }
    
    /**
     * 触发基于位置的场景
     * 如在特定地点自动触发相关法律场景
     */
    @PostMapping("/trigger/location")
    @Operation(summary = "触发位置场景", description = "基于用户位置触发相关的法律场景")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS')")
    public Result<List<ScenarioDto>> triggerLocationBasedScenarios(
            @Parameter(hidden = true) @RequestAttribute("userId") Long userId,
            @RequestParam @NotNull String districtId,
            @RequestParam(required = false) String buildingId) {
        log.info("触发位置场景: 用户ID={}, 区域ID={}, 建筑ID={}", userId, districtId, buildingId);
        
        List<ScenarioDto> scenarios = scenarioTriggerService.triggerLocationBasedScenarios(String.valueOf(userId), districtId, buildingId);
        
        return Result.success("已为您推荐相关场景", scenarios);
    }
    
    /**
     * 触发基于行为的场景
     * 如根据用户学习行为推荐场景
     */
    @PostMapping("/trigger/behavior")
    @Operation(summary = "触发行为场景", description = "基于用户行为触发相关的法律场景")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS')")
    public Result<List<ScenarioDto>> triggerBehaviorBasedScenarios(
            @Parameter(hidden = true) @RequestAttribute("userId") Long userId,
            @RequestParam @NotNull String behaviorType,
            @RequestBody(required = false) Map<String, Object> behaviorData) {
        log.info("触发行为场景: 用户ID={}, 行为类型={}", userId, behaviorType);
        
        List<ScenarioDto> scenarios = scenarioTriggerService.triggerBehaviorBasedScenarios(String.valueOf(userId), behaviorType, behaviorData);
        
        return Result.success("已为您推荐相关场景", scenarios);
    }
    
    /**
     * 获取场景详情
     * 如查看剧本简介
     */
    @GetMapping("/{scenarioId}")
    @Operation(summary = "获取场景详情", description = "获取指定场景的详细信息")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS')")
    public Result<ScenarioDto> getScenarioDetails(@PathVariable @NotNull String scenarioId) {
        log.info("获取场景详情: 场景ID={}", scenarioId);
        
        ScenarioDto scenario = scenarioInteractionService.getScenarioDetails(scenarioId);
        
        return Result.success(scenario);
    }
    
    /**
     * 获取场景选择列表
     * 如查看剧本中的选择分支
     */
    @GetMapping("/{scenarioId}/choices")
    @Operation(summary = "获取场景选择", description = "获取指定场景的所有选择选项")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS')")
    public Result<List<ScenarioChoiceDto>> getScenarioChoices(@PathVariable @NotNull String scenarioId) {
        log.info("获取场景选择: 场景ID={}", scenarioId);
        
        List<ScenarioChoiceDto> choices = scenarioInteractionService.getScenarioChoices(scenarioId);
        
        return Result.success(choices);
    }
    
    /**
     * 搜索场景
     * 如在剧目库中查找
     */
    @GetMapping("/search")
    @Operation(summary = "搜索场景", description = "根据关键词搜索法律场景")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS')")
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
    @PreAuthorize("hasAuthority('LEARNING:ACCESS')")
    public Result<List<ScenarioDto>> getPopularScenarios(
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "week") String period) {
        log.info("获取热门场景: 限制数量={}, 周期={}", limit, period);
        
        List<ScenarioDto> scenarios = scenarioInteractionService.getPopularScenarios(limit, period);
        
        return Result.success(scenarios);
    }
    
    /**
     * 获取场景统计
     * 如查看剧场运营数据
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取场景统计", description = "获取场景体验的统计数据")
    @PreAuthorize("hasAuthority('SYSTEM:SCENARIO:VIEW')")
    public Result<Map<String, Object>> getScenarioStatistics() {
        log.info("获取场景统计");
        
        Map<String, Object> statistics = scenarioInteractionService.getScenarioStatistics();
        
        return Result.success(statistics);
    }
    
    /**
     * 获取用户场景统计
     * 如查看个人剧场成绩单
     */
    @GetMapping("/user/{userId}/statistics")
    @Operation(summary = "获取用户场景统计", description = "获取用户的场景体验统计数据")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS') or #userId == authentication.principal.id")
    public Result<Map<String, Object>> getUserScenarioStatistics(@PathVariable @NotNull Long userId) {
        log.info("获取用户场景统计: 用户ID={}", userId);
        
        Map<String, Object> statistics = scenarioInteractionService.getUserScenarioStatistics(String.valueOf(userId));
        
        return Result.success(statistics);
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