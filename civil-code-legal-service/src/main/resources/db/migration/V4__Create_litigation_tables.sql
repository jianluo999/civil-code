-- 创建诉讼流程模拟相关表结构
-- "诉讼如江河，从源头到入海，每一个环节都承载着对公正的追求"

-- 诉讼流程表
CREATE TABLE litigation_processes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '诉讼流程ID',
    case_number VARCHAR(100) UNIQUE NOT NULL COMMENT '案件编号 - 每个诉讼的唯一标识',
    case_title VARCHAR(500) NOT NULL COMMENT '案件标题 - 争议的核心概括',
    case_type ENUM('CIVIL', 'CRIMINAL', 'ADMINISTRATIVE', 'COMMERCIAL', 'LABOR', 'INTELLECTUAL_PROPERTY') 
        NOT NULL COMMENT '案件类型',
    current_stage ENUM('PREPARATION', 'FILING', 'SERVICE', 'RESPONSE', 'EVIDENCE_EXCHANGE', 
        'MEDIATION', 'TRIAL_PREPARATION', 'FIRST_HEARING', 'DELIBERATION', 'JUDGMENT', 
        'APPEAL_PERIOD', 'EXECUTION', 'COMPLETED') DEFAULT 'PREPARATION' COMMENT '当前流程阶段',
    process_status ENUM('ACTIVE', 'SUSPENDED', 'TERMINATED', 'COMPLETED', 'APPEALED') 
        DEFAULT 'ACTIVE' COMMENT '流程状态',
    court_name VARCHAR(200) COMMENT '审理法院 - 正义的殿堂',
    trial_procedure ENUM('FIRST_INSTANCE', 'SECOND_INSTANCE', 'RETRIAL', 'EXECUTION') 
        DEFAULT 'FIRST_INSTANCE' COMMENT '审判程序',
    parties_info JSON COMMENT '当事人信息 - 诉讼的主角们',
    case_facts TEXT COMMENT '案件事实 - 争议的客观基础',
    litigation_claims JSON COMMENT '诉讼请求 - 当事人的主张',
    dispute_points JSON COMMENT '争议焦点 - 分歧的核心',
    applicable_laws JSON COMMENT '适用法条 - 法律依据',
    evidence_list JSON COMMENT '证据清单 - 事实的支撑',
    litigation_fee DECIMAL(10,2) COMMENT '诉讼费用 - 正义的成本',
    process_steps JSON COMMENT '流程步骤记录 - 每一步的详细轨迹',
    judgment_result TEXT COMMENT '判决结果 - 正义的最终体现',
    execution_status JSON COMMENT '执行情况 - 判决的落实',
    user_id BIGINT NOT NULL COMMENT '用户ID - 体验者的标识',
    simulation_mode ENUM('LEARNING', 'PRACTICE', 'EXAM', 'DEMO') 
        DEFAULT 'LEARNING' COMMENT '模拟模式',
    completion_rate INT DEFAULT 0 COMMENT '完成度 - 流程进展百分比',
    learning_score INT COMMENT '学习评分 - 用户表现评价',
    start_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '开始时间 - 诉讼启动时刻',
    end_time DATETIME COMMENT '结束时间 - 诉讼终结时刻',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_case_number (case_number),
    INDEX idx_user_id (user_id),
    INDEX idx_case_type (case_type),
    INDEX idx_current_stage (current_stage),
    INDEX idx_process_status (process_status),
    INDEX idx_simulation_mode (simulation_mode),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci 
COMMENT='诉讼流程表 - 正义实现的完整轨迹';

-- 法律文书表
CREATE TABLE legal_documents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '文书ID',
    litigation_id BIGINT NOT NULL COMMENT '关联的诉讼流程ID',
    document_type ENUM('COMPLAINT', 'ANSWER', 'EVIDENCE_LIST', 'WITNESS_TESTIMONY', 
        'EXPERT_OPINION', 'COURT_NOTICE', 'SUMMONS', 'MEDIATION_AGREEMENT', 'JUDGMENT', 
        'RULING', 'EXECUTION_NOTICE', 'APPEAL', 'COUNTER_APPEAL', 'APPLICATION', 
        'MOTION', 'BRIEF', 'SETTLEMENT_AGREEMENT') NOT NULL COMMENT '文书类型',
    title VARCHAR(500) COMMENT '文书标题',
    content LONGTEXT COMMENT '文书内容 - 完整的文书正文',
    template_id BIGINT COMMENT '文书模板ID - 关联的模板',
    status ENUM('DRAFT', 'SUBMITTED', 'UNDER_REVIEW', 'APPROVED', 'REJECTED', 'SERVED', 'FILED') 
        DEFAULT 'DRAFT' COMMENT '文书状态',
    creator_role ENUM('PLAINTIFF', 'DEFENDANT', 'THIRD_PARTY', 'PLAINTIFF_LAWYER', 
        'DEFENDANT_LAWYER', 'JUDGE', 'CLERK', 'BAILIFF', 'WITNESS', 'EXPERT', 'INTERPRETER') 
        COMMENT '创建者角色',
    document_params JSON COMMENT '文书参数 - 用于模板填充的数据',
    review_comments TEXT COMMENT '审核意见 - 法官或书记员的审核反馈',
    file_path VARCHAR(500) COMMENT '文件路径 - 如果有附件文件',
    file_size BIGINT COMMENT '文件大小',
    submit_time DATETIME COMMENT '提交时间',
    review_time DATETIME COMMENT '审核时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_litigation_id (litigation_id),
    INDEX idx_document_type (document_type),
    INDEX idx_status (status),
    INDEX idx_creator_role (creator_role),
    INDEX idx_submit_time (submit_time),
    FOREIGN KEY (litigation_id) REFERENCES litigation_processes(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci 
COMMENT='法律文书表 - 诉讼过程中的重要载体';

-- 文书模板表
CREATE TABLE document_templates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '模板ID',
    template_name VARCHAR(200) NOT NULL COMMENT '模板名称',
    document_type ENUM('COMPLAINT', 'ANSWER', 'EVIDENCE_LIST', 'WITNESS_TESTIMONY', 
        'EXPERT_OPINION', 'COURT_NOTICE', 'SUMMONS', 'MEDIATION_AGREEMENT', 'JUDGMENT', 
        'RULING', 'EXECUTION_NOTICE', 'APPEAL', 'COUNTER_APPEAL', 'APPLICATION', 
        'MOTION', 'BRIEF', 'SETTLEMENT_AGREEMENT') NOT NULL COMMENT '文书类型',
    case_type ENUM('CIVIL', 'CRIMINAL', 'ADMINISTRATIVE', 'COMMERCIAL', 'LABOR', 'INTELLECTUAL_PROPERTY') 
        COMMENT '适用案件类型',
    template_content LONGTEXT NOT NULL COMMENT '模板内容',
    template_params JSON COMMENT '模板参数定义',
    usage_instructions TEXT COMMENT '使用说明',
    is_active BOOLEAN DEFAULT TRUE COMMENT '是否启用',
    created_by VARCHAR(100) COMMENT '创建者',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_document_type (document_type),
    INDEX idx_case_type (case_type),
    INDEX idx_is_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci 
COMMENT='文书模板表 - 标准化的智慧';

-- 诉讼费用计算表
CREATE TABLE litigation_fee_calculations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '费用计算ID',
    litigation_id BIGINT NOT NULL COMMENT '诉讼流程ID',
    case_value DECIMAL(15,2) COMMENT '案件标的额',
    base_fee DECIMAL(10,2) NOT NULL COMMENT '基础费用',
    additional_fee DECIMAL(10,2) DEFAULT 0 COMMENT '附加费用',
    total_fee DECIMAL(10,2) NOT NULL COMMENT '总费用',
    fee_breakdown JSON COMMENT '费用明细',
    calculation_rules JSON COMMENT '计算规则',
    calculated_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '计算时间',
    
    INDEX idx_litigation_id (litigation_id),
    FOREIGN KEY (litigation_id) REFERENCES litigation_processes(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci 
COMMENT='诉讼费用计算表';

-- 庭审记录表
CREATE TABLE court_hearing_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '庭审记录ID',
    litigation_id BIGINT NOT NULL COMMENT '诉讼流程ID',
    hearing_date DATETIME NOT NULL COMMENT '开庭日期',
    hearing_type ENUM('PRELIMINARY', 'FORMAL', 'EVIDENCE', 'DEBATE', 'FINAL') 
        DEFAULT 'FORMAL' COMMENT '庭审类型',
    participants JSON COMMENT '参与人员',
    hearing_process JSON COMMENT '庭审过程记录',
    evidence_presented JSON COMMENT '当庭展示的证据',
    court_debate JSON COMMENT '法庭辩论记录',
    hearing_result JSON COMMENT '庭审结果',
    next_hearing_date DATETIME COMMENT '下次开庭日期',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    INDEX idx_litigation_id (litigation_id),
    INDEX idx_hearing_date (hearing_date),
    FOREIGN KEY (litigation_id) REFERENCES litigation_processes(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci 
COMMENT='庭审记录表';

-- 插入示例数据

-- 插入文书模板
INSERT INTO document_templates (template_name, document_type, case_type, template_content, template_params) VALUES
('民事起诉状模板', 'COMPLAINT', 'CIVIL', 
'起诉状\n\n原告：{plaintiff_name}，{plaintiff_gender}，{plaintiff_age}岁，{plaintiff_occupation}，住址：{plaintiff_address}，联系电话：{plaintiff_phone}。\n\n被告：{defendant_name}，{defendant_gender}，{defendant_age}岁，{defendant_occupation}，住址：{defendant_address}，联系电话：{defendant_phone}。\n\n诉讼请求：\n{litigation_claims}\n\n事实和理由：\n{case_facts}\n\n此致\n{court_name}\n\n起诉人：{plaintiff_name}\n{date}',
JSON_OBJECT('plaintiff_name', '原告姓名', 'defendant_name', '被告姓名', 'litigation_claims', '诉讼请求', 'case_facts', '案件事实')),

('民事答辩书模板', 'ANSWER', 'CIVIL',
'答辩书\n\n答辩人：{defendant_name}，{defendant_gender}，{defendant_age}岁，{defendant_occupation}，住址：{defendant_address}，联系电话：{defendant_phone}。\n\n针对原告{plaintiff_name}的起诉，答辩如下：\n\n答辩意见：\n{defense_opinions}\n\n事实和理由：\n{defense_facts}\n\n此致\n{court_name}\n\n答辩人：{defendant_name}\n{date}',
JSON_OBJECT('defendant_name', '答辩人姓名', 'plaintiff_name', '原告姓名', 'defense_opinions', '答辩意见', 'defense_facts', '答辩事实'));

-- 插入示例诉讼流程
INSERT INTO litigation_processes (
    case_number, case_title, case_type, user_id, court_name, 
    parties_info, case_facts, litigation_claims, simulation_mode
) VALUES 
('(2024)京01民初001号', '张某与李某合同纠纷案', 'CIVIL', 1, '北京市第一中级人民法院',
JSON_ARRAY(
    JSON_OBJECT('role', '原告', 'name', '张某', 'type', '自然人', 'address', '北京市朝阳区'),
    JSON_OBJECT('role', '被告', 'name', '李某', 'type', '自然人', 'address', '北京市海淀区')
),
'2023年3月，原告张某与被告李某签订房屋买卖合同，约定李某向张某购买位于北京市朝阳区的房屋一套，总价款200万元。合同签订后，张某按约交付了房屋，但李某未按约支付房款。',
JSON_ARRAY('请求判令被告李某支付房款200万元', '请求判令被告承担违约责任', '请求判令被告承担诉讼费用'),
'LEARNING'),

('(2024)京02民初002号', '某公司与某银行借款合同纠纷', 'COMMERCIAL', 1, '北京市第二中级人民法院',
JSON_ARRAY(
    JSON_OBJECT('role', '原告', 'name', '某银行', 'type', '法人', 'address', '北京市西城区'),
    JSON_OBJECT('role', '被告', 'name', '某公司', 'type', '法人', 'address', '北京市东城区')
),
'2023年1月，被告某公司向原告某银行申请贷款500万元，双方签订借款合同，约定借款期限为2年，年利率为6%。借款到期后，被告未按约还款。',
JSON_ARRAY('请求判令被告偿还借款本金500万元', '请求判令被告支付利息及违约金', '请求判令被告承担诉讼费用'),
'PRACTICE');

-- 插入示例法律文书
INSERT INTO legal_documents (
    litigation_id, document_type, title, content, status, creator_role
) VALUES 
(1, 'COMPLAINT', '张某与李某合同纠纷案起诉状', 
'起诉状\n\n原告：张某，男，35岁，个体经营者，住址：北京市朝阳区某街道，联系电话：138****1234。\n\n被告：李某，男，40岁，公司职员，住址：北京市海淀区某小区，联系电话：139****5678。\n\n诉讼请求：\n1. 请求判令被告李某支付房款200万元\n2. 请求判令被告承担违约责任\n3. 请求判令被告承担诉讼费用\n\n事实和理由：\n2023年3月，原告张某与被告李某签订房屋买卖合同...',
'APPROVED', 'PLAINTIFF'),

(2, 'COMPLAINT', '某银行与某公司借款合同纠纷起诉状',
'起诉状\n\n原告：某银行，法定代表人：王某，住所地：北京市西城区某路。\n\n被告：某公司，法定代表人：赵某，住所地：北京市东城区某街。\n\n诉讼请求：\n1. 请求判令被告偿还借款本金500万元\n2. 请求判令被告支付利息及违约金\n3. 请求判令被告承担诉讼费用\n\n事实和理由：\n2023年1月，被告某公司向原告某银行申请贷款...',
'APPROVED', 'PLAINTIFF');

-- 创建视图：诉讼流程统计视图
CREATE VIEW v_litigation_statistics AS
SELECT 
    DATE(created_at) as process_date,
    case_type,
    simulation_mode,
    COUNT(*) as total_processes,
    COUNT(CASE WHEN process_status = 'COMPLETED' THEN 1 END) as completed_processes,
    COUNT(CASE WHEN process_status = 'ACTIVE' THEN 1 END) as active_processes,
    AVG(completion_rate) as avg_completion_rate,
    AVG(learning_score) as avg_learning_score
FROM litigation_processes 
GROUP BY DATE(created_at), case_type, simulation_mode
ORDER BY process_date DESC;

-- 创建存储过程：获取用户学习统计
DELIMITER //
CREATE PROCEDURE GetUserLearningStats(IN p_user_id BIGINT)
BEGIN
    SELECT 
        COUNT(*) as total_cases,
        COUNT(CASE WHEN process_status = 'COMPLETED' THEN 1 END) as completed_cases,
        AVG(completion_rate) as avg_completion_rate,
        AVG(learning_score) as avg_learning_score,
        MAX(learning_score) as best_score,
        COUNT(CASE WHEN case_type = 'CIVIL' THEN 1 END) as civil_cases,
        COUNT(CASE WHEN case_type = 'COMMERCIAL' THEN 1 END) as commercial_cases,
        COUNT(CASE WHEN case_type = 'LABOR' THEN 1 END) as labor_cases
    FROM litigation_processes 
    WHERE user_id = p_user_id;
END //
DELIMITER ;

-- 创建触发器：自动更新完成度
DELIMITER //
CREATE TRIGGER tr_update_completion_rate 
BEFORE UPDATE ON litigation_processes
FOR EACH ROW
BEGIN
    DECLARE stage_count INT DEFAULT 13; -- 总阶段数
    DECLARE current_stage_index INT;
    
    -- 计算当前阶段的索引
    SET current_stage_index = CASE NEW.current_stage
        WHEN 'PREPARATION' THEN 0
        WHEN 'FILING' THEN 1
        WHEN 'SERVICE' THEN 2
        WHEN 'RESPONSE' THEN 3
        WHEN 'EVIDENCE_EXCHANGE' THEN 4
        WHEN 'MEDIATION' THEN 5
        WHEN 'TRIAL_PREPARATION' THEN 6
        WHEN 'FIRST_HEARING' THEN 7
        WHEN 'DELIBERATION' THEN 8
        WHEN 'JUDGMENT' THEN 9
        WHEN 'APPEAL_PERIOD' THEN 10
        WHEN 'EXECUTION' THEN 11
        WHEN 'COMPLETED' THEN 12
        ELSE 0
    END;
    
    -- 自动更新完成度
    SET NEW.completion_rate = ROUND((current_stage_index / (stage_count - 1)) * 100);
    
    -- 如果是完成状态，设置结束时间
    IF NEW.current_stage = 'COMPLETED' AND OLD.current_stage != 'COMPLETED' THEN
        SET NEW.end_time = NOW();
        SET NEW.process_status = 'COMPLETED';
    END IF;
END //
DELIMITER ;