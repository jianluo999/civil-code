package com.civilcode.scenario.service.impl;

import com.civilcode.scenario.dto.ChoiceRequestDto;
import com.civilcode.scenario.dto.ChoiceResponseDto;
import com.civilcode.scenario.dto.ScenarioStateDto;
import com.civilcode.scenario.entity.Scenario;
import com.civilcode.scenario.entity.ScenarioChoice;
import com.civilcode.scenario.entity.ScenarioSession;
import com.civilcode.scenario.repository.ScenarioRepository;
import com.civilcode.scenario.repository.ScenarioChoiceRepository;
import com.civilcode.scenario.service.ScenarioStateMachine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 场景状态机实现类
 * 如法律程序的智能执行者，精确控制每一个法律学习场景的状态流转
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScenarioStateMachineImpl implements ScenarioStateMachine {
    
    private final ScenarioRepository scenarioRepository;
    private final ScenarioChoiceRepository scenarioChoiceRepository;
    
    @Override
    public void initializeSession(ScenarioSession session) {
        log.info("初始化场景会话状态机: 会话ID={}", session.getSessionUuid());
        
        try {
            Scenario scenario = scenarioRepository.findById(session.getScenarioId())
                .orElseThrow(() -> new RuntimeException("场景不存在"));
            
            // 初始化会话状态
            Map<String, Object> initialState = new HashMap<>();
            initialState.put("currentState", "STARTED");
            initialState.put("scenarioTitle", scenario.getTitle());
            initialState.put("scenarioCategory", scenario.getCategory());
            initialState.put("startTime", LocalDateTime.now());
            initialState.put("stateHistory", new ArrayList<>());
            
            // 设置总步骤数（基于场景的选择项数量估算）
            List<ScenarioChoice> choices = scenarioChoiceRepository.findByScenarioIdOrderByOrderIndexAsc(scenario.getId());
            session.setTotalSteps(Math.max(choices.size() / 2, 5)); // 估算步骤数
            
            session.setCurrentState(initialState);
            session.setSessionStatus(ScenarioSession.SessionStatus.IN_PROGRESS);
            
            // 初始化学习数据
            Map<String, Object> learningData = new HashMap<>();
            learningData.put("visitedStates", new HashSet<>());
            learningData.put("correctChoices", 0);
            learningData.put("totalChoices", 0);
            learningData.put("knowledgePoints", new ArrayList<>());
            
            session.setLearningOutcomes(learningData);
            
            log.info("场景会话状态机初始化完成: 会话ID={}", session.getSessionUuid());
            
        } catch (Exception e) {
            log.error("初始化场景会话状态机失败: 会话ID={}", session.getSessionUuid(), e);
            throw e;
        }
    }
    
    @Override
    public ScenarioStateDto getCurrentState(ScenarioSession session) {
        log.debug("获取当前状态: 会话ID={}", session.getSessionUuid());
        
        try {
            Map<String, Object> currentState = session.getCurrentState();
            if (currentState == null) {
                throw new RuntimeException("会话状态未初始化");
            }
            
            ScenarioStateDto stateDto = new ScenarioStateDto();
            stateDto.setSessionId(session.getSessionUuid());
            stateDto.setCurrentState((String) currentState.get("currentState"));
            stateDto.setCurrentStep(session.getCurrentStep());
            stateDto.setTotalSteps(session.getTotalSteps());
            stateDto.setCompletionRate(session.getCompletionRate());
            stateDto.setStateData(currentState);
            
            // 获取当前可用的选择项
            stateDto.setAvailableChoices(getAvailableChoices(session));
            
            return stateDto;
            
        } catch (Exception e) {
            log.error("获取当前状态失败: 会话ID={}", session.getSessionUuid(), e);
            throw e;
        }
    }
    
    @Override
    public ChoiceResponseDto processChoice(ScenarioSession session, ChoiceRequestDto choiceRequest) {
        log.info("处理用户选择: 会话ID={}, 选择ID={}", session.getSessionUuid(), choiceRequest.getChoiceId());
        
        try {
            // 验证选择
            if (!validateChoice(session, choiceRequest)) {
                throw new RuntimeException("选择无效");
            }
            
            // 获取选择详情
            ScenarioChoice choice = scenarioChoiceRepository.findById(choiceRequest.getChoiceId())
                .orElseThrow(() -> new RuntimeException("选择项不存在"));
            
            // 计算选择后果
            Map<String, Object> consequences = calculateConsequences(session, choiceRequest);
            
            // 更新学习数据
            updateLearningData(session, choice, consequences);
            
            // 构建响应
            ChoiceResponseDto response = new ChoiceResponseDto();
            response.setChoiceId(choice.getId());
            response.setChoiceText(choice.getChoiceText());
            response.setIsCorrect(choice.getIsCorrect());
            response.setLegalBasis(choice.getLegalBasis());
            response.setConsequences(consequences);
            response.setExperienceGained(choice.getExperienceReward());
            response.setReputationChange(choice.getReputationImpact());
            
            // 确定结果类型
            if (choice.getIsCorrect()) {
                response.setResult("SUCCESS");
                response.setMessage("选择正确！您展现了良好的法律素养。");
            } else {
                response.setResult("LEARNING_OPPORTUNITY");
                response.setMessage("这个选择让我们学到了宝贵的法律知识。");
            }
            
            // 检查是否需要状态转换
            checkAndTransitionState(session, choice, consequences);
            
            log.info("用户选择处理完成: 会话ID={}, 结果={}", session.getSessionUuid(), response.getResult());
            
            return response;
            
        } catch (Exception e) {
            log.error("处理用户选择失败: 会话ID={}", session.getSessionUuid(), e);
            throw e;
        }
    }
    
    @Override
    public List<Object> getAvailableChoices(ScenarioSession session) {
        log.debug("获取可用选择项: 会话ID={}", session.getSessionUuid());
        
        try {
            // 根据当前状态和步骤获取可用选择
            List<ScenarioChoice> choices = scenarioChoiceRepository
                .findByScenarioIdOrderByOrderIndexAsc(session.getScenarioId());
            
            // 过滤出当前步骤可用的选择项
            List<Object> availableChoices = new ArrayList<>();
            for (ScenarioChoice choice : choices) {
                if (isChoiceAvailable(session, choice)) {
                    Map<String, Object> choiceData = new HashMap<>();
                    choiceData.put("id", choice.getId());
                    choiceData.put("text", choice.getChoiceText());
                    choiceData.put("hint", choice.getChoiceHint());
                    choiceData.put("riskLevel", choice.getLegalRiskLevel());
                    choiceData.put("type", choice.getChoiceType());
                    
                    availableChoices.add(choiceData);
                }
            }
            
            return availableChoices;
            
        } catch (Exception e) {
            log.error("获取可用选择项失败: 会话ID={}", session.getSessionUuid(), e);
            return new ArrayList<>();
        }
    }
    
    @Override
    public void transitionToState(ScenarioSession session, String newState, Map<String, Object> transitionData) {
        log.info("状态转换: 会话ID={}, 新状态={}", session.getSessionUuid(), newState);
        
        try {
            Map<String, Object> currentState = session.getCurrentState();
            String oldState = (String) currentState.get("currentState");
            
            // 记录状态历史
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> stateHistory = (List<Map<String, Object>>) currentState.get("stateHistory");
            if (stateHistory == null) {
                stateHistory = new ArrayList<>();
            }
            
            Map<String, Object> historyEntry = new HashMap<>();
            historyEntry.put("fromState", oldState);
            historyEntry.put("toState", newState);
            historyEntry.put("timestamp", LocalDateTime.now());
            historyEntry.put("transitionData", transitionData);
            
            stateHistory.add(historyEntry);
            
            // 更新当前状态
            currentState.put("currentState", newState);
            currentState.put("stateHistory", stateHistory);
            currentState.put("lastTransition", historyEntry);
            
            session.setCurrentState(currentState);
            session.updateLastActivity();
            
            log.info("状态转换完成: 会话ID={}, {} -> {}", session.getSessionUuid(), oldState, newState);
            
        } catch (Exception e) {
            log.error("状态转换失败: 会话ID={}", session.getSessionUuid(), e);
            throw e;
        }
    }
    
    @Override
    public boolean canTransitionTo(ScenarioSession session, String targetState) {
        log.debug("检查状态转换条件: 会话ID={}, 目标状态={}", session.getSessionUuid(), targetState);
        
        try {
            Map<String, Object> currentState = session.getCurrentState();
            String currentStateStr = (String) currentState.get("currentState");
            
            // 定义状态转换规则
            Map<String, List<String>> allowedTransitions = new HashMap<>();
            allowedTransitions.put("STARTED", Arrays.asList("IN_PROGRESS", "PAUSED"));
            allowedTransitions.put("IN_PROGRESS", Arrays.asList("PAUSED", "COMPLETED", "FAILED", "REVIEWING"));
            allowedTransitions.put("PAUSED", Arrays.asList("IN_PROGRESS", "COMPLETED"));
            allowedTransitions.put("REVIEWING", Arrays.asList("IN_PROGRESS", "COMPLETED"));
            allowedTransitions.put("COMPLETED", Arrays.asList("RESTART"));
            allowedTransitions.put("FAILED", Arrays.asList("RESTART", "REVIEWING"));
            
            List<String> allowed = allowedTransitions.get(currentStateStr);
            boolean canTransition = allowed != null && allowed.contains(targetState);
            
            // 特殊条件检查
            if (canTransition && "COMPLETED".equals(targetState)) {
                // 检查是否达到完成条件（如步骤数、正确率等）
                int currentStep = session.getCurrentStep();
                int totalSteps = session.getTotalSteps();
                double completionRate = (double) currentStep / totalSteps * 100;
                canTransition = completionRate >= 80; // 至少完成80%
            }
            
            log.debug("状态转换检查结果: {} -> {}, 允许={}", currentStateStr, targetState, canTransition);
            return canTransition;
            
        } catch (Exception e) {
            log.error("检查状态转换条件失败: 会话ID={}", session.getSessionUuid(), e);
            return false;
        }
    }
    
    @Override
    public Map<String, Object> calculateConsequences(ScenarioSession session, ChoiceRequestDto choice) {
        log.debug("计算选择后果: 会话ID={}, 选择ID={}", session.getSessionUuid(), choice.getChoiceId());
        
        try {
            ScenarioChoice scenarioChoice = scenarioChoiceRepository.findById(choice.getChoiceId())
                .orElseThrow(() -> new RuntimeException("选择项不存在"));
            
            Map<String, Object> consequences = new HashMap<>();
            
            // 基础后果
            if (scenarioChoice.getConsequences() != null) {
                consequences.putAll(scenarioChoice.getConsequences());
            }
            
            // 动态计算的后果
            consequences.put("timestamp", LocalDateTime.now());
            consequences.put("choiceType", scenarioChoice.getChoiceType());
            consequences.put("riskLevel", scenarioChoice.getLegalRiskLevel());
            consequences.put("moralWeight", scenarioChoice.getMoralWeight());
            
            // 根据用户历史选择调整后果
            adjustConsequencesBasedOnHistory(session, consequences);
            
            return consequences;
            
        } catch (Exception e) {
            log.error("计算选择后果失败: 会话ID={}", session.getSessionUuid(), e);
            return new HashMap<>();
        }
    }
    
    @Override
    public String getHint(ScenarioSession session, String hintType) {
        log.debug("获取提示: 会话ID={}, 提示类型={}", session.getSessionUuid(), hintType);
        
        try {
            switch (hintType.toLowerCase()) {
                case "legal":
                    return "请仔细考虑相关的法律条文和原则。";
                case "moral":
                    return "从道德和伦理的角度思考这个问题。";
                case "practical":
                    return "考虑在现实生活中这样做的实际后果。";
                case "procedure":
                    return "注意法律程序的正确性和完整性。";
                default:
                    return "仔细分析各个选项，选择最符合法律精神的答案。";
            }
            
        } catch (Exception e) {
            log.error("获取提示失败: 会话ID={}", session.getSessionUuid(), e);
            return "请仔细思考后再做选择。";
        }
    }
    
    @Override
    public boolean validateChoice(ScenarioSession session, ChoiceRequestDto choice) {
        try {
            // 检查选择项是否存在
            ScenarioChoice scenarioChoice = scenarioChoiceRepository.findById(choice.getChoiceId())
                .orElse(null);
            
            if (scenarioChoice == null) {
                return false;
            }
            
            // 检查选择项是否属于当前场景
            if (!scenarioChoice.getScenario().getId().equals(session.getScenarioId())) {
                return false;
            }
            
            // 检查选择项是否可用
            return scenarioChoice.getIsEnabled();
            
        } catch (Exception e) {
            log.error("验证选择失败: 会话ID={}", session.getSessionUuid(), e);
            return false;
        }
    }
    
    @Override
    public Map<String, Object> calculateFinalOutcomes(ScenarioSession session, Map<String, Object> endData) {
        log.info("计算最终学习成果: 会话ID={}", session.getSessionUuid());
        
        try {
            Map<String, Object> outcomes = session.getLearningOutcomes();
            if (outcomes == null) {
                outcomes = new HashMap<>();
            }
            
            // 计算最终统计
            int totalChoices = (Integer) outcomes.getOrDefault("totalChoices", 0);
            int correctChoices = (Integer) outcomes.getOrDefault("correctChoices", 0);
            
            outcomes.put("finalAccuracy", totalChoices > 0 ? (double) correctChoices / totalChoices * 100 : 0);
            outcomes.put("completionTime", session.calculateDuration());
            outcomes.put("finalStep", session.getCurrentStep());
            outcomes.put("retryCount", session.getRetryCount());
            outcomes.put("hintUsedCount", session.getHintUsedCount());
            
            // 生成学习总结
            outcomes.put("summary", generateLearningSummary(session, outcomes));
            
            return outcomes;
            
        } catch (Exception e) {
            log.error("计算最终学习成果失败: 会话ID={}", session.getSessionUuid(), e);
            return new HashMap<>();
        }
    }
    
    // 私有辅助方法
    
    private boolean isChoiceAvailable(ScenarioSession session, ScenarioChoice choice) {
        log.debug("检查选择项可用性: 会话ID={}, 选择ID={}", session.getSessionUuid(), choice.getId());
        
        try {
            // 基础可用性检查
            if (!choice.getIsEnabled()) {
                return false;
            }
            
            // 检查步骤条件
            if (choice.getStepCondition() != null) {
                int currentStep = session.getCurrentStep();
                if (currentStep < choice.getStepCondition()) {
                    return false;
                }
            }
            
            // 检查前置条件
            if (choice.getPrerequisites() != null && !choice.getPrerequisites().isEmpty()) {
                Map<String, Object> sessionData = session.getSessionData();
                if (sessionData == null) {
                    return false;
                }
                
                // 检查是否满足所有前置条件
                for (String prerequisite : choice.getPrerequisites()) {
                    if (!Boolean.TRUE.equals(sessionData.get(prerequisite))) {
                        return false;
                    }
                }
            }
            
            // 检查互斥条件
            if (choice.getExclusions() != null && !choice.getExclusions().isEmpty()) {
                Map<String, Object> sessionData = session.getSessionData();
                if (sessionData != null) {
                    for (String exclusion : choice.getExclusions()) {
                        if (Boolean.TRUE.equals(sessionData.get(exclusion))) {
                            return false;
                        }
                    }
                }
            }
            
            // 检查用户等级条件
            if (choice.getRequiredLevel() != null) {
                // 这里应该调用用户服务获取用户等级，暂时默认允许
                // 实际实现中应该通过Feign客户端调用用户服务
                log.debug("需要检查用户等级，当前默认允许");
            }
            
            return true;
            
        } catch (Exception e) {
            log.error("检查选择项可用性失败: 会话ID={}", session.getSessionUuid(), e);
            return false;
        }
    }
    
    private void updateLearningData(ScenarioSession session, ScenarioChoice choice, Map<String, Object> consequences) {
        Map<String, Object> learningData = session.getLearningOutcomes();
        if (learningData == null) {
            learningData = new HashMap<>();
        }
        
        // 更新统计数据
        int totalChoices = (Integer) learningData.getOrDefault("totalChoices", 0) + 1;
        int correctChoices = (Integer) learningData.getOrDefault("correctChoices", 0);
        
        if (choice.getIsCorrect()) {
            correctChoices++;
        }
        
        learningData.put("totalChoices", totalChoices);
        learningData.put("correctChoices", correctChoices);
        
        // 添加知识点
        @SuppressWarnings("unchecked")
        List<String> knowledgePoints = (List<String>) learningData.getOrDefault("knowledgePoints", new ArrayList<>());
        if (choice.getRelatedArticles() != null) {
            knowledgePoints.addAll(choice.getRelatedArticles());
        }
        learningData.put("knowledgePoints", knowledgePoints);
        
        session.setLearningOutcomes(learningData);
    }
    
    private void checkAndTransitionState(ScenarioSession session, ScenarioChoice choice, Map<String, Object> consequences) {
        log.debug("检查状态转换: 会话ID={}, 选择ID={}", session.getSessionUuid(), choice.getId());
        
        try {
            Map<String, Object> currentState = session.getCurrentState();
            String currentStateStr = (String) currentState.get("currentState");
            
            // 根据选择结果和当前状态决定转换
            String targetState = null;
            Map<String, Object> transitionData = new HashMap<>();
            
            // 步骤推进逻辑
            session.setCurrentStep(session.getCurrentStep() + 1);
            
            // 根据选择类型和结果决定状态转换
            if (choice.getChoiceType() != null) {
                switch (choice.getChoiceType().name()) {
                    case "CRITICAL":
                        if (!choice.getIsCorrect()) {
                            targetState = "REVIEWING";
                            transitionData.put("reason", "关键选择错误，需要回顾");
                        }
                        break;
                    case "FINAL":
                        targetState = "COMPLETED";
                        transitionData.put("reason", "场景结束");
                        break;
                    case "CHECKPOINT":
                        if (session.getCurrentStep() >= session.getTotalSteps() * 0.8) {
                            targetState = "REVIEWING";
                            transitionData.put("reason", "达到检查点");
                        }
                        break;
                }
            }
            
            // 检查是否达到完成条件
            if (session.getCurrentStep() >= session.getTotalSteps()) {
                targetState = "COMPLETED";
                transitionData.put("reason", "场景完成");
            }
            
            // 执行状态转换
            if (targetState != null && canTransitionTo(session, targetState)) {
                transitionData.put("choiceId", choice.getId());
                transitionData.put("consequences", consequences);
                transitionToState(session, targetState, transitionData);
            }
            
        } catch (Exception e) {
            log.error("状态转换检查失败: 会话ID={}", session.getSessionUuid(), e);
        }
    }
    
    private void adjustConsequencesBasedOnHistory(ScenarioSession session, Map<String, Object> consequences) {
        log.debug("基于历史调整后果: 会话ID={}", session.getSessionUuid());
        
        try {
            Map<String, Object> learningData = session.getLearningOutcomes();
            if (learningData == null) {
                return;
            }
            
            int totalChoices = (Integer) learningData.getOrDefault("totalChoices", 0);
            int correctChoices = (Integer) learningData.getOrDefault("correctChoices", 0);
            
            // 根据历史表现调整后果严重性
            if (totalChoices > 0) {
                double accuracy = (double) correctChoices / totalChoices;
                
                if (accuracy < 0.5) {
                    // 表现较差，增加提示和帮助
                    consequences.put("adjustedSeverity", "REDUCED");
                    consequences.put("extraHint", "建议仔细阅读相关法条再做决定");
                    consequences.put("helpResource", "相关法律知识点链接");
                } else if (accuracy > 0.8) {
                    // 表现优秀，增加挑战
                    consequences.put("adjustedSeverity", "ENHANCED");
                    consequences.put("bonusChallenge", "考虑更复杂的法律情形");
                    consequences.put("advancedTip", "您已掌握基础知识，可以思考更深层次的法理");
                }
            }
            
            // 记录连续正确或错误的趋势
            @SuppressWarnings("unchecked")
            List<Boolean> recentChoices = (List<Boolean>) learningData.getOrDefault("recentChoices", new ArrayList<>());
            
            // 保留最近5次选择记录
            if (recentChoices.size() >= 5) {
                recentChoices.remove(0);
            }
            
            // 分析趋势
            long correctCount = recentChoices.stream().mapToLong(b -> b ? 1 : 0).sum();
            if (correctCount == 0 && recentChoices.size() >= 3) {
                consequences.put("trendWarning", "连续选择错误，建议暂停思考");
                consequences.put("suggestionAction", "PAUSE_AND_REVIEW");
            } else if (correctCount == recentChoices.size() && recentChoices.size() >= 3) {
                consequences.put("trendBonus", "连续选择正确，表现优秀");
                consequences.put("reputationBonus", 10);
            }
            
        } catch (Exception e) {
            log.error("调整后果失败: 会话ID={}", session.getSessionUuid(), e);
        }
    }
    
    private String generateLearningSummary(ScenarioSession session, Map<String, Object> outcomes) {
        StringBuilder summary = new StringBuilder();
        summary.append("恭喜您完成了这个法律学习场景！");
        
        double accuracy = (Double) outcomes.getOrDefault("finalAccuracy", 0.0);
        if (accuracy >= 80) {
            summary.append("您展现了优秀的法律素养。");
        } else if (accuracy >= 60) {
            summary.append("您的法律知识有了很好的提升。");
        } else {
            summary.append("通过这次学习，您对法律有了更深的理解。");
        }
        
        return summary.toString();
    }
    
    // 其他方法的简化实现
    
    @Override
    public List<Map<String, Object>> getStateHistory(ScenarioSession session) {
        Map<String, Object> currentState = session.getCurrentState();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> history = (List<Map<String, Object>>) currentState.get("stateHistory");
        return history != null ? history : new ArrayList<>();
    }
    
    @Override
    public void rollbackToPreviousState(ScenarioSession session) {
        log.info("回滚到上一个状态: 会话ID={}", session.getSessionUuid());
        
        try {
            Map<String, Object> currentState = session.getCurrentState();
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> stateHistory = (List<Map<String, Object>>) currentState.get("stateHistory");
            
            if (stateHistory == null || stateHistory.isEmpty()) {
                throw new RuntimeException("没有可回滚的状态历史");
            }
            
            // 获取上一个状态
            Map<String, Object> lastTransition = stateHistory.get(stateHistory.size() - 1);
            String previousState = (String) lastTransition.get("fromState");
            
            // 移除最后一次转换记录
            stateHistory.remove(stateHistory.size() - 1);
            
            // 更新状态
            currentState.put("currentState", previousState);
            currentState.put("stateHistory", stateHistory);
            currentState.put("rollbackTime", LocalDateTime.now());
            
            session.setCurrentState(currentState);
            
            // 回滚步骤数
            if (session.getCurrentStep() > 0) {
                session.setCurrentStep(session.getCurrentStep() - 1);
            }
            
            // 更新学习数据
            Map<String, Object> learningData = session.getLearningOutcomes();
            if (learningData != null) {
                int totalChoices = (Integer) learningData.getOrDefault("totalChoices", 0);
                if (totalChoices > 0) {
                    learningData.put("totalChoices", totalChoices - 1);
                    learningData.put("rollbackCount", (Integer) learningData.getOrDefault("rollbackCount", 0) + 1);
                }
                session.setLearningOutcomes(learningData);
            }
            
            session.updateLastActivity();
            
            log.info("状态回滚成功: 会话ID={}, 回滚到状态={}", session.getSessionUuid(), previousState);
            
        } catch (Exception e) {
            log.error("状态回滚失败: 会话ID={}", session.getSessionUuid(), e);
            throw e;
        }
    }
    
    @Override
    public Map<String, Object> getStateMachineConfig(String scenarioId) {
        log.debug("获取状态机配置: 场景ID={}", scenarioId);
        
        try {
            Scenario scenario = scenarioRepository.findById(scenarioId)
                .orElseThrow(() -> new RuntimeException("场景不存在"));
            
            Map<String, Object> config = new HashMap<>();
            
            // 基础配置
            config.put("scenarioId", scenarioId);
            config.put("scenarioTitle", scenario.getTitle());
            config.put("scenarioCategory", scenario.getCategory());
            config.put("difficulty", scenario.getDifficulty());
            
            // 状态机规则配置
            Map<String, Object> stateMachineRules = new HashMap<>();
            
            // 定义状态转换规则
            Map<String, List<String>> transitions = new HashMap<>();
            transitions.put("STARTED", Arrays.asList("IN_PROGRESS", "PAUSED"));
            transitions.put("IN_PROGRESS", Arrays.asList("PAUSED", "COMPLETED", "FAILED", "REVIEWING"));
            transitions.put("PAUSED", Arrays.asList("IN_PROGRESS", "COMPLETED"));
            transitions.put("REVIEWING", Arrays.asList("IN_PROGRESS", "COMPLETED"));
            transitions.put("COMPLETED", Arrays.asList("RESTART"));
            transitions.put("FAILED", Arrays.asList("RESTART", "REVIEWING"));
            stateMachineRules.put("allowedTransitions", transitions);
            
            // 完成条件
            Map<String, Object> completionCriteria = new HashMap<>();
            completionCriteria.put("minCompletionRate", 80.0);
            completionCriteria.put("minAccuracy", 60.0);
            completionCriteria.put("maxRetries", 3);
            stateMachineRules.put("completionCriteria", completionCriteria);
            
            // 评分规则
            Map<String, Object> scoringRules = new HashMap<>();
            scoringRules.put("correctChoicePoints", 10);
            scoringRules.put("incorrectChoicePenalty", -2);
            scoringRules.put("hintPenalty", -1);
            scoringRules.put("timeBonusThreshold", 30); // 秒
            scoringRules.put("timeBonusPoints", 5);
            stateMachineRules.put("scoringRules", scoringRules);
            
            config.put("stateMachineRules", stateMachineRules);
            
            // 获取场景的选择项配置
            List<ScenarioChoice> choices = scenarioChoiceRepository.findByScenarioIdOrderByOrderIndexAsc(scenarioId);
            List<Map<String, Object>> choiceConfigs = new ArrayList<>();
            for (ScenarioChoice choice : choices) {
                Map<String, Object> choiceConfig = new HashMap<>();
                choiceConfig.put("id", choice.getId());
                choiceConfig.put("orderIndex", choice.getOrderIndex());
                choiceConfig.put("choiceType", choice.getChoiceType());
                choiceConfig.put("isEnabled", choice.getIsEnabled());
                choiceConfig.put("stepCondition", choice.getStepCondition());
                choiceConfig.put("prerequisites", choice.getPrerequisites());
                choiceConfig.put("exclusions", choice.getExclusions());
                choiceConfigs.add(choiceConfig);
            }
            config.put("choices", choiceConfigs);
            
            // 时间戳
            config.put("configVersion", "1.0");
            config.put("lastModified", LocalDateTime.now());
            
            return config;
            
        } catch (Exception e) {
            log.error("获取状态机配置失败: 场景ID={}", scenarioId, e);
            return new HashMap<>();
        }
    }
    
    @Override
    public void updateStateMachineConfig(String scenarioId, Map<String, Object> config) {
        log.info("更新状态机配置: 场景ID={}", scenarioId);
        
        try {
            Scenario scenario = scenarioRepository.findById(scenarioId)
                .orElseThrow(() -> new RuntimeException("场景不存在"));
            
            // 验证配置格式
            if (config == null || config.isEmpty()) {
                throw new IllegalArgumentException("配置不能为空");
            }
            
            // 更新场景基础信息
            // 注意：Scenario实体不支持setDifficulty方法，难度等级为只读属性
            // if (config.containsKey("difficulty")) {
            //     scenario.setDifficulty((String) config.get("difficulty"));
            // }
            
            // 更新选择项配置
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> choiceConfigs = (List<Map<String, Object>>) config.get("choices");
            if (choiceConfigs != null) {
                for (Map<String, Object> choiceConfig : choiceConfigs) {
                    String choiceId = (String) choiceConfig.get("id");
                    ScenarioChoice choice = scenarioChoiceRepository.findById(choiceId).orElse(null);
                    if (choice != null) {
                        if (choiceConfig.containsKey("isEnabled")) {
                            choice.setIsEnabled((Boolean) choiceConfig.get("isEnabled"));
                        }
                        if (choiceConfig.containsKey("orderIndex")) {
                            choice.setOrderIndex((Integer) choiceConfig.get("orderIndex"));
                        }
                        if (choiceConfig.containsKey("stepCondition")) {
                            choice.setStepCondition((Integer) choiceConfig.get("stepCondition"));
                        }
                        scenarioChoiceRepository.save(choice);
                    }
                }
            }
            
            // 保存场景更新
            scenario.setUpdatedAt(LocalDateTime.now());
            scenarioRepository.save(scenario);
            
            // 记录更新日志
            log.info("状态机配置更新成功: 场景ID={}, 更新项数={}", scenarioId, config.size());
            
        } catch (Exception e) {
            log.error("更新状态机配置失败: 场景ID={}", scenarioId, e);
            throw e;
        }
    }
}