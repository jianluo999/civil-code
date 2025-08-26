package com.civilcode.legal.repository;

import com.civilcode.legal.entity.LegalArticle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 法律条文数据访问接口
 * 如法典的守护者，精心管理着每一条法律条文的神圣文字
 */
@Repository
public interface LegalArticleRepository extends JpaRepository<LegalArticle, Long> {
    
    /**
     * 根据法条编号查找法条
     * 如通过条文编号查找具体法律条文
     */
    Optional<LegalArticle> findByArticleNumber(String articleNumber);
    
    /**
     * 根据法条分类查找法条列表
     * 如按民法典编章分类查找
     */
    List<LegalArticle> findByCategory(LegalArticle.ArticleCategory category);
    
    /**
     * 根据法条状态查找法条列表
     * 如查找所有有效的法律条文
     */
    List<LegalArticle> findByStatus(LegalArticle.ArticleStatus status);
    
    /**
     * 根据章节查找法条列表
     * 如查找某个章节的所有条文
     */
    List<LegalArticle> findByChapterOrderByArticleNumberAsc(String chapter);
    
    /**
     * 根据节次查找法条列表
     * 如查找某个节次的所有条文
     */
    List<LegalArticle> findBySectionOrderByArticleNumberAsc(String section);
    
    /**
     * 查找所有有效的法条
     * 如查找所有现行有效的法律条文
     */
    @Query("SELECT a FROM LegalArticle a WHERE a.status = 'EFFECTIVE' " +
           "AND (a.effectiveDate IS NULL OR a.effectiveDate <= CURRENT_DATE) " +
           "AND (a.abolishedDate IS NULL OR a.abolishedDate > CURRENT_DATE) " +
           "ORDER BY a.articleNumber ASC")
    List<LegalArticle> findAllEffectiveArticles();
    
    /**
     * 查找核心条文
     * 如查找最重要的基础法律条文
     */
    @Query("SELECT a FROM LegalArticle a WHERE a.status = 'EFFECTIVE' AND a.isCore = true ORDER BY a.importanceLevel DESC")
    List<LegalArticle> findCoreArticles();
    
    /**
     * 查找推荐学习的条文
     * 如查找适合初学者的重点条文
     */
    @Query("SELECT a FROM LegalArticle a WHERE a.status = 'EFFECTIVE' AND a.isRecommended = true ORDER BY a.importanceLevel DESC")
    List<LegalArticle> findRecommendedArticles();
    
    /**
     * 分页查询法条，支持多条件筛选
     * 如在法条库中进行综合搜索
     */
    @Query("SELECT a FROM LegalArticle a WHERE " +
           "(:articleNumber IS NULL OR a.articleNumber LIKE %:articleNumber%) " +
           "AND (:category IS NULL OR a.category = :category) " +
           "AND (:status IS NULL OR a.status = :status) " +
           "AND (:chapter IS NULL OR a.chapter LIKE %:chapter%) " +
           "AND (:keyword IS NULL OR a.content LIKE %:keyword% OR a.explanation LIKE %:keyword%) " +
           "ORDER BY a.articleNumber ASC")
    Page<LegalArticle> findArticlesWithFilters(@Param("articleNumber") String articleNumber,
                                              @Param("category") LegalArticle.ArticleCategory category,
                                              @Param("status") LegalArticle.ArticleStatus status,
                                              @Param("chapter") String chapter,
                                              @Param("keyword") String keyword,
                                              Pageable pageable);
    
    /**
     * 根据重要程度查找法条
     * 如查找最重要的法律条文
     */
    @Query("SELECT a FROM LegalArticle a WHERE a.status = 'EFFECTIVE' " +
           "AND a.importanceLevel >= :minImportanceLevel " +
           "ORDER BY a.importanceLevel DESC")
    List<LegalArticle> findArticlesByImportanceLevel(@Param("minImportanceLevel") Integer minImportanceLevel);
    
    /**
     * 根据使用频率查找法条
     * 如查找最常用的法律条文
     */
    @Query("SELECT a FROM LegalArticle a WHERE a.status = 'EFFECTIVE' " +
           "AND a.usageFrequency >= :minUsageFrequency " +
           "ORDER BY a.usageFrequency DESC")
    List<LegalArticle> findArticlesByUsageFrequency(@Param("minUsageFrequency") Integer minUsageFrequency);
    
    /**
     * 根据理解难度查找法条
     * 如按学习难度筛选适合的条文
     */
    @Query("SELECT a FROM LegalArticle a WHERE a.status = 'EFFECTIVE' " +
           "AND (:maxDifficultyLevel IS NULL OR a.difficultyLevel <= :maxDifficultyLevel) " +
           "ORDER BY a.difficultyLevel ASC")
    List<LegalArticle> findArticlesByDifficultyLevel(@Param("maxDifficultyLevel") Integer maxDifficultyLevel);
    
    /**
     * 根据生效日期范围查找法条
     * 如查找某个时期生效的法律条文
     */
    @Query("SELECT a FROM LegalArticle a WHERE a.status = 'EFFECTIVE' " +
           "AND a.effectiveDate BETWEEN :startDate AND :endDate " +
           "ORDER BY a.effectiveDate DESC")
    List<LegalArticle> findArticlesByEffectiveDateRange(@Param("startDate") LocalDate startDate,
                                                        @Param("endDate") LocalDate endDate);
    
    /**
     * 根据关键词搜索法条
     * 如在法条内容中搜索特定关键词
     */
    @Query(value = "SELECT * FROM legal_articles a WHERE a.status = 'EFFECTIVE' " +
           "AND JSON_CONTAINS(a.keywords, :keyword) " +
           "ORDER BY a.importance_level DESC", nativeQuery = true)
    List<LegalArticle> findArticlesByKeyword(@Param("keyword") String keyword);
    
    /**
     * 查找相关法条
     * 如查找与指定条文相关的其他条文
     */
    @Query(value = "SELECT * FROM legal_articles a WHERE a.status = 'EFFECTIVE' " +
           "AND JSON_CONTAINS(a.related_articles, :articleNumber) " +
           "ORDER BY a.importance_level DESC", nativeQuery = true)
    List<LegalArticle> findRelatedArticles(@Param("articleNumber") String articleNumber);
    
    /**
     * 统计各分类法条数量
     * 如统计民法典各编的条文数量
     */
    @Query("SELECT a.category, COUNT(a) FROM LegalArticle a WHERE a.status = 'EFFECTIVE' GROUP BY a.category")
    List<Object[]> countArticlesByCategory();
    
    /**
     * 统计各状态法条数量
     * 如统计有效、修正、废止条文的数量
     */
    @Query("SELECT a.status, COUNT(a) FROM LegalArticle a GROUP BY a.status")
    List<Object[]> countArticlesByStatus();
    
    /**
     * 检查法条编号是否存在
     * 如检查条文编号是否重复
     */
    boolean existsByArticleNumber(String articleNumber);
    
    /**
     * 查找热门法条（根据查看量、引用量等指标）
     * 如查找最受关注的法律条文
     */
    @Query("SELECT a FROM LegalArticle a WHERE a.status = 'EFFECTIVE' " +
           "ORDER BY (a.viewCount * 0.3 + a.citationCount * 0.5 + a.favoriteCount * 0.2) DESC")
    Page<LegalArticle> findPopularArticles(Pageable pageable);
    
    /**
     * 全文搜索法条（在标题、内容、解释中搜索）
     * 如在法条库中进行关键词搜索
     */
    @Query("SELECT a FROM LegalArticle a WHERE a.status = 'EFFECTIVE' " +
           "AND (a.title LIKE %:keyword% OR a.content LIKE %:keyword% OR a.explanation LIKE %:keyword%) " +
           "ORDER BY a.importanceLevel DESC")
    Page<LegalArticle> searchArticlesByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 查找需要复习的法条（根据用户学习记录）
     * 如查找用户应该复习的法律条文
     */
    @Query("SELECT a FROM LegalArticle a WHERE a.status = 'EFFECTIVE' " +
           "AND a.id IN :articleIds " +
           "ORDER BY a.difficultyLevel ASC")
    List<LegalArticle> findArticlesForReview(@Param("articleIds") List<Long> articleIds);
    
    /**
     * 查找具有诗意表达的法条
     * 如查找具有法理诗句的条文
     */
    @Query("SELECT a FROM LegalArticle a WHERE a.status = 'EFFECTIVE' " +
           "AND a.legalPoetry IS NOT NULL " +
           "ORDER BY a.importanceLevel DESC")
    List<LegalArticle> findArticlesWithPoetry();
    
    /**
     * 查找具有古代智慧的法条
     * 如查找体现传统法理思想的条文
     */
    @Query("SELECT a FROM LegalArticle a WHERE a.status = 'EFFECTIVE' " +
           "AND a.ancientWisdom IS NOT NULL " +
           "ORDER BY a.importanceLevel DESC")
    List<LegalArticle> findArticlesWithAncientWisdom();
}