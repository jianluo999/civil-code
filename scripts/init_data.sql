-- Initial data for Civil Code Game
-- Basic roles, permissions, and admin user

-- Insert system roles
INSERT IGNORE INTO roles (code, name, description, role_type, status, sort_order, is_system) VALUES
('SUPER_ADMIN', 'Super Administrator', 'System super admin with all permissions', 'SYSTEM', 'ACTIVE', 1, TRUE),
('ADMIN', 'System Administrator', 'System administrator', 'SYSTEM', 'ACTIVE', 2, TRUE),
('CONTENT_MANAGER', 'Content Manager', 'Content management role', 'BUSINESS', 'ACTIVE', 3, TRUE),
('TEACHER', 'Legal Teacher', 'Legal education professional', 'BUSINESS', 'ACTIVE', 4, FALSE),
('STUDENT', 'Student User', 'Student role', 'BUSINESS', 'ACTIVE', 5, FALSE),
('CITIZEN', 'Citizen User', 'Normal citizen user', 'BUSINESS', 'ACTIVE', 6, FALSE),
('LEGAL_PROFESSIONAL', 'Legal Professional', 'Lawyer, judge etc.', 'BUSINESS', 'ACTIVE', 7, FALSE),
('GUEST', 'Guest User', 'Unregistered visitor', 'SYSTEM', 'ACTIVE', 8, TRUE);

-- Insert system permissions
INSERT IGNORE INTO permissions (code, name, description, resource, action, permission_type, status, parent_id, permission_level, sort_order, is_system) VALUES
-- System management permissions
('SYSTEM:MANAGE', 'System Management', 'System management permission', 'system', 'manage', 'MENU', 'ACTIVE', NULL, 1, 1, TRUE),
('SYSTEM:USER:VIEW', 'View Users', 'View user information', 'system:user', 'view', 'API', 'ACTIVE', 1, 2, 2, TRUE),
('SYSTEM:USER:CREATE', 'Create Users', 'Create user permission', 'system:user', 'create', 'API', 'ACTIVE', 1, 2, 3, TRUE),
('SYSTEM:USER:UPDATE', 'Update Users', 'Update user information', 'system:user', 'update', 'API', 'ACTIVE', 1, 2, 4, TRUE),
('SYSTEM:USER:DELETE', 'Delete Users', 'Delete user permission', 'system:user', 'delete', 'API', 'ACTIVE', 1, 2, 5, TRUE),
('SYSTEM:ROLE:MANAGE', 'Role Management', 'Role management permission', 'system:role', 'manage', 'API', 'ACTIVE', 1, 2, 6, TRUE),
('SYSTEM:PERMISSION:MANAGE', 'Permission Management', 'Permission management', 'system:permission', 'manage', 'API', 'ACTIVE', 1, 2, 7, TRUE),

-- Content management permissions
('CONTENT:MANAGE', 'Content Management', 'Content management permission', 'content', 'manage', 'MENU', 'ACTIVE', NULL, 1, 10, TRUE),
('CONTENT:SCENARIO:VIEW', 'View Scenarios', 'View scenario content', 'content:scenario', 'view', 'API', 'ACTIVE', 8, 2, 11, TRUE),
('CONTENT:SCENARIO:CREATE', 'Create Scenarios', 'Create scenario permission', 'content:scenario', 'create', 'API', 'ACTIVE', 8, 2, 12, TRUE),
('CONTENT:SCENARIO:UPDATE', 'Update Scenarios', 'Update scenario permission', 'content:scenario', 'update', 'API', 'ACTIVE', 8, 2, 13, TRUE),
('CONTENT:SCENARIO:DELETE', 'Delete Scenarios', 'Delete scenario permission', 'content:scenario', 'delete', 'API', 'ACTIVE', 8, 2, 14, TRUE),
('CONTENT:CASE:VIEW', 'View Cases', 'View case permission', 'content:case', 'view', 'API', 'ACTIVE', 8, 2, 15, TRUE),
('CONTENT:CASE:CREATE', 'Create Cases', 'Create case permission', 'content:case', 'create', 'API', 'ACTIVE', 8, 2, 16, TRUE),
('CONTENT:CASE:UPDATE', 'Update Cases', 'Update case permission', 'content:case', 'update', 'API', 'ACTIVE', 8, 2, 17, TRUE),
('CONTENT:CASE:DELETE', 'Delete Cases', 'Delete case permission', 'content:case', 'delete', 'API', 'ACTIVE', 8, 2, 18, TRUE),

-- Learning permissions
('LEARNING:ACCESS', 'Learning Access', 'Learning function access', 'learning', 'access', 'MENU', 'ACTIVE', NULL, 1, 20, TRUE),
('LEARNING:SCENARIO:PARTICIPATE', 'Participate Scenarios', 'Participate in scenario learning', 'learning:scenario', 'participate', 'API', 'ACTIVE', 16, 2, 21, TRUE),
('LEARNING:CASE:STUDY', 'Case Study', 'Case study permission', 'learning:case', 'study', 'API', 'ACTIVE', 16, 2, 22, TRUE),
('LEARNING:PROGRESS:VIEW', 'View Progress', 'View learning progress', 'learning:progress', 'view', 'API', 'ACTIVE', 16, 2, 23, TRUE),
('LEARNING:ACHIEVEMENT:VIEW', 'View Achievements', 'View learning achievements', 'learning:achievement', 'view', 'API', 'ACTIVE', 16, 2, 24, TRUE),

-- Community permissions
('COMMUNITY:ACCESS', 'Community Access', 'Community function access', 'community', 'access', 'MENU', 'ACTIVE', NULL, 1, 30, TRUE),
('COMMUNITY:POST:CREATE', 'Create Posts', 'Create community posts', 'community:post', 'create', 'API', 'ACTIVE', 21, 2, 31, TRUE),
('COMMUNITY:POST:COMMENT', 'Comment Posts', 'Comment on posts', 'community:post', 'comment', 'API', 'ACTIVE', 21, 2, 32, TRUE),
('COMMUNITY:DISCUSSION:JOIN', 'Join Discussions', 'Join community discussions', 'community:discussion', 'join', 'API', 'ACTIVE', 21, 2, 33, TRUE),

-- Profile permissions
('PROFILE:MANAGE', 'Profile Management', 'Profile management', 'profile', 'manage', 'MENU', 'ACTIVE', NULL, 1, 40, TRUE),
('PROFILE:VIEW', 'View Profile', 'View personal profile', 'profile', 'view', 'API', 'ACTIVE', 25, 2, 41, TRUE),
('PROFILE:UPDATE', 'Update Profile', 'Update personal profile', 'profile', 'update', 'API', 'ACTIVE', 25, 2, 42, TRUE);

-- Assign permissions to roles
-- Super admin gets all permissions
INSERT IGNORE INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p WHERE r.code = 'SUPER_ADMIN';

-- Admin gets system and content management permissions
INSERT IGNORE INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p 
WHERE r.code = 'ADMIN' AND (p.code LIKE 'SYSTEM:%' OR p.code LIKE 'CONTENT:%' OR p.code LIKE 'PROFILE:%');

-- Content manager gets content management permissions
INSERT IGNORE INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p 
WHERE r.code = 'CONTENT_MANAGER' AND (p.code LIKE 'CONTENT:%' OR p.code LIKE 'LEARNING:%' OR p.code LIKE 'PROFILE:%');

-- Citizens get learning and community permissions
INSERT IGNORE INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p 
WHERE r.code = 'CITIZEN' AND (p.code LIKE 'LEARNING:%' OR p.code LIKE 'COMMUNITY:%' OR p.code LIKE 'PROFILE:%');

-- Students get learning and community permissions
INSERT IGNORE INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p 
WHERE r.code = 'STUDENT' AND (p.code LIKE 'LEARNING:%' OR p.code LIKE 'COMMUNITY:%' OR p.code LIKE 'PROFILE:%');

-- Create default admin user
-- Password is 'admin123' hashed with BCrypt
INSERT IGNORE INTO users (username, password, email, real_name, nickname, status, email_verified, phone_verified) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfR8PqPHDOjg5yxn/PXnEgC2', 'admin@civilcode.com', 'System Administrator', 'Legal Guardian', 'ACTIVE', TRUE, FALSE);

-- Assign super admin role to admin user
INSERT IGNORE INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.username = 'admin' AND r.code = 'SUPER_ADMIN';

-- Create admin user profile
INSERT IGNORE INTO user_profiles (user_id, life_status, legal_knowledge_level, theme_preference, learning_preferences, privacy_settings, notification_settings)
SELECT id, 'WORKING', 'EXPERT', 'AUTO', 
    JSON_OBJECT('preferredLearningTime', 'evening', 'learningStyle', 'comprehensive', 'difficultyLevel', 'advanced'),
    JSON_OBJECT('profileVisibility', 'private', 'showLearningProgress', false, 'allowDirectMessage', true),
    JSON_OBJECT('emailNotification', true, 'pushNotification', true, 'weeklyReport', true)
FROM users WHERE username = 'admin';

-- Create sample users
INSERT IGNORE INTO users (username, password, email, real_name, nickname, gender, age, occupation, education_level, status, email_verified) VALUES
('zhangsan', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfR8PqPHDOjg5yxn/PXnEgC2', 'zhangsan@example.com', 'Zhang San', 'Legal Newbie', 'MALE', 28, 'Software Engineer', 'BACHELOR', 'ACTIVE', TRUE),
('lisi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfR8PqPHDOjg5yxn/PXnEgC2', 'lisi@example.com', 'Li Si', 'Life Expert', 'FEMALE', 32, 'Marketing Manager', 'MASTER', 'ACTIVE', TRUE),
('wangwu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfR8PqPHDOjg5yxn/PXnEgC2', 'wangwu@example.com', 'Wang Wu', 'Law Student', 'MALE', 22, 'Law Student', 'BACHELOR', 'ACTIVE', TRUE);

-- Assign roles to sample users
INSERT IGNORE INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.username = 'zhangsan' AND r.code = 'CITIZEN';

INSERT IGNORE INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.username = 'lisi' AND r.code = 'CITIZEN';

INSERT IGNORE INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.username = 'wangwu' AND r.code = 'STUDENT';

-- Create profiles for sample users
INSERT IGNORE INTO user_profiles (user_id, life_status, marital_status, has_children, work_nature, income_level, residence_type, legal_knowledge_level, learning_preferences, interest_tags)
SELECT u.id, 'WORKING', 'SINGLE', FALSE, 'ENTERPRISE', 'MEDIUM', 'URBAN', 'BEGINNER',
    JSON_OBJECT('preferredLearningTime', 'weekend', 'learningStyle', 'interactive', 'difficultyLevel', 'beginner'),
    JSON_ARRAY('Contract Law', 'Labor Law', 'Consumer Rights')
FROM users u WHERE u.username = 'zhangsan';

INSERT IGNORE INTO user_profiles (user_id, life_status, marital_status, has_children, children_count, work_nature, income_level, residence_type, legal_knowledge_level, learning_preferences, interest_tags)
SELECT u.id, 'WORKING', 'MARRIED', TRUE, 1, 'ENTERPRISE', 'MEDIUM_HIGH', 'URBAN', 'BASIC',
    JSON_OBJECT('preferredLearningTime', 'evening', 'learningStyle', 'practical', 'difficultyLevel', 'intermediate'),
    JSON_ARRAY('Marriage Law', 'Property Law', 'Children Education')
FROM users u WHERE u.username = 'lisi';

INSERT IGNORE INTO user_profiles (user_id, life_status, marital_status, has_children, work_nature, legal_knowledge_level, learning_preferences, interest_tags)
SELECT u.id, 'STUDENT', 'SINGLE', FALSE, 'STUDENT', 'INTERMEDIATE',
    JSON_OBJECT('preferredLearningTime', 'anytime', 'learningStyle', 'comprehensive', 'difficultyLevel', 'advanced'),
    JSON_ARRAY('General Civil Law', 'Contract Law', 'Tort Law', 'Property Law')
FROM users u WHERE u.username = 'wangwu';