package com.civilcode.cases.repository;

import com.civilcode.cases.entity.CaseAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 案例分析结果数据访问接口
 */
@Repository
public interface CaseAnalysisRepository extends JpaRepository<CaseAnalysis, Long> {
    
    /**
     * 查找案例的最新分析结果
     */
    Optional<CaseAnalysis> findFirstByLegalCaseIdAndIsLatestTrue(Long caseId);

    /**
     * 查找案例的所有分析历史，按时间倒序排列
     */
    List<CaseAnalysis> findByLegalCaseIdOrderByAnalysisTimeDesc(Long caseId);

    /**
     * 更新案例分析结果的最新状态
     */
    @Modifying
    @Query("UPDATE CaseAnalysis ca SET ca.isLatest = :isLatest WHERE ca.legalCase.id = :caseId")
    void updateIsLatest(Long caseId, boolean isLatest);
}
