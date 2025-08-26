-- 创建社区互助相关表结构
-- "社区如家园，汇聚求知的心灵；数据似纽带，连接智慧与温暖"

-- 社区帖子表
CREATE TABLE community_posts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '帖子ID',
    user_id BIGINT NOT NULL COMMENT '发帖用户ID',
    title VARCHAR(200) NOT NULL COMMENT '帖子标题 - 问题或分享的核心',
    content TEXT NOT NULL COMMENT '帖子内容 - 详细的描述或分享',
    post_type ENUM('HELP', 'SHARE', 'DISCUSSION', 'QUESTION', 'EXPERIENCE', 'CASE_ANALYSIS', 'STUDY_GROUP', 'ACTIVITY') 
        NOT NULL COMMENT '帖子类型',
    category ENUM('CIVIL_LAW', 'CONTRACT_LAW', 'PROPERTY_LAW', 'FAMILY_LAW', 'INHERITANCE_LAW', 
        'TORT_LAW', 'LABOR_LAW', 'CONSUMER_LAW', 'REAL_ESTATE', 'INTELLECTUAL_PROPERTY', 'GENERAL') 
        NOT NULL COMMENT '帖子分类',
    tags JSON COMMENT '标签列表 - 便于检索和分类',
    status ENUM('NORMAL', 'PINNED', 'FEATURED', 'LOCKED', 'HIDDEN', 'DELETED') 
        DEFAULT 'NORMAL' COMMENT '帖子状态',
    is_anonymous BOOLEAN DEFAULT FALSE COMMENT '是否匿名发布',
    view_count INT DEFAULT 0 COMMENT '浏览次数 - 关注度的体现',
    like_count INT DEFAULT 0 COMMENT '点赞数 - 认可度的量化',
    reply_count INT DEFAULT 0 COMMENT '回复数 - 互动热度',
    favorite_count INT DEFAULT 0 COMMENT '收藏数 - 价值的认可',
    last_reply_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '最后回复时间 - 活跃度指标',
    last_reply_user_id BIGINT COMMENT '最后回复用户ID',
    is_resolved BOOLEAN DEFAULT FALSE COMMENT '是否已解决 - 对于求助类帖子',
    best_answer_id BIGINT COMMENT '最佳答案ID - 被采纳的回复',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_user_id (user_id),
    INDEX idx_post_type (post_type),
    INDEX idx_category (category),
    INDEX idx_status (status),
    INDEX idx_last_reply_time (last_reply_time),
    INDEX idx_created_at (created_at),
    FULLTEXT INDEX ft_title_content (title, content),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci 
COMMENT='社区帖子表 - 法律智慧交流的载体';

-- 社区回复表
CREATE TABLE community_replies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '回复ID',
    post_id BIGINT NOT NULL COMMENT '关联的帖子ID',
    user_id BIGINT NOT NULL COMMENT '回复用户ID',
    parent_id BIGINT COMMENT '父回复ID - 用于楼中楼回复',
    content TEXT NOT NULL COMMENT '回复内容 - 智慧的分享',
    reply_type ENUM('NORMAL', 'ANSWER', 'SUGGESTION', 'EXPERIENCE', 'REFERENCE', 'CLARIFICATION') 
        DEFAULT 'NORMAL' COMMENT '回复类型',
    is_anonymous BOOLEAN DEFAULT FALSE COMMENT '是否匿名回复',
    like_count INT DEFAULT 0 COMMENT '点赞数 - 认可度的体现',
    is_best_answer BOOLEAN DEFAULT FALSE COMMENT '是否被采纳为最佳答案',
    status ENUM('NORMAL', 'HIDDEN', 'DELETED', 'REPORTED') 
        DEFAULT 'NORMAL' COMMENT '回复状态',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_post_id (post_id),
    INDEX idx_user_id (user_id),
    INDEX idx_parent_id (parent_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at),
    INDEX idx_is_best_answer (is_best_answer),
    FULLTEXT INDEX ft_content (content),
    FOREIGN KEY (post_id) REFERENCES community_posts(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (parent_id) REFERENCES community_replies(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci 
COMMENT='社区回复表 - 智慧交流的延续';

-- 学习小组表
CREATE TABLE study_groups (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '小组ID',
    group_name VARCHAR(100) NOT NULL COMMENT '小组名称 - 团体的标识',
    description TEXT COMMENT '小组描述 - 目标和特色',
    group_type ENUM('STUDY', 'DISCUSSION', 'PRACTICE', 'CASE_ANALYSIS', 'EXAM_PREP', 'PROFESSIONAL') 
        NOT NULL COMMENT '小组类型',
    study_area ENUM('CIVIL_LAW', 'CONTRACT_LAW', 'PROPERTY_LAW', 'FAMILY_LAW', 'INHERITANCE_LAW', 
        'TORT_LAW', 'COMPREHENSIVE') NOT NULL COMMENT '学习领域',
    creator_id BIGINT NOT NULL COMMENT '创建者ID - 小组组长',
    status ENUM('ACTIVE', 'INACTIVE', 'SUSPENDED', 'DISBANDED') 
        DEFAULT 'ACTIVE' COMMENT '小组状态',
    is_public BOOLEAN DEFAULT TRUE COMMENT '是否公开 - 是否允许自由加入',
    max_members INT DEFAULT 50 COMMENT '最大成员数 - 小组规模限制',
    current_members INT DEFAULT 1 COMMENT '当前成员数',
    study_plan JSON COMMENT '学习计划 - 小组的学习安排',
    group_rules TEXT COMMENT '小组规则 - 行为准则',
    tags JSON COMMENT '小组标签 - 便于搜索',
    activity_score INT DEFAULT 0 COMMENT '活跃度评分 - 小组活跃程度',
    last_activity_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '最后活动时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_creator_id (creator_id),
    INDEX idx_group_type (group_type),
    INDEX idx_study_area (study_area),
    INDEX idx_status (status),
    INDEX idx_activity_score (activity_score),
    INDEX idx_created_at (created_at),
    FULLTEXT INDEX ft_name_description (group_name, description),
    FOREIGN KEY (creator_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci 
COMMENT='学习小组表 - 共同进步的法律学习团体';

-- 小组成员表
CREATE TABLE study_group_members (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '成员关系ID',
    group_id BIGINT NOT NULL COMMENT '小组ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role ENUM('MEMBER', 'MODERATOR', 'ADMIN') DEFAULT 'MEMBER' COMMENT '成员角色',
    join_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    last_active_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '最后活跃时间',
    contribution_score INT DEFAULT 0 COMMENT '贡献度评分',
    status ENUM('ACTIVE', 'INACTIVE', 'LEFT', 'KICKED') DEFAULT 'ACTIVE' COMMENT '成员状态',
    
    UNIQUE KEY uk_group_user (group_id, user_id),
    INDEX idx_group_id (group_id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    FOREIGN KEY (group_id) REFERENCES study_groups(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci 
COMMENT='学习小组成员表';

-- 用户点赞记录表
CREATE TABLE user_likes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '点赞记录ID',
    user_id BIGINT NOT NULL COMMENT '点赞用户ID',
    target_type ENUM('POST', 'REPLY') NOT NULL COMMENT '点赞目标类型',
    target_id BIGINT NOT NULL COMMENT '点赞目标ID',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
    
    UNIQUE KEY uk_user_target (user_id, target_type, target_id),
    INDEX idx_user_id (user_id),
    INDEX idx_target (target_type, target_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci 
COMMENT='用户点赞记录表';

-- 用户收藏记录表
CREATE TABLE user_favorites (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '收藏记录ID',
    user_id BIGINT NOT NULL COMMENT '收藏用户ID',
    post_id BIGINT NOT NULL COMMENT '收藏帖子ID',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    
    UNIQUE KEY uk_user_post (user_id, post_id),
    INDEX idx_user_id (user_id),
    INDEX idx_post_id (post_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (post_id) REFERENCES community_posts(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci 
COMMENT='用户收藏记录表';

-- 社区活动表
CREATE TABLE community_activities (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '活动ID',
    activity_name VARCHAR(200) NOT NULL COMMENT '活动名称',
    description TEXT COMMENT '活动描述',
    activity_type ENUM('STUDY_SESSION', 'CASE_DISCUSSION', 'LEGAL_QUIZ', 'EXPERT_LECTURE', 'GROUP_STUDY') 
        NOT NULL COMMENT '活动类型',
    organizer_id BIGINT NOT NULL COMMENT '组织者ID',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    max_participants INT DEFAULT 100 COMMENT '最大参与人数',
    current_participants INT DEFAULT 0 COMMENT '当前参与人数',
    activity_data JSON COMMENT '活动相关数据',
    status ENUM('PLANNED', 'ONGOING', 'COMPLETED', 'CANCELLED') DEFAULT 'PLANNED' COMMENT '活动状态',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_organizer_id (organizer_id),
    INDEX idx_activity_type (activity_type),
    INDEX idx_status (status),
    INDEX idx_start_time (start_time),
    FOREIGN KEY (organizer_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci 
COMMENT='社区活动表';

-- 活动参与记录表
CREATE TABLE activity_participants (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '参与记录ID',
    activity_id BIGINT NOT NULL COMMENT '活动ID',
    user_id BIGINT NOT NULL COMMENT '参与用户ID',
    join_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '参与时间',
    participation_score INT DEFAULT 0 COMMENT '参与度评分',
    feedback TEXT COMMENT '活动反馈',
    
    UNIQUE KEY uk_activity_user (activity_id, user_id),
    INDEX idx_activity_id (activity_id),
    INDEX idx_user_id (user_id),
    FOREIGN KEY (activity_id) REFERENCES community_activities(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci 
COMMENT='活动参与记录表';

-- 插入示例数据

-- 插入示例帖子
INSERT INTO community_posts (user_id, title, content, post_type, category, tags) VALUES
(1, '关于合同违约责任的疑问', '我想请教一下，如果合同一方违约，另一方可以要求哪些赔偿？民法典第577条是怎么规定的？', 'HELP', 'CONTRACT_LAW', JSON_ARRAY('合同违约', '损害赔偿', '民法典')),
(1, '分享一个房屋买卖纠纷的案例', '最近遇到一个有趣的房屋买卖纠纷案例，涉及到物权变动和善意取得的问题，分享给大家讨论。', 'SHARE', 'PROPERTY_LAW', JSON_ARRAY('房屋买卖', '物权变动', '善意取得')),
(1, '民法典学习小组招募中', '我们正在组建一个专门学习民法典合同编的小组，每周定期讨论，欢迎有兴趣的朋友加入！', 'STUDY_GROUP', 'CONTRACT_LAW', JSON_ARRAY('学习小组', '合同编', '定期讨论'));

-- 插入示例回复
INSERT INTO community_replies (post_id, user_id, content, reply_type) VALUES
(1, 1, '根据民法典第577条，当事人一方不履行合同义务或者履行合同义务不符合约定的，应当承担继续履行、采取补救措施或者赔偿损失等违约责任。', 'ANSWER'),
(1, 1, '补充一下，违约损失赔偿包括直接损失和间接损失，但间接损失需要满足可预见性原则。', 'SUGGESTION'),
(2, 1, '这个案例很有代表性，建议大家重点关注民法典第311条关于善意取得的构成要件。', 'EXPERIENCE');

-- 插入示例学习小组
INSERT INTO study_groups (group_name, description, group_type, study_area, creator_id, max_members) VALUES
('民法典合同编学习小组', '专门学习和讨论民法典合同编相关内容，每周定期组织案例分析和法条解读。', 'STUDY', 'CONTRACT_LAW', 1, 30),
('物权法实务讨论组', '结合实际案例深入讨论物权法相关问题，适合有一定基础的学习者。', 'DISCUSSION', 'PROPERTY_LAW', 1, 25),
('婚姻家庭法案例分析小组', '通过真实案例分析婚姻家庭法的适用，帮助大家理解相关法律条文。', 'CASE_ANALYSIS', 'FAMILY_LAW', 1, 40);

-- 插入小组成员关系
INSERT INTO study_group_members (group_id, user_id, role) VALUES
(1, 1, 'ADMIN'),
(2, 1, 'ADMIN'),
(3, 1, 'ADMIN');

-- 插入示例活动
INSERT INTO community_activities (activity_name, description, activity_type, organizer_id, start_time, end_time, max_participants) VALUES
('民法典知识竞赛', '测试大家对民法典基础知识的掌握程度，设置丰富奖品。', 'LEGAL_QUIZ', 1, '2024-02-15 19:00:00', '2024-02-15 21:00:00', 50),
('专家讲座：合同法实务要点', '邀请资深律师分享合同法在实务中的应用要点和注意事项。', 'EXPERT_LECTURE', 1, '2024-02-20 14:00:00', '2024-02-20 16:00:00', 100);

-- 创建视图：社区活跃度统计
CREATE VIEW v_community_activity_stats AS
SELECT 
    DATE(created_at) as activity_date,
    COUNT(CASE WHEN post_type = 'HELP' THEN 1 END) as help_posts,
    COUNT(CASE WHEN post_type = 'SHARE' THEN 1 END) as share_posts,
    COUNT(CASE WHEN post_type = 'DISCUSSION' THEN 1 END) as discussion_posts,
    COUNT(*) as total_posts,
    AVG(reply_count) as avg_replies_per_post,
    AVG(like_count) as avg_likes_per_post
FROM community_posts 
WHERE status = 'NORMAL'
GROUP BY DATE(created_at)
ORDER BY activity_date DESC;

-- 创建存储过程：获取用户社区贡献统计
DELIMITER //
CREATE PROCEDURE GetUserCommunityContribution(IN p_user_id BIGINT)
BEGIN
    SELECT 
        u.username,
        COUNT(DISTINCT p.id) as total_posts,
        COUNT(DISTINCT r.id) as total_replies,
        COALESCE(SUM(p.like_count), 0) as total_post_likes,
        COALESCE(SUM(r.like_count), 0) as total_reply_likes,
        COUNT(CASE WHEN r.is_best_answer = TRUE THEN 1 END) as best_answers,
        COUNT(DISTINCT sgm.group_id) as joined_groups,
        COUNT(DISTINCT sg.id) as created_groups
    FROM users u
    LEFT JOIN community_posts p ON u.id = p.user_id AND p.status = 'NORMAL'
    LEFT JOIN community_replies r ON u.id = r.user_id AND r.status = 'NORMAL'
    LEFT JOIN study_group_members sgm ON u.id = sgm.user_id AND sgm.status = 'ACTIVE'
    LEFT JOIN study_groups sg ON u.id = sg.creator_id AND sg.status = 'ACTIVE'
    WHERE u.id = p_user_id
    GROUP BY u.id, u.username;
END //
DELIMITER ;

-- 创建触发器：自动更新帖子回复数
DELIMITER //
CREATE TRIGGER tr_update_post_reply_count 
AFTER INSERT ON community_replies
FOR EACH ROW
BEGIN
    UPDATE community_posts 
    SET reply_count = reply_count + 1,
        last_reply_time = NEW.created_at,
        last_reply_user_id = NEW.user_id
    WHERE id = NEW.post_id;
END //
DELIMITER ;

-- 创建触发器：自动更新小组成员数
DELIMITER //
CREATE TRIGGER tr_update_group_member_count 
AFTER INSERT ON study_group_members
FOR EACH ROW
BEGIN
    IF NEW.status = 'ACTIVE' THEN
        UPDATE study_groups 
        SET current_members = current_members + 1,
            last_activity_time = NOW()
        WHERE id = NEW.group_id;
    END IF;
END //
DELIMITER ;

-- 创建触发器：成员退出时更新小组成员数
DELIMITER //
CREATE TRIGGER tr_update_group_member_count_on_leave 
AFTER UPDATE ON study_group_members
FOR EACH ROW
BEGIN
    IF OLD.status = 'ACTIVE' AND NEW.status IN ('LEFT', 'KICKED') THEN
        UPDATE study_groups 
        SET current_members = GREATEST(1, current_members - 1)
        WHERE id = NEW.group_id;
    ELSEIF OLD.status IN ('LEFT', 'KICKED') AND NEW.status = 'ACTIVE' THEN
        UPDATE study_groups 
        SET current_members = current_members + 1,
            last_activity_time = NOW()
        WHERE id = NEW.group_id;
    END IF;
END //
DELIMITER ;