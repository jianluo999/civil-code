package com.civilcode.user.service;

import com.civilcode.user.dto.*;
import com.civilcode.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * 用户服务接口
 * 如民法典中的人格权保护，守护每一个用户的数字身份
 */
public interface UserService {
    
    /**
     * 用户注册
     * 如新生儿获得民事权利能力的神圣仪式
     */
    UserDto register(UserRegisterDto registerDto);
    
    /**
     * 用户登录
     * 如身份确认，进入法律世界的通行证
     */
    UserLoginResponseDto login(UserLoginDto loginDto);
    
    /**
     * 刷新访问令牌
     * 如权利的延续，保持法律身份的有效性
     */
    UserLoginResponseDto refreshToken(String refreshToken);
    
    /**
     * 用户登出
     * 如告别，优雅地离开法律学习的殿堂
     */
    void logout(String token);
    
    /**
     * 根据ID查找用户
     * 如通过身份证号查找公民信息
     */
    Optional<UserDto> findById(Long id);
    
    /**
     * 根据用户名查找用户
     * 如通过姓名查找法律主体
     */
    Optional<UserDto> findByUsername(String username);
    
    /**
     * 根据邮箱查找用户
     * 如通过联系方式查找当事人
     */
    Optional<UserDto> findByEmail(String email);
    
    /**
     * 根据手机号查找用户
     * 如通过电话号码查找联系人
     */
    Optional<UserDto> findByPhone(String phone);
    
    /**
     * 更新用户基本信息
     * 如变更登记，更新个人档案
     */
    UserDto updateUser(Long userId, UserUpdateDto updateDto);
    
    /**
     * 更新用户密码
     * 如更换身份凭证，保护账户安全
     */
    void updatePassword(Long userId, String oldPassword, String newPassword);
    
    /**
     * 重置密码
     * 如身份恢复，重新获得访问权限
     */
    void resetPassword(String email, String newPassword, String verificationCode);
    
    /**
     * 发送邮箱验证码
     * 如发送法律文书，确认身份真实性
     */
    void sendEmailVerificationCode(String email);
    
    /**
     * 验证邮箱
     * 如身份认证，确认邮箱归属
     */
    void verifyEmail(Long userId, String verificationCode);
    
    /**
     * 发送手机验证码
     * 如电话确认，验证联系方式
     */
    void sendPhoneVerificationCode(String phone);
    
    /**
     * 验证手机号
     * 如身份核实，确认手机归属
     */
    void verifyPhone(Long userId, String verificationCode);
    
    /**
     * 锁定用户账户
     * 如限制行为能力，暂停用户权限
     */
    void lockUser(Long userId, int lockMinutes, String reason);
    
    /**
     * 解锁用户账户
     * 如恢复行为能力，重新获得权限
     */
    void unlockUser(Long userId);
    
    /**
     * 禁用用户账户
     * 如吊销资格，暂停用户身份
     */
    void disableUser(Long userId, String reason);
    
    /**
     * 启用用户账户
     * 如恢复资格，重新激活身份
     */
    void enableUser(Long userId);
    
    /**
     * 删除用户账户
     * 如注销登记，终止法律关系
     */
    void deleteUser(Long userId);
    
    /**
     * 分页查询用户列表
     * 如查阅户籍档案，浏览公民信息
     */
    Page<UserDto> findUsers(String keyword, User.AccountStatus status, Pageable pageable);
    
    /**
     * 获取用户统计信息
     * 如人口普查，统计用户分布
     */
    UserStatsDto getUserStats();
    
    /**
     * 检查用户名是否可用
     * 如姓名查重，确保身份唯一性
     */
    boolean isUsernameAvailable(String username);
    
    /**
     * 检查邮箱是否可用
     * 如联系方式查重，确保通信唯一性
     */
    boolean isEmailAvailable(String email);
    
    /**
     * 检查手机号是否可用
     * 如电话查重，确保联系方式唯一性
     */
    boolean isPhoneAvailable(String phone);
    
    /**
     * 获取用户的角色列表
     * 如查询身份地位，了解权利义务
     */
    List<RoleDto> getUserRoles(Long userId);
    
    /**
     * 为用户分配角色
     * 如授予身份，赋予相应权利
     */
    void assignRoleToUser(Long userId, Long roleId);
    
    /**
     * 移除用户角色
     * 如撤销身份，收回相应权利
     */
    void removeRoleFromUser(Long userId, Long roleId);
    
    /**
     * 批量为用户分配角色
     * 如批量授权，统一管理权限
     */
    void assignRolesToUser(Long userId, List<Long> roleIds);
    
    /**
     * 获取用户的权限列表
     * 如查询权利清单，了解可行使的权力
     */
    List<PermissionDto> getUserPermissions(Long userId);
    
    /**
     * 检查用户是否拥有指定权限
     * 如权限验证，确认是否有权执行操作
     */
    boolean hasPermission(Long userId, String permissionCode);
    
    /**
     * 检查用户是否拥有指定角色
     * 如身份验证，确认是否具备特定身份
     */
    boolean hasRole(Long userId, String roleCode);
    
    /**
     * 获取用户配置信息
     * 如查阅个人档案，了解详细信息
     */
    UserProfileDto getUserProfile(Long userId);
    
    /**
     * 更新用户配置信息
     * 如更新档案，完善个人信息
     */
    UserProfileDto updateUserProfile(Long userId, UserProfileDto profileDto);
}
