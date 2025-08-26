package com.civilcode.user.repository;

import com.civilcode.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 用户数据访问接口
 * 如法律条文般精确定义数据操作的边界
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
    
    /**
     * 根据用户名查找用户
     * 如通过姓名查找自然人
     */
    Optional<User> findByUsername(String username);
    
    /**
     * 根据邮箱查找用户
     * 现代社会的重要联系方式
     */
    Optional<User> findByEmail(String email);
    
    /**
     * 根据手机号查找用户
     * 移动时代的身份标识
     */
    Optional<User> findByPhone(String phone);
    
    /**
     * 根据用户名或邮箱查找用户
     * 支持多种登录方式
     */
    @Query("SELECT u FROM User u WHERE u.username = :identifier OR u.email = :identifier")
    Optional<User> findByUsernameOrEmail(@Param("identifier") String identifier);
    
    /**
     * 检查用户名是否存在
     * 确保用户名的唯一性
     */
    boolean existsByUsername(String username);
    
    /**
     * 检查邮箱是否存在
     * 确保邮箱的唯一性
     */
    boolean existsByEmail(String email);
    
    /**
     * 检查手机号是否存在
     * 确保手机号的唯一性
     */
    boolean existsByPhone(String phone);
    
    /**
     * 根据状态查找用户
     * 如根据民事行为能力状态分类
     */
    List<User> findByStatus(User.AccountStatus status);
    
    /**
     * 查找激活的用户
     * 具有完全民事行为能力的用户
     */
    @Query("SELECT u FROM User u WHERE u.status = 'ACTIVE' AND (u.lockedUntil IS NULL OR u.lockedUntil < :now)")
    List<User> findActiveUsers(@Param("now") LocalDateTime now);
    
    /**
     * 查找被锁定的用户
     * 暂时失去行为能力的用户
     */
    @Query("SELECT u FROM User u WHERE u.lockedUntil IS NOT NULL AND u.lockedUntil > :now")
    List<User> findLockedUsers(@Param("now") LocalDateTime now);
    
    /**
     * 根据角色查找用户
     * 如根据法律身份查找主体
     */
    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.code = :roleCode")
    List<User> findByRoleCode(@Param("roleCode") String roleCode);
    
    /**
     * 查找最近登录的用户
     * 活跃用户统计
     */
    @Query("SELECT u FROM User u WHERE u.lastLoginTime >= :since ORDER BY u.lastLoginTime DESC")
    List<User> findRecentlyLoggedInUsers(@Param("since") LocalDateTime since);
    
    /**
     * 查找长时间未登录的用户
     * 可能需要激活提醒的用户
     */
    @Query("SELECT u FROM User u WHERE u.lastLoginTime < :before OR u.lastLoginTime IS NULL")
    List<User> findInactiveUsers(@Param("before") LocalDateTime before);
    
    /**
     * 根据年龄范围查找用户
     * 如根据民事行为能力年龄分类
     */
    @Query("SELECT u FROM User u WHERE u.age BETWEEN :minAge AND :maxAge")
    List<User> findByAgeRange(@Param("minAge") Integer minAge, @Param("maxAge") Integer maxAge);
    
    /**
     * 查找未成年用户
     * 限制民事行为能力者
     */
    @Query("SELECT u FROM User u WHERE u.age < 18")
    List<User> findMinorUsers();
    
    /**
     * 查找成年用户
     * 完全民事行为能力者
     */
    @Query("SELECT u FROM User u WHERE u.age >= 18")
    List<User> findAdultUsers();
    
    /**
     * 根据职业查找用户
     * 职业身份分类
     */
    List<User> findByOccupation(String occupation);
    
    /**
     * 根据教育程度查找用户
     * 知识背景分类
     */
    List<User> findByEducationLevel(String educationLevel);
    
    /**
     * 模糊搜索用户
     * 支持用户名、真实姓名、昵称的模糊匹配
     */
    @Query("SELECT u FROM User u WHERE " +
           "u.username LIKE %:keyword% OR " +
           "u.realName LIKE %:keyword% OR " +
           "u.nickname LIKE %:keyword%")
    Page<User> searchUsers(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 统计用户总数
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.status != 'DELETED'")
    long countActiveUsers();
    
    /**
     * 统计各状态用户数量
     */
    @Query("SELECT u.status, COUNT(u) FROM User u GROUP BY u.status")
    List<Object[]> countUsersByStatus();
    
    /**
     * 更新用户最后登录信息
     * 记录用户的活动轨迹
     */
    @Modifying
    @Query("UPDATE User u SET u.lastLoginTime = :loginTime, u.lastLoginIp = :loginIp WHERE u.id = :userId")
    int updateLastLoginInfo(@Param("userId") Long userId, 
                          @Param("loginTime") LocalDateTime loginTime, 
                          @Param("loginIp") String loginIp);
    
    /**
     * 重置用户登录失败次数
     * 解除账户限制
     */
    @Modifying
    @Query("UPDATE User u SET u.loginFailureCount = 0, u.lockedUntil = NULL WHERE u.id = :userId")
    int resetLoginFailureCount(@Param("userId") Long userId);
    
    /**
     * 增加用户登录失败次数
     * 安全防护机制
     */
    @Modifying
    @Query("UPDATE User u SET u.loginFailureCount = u.loginFailureCount + 1 WHERE u.id = :userId")
    int incrementLoginFailureCount(@Param("userId") Long userId);
    
    /**
     * 锁定用户账户
     * 暂时限制用户权利
     */
    @Modifying
    @Query("UPDATE User u SET u.lockedUntil = :lockedUntil WHERE u.id = :userId")
    int lockUser(@Param("userId") Long userId, @Param("lockedUntil") LocalDateTime lockedUntil);
    
    /**
     * 批量更新用户状态
     * 批量管理用户权利状态
     */
    @Modifying
    @Query("UPDATE User u SET u.status = :status WHERE u.id IN :userIds")
    int batchUpdateStatus(@Param("userIds") List<Long> userIds, @Param("status") User.AccountStatus status);
    
    /**
     * 删除长时间未激活的用户
     * 清理无效账户
     */
    @Modifying
    @Query("DELETE FROM User u WHERE u.status = 'INACTIVE' AND u.createdAt < :before")
    int deleteInactiveUsers(@Param("before") LocalDateTime before);
}
