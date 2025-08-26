package com.civilcode.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * 全局日志过滤器
 * 如法庭书记员般详细记录每一个请求的轨迹
 * 为系统的运行留下完整的法律档案
 */
@Slf4j
@Component
public class GlobalLogFilter implements GlobalFilter, Ordered {
    
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String requestId = request.getId();
        String method = request.getMethod().name();
        String path = request.getPath().value();
        String query = request.getURI().getQuery();
        String clientIp = getClientIp(exchange);
        String userAgent = request.getHeaders().getFirst("User-Agent");
        
        long startTime = System.currentTimeMillis();
        
        // 记录请求开始
        log.info("🚀 请求开始 - ID: {}, 方法: {}, 路径: {}, 查询: {}, 客户端IP: {}, User-Agent: {}", 
                requestId, method, path, query, clientIp, userAgent);
        
        return chain.filter(exchange).then(
            Mono.fromRunnable(() -> {
                ServerHttpResponse response = exchange.getResponse();
                long endTime = System.currentTimeMillis();
                long duration = endTime - startTime;
                
                // 记录请求结束
                log.info("✅ 请求完成 - ID: {}, 状态码: {}, 耗时: {}ms, 路径: {}", 
                        requestId, response.getStatusCode(), duration, path);
                
                // 记录慢请求
                if (duration > 1000) {
                    log.warn("🐌 慢请求警告 - ID: {}, 耗时: {}ms, 路径: {}", requestId, duration, path);
                }
                
                // 记录错误请求
                if (response.getStatusCode() != null && response.getStatusCode().isError()) {
                    log.error("❌ 错误请求 - ID: {}, 状态码: {}, 路径: {}", 
                            requestId, response.getStatusCode(), path);
                }
            })
        );
    }
    
    /**
     * 获取客户端真实IP
     * 如侦探追踪线索般精确定位
     */
    private String getClientIp(ServerWebExchange exchange) {
        ServerHttpRequest request = exchange.getRequest();
        
        String xForwardedFor = request.getHeaders().getFirst("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeaders().getFirst("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty() && !"unknown".equalsIgnoreCase(xRealIp)) {
            return xRealIp;
        }
        
        return request.getRemoteAddress() != null ? 
            request.getRemoteAddress().getAddress().getHostAddress() : "unknown";
    }
    
    @Override
    public int getOrder() {
        return -99; // 在认证过滤器之后，但优先级仍然很高
    }
}