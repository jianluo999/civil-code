package com.civilcode.common.exception;

import lombok.Getter;

/**
 * 业务异常类
 * 如法律条文般明确定义异常的边界和责任
 */
@Getter
public class BusinessException extends RuntimeException {
    
    /**
     * 错误码
     */
    private final String errorCode;
    
    /**
     * 错误消息
     */
    private final String errorMessage;
    
    /**
     * 构造函数
     */
    public BusinessException(String errorCode, String errorMessage) {
        super(errorMessage);
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }
    
    /**
     * 构造函数（带原因）
     */
    public BusinessException(String errorCode, String errorMessage, Throwable cause) {
        super(errorMessage, cause);
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }
    
    /**
     * 用户相关异常
     */
    public static class UserException extends BusinessException {
        public UserException(String message) {
            super("USER_ERROR", message);
        }
    }
    
    /**
     * 场景相关异常
     */
    public static class ScenarioException extends BusinessException {
        public ScenarioException(String message) {
            super("SCENARIO_ERROR", message);
        }
    }
    
    /**
     * 案例相关异常
     */
    public static class CaseException extends BusinessException {
        public CaseException(String message) {
            super("CASE_ERROR", message);
        }
    }
    
    /**
     * 法条相关异常
     */
    public static class LegalArticleException extends BusinessException {
        public LegalArticleException(String message) {
            super("LEGAL_ARTICLE_ERROR", message);
        }
    }
    
    /**
     * 权限相关异常
     */
    public static class PermissionException extends BusinessException {
        public PermissionException(String message) {
            super("PERMISSION_ERROR", message);
        }
    }
    
    /**
     * 数据验证异常
     */
    public static class ValidationException extends BusinessException {
        public ValidationException(String message) {
            super("VALIDATION_ERROR", message);
        }
    }
    
    /**
     * 系统异常
     */
    public static class SystemException extends BusinessException {
        public SystemException(String message) {
            super("SYSTEM_ERROR", message);
        }
        
        public SystemException(String message, Throwable cause) {
            super("SYSTEM_ERROR", message, cause);
        }
    }
}