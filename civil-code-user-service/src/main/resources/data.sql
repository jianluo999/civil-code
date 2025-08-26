-- 民法典生活游戏 - 初始化数据脚本
-- 如法律条文般严谨地定义系统的基础数据

-- 插入系统角色
INSERT INTO roles (id, code, name, description, role_type, status, sort_order, is_system, created_at, updated_at) VALUES
(1, 'ADMIN', '系统管理员', '拥有系统最高权限，如法官般公正执法', 'SYSTEM', 'ACTIVE', 1, true, NOW(), NOW()),
(2, 'TEACHER', '法律教师', '负责法律教学，如师者般传道授业', 'BUSINESS', 'ACTIVE', 2, true, NOW(), NOW()),
(3, 'STUDENT', '学生', '学习法律知识，如求学者般虚心好学', 'BUSINESS', 'ACTIVE', 3, true, NOW(), NOW()),
(4, 'CITIZEN', '普通公民', '享有基本权利，如公民般遵纪守法', 'BUSINESS', 'ACTIVE', 4, true, NOW(), NOW()),
(5, 'LAWYER', '律师', '提供法律服务，如律师般维护正义', 'BUSINESS', 'ACTIVE', 5, false, NOW(), NOW());

-- 插入系统权限
INSERT INTO permissions (id, code, name, description, resource, action, permission_type, status, parent_id, permission_level, sort_order, is_system, created_at, updated_at) VALUES
-- 用户管理权限
(1, 'user:view', '查看用户', '查看用户信息的权限', 'user', 'view', 'API', 'ACTIVE', NULL, 1, 1, true, NOW(), NOW()),
(2, 'user:create', '创建用户', '创建新用户的权限', 'user', 'create', 'API', 'ACTIVE', NULL, 1, 2, true, NOW(), NOW()),
(3, 'user:update', '更新用户', '修改用户信息的权限', 'user', 'update', 'API', 'ACTIVE', NULL, 1, 3, true, NOW(), NOW()),
(4, 'user:delete', '删除用户', '删除用户的权限', 'user', 'delete', 'API', 'ACTIVE', NULL, 1, 4, true, NOW(), NOW()),

-- 角色管理权限
(5, 'role:view', '查看角色', '查看角色信息的权限', 'role', 'view', 'API', 'ACTIVE', NULL, 1, 5, true, NOW(), NOW()),
(6, 'role:create', '创建角色', '创建新角色的权限', 'role', 'create', 'API', 'ACTIVE', NULL, 1, 6, true, NOW(), NOW()),
(7, 'role:update', '更新角色', '修改角色信息的权限', 'role', 'update', 'API', 'ACTIVE', NULL, 1, 7, true, NOW(), NOW()),
(8, 'role:delete', '删除角色', '删除角色的权限', 'role', 'delete', 'API', 'ACTIVE', NULL, 1, 8, true, NOW(), NOW()),

-- 权限管理权限
(9, 'permission:view', '查看权限', '查看权限信息的权限', 'permission', 'view', 'API', 'ACTIVE', NULL, 1, 9, true, NOW(), NOW()),
(10, 'permission:create', '创建权限', '创建新权限的权限', 'permission', 'create', 'API', 'ACTIVE', NULL, 1, 10, true, NOW(), NOW()),
(11, 'permission:update', '更新权限', '修改权限信息的权限', 'permission', 'update', 'API', 'ACTIVE', NULL, 1, 11, true, NOW(), NOW()),
(12, 'permission:delete', '删除权限', '删除权限的权限', 'permission', 'delete', 'API', 'ACTIVE', NULL, 1, 12, true, NOW(), NOW()),

-- 场景管理权限
(13, 'scenario:view', '查看场景', '查看法律场景的权限', 'scenario', 'view', 'API', 'ACTIVE', NULL, 1, 13, true, NOW(), NOW()),
(14, 'scenario:create', '创建场景', '创建法律场景的权限', 'scenario', 'create', 'API', 'ACTIVE', NULL, 1, 14, true, NOW(), NOW()),
(15, 'scenario:update', '更新场景', '修改法律场景的权限', 'scenario', 'update', 'API', 'ACTIVE', NULL, 1, 15, true, NOW(), NOW()),
(16, 'scenario:delete', '删除场景', '删除法律场景的权限', 'scenario', 'delete', 'API', 'ACTIVE', NULL, 1, 16, true, NOW(), NOW()),

-- 案例管理权限
(17, 'case:view', '查看案例', '查看法律案例的权限', 'case', 'view', 'API', 'ACTIVE', NULL, 1, 17, true, NOW(), NOW()),
(18, 'case:create', '创建案例', '创建法律案例的权限', 'case', 'create', 'API', 'ACTIVE', NULL, 1, 18, true, NOW(), NOW()),
(19, 'case:update', '更新案例', '修改法律案例的权限', 'case', 'update', 'API', 'ACTIVE', NULL, 1, 19, true, NOW(), NOW()),
(20, 'case:delete', '删除案例', '删除法律案例的权限', 'case', 'delete', 'API', 'ACTIVE', NULL, 1, 20, true, NOW(), NOW()),

-- 学习管理权限
(21, 'learning:view', '查看学习记录', '查看学习记录的权限', 'learning', 'view', 'API', 'ACTIVE', NULL, 1, 21, true, NOW(), NOW()),
(22, 'learning:create', '创建学习记录', '创建学习记录的权限', 'learning', 'create', 'API', 'ACTIVE', NULL, 1, 22, true, NOW(), NOW()),
(23, 'learning:update', '更新学习记录', '修改学习记录的权限', 'learning', 'update', 'API', 'ACTIVE', NULL, 1, 23, true, NOW(), NOW()),

-- 社区管理权限
(24, 'community:view', '查看社区', '查看社区内容的权限', 'community', 'view', 'API', 'ACTIVE', NULL, 1, 24, true, NOW(), NOW()),
(25, 'community:post', '发布内容', '在社区发布内容的权限', 'community', 'post', 'API', 'ACTIVE', NULL, 1, 25, true, NOW(), NOW()),
(26, 'community:comment', '评论内容', '在社区评论的权限', 'community', 'comment', 'API', 'ACTIVE', NULL, 1, 26, true, NOW(), NOW()),
(27, 'community:moderate', '社区管理', '管理社区内容的权限', 'community', 'moderate', 'API', 'ACTIVE', NULL, 1, 27, true, NOW(), NOW());

-- 角色权限关联
INSERT INTO role_permissions (role_id, permission_id) VALUES
-- 管理员拥有所有权限
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 10), (1, 11), (1, 12),
(1, 13), (1, 14), (1, 15), (1, 16), (1, 17), (1, 18), (1, 19), (1, 20), (1, 21), (1, 22), (1, 23),
(1, 24), (1, 25), (1, 26), (1, 27),

-- 教师权限
(2, 1), (2, 13), (2, 14), (2, 15), (2, 17), (2, 18), (2, 19), (2, 21), (2, 22), (2, 23), (2, 24), (2, 25), (2, 26), (2, 27),

-- 学生权限
(3, 13), (3, 17), (3, 21), (3, 22), (3, 24), (3, 25), (3, 26),

-- 普通公民权限
(4, 13), (4, 17), (4, 21), (4, 22), (4, 24), (4, 25), (4, 26),

-- 律师权限
(5, 1), (5, 13), (5, 17), (5, 18), (5, 19), (5, 21), (5, 22), (5, 23), (5, 24), (5, 25), (5, 26);

-- 创建默认管理员用户
INSERT INTO users (id, username, password, email, real_name, nickname, status, email_verified, phone_verified, login_failure_count, created_at, updated_at) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBaYMountjdMYO', 'admin@civilcode.com', '系统管理员', '法律守护者', 'ACTIVE', true, false, 0, NOW(), NOW());

-- 管理员角色关联
INSERT INTO user_roles (user_id, role_id) VALUES (1, 1);

-- 创建管理员配置
INSERT INTO user_profiles (id, user_id, life_status, marital_status, has_children, children_count, has_property, has_vehicle, work_nature, income_level, residence_type, legal_knowledge_level, theme_preference, language_preference, timezone, created_at, updated_at) VALUES
(1, 1, 'WORKING', 'SINGLE', false, 0, false, false, 'GOVERNMENT', 'MEDIUM', 'URBAN', 'EXPERT', 'AUTO', 'zh-CN', 'Asia/Shanghai', NOW(), NOW());