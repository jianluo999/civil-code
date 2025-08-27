package com.civilcode.scenario.service.impl;

import com.civilcode.scenario.dto.*;
import com.civilcode.scenario.entity.Scenario;
import com.civilcode.scenario.entity.ScenarioChoice;
import com.civilcode.scenario.entity.ScenarioSession;
import com.civilcode.scenario.repository.ScenarioRepository;
import com.civilcode.scenario.repository.ScenarioSessionRepository;
import com.civilcode.scenario.repository.ScenarioChoiceRepository;
import com.civilcode.scenario.service.ScenarioInteractionService;
import com.civilcode.scenario.service.ScenarioStateMachine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 场景交互服务实现类
 * 如法庭的智能书记员，精确记录和处理每一个法律学习的细节
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(rollbackFor = Exception.class)
public class ScenarioInteractionServiceImpl implements ScenarioInteractionService {
    
    private final ScenarioRepository scenarioRepository;
    private final ScenarioSessionRepository scenarioSessionRepository;
    private final ScenarioChoiceRepository scenarioChoiceRepository;
    private final ScenarioStateMachine scenarioStateMachine;
    
    @Override
    public ScenarioSessionDto startScenarioSession(String userId, String scenarioId) {
        log.info("开始场景会话: 用户ID={}, 场景ID={}", userId, scenarioId);
        
        try {
            // 检查场景是否存在且可用
            Scenario scenario = scenarioRepository.findById(scenarioId)
                .orElseThrow(() -> new RuntimeException("场景不存在"));
            
            if (!scenario.isAvailable()) {
                throw new RuntimeException("场景不可用");
            }
            
            // 创建新的场景会话
            ScenarioSession session = new ScenarioSession();
            session.setUserId(userId);
            session.setScenario(scenario);
            session.setSessionStatus(ScenarioSession.SessionStatus.ACTIVE);
            session.setCurrentStep(0);
            session.setTotalSteps(scenario.getTotalSteps());
            session.setScore(0);
            session.setProgress(0.0);
            session.setStartTime(LocalDateTime.now());
            session.setSessionData(new HashMap<>());
            
            ScenarioSession savedSession = scenarioSessionRepository.save(session);
            log.info("场景会话创建成功: ID={}", savedSession.getId());
            
            return convertToSessionDto(savedSession);
            
        } catch (Exception e) {
            log.error("开始场景会话失败: 用户ID={}, 场景ID={}", userId, scenarioId, e);
            throw new RuntimeException("开始场景会话失败", e);
        }
    }
    
    @Override
    public ScenarioSessionDto processUserChoice(String sessionId, String choiceId, Map<String, Object> additionalData) {
        log.info("处理用户选择: 会话ID={}, 选择ID={}", sessionId, choiceId);
        
        try {
            // 获取会话信息
            ScenarioSession session = scenarioSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("场景会话不存在"));
            
            if (!session.isActive()) {
                throw new RuntimeException("场景会话不是活跃状态");
            }
            
            // 获取选择信息
            ScenarioChoice choice = scenarioChoiceRepository.findById(choiceId)
                .orElseThrow(() -> new RuntimeException("场景选择不存在"));
            
            // 验证选择是否属于当前场景
            if (!choice.getScenario().getId().equals(session.getScenario().getId())) {
                throw new RuntimeException("选择不属于当前场景");
            }
            
            // 处理选择结果
            processChoiceResult(session, choice, additionalData);
            
            // 更新会话状态
            updateSessionProgress(session, choice);
            
            // 保存会话
            ScenarioSession updatedSession = scenarioSessionRepository.save(session);
            
            log.info("用户选择处理完成: 会话ID={}, 当前步骤={}", sessionId, updatedSession.getCurrentStep());
            
            return convertToSessionDto(updatedSession);
            
        } catch (Exception e) {
            log.error("处理用户选择失败: 会话ID={}, 选择ID={}", sessionId, choiceId, e);
            throw new RuntimeException("处理用户选择失败", e);
        }
    }
    
    @Override
    public ScenarioSessionDto pauseScenarioSession(String sessionId) {
        log.info("暂停场景会话: 会话ID={}", sessionId);
        
        ScenarioSession session = scenarioSessionRepository.findById(sessionId)
            .orElseThrow(() -> new RuntimeException("场景会话不存在"));
        
        session.setSessionStatus(ScenarioSession.SessionStatus.PAUSED);
        session.setPausedAt(LocalDateTime.now());
        
        ScenarioSession updatedSession = scenarioSessionRepository.save(session);
        
        return convertToSessionDto(updatedSession);
    }
    
    @Override
    public ScenarioSessionDto resumeScenarioSession(String sessionId) {
        log.info("恢复场景会话: 会话ID={}", sessionId);
        
        ScenarioSession session = scenarioSessionRepository.findById(sessionId)
            .orElseThrow(() -> new RuntimeException("场景会话不存在"));
        
        session.setSessionStatus(ScenarioSession.SessionStatus.ACTIVE);
        session.setResumedAt(LocalDateTime.now());
        
        ScenarioSession updatedSession = scenarioSessionRepository.save(session);
        
        return convertToSessionDto(updatedSession);
    }
    
    @Override
    public ScenarioSessionDto completeScenarioSession(String sessionId, Integer finalScore, Map<String, Object> completionData) {
        log.info("完成场景会话: 会话ID={}, 最终得分={}", sessionId, finalScore);
        
        ScenarioSession session = scenarioSessionRepository.findById(sessionId)
            .orElseThrow(() -> new RuntimeException("场景会话不存在"));
        
        session.setSessionStatus(ScenarioSession.SessionStatus.COMPLETED);
        session.setScore(finalScore);
        session.setProgress(100.0);
        session.setCompletedAt(LocalDateTime.now());
        
        if (completionData != null) {
            Map<String, Object> sessionData = session.getSessionData();
            if (sessionData == null) {
                sessionData = new HashMap<>();
            }
            sessionData.putAll(completionData);
            session.setSessionData(sessionData);
        }
        
        ScenarioSession updatedSession = scenarioSessionRepository.save(session);
        
        return convertToSessionDto(updatedSession);
    }
    
    /**
     * 处理选择结果
     */
    private void processChoiceResult(ScenarioSession session, ScenarioChoice choice, Map<String, Object> additionalData) {
        // 计算得分影响
        if (choice.getWeight() != null) {
            int currentScore = session.getScore() != null ? session.getScore() : 0;
            session.setScore(currentScore + choice.getWeight());
        }
        
        // 更新会话数据
        Map<String, Object> sessionData = session.getSessionData();
        if (sessionData == null) {
            sessionData = new HashMap<>();
        }
        
        // 记录选择历史
        List<Map<String, Object>> choiceHistory = (List<Map<String, Object>>) sessionData.get("choiceHistory");
        if (choiceHistory == null) {
            choiceHistory = new ArrayList<>();
        }
        
        Map<String, Object> choiceRecord = new HashMap<>();
        choiceRecord.put("choiceId", choice.getId());
        choiceRecord.put("choiceText", choice.getChoiceText());
        choiceRecord.put("timestamp", LocalDateTime.now());
        choiceRecord.put("step", session.getCurrentStep());
        
        if (additionalData != null) {
            choiceRecord.put("additionalData", additionalData);
        }
        
        choiceHistory.add(choiceRecord);
        sessionData.put("choiceHistory", choiceHistory);
        
        session.setSessionData(sessionData);
    }
    
    /**
     * 更新会话进度
     */
    private void updateSessionProgress(ScenarioSession session, ScenarioChoice choice) {
        // 增加当前步骤
        session.setCurrentStep(session.getCurrentStep() + 1);
        
        // 计算进度百分比
        if (session.getTotalSteps() > 0) {
            double progress = (double) session.getCurrentStep() / session.getTotalSteps() * 100;
            session.setProgress(Math.min(progress, 100.0));
        }
        
        // 检查是否完成
        if (session.getCurrentStep() >= session.getTotalSteps()) {
            session.setSessionStatus(ScenarioSession.SessionStatus.COMPLETED);
            session.setCompletedAt(LocalDateTime.now());
            session.setProgress(100.0);
        }
    }
    
    /**
     * 转换为会话DTO
     */
    private ScenarioSessionDto convertToSessionDto(ScenarioSession session) {
        ScenarioSessionDto dto = new ScenarioSessionDto();
        dto.setId(session.getId());
        dto.setUserId(session.getUserId());
        dto.setScenarioId(session.getScenarioId());
        // 需要从数据库查询场景详情来获取标题
        Scenario scenario = scenarioRepository.findById(session.getScenarioId()).orElse(null);
        dto.setScenarioTitle(scenario != null ? scenario.getTitle() : "未知场景");
        dto.setSessionStatus(session.getSessionStatus());
        dto.setCurrentStep(session.getCurrentStep());
        dto.setTotalSteps(session.getTotalSteps());
        dto.setScore(session.getScore());
        dto.setProgress(session.getProgress());
        dto.setStartTime(session.getStartTime());
        dto.setCompletedAt(session.getCompletedAt());
        dto.setPausedAt(session.getPausedAt());
        dto.setResumedAt(session.getResumedAt());
        dto.setSessionData(session.getSessionData());
        dto.setCreatedAt(session.getCreatedAt());
        dto.setUpdatedAt(session.getUpdatedAt());
        return dto;
    }
    
    @Override
    public Page<ScenarioSessionDto> getUserScenarioSessions(String userId, Pageable pageable) {
        log.info("获取用户场景会话: userId={}", userId);
        
        try {
            Page<ScenarioSession> sessions = scenarioSessionRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
            return sessions.map(this::convertToSessionDto);
        } catch (Exception e) {
            log.error("获取用户场景会话失败: userId={}", userId, e);
            throw new RuntimeException("获取用户场景会话失败", e);
        }
    }
    
    @Override
    public List<ScenarioSessionDto> getUserActiveSessions(String userId) {
        log.info("获取用户活跃会话: userId={}", userId);
        
        try {
            List<ScenarioSession> activeSessions = scenarioSessionRepository.findByUserIdAndSessionStatusIn(
                userId, Arrays.asList(ScenarioSession.SessionStatus.ACTIVE, ScenarioSession.SessionStatus.PAUSED));
            
            return activeSessions.stream()
                .map(this::convertToSessionDto)
                .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取用户活跃会话失败: userId={}", userId, e);
            throw new RuntimeException("获取用户活跃会话失败", e);
        }
    }
    
    @Override
    public ScenarioDto getScenarioDetails(String scenarioId) {
        log.info("获取场景详情: scenarioId={}", scenarioId);
        
        try {
            Scenario scenario = scenarioRepository.findById(scenarioId)
                .orElseThrow(() -> new RuntimeException("场景不存在"));
            
            return convertToScenarioDto(scenario);
        } catch (Exception e) {
            log.error("获取场景详情失败: scenarioId={}", scenarioId, e);
            throw new RuntimeException("获取场景详情失败", e);
        }
    }
    
    @Override
    public List<ScenarioChoiceDto> getScenarioChoices(String scenarioId) {
        log.info("获取场景选择: scenarioId={}", scenarioId);
        
        try {
            List<ScenarioChoice> choices = scenarioChoiceRepository.findByScenarioIdOrderByChoiceOrder(scenarioId);
            
            return choices.stream()
                .map(this::convertToChoiceDto)
                .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取场景选择失败: scenarioId={}", scenarioId, e);
            throw new RuntimeException("获取场景选择失败", e);
        }
    }
    
    @Override
    public Page<ScenarioDto> getAllScenarios(String category, Pageable pageable) {
        log.info("获取所有场景: category={}, pageable={}", category, pageable);
        
        try {
            Page<Scenario> scenarios;
            if (category != null && !category.trim().isEmpty()) {
                // 根据分类过滤
                Scenario.ScenarioCategory scenarioCategory = Scenario.ScenarioCategory.valueOf(category.toUpperCase());
                scenarios = scenarioRepository.findByCategoryAndStatus(scenarioCategory, Scenario.ScenarioStatus.PUBLISHED, pageable);
            } else {
                // 获取所有已发布的场景
                scenarios = scenarioRepository.findByStatus(Scenario.ScenarioStatus.PUBLISHED, pageable);
            }
            
            return scenarios.map(this::convertToScenarioDto);
            
        } catch (Exception e) {
            log.error("获取场景列表失败: category={}", category, e);
            throw new RuntimeException("获取场景列表失败", e);
        }
    }
    
    @Override
    public Page<ScenarioDto> searchScenarios(String keyword, String category, String difficulty, Pageable pageable) {
        log.info("搜索场景: keyword={}, category={}, difficulty={}", keyword, category, difficulty);
        
        try {
            Page<Scenario> scenarios;
            
            // 构建查询条件
            if (keyword != null && !keyword.trim().isEmpty()) {
                if (category != null && !category.trim().isEmpty()) {
                    Scenario.ScenarioCategory scenarioCategory = Scenario.ScenarioCategory.valueOf(category.toUpperCase());
                    scenarios = scenarioRepository.findByTitleContainingIgnoreCaseAndCategoryAndStatus(
                        keyword, scenarioCategory, Scenario.ScenarioStatus.PUBLISHED, pageable);
                } else {
                    scenarios = scenarioRepository.findByTitleContainingIgnoreCaseAndStatus(
                        keyword, Scenario.ScenarioStatus.PUBLISHED, pageable);
                }
            } else if (category != null && !category.trim().isEmpty()) {
                Scenario.ScenarioCategory scenarioCategory = Scenario.ScenarioCategory.valueOf(category.toUpperCase());
                scenarios = scenarioRepository.findByCategoryAndStatus(scenarioCategory, Scenario.ScenarioStatus.PUBLISHED, pageable);
            } else {
                scenarios = scenarioRepository.findByStatus(Scenario.ScenarioStatus.PUBLISHED, pageable);
            }
            
            return scenarios.map(this::convertToScenarioDto);
            
        } catch (Exception e) {
            log.error("搜索场景失败: keyword={}, category={}", keyword, category, e);
            throw new RuntimeException("搜索场景失败", e);
        }
    }
    
    @Override
    public List<ScenarioDto> getPopularScenarios(int limit, String period) {
        log.info("获取热门场景: limit={}, period={}", limit, period);
        
        try {
            // 简化实现：按创建时间倒序获取最新场景作为热门场景
            Pageable pageable = PageRequest.of(0, limit);
            Page<Scenario> scenarios = scenarioRepository.findByStatusOrderByCreatedAtDesc(
                Scenario.ScenarioStatus.PUBLISHED, pageable);
            
            return scenarios.getContent().stream()
                .map(this::convertToScenarioDto)
                .collect(Collectors.toList());
                
        } catch (Exception e) {
            log.error("获取热门场景失败: limit={}, period={}", limit, period, e);
            throw new RuntimeException("获取热门场景失败", e);
        }
    }
    
    @Override
    public Map<String, Object> getScenarioStatistics() {
        log.info("获取场景统计信息");
        
        try {
            Map<String, Object> statistics = new HashMap<>();
            
            // 总场景数
            long totalScenarios = scenarioRepository.count();
            statistics.put("totalScenarios", totalScenarios);
            
            // 已发布场景数
            long publishedScenarios = scenarioRepository.countByStatus(Scenario.ScenarioStatus.PUBLISHED);
            statistics.put("publishedScenarios", publishedScenarios);
            
            // 各分类场景数
            Map<String, Long> categoryStats = new HashMap<>();
            for (Scenario.ScenarioCategory category : Scenario.ScenarioCategory.values()) {
                long count = scenarioRepository.countByCategory(category);
                categoryStats.put(category.name(), count);
            }
            statistics.put("categoryStats", categoryStats);
            
            // 各难度场景数
            Map<String, Long> difficultyStats = new HashMap<>();
            for (Scenario.DifficultyLevel difficulty : Scenario.DifficultyLevel.values()) {
                long count = scenarioRepository.countByDifficultyLevel(difficulty);
                difficultyStats.put(difficulty.name(), count);
            }
            statistics.put("difficultyStats", difficultyStats);
            
            return statistics;
            
        } catch (Exception e) {
            log.error("获取场景统计信息失败", e);
            throw new RuntimeException("获取场景统计信息失败", e);
        }
    }
    
    @Override
    public Map<String, Object> getUserScenarioStatistics(String userId) {
        log.info("获取用户场景统计: userId={}", userId);
        
        try {
            Map<String, Object> statistics = new HashMap<>();
            
            // 总参与场景数
            long totalSessions = scenarioSessionRepository.countByUserId(userId);
            statistics.put("totalSessions", totalSessions);
            
            // 已完成场景数
            long completedSessions = scenarioSessionRepository.countByUserIdAndSessionStatus(
                userId, ScenarioSession.SessionStatus.COMPLETED);
            statistics.put("completedSessions", completedSessions);
            
            // 进行中场景数
            long activeSessions = scenarioSessionRepository.countByUserIdAndSessionStatus(
                userId, ScenarioSession.SessionStatus.ACTIVE);
            statistics.put("activeSessions", activeSessions);
            
            // 暂停场景数
            long pausedSessions = scenarioSessionRepository.countByUserIdAndSessionStatus(
                userId, ScenarioSession.SessionStatus.PAUSED);
            statistics.put("pausedSessions", pausedSessions);
            
            // 平均得分
            Double averageScore = scenarioSessionRepository.getAverageScoreByUserId(userId);
            statistics.put("averageScore", averageScore != null ? averageScore : 0.0);
            
            // 完成率
            double completionRate = totalSessions > 0 ? (double) completedSessions / totalSessions * 100 : 0.0;
            statistics.put("completionRate", completionRate);
            
            return statistics;
            
        } catch (Exception e) {
            log.error("获取用户场景统计失败: userId={}", userId, e);
            throw new RuntimeException("获取用户场景统计失败", e);
        }
    }
    
    @Override
    public List<Map<String, Object>> getScenarioCategories() {
        log.info("获取场景分类统计");
        
        try {
            // 使用MongoDB聚合操作统计各分类场景数量
            // 这里简化实现，实际应该使用MongoDB的聚合框架
            List<Map<String, Object>> categories = new ArrayList<>();
            
            // 遍历所有枚举值进行统计
            for (Scenario.ScenarioCategory category : Scenario.ScenarioCategory.values()) {
                long count = scenarioRepository.countByCategory(category);
                
                Map<String, Object> categoryInfo = new HashMap<>();
                categoryInfo.put("category", category.name());
                categoryInfo.put("name", category.getDescription());
                categoryInfo.put("count", count);
                categories.add(categoryInfo);
            }
            
            return categories;
            
        } catch (Exception e) {
            log.error("获取场景分类统计失败", e);
            throw new RuntimeException("获取场景分类统计失败", e);
        }
    }
    
    /**
     * 转换为场景DTO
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
        dto.setTotalSteps(scenario.getTotalSteps());
        dto.setStatus(scenario.getStatus().name());
        dto.setCreatedAt(scenario.getCreatedAt());
        dto.setUpdatedAt(scenario.getUpdatedAt());
        return dto;
    }
    
    /**
     * 转换为选择DTO
     */
    private ScenarioChoiceDto convertToChoiceDto(ScenarioChoice choice) {
        ScenarioChoiceDto dto = new ScenarioChoiceDto();
        dto.setId(choice.getId());
        dto.setScenarioId(choice.getScenario().getId());
        dto.setChoiceText(choice.getChoiceText());
        dto.setChoiceOrder(choice.getChoiceOrder());
        dto.setLegalBasis(choice.getLegalBasis());
        dto.setConsequenceDescription(choice.getConsequenceDescription());
        dto.setScoreImpact(choice.getWeight());
        dto.setNextScenarioId(choice.getNextScenarioId());
        dto.setCreatedAt(choice.getCreatedAt());
        dto.setUpdatedAt(choice.getUpdatedAt());
        return dto;
    }
}
