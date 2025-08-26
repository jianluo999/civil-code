package com.civilcode.user.dto;

import com.civilcode.user.entity.Permission;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 权限信息DTO
 * 如权利条款般精确的权限定义
 */
@Data
public class PermissionDto {
    
    /**
     * 权限ID
     */
    private Long id;
    
    /**
     * 权限编码
     */
    private String code;
    
    /**
     * 权限名称
     */
    private String name;
    
    /**
     * 权限描述
     */
    private String description;
    
    /**
     * 资源标识
     */
    private String resource;
    
    /**
     * 操作类型
     */
    private String action;
    
    /**
     * 权限类型
     */
    private Permission.PermissionType permissionType;
    
    /**
     * 权限状态
     */
    private Permission.PermissionStatus status;
    
    /**
     * 父权限ID
     */
    private Long parentId;
    
    /**
     * 权限级别
     */
    private Integer permissionLevel;
    
    /**
     * 排序值
     */
    private Integer sortOrder;
    
    /**
     * 是否系统内置权限
     */
    private Boolean isSystem;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    
    /**
     * 完整权限标识
     */
    private String fullPermission;
}
