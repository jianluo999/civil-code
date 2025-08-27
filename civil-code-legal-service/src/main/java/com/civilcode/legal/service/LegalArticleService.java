package com.civilcode.legal.service;

import com.civilcode.legal.entity.LegalArticle;
import com.civilcode.legal.repository.LegalArticleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 法条数据服务
 * 提供民法典法条的查询和管理功能
 */
@Service
public class LegalArticleService {
    
    @Autowired
    private LegalArticleRepository legalArticleRepository;
    
    /**
     * 根据ID查询法条
     */
    public Optional<LegalArticle> findById(Long id) {
        return legalArticleRepository.findById(id);
    }
    
    /**
     * 根据法条编号查询
     */
    public Optional<LegalArticle> findByArticleNumber(String articleNumber) {
        return legalArticleRepository.findByArticleNumber(articleNumber);
    }
    
    /**
     * 根据分类查询法条
     */
    public List<LegalArticle> findByCategory(LegalArticle.ArticleCategory category) {
        return legalArticleRepository.findByCategory(category);
    }
    
    /**
     * 分页查询所有法条
     */
    public Page<LegalArticle> findAll(Pageable pageable) {
        return legalArticleRepository.findAll(pageable);
    }
    
    /**
     * 根据重要性查询推荐法条
     */
    public List<LegalArticle> findRecommendedArticles() {
        return legalArticleRepository.findByIsRecommendedTrueOrderByImportanceLevelDesc();
    }
    
    /**
     * 根据难度等级查询法条
     */
    public List<LegalArticle> findByDifficultyLevel(Integer difficultyLevel) {
        return legalArticleRepository.findByDifficultyLevel(difficultyLevel);
    }
    
    /**
     * 全文搜索法条
     */
    public List<LegalArticle> searchByContent(String keyword) {
        return legalArticleRepository.findByContentContainingIgnoreCase(keyword);
    }
    
    /**
     * 增加查看次数
     */
    public void incrementViewCount(Long id) {
        legalArticleRepository.findById(id).ifPresent(article -> {
            article.incrementViewCount();
            legalArticleRepository.save(article);
        });
    }
    
    /**
     * 获取统计信息
     */
    public long getTotalCount() {
        return legalArticleRepository.count();
    }
    
    /**
     * 按分类统计
     */
    public long getCountByCategory(LegalArticle.ArticleCategory category) {
        return legalArticleRepository.countByCategory(category);
    }
}