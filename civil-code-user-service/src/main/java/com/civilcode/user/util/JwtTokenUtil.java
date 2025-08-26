package com.civilcode.user.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * JWT令牌工具类
 * 如法律文书的印章，确保身份的真实性和权威性
 */
@Slf4j
@Component
public class JwtTokenUtil {
    
    /**
     * JWT密钥 - 如国家印章般神圣不可侵犯
     */
    @Value("${jwt.secret:civilcode-legal-game-secret-key-for-jwt-token-generation}")
    private String secret;
    
    /**
     * 访问令牌有效期（毫秒）- 如身份证的有效期
     */
    @Value("${jwt.access-token-expiration:3600000}") // 1小时
    private Long accessTokenExpiration;
    
    /**
     * 刷新令牌有效期（毫秒）- 如护照的有效期
     */
    @Value("${jwt.refresh-token-expiration:604800000}") // 7天
    private Long refreshTokenExpiration;
    
    /**
     * 令牌发行者 - 如法院的名称
     */
    @Value("${jwt.issuer:civil-code-game}")
    private String issuer;
    
    /**
     * 生成访问令牌
     * 如颁发通行证，允许进入法律学习的殿堂
     */
    public String generateToken(String userId, String username, List<String> roles, List<String> permissions) {
        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + accessTokenExpiration);
        
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("roles", roles);
        claims.put("permissions", permissions);
        
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes());
        
        return Jwts.builder()
            .setClaims(claims)
            .setIssuer(issuer)
            .setIssuedAt(now)
            .setExpiration(expirationDate)
            .signWith(key)
            .compact();
    }
    
    /**
     * 生成访问令牌
     * 如验证证件的真实性
     */
    public String generateAccessToken(String userId, String username, List<String> roles, List<String> permissions) {
        return generateToken(userId, username, roles, permissions, accessTokenExpiration, "access");
    }
    
    /**
     * 生成刷新令牌
     * 如颁发长期签证，允许延续访问权限
     */
    public String generateRefreshToken(String userId, String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("type", "refresh");
        claims.put("username", username);
        
        return Jwts.builder()
            .setClaims(claims)
            .setSubject(userId)
            .setIssuer(issuer)
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + refreshTokenExpiration))
            .signWith(getSigningKey(), SignatureAlgorithm.HS512)
            .compact();
    }
    
    /**
     * 生成令牌的详细方法
     */
    private String generateToken(String userId, String username, List<String> roles, 
                                List<String> permissions, Long expiration, String type) {
        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + expiration);
        
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("roles", roles);
        claims.put("permissions", permissions);
        claims.put("type", type);
        
        return Jwts.builder()
            .setClaims(claims)
            .setIssuer(issuer)
            .setIssuedAt(now)
            .setExpiration(expirationDate)
            .signWith(getSigningKey(), SignatureAlgorithm.HS512)
            .compact();
    }
    
    /**
     * 从令牌中提取用户ID
     * 如从身份证中读取身份号码
     */
    public String getUserIdFromToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            return claims.get("userId", String.class);
        } catch (Exception e) {
            log.warn("无法从令牌中提取用户ID: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * 从令牌中提取用户名
     * 如从证件中读取姓名
     */
    public String getUsernameFromToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            return claims.get("username", String.class);
        } catch (Exception e) {
            log.warn("无法从令牌中提取用户名: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * 从令牌中提取角色列表
     * 如从证件中读取权限等级
     */
    @SuppressWarnings("unchecked")
    public List<String> getRolesFromToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            return claims.get("roles", List.class);
        } catch (Exception e) {
            log.warn("无法从令牌中提取角色: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * 从令牌中提取权限列表
     * 如从证件中读取具体权限
     */
    @SuppressWarnings("unchecked")
    public List<String> getPermissionsFromToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            return claims.get("permissions", List.class);
        } catch (Exception e) {
            log.warn("无法从令牌中提取权限: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * 从刷新令牌中提取用户ID
     * 如从长期签证中读取身份信息
     */
    public String getUserIdFromRefreshToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            if ("refresh".equals(claims.get("type"))) {
                return claims.getSubject();
            }
            return null;
        } catch (Exception e) {
            log.warn("无法从刷新令牌中提取用户ID: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * 获取令牌的过期时间
     * 如查看证件的有效期
     */
    public Date getExpirationDateFromToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            return claims.getExpiration();
        } catch (Exception e) {
            log.warn("无法从令牌中提取过期时间: {}", e.getMessage());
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
            if (expiration == null) {
                return true;
            }
            return expiration.before(new Date());
        } catch (Exception e) {
            log.warn("检查令牌过期状态时出错: {}", e.getMessage());
            return true;
        }
    }
    
    /**
     * 验证令牌的有效性
     * 如验证证件的真伪
     */
    public boolean validateToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            return !isTokenExpired(token) && claims != null;
        } catch (Exception e) {
            log.warn("令牌验证失败: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * 验证刷新令牌
     * 如验证长期签证的有效性
     */
    public boolean validateRefreshToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            return !isTokenExpired(token) && 
                   claims != null && 
                   "refresh".equals(claims.get("type"));
        } catch (Exception e) {
            log.warn("刷新令牌验证失败: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * 刷新访问令牌
     * 如续期短期证件
     */
    public String refreshToken(String refreshToken) {
        try {
            if (!validateRefreshToken(refreshToken)) {
                return null;
            }
            
            String userId = getUserIdFromRefreshToken(refreshToken);
            String username = getUsernameFromToken(refreshToken);
            List<String> roles = getRolesFromToken(refreshToken);
            List<String> permissions = getPermissionsFromToken(refreshToken);
            
            if (userId == null || username == null) {
                return null;
            }
            
            return generateAccessToken(userId, username, roles, permissions);
        } catch (Exception e) {
            log.error("刷新令牌时出错: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * 从令牌中提取声明信息
     * 如从证件中读取所有信息
     */
    private Claims getClaimsFromToken(String token) {
        try {
            return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
        } catch (ExpiredJwtException e) {
            log.warn("令牌已过期: {}", e.getMessage());
            throw e;
        } catch (UnsupportedJwtException e) {
            log.warn("不支持的JWT格式: {}", e.getMessage());
            throw e;
        } catch (MalformedJwtException e) {
            log.warn("JWT格式错误: {}", e.getMessage());
            throw e;
        } catch (SecurityException e) {
            log.warn("JWT签名验证失败: {}", e.getMessage());
            throw e;
        } catch (IllegalArgumentException e) {
            log.warn("JWT参数错误: {}", e.getMessage());
            throw e;
        }
    }
    
    /**
     * 获取签名密钥
     * 如获取国家印章
     */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }
    
    /**
     * 获取令牌类型
     * 如识别证件类型
     */
    public String getTokenType(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            return claims.get("type", String.class);
        } catch (Exception e) {
            log.warn("无法从令牌中提取类型: {}", e.getMessage());
            return null;
        }
    }
}
