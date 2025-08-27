-- 创建法律条文表
-- 如法律的基因，每一条都承载着立法者的智慧和社会的期望

CREATE TABLE legal_articles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '法条ID',
    article_number VARCHAR(50) NOT NULL UNIQUE COMMENT '法条编号',
    title VARCHAR(200) COMMENT '法条标题',
    content TEXT NOT NULL COMMENT '法条内容',
    category ENUM(
        'GENERAL_PROVISIONS',
        'PROPERTY_RIGHTS', 
        'CONTRACTS',
        'PERSONALITY_RIGHTS',
        'MARRIAGE_FAMILY',
        'INHERITANCE',
        'TORT_LIABILITY',
        'SUPPLEMENTARY_PROVISIONS'
    ) NOT NULL COMMENT '法条分类',
    chapter VARCHAR(100) COMMENT '法条章节',
    section VARCHAR(100) COMMENT '法条节次',
    keywords JSON COMMENT '关键词',
    explanation TEXT COMMENT '法条解释',
    legislative_background TEXT COMMENT '立法背景',
    applicable_scenarios JSON COMMENT '适用场景',
    related_articles JSON COMMENT '相关法条',
    judicial_interpretations JSON COMMENT '司法解释',
    typical_cases JSON COMMENT '典型案例',
    legal_poetry VARCHAR(500) COMMENT '法理诗句',
    ancient_wisdom VARCHAR(1000) COMMENT '古代智慧',
    effective_date DATE COMMENT '生效日期',
    abolished_date DATE COMMENT '废止日期',
    status ENUM('EFFECTIVE', 'AMENDED', 'ABOLISHED', 'SUSPENDED') NOT NULL DEFAULT 'EFFECTIVE' COMMENT '法条状态',
    importance_level INT COMMENT '重要程度（1-10分）',
    usage_frequency INT COMMENT '使用频率（1-10分）',
    difficulty_level INT COMMENT '理解难度（1-10分）',
    view_count BIGINT NOT NULL DEFAULT 0 COMMENT '查看次数',
    citation_count BIGINT NOT NULL DEFAULT 0 COMMENT '引用次数',
    favorite_count BIGINT NOT NULL DEFAULT 0 COMMENT '收藏次数',
    is_core BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否为核心条文',
    is_recommended BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否推荐学习',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='法律条文表';

-- 创建索引
CREATE INDEX idx_article_number ON legal_articles(article_number);
CREATE INDEX idx_article_category ON legal_articles(category);
CREATE INDEX idx_effective_date ON legal_articles(effective_date);
CREATE INDEX idx_article_importance ON legal_articles(importance_level);
CREATE INDEX idx_article_difficulty ON legal_articles(difficulty_level);
CREATE INDEX idx_article_status ON legal_articles(status);
CREATE INDEX idx_article_core ON legal_articles(is_core);
CREATE INDEX idx_article_recommended ON legal_articles(is_recommended);
CREATE INDEX idx_created_at ON legal_articles(created_at);

-- 创建全文索引用于内容搜索
ALTER TABLE legal_articles ADD FULLTEXT(title, content, explanation);