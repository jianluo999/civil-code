package com.civilcode.gateway.exception;

import com.civilcode.common.result.Result;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * WebFlux 全局异常处理器
 * 如网关守卫，优雅地处理每一个异常，确保系统稳定运行
 */
@Slf4j
@Component
@Order(-1)
@RequiredArgsConstructor
public class GlobalWebFluxExceptionHandler implements ErrorWebExceptionHandler {
    
    private final ObjectMapper objectMapper;
    
    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        ServerHttpResponse response = exchange.getResponse();
        
        if (response.isCommitted()) {
            return Mono.error(ex);
        }
        
        // 设置响应头
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        
        // 根据异常类型设置状态码和错误信息
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        String message = "系统内部错误";
        
        if (ex instanceof IllegalArgumentException) {
            status = HttpStatus.BAD_REQUEST;
            message = "请求参数错误";
        } else if (ex instanceof IllegalStateException) {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
            message = "系统状态异常";
        } else if (ex instanceof RuntimeException) {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
            message = "系统运行异常: " + ex.getMessage();
        }
        
        response.setStatusCode(status);
        
        // 创建错误响应
        Result<Void> result = Result.<Void>error(message)
                .traceId(generateTraceId());
        
        // 记录错误日志
        log.error("网关异常处理: {} - {}", ex.getClass().getSimpleName(), ex.getMessage(), ex);
        
        try {
            String body = objectMapper.writeValueAsString(result);
            DataBuffer buffer = response.bufferFactory().wrap(body.getBytes());
            return response.writeWith(Mono.just(buffer));
        } catch (JsonProcessingException e) {
            log.error("序列化错误响应失败", e);
            return response.setComplete();
        }
    }
    
    /**
     * 生成追踪ID
     */
    private String generateTraceId() {
        return System.currentTimeMillis() + "-" + Thread.currentThread().getId();
    }
}