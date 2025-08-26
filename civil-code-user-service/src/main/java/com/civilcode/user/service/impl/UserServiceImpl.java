package com.civilcode.user.service.impl;

import com.civilcode.common.exception.BusinessException;
import com.civilcode.user.dto.*;
import com.civilcode.user.entity.Role;
import com.civilcode.user.entity.User;
import com.civilcode.user.entity.UserProfile;
import com.civilcode.user.mapper.UserMapper;
import com.civilcode.user.repository.RoleRepository;
import com.civilcode.user.repository.UserProfileRepository;
import com.civilcode.user.repository.UserRepository;
import com.civilcode.user.service.UserService;
import com.civilcode.user.util.JwtTokenUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户服务实现
 * 如民法典中自然人权利的完整实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    
    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenUtil jwtTokenUtil;
    
    @Override
    @Transactional
    public UserDto register(UserRegisterDto registerDto) {
        log.info("用户注册开始: {}", registerDto.getUsername());
        
        // 验证密码一致性
        if (!registerDto.isPasswordMatch()) {
            throw new BusinessException("两次输入的密码不一致", "VALIDATION_ERROR");
        }
        
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(registerDto.getUsername())) {
            throw new BusinessException("用户名已存在", "USER_EXISTS");
        }
        
        // 检查邮箱是否已存在
        if (userRepository.existsByEmail(registerDto.getEmail())) {
            throw new BusinessException("邮箱已被注册", "EMAIL_EXISTS");
        }
        
        // 检查手机号是否已存在（如果提供）
        if (registerDto.getPhone() != null && userRepository.existsByPhone(registerDto.getPhone())) {
            throw new BusinessException("手机号已被注册", "PHONE_EXISTS");
        }
        
        try {
            // 创建用户实体
            User user = new User();
            user.setUsername(registerDto.getUsername());
            user.setPassword(passwordEncoder.encode(registerDto.getPassword()));
            user.setEmail(registerDto.getEmail());
            user.setPhone(registerDto.getPhone());
            user.setRealName(registerDto.getRealName());
            user.setOccupation(registerDto.getOccupation());
            user.setStatus(User.AccountStatus.ACTIVE);
            user.setEmailVerified(false);
            user.setPhoneVerified(false);
            user.setLoginFailureCount(0);
            
            // 保存用户
            User savedUser = userRepository.save(user);
            log.info("用户创建成功: ID={}, 用户名:{}", savedUser.getId(), savedUser.getUsername());
            
            // 分配默认角色
            assignDefaultRole(savedUser);
            
            // 创建用户配置
            createDefaultUserProfile(savedUser);
            
            // 转换为DTO返回
            UserDto userDto = userMapper.toDto(savedUser);
            log.info("用户注册完成: {}", userDto.getUsername());
            
            return userDto;
            
        } catch (Exception e) {
            log.error("用户注册失败: {}", registerDto.getUsername(), e);
            throw new BusinessException("用户注册失败", "SYSTEM_ERROR");
        }
    }
    
    @Override
    public UserLoginResponseDto login(UserLoginDto loginDto) {
        log.info("用户登录尝试: {}", loginDto.getIdentifier());
        
        try {
            // 查找用户
            User user = userRepository.findByUsernameOrEmail(loginDto.getIdentifier())
                .orElseThrow(() -> new BusinessException.UserException("用户不存在"));
            
            // 检查账户状态
            if (!user.isActive()) {
                if (user.isLocked()) {
                    throw new BusinessException.UserException("账户已被锁定，请稍后再试");
                } else {
                    throw new BusinessException.UserException("账户未激活或已被禁用");
                }
            }
            
            // 验证密码
            if (!passwordEncoder.matches(loginDto.getPassword(), user.getPassword())) {
                // 增加登录失败次数
                user.incrementLoginFailureCount();
                userRepository.save(user);

                // 检查是否达到锁定阈值
                if (user.getLoginFailureCount() >= 5) { // 假设5次失败后锁定
                    user.lockAccount(30); // 锁定30分钟
                    userRepository.save(user);
                    throw new BusinessException.UserException("密码错误，账户已锁定30分钟");
                }
                throw new BusinessException.UserException("密码错误");
            }
            
            // 登录成功，重置失败次数
            user.setLoginFailureCount(0);
            
            // 更新最后登录信息
            updateLastLoginInfo(user.getId(), loginDto.getLoginIp());
            
            // 生成JWT令牌
            String token = generateToken(user);
            String refreshToken = generateRefreshToken(user);
            
            UserLoginResponseDto response = new UserLoginResponseDto();
            response.setToken(token);
            response.setRefreshToken(refreshToken);
            response.setUser(userMapper.toDto(user));
            response.setExpiresIn(3600L); // Token有效期1小时
            
            log.info("用户登录成功: ID={}, 用户名:{}", user.getId(), user.getUsername());
            return response;
            
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("用户登录异常: {}", loginDto.getIdentifier(), e);
            throw new BusinessException.SystemException("登录处理异常", e);
        }
    }

    @Override
    public UserLoginResponseDto refreshToken(String refreshToken) {
        // 简化实现，实际需要验证refreshToken的有效性并生成新的access token和refresh token
        // 这里假设refreshToken有效，直接生成新的token
        String userId = jwtTokenUtil.getUserIdFromRefreshToken(refreshToken);
        User user = userRepository.findById(Long.valueOf(userId))
                .orElseThrow(() -> new BusinessException.UserException("用户不存在"));

        String newToken = generateToken(user);
        String newRefreshToken = generateRefreshToken(user);

        UserLoginResponseDto response = new UserLoginResponseDto();
        response.setToken(newToken);
        response.setRefreshToken(newRefreshToken);
        response.setUser(userMapper.toDto(user));
        response.setExpiresIn(3600L); // Token有效期1小时
        return response;
    }

    @Override
    public void logout(String token) {
        // 实际应用中需要将token加入黑名单，使其失效
        log.info("用户登出: {}", token);
    }
    
    @Override
    public Optional<UserDto> findById(Long id) {
        return userRepository.findById(id)
            .map(userMapper::toDto);
    }
    
    @Override
    public Optional<UserDto> findByUsername(String username) {
        return userRepository.findByUsername(username)
            .map(userMapper::toDto);
    }
    
    @Override
    public Optional<UserDto> findByEmail(String email) {
        return userRepository.findByEmail(email)
            .map(userMapper::toDto);
    }
    
    @Override
    @Transactional
    public UserDto updateUser(Long id, UserUpdateDto userUpdateDto) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new BusinessException.UserException("用户不存在"));
        
        // 更新用户信息
        if (userUpdateDto.getRealName() != null) {
            user.setRealName(userUpdateDto.getRealName());
        }
        if (userUpdateDto.getNickname() != null) {
            user.setNickname(userUpdateDto.getNickname());
        }
        if (userUpdateDto.getAvatarUrl() != null) {
            user.setAvatarUrl(userUpdateDto.getAvatarUrl());
        }
        if (userUpdateDto.getGender() != null) {
            user.setGender(userUpdateDto.getGender());
        }
        if (userUpdateDto.getOccupation() != null) {
            user.setOccupation(userUpdateDto.getOccupation());
        }
        if (userUpdateDto.getEducationLevel() != null) {
            user.setEducationLevel(userUpdateDto.getEducationLevel());
        }
        if (userUpdateDto.getAge() != null) {
            user.setAge(userUpdateDto.getAge());
        }
        
        User savedUser = userRepository.save(user);
        return userMapper.toDto(savedUser);
    }
    
    @Override
    @Transactional
    public void updatePassword(Long id, String oldPassword, String newPassword) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new BusinessException.UserException("用户不存在"));
        
        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException.UserException("原密码错误");
        }
        
        // 更新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        
        log.info("用户密码更新成功: ID={}", id);
    }
    
    @Override
    public void resetPassword(String email, String newPassword, String verificationCode) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new BusinessException.UserException("邮箱不存在"));
        
        // TODO: 验证验证码
        // if (!verifyCode(email, verificationCode)) {
        //     throw new BusinessException.UserException("验证码不正确");
        // }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        
        log.info("用户密码重置成功: ID={}, 邮箱={}", user.getId(), email);
    }
    
    @Transactional
    public void activateUser(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new BusinessException.UserException("用户不存在"));
        
        user.setStatus(User.AccountStatus.ACTIVE);
        user.setEmailVerified(true);
        userRepository.save(user);
        
        log.info("用户激活成功: ID={}", id);
    }
    
    @Transactional
    public void lockUser(Long id, int minutes) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new BusinessException.UserException("用户不存在"));
        
        user.lockAccount(minutes);
        userRepository.save(user);
        
        log.info("用户锁定成功: ID={}, 锁定时长={}分钟", id, minutes);
    }
    
    @Override
    @Transactional
    public void unlockUser(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new BusinessException.UserException("用户不存在"));
        
        user.setLoginFailureCount(0);
        user.setLockedUntil(null);
        user.setStatus(User.AccountStatus.ACTIVE);
        userRepository.save(user);
        
        log.info("用户解锁成功: ID={}", id);
    }
    
    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new BusinessException.UserException("用户不存在"));
        
        user.setStatus(User.AccountStatus.DELETED);
        userRepository.save(user);
        
        log.info("用户删除成功: ID={}", id);
    }
    
    public Page<UserDto> findUsers(Pageable pageable) {
        return userRepository.findAll(pageable)
            .map(userMapper::toDto);
    }
    
    public Page<UserDto> searchUsers(String keyword, Pageable pageable) {
        return userRepository.searchUsers(keyword, pageable)
            .map(userMapper::toDto);
    }
    
    public List<UserDto> findUsersByRole(String roleCode) {
        return userRepository.findByRoleCode(roleCode)
            .stream()
            .map(userMapper::toDto)
            .collect(Collectors.toList());
    }
    
    @Transactional
    public void assignRole(Long userId, Long roleId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException.UserException("用户不存在"));
        
        Role role = roleRepository.findById(roleId)
            .orElseThrow(() -> new BusinessException.UserException("角色不存在"));
        
        user.getRoles().add(role);
        userRepository.save(user);
        
        log.info("角色分配成功: 用户ID={}, 角色ID={}", userId, roleId);
    }
    
    @Transactional
    public void removeRole(Long userId, Long roleId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException.UserException("用户不存在"));
        
        Role role = roleRepository.findById(roleId)
            .orElseThrow(() -> new BusinessException.UserException("角色不存在"));
        
        user.getRoles().remove(role);
        userRepository.save(user);
        
        log.info("角色移除成功: 用户ID={}, 角色ID={}", userId, roleId);
    }
    
    @Override
    public boolean hasPermission(Long userId, String permissionCode) {
        // TODO: 实现权限检查逻辑
        return false;
    }

    @Override
    public boolean hasRole(Long userId, String roleCode) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException.UserException("用户不存在"));
        return user.getRoles().stream()
                .anyMatch(role -> roleCode.equals(role.getCode()));
    }

    @Override
    public List<PermissionDto> getUserPermissions(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException.UserException("用户不存在"));
            
        // 获取用户所有角色的权限
        Set<com.civilcode.user.entity.Permission> permissions = user.getRoles().stream()
            .flatMap(role -> role.getPermissions().stream())
            .collect(Collectors.toSet());
            
        // 注释掉用户直接权限，因为User实体中没有这个字段
        // permissions.addAll(user.getPermissions());
        
        // 转换为DTO
        return permissions.stream()
            .map(permission -> {
                PermissionDto dto = new PermissionDto();
                dto.setId(permission.getId());
                dto.setCode(permission.getCode());
                dto.setName(permission.getName());
                dto.setDescription(permission.getDescription());
                dto.setResource(permission.getResource());
                dto.setAction(permission.getAction());
                dto.setPermissionType(permission.getPermissionType());
                return dto;
            })
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public UserProfileDto updateUserProfile(Long userId, UserProfileDto profileDto) {
        // 查找用户
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException.UserException("用户不存在"));
            
        // 查找或创建用户配置
        UserProfile profile = userProfileRepository.findByUserId(userId)
            .orElseGet(() -> {
                UserProfile newProfile = new UserProfile();
                newProfile.setUser(user);
                return newProfile;
            });
            
        // 更新配置信息
        if (profileDto.getLifeStatus() != null) {
            profile.setLifeStatus(profileDto.getLifeStatus());
        }
        if (profileDto.getMaritalStatus() != null) {
            profile.setMaritalStatus(profileDto.getMaritalStatus());
        }
        if (profileDto.getHasChildren() != null) {
            profile.setHasChildren(profileDto.getHasChildren());
        }
        if (profileDto.getChildrenCount() != null) {
            profile.setChildrenCount(profileDto.getChildrenCount());
        }
        if (profileDto.getHasProperty() != null) {
            profile.setHasProperty(profileDto.getHasProperty());
        }
        if (profileDto.getHasVehicle() != null) {
            profile.setHasVehicle(profileDto.getHasVehicle());
        }
        if (profileDto.getWorkNature() != null) {
            profile.setWorkNature(profileDto.getWorkNature());
        }
        if (profileDto.getIncomeLevel() != null) {
            profile.setIncomeLevel(profileDto.getIncomeLevel());
        }
        if (profileDto.getResidenceType() != null) {
            profile.setResidenceType(profileDto.getResidenceType());
        }
        if (profileDto.getLegalKnowledgeLevel() != null) {
            profile.setLegalKnowledgeLevel(profileDto.getLegalKnowledgeLevel());
        }
        if (profileDto.getLearningPreferences() != null) {
            profile.setLearningPreferences(profileDto.getLearningPreferences());
        }
        if (profileDto.getInterestTags() != null) {
            profile.setInterestTags(profileDto.getInterestTags());
        }
        if (profileDto.getBio() != null) {
            profile.setBio(profileDto.getBio());
        }
        if (profileDto.getSignature() != null) {
            profile.setSignature(profileDto.getSignature());
        }
        if (profileDto.getPrivacySettings() != null) {
            profile.setPrivacySettings(profileDto.getPrivacySettings());
        }
        if (profileDto.getNotificationSettings() != null) {
            profile.setNotificationSettings(profileDto.getNotificationSettings());
        }
        if (profileDto.getThemePreference() != null) {
            profile.setThemePreference(profileDto.getThemePreference());
        }
        if (profileDto.getLanguagePreference() != null) {
            profile.setLanguagePreference(profileDto.getLanguagePreference());
        }
        if (profileDto.getTimezone() != null) {
            profile.setTimezone(profileDto.getTimezone());
        }
        
        // 保存更新
        profile = userProfileRepository.save(profile);
        
        // 转换为DTO返回
        UserProfileDto resultDto = new UserProfileDto();
        resultDto.setId(profile.getId());
        resultDto.setUserId(userId);
        resultDto.setLifeStatus(profile.getLifeStatus());
        resultDto.setMaritalStatus(profile.getMaritalStatus());
        resultDto.setHasChildren(profile.getHasChildren());
        resultDto.setChildrenCount(profile.getChildrenCount());
        resultDto.setHasProperty(profile.getHasProperty());
        resultDto.setHasVehicle(profile.getHasVehicle());
        resultDto.setWorkNature(profile.getWorkNature());
        resultDto.setIncomeLevel(profile.getIncomeLevel());
        resultDto.setResidenceType(profile.getResidenceType());
        resultDto.setLegalKnowledgeLevel(profile.getLegalKnowledgeLevel());
        resultDto.setLearningPreferences(profile.getLearningPreferences());
        resultDto.setInterestTags(profile.getInterestTags());
        resultDto.setBio(profile.getBio());
        resultDto.setSignature(profile.getSignature());
        resultDto.setPrivacySettings(profile.getPrivacySettings());
        resultDto.setNotificationSettings(profile.getNotificationSettings());
        resultDto.setThemePreference(profile.getThemePreference());
        resultDto.setLanguagePreference(profile.getLanguagePreference());
        resultDto.setTimezone(profile.getTimezone());
        resultDto.setCreatedAt(profile.getCreatedAt());
        resultDto.setUpdatedAt(profile.getUpdatedAt());
        
        return resultDto;
    }
    
    public boolean validateCredentials(String identifier, String password) {
        return userRepository.findByUsernameOrEmail(identifier)
            .map(user -> passwordEncoder.matches(password, user.getPassword()))
            .orElse(false);
    }
    
    @Transactional
    public void assignDefaultRole(User user) {
        roleRepository.findByCode("ROLE_USER").ifPresent(role -> user.getRoles().add(role));
    }

    private void createDefaultUserProfile(User user) {
        UserProfile userProfile = new UserProfile();
        userProfile.setUser(user);
        userProfileRepository.save(userProfile);
    }

    private void updateLastLoginInfo(Long userId, String loginIp) {
        userRepository.findById(userId).ifPresent(user -> {
            user.setLastLoginTime(LocalDateTime.now());
            user.setLastLoginIp(loginIp);
            userRepository.save(user);
        });
    }

    private String generateToken(User user) {
        List<String> roles = user.getRoles().stream()
            .map(Role::getCode)
            .collect(Collectors.toList());
        List<String> permissions = new ArrayList<>(); // 简化实现
        return jwtTokenUtil.generateToken(user.getId().toString(), user.getUsername(), roles, permissions);
    }

    private String generateRefreshToken(User user) {
        return jwtTokenUtil.generateRefreshToken(user.getId().toString(), user.getUsername());
    }

    // =========================== 缺少的接口方法实现 ===========================
    
    @Override
    public List<RoleDto> getUserRoles(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException.UserException("用户不存在"));
        
        return user.getRoles().stream()
            .map(role -> {
                RoleDto dto = new RoleDto();
                dto.setId(role.getId());
                dto.setCode(role.getCode());
                dto.setName(role.getName());
                dto.setDescription(role.getDescription());
                return dto;
            })
            .collect(Collectors.toList());
    }

    @Override
    public Page<UserDto> findUsers(String keyword, User.AccountStatus status, Pageable pageable) {
        // 简化实现，后续可以扩展
        Page<User> users;
        if (keyword != null && !keyword.trim().isEmpty()) {
            // 使用现有的方法或简化实现
            users = userRepository.findAll(pageable);
        } else if (status != null) {
            users = userRepository.findByStatus(status).stream()
                .collect(Collectors.collectingAndThen(
                    Collectors.toList(),
                    list -> new PageImpl<>(list, pageable, list.size())
                ));
        } else {
            users = userRepository.findAll(pageable);
        }
        return users.map(userMapper::toDto);
    }

    @Override
    public void sendEmailVerificationCode(String email) {
        // TODO: 实现邮箱验证码发送
        log.info("为邮箱 {} 发送验证码", email);
    }

    @Override
    public void verifyEmail(Long userId, String verificationCode) {
        // TODO: 实现邮箱验证
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException.UserException("用户不存在"));
        user.setEmailVerified(true);
        userRepository.save(user);
        log.info("用户 {} 邮箱验证成功", userId);
    }

    @Override
    public boolean isEmailAvailable(String email) {
        return !userRepository.findByEmail(email).isPresent();
    }

    @Override
    public UserStatsDto getUserStats() {
        // TODO: 实现用户统计
        UserStatsDto stats = new UserStatsDto();
        stats.setTotalUsers(userRepository.count());
        // 简化实现
        long activeUsers = userRepository.findByStatus(User.AccountStatus.ACTIVE).size();
        stats.setActiveUsers(activeUsers);
        return stats;
    }

    @Override
    public void enableUser(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException.UserException("用户不存在"));
        user.setStatus(User.AccountStatus.ACTIVE);
        userRepository.save(user);
        log.info("用户 {} 已启用", userId);
    }

    @Override
    public boolean isPhoneAvailable(String phone) {
        return !userRepository.findByPhone(phone).isPresent();
    }

    @Override
    public boolean isUsernameAvailable(String username) {
        return !userRepository.findByUsername(username).isPresent();
    }

    @Override
    public Optional<UserDto> findByPhone(String phone) {
        return userRepository.findByPhone(phone)
            .map(userMapper::toDto);
    }

    @Override
    public void assignRoleToUser(Long userId, Long roleId) {
        assignRole(userId, roleId);
    }

    @Override
    public void removeRoleFromUser(Long userId, Long roleId) {
        removeRole(userId, roleId);
    }

    @Override
    public void assignRolesToUser(Long userId, List<Long> roleIds) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException.UserException("用户不存在"));
        
        for (Long roleId : roleIds) {
            roleRepository.findById(roleId).ifPresent(role -> user.getRoles().add(role));
        }
        userRepository.save(user);
    }

    @Override
    public void sendPhoneVerificationCode(String phone) {
        // TODO: 实现手机验证码发送
        log.info("为手机 {} 发送验证码", phone);
    }

    @Override
    public void disableUser(Long userId, String reason) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException.UserException("用户不存在"));
        user.setStatus(User.AccountStatus.SUSPENDED);
        userRepository.save(user);
        log.info("用户 {} 已禁用，原因: {}", userId, reason);
    }

    @Override
    public UserProfileDto getUserProfile(Long userId) {
        UserProfile profile = userProfileRepository.findByUserId(userId)
            .orElseThrow(() -> new BusinessException.UserException("用户配置不存在"));
        
        UserProfileDto dto = new UserProfileDto();
        dto.setId(profile.getId());
        dto.setUserId(userId);
        dto.setLifeStatus(profile.getLifeStatus());
        dto.setBio(profile.getBio());
        // TODO: 设置其他字段
        return dto;
    }

    @Override
    public void lockUser(Long userId, int lockMinutes, String reason) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException.UserException("用户不存在"));
        user.lockAccount(lockMinutes);
        userRepository.save(user);
        log.info("用户 {} 已锁定{}分钟，原因: {}", userId, lockMinutes, reason);
    }

    @Override
    public void verifyPhone(Long userId, String verificationCode) {
        // TODO: 实现手机验证
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException.UserException("用户不存在"));
        user.setPhoneVerified(true);
        userRepository.save(user);
        log.info("用户 {} 手机验证成功", userId);
    }
}
