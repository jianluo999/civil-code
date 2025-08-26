package com.civilcode.cases.service;

import com.civilcode.cases.entity.CaseAnalysis;
import com.civilcode.cases.entity.LegalCase;

/**
 * 案例智能分析服务接口
 */
public interface CaseAnalysisService {
    
    /**
     * 对案例进行智能分析
     * @param legalCase 法律案例
     * @return 分析结果
     */
    CaseAnalysis analyzeCase(LegalCase legalCase);

    /**
     * 获取案例的最新分析结果
     * @param caseId 案例ID
     * @return 分析结果
     */
    CaseAnalysis getLatestAnalysis(Long caseId);

    /**
     * 获取案例的所有分析历史
     * @param caseId 案例ID
     * @return 分析结果列表
     */
    java.util.List<CaseAnalysis> getAnalysisHistory(Long caseId);

    /**
     * 比较两个版本的分析结果
     * @param analysisId1 分析结果1的ID
     * @param analysisId2 分析结果2的ID
     * @return 比较结果
     */
    java.util.Map<String, Object> compareAnalysis(Long analysisId1, Long analysisId2);
}
