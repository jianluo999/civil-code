-- 民法典生活游戏 - 基础数据初始化脚本
-- 如法律体系的基石，奠定系统运行的根基

-- 插入系统角色数据
INSERT INTO roles (code, name, description, role_type, status, sort_order, is_system) VALUES
('SUPER_ADMIN', '超级管理员', '系统最高权限管理员，如法官般拥有最终裁决权', 'SYSTEM', 'ACTIVE', 1, TRUE),
('ADMIN', '系统管理员', '系统管理员，如法院院长般管理系统运行', 'SYSTEM', 'ACTIVE', 2, TRUE),
('CONTENT_MANAGER', '内容管理员', '负责场景和案例内容管理，如法律编辑般精心雕琢每个细节', 'BUSINESS', 'ACTIVE', 3, TRUE),
('TEACHER', '法律教师', '法律教育工作者，如传道授业的师者', 'BUSINESS', 'ACTIVE', 4, FALSE),
('STUDENT', '学生用户', '在校学生，法律知识的求索者', 'BUSINESS', 'ACTIVE', 5, FALSE),
('CITIZEN', '普通市民', '普通用户，生活中的法律实践者', 'BUSINESS', 'ACTIVE', 6, FALSE),
('LEGAL_PROFESSIONAL', '法律专业人士', '律师、法官等法律从业者', 'BUSINESS', 'ACTIVE', 7, FALSE),
('GUEST', '访客用户', '未注册的访问者，法律世界的初探者', 'SYSTEM', 'ACTIVE', 8, TRUE);

-- 插入系统权限数据
INSERT INTO permissions (code, name, description, resource, action, permission_type, status, parent_id, permission_level, sort_order, is_system) VALUES
-- 系统管理权限
('SYSTEM:MANAGE', '系统管理', '系统管理总权限', 'system', 'manage', 'MENU', 'ACTIVE', NULL, 1, 1, TRUE),
('SYSTEM:USER:VIEW', '查看用户', '查看用户信息权限', 'system:user', 'view', 'API', 'ACTIVE', 1, 2, 2, TRUE),
('SYSTEM:USER:CREATE', '创建用户', '创建用户权限', 'system:user', 'create', 'API', 'ACTIVE', 1, 2, 3, TRUE),
('SYSTEM:USER:UPDATE', '更新用户', '更新用户信息权限', 'system:user', 'update', 'API', 'ACTIVE', 1, 2, 4, TRUE),
('SYSTEM:USER:DELETE', '删除用户', '删除用户权限', 'system:user', 'delete', 'API', 'ACTIVE', 1, 2, 5, TRUE),
('SYSTEM:ROLE:MANAGE', '角色管理', '角色管理权限', 'system:role', 'manage', 'API', 'ACTIVE', 1, 2, 6, TRUE),
('SYSTEM:PERMISSION:MANAGE', '权限管理', '权限管理权限', 'system:permission', 'manage', 'API', 'ACTIVE', 1, 2, 7, TRUE),

-- 内容管理权限
('CONTENT:MANAGE', '内容管理', '内容管理总权限', 'content', 'manage', 'MENU', 'ACTIVE', NULL, 1, 10, TRUE),
('CONTENT:SCENARIO:VIEW', '查看场景', '查看场景内容权限', 'content:scenario', 'view', 'API', 'ACTIVE', 8, 2, 11, TRUE),
('CONTENT:SCENARIO:CREATE', '创建场景', '创建场景权限', 'content:scenario', 'create', 'API', 'ACTIVE', 8, 2, 12, TRUE),
('CONTENT:SCENARIO:UPDATE', '更新场景', '更新场景权限', 'content:scenario', 'update', 'API', 'ACTIVE', 8, 2, 13, TRUE),
('CONTENT:SCENARIO:DELETE', '删除场景', '删除场景权限', 'content:scenario', 'delete', 'API', 'ACTIVE', 8, 2, 14, TRUE),
('CONTENT:CASE:VIEW', '查看案例', '查看案例权限', 'content:case', 'view', 'API', 'ACTIVE', 8, 2, 15, TRUE),
('CONTENT:CASE:CREATE', '创建案例', '创建案例权限', 'content:case', 'create', 'API', 'ACTIVE', 8, 2, 16, TRUE),
('CONTENT:CASE:UPDATE', '更新案例', '更新案例权限', 'content:case', 'update', 'API', 'ACTIVE', 8, 2, 17, TRUE),
('CONTENT:CASE:DELETE', '删除案例', '删除案例权限', 'content:case', 'delete', 'API', 'ACTIVE', 8, 2, 18, TRUE),

-- 学习功能权限
('LEARNING:ACCESS', '学习功能', '学习功能访问权限', 'learning', 'access', 'MENU', 'ACTIVE', NULL, 1, 20, TRUE),
('LEARNING:SCENARIO:PARTICIPATE', '参与场景', '参与场景学习权限', 'learning:scenario', 'participate', 'API', 'ACTIVE', 16, 2, 21, TRUE),
('LEARNING:CASE:STUDY', '案例学习', '案例学习权限', 'learning:case', 'study', 'API', 'ACTIVE', 16, 2, 22, TRUE),
('LEARNING:PROGRESS:VIEW', '查看进度', '查看学习进度权限', 'learning:progress', 'view', 'API', 'ACTIVE', 16, 2, 23, TRUE),
('LEARNING:ACHIEVEMENT:VIEW', '查看成就', '查看学习成就权限', 'learning:achievement', 'view', 'API', 'ACTIVE', 16, 2, 24, TRUE),

-- 社区功能权限
('COMMUNITY:ACCESS', '社区功能', '社区功能访问权限', 'community', 'access', 'MENU', 'ACTIVE', NULL, 1, 30, TRUE),
('COMMUNITY:POST:CREATE', '发布帖子', '发布社区帖子权限', 'community:post', 'create', 'API', 'ACTIVE', 21, 2, 31, TRUE),
('COMMUNITY:POST:COMMENT', '评论帖子', '评论帖子权限', 'community:post', 'comment', 'API', 'ACTIVE', 21, 2, 32, TRUE),
('COMMUNITY:DISCUSSION:JOIN', '参与讨论', '参与社区讨论权限', 'community:discussion', 'join', 'API', 'ACTIVE', 21, 2, 33, TRUE),

-- 个人中心权限
('PROFILE:MANAGE', '个人中心', '个人中心管理权限', 'profile', 'manage', 'MENU', 'ACTIVE', NULL, 1, 40, TRUE),
('PROFILE:VIEW', '查看资料', '查看个人资料权限', 'profile', 'view', 'API', 'ACTIVE', 25, 2, 41, TRUE),
('PROFILE:UPDATE', '更新资料', '更新个人资料权限', 'profile', 'update', 'API', 'ACTIVE', 25, 2, 42, TRUE);

-- 为角色分配权限
-- 超级管理员拥有所有权限
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p WHERE r.code = 'SUPER_ADMIN';

-- 系统管理员拥有系统管理和内容管理权限
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p 
WHERE r.code = 'ADMIN' AND (p.code LIKE 'SYSTEM:%' OR p.code LIKE 'CONTENT:%' OR p.code LIKE 'PROFILE:%');

-- 内容管理员拥有内容管理权限
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p 
WHERE r.code = 'CONTENT_MANAGER' AND (p.code LIKE 'CONTENT:%' OR p.code LIKE 'LEARNING:%' OR p.code LIKE 'PROFILE:%');

-- 法律教师拥有学习和社区权限
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p 
WHERE r.code = 'TEACHER' AND (p.code LIKE 'LEARNING:%' OR p.code LIKE 'COMMUNITY:%' OR p.code LIKE 'PROFILE:%' OR p.code LIKE 'CONTENT:%VIEW');

-- 学生用户拥有学习和社区权限
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p 
WHERE r.code = 'STUDENT' AND (p.code LIKE 'LEARNING:%' OR p.code LIKE 'COMMUNITY:%' OR p.code LIKE 'PROFILE:%');

-- 普通市民拥有学习和社区权限
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p 
WHERE r.code = 'CITIZEN' AND (p.code LIKE 'LEARNING:%' OR p.code LIKE 'COMMUNITY:%' OR p.code LIKE 'PROFILE:%');

-- 法律专业人士拥有学习、社区和部分内容查看权限
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p 
WHERE r.code = 'LEGAL_PROFESSIONAL' AND (p.code LIKE 'LEARNING:%' OR p.code LIKE 'COMMUNITY:%' OR p.code LIKE 'PROFILE:%' OR p.code LIKE 'CONTENT:%VIEW');

-- 访客用户只有基本查看权限
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p 
WHERE r.code = 'GUEST' AND (p.code = 'LEARNING:ACCESS' OR p.code = 'PROFILE:VIEW');

-- 创建默认管理员用户
INSERT INTO users (username, password, email, real_name, nickname, status, email_verified, phone_verified) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfR8PqPHDOjg5yxn/PXnEgC2', 'admin@civilcode.com', '系统管理员', '法律守护者', 'ACTIVE', TRUE, FALSE);

-- 为管理员分配超级管理员角色
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.username = 'admin' AND r.code = 'SUPER_ADMIN';

-- 为管理员创建用户配置
INSERT INTO user_profiles (user_id, life_status, legal_knowledge_level, theme_preference, learning_preferences, privacy_settings, notification_settings)
SELECT id, 'WORKING', 'EXPERT', 'AUTO', 
    JSON_OBJECT('preferredLearningTime', 'evening', 'learningStyle', 'comprehensive', 'difficultyLevel', 'advanced'),
    JSON_OBJECT('profileVisibility', 'private', 'showLearningProgress', false, 'allowDirectMessage', true),
    JSON_OBJECT('emailNotification', true, 'pushNotification', true, 'weeklyReport', true)
FROM users WHERE username = 'admin';

-- 创建示例普通用户
INSERT INTO users (username, password, email, real_name, nickname, gender, age, occupation, education_level, status, email_verified) VALUES
('zhangsan', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfR8PqPHDOjg5yxn/PXnEgC2', 'zhangsan@example.com', '张三', '法律小白', 'MALE', 28, '软件工程师', 'BACHELOR', 'ACTIVE', TRUE),
('lisi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfR8PqPHDOjg5yxn/PXnEgC2', 'lisi@example.com', '李四', '生活达人', 'FEMALE', 32, '市场经理', 'MASTER', 'ACTIVE', TRUE),
('wangwu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfR8PqPHDOjg5yxn/PXnEgC2', 'wangwu@example.com', '王五', '法律学子', 'MALE', 22, '法学学生', 'BACHELOR', 'ACTIVE', TRUE);

-- 为示例用户分配角色
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.username = 'zhangsan' AND r.code = 'CITIZEN';

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.username = 'lisi' AND r.code = 'CITIZEN';

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.username = 'wangwu' AND r.code = 'STUDENT';

-- 为示例用户创建用户配置
INSERT INTO user_profiles (user_id, life_status, marital_status, has_children, work_nature, income_level, residence_type, legal_knowledge_level, learning_preferences, interest_tags)
SELECT u.id, 'WORKING', 'SINGLE', FALSE, 'ENTERPRISE', 'MEDIUM', 'URBAN', 'BEGINNER',
    JSON_OBJECT('preferredLearningTime', 'weekend', 'learningStyle', 'interactive', 'difficultyLevel', 'beginner'),
    JSON_ARRAY('合同法', '劳动法', '消费者权益')
FROM users u WHERE u.username = 'zhangsan';

INSERT INTO user_profiles (user_id, life_status, marital_status, has_children, children_count, work_nature, income_level, residence_type, legal_knowledge_level, learning_preferences, interest_tags)
SELECT u.id, 'WORKING', 'MARRIED', TRUE, 1, 'ENTERPRISE', 'MEDIUM_HIGH', 'URBAN', 'BASIC',
    JSON_OBJECT('preferredLearningTime', 'evening', 'learningStyle', 'practical', 'difficultyLevel', 'intermediate'),
    JSON_ARRAY('婚姻家庭法', '物权法', '子女教育')
FROM users u WHERE u.username = 'lisi';

INSERT INTO user_profiles (user_id, life_status, marital_status, has_children, work_nature, legal_knowledge_level, learning_preferences, interest_tags)
SELECT u.id, 'STUDENT', 'SINGLE', FALSE, 'STUDENT', 'INTERMEDIATE',
    JSON_OBJECT('preferredLearningTime', 'anytime', 'learningStyle', 'comprehensive', 'difficultyLevel', 'advanced'),
    JSON_ARRAY('民法总则', '合同法', '侵权责任法', '物权法')
FROM users u WHERE u.username = 'wangwu';