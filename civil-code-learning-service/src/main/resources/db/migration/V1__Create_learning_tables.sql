-- 民法典生活游戏 - 学习服务数据库初始化脚本
-- 如知识的殿堂，为每一次学习留下永恒的印记

-- 创建学习记录表
CREATE TABLE learning_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '学习记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID - 学习者的标识',
    content_type VARCHAR(50) NOT NULL COMMENT '内容类型 - 学习内容的类型',
    content_id BIGINT NOT NULL COMMENT '内容ID - 学习内容的ID',
    content_title VARCHAR(200) COMMENT '内容标题 - 学习内容的标题',
    
    -- 兼容旧字段
    article_id BIGINT COMMENT '法条ID - 学习的法条（兼容旧字段）',
    case_id BIGINT COMMENT '案例ID - 学习的案例（兼容旧字段）',
    scenario_id BIGINT COMMENT '场景ID - 学习的场景（兼容旧字段）',
    
    -- 学习类型和方式
    learning_type ENUM('ARTICLE_STUDY', 'CASE_ANALYSIS', 'SCENARIO_PRACTICE', 'QUIZ_PRACTICE', 'VIDEO_LEARNING', 'DISCUSSION', 'SIMULATION') NOT NULL COMMENT '学习类型',
    learning_method ENUM('SELF_STUDY', 'GUIDED_LEARNING', 'INTERACTIVE_LEARNING', 'COLLABORATIVE_LEARNING', 'GAMIFIED_LEARNING', 'IMMERSIVE_LEARNING') NOT NULL COMMENT '学习方式',
    
    -- 学习进度和状态
    progress INT NOT NULL DEFAULT 0 COMMENT '学习进度（0-100）',
    study_duration INT NOT NULL DEFAULT 0 COMMENT '学习时长（分钟）',
    score INT DEFAULT 0 COMMENT '学习成果评分（0-100分）',
    accuracy DOUBLE DEFAULT 0.0 COMMENT '正确率（0-100）',
    learning_status ENUM('IN_PROGRESS', 'COMPLETED', 'PAUSED', 'ABANDONED', 'REVIEWING') NOT NULL DEFAULT 'IN_PROGRESS' COMMENT '学习状态',
    mastery_level ENUM('UNKNOWN', 'BEGINNER', 'BASIC', 'INTERMEDIATE', 'ADVANCED', 'EXPERT') COMMENT '掌握程度',
    
    -- 学习内容
    notes TEXT COMMENT '学习笔记',
    reflection VARCHAR(1000) COMMENT '学习心得',
    tags VARCHAR(500) COMMENT '学习标签',
    learning_data JSON COMMENT '学习数据 - JSON格式存储详细数据',
    
    -- 兼容旧字段
    progress_data JSON COMMENT '学习进度数据 - JSON格式存储详细进度（兼容旧字段）',
    duration_minutes INT COMMENT '学习时长（分钟）（兼容旧字段）',
    mistakes JSON COMMENT '错误记录 - JSON格式存储学习中的错误',
    knowledge_points JSON COMMENT '知识点掌握情况 - JSON格式存储',
    
    -- 成就和经验
    experience_gained INT NOT NULL DEFAULT 0 COMMENT '获得的经验值',
    achievements JSON COMMENT '获得的成就 - JSON数组格式存储',
    
    -- 学习环境
    device_type ENUM('PC', 'MOBILE', 'TABLET', 'OTHER') COMMENT '学习设备类型',
    learning_environment VARCHAR(50) COMMENT '学习环境 - 如在家、在校、在路上等',
    
    -- 学习目标和复习
    objective_completed BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否完成学习目标',
    review_count INT NOT NULL DEFAULT 0 COMMENT '复习次数',
    last_reviewed_at DATETIME COMMENT '最后复习时间',
    next_review_at DATETIME COMMENT '下次复习时间',
    
    -- 时间记录
    start_time DATETIME COMMENT '开始时间',
    completed_time DATETIME COMMENT '完成时间',
    learned_at DATETIME NOT NULL COMMENT '学习时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    -- 索引
    INDEX idx_learning_user (user_id),
    INDEX idx_learning_content (content_type, content_id),
    INDEX idx_learning_status (learning_status),
    INDEX idx_learning_type (learning_type),
    INDEX idx_learning_date (learned_at),
    INDEX idx_learning_article (article_id),
    INDEX idx_learning_case (case_id),
    INDEX idx_learning_scenario (scenario_id),
    INDEX idx_learning_created (created_at),
    INDEX idx_learning_completed (completed_time),
    INDEX idx_learning_review (next_review_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学习记录表 - 记录每一次与法律智慧的邂逅';

-- 创建学习成就表
CREATE TABLE learning_achievements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '成就ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    achievement_code VARCHAR(50) NOT NULL COMMENT '成就代码',
    achievement_name VARCHAR(100) NOT NULL COMMENT '成就名称',
    achievement_description TEXT COMMENT '成就描述',
    achievement_type ENUM('STUDY_TIME', 'COMPLETION_RATE', 'SCORE', 'STREAK', 'SPECIAL') NOT NULL COMMENT '成就类型',
    achievement_level ENUM('BRONZE', 'SILVER', 'GOLD', 'PLATINUM', 'DIAMOND') NOT NULL DEFAULT 'BRONZE' COMMENT '成就等级',
    experience_reward INT NOT NULL DEFAULT 0 COMMENT '经验奖励',
    unlock_condition JSON COMMENT '解锁条件',
    unlocked_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '解锁时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    UNIQUE KEY uk_user_achievement (user_id, achievement_code),
    INDEX idx_achievement_user (user_id),
    INDEX idx_achievement_type (achievement_type),
    INDEX idx_achievement_unlocked (unlocked_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学习成就表 - 记录学习路上的每一个里程碑';

-- 创建学习目标表
CREATE TABLE learning_goals (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '目标ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    goal_type ENUM('DAILY', 'WEEKLY', 'MONTHLY', 'CUSTOM') NOT NULL COMMENT '目标类型',
    goal_name VARCHAR(100) NOT NULL COMMENT '目标名称',
    goal_description TEXT COMMENT '目标描述',
    target_value INT NOT NULL COMMENT '目标值',
    current_value INT NOT NULL DEFAULT 0 COMMENT '当前值',
    unit VARCHAR(20) NOT NULL COMMENT '单位（分钟、次数、分数等）',
    start_date DATE NOT NULL COMMENT '开始日期',
    end_date DATE NOT NULL COMMENT '结束日期',
    status ENUM('ACTIVE', 'COMPLETED', 'PAUSED', 'CANCELLED') NOT NULL DEFAULT 'ACTIVE' COMMENT '目标状态',
    completion_rate DECIMAL(5,2) NOT NULL DEFAULT 0.00 COMMENT '完成率',
    reward_experience INT DEFAULT 0 COMMENT '奖励经验',
    completed_at DATETIME COMMENT '完成时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_goal_user (user_id),
    INDEX idx_goal_type (goal_type),
    INDEX idx_goal_status (status),
    INDEX idx_goal_date (start_date, end_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学习目标表 - 为每个学习者设定前进的方向';

-- 创建学习统计表
CREATE TABLE learning_statistics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '统计ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    stat_date DATE NOT NULL COMMENT '统计日期',
    total_study_time INT NOT NULL DEFAULT 0 COMMENT '总学习时长（分钟）',
    completed_records INT NOT NULL DEFAULT 0 COMMENT '完成的学习记录数',
    average_score DECIMAL(5,2) DEFAULT 0.00 COMMENT '平均得分',
    total_experience INT NOT NULL DEFAULT 0 COMMENT '总经验值',
    streak_days INT NOT NULL DEFAULT 0 COMMENT '连续学习天数',
    content_type_stats JSON COMMENT '各内容类型统计',
    learning_efficiency DECIMAL(8,4) DEFAULT 0.0000 COMMENT '学习效率（经验值/时长）',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    UNIQUE KEY uk_user_date (user_id, stat_date),
    INDEX idx_stat_user (user_id),
    INDEX idx_stat_date (stat_date),
    INDEX idx_stat_streak (streak_days)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学习统计表 - 量化每一天的学习成果';

-- 插入示例学习记录
INSERT INTO learning_records (
    user_id, content_type, content_id, content_title, learning_type, learning_method,
    progress, study_duration, score, accuracy, learning_status, mastery_level,
    notes, device_type, learning_environment, learned_at
) VALUES
(1, 'ARTICLE', 1, '民法典第一条：立法目的', 'ARTICLE_STUDY', 'SELF_STUDY', 
 100, 15, 95, 95.0, 'COMPLETED', 'ADVANCED',
 '深入理解了民法典的立法目的和基本原则，对保护民事主体合法权益有了更深刻的认识。', 
 'PC', '在家', '2024-01-15 09:30:00'),

(1, 'CASE', 1, '合同纠纷案例分析', 'CASE_ANALYSIS', 'INTERACTIVE_LEARNING',
 100, 25, 88, 88.0, 'COMPLETED', 'INTERMEDIATE',
 '通过案例分析，掌握了合同违约责任的认定标准和赔偿计算方法。',
 'MOBILE', '在路上', '2024-01-15 14:20:00'),

(1, 'SCENARIO', 1, '房屋买卖场景模拟', 'SCENARIO_PRACTICE', 'GAMIFIED_LEARNING',
 80, 30, 82, 85.0, 'IN_PROGRESS', 'BASIC',
 '正在学习房屋买卖的法律流程，对物权变动有了初步了解。',
 'TABLET', '在校', '2024-01-16 10:15:00');

-- 插入示例学习成就
INSERT INTO learning_achievements (
    user_id, achievement_code, achievement_name, achievement_description, 
    achievement_type, achievement_level, experience_reward, unlock_condition
) VALUES
(1, 'FIRST_STUDY', '初学者', '完成第一次学习', 'SPECIAL', 'BRONZE', 10, 
 JSON_OBJECT('type', 'first_completion', 'description', '完成任意一次学习')),

(1, 'STUDY_STREAK_7', '坚持不懈', '连续学习7天', 'STREAK', 'SILVER', 50,
 JSON_OBJECT('type', 'streak_days', 'value', 7, 'description', '连续学习7天')),

(1, 'HIGH_SCORE', '学霸', '单次学习得分95分以上', 'SCORE', 'GOLD', 30,
 JSON_OBJECT('type', 'single_score', 'value', 95, 'description', '单次学习得分达到95分以上'));

-- 插入示例学习目标
INSERT INTO learning_goals (
    user_id, goal_type, goal_name, goal_description, target_value, current_value,
    unit, start_date, end_date, status, completion_rate
) VALUES
(1, 'DAILY', '每日学习30分钟', '每天至少学习30分钟法律知识', 30, 25,
 '分钟', '2024-01-15', '2024-01-15', 'ACTIVE', 83.33),

(1, 'WEEKLY', '本周完成5个案例', '本周内完成5个法律案例的学习', 5, 2,
 '个', '2024-01-15', '2024-01-21', 'ACTIVE', 40.00),

(1, 'MONTHLY', '月度学习目标', '本月学习时长达到20小时', 1200, 480,
 '分钟', '2024-01-01', '2024-01-31', 'ACTIVE', 40.00);

-- 插入示例学习统计
INSERT INTO learning_statistics (
    user_id, stat_date, total_study_time, completed_records, average_score,
    total_experience, streak_days, content_type_stats, learning_efficiency
) VALUES
(1, '2024-01-15', 40, 2, 91.50, 90, 1,
 JSON_OBJECT('ARTICLE', 1, 'CASE', 1, 'SCENARIO', 0), 2.2500),

(1, '2024-01-16', 30, 1, 82.00, 50, 2,
 JSON_OBJECT('ARTICLE', 0, 'CASE', 0, 'SCENARIO', 1), 1.6667);