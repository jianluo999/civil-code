package com.civilcode.common.constant;

/**
 * 通用常量类
 * 定义系统中使用的各种常量，体现法律的严谨性
 */
public class CommonConstants {
    
    /**
     * 系统基础常量
     */
    public static final String SYSTEM_NAME = "民法典生活游戏";
    public static final String SYSTEM_VERSION = "1.0.0";
    public static final String SYSTEM_DESCRIPTION = "法律就是生活，生活处处有法";
    
    /**
     * HTTP响应状态码
     */
    public static final int SUCCESS_CODE = 200;
    public static final int ERROR_CODE = 500;
    public static final int UNAUTHORIZED_CODE = 401;
    public static final int FORBIDDEN_CODE = 403;
    public static final int NOT_FOUND_CODE = 404;
    
    /**
     * 响应消息
     */
    public static final String SUCCESS_MESSAGE = "操作成功";
    public static final String ERROR_MESSAGE = "系统异常";
    public static final String UNAUTHORIZED_MESSAGE = "未授权访问";
    public static final String FORBIDDEN_MESSAGE = "权限不足";
    public static final String NOT_FOUND_MESSAGE = "资源不存在";
    
    /**
     * 民法典相关常量
     */
    public static final int CIVIL_CODE_TOTAL_ARTICLES = 1260;
    public static final String CIVIL_CODE_EFFECTIVE_DATE = "2021-01-01";
    
    /**
     * 法律概念常量 - 体现法律的哲学美感
     */
    public static final String JUSTICE_SYMBOL = "⚖️";
    public static final String RIGHTS_SYMBOL = "🛡️";
    public static final String OBLIGATIONS_SYMBOL = "🤝";
    public static final String HARMONY_SYMBOL = "☯️";
    
    /**
     * 用户角色常量
     */
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_TEACHER = "TEACHER";
    public static final String ROLE_STUDENT = "STUDENT";
    public static final String ROLE_CITIZEN = "CITIZEN";
    
    /**
     * 缓存相关常量
     */
    public static final String CACHE_USER_PREFIX = "user:";
    public static final String CACHE_SCENARIO_PREFIX = "scenario:";
    public static final String CACHE_CASE_PREFIX = "case:";
    public static final String CACHE_ARTICLE_PREFIX = "article:";
    
    /**
     * 时间相关常量
     */
    public static final int DEFAULT_CACHE_EXPIRE_SECONDS = 3600; // 1小时
    public static final int SESSION_TIMEOUT_SECONDS = 7200; // 2小时
    public static final int TOKEN_EXPIRE_SECONDS = 86400; // 24小时
    
    /**
     * 分页相关常量
     */
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;
    public static final int DEFAULT_PAGE_NUM = 1;
    
    /**
     * 文件上传相关常量
     */
    public static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB
    public static final String[] ALLOWED_IMAGE_TYPES = {"jpg", "jpeg", "png", "gif"};
    public static final String[] ALLOWED_VIDEO_TYPES = {"mp4", "avi", "mov"};
    public static final String[] ALLOWED_DOCUMENT_TYPES = {"pdf", "doc", "docx"};
    
    /**
     * 正则表达式常量
     */
    public static final String PHONE_REGEX = "^1[3-9]\\d{9}$";
    public static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    public static final String PASSWORD_REGEX = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[a-zA-Z\\d@$!%*?&]{8,}$";
    
    /**
     * 法律美学相关常量 - 体现设计哲学
     */
    public static final String JUSTICE_COLOR = "#1e3a8a"; // 正义蓝
    public static final String WARMTH_COLOR = "#f59e0b";  // 温情金
    public static final String HARMONY_COLOR = "#059669"; // 和谐绿
    public static final String SOLEMNITY_COLOR = "#374151"; // 庄严灰
    
    /**
     * 私有构造函数，防止实例化
     */
    private CommonConstants() {
        throw new UnsupportedOperationException("常量类不允许实例化");
    }
}