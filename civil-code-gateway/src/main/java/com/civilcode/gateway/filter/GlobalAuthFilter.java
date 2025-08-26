package com.civilcode.gateway.filter;

import com.civilcode.gateway.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/**
 * 全局认证过滤器
 * 如法院门卫般严格检查每一个进入的请求
 * 确保只有合法的请求才能进入法律的殿堂
 */
@Slf4j
@Component
public class GlobalAuthFilter implements GlobalFilter, Ordered {
    
    @Autowired
    private JwtUtil jwtUtil;
    
    /**
     * 白名单路径 - 无需认证的公开接口
     * 如法律条文中的公共权利，人人可享
     */
    private static final List<String> WHITE_LIST = Arrays.asList(
        "/api/user/register",
        "/api/user/login",
        "/api/user/captcha",
        "/api/user/forgot-password",
        "/api/scenario/public",
        "/api/case/public",
        "/api/legal/articles/public",
        "/actuator",
        "/doc.html",
        "/swagger-ui",
        "/v3/api-docs",
        "/favicon.ico"
    );
    
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().value();
        
        log.debug("请求路径: {}, 方法: {}", path, request.getMethod());
        
        // 检查是否在白名单中
        if (isWhiteList(path)) {
            log.debug("白名单路径，直接放行: {}", path);
            return chain.filter(exchange);
        }
        
        // 获取Authorization头
        String authHeader = request.getHeaders().getFirst("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("缺少认证头或格式错误: {}", authHeader);
            return unauthorizedResponse(exchange, "缺少认证信息");
        }
        
        // 提取JWT令牌
        String token = authHeader.substring(7);
        
        try {
            // 验证JWT令牌
            if (!jwtUtil.validateToken(token)) {
                log.warn("JWT令牌验证失败: {}", token);
                return unauthorizedResponse(exchange, "认证信息无效");
            }
            
            // 提取用户信息
            String userId = jwtUtil.getUserIdFromToken(token);
            String username = jwtUtil.getUsernameFromToken(token);
            List<String> roles = jwtUtil.getRolesFromToken(token);
            
            // 将用户信息添加到请求头中，传递给下游服务
            ServerHttpRequest mutatedRequest = request.mutate()
                .header("X-User-Id", userId)
                .header("X-Username", username)
                .header("X-User-Roles", String.join(",", roles))
                .build();
            
            ServerWebExchange mutatedExchange = exchange.mutate()
                .request(mutatedRequest)
                .build();
            
            log.debug("认证成功，用户: {}, 角色: {}", username, roles);
            return chain.filter(mutatedExchange);
            
        } catch (Exception e) {
            log.error("JWT令牌处理异常", e);
            return unauthorizedResponse(exchange, "认证处理异常");
        }
    }
    
    /**
     * 检查路径是否在白名单中
     * 如法律条文的适用范围判断
     */
    private boolean isWhiteList(String path) {
        return WHITE_LIST.stream().anyMatch(pattern -> {
            if (pattern.endsWith("/**")) {
                return path.startsWith(pattern.substring(0, pattern.length() - 3));
            } else if (pattern.endsWith("/*")) {
                String prefix = pattern.substring(0, pattern.length() - 2);
                return path.startsWith(prefix) && path.indexOf('/', prefix.length()) == -1;
            } else {
                return path.equals(pattern) || path.startsWith(pattern + "/");
            }
        });
    }
    
    /**
     * 返回未授权响应
     * 如法官的驳回判决般明确而庄严
     */
    private Mono<Void> unauthorizedResponse(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().add("Content-Type", MediaType.APPLICATION_JSON_VALUE);
        
        String body = String.format("""
            {
                "code": 401,
                "message": "%s",
                "data": null,
                "timestamp": "%s",
                "traceId": "%s"
            }
            """, message, 
            java.time.LocalDateTime.now().toString(),
            exchange.getRequest().getId());
        
        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }
    
    @Override
    public int getOrder() {
        return -100; // 高优先级，在其他过滤器之前执行
    }
}