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
 * 权限实体
 * 如民法典中的权利条款，明确定义了用户可以执行的操作
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "permissions", indexes = {
    @Index(name = "idx_permission_code", columnList = "code"),
    @Index(name = "idx_permission_resource", columnList = "resource")
})
public class Permission {
    
    /**
     * 权限ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 权限编码 - 如法条编号般精确标识
     */
    @NotBlank(message = "权限编码不能为空")
    @Size(max = 100, message = "权限编码长度不能超过100个字符")
    @Column(unique = true, nullable = false, length = 100)
    private String code;
    
    /**
     * 权限名称 - 如权利名称般清晰明确
     */
    @NotBlank(message = "权限名称不能为空")
    @Size(max = 100, message = "权限名称长度不能超过100个字符")
    @Column(nullable = false, length = 100)
    private String name;
    
    /**
     * 权限描述 - 详细说明权限的作用和范围
     */
    @Size(max = 500, message = "权限描述长度不能超过500个字符")
    @Column(length = 500)
    private String description;
    
    /**
     * 资源标识 - 权限所控制的资源
     */
    @NotBlank(message = "资源标识不能为空")
    @Size(max = 200, message = "资源标识长度不能超过200个字符")
    @Column(nullable = false, length = 200)
    private String resource;
    
    /**
     * 操作类型 - 对资源的具体操作
     */
    @NotBlank(message = "操作类型不能为空")
    @Size(max = 50, message = "操作类型长度不能超过50个字符")
    @Column(nullable = false, length = 50)
    private String action;
    
    /**
     * 权限类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "permission_type", nullable = false, length = 20)
    private PermissionType permissionType;
    
    /**
     * 权限状态
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PermissionStatus status = PermissionStatus.ACTIVE;
    
    /**
     * 父权限ID - 构建权限树结构
     */
    @Column(name = "parent_id")
    private Long parentId;
    
    /**
     * 权限级别 - 用于权限的层次管理
     */
    @Column(name = "permission_level", nullable = false)
    private Integer permissionLevel = 1;
    
    /**
     * 排序值
     */
    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;
    
    /**
     * 是否系统内置权限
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
     * 拥有此权限的角色 - 多对多关系
     */
    @ManyToMany(mappedBy = "permissions", fetch = FetchType.LAZY)
    private Set<Role> roles;
    
    /**
     * 权限类型枚举
     */
    public enum PermissionType {
        MENU("菜单权限"),
        BUTTON("按钮权限"),
        API("接口权限"),
        DATA("数据权限");
        
        private final String description;
        
        PermissionType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 权限状态枚举
     */
    public enum PermissionStatus {
        ACTIVE("启用"),
        INACTIVE("禁用"),
        DELETED("已删除");
        
        private final String description;
        
        PermissionStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 检查权限是否激活
     */
    public boolean isActive() {
        return PermissionStatus.ACTIVE.equals(status);
    }
    
    /**
     * 检查是否为系统权限
     */
    public boolean isSystemPermission() {
        return Boolean.TRUE.equals(isSystem);
    }
    
    /**
     * 获取完整的权限标识
     */
    public String getFullPermission() {
        return resource + ":" + action;
    }
}
