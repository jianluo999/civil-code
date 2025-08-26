package com.civilcode.legal.service;

import com.civilcode.legal.entity.LegalDocument;
import com.civilcode.legal.entity.LitigationProcess;

import java.util.List;
import java.util.Map;

/**
 * 诉讼流程模拟服务接口 - 正义实现的数字化引擎
 * 
 * "模拟如演练，让复杂的诉讼程序变得可感可知；
 *  服务似桥梁，连接理论学习与实践体验"
 */
public interface LitigationSimulationService {
    
    /**
     * 创建新的诉讼流程模拟 - 正义之旅的起点
     * 
     * @param userId 用户ID
     * @param caseTitle 案件标题
     * @param caseType 案件类型
     * @param simulationMode 模拟模式
     * @return 创建的诉讼流程
     */
    LitigationProcess createLitigationSimulation(Long userId, String caseTitle, 
        LitigationProcess.CaseType caseType, LitigationProcess.SimulationMode simulationMode);
    
    /**
     * 推进诉讼流程到下一阶段 - 正义的步步前行
     * 
     * @param litigationId 诉讼流程ID
     * @param nextStage 下一阶段
     * @param stageData 阶段相关数据
     * @return 更新后的诉讼流程
     */
    LitigationProcess advanceToNextStage(Long litigationId, 
        LitigationProcess.LitigationStage nextStage, Map<String, Object> stageData);
    
    /**
     * 获取当前阶段的操作指南 - 智慧的引导
     * 
     * @param litigationId 诉讼流程ID
     * @return 操作指南
     */
    Map<String, Object> getCurrentStageGuidance(Long litigationId);
    
    /**
     * 提交阶段任务 - 每一步的具体行动
     * 
     * @param litigationId 诉讼流程ID
     * @param taskType 任务类型
     * @param taskData 任务数据
     * @return 任务提交结果
     */
    Map<String, Object> submitStageTask(Long litigationId, String taskType, 
        Map<String, Object> taskData);
    
    /**
     * 生成法律文书 - 程序正义的载体
     * 
     * @param litigationId 诉讼流程ID
     * @param documentType 文书类型
     * @param documentParams 文书参数
     * @return 生成的法律文书
     */
    LegalDocument generateLegalDocument(Long litigationId, 
        LegalDocument.DocumentType documentType, Map<String, Object> documentParams);
    
    /**
     * 审核法律文书 - 质量的把关
     * 
     * @param documentId 文书ID
     * @param approved 是否通过
     * @param comments 审核意见
     * @return 审核结果
     */
    boolean reviewLegalDocument(Long documentId, boolean approved, String comments);
    
    /**
     * 计算诉讼费用 - 正义的成本核算
     * 
     * @param litigationId 诉讼流程ID
     * @return 费用计算结果
     */
    Map<String, Object> calculateLitigationFees(Long litigationId);
    
    /**
     * 模拟庭审过程 - 法庭的庄严体验
     * 
     * @param litigationId 诉讼流程ID
     * @param hearingData 庭审数据
     * @return 庭审结果
     */
    Map<String, Object> simulateCourtHearing(Long litigationId, 
        Map<String, Object> hearingData);
    
    /**
     * 生成判决结果 - 正义的最终体现
     * 
     * @param litigationId 诉讼流程ID
     * @param judgmentData 判决数据
     * @return 判决结果
     */
    Map<String, Object> generateJudgment(Long litigationId, 
        Map<String, Object> judgmentData);
    
    /**
     * 执行判决 - 正义的落地实现
     * 
     * @param litigationId 诉讼流程ID
     * @param executionData 执行数据
     * @return 执行结果
     */
    Map<String, Object> executeJudgment(Long litigationId, 
        Map<String, Object> executionData);
    
    /**
     * 获取诉讼流程详情 - 全程的透明展示
     * 
     * @param litigationId 诉讼流程ID
     * @return 流程详情
     */
    LitigationProcess getLitigationDetails(Long litigationId);
    
    /**
     * 获取用户的诉讼历史 - 学习轨迹的记录
     * 
     * @param userId 用户ID
     * @return 诉讼历史列表
     */
    List<LitigationProcess> getUserLitigationHistory(Long userId);
    
    /**
     * 评估用户表现 - 学习效果的量化
     * 
     * @param litigationId 诉讼流程ID
     * @return 评估结果
     */
    Map<String, Object> evaluateUserPerformance(Long litigationId);
    
    /**
     * 获取流程统计信息 - 整体运行状况
     * 
     * @return 统计信息
     */
    Map<String, Object> getProcessStatistics();
    
    /**
     * 重置诉讼流程 - 重新开始的机会
     * 
     * @param litigationId 诉讼流程ID
     * @param resetToStage 重置到的阶段
     * @return 重置结果
     */
    boolean resetLitigationProcess(Long litigationId, 
        LitigationProcess.LitigationStage resetToStage);
    
    /**
     * 暂停诉讼流程 - 中止的智慧
     * 
     * @param litigationId 诉讼流程ID
     * @param reason 暂停原因
     * @return 暂停结果
     */
    boolean suspendLitigationProcess(Long litigationId, String reason);
    
    /**
     * 恢复诉讼流程 - 继续的勇气
     * 
     * @param litigationId 诉讼流程ID
     * @return 恢复结果
     */
    boolean resumeLitigationProcess(Long litigationId);
    
    /**
     * 获取文书模板 - 标准化的智慧
     * 
     * @param documentType 文书类型
     * @param caseType 案件类型
     * @return 文书模板
     */
    String getDocumentTemplate(LegalDocument.DocumentType documentType, 
        LitigationProcess.CaseType caseType);
    
    /**
     * 验证流程步骤 - 程序正义的保障
     * 
     * @param litigationId 诉讼流程ID
     * @param stepData 步骤数据
     * @return 验证结果
     */
    Map<String, Object> validateProcessStep(Long litigationId, 
        Map<String, Object> stepData);
    
    /**
     * 获取相关法条建议 - 法律依据的指引
     * 
     * @param litigationId 诉讼流程ID
     * @param currentStage 当前阶段
     * @return 相关法条列表
     */
    List<Map<String, Object>> getRelevantLegalArticles(Long litigationId, 
        LitigationProcess.LitigationStage currentStage);
}