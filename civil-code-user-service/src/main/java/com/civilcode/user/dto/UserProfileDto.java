package com.civilcode.user.dto;

import com.civilcode.user.entity.UserProfile;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 用户配置信息DTO
 * 如个人档案般详细的用户偏好和状态
 */
@Data
public class UserProfileDto {
    
    /**
     * 配置ID
     */
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 生活状态
     */
    private UserProfile.LifeStatus lifeStatus;
    
    /**
     * 婚姻状况
     */
    private UserProfile.MaritalStatus maritalStatus;
    
    /**
     * 是否有子女
     */
    private Boolean hasChildren;
    
    /**
     * 子女数量
     */
    private Integer childrenCount;
    
    /**
     * 是否有房产
     */
    private Boolean hasProperty;
    
    /**
     * 是否有车辆
     */
    private Boolean hasVehicle;
    
    /**
     * 工作性质
     */
    private UserProfile.WorkNature workNature;
    
    /**
     * 收入水平
     */
    private UserProfile.IncomeLevel incomeLevel;
    
    /**
     * 居住类型
     */
    private UserProfile.ResidenceType residenceType;
    
    /**
     * 法律知识水平
     */
    private UserProfile.LegalKnowledgeLevel legalKnowledgeLevel;
    
    /**
     * 学习偏好
     */
    private Map<String, Object> learningPreferences;
    
    /**
     * 兴趣标签
     */
    private Map<String, Object> interestTags;
    
    /**
     * 个人简介
     */
    private String bio;
    
    /**
     * 签名
     */
    private String signature;
    
    /**
     * 隐私设置
     */
    private Map<String, Object> privacySettings;
    
    /**
     * 通知设置
     */
    private Map<String, Object> notificationSettings;
    
    /**
     * 主题偏好
     */
    private UserProfile.ThemePreference themePreference;
    
    /**
     * 语言偏好
     */
    private String languagePreference;
    
    /**
     * 时区
     */
    private String timezone;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
