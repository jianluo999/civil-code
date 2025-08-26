package com.civilcode.cases.repository;

import com.civilcode.cases.entity.LegalCase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 法律案例数据访问接口
 * 如司法档案管理员，守护着每一个正义判决的记录
 */
@Repository
public interface LegalCaseRepository extends JpaRepository<LegalCase, Long> {
    
    /**
     * 根据案件编号查找案例
     * 如通过案件编号查找具体判决书
     */
    Optional<LegalCase> findByCaseNumber(String caseNumber);
    
    /**
     * 根据案件类型查找案例列表
     * 如按案件性质分类查找
     */
    List<LegalCase> findByCaseType(LegalCase.CaseType caseType);
    
    /**
     * 根据案件分类查找案例列表
     * 如按民法典编章分类查找
     */
    List<LegalCase> findByCategory(String category);
    
    /**
    
    /**
     * 根据难度等级查找案例列表
     * 如按学习难度筛选适合的案例
     */
    List<LegalCase> findByDifficultyLevel(LegalCase.DifficultyLevel difficultyLevel);
    
    /**
     * 查找所有案例
     * 如查找所有可以学习的判决案例
     */
    @Query("SELECT c FROM LegalCase c ORDER BY c.judgmentDate DESC")
    List<LegalCase> findAllPublishedCases();
    
    /**
    /**
     * 查找推荐的案例（按浏览量排序）
     * 如查找精品典型案例
     */
    @Query("SELECT c FROM LegalCase c ORDER BY c.viewCount DESC")
    List<LegalCase> findRecommendedCases();
    
    /**
     * 查找置顶的案例（按点赞数排序）
     * 如查找重要的标杆案例
     */
    @Query("SELECT c FROM LegalCase c ORDER BY c.likeCount DESC")
    List<LegalCase> findPinnedCases();
    
    /**
     * 分页查询案例，支持多条件筛选
     * 如在案例库中进行综合搜索
     */
    @Query("SELECT c FROM LegalCase c WHERE " +
           "(:title IS NULL OR c.title LIKE %:title%) " +
           "AND (:caseType IS NULL OR c.caseType = :caseType) " +
           "AND (:caseCategory IS NULL OR c.category = :caseCategory) " +
           "AND (:difficultyLevel IS NULL OR c.difficultyLevel = :difficultyLevel) " +
           "AND (:courtName IS NULL OR c.courtName LIKE %:courtName%) " +
           "ORDER BY c.judgmentDate DESC")
    Page<LegalCase> findCasesWithFilters(@Param("title") String title,
                                       @Param("caseType") LegalCase.CaseType caseType,
                                       @Param("caseCategory") LegalCase.CaseCategory caseCategory,
                                       @Param("difficultyLevel") LegalCase.DifficultyLevel difficultyLevel,
                                       @Param("courtName") String courtName,
                                       Pageable pageable);
    
    /**
     * 根据判决日期范围查找案例
     * 如查找某个时期的判决案例
     */
    @Query("SELECT c FROM LegalCase c WHERE c.judgmentDate BETWEEN :startDate AND :endDate " +
           "ORDER BY c.judgmentDate DESC")
    List<LegalCase> findCasesByJudgmentDateRange(@Param("startDate") LocalDate startDate,
                                                @Param("endDate") LocalDate endDate);
    
    /**
     * 根据审理法院查找案例
     * 如查找某个法院的判决案例
     */
    List<LegalCase> findByCourtNameContainingOrderByJudgmentDateDesc(String courtName);
    
    /**
     * 根据创建时间查找案例
     * 如查找最近录入的案例
     */
    List<LegalCase> findAllByOrderByCreatedAtDesc();
    
    /**
     * 查找最近创建的案例
     * 如查找最新录入的判决案例
     */
    @Query("SELECT c FROM LegalCase c WHERE c.createdAt >= :since ORDER BY c.createdAt DESC")
    List<LegalCase> findRecentlyPublishedCases(@Param("since") LocalDateTime since);
    
    /**
     * 根据相关法条查找案例
     * 如根据法律条文查找相关的判决案例
     */
    @Query("SELECT c FROM LegalCase c WHERE c.legalBasis LIKE %:articleNumber%")
    List<LegalCase> findCasesByApplicableLaw(@Param("articleNumber") String articleNumber);
    
    /**
     * 查找高质量案例（根据浏览量等指标）
     * 如查找具有重要教育意义的典型案例
     */
    @Query("SELECT c FROM LegalCase c WHERE c.viewCount >= :minViewCount ORDER BY c.viewCount DESC")
    List<LegalCase> findHighQualityCases(@Param("minViewCount") Long minViewCount);
    
    /**
     * 统计各类型案例数量
     * 如统计各种案件类型的分布情况
     */
    @Query("SELECT c.caseType, COUNT(c) FROM LegalCase c GROUP BY c.caseType")
    List<Object[]> countCasesByCaseType();
    
    /**
     * 统计各分类案例数量
     * 如统计民法典各编的案例分布
     */
    @Query("SELECT c.category, COUNT(c) FROM LegalCase c GROUP BY c.category")
    List<Object[]> countCasesByCaseCategory();
    
    /**
     * 统计各难度等级案例数量
     * 如统计不同学习难度的案例分布
     */
    @Query("SELECT c.difficultyLevel, COUNT(c) FROM LegalCase c GROUP BY c.difficultyLevel")
    List<Object[]> countCasesByDifficultyLevel();
    
    /**
     * 检查案件编号是否存在
     * 如检查案件编号是否重复
     */
    boolean existsByCaseNumber(String caseNumber);
    
    /**
     * 查找所有案例按创建时间排序
     * 如查找等待审查的案例
     */
    List<LegalCase> findAllByOrderByCreatedAtAsc();
    
    /**
     * 查找热门案例（根据浏览量等指标）
     * 如查找最受关注的案例
     */
    @Query("SELECT c FROM LegalCase c ORDER BY c.viewCount DESC")
    Page<LegalCase> findPopularCases(Pageable pageable);
    
    /**
     * 查找相似案例（根据案例ID查找相关案例）
     * 如查找与当前案例相似的其他判决
     */
    @Query("SELECT c FROM LegalCase c WHERE c.id != :caseId " +
           "AND (c.caseType = :caseType OR c.category = :caseCategory) " +
           "ORDER BY c.judgmentDate DESC")
    List<LegalCase> findSimilarCases(@Param("caseId") Long caseId,
                                    @Param("caseType") LegalCase.CaseType caseType,
                                    @Param("caseCategory") LegalCase.CaseCategory caseCategory,
                                    Pageable pageable);
    
    /**
     * 全文搜索案例（在标题、摘要中搜索）
     * 如在案例库中进行关键词搜索
     */
    @Query("SELECT c FROM LegalCase c WHERE c.title LIKE %:keyword% OR c.summary LIKE %:keyword% " +
           "ORDER BY c.judgmentDate DESC")
    Page<LegalCase> searchCasesByKeyword(@Param("keyword") String keyword, Pageable pageable);
}