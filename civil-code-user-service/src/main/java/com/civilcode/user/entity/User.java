package com.civilcode.user.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * 用户实体类
 * 如民法典中的自然人，具有完整的民事行为能力
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "users", indexes = {
    @Index(name = "idx_username", columnList = "username"),
    @Index(name = "idx_email", columnList = "email"),
    @Index(name = "idx_phone", columnList = "phone")
})
public class User {
    
    /**
     * 用户ID - 如身份证号般唯一标识
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 用户名 - 如姓名般重要的标识
     */
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 20, message = "用户名长度必须在3-20个字符之间")
    @Pattern(regexp = "^[a-zA-Z0-9_\\u4e00-\\u9fa5]+$", message = "用户名只能包含字母、数字、下划线和中文")
    @Column(unique = true, nullable = false, length = 20)
    private String username;
    
    /**
     * 密码 - 如隐私般需要保护
     */
    @JsonIgnore
    @NotBlank(message = "密码不能为空")
    @Size(min = 8, max = 100, message = "密码长度必须在8-100个字符之间")
    @Column(nullable = false, length = 100)
    private String password;
    
    /**
     * 邮箱 - 现代通信的重要方式
     */
    @Email(message = "邮箱格式不正确")
    @Column(unique = true, length = 50)
    private String email;
    
    /**
     * 手机号 - 联系的纽带
     */
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    @Column(unique = true, length = 11)
    private String phone;
    
    /**
     * 真实姓名 - 法律主体的真实身份
     */
    @Size(max = 20, message = "真实姓名长度不能超过20个字符")
    @Column(name = "real_name", length = 20)
    private String realName;
    
    /**
     * 昵称 - 个性化的展示
     */
    @Size(max = 30, message = "昵称长度不能超过30个字符")
    @Column(length = 30)
    private String nickname;
    
    /**
     * 头像URL - 形象的展示
     */
    @Column(name = "avatar_url", length = 200)
    private String avatarUrl;
    
    /**
     * 性别 - 自然人的基本属性
     */
    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private Gender gender;
    
    /**
     * 年龄 - 影响民事行为能力的重要因素
     */
    @Column
    private Integer age;
    
    /**
     * 职业 - 社会角色的体现
     */
    @Column(length = 50)
    private String occupation;
    
    /**
     * 教育程度 - 知识背景
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "education_level", length = 20)
    private EducationLevel educationLevel;
    
    /**
     * 账户状态 - 如民事行为能力的状态
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccountStatus status = AccountStatus.ACTIVE;
    
    /**
     * 邮箱验证状态
     */
    @Column(name = "email_verified", nullable = false)
    private Boolean emailVerified = false;
    
    /**
     * 手机验证状态
     */
    @Column(name = "phone_verified", nullable = false)
    private Boolean phoneVerified = false;
    
    /**
     * 最后登录时间
     */
    @Column(name = "last_login_time")
    private LocalDateTime lastLoginTime;
    
    /**
     * 最后登录IP
     */
    @Column(name = "last_login_ip", length = 45)
    private String lastLoginIp;
    
    /**
     * 登录失败次数
     */
    @Column(name = "login_failure_count", nullable = false)
    private Integer loginFailureCount = 0;
    
    /**
     * 账户锁定时间
     */
    @Column(name = "locked_until")
    private LocalDateTime lockedUntil;
    
    /**
     * 创建时间
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    /**
     * 用户角色 - 多对多关系
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "user_roles",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles;
    
    /**
     * 用户配置 - 一对一关系
     */
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private UserProfile profile;
    
    /**
     * 性别枚举
     */
    public enum Gender {
        MALE("男"),
        FEMALE("女"),
        OTHER("其他");
        
        private final String description;
        
        Gender(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 教育程度枚举
     */
    public enum EducationLevel {
        PRIMARY("小学"),
        JUNIOR_HIGH("初中"),
        SENIOR_HIGH("高中"),
        COLLEGE("大专"),
        BACHELOR("本科"),
        MASTER("硕士"),
        DOCTOR("博士");
        
        private final String description;
        
        EducationLevel(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 账户状态枚举
     */
    public enum AccountStatus {
        ACTIVE("正常"),
        INACTIVE("未激活"),
        LOCKED("锁定"),
        SUSPENDED("暂停"),
        DELETED("已删除");
        
        private final String description;
        
        AccountStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 检查账户是否被锁定
     */
    public boolean isLocked() {
        return lockedUntil != null && lockedUntil.isAfter(LocalDateTime.now());
    }
    
    /**
     * 检查账户是否激活
     */
    public boolean isActive() {
        return AccountStatus.ACTIVE.equals(status) && !isLocked();
    }
    
    /**
     * 重置登录失败次数
     */
    public void resetLoginFailureCount() {
        this.loginFailureCount = 0;
        this.lockedUntil = null;
    }
    
    /**
     * 增加登录失败次数
     */
    public void incrementLoginFailureCount() {
        this.loginFailureCount++;
    }
    
    /**
     * 锁定账户
     */
    public void lockAccount(int minutes) {
        this.lockedUntil = LocalDateTime.now().plusMinutes(minutes);
    }
}
