package com.civilcode.user.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT认证入口点
 * 如法院的门卫，当身份验证失败时给出明确的指引
 */
@Slf4j
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Override
    public void commence(HttpServletRequest request, 
                        HttpServletResponse response, 
                        AuthenticationException authException) throws IOException, ServletException {
        
        log.warn("未授权访问 {} {}, 异常: {}", 
            request.getMethod(), request.getRequestURI(), authException.getMessage());
        
        // 设置响应状态码和内容类型
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        
        // 构建错误响应
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("code", 401);
        errorResponse.put("message", "身份验证失败，请先登录");
        errorResponse.put("data", null);
        errorResponse.put("timestamp", System.currentTimeMillis());
        errorResponse.put("path", request.getRequestURI());
        
        // 根据具体异常类型提供更详细的错误信息
        String detailMessage = getDetailMessage(authException, request);
        if (detailMessage != null) {
            errorResponse.put("detail", detailMessage);
        }
        
        // 写入响应
        response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
    }
    
    /**
     * 根据异常类型获取详细错误信息
     * 如根据违法类型给出具体的法律条文指引
     */
    private String getDetailMessage(AuthenticationException authException, HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return "请在请求头中提供有效的访问令牌";
        }
        
        if (authException.getMessage().contains("expired")) {
            return "访问令牌已过期，请重新登录或刷新令牌";
        }
        
        if (authException.getMessage().contains("invalid")) {
            return "访问令牌无效，请重新登录";
        }
        
        if (authException.getMessage().contains("malformed")) {
            return "访问令牌格式错误，请检查令牌格式";
        }
        
        return "身份验证失败，请检查访问令牌";
    }
}
