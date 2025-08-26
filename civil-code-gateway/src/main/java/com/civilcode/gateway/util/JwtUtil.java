package com.civilcode.gateway.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * JWT工具类
 * 如法律文书的印鉴般确保令牌的真实性和有效性
 */
@Slf4j
@Component
public class JwtUtil {
    
    @Value("${jwt.secret}")
    private String secret;
    
    @Value("${jwt.expiration}")
    private Long expiration;
    
    /**
     * 获取签名密钥
     * 如法官的印章般神圣不可伪造
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }
    
    /**
     * 验证JWT令牌
     * 如法官审查证据般严格验证
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token);
            return true;
        } catch (ExpiredJwtException e) {
            log.warn("JWT令牌已过期: {}", e.getMessage());
            return false;
        } catch (UnsupportedJwtException e) {
            log.warn("不支持的JWT令牌: {}", e.getMessage());
            return false;
        } catch (MalformedJwtException e) {
            log.warn("JWT令牌格式错误: {}", e.getMessage());
            return false;
        } catch (SecurityException e) {
            log.warn("JWT令牌签名验证失败: {}", e.getMessage());
            return false;
        } catch (IllegalArgumentException e) {
            log.warn("JWT令牌参数错误: {}", e.getMessage());
            return false;
        } catch (Exception e) {
            log.error("JWT令牌验证异常", e);
            return false;
        }
    }
    
    /**
     * 从令牌中获取用户ID
     * 如从身份证中读取身份信息
     */
    public String getUserIdFromToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            return claims.get("userId", String.class);
        } catch (Exception e) {
            log.error("从JWT令牌获取用户ID失败", e);
            return null;
        }
    }
    
    /**
     * 从令牌中获取用户名
     * 如从证件中读取姓名信息
     */
    public String getUsernameFromToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            return claims.getSubject();
        } catch (Exception e) {
            log.error("从JWT令牌获取用户名失败", e);
            return null;
        }
    }
    
    /**
     * 从令牌中获取角色列表
     * 如从证件中读取职务信息
     */
    public List<String> getRolesFromToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            String rolesStr = claims.get("roles", String.class);
            if (rolesStr != null && !rolesStr.isEmpty()) {
                return Arrays.asList(rolesStr.split(","));
            }
            return Arrays.asList();
        } catch (Exception e) {
            log.error("从JWT令牌获取角色失败", e);
            return Arrays.asList();
        }
    }
    
    /**
     * 从令牌中获取权限列表
     * 如从证件中读取权限信息
     */
    public List<String> getPermissionsFromToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            String permissionsStr = claims.get("permissions", String.class);
            if (permissionsStr != null && !permissionsStr.isEmpty()) {
                return Arrays.asList(permissionsStr.split(","));
            }
            return Arrays.asList();
        } catch (Exception e) {
            log.error("从JWT令牌获取权限失败", e);
            return Arrays.asList();
        }
    }
    
    /**
     * 从令牌中获取过期时间
     * 如从证件中读取有效期
     */
    public Date getExpirationDateFromToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            return claims.getExpiration();
        } catch (Exception e) {
            log.error("从JWT令牌获取过期时间失败", e);
            return null;
        }
    }
    
    /**
     * 检查令牌是否过期
     * 如检查证件是否在有效期内
     */
    public boolean isTokenExpired(String token) {
        try {
            Date expiration = getExpirationDateFromToken(token);
            return expiration != null && expiration.before(new Date());
        } catch (Exception e) {
            log.error("检查JWT令牌过期状态失败", e);
            return true;
        }
    }
    
    /**
     * 从令牌中获取声明
     * 如从法律文书中提取关键信息
     */
    private Claims getClaimsFromToken(String token) {
        return Jwts.parserBuilder()
            .setSigningKey(getSigningKey())
            .build()
            .parseClaimsJws(token)
            .getBody();
    }
    
    /**
     * 生成JWT令牌（用于测试）
     * 如法官签发证件般严谨
     */
    public String generateToken(String userId, String username, List<String> roles, List<String> permissions) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration * 1000);
        
        return Jwts.builder()
            .setSubject(username)
            .claim("userId", userId)
            .claim("roles", String.join(",", roles))
            .claim("permissions", String.join(",", permissions))
            .setIssuedAt(now)
            .setExpiration(expiryDate)
            .signWith(getSigningKey(), SignatureAlgorithm.HS512)
            .compact();
    }
}