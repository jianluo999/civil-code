package com.civilcode.common.exception;

import com.civilcode.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;
import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * 如法官般公正地处理每一个异常，给出合理的判决
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    /**
     * 处理业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<Void>> handleBusinessException(BusinessException e, HttpServletRequest request) {
        log.warn("业务异常: {} - {}", e.getErrorCode(), e.getErrorMessage());
        
        Result<Void> result = Result.<Void>error(e.getErrorMessage())
                .traceId(getTraceId(request));
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
    }
    
    /**
     * 处理参数校验异常
     */
    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public ResponseEntity<Result<Void>> handleValidationException(Exception e, HttpServletRequest request) {
        String errorMessage;
        
        if (e instanceof MethodArgumentNotValidException) {
            MethodArgumentNotValidException ex = (MethodArgumentNotValidException) e;
            errorMessage = ex.getBindingResult().getFieldErrors().stream()
                    .map(FieldError::getDefaultMessage)
                    .collect(Collectors.joining(", "));
        } else {
            BindException ex = (BindException) e;
            errorMessage = ex.getBindingResult().getFieldErrors().stream()
                    .map(FieldError::getDefaultMessage)
                    .collect(Collectors.joining(", "));
        }
        
        log.warn("参数校验异常: {}", errorMessage);
        
        Result<Void> result = Result.<Void>badRequest("参数校验失败: " + errorMessage)
                .traceId(getTraceId(request));
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
    }
    
    /**
     * 处理权限异常
     */
    @ExceptionHandler(BusinessException.PermissionException.class)
    public ResponseEntity<Result<Void>> handlePermissionException(BusinessException.PermissionException e, HttpServletRequest request) {
        log.warn("权限异常: {}", e.getErrorMessage());
        
        Result<Void> result = Result.<Void>forbidden()
                .traceId(getTraceId(request));
        
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(result);
    }
    
    /**
     * 处理系统异常
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleGenericException(Exception e, HttpServletRequest request) {
        log.error("系统异常", e);
        
        Result<Void> result = Result.<Void>error("系统内部错误，请稍后重试")
                .traceId(getTraceId(request));
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
    }
    
    /**
     * 处理运行时异常
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Result<Void>> handleRuntimeException(RuntimeException e, HttpServletRequest request) {
        log.error("运行时异常", e);
        
        Result<Void> result = Result.<Void>error("系统运行异常")
                .traceId(getTraceId(request));
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
    }
    
    /**
     * 获取请求追踪ID
     */
    private String getTraceId(HttpServletRequest request) {
        String traceId = request.getHeader("X-Trace-Id");
        return traceId != null ? traceId : generateTraceId();
    }
    
    /**
     * 生成追踪ID
     */
    private String generateTraceId() {
        return System.currentTimeMillis() + "-" + Thread.currentThread().getId();
    }
}