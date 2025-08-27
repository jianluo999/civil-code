package com.civilcode.legal.controller;

import com.civilcode.common.result.Result;
import com.civilcode.legal.entity.LegalArticle;
import com.civilcode.legal.service.LegalArticleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * 法律条文控制器
 * 提供民法典法条的查询API
 */
@RestController
@RequestMapping("/api/legal/articles")
@Tag(name = "法律条文", description = "民法典法条查询接口")
public class LegalArticleController {
    
    @Autowired
    private LegalArticleService legalArticleService;
    
    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询法条")
    public Result<LegalArticle> getById(@PathVariable Long id) {
        return legalArticleService.findById(id)
                .map(article -> {
                    legalArticleService.incrementViewCount(id);
                    return Result.success(article);
                })
                .orElse(Result.error("法条不存在"));
    }
    
    @GetMapping("/number/{articleNumber}")
    @Operation(summary = "根据法条编号查询")
    public Result<LegalArticle> getByNumber(@PathVariable String articleNumber) {
        return legalArticleService.findByArticleNumber(articleNumber)
                .map(Result::success)
                .orElse(Result.error("法条不存在"));
    }
    
    @GetMapping("/category/{category}")
    @Operation(summary = "根据分类查询法条")
    public Result<List<LegalArticle>> getByCategory(@PathVariable LegalArticle.ArticleCategory category) {
        List<LegalArticle> articles = legalArticleService.findByCategory(category);
        return Result.success(articles);
    }
    
    @GetMapping("/page")
    @Operation(summary = "分页查询法条")
    public Result<Page<LegalArticle>> getPage(
            @Parameter(description = "页码，从0开始") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<LegalArticle> articles = legalArticleService.findAll(pageable);
        return Result.success(articles);
    }
    
    @GetMapping("/recommended")
    @Operation(summary = "获取推荐学习的法条")
    public Result<List<LegalArticle>> getRecommended() {
        List<LegalArticle> articles = legalArticleService.findRecommendedArticles();
        return Result.success(articles);
    }
    
    @GetMapping("/difficulty/{level}")
    @Operation(summary = "根据难度等级查询法条")
    public Result<List<LegalArticle>> getByDifficulty(@PathVariable Integer level) {
        List<LegalArticle> articles = legalArticleService.findByDifficultyLevel(level);
        return Result.success(articles);
    }
    
    @GetMapping("/search")
    @Operation(summary = "搜索法条")
    public Result<List<LegalArticle>> search(@RequestParam String keyword) {
        List<LegalArticle> articles = legalArticleService.searchByContent(keyword);
        return Result.success(articles);
    }
    
    @GetMapping("/stats")
    @Operation(summary = "获取统计信息")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCount", legalArticleService.getTotalCount());
        
        // 按分类统计
        Map<String, Long> categoryStats = new HashMap<>();
        for (LegalArticle.ArticleCategory category : LegalArticle.ArticleCategory.values()) {
            categoryStats.put(category.name(), legalArticleService.getCountByCategory(category));
        }
        stats.put("categoryStats", categoryStats);
        
        return Result.success(stats);
    }
}