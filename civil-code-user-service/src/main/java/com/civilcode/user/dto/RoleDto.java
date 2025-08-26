package com.civilcode.user.dto;

import com.civilcode.user.entity.Role;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 角色信息DTO
 * 如法律身份般明确的角色定义
 */
@Data
public class RoleDto {
    
    /**
     * 角色ID
     */
    private Long id;
    
    /**
     * 角色编码
     */
    private String code;
    
    /**
     * 角色名称
     */
    private String name;
    
    /**
     * 角色描述
     */
    private String description;
    
    /**
     * 角色类型
     */
    private Role.RoleType roleType;
    
    /**
     * 角色状态
     */
    private Role.RoleStatus status;
    
    /**
     * 排序值
     */
    private Integer sortOrder;
    
    /**
     * 是否系统内置角色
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
     * 角色权限列表
     */
    private List<PermissionDto> permissions;
    
    /**
     * 拥有此角色的用户数量
     */
    private Long userCount;
}
