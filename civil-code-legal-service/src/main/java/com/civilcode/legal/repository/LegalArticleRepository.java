package com.civilcode.legal.repository;

import com.civilcode.legal.entity.LegalArticle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 法律条文数据访问接口
 */
@Repository
public interface LegalArticleRepository extends JpaRepository<LegalArticle, Long> {
    
    /**
     * 根据法条编号查询
     */
    Optional<LegalArticle> findByArticleNumber(String articleNumber);
    
    /**
     * 根据分类查询
     */
    List<LegalArticle> findByCategory(LegalArticle.ArticleCategory category);
    
    /**
     * 查询推荐学习的法条
     */
    List<LegalArticle> findByIsRecommendedTrueOrderByImportanceLevelDesc();
    
    /**
     * 根据难度等级查询
     */
    List<LegalArticle> findByDifficultyLevel(Integer difficultyLevel);
    
    /**
     * 根据重要性等级查询
     */
    List<LegalArticle> findByImportanceLevelGreaterThanEqualOrderByImportanceLevelDesc(Integer minLevel);
    
    /**
     * 查询核心法条
     */
    List<LegalArticle> findByIsCoreTrue();
    
    /**
     * 内容模糊查询
     */
    List<LegalArticle> findByContentContainingIgnoreCase(String keyword);
    
    /**
     * 标题模糊查询
     */
    List<LegalArticle> findByTitleContainingIgnoreCase(String keyword);
    
    /**
     * 按分类统计数量
     */
    long countByCategory(LegalArticle.ArticleCategory category);
    
    /**
     * 按状态查询
     */
    List<LegalArticle> findByStatus(LegalArticle.ArticleStatus status);
    
    /**
     * 全文搜索（使用MySQL全文索引）
     */
    @Query(value = "SELECT * FROM legal_articles WHERE MATCH(title, content, explanation) AGAINST(:keyword IN NATURAL LANGUAGE MODE)", nativeQuery = true)
    List<LegalArticle> fullTextSearch(@Param("keyword") String keyword);
    
    /**
     * 按章节查询
     */
    List<LegalArticle> findByChapterContainingIgnoreCase(String chapter);
    
    /**
     * 分页查询指定分类的法条
     */
    Page<LegalArticle> findByCategory(LegalArticle.ArticleCategory category, Pageable pageable);
    
    /**
     * 查询热门法条（按查看次数排序）
     */
    List<LegalArticle> findTop10ByOrderByViewCountDesc();
    
    /**
     * 查询最新添加的法条
     */
    List<LegalArticle> findTop10ByOrderByCreatedAtDesc();
}