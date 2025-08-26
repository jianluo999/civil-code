package com.civilcode.user.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * 角色实体类
 * 如法律中的身份地位，定义了用户在系统中的权利和义务
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "roles", indexes = {
    @Index(name = "idx_role_code", columnList = "code"),
    @Index(name = "idx_role_name", columnList = "name")
})
public class Role {
    
    /**
     * 角色ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 角色编码 - 如法律条文编号般唯一
     */
    @NotBlank(message = "角色编码不能为空")
    @Size(max = 50, message = "角色编码长度不能超过50个字符")
    @Column(unique = true, nullable = false, length = 50)
    private String code;
    
    /**
     * 角色名称 - 如法律概念般清晰明确
     */
    @NotBlank(message = "角色名称不能为空")
    @Size(max = 100, message = "角色名称长度不能超过100个字符")
    @Column(nullable = false, length = 100)
    private String name;
    
    /**
     * 角色描述 - 详细说明角色的职责和权限
     */
    @Size(max = 500, message = "角色描述长度不能超过500个字符")
    @Column(length = 500)
    private String description;
    
    /**
     * 角色类型 - 区分不同类别的角色
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "role_type", nullable = false, length = 20)
    private RoleType roleType;
    
    /**
     * 角色状态
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RoleStatus status = RoleStatus.ACTIVE;
    
    /**
     * 排序值 - 用于角色的显示顺序
     */
    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;
    
    /**
     * 是否系统内置角色
     */
    @Column(name = "is_system", nullable = false)
    private Boolean isSystem = false;
    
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
     * 角色权限 - 多对多关系
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "role_permissions",
        joinColumns = @JoinColumn(name = "role_id"),
        inverseJoinColumns = @JoinColumn(name = "permission_id")
    )
    private Set<Permission> permissions;
    
    /**
     * 拥有此角色的用户 - 多对多关系
     */
    @ManyToMany(mappedBy = "roles", fetch = FetchType.LAZY)
    private Set<User> users;
    
    /**
     * 角色类型枚举
     */
    public enum RoleType {
        SYSTEM("系统角色"),
        BUSINESS("业务角色"),
        CUSTOM("自定义角色");
        
        private final String description;
        
        RoleType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 角色状态枚举
     */
    public enum RoleStatus {
        ACTIVE("启用"),
        INACTIVE("禁用"),
        DELETED("已删除");
        
        private final String description;
        
        RoleStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 检查角色是否激活
     */
    public boolean isActive() {
        return RoleStatus.ACTIVE.equals(status);
    }
    
    /**
     * 检查是否为系统角色
     */
    public boolean isSystemRole() {
        return Boolean.TRUE.equals(isSystem);
    }
}
