-- 民法典生活游戏 - 用户服务数据库初始化脚本
-- 如法律条文般严谨，如诗歌般优美

-- 创建用户表
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID - 如身份证号般唯一标识',
    username VARCHAR(20) NOT NULL UNIQUE COMMENT '用户名 - 如姓名般重要的标识',
    password VARCHAR(100) NOT NULL COMMENT '密码 - 如隐私般需要保护',
    email VARCHAR(50) UNIQUE COMMENT '邮箱 - 现代通信的重要方式',
    phone VARCHAR(11) UNIQUE COMMENT '手机号 - 联系的纽带',
    real_name VARCHAR(20) COMMENT '真实姓名 - 法律主体的真实身份',
    nickname VARCHAR(30) COMMENT '昵称 - 个性化的展示',
    avatar_url VARCHAR(200) COMMENT '头像URL - 形象的展示',
    gender ENUM('MALE', 'FEMALE', 'OTHER') COMMENT '性别 - 自然人的基本属性',
    age INT COMMENT '年龄 - 影响民事行为能力的重要因素',
    occupation VARCHAR(50) COMMENT '职业 - 社会角色的体现',
    education_level ENUM('PRIMARY', 'JUNIOR_HIGH', 'SENIOR_HIGH', 'COLLEGE', 'BACHELOR', 'MASTER', 'DOCTOR') COMMENT '教育程度 - 知识背景',
    status ENUM('ACTIVE', 'INACTIVE', 'LOCKED', 'SUSPENDED', 'DELETED') NOT NULL DEFAULT 'ACTIVE' COMMENT '账户状态 - 如民事行为能力的状态',
    email_verified BOOLEAN NOT NULL DEFAULT FALSE COMMENT '邮箱验证状态',
    phone_verified BOOLEAN NOT NULL DEFAULT FALSE COMMENT '手机验证状态',
    last_login_time DATETIME COMMENT '最后登录时间',
    last_login_ip VARCHAR(45) COMMENT '最后登录IP',
    login_failure_count INT NOT NULL DEFAULT 0 COMMENT '登录失败次数',
    locked_until DATETIME COMMENT '账户锁定时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表 - 如民法典中的自然人，具有完整的民事权利能力';

-- 创建角色表
CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '角色ID',
    code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码 - 如法律条文编号般唯一',
    name VARCHAR(100) NOT NULL COMMENT '角色名称 - 如法律概念般清晰明确',
    description VARCHAR(500) COMMENT '角色描述 - 详细说明角色的职责和权限',
    role_type ENUM('SYSTEM', 'BUSINESS', 'CUSTOM') NOT NULL COMMENT '角色类型',
    status ENUM('ACTIVE', 'INACTIVE', 'DELETED') NOT NULL DEFAULT 'ACTIVE' COMMENT '角色状态',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序号 - 用于角色的显示顺序',
    is_system BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否系统内置角色',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_role_code (code),
    INDEX idx_role_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表 - 如法律中的身份地位，定义了用户在系统中的权利和义务';

-- 创建权限表
CREATE TABLE permissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '权限ID',
    code VARCHAR(100) NOT NULL UNIQUE COMMENT '权限编码 - 如法条编号般精确标识',
    name VARCHAR(100) NOT NULL COMMENT '权限名称 - 如权利名称般清晰明确',
    description VARCHAR(500) COMMENT '权限描述 - 详细说明权限的作用和范围',
    resource VARCHAR(200) NOT NULL COMMENT '资源标识 - 权限所控制的资源',
    action VARCHAR(50) NOT NULL COMMENT '操作类型 - 对资源的具体操作',
    permission_type ENUM('MENU', 'BUTTON', 'API', 'DATA') NOT NULL COMMENT '权限类型',
    status ENUM('ACTIVE', 'INACTIVE', 'DELETED') NOT NULL DEFAULT 'ACTIVE' COMMENT '权限状态',
    parent_id BIGINT COMMENT '父权限ID - 构建权限树结构',
    permission_level INT NOT NULL DEFAULT 1 COMMENT '权限级别 - 用于权限的层次管理',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序号',
    is_system BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否系统内置权限',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_permission_code (code),
    INDEX idx_permission_resource (resource)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='权限表 - 如民法典中的权利条款，明确定义了用户可以执行的操作';

-- 创建用户角色关联表
CREATE TABLE user_roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '关联ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    UNIQUE KEY uk_user_role (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表 - 如法律关系般连接用户与角色';

-- 创建角色权限关联表
CREATE TABLE role_permissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '关联ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    permission_id BIGINT NOT NULL COMMENT '权限ID',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    UNIQUE KEY uk_role_permission (role_id, permission_id),
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
    FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色权限关联表 - 如法条引用般连接角色与权限';

-- 创建用户配置表
CREATE TABLE user_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '配置ID',
    user_id BIGINT NOT NULL UNIQUE COMMENT '用户ID',
    life_status ENUM('STUDENT', 'WORKING', 'UNEMPLOYED', 'RETIRED', 'ENTREPRENEUR') COMMENT '生活状态 - 影响学习内容推荐的重要因素',
    marital_status ENUM('SINGLE', 'MARRIED', 'DIVORCED', 'WIDOWED') COMMENT '婚姻状况 - 影响婚姻家庭法学习',
    has_children BOOLEAN DEFAULT FALSE COMMENT '是否有子女',
    children_count INT DEFAULT 0 COMMENT '子女数量',
    has_property BOOLEAN DEFAULT FALSE COMMENT '是否有房产',
    has_vehicle BOOLEAN DEFAULT FALSE COMMENT '是否有车辆',
    work_nature ENUM('GOVERNMENT', 'ENTERPRISE', 'INSTITUTION', 'FREELANCE', 'STUDENT', 'OTHER') COMMENT '工作性质',
    income_level ENUM('LOW', 'MEDIUM_LOW', 'MEDIUM', 'MEDIUM_HIGH', 'HIGH') COMMENT '收入水平',
    residence_type ENUM('URBAN', 'SUBURBAN', 'RURAL') COMMENT '居住地区类型',
    legal_knowledge_level ENUM('BEGINNER', 'BASIC', 'INTERMEDIATE', 'ADVANCED', 'EXPERT') COMMENT '法律基础水平',
    learning_preferences JSON COMMENT '学习偏好 - JSON格式存储',
    interest_tags JSON COMMENT '兴趣标签 - JSON格式存储',
    bio VARCHAR(500) COMMENT '个人简介',
    signature VARCHAR(200) COMMENT '个性签名',
    privacy_settings JSON COMMENT '隐私设置 - JSON格式存储',
    notification_settings JSON COMMENT '通知设置 - JSON格式存储',
    theme_preference ENUM('LIGHT', 'DARK', 'AUTO') DEFAULT 'AUTO' COMMENT '主题偏好',
    language_preference VARCHAR(10) DEFAULT 'zh-CN' COMMENT '语言偏好',
    timezone VARCHAR(50) DEFAULT 'Asia/Shanghai' COMMENT '时区',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户配置表 - 如个人档案般详细记录用户的生活状态和学习偏好';