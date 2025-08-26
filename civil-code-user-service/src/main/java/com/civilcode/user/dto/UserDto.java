package com.civilcode.user.dto;

import com.civilcode.user.entity.User;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户信息DTO
 * 如身份档案般完整的用户信息展现
 */
@Data
public class UserDto {
    
    /**
     * 用户ID
     */
    private Long id;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 真实姓名
     */
    private String realName;
    
    /**
     * 昵称
     */
    private String nickname;
    
    /**
     * 头像URL
     */
    private String avatarUrl;
    
    /**
     * 性别
     */
    private User.Gender gender;
    
    /**
     * 年龄
     */
    private Integer age;
    
    /**
     * 职业
     */
    private String occupation;
    
    /**
     * 教育程度
     */
    private User.EducationLevel educationLevel;
    
    /**
     * 账户状态
     */
    private User.AccountStatus status;
    
    /**
     * 邮箱验证状态
     */
    private Boolean emailVerified;
    
    /**
     * 手机验证状态
     */
    private Boolean phoneVerified;
    
    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;
    
    /**
     * 最后登录IP
     */
    private String lastLoginIp;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    
    /**
     * 用户角色列表
     */
    private List<RoleDto> roles;
    
    /**
     * 用户权限列表
     */
    private List<String> permissions;
    
    /**
     * 用户配置信息
     */
    private UserProfileDto profile;
    
    /**
     * 是否被锁定
     */
    private boolean isLocked;
    
    /**
     * 是否激活
     */
    private boolean isActive;

    /**
     * 登录失败次数
     */
    private Integer loginFailureCount;
    
    /**
     * 账户锁定截止时间
     */
    private LocalDateTime lockedUntil;
}
