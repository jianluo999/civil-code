package com.civilcode.legal.repository;

import com.civilcode.legal.entity.LitigationProcess;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 诉讼流程数据访问层 - 正义轨迹的数据守护者
 * 
 * "数据如史册，记录每一次正义的追求；查询似明灯，照亮法理的探索之路"
 */
@Repository
public interface LitigationProcessRepository extends JpaRepository<LitigationProcess, Long> {
    
    /**
     * 根据用户ID查找诉讼历史 - 个人正义之路的回顾
     */
    List<LitigationProcess> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    /**
     * 根据案件编号查找诉讼流程 - 通过编号追溯案件轨迹
     */
    Optional<LitigationProcess> findByCaseNumber(String caseNumber);
    
    /**
     * 根据流程状态统计数量 - 了解整体运行状况
     */
    long countByProcessStatus(LitigationProcess.ProcessStatus status);
    
    /**
     * 根据案件类型统计数量 - 案件分布的数据洞察
     */
    long countByCaseType(LitigationProcess.CaseType caseType);
    
    /**
     * 根据当前阶段查找流程 - 按进度分类管理
     */
    List<LitigationProcess> findByCurrentStage(LitigationProcess.LitigationStage stage);
    
    /**
     * 根据模拟模式查找流程 - 按学习方式分类
     */
    Page<LitigationProcess> findBySimulationMode(
        LitigationProcess.SimulationMode mode, Pageable pageable);
    
    /**
     * 查找用户在指定时间范围内的诉讼流程
     */
    @Query("SELECT lp FROM LitigationProcess lp WHERE lp.userId = :userId " +
           "AND lp.createdAt BETWEEN :startTime AND :endTime")
    List<LitigationProcess> findByUserIdAndTimeRange(
        @Param("userId") Long userId,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime);
    
    /**
     * 查找高分用户的诉讼流程 - 优秀学习案例
     */
    @Query("SELECT lp FROM LitigationProcess lp WHERE lp.learningScore >= :minScore " +
           "ORDER BY lp.learningScore DESC")
    List<LitigationProcess> findHighScoreProcesses(@Param("minScore") Integer minScore);
    
    /**
     * 查找未完成的诉讼流程 - 待继续的学习任务
     */
    @Query("SELECT lp FROM LitigationProcess lp WHERE lp.processStatus = 'ACTIVE' " +
           "AND lp.completionRate < 100")
    List<LitigationProcess> findIncompleteProcesses();
    
    /**
     * 根据法院名称查找诉讼流程
     */
    Page<LitigationProcess> findByCourtNameContaining(String courtName, Pageable pageable);
    
    /**
     * 查找指定完成度范围的流程
     */
    @Query("SELECT lp FROM LitigationProcess lp WHERE lp.completionRate BETWEEN :minRate AND :maxRate")
    List<LitigationProcess> findByCompletionRateRange(
        @Param("minRate") Integer minRate, 
        @Param("maxRate") Integer maxRate);
    
    /**
     * 统计各阶段的流程数量 - 流程分布分析
     */
    @Query("SELECT lp.currentStage, COUNT(lp) FROM LitigationProcess lp " +
           "GROUP BY lp.currentStage ORDER BY COUNT(lp) DESC")
    List<Object[]> countByCurrentStage();
    
    /**
     * 统计各模拟模式的使用情况
     */
    @Query("SELECT lp.simulationMode, COUNT(lp) FROM LitigationProcess lp " +
           "GROUP BY lp.simulationMode")
    List<Object[]> countBySimulationMode();
    
    /**
     * 查找最近活跃的诉讼流程
     */
    @Query("SELECT lp FROM LitigationProcess lp WHERE lp.updatedAt >= :since " +
           "ORDER BY lp.updatedAt DESC")
    List<LitigationProcess> findRecentlyActive(@Param("since") LocalDateTime since);
    
    /**
     * 查找长时间未更新的流程 - 可能需要提醒的案件
     */
    @Query("SELECT lp FROM LitigationProcess lp WHERE lp.processStatus = 'ACTIVE' " +
           "AND lp.updatedAt < :threshold")
    List<LitigationProcess> findStaleProcesses(@Param("threshold") LocalDateTime threshold);
    
    /**
     * 根据案件类型和阶段查找流程
     */
    List<LitigationProcess> findByCaseTypeAndCurrentStage(
        LitigationProcess.CaseType caseType, 
        LitigationProcess.LitigationStage stage);
    
    /**
     * 查找用户的最新诉讼流程
     */
    @Query("SELECT lp FROM LitigationProcess lp WHERE lp.userId = :userId " +
           "ORDER BY lp.createdAt DESC")
    List<LitigationProcess> findLatestByUserId(@Param("userId") Long userId, Pageable pageable);
    
    /**
     * 统计用户的学习进度 - 个人成长轨迹
     */
    @Query("SELECT AVG(lp.completionRate), AVG(lp.learningScore), COUNT(lp) " +
           "FROM LitigationProcess lp WHERE lp.userId = :userId")
    Object[] getUserLearningStats(@Param("userId") Long userId);
    
    /**
     * 查找相似案件 - 基于案件类型和关键词
     */
    @Query("SELECT lp FROM LitigationProcess lp WHERE lp.caseType = :caseType " +
           "AND (lp.caseTitle LIKE %:keyword% OR lp.caseFacts LIKE %:keyword%) " +
           "AND lp.id != :excludeId")
    List<LitigationProcess> findSimilarCases(
        @Param("caseType") LitigationProcess.CaseType caseType,
        @Param("keyword") String keyword,
        @Param("excludeId") Long excludeId,
        Pageable pageable);
    
    /**
     * 查找需要执行的判决 - 进入执行阶段的案件
     */
    @Query("SELECT lp FROM LitigationProcess lp WHERE lp.currentStage = 'JUDGMENT' " +
           "AND lp.judgmentResult IS NOT NULL")
    List<LitigationProcess> findCasesForExecution();
    
    /**
     * 统计月度诉讼流程创建数量 - 使用趋势分析
     */
    @Query("SELECT YEAR(lp.createdAt), MONTH(lp.createdAt), COUNT(lp) " +
           "FROM LitigationProcess lp " +
           "GROUP BY YEAR(lp.createdAt), MONTH(lp.createdAt) " +
           "ORDER BY YEAR(lp.createdAt) DESC, MONTH(lp.createdAt) DESC")
    List<Object[]> getMonthlyCreationStats();
    
    /**
     * 查找优秀学习案例 - 用于教学展示
     */
    @Query("SELECT lp FROM LitigationProcess lp WHERE lp.processStatus = 'COMPLETED' " +
           "AND lp.learningScore >= 90 AND lp.completionRate = 100")
    List<LitigationProcess> findExcellentLearningCases();
    
    /**
     * 根据审判程序查找流程
     */
    List<LitigationProcess> findByTrialProcedure(LitigationProcess.TrialProcedure procedure);
    
    /**
     * 查找包含特定争议焦点的案件
     */
    @Query(value = "SELECT * FROM litigation_processes lp WHERE " +
                   "JSON_SEARCH(lp.dispute_points, 'one', :disputePoint) IS NOT NULL",
           nativeQuery = true)
    List<LitigationProcess> findByDisputePoint(@Param("disputePoint") String disputePoint);
    
    /**
     * 查找使用特定法条的案件
     */
    @Query(value = "SELECT * FROM litigation_processes lp WHERE " +
                   "JSON_SEARCH(lp.applicable_laws, 'one', :legalArticle) IS NOT NULL",
           nativeQuery = true)
    List<LitigationProcess> findByApplicableLaw(@Param("legalArticle") String legalArticle);
}