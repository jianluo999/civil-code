package com.civilcode.scenario.service;

import com.civilcode.scenario.dto.ChoiceRequestDto;
import com.civilcode.scenario.dto.ChoiceResponseDto;
import com.civilcode.scenario.dto.ScenarioStateDto;
import com.civilcode.scenario.entity.ScenarioSession;

import java.util.List;
import java.util.Map;

/**
 * 场景状态机接口
 * 如法律程序的执行引擎，严格按照法理逻辑推进场景的每一个步骤
 */
public interface ScenarioStateMachine {
    
    /**
     * 初始化场景会话
     * 如案件的立案，建立场景的初始状态
     */
    void initializeSession(ScenarioSession session);
    
    /**
     * 获取当前状态
     * 如查看案件的当前审理状态
     */
    ScenarioStateDto getCurrentState(ScenarioSession session);
    
    /**
     * 处理用户选择
     * 如处理当事人的法律行为，推进场景状态
     */
    ChoiceResponseDto processChoice(ScenarioSession session, ChoiceRequestDto choiceRequest);
    
    /**
     * 获取可用选择项
     * 如查看当前状态下可以采取的法律行动
     */
    List<Object> getAvailableChoices(ScenarioSession session);
    
    /**
     * 状态转换
     * 如案件从一个审理阶段进入下一个阶段
     */
    void transitionToState(ScenarioSession session, String newState, Map<String, Object> transitionData);
    
    /**
     * 检查状态转换条件
     * 如检查是否满足进入下一阶段的条件
     */
    boolean canTransitionTo(ScenarioSession session, String targetState);
    
    /**
     * 计算选择后果
     * 如评估法律行为的后果和影响
     */
    Map<String, Object> calculateConsequences(ScenarioSession session, ChoiceRequestDto choice);
    
    /**
     * 获取学习提示
     * 如法律顾问的专业建议
     */
    String getHint(ScenarioSession session, String hintType);
    
    /**
     * 验证选择的合法性
     * 如检查法律行为是否符合程序要求
     */
    boolean validateChoice(ScenarioSession session, ChoiceRequestDto choice);
    
    /**
     * 计算最终学习成果
     * 如案件结案后的总结和评价
     */
    Map<String, Object> calculateFinalOutcomes(ScenarioSession session, Map<String, Object> endData);
    
    /**
     * 获取状态历史
     * 如查看案件的完整审理历程
     */
    List<Map<String, Object>> getStateHistory(ScenarioSession session);
    
    /**
     * 回滚到上一个状态
     * 如撤销错误的程序步骤
     */
    void rollbackToPreviousState(ScenarioSession session);
    
    /**
     * 获取状态机配置
     * 如查看场景的流程配置
     */
    Map<String, Object> getStateMachineConfig(String scenarioId);
    
    /**
     * 更新状态机配置
     * 如修改场景的流程规则
     */
    void updateStateMachineConfig(String scenarioId, Map<String, Object> config);
}