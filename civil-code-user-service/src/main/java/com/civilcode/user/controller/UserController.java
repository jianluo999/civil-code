package com.civilcode.user.controller;

import com.civilcode.common.result.Result;
import com.civilcode.user.dto.*;
import com.civilcode.user.entity.User;
import com.civilcode.user.service.impl.UserServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 用户管理控制器
 * 如民法典中的权利行使，为每个用户提供完整的身份管理服务
 */
@Slf4j
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Validated
@Tag(name = "用户管理", description = "用户注册、登录、信息管理等功能")
public class UserController {
    
    private final UserServiceImpl userService;
    
    /**
     * 用户注册
     * 如新生儿获得民事权利能力，开启法律人生的第一步
     */
    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "创建新用户账户，如获得法律身份的神圣仪式")
    public Result<UserDto> register(@Valid @RequestBody UserRegisterDto registerDto) {
        log.info("用户注册请求: {}", registerDto.getUsername());
        
        UserDto user = userService.register(registerDto);
        
        return Result.success("注册成功，欢迎加入法律学习的大家庭！", user);
    }
    
    /**
     * 用户登录
     * 如身份验证，进入法律世界的通行证
     */
    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "验证用户身份，获取访问令牌")
    public Result<UserLoginResponseDto> login(@Valid @RequestBody UserLoginDto loginDto, 
                                            HttpServletRequest request) {
        log.info("用户登录请求: {}", loginDto.getIdentifier());
        
        // 获取客户端IP地址
        String clientIp = getClientIpAddress(request);
        loginDto.setLoginIp(clientIp);
        
        UserLoginResponseDto loginResponse = userService.login(loginDto);
        
        return Result.success("登录成功，欢迎回到法律学习的殿堂", loginResponse);
    }
    
    /**
     * 获取当前用户信息
     * 如查看身份证，了解自己的法律身份
     */
    @GetMapping("/me")
    @Operation(summary = "获取当前用户信息", description = "获取当前登录用户的详细信息")
    @PreAuthorize("hasAuthority('PROFILE:VIEW')")
    public Result<UserDto> getCurrentUser(@Parameter(hidden = true) @RequestAttribute("userId") Long userId) {
        log.info("获取当前用户信息: {}", userId);
        
        UserDto user = userService.findById(userId)
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        return Result.success(user);
    }
    
    /**
     * 根据ID获取用户信息
     * 如通过身份证号查询公民信息
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取用户信息", description = "管理员查看指定用户的详细信息")
    @PreAuthorize("hasAuthority('SYSTEM:USER:VIEW')")
    public Result<UserDto> getUserById(@PathVariable @NotNull Long id) {
        log.info("根据ID获取用户信息: {}", id);
        
        UserDto user = userService.findById(id)
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        return Result.success(user);
    }
    
    /**
     * 更新用户信息
     * 如变更登记，更新个人档案
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新用户信息", description = "更新用户的基本信息")
    @PreAuthorize("hasAuthority('PROFILE:UPDATE') or #id == authentication.principal.id")
    public Result<UserDto> updateUser(@PathVariable @NotNull Long id, 
                                     @Valid @RequestBody UserUpdateDto userUpdateDto) {
        log.info("更新用户信息: {}", id);
        
        UserDto updatedUser = userService.updateUser(id, userUpdateDto);
        
        return Result.success("用户信息更新成功", updatedUser);
    }
    
    /**
     * 修改密码
     * 如更换身份凭证，保护账户安全
     */
    @PutMapping("/{id}/password")
    @Operation(summary = "修改密码", description = "用户修改登录密码")
    @PreAuthorize("hasAuthority('PROFILE:UPDATE') or #id == authentication.principal.id")
    public Result<Void> updatePassword(@PathVariable @NotNull Long id,
                                      @Valid @RequestBody PasswordUpdateDto passwordDto) {
        log.info("修改用户密码: {}", id);
        
        userService.updatePassword(id, passwordDto.getOldPassword(), passwordDto.getNewPassword());
        
        return Result.success("密码修改成功", null);
    }
    
    /**
     * 重置密码
     * 如身份恢复，重新获得访问权限
     */
    @PostMapping("/reset-password")
    @Operation(summary = "重置密码", description = "通过邮箱重置用户密码")
    public Result<Void> resetPassword(@Valid @RequestBody PasswordResetDto resetDto) {
        log.info("重置密码请求: {}", resetDto.getEmail());
        
        userService.resetPassword(resetDto.getEmail(), "", ""); // TODO: 实现验证码和新密码参数
        
        return Result.success("密码重置成功，请查收邮件", null);
    }
    
    /**
     * 激活用户
     * 如获得完全民事行为能力
     */
    @PostMapping("/{id}/activate")
    @Operation(summary = "激活用户", description = "管理员激活用户账户")
    @PreAuthorize("hasAuthority('SYSTEM:USER:UPDATE')")
    public Result<Void> activateUser(@PathVariable @NotNull Long id) {
        log.info("激活用户: {}", id);
        
        userService.activateUser(id);
        
        return Result.success("用户激活成功", null);
    }
    
    /**
     * 锁定用户
     * 如限制民事行为能力
     */
    @PostMapping("/{id}/lock")
    @Operation(summary = "锁定用户", description = "管理员锁定用户账户")
    @PreAuthorize("hasAuthority('SYSTEM:USER:UPDATE')")
    public Result<Void> lockUser(@PathVariable @NotNull Long id,
                                @RequestParam(defaultValue = "30") int minutes) {
        log.info("锁定用户: {}, 时长: {}分钟", id, minutes);
        
        userService.lockUser(id, minutes);
        
        return Result.success("用户锁定成功", null);
    }
    
    /**
     * 解锁用户
     * 如恢复民事行为能力
     */
    @PostMapping("/{id}/unlock")
    @Operation(summary = "解锁用户", description = "管理员解锁用户账户")
    @PreAuthorize("hasAuthority('SYSTEM:USER:UPDATE')")
    public Result<Void> unlockUser(@PathVariable @NotNull Long id) {
        log.info("解锁用户: {}", id);
        
        userService.unlockUser(id);
        
        return Result.success("用户解锁成功", null);
    }
    
    /**
     * 删除用户
     * 如注销户籍，终止法律关系
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户", description = "管理员删除用户账户")
    @PreAuthorize("hasAuthority('SYSTEM:USER:DELETE')")
    public Result<Void> deleteUser(@PathVariable @NotNull Long id) {
        log.info("删除用户: {}", id);
        
        userService.deleteUser(id);
        
        return Result.success("用户删除成功", null);
    }
    
    /**
     * 分页查询用户列表
     * 如查阅户籍档案，浏览公民信息
     */
    @GetMapping
    @Operation(summary = "分页查询用户列表", description = "管理员查看用户列表")
    @PreAuthorize("hasAuthority('SYSTEM:USER:VIEW')")
    public Result<Page<UserDto>> getUsers(@PageableDefault(size = 20) Pageable pageable) {
        log.info("分页查询用户列表: {}", pageable);
        
        Page<UserDto> users = userService.findUsers(pageable);
        
        return Result.success(users);
    }
    
    /**
     * 搜索用户
     * 如在户籍系统中按关键词查询
     */
    @GetMapping("/search")
    @Operation(summary = "搜索用户", description = "根据关键词搜索用户")
    @PreAuthorize("hasAuthority('SYSTEM:USER:VIEW')")
    public Result<Page<UserDto>> searchUsers(@RequestParam @NotBlank String keyword,
                                            @PageableDefault(size = 20) Pageable pageable) {
        log.info("搜索用户: {}", keyword);
        
        Page<UserDto> users = userService.searchUsers(keyword, pageable);
        
        return Result.success(users);
    }
    
    /**
     * 根据角色查询用户
     * 如查找具有特定身份的人员
     */
    @GetMapping("/by-role/{roleCode}")
    @Operation(summary = "根据角色查询用户", description = "查找拥有指定角色的用户")
    @PreAuthorize("hasAuthority('SYSTEM:USER:VIEW')")
    public Result<List<UserDto>> getUsersByRole(@PathVariable @NotBlank String roleCode) {
        log.info("根据角色查询用户: {}", roleCode);
        
        List<UserDto> users = userService.findUsersByRole(roleCode);
        
        return Result.success(users);
    }
    
    /**
     * 为用户分配角色
     * 如授予身份，赋予相应权利
     */
    @PostMapping("/{userId}/roles/{roleId}")
    @Operation(summary = "为用户分配角色", description = "管理员为用户分配角色")
    @PreAuthorize("hasAuthority('SYSTEM:USER:UPDATE')")
    public Result<Void> assignRole(@PathVariable @NotNull Long userId,
                                  @PathVariable @NotNull Long roleId) {
        log.info("为用户分配角色: 用户ID={}, 角色ID={}", userId, roleId);
        
        userService.assignRole(userId, roleId);
        
        return Result.success("角色分配成功", null);
    }
    
    /**
     * 移除用户角色
     * 如撤销身份，收回相应权利
     */
    @DeleteMapping("/{userId}/roles/{roleId}")
    @Operation(summary = "移除用户角色", description = "管理员移除用户角色")
    @PreAuthorize("hasAuthority('SYSTEM:USER:UPDATE')")
    public Result<Void> removeRole(@PathVariable @NotNull Long userId,
                                  @PathVariable @NotNull Long roleId) {
        log.info("移除用户角色: 用户ID={}, 角色ID={}", userId, roleId);
        
        userService.removeRole(userId, roleId);
        
        return Result.success("角色移除成功", null);
    }
    
    /**
     * 获取用户权限列表
     * 如查询权利清单，了解可行使的权力
     */
    @GetMapping("/{id}/permissions")
    @Operation(summary = "获取用户权限列表", description = "查看用户拥有的所有权限")
    @PreAuthorize("hasAuthority('SYSTEM:USER:VIEW') or #id == authentication.principal.id")
    public Result<List<String>> getUserPermissions(@PathVariable @NotNull Long id) {
        log.info("获取用户权限列表: {}", id);
        
        List<PermissionDto> permissionDtos = userService.getUserPermissions(id);
        List<String> permissions = permissionDtos.stream()
                                                .map(PermissionDto::getCode)
                                                .collect(Collectors.toList());
        
        return Result.success(permissions);
    }
    
    /**
     * 检查用户名是否可用
     * 如姓名查重，确保身份唯一性
     */
    @GetMapping("/check-username")
    @Operation(summary = "检查用户名是否可用", description = "注册时检查用户名是否已被使用")
    public Result<Boolean> checkUsername(@RequestParam @NotBlank String username) {
        log.info("检查用户名是否可用: {}", username);
        
        boolean available = !userService.findByUsername(username).isPresent();
        
        return Result.success(available ? "用户名可用" : "用户名已被使用", available);
    }
    
    /**
     * 检查邮箱是否可用
     * 如联系方式查重，确保通信唯一性
     */
    @GetMapping("/check-email")
    @Operation(summary = "检查邮箱是否可用", description = "注册时检查邮箱是否已被使用")
    public Result<Boolean> checkEmail(@RequestParam @NotBlank String email) {
        log.info("检查邮箱是否可用: {}", email);
        
        boolean available = !userService.findByEmail(email).isPresent();
        
        return Result.success(available ? "邮箱可用" : "邮箱已被使用", available);
    }
    
    /**
     * 获取用户统计信息
     * 如人口普查，统计用户分布
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取用户统计信息", description = "管理员查看用户统计数据")
    @PreAuthorize("hasAuthority('SYSTEM:USER:VIEW')")
    public Result<Map<String, Object>> getUserStatistics() {
        log.info("获取用户统计信息");
        
        UserStatsDto statistics = userService.getUserStats();
        Map<String, Object> result = Map.of(
            "totalUsers", statistics.getTotalUsers(),
            "activeUsers", statistics.getActiveUsers()
        );
        
        return Result.success(result);
    }
    
    /**
     * 获取客户端IP地址
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty() && !"unknown".equalsIgnoreCase(xRealIp)) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
}
