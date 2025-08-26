-- 创建裁判文书相关表结构
-- "数据库如法典，表结构似条文，每一个字段都承载着法律的精确与严谨"

-- 裁判文书表
CREATE TABLE judgment_documents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '文书ID - 每份文书的唯一标识',
    case_id BIGINT COMMENT '关联案例ID - 文书与案例的纽带',
    title VARCHAR(500) COMMENT '文书标题 - 正义的标题，庄严而准确',
    case_number VARCHAR(100) COMMENT '案件编号 - 每个案件的唯一身份标识',
    court_name VARCHAR(200) COMMENT '审理法院 - 正义的殿堂',
    trial_procedure VARCHAR(50) COMMENT '审判程序 - 一审、二审、再审等',
    case_type VARCHAR(50) COMMENT '案件类型 - 民事、刑事、行政等',
    full_text LONGTEXT COMMENT '文书全文 - 完整的判决书内容，法律智慧的完整记录',
    structured_data JSON COMMENT '结构化数据 - 从文书中提取的关键信息',
    parties_info JSON COMMENT '当事人信息 - 诉讼的主角们',
    dispute_focus JSON COMMENT '争议焦点 - 案件的核心问题',
    judge_opinions JSON COMMENT '法官观点 - 司法智慧的体现',
    judgment_reasoning TEXT COMMENT '判决理由 - 正义的逻辑推理',
    judgment_result TEXT COMMENT '判决结果 - 正义的最终体现',
    cited_articles JSON COMMENT '引用法条 - 法律依据的明确标注',
    keywords JSON COMMENT '关键词 - 便于检索和分类',
    status ENUM('RAW', 'PARSING', 'PARSED', 'REVIEWED', 'PUBLISHED', 'ARCHIVED') DEFAULT 'RAW' COMMENT '文书状态',
    parse_confidence DECIMAL(3,2) COMMENT 'AI解析结果的可信度',
    file_path VARCHAR(500) COMMENT '原始文件的存储位置',
    file_size BIGINT COMMENT '文件大小（字节）',
    file_type VARCHAR(20) COMMENT '文件类型 - PDF、DOC、TXT等',
    judgment_date DATETIME COMMENT '审判日期 - 正义实现的时刻',
    upload_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '文书进入系统的时刻',
    parse_time DATETIME COMMENT 'AI智能解析完成的时刻',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '记录的诞生时刻',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '记录的最后修改时刻',
    
    INDEX idx_case_id (case_id),
    INDEX idx_case_number (case_number),
    INDEX idx_court_name (court_name),
    INDEX idx_case_type (case_type),
    INDEX idx_status (status),
    INDEX idx_judgment_date (judgment_date),
    INDEX idx_upload_time (upload_time),
    FULLTEXT INDEX ft_full_text (full_text),
    FULLTEXT INDEX ft_title_reasoning (title, judgment_reasoning)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='裁判文书表 - 承载司法智慧的数字化载体';

-- 文书分析结果表
CREATE TABLE judgment_analysis_results (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '分析结果ID',
    document_id BIGINT NOT NULL COMMENT '关联文书ID',
    analysis_version VARCHAR(20) DEFAULT '1.0' COMMENT '分析算法版本',
    basic_info JSON COMMENT '案件基本信息',
    parties_analysis JSON COMMENT '当事人分析结果',
    dispute_points JSON COMMENT '争议焦点分析',
    judge_opinions JSON COMMENT '法官观点提取',
    legal_references JSON COMMENT '法条引用分析',
    judgment_logic JSON COMMENT '判决逻辑分析',
    extracted_keywords JSON COMMENT '提取的关键词',
    emotional_analysis JSON COMMENT '情感分析结果',
    similar_cases JSON COMMENT '相似案例推荐',
    quality_assessment JSON COMMENT '解析质量评估',
    analysis_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '分析完成时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    UNIQUE KEY uk_document_version (document_id, analysis_version),
    INDEX idx_analysis_time (analysis_time),
    FOREIGN KEY (document_id) REFERENCES judgment_documents(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文书分析结果表';

-- 法条引用统计表
CREATE TABLE legal_article_citations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '引用记录ID',
    article_number VARCHAR(100) NOT NULL COMMENT '法条编号',
    article_name VARCHAR(200) COMMENT '法条名称',
    document_id BIGINT NOT NULL COMMENT '引用文书ID',
    citation_context TEXT COMMENT '引用上下文',
    application_type VARCHAR(50) COMMENT '适用类型',
    citation_count INT DEFAULT 1 COMMENT '在该文书中的引用次数',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    
    INDEX idx_article_number (article_number),
    INDEX idx_document_id (document_id),
    INDEX idx_application_type (application_type),
    FOREIGN KEY (document_id) REFERENCES judgment_documents(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='法条引用统计表';

-- 文书处理日志表
CREATE TABLE document_processing_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '日志ID',
    document_id BIGINT NOT NULL COMMENT '文书ID',
    operation_type VARCHAR(50) NOT NULL COMMENT '操作类型',
    operation_status VARCHAR(20) NOT NULL COMMENT '操作状态',
    operation_message TEXT COMMENT '操作信息',
    processing_time_ms BIGINT COMMENT '处理耗时（毫秒）',
    operator VARCHAR(100) COMMENT '操作者',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    
    INDEX idx_document_id (document_id),
    INDEX idx_operation_type (operation_type),
    INDEX idx_operation_status (operation_status),
    INDEX idx_created_at (created_at),
    FOREIGN KEY (document_id) REFERENCES judgment_documents(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文书处理日志表';

-- 插入一些示例数据
INSERT INTO judgment_documents (
    case_id, title, case_number, court_name, trial_procedure, case_type,
    full_text, judgment_reasoning, judgment_result, status, file_type
) VALUES 
(1, '张某与李某合同纠纷案判决书', '(2023)京01民初123号', '北京市第一中级人民法院', '一审', '民事',
 '本院认为，根据《中华人民共和国民法典》第464条规定，合同是民事主体之间设立、变更、终止民事法律关系的协议...', 
 '双方当事人签订的合同合法有效，被告应当按照合同约定履行义务...', 
 '判决被告李某向原告张某支付违约金10万元', 'PARSED', 'pdf'),

(2, '王某诉某物业公司物业服务合同纠纷案', '(2023)京02民初456号', '北京市第二中级人民法院', '一审', '民事',
 '本案争议焦点为物业公司是否应当承担相应的管理责任。根据《民法典》第937条规定...', 
 '物业服务企业应当按照物业服务合同的约定提供相应的服务...', 
 '判决被告物业公司赔偿原告王某经济损失5万元', 'PARSED', 'doc'),

(3, '某公司与某银行借款合同纠纷案', '(2023)沪01民初789号', '上海市第一中级人民法院', '一审', '民事',
 '本案涉及借款合同的效力问题。根据《民法典》第668条关于借款合同的规定...', 
 '借款人应当按照约定的期限返还借款，对借款期限没有约定或者约定不明确的...', 
 '判决原告某公司向被告某银行偿还借款本金及利息200万元', 'PARSED', 'pdf');

-- 插入分析结果示例数据
INSERT INTO judgment_analysis_results (
    document_id, basic_info, quality_assessment
) VALUES 
(1, JSON_OBJECT(
    'caseNumber', '(2023)京01民初123号',
    'caseType', '民事',
    'courtName', '北京市第一中级人民法院'
), JSON_OBJECT(
    'overallScore', 0.85,
    'completeness', 0.90,
    'accuracy', 0.80,
    'consistency', 0.85
)),

(2, JSON_OBJECT(
    'caseNumber', '(2023)京02民初456号',
    'caseType', '民事',
    'courtName', '北京市第二中级人民法院'
), JSON_OBJECT(
    'overallScore', 0.78,
    'completeness', 0.85,
    'accuracy', 0.75,
    'consistency', 0.80
)),

(3, JSON_OBJECT(
    'caseNumber', '(2023)沪01民初789号',
    'caseType', '民事',
    'courtName', '上海市第一中级人民法院'
), JSON_OBJECT(
    'overallScore', 0.92,
    'completeness', 0.95,
    'accuracy', 0.90,
    'consistency', 0.90
));

-- 插入法条引用统计数据
INSERT INTO legal_article_citations (
    article_number, article_name, document_id, citation_context, application_type
) VALUES 
('第464条', '合同的定义', 1, '合同是民事主体之间设立、变更、终止民事法律关系的协议', '直接适用'),
('第937条', '物业服务合同', 2, '物业服务企业应当按照物业服务合同的约定提供相应的服务', '直接适用'),
('第668条', '借款合同', 3, '借款人应当按照约定的期限返还借款', '直接适用');

-- 创建视图：文书分析统计视图
CREATE VIEW v_document_analysis_stats AS
SELECT 
    DATE(created_at) as analysis_date,
    COUNT(*) as total_documents,
    COUNT(CASE WHEN status = 'PARSED' THEN 1 END) as parsed_documents,
    COUNT(CASE WHEN status = 'REVIEWED' THEN 1 END) as reviewed_documents,
    AVG(parse_confidence) as avg_confidence,
    COUNT(CASE WHEN case_type = '民事' THEN 1 END) as civil_cases,
    COUNT(CASE WHEN case_type = '刑事' THEN 1 END) as criminal_cases,
    COUNT(CASE WHEN case_type = '行政' THEN 1 END) as administrative_cases
FROM judgment_documents 
GROUP BY DATE(created_at)
ORDER BY analysis_date DESC;

-- 创建存储过程：获取文书分析统计
DELIMITER //
CREATE PROCEDURE GetDocumentAnalysisStats()
BEGIN
    SELECT 
        COUNT(*) as total_documents,
        COUNT(CASE WHEN status IN ('PARSED', 'REVIEWED', 'PUBLISHED') THEN 1 END) as analyzed_documents,
        AVG(CASE WHEN parse_confidence IS NOT NULL THEN parse_confidence END) as average_score,
        (SELECT COUNT(*) FROM legal_article_citations) as total_references,
        COUNT(CASE WHEN created_at >= DATE_SUB(NOW(), INTERVAL 7 DAY) THEN 1 END) as recent_uploads,
        COUNT(CASE WHEN status = 'PARSING' THEN 1 END) as processing_documents
    FROM judgment_documents;
END //
DELIMITER ;

-- 创建触发器：自动记录文书状态变更日志
DELIMITER //
CREATE TRIGGER tr_document_status_change 
AFTER UPDATE ON judgment_documents
FOR EACH ROW
BEGIN
    IF OLD.status != NEW.status THEN
        INSERT INTO document_processing_logs (
            document_id, operation_type, operation_status, 
            operation_message, operator
        ) VALUES (
            NEW.id, 'STATUS_CHANGE', 'SUCCESS',
            CONCAT('状态从 ', OLD.status, ' 变更为 ', NEW.status),
            'SYSTEM'
        );
    END IF;
END //
DELIMITER ;