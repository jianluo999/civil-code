package com.civilcode.scenario.service;

import com.civilcode.scenario.dto.ScenarioDto;
import com.civilcode.scenario.dto.ScenarioTriggerDto;
import com.civilcode.scenario.dto.UserLocationDto;
import com.civilcode.scenario.entity.Scenario;

import java.util.List;
import java.util.Map;

/**
 * 场景触发服务接口
 * 如法律事件的引发机制，在合适的时机触发相应的法律学习场景
 */
public interface ScenarioTriggerService {
    
    /**
     * 根据用户位置触发场景
     * 如在特定地点自然发生的法律事件
     */
    List<Scenario> triggerScenariosByLocation(String userId, UserLocationDto location);
    
    /**
     * 根据用户行为触发场景
     * 如用户的某个动作引发的法律情境
     */
    List<Scenario> triggerScenariosByAction(String userId, String action, Object actionData);
    
    /**
     * 根据时间触发场景
     * 如定时发生的法律事件（如合同到期提醒）
     */
    List<Scenario> triggerScenariosByTime(String userId);
    
    /**
     * 根据用户状态触发场景
     * 如用户的生活状态变化引发的法律学习需求
     */
    List<Scenario> triggerScenariosByUserState(String userId, String stateType, Object stateData);
    
    /**
     * 根据学习进度触发场景
     * 如用户的学习进度达到某个阶段时的进阶场景
     */
    List<Scenario> triggerScenariosByProgress(String userId, String progressType, Object progressData);
    
    /**
     * 手动触发场景
     * 如用户主动选择参与的场景
     */
    Scenario triggerScenarioManually(String userId, String scenarioId);
    
    /**
     * 检查场景触发条件
     * 如验证用户是否满足参与某个场景的条件
     */
    boolean checkTriggerConditions(String userId, String scenarioId);
    
    /**
     * 获取用户可用的场景列表
     * 如查看当前用户可以参与的所有法律场景
     */
    List<Scenario> getAvailableScenarios(String userId, UserLocationDto location);
    
    /**
     * 获取推荐场景
     * 如根据用户画像推荐最适合的法律学习场景
     */
    List<Scenario> getRecommendedScenarios(String userId, int limit);
    
    /**
     * 基于位置触发场景 - Controller层使用
     */
    List<ScenarioDto> triggerLocationBasedScenarios(String userId, String districtId, String buildingId);
    
    /**
     * 基于行为触发场景 - Controller层使用
     */
    List<ScenarioDto> triggerBehaviorBasedScenarios(String userId, String behaviorType, Map<String, Object> behaviorData);
    
    /**
     * 记录场景触发事件
     * 如记录场景触发的历史和统计信息
     */
    void recordTriggerEvent(ScenarioTriggerDto triggerDto);
    
    /**
     * 获取场景触发统计
     * 如分析场景的触发频率和用户参与度
     */
    Object getScenarioTriggerStats(String scenarioId);
    
    /**
     * 批量检查场景触发条件
     * 如为多个用户同时检查可用场景
     */
    List<Scenario> batchCheckTriggerConditions(List<String> userIds, String scenarioId);
}