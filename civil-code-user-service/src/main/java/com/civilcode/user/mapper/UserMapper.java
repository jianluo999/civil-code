package com.civilcode.user.mapper;

import com.civilcode.user.dto.UserDto;
import com.civilcode.user.dto.UserProfileDto;
import com.civilcode.user.dto.RoleDto;
import com.civilcode.user.dto.PermissionDto;
import com.civilcode.user.dto.UserUpdateDto;
import com.civilcode.user.entity.User;
import com.civilcode.user.entity.UserProfile;
import com.civilcode.user.entity.Role;
import com.civilcode.user.entity.Permission;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户映射器
 * 如法律条文的翻译官，在实体与DTO之间架起沟通的桥梁
 */
@Mapper(componentModel = "spring", 
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface UserMapper {
    
    /**
     * 实体转DTO
     * 如将法律条文翻译成通俗易懂的语言
     */
    @Mapping(source = "profile", target = "profile")
    UserDto toDto(User user);
    
    /**
     * DTO转实体
     * 如将通俗语言转换为严谨的法律条文
     */
    @Mapping(target = "id", ignore = true) // 创建时忽略ID
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "roles", ignore = true) // 角色单独处理
    @Mapping(target = "profile", source = "profile")
    User toEntity(UserDto userDto);
    
    /**
     * 更新实体
     * 如修正法律条文，保持原有结构
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "username", ignore = true) // 用户名不可修?
    @Mapping(target = "password", ignore = true) // 密码单独处理
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "profile", ignore = true)
    void updateEntity(UserUpdateDto userUpdateDto, @MappingTarget User user);
    
    /**
     * 实体列表转DTO列表
     * 如批量翻译法律文件
     */
    List<UserDto> toDtoList(List<User> users);
    
    /**
     * 用户配置实体转DTO
     * 如将个人档案转换为可读格式
     */
    @Mapping(target = "userId", source = "user.id")
    UserProfileDto toProfileDto(UserProfile userProfile);
    
    /**
     * 用户配置DTO转实体
     * 如将个人信息转换为档案格式
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true) // 用户关联单独处理
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    UserProfile toProfileEntity(UserProfileDto userProfileDto);
    
    /**
     * 更新用户配置实体
     * 如更新个人档案信息
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateProfileEntity(UserProfileDto userProfileDto, @MappingTarget UserProfile userProfile);
    
    /**
     * 角色实体转DTO
     * 如将身份信息转换为可读格式
     */
    RoleDto toRoleDto(Role role);
    
    /**
     * 角色实体列表转DTO列表
     * 如批量转换身份信息
     */
    List<RoleDto> toRoleDtoList(List<Role> roles);
    
    /**
     * 权限实体转DTO
     * 如将权利条款转换为可读格式
     */
    PermissionDto toPermissionDto(Permission permission);
    
    /**
     * 权限实体列表转DTO列表
     * 如批量转换权利条款
     */
    List<PermissionDto> toPermissionDtoList(List<Permission> permissions);

    default List<String> mapPermissions(Set<Permission> permissions) {
        if (permissions == null) {
            return null;
        }
        return permissions.stream()
                          .map(Permission::getCode)
                          .collect(Collectors.toList());
    }
}
