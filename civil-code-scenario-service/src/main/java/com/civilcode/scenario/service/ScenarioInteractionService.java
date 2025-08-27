package com.civilcode.scenario.service;

import com.civilcode.scenario.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

/**
 * 场景交互服务接口
 * 如法律程序的主持者，引导用户在法律场景中做出正确的选择
 */
public interface ScenarioInteractionService {
    
    /**
     * 开始场景会话
     * 如开庭审理，正式开始法律场景的学习过程
     */
    ScenarioSessionDto startScenarioSession(String userId, String scenarioId);
    
    /**
     * 处理用户选择
     * 如法官对当事人陈述的裁决，处理用户在场景中的选择
     */
    ScenarioSessionDto processUserChoice(String sessionId, String choiceId, Map<String, Object> additionalData);
    
    /**
     * 暂停场景会话
     * 如案件审理的中止，暂停当前的学习进程
     */
    ScenarioSessionDto pauseScenarioSession(String sessionId);
    
    /**
     * 恢复场景会话
     * 如案件审理的恢复，继续之前的学习进程
     */
    ScenarioSessionDto resumeScenarioSession(String sessionId);
    
    /**
     * 完成场景会话
     * 如案件的结案，完成场景学习并生成总结
     */
    ScenarioSessionDto completeScenarioSession(String sessionId, Integer finalScore, Map<String, Object> completionData);
    
    /**
     * 获取用户场景会话列表
     * 如查看用户的场景学习历史
     */
    Page<ScenarioSessionDto> getUserScenarioSessions(String userId, Pageable pageable);
    
    /**
     * 获取用户活跃会话
     * 如查看用户当前正在进行的所有场景学习
     */
    List<ScenarioSessionDto> getUserActiveSessions(String userId);
    
    /**
     * 获取场景详情
     * 如查看法律案例的详细信息
     */
    ScenarioDto getScenarioDetails(String scenarioId);
    
    /**
     * 获取场景选择列表
     * 如查看案例中的选择选项
     */
    List<ScenarioChoiceDto> getScenarioChoices(String scenarioId);
    
    /**
     * 获取所有场景
     * 如查看案例库中的所有场景
     */
    Page<ScenarioDto> getAllScenarios(String category, Pageable pageable);
    
    /**
     * 搜索场景
     * 如在案例库中搜索相关场景
     */
    Page<ScenarioDto> searchScenarios(String keyword, String category, String difficulty, Pageable pageable);
    
    /**
     * 获取热门场景
     * 如查看最受欢迎的法律学习场景
     */
    List<ScenarioDto> getPopularScenarios(int limit, String period);
    
    /**
     * 获取场景统计
     * 如查看场景的整体学习统计数据
     */
    Map<String, Object> getScenarioStatistics();
    
    /**
     * 获取用户场景统计
     * 如查看用户的场景学习统计数据
     */
    Map<String, Object> getUserScenarioStatistics(String userId);
    
    /**
     * 获取场景分类统计
     * 如查看各类场景的数量统计
     */
    List<Map<String, Object>> getScenarioCategories();
}