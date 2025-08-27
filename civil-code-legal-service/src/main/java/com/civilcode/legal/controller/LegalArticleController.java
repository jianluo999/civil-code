package com.civilcode.legal.controller;

import com.civilcode.common.result.Result;
import com.civilcode.legal.entity.LegalArticle;
import com.civilcode.legal.repository.LegalArticleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 民法典法条控制器 - 法律条文的数字化展示
 * 
 * "代码如法条，逻辑似条理，每一行都承载着法律的智慧与威严"
 */
@Slf4j
@RestController
@RequestMapping("/api/legal/articles")
@RequiredArgsConstructor
public class LegalArticleController {
    
    private final LegalArticleRepository legalArticleRepository;
    
    /**
     * 获取法条列表 - 法律知识的有序展示
     */
    @GetMapping
    public Result<Page<LegalArticle>> getArticles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String chapter,
            @RequestParam(required = false) Integer importanceLevel,
            @RequestParam(required = false) Integer difficultyLevel,
            @RequestParam(required = false) Boolean isCore,
            @RequestParam(required = false) Boolean isRecommended,
            @RequestParam(defaultValue = "articleNumber") String sort,
            @RequestParam(defaultValue = "asc") String order) {
        
        log.info("获取法条列表: page={}, size={}, keyword={}, category={}", 
            page, size, keyword, category);
        
        try {
            // 创建排序对象
            Sort.Direction direction = "desc".equalsIgnoreCase(order) ? 
                Sort.Direction.DESC : Sort.Direction.ASC;
            Sort sortObj = Sort.by(direction, sort);
            
            // 创建分页对象
            Pageable pageable = PageRequest.of(page, size, sortObj);
            
            Page<LegalArticle> articles;
            
            // 根据条件查询
            if (keyword != null && !keyword.trim().isEmpty()) {
                // 关键词搜索
                articles = legalArticleRepository.findByContentContainingIgnoreCaseOrKeywordsContainingIgnoreCase(
                    keyword, keyword, pageable);
            } else if (category != null && !category.trim().isEmpty()) {
                // 按分类查询
                articles = legalArticleRepository.findByCategory(category, pageable);
            } else if (chapter != null && !chapter.trim().isEmpty()) {
                // 按章节查询
                articles = legalArticleRepository.findByChapterContaining(chapter, pageable);
            } else if (importanceLevel != null) {
                // 按重要程度查询
                articles = legalArticleRepository.findByImportanceLevelGreaterThanEqual(importanceLevel, pageable);
            } else if (isCore != null && isCore) {
                // 核心法条
                articles = legalArticleRepository.findByIsCore(true, pageable);
            } else if (isRecommended != null && isRecommended) {
                // 推荐法条
                articles = legalArticleRepository.findByIsRecommended(true, pageable);
            } else {
                // 获取所有法条
                articles = legalArticleRepository.findAll(pageable);
            }
            
            return Result.success("法条列表获取成功", articles);
            
        } catch (Exception e) {
            log.error("获取法条列表失败", e);
            return Result.error("获取法条列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据ID获取法条详情
     */
    @GetMapping("/{id}")
    public Result<LegalArticle> getArticleById(@PathVariable Long id) {
        log.info("获取法条详情: id={}", id);
        
        try {
            Optional<LegalArticle> article = legalArticleRepository.findById(id);
            
            if (article.isPresent()) {
                // 增加查看次数
                LegalArticle legalArticle = article.get();
                legalArticle.setViewCount(legalArticle.getViewCount() + 1);
                legalArticleRepository.save(legalArticle);
                
                return Result.success("法条详情获取成功", legalArticle);
            } else {
                return Result.error("法条不存在");
            }
            
        } catch (Exception e) {
            log.error("获取法条详情失败: id={}", id, e);
            return Result.error("获取法条详情失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据法条编号获取法条
     */
    @GetMapping("/number/{articleNumber}")
    public Result<LegalArticle> getArticleByNumber(@PathVariable String articleNumber) {
        log.info("根据编号获取法条: articleNumber={}", articleNumber);
        
        try {
            Optional<LegalArticle> article = legalArticleRepository.findByArticleNumber(articleNumber);
            
            if (article.isPresent()) {
                return Result.success("法条获取成功", article.get());
            } else {
                return Result.error("法条不存在: " + articleNumber);
            }
            
        } catch (Exception e) {
            log.error("根据编号获取法条失败: articleNumber={}", articleNumber, e);
            return Result.error("获取法条失败: " + e.getMessage());
        }
    }
    
    /**
     * 搜索法条
     */
    @GetMapping("/search")
    public Result<Page<LegalArticle>> searchArticles(
            @RequestParam String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        log.info("搜索法条: keyword={}, category={}", keyword, category);
        
        try {
            Pageable pageable = PageRequest.of(page, size, 
                Sort.by(Sort.Direction.DESC, "importanceLevel"));
            
            Page<LegalArticle> articles;
            
            if (category != null && !category.trim().isEmpty()) {
                articles = legalArticleRepository.findByContentContainingIgnoreCaseAndCategory(
                    keyword, category, pageable);
            } else {
                articles = legalArticleRepository.findByContentContainingIgnoreCaseOrKeywordsContainingIgnoreCase(
                    keyword, keyword, pageable);
            }
            
            return Result.success("搜索完成", articles);
            
        } catch (Exception e) {
            log.error("搜索法条失败: keyword={}", keyword, e);
            return Result.error("搜索失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取推荐法条
     */
    @GetMapping("/recommended")
    public Result<List<LegalArticle>> getRecommendedArticles(
            @RequestParam(defaultValue = "10") int limit) {
        
        log.info("获取推荐法条: limit={}", limit);
        
        try {
            Pageable pageable = PageRequest.of(0, limit, 
                Sort.by(Sort.Direction.DESC, "importanceLevel"));
            
            Page<LegalArticle> articles = legalArticleRepository.findByIsRecommended(true, pageable);
            
            return Result.success("推荐法条获取成功", articles.getContent());
            
        } catch (Exception e) {
            log.error("获取推荐法条失败", e);
            return Result.error("获取推荐法条失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取核心法条
     */
    @GetMapping("/core")
    public Result<List<LegalArticle>> getCoreArticles(
            @RequestParam(defaultValue = "20") int limit) {
        
        log.info("获取核心法条: limit={}", limit);
        
        try {
            Pageable pageable = PageRequest.of(0, limit, 
                Sort.by(Sort.Direction.DESC, "importanceLevel"));
            
            Page<LegalArticle> articles = legalArticleRepository.findByIsCore(true, pageable);
            
            return Result.success("核心法条获取成功", articles.getContent());
            
        } catch (Exception e) {
            log.error("获取核心法条失败", e);
            return Result.error("获取核心法条失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取法条统计信息
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getArticleStatistics() {
        log.info("获取法条统计信息");
        
        try {
            Map<String, Object> statistics = new HashMap<>();
            
            // 总法条数
            long totalArticles = legalArticleRepository.count();
            statistics.put("totalArticles", totalArticles);
            
            // 核心法条数
            long coreArticles = legalArticleRepository.countByIsCore(true);
            statistics.put("coreArticles", coreArticles);
            
            // 推荐法条数
            long recommendedArticles = legalArticleRepository.countByIsRecommended(true);
            statistics.put("recommendedArticles", recommendedArticles);
            
            // 分类统计
            Map<String, Long> categoryStats = new HashMap<>();
            List<Object[]> categoryResults = legalArticleRepository.countByCategory();
            for (Object[] result : categoryResults) {
                categoryStats.put((String) result[0], (Long) result[1]);
            }
            statistics.put("categoryStats", categoryStats);
            
            // 重要程度统计
            Map<String, Long> importanceStats = new HashMap<>();
            for (int i = 1; i <= 10; i++) {
                long count = legalArticleRepository.countByImportanceLevel(i);
                importanceStats.put(String.valueOf(i), count);
            }
            statistics.put("importanceStats", importanceStats);
            
            return Result.success("统计信息获取成功", statistics);
            
        } catch (Exception e) {
            log.error("获取统计信息失败", e);
            return Result.error("获取统计信息失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取法条分类
     */
    @GetMapping("/categories")
    public Result<List<Map<String, Object>>> getCategories() {
        log.info("获取法条分类");
        
        try {
            List<Object[]> results = legalArticleRepository.countByCategory();
            
            List<Map<String, Object>> categories = results.stream()
                .map(result -> {
                    Map<String, Object> category = new HashMap<>();
                    category.put("category", result[0]);
                    category.put("count", result[1]);
                    category.put("name", getCategoryName((String) result[0]));
                    category.put("description", getCategoryDescription((String) result[0]));
                    return category;
                })
                .collect(Collectors.toList());
            
            return Result.success("分类信息获取成功", categories);
            
        } catch (Exception e) {
            log.error("获取分类信息失败", e);
            return Result.error("获取分类信息失败: " + e.getMessage());
        }
    }
    
    /**
     * 增加法条查看次数
     */
    @PostMapping("/{id}/view")
    public Result<Boolean> incrementViewCount(@PathVariable Long id) {
        try {
            Optional<LegalArticle> articleOpt = legalArticleRepository.findById(id);
            if (articleOpt.isPresent()) {
                LegalArticle article = articleOpt.get();
                article.setViewCount(article.getViewCount() + 1);
                legalArticleRepository.save(article);
                return Result.success("查看次数更新成功", true);
            } else {
                return Result.error("法条不存在");
            }
        } catch (Exception e) {
            log.error("更新查看次数失败: id={}", id, e);
            return Result.error("更新失败: " + e.getMessage());
        }
    }
    
    // 辅助方法
    private String getCategoryName(String category) {
        Map<String, String> categoryNames = Map.of(
            "GENERAL_PROVISIONS", "总则编",
            "PROPERTY_RIGHTS", "物权编", 
            "CONTRACTS", "合同编",
            "PERSONALITY_RIGHTS", "人格权编",
            "MARRIAGE_FAMILY", "婚姻家庭编",
            "INHERITANCE", "继承编",
            "TORT_LIABILITY", "侵权责任编"
        );
        return categoryNames.getOrDefault(category, category);
    }
    
    private String getCategoryDescription(String category) {
        Map<String, String> descriptions = Map.of(
            "GENERAL_PROVISIONS", "民法的基本原则和一般规定",
            "PROPERTY_RIGHTS", "物的归属和利用关系",
            "CONTRACTS", "合同的订立、履行、变更和终止",
            "PERSONALITY_RIGHTS", "人格尊严和人身自由",
            "MARRIAGE_FAMILY", "婚姻家庭关系和亲属权利义务",
            "INHERITANCE", "遗产继承和遗嘱处分",
            "TORT_LIABILITY", "侵权行为和损害赔偿"
        );
        return descriptions.getOrDefault(category, "");
    }
}