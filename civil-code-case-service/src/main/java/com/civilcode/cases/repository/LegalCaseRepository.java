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
    List<LegalCase> findByCaseCategory(LegalCase.CaseCategory caseCategory);
    
    /**
     * 根据案件状态查找案例列表
     * 如查找所有已发布的案例
     */
    List<LegalCase> findByStatus(LegalCase.CaseStatus status);
    
    /**
     * 根据难度等级查找案例列表
     * 如按学习难度筛选适合的案例
     */
    List<LegalCase> findByDifficultyLevel(LegalCase.DifficultyLevel difficultyLevel);
    
    /**
     * 查找所有已发布的案例
     * 如查找所有可以学习的判决案例
     */
    @Query("SELECT c FROM LegalCase c WHERE c.status = 'PUBLISHED' AND c.publishedAt IS NOT NULL ORDER BY c.judgmentDate DESC")
    List<LegalCase> findAllPublishedCases();
    
    /**
     * 查找推荐的案例
     * 如查找精品典型案例
     */
    @Query("SELECT c FROM LegalCase c WHERE c.status = 'PUBLISHED' AND c.isRecommended = true ORDER BY c.judgmentDate DESC")
    List<LegalCase> findRecommendedCases();
    
    /**
     * 查找置顶的案例
     * 如查找重要的标杆案例
     */
    @Query("SELECT c FROM LegalCase c WHERE c.status = 'PUBLISHED' AND c.isPinned = true ORDER BY c.judgmentDate DESC")
    List<LegalCase> findPinnedCases();
    
    /**
     * 分页查询案例，支持多条件筛选
     * 如在案例库中进行综合搜索
     */
    @Query("SELECT c FROM LegalCase c WHERE " +
           "(:title IS NULL OR c.title LIKE %:title%) " +
           "AND (:caseType IS NULL OR c.caseType = :caseType) " +
           "AND (:caseCategory IS NULL OR c.caseCategory = :caseCategory) " +
           "AND (:status IS NULL OR c.status = :status) " +
           "AND (:difficultyLevel IS NULL OR c.difficultyLevel = :difficultyLevel) " +
           "AND (:courtName IS NULL OR c.courtName LIKE %:courtName%) " +
           "ORDER BY c.isPinned DESC, c.isRecommended DESC, c.judgmentDate DESC")
    Page<LegalCase> findCasesWithFilters(@Param("title") String title,
                                        @Param("caseType") LegalCase.CaseType caseType,
                                        @Param("caseCategory") LegalCase.CaseCategory caseCategory,
                                        @Param("status") LegalCase.CaseStatus status,
                                        @Param("difficultyLevel") LegalCase.DifficultyLevel difficultyLevel,
                                        @Param("courtName") String courtName,
                                        Pageable pageable);
    
    /**
     * 根据判决日期范围查找案例
     * 如查找某个时期的判决案例
     */
    @Query("SELECT c FROM LegalCase c WHERE c.status = 'PUBLISHED' " +
           "AND c.judgmentDate BETWEEN :startDate AND :endDate " +
           "ORDER BY c.judgmentDate DESC")
    List<LegalCase> findCasesByJudgmentDateRange(@Param("startDate") LocalDate startDate,
                                                @Param("endDate") LocalDate endDate);
    
    /**
     * 根据审理法院查找案例
     * 如查找某个法院的判决案例
     */
    List<LegalCase> findByCourtNameContainingAndStatusOrderByJudgmentDateDesc(String courtName, LegalCase.CaseStatus status);
    
    /**
     * 根据创建者查找案例
     * 如查找某个法官或书记员录入的案例
     */
    List<LegalCase> findByCreatorIdOrderByCreatedAtDesc(Long creatorId);
    
    /**
     * 查找最近发布的案例
     * 如查找最新发布的判决案例
     */
    @Query("SELECT c FROM LegalCase c WHERE c.status = 'PUBLISHED' AND c.publishedAt >= :since ORDER BY c.publishedAt DESC")
    List<LegalCase> findRecentlyPublishedCases(@Param("since") LocalDateTime since);
    
    /**
     * 根据相关法条查找案例
     * 如根据法律条文查找相关的判决案例
     */
    @Query("SELECT c FROM LegalCase c WHERE c.status = 'PUBLISHED' AND JSON_SEARCH(c.applicableLaw, 'one', :articleNumber) IS NOT NULL")
    List<LegalCase> findCasesByApplicableLaw(@Param("articleNumber") String articleNumber);
    
    /**
     * 查找高质量案例（根据教育价值、社会影响等评分）
     * 如查找具有重要教育意义的典型案例
     */
    @Query("SELECT c FROM LegalCase c WHERE c.status = 'PUBLISHED' " +
           "AND c.educationalValue >= :minEducationalValue " +
           "AND c.socialImpact >= :minSocialImpact " +
           "ORDER BY (c.educationalValue + c.socialImpact + c.typicalityScore) DESC")
    List<LegalCase> findHighQualityCases(@Param("minEducationalValue") Integer minEducationalValue,
                                        @Param("minSocialImpact") Integer minSocialImpact);
    
    /**
     * 统计各类型案例数量
     * 如统计各种案件类型的分布情况
     */
    @Query("SELECT c.caseType, COUNT(c) FROM LegalCase c WHERE c.status = 'PUBLISHED' GROUP BY c.caseType")
    List<Object[]> countCasesByCaseType();
    
    /**
     * 统计各分类案例数量
     * 如统计民法典各编的案例分布
     */
    @Query("SELECT c.caseCategory, COUNT(c) FROM LegalCase c WHERE c.status = 'PUBLISHED' GROUP BY c.caseCategory")
    List<Object[]> countCasesByCaseCategory();
    
    /**
     * 统计各难度等级案例数量
     * 如统计不同学习难度的案例分布
     */
    @Query("SELECT c.difficultyLevel, COUNT(c) FROM LegalCase c WHERE c.status = 'PUBLISHED' GROUP BY c.difficultyLevel")
    List<Object[]> countCasesByDifficultyLevel();
    
    /**
     * 检查案件编号是否存在
     * 如检查案件编号是否重复
     */
    boolean existsByCaseNumber(String caseNumber);
    
    /**
     * 查找需要审核的案例
     * 如查找等待审查的案例
     */
    List<LegalCase> findByStatusOrderByCreatedAtAsc(LegalCase.CaseStatus status);
    
    /**
     * 查找热门案例（根据浏览量、收藏量等指标）
     * 如查找最受关注的案例
     */
    @Query("SELECT c FROM LegalCase c WHERE c.status = 'PUBLISHED' " +
           "ORDER BY (c.viewCount * 0.3 + c.favoriteCount * 0.5 + c.shareCount * 0.2) DESC")
    Page<LegalCase> findPopularCases(Pageable pageable);
    
    /**
     * 查找相似案例（根据案例ID查找相关案例）
     * 如查找与当前案例相似的其他判决
     */
    @Query("SELECT c FROM LegalCase c WHERE c.status = 'PUBLISHED' AND c.id != :caseId " +
           "AND (c.caseType = :caseType OR c.caseCategory = :caseCategory) " +
           "ORDER BY c.judgmentDate DESC")
    List<LegalCase> findSimilarCases(@Param("caseId") Long caseId,
                                    @Param("caseType") LegalCase.CaseType caseType,
                                    @Param("caseCategory") LegalCase.CaseCategory caseCategory,
                                    Pageable pageable);
    
    /**
     * 全文搜索案例（在标题、摘要、争议焦点中搜索）
     * 如在案例库中进行关键词搜索
     */
    @Query("SELECT c FROM LegalCase c WHERE c.status = 'PUBLISHED' " +
           "AND (c.title LIKE %:keyword% OR c.summary LIKE %:keyword%) " +
           "ORDER BY c.judgmentDate DESC")
    Page<LegalCase> searchCasesByKeyword(@Param("keyword") String keyword, Pageable pageable);
}