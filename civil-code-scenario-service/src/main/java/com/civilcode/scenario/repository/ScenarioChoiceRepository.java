package com.civilcode.scenario.repository;

import com.civilcode.scenario.entity.ScenarioChoice;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 场景选择项数据访问接口
 * 如法律条文的选择库，管理每个场景中的所有可能选择
 */
@Repository
public interface ScenarioChoiceRepository extends MongoRepository<ScenarioChoice, String> {
    
    /**
     * 根据场景ID查找所有选择项
     * 如查找某个案件类型的所有可能处理方式
     */
    List<ScenarioChoice> findByScenarioIdOrderByOrderIndexAsc(String scenarioId);
    
    /**
     * 根据场景ID查找启用的选择项
     * 如查找某个案件类型的所有有效处理方式
     */
    @Query("{'scenarioId': ?0, 'isEnabled': true}")
    List<ScenarioChoice> findEnabledChoicesByScenarioId(String scenarioId);
    
    /**
     * 根据选择类型查找选择项
     * 如查找所有合法合规类型的选择
     */
    List<ScenarioChoice> findByChoiceType(ScenarioChoice.ChoiceType choiceType);
    
    /**
     * 根据法律风险等级查找选择项
     * 如查找所有高风险的法律选择
     */
    List<ScenarioChoice> findByLegalRiskLevel(ScenarioChoice.LegalRiskLevel legalRiskLevel);
    
    /**
     * 查找正确的选择项
     * 如查找标准答案或最佳实践
     */
    @Query("{'isCorrect': true}")
    List<ScenarioChoice> findCorrectChoices();
    
    /**
     * 根据场景ID查找正确选择项
     * 如查找某个案件的标准处理方式
     */
    @Query("{'scenarioId': ?0, 'isCorrect': true}")
    List<ScenarioChoice> findCorrectChoicesByScenarioId(String scenarioId);
    
    /**
     * 根据道德权重范围查找选择项
     * 如查找道德分量较重的选择
     */
    @Query("{'moralWeight': {$gte: ?0, $lte: ?1}}")
    List<ScenarioChoice> findChoicesByMoralWeightRange(Double minWeight, Double maxWeight);
    
    /**
     * 根据经验值奖励查找选择项
     * 如查找高经验值的学习选择
     */
    @Query("{'experienceReward': {$gte: ?0}}")
    List<ScenarioChoice> findChoicesByMinExperienceReward(Integer minReward);
    
    /**
     * 根据相关法条查找选择项
     * 如查找涉及特定法条的选择
     */
    @Query("{'relatedArticles': ?0}")
    List<ScenarioChoice> findChoicesByRelatedArticle(String articleNumber);
    
    /**
     * 查找高道德权重的选择项
     * 如查找具有重要道德意义的选择
     */
    @Query("{'moralWeight': {$gte: 0.8}}")
    List<ScenarioChoice> findHighMoralWeightChoices();
    
    /**
     * 查找有提示的选择项
     * 如查找提供学习指导的选择
     */
    @Query("{'choiceHint': {$exists: true, $ne: null, $ne: ''}}")
    List<ScenarioChoice> findChoicesWithHints();
    
    /**
     * 根据场景ID统计选择项数量
     * 如统计某个案件类型的选择复杂度
     */
    long countByScenarioId(String scenarioId);
    
    /**
     * 根据场景ID统计启用的选择项数量
     * 如统计某个案件类型的有效选择数量
     */
    @Query(value = "{'scenarioId': ?0, 'isEnabled': true}", count = true)
    long countEnabledChoicesByScenarioId(String scenarioId);
    
    /**
     * 查找需要特定显示条件的选择项
     * 如查找有条件显示的高级选择
     */
    @Query("{'displayConditions': {$exists: true, $ne: null}}")
    List<ScenarioChoice> findChoicesWithDisplayConditions();
    
    /**
     * 根据后续场景ID查找选择项
     * 如查找会导向特定后续场景的选择
     */
    List<ScenarioChoice> findByNextScenarioId(String nextScenarioId);
    
    /**
     * 查找会触发后续场景的选择项
     * 如查找有连续剧情的选择
     */
    @Query("{'nextScenarioId': {$exists: true, $ne: null}}")
    List<ScenarioChoice> findChoicesWithNextScenario();
    
    /**
     * 根据场景和排序范围查找选择项
     * 如查找某个场景中特定步骤的选择
     */
    @Query("{'scenarioId': ?0, 'orderIndex': {$gte: ?1, $lte: ?2}}")
    List<ScenarioChoice> findChoicesByScenarioAndOrderRange(String scenarioId, Integer startIndex, Integer endIndex);
    
    /**
     * 根据场景ID按排序顺序查找选择项
     */
    List<ScenarioChoice> findByScenarioIdOrderBySortOrder(String scenarioId);
}