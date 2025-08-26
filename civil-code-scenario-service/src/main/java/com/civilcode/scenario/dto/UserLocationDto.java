package com.civilcode.scenario.dto;

import com.civilcode.scenario.entity.UserLocation;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 用户位置DTO
 * 如法律主体的位置证明，记录用户在虚拟法律世界中的坐标
 */
@Data
public class UserLocationDto {
    
    /**
     * 位置记录ID
     */
    private String id;
    
    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private String userId;
    
    /**
     * 所在城市ID
     */
    private String cityId;
    
    /**
     * 所在区域ID
     */
    private String districtId;
    
    /**
     * 所在建筑ID
     */
    private String buildingId;
    
    /**
     * 精确坐标
     */
    private Map<String, Object> coordinates;
    
    /**
     * 用户状态
     */
    private UserLocation.UserStatus userStatus;
    
    /**
     * 当前活动
     */
    private UserLocation.UserActivity currentActivity;
    
    /**
     * 移动状态
     */
    private UserLocation.MovementStatus movementStatus;
    
    /**
     * 朝向角度
     */
    private Double facingDirection;
    
    /**
     * 移动速度
     */
    private Double movementSpeed;
    
    /**
     * 是否在线
     */
    private Boolean isOnline;
    
    /**
     * 最后活动时间
     */
    private LocalDateTime lastActivityTime;
    
    /**
     * 会话ID
     */
    private String sessionId;
    
    /**
     * 位置历史
     */
    private Map<String, Object> locationHistory;
    
    /**
     * 用户偏好
     */
    private Map<String, Object> userPreferences;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    
    // 扩展字段，用于前端显示
    
    /**
     * 城市名称
     */
    private String cityName;
    
    /**
     * 区域名称
     */
    private String districtName;
    
    /**
     * 建筑名称
     */
    private String buildingName;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 用户昵称
     */
    private String nickname;
    
    /**
     * 用户头像
     */
    private String avatarUrl;
}