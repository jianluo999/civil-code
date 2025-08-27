-- 民法典法条数据插入SQL (修正版)
-- 生成时间: 2025-08-27 09:00:00
-- 总条数: 1062

-- 清空现有法条数据
DELETE FROM legal_articles WHERE article_number LIKE '第%条';

-- 重置自增ID
ALTER TABLE legal_articles AUTO_INCREMENT = 1;

-- 插入法条数据
INSERT INTO legal_articles (
    article_number, title, content, category, chapter, section,
    keywords, explanation, importance_level, difficulty_level, usage_frequency,
    effective_date, status, view_count, citation_count, favorite_count,
    is_core, is_recommended, created_at, updated_at
) VALUES