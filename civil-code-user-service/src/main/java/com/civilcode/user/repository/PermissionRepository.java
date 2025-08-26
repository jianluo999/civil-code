package com.civilcode.user.repository;

import com.civilcode.user.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 权限数据访问接口
 * 如权利条款管理般精确定义权限操作
 */
@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {
    
    /**
     * 根据权限编码查找权限
     * 如通过权利编号查找权利条款
     */
    Optional<Permission> findByCode(String code);
    
    /**
     * 根据资源和操作查找权限
     * 精确匹配资源操作权限
     */
    Optional<Permission> findByResourceAndAction(String resource, String action);
    
    /**
     * 检查权限编码是否存在
     * 确保权限编码的唯一性
     */
    boolean existsByCode(String code);
    
    /**
     * 检查资源操作权限是否存在
     * 确保资源操作的唯一性
     */
    boolean existsByResourceAndAction(String resource, String action);
    
    /**
     * 根据权限类型查找权限
     * 按权限类别分类管理
     */
    List<Permission> findByPermissionType(Permission.PermissionType permissionType);
    
    /**
     * 根据状态查找权限
     * 查找激活或禁用的权限
     */
    List<Permission> findByStatus(Permission.PermissionStatus status);
    
    /**
     * 查找激活的权限
     * 当前可用的权限列表
     */
    List<Permission> findByStatusOrderBySortOrder(Permission.PermissionStatus status);
    
    /**
     * 根据资源查找权限
     * 查找特定资源的所有权限
     */
    List<Permission> findByResource(String resource);
    
    /**
     * 根据父权限ID查找子权限
     * 构建权限树结构
     */
    List<Permission> findByParentId(Long parentId);
    
    /**
     * 查找根权限
     * 权限树的根节点
     */
    List<Permission> findByParentIdIsNull();
    
    /**
     * 根据权限级别查找权限
     * 按层级管理权限
     */
    List<Permission> findByPermissionLevel(Integer level);
    
    /**
     * 查找系统内置权限
     * 不可删除的核心权限
     */
    List<Permission> findByIsSystemTrue();
    
    /**
     * 查找自定义权限
     * 可以修改删除的权限
     */
    List<Permission> findByIsSystemFalse();
    
    /**
     * 根据角色ID查找权限
     * 查找角色拥有的所有权限
     */
    @Query("SELECT p FROM Permission p JOIN p.roles r WHERE r.id = :roleId")
    List<Permission> findByRoleId(@Param("roleId") Long roleId);
    
    /**
     * 根据用户ID查找权限
     * 查找用户拥有的所有权限（通过角色）
     */
    @Query("SELECT DISTINCT p FROM Permission p JOIN p.roles r JOIN r.users u WHERE u.id = :userId")
    List<Permission> findByUserId(@Param("userId") Long userId);
    
    /**
     * 根据用户ID和资源查找权限
     * 检查用户对特定资源的权限
     */
    @Query("SELECT DISTINCT p FROM Permission p JOIN p.roles r JOIN r.users u " +
           "WHERE u.id = :userId AND p.resource = :resource")
    List<Permission> findByUserIdAndResource(@Param("userId") Long userId, @Param("resource") String resource);
    
    /**
     * 检查用户是否有特定权限
     * 权限验证的核心方法
     */
    @Query("SELECT COUNT(p) > 0 FROM Permission p JOIN p.roles r JOIN r.users u " +
           "WHERE u.id = :userId AND p.code = :permissionCode AND p.status = 'ACTIVE' AND r.status = 'ACTIVE'")
    boolean hasPermission(@Param("userId") Long userId, @Param("permissionCode") String permissionCode);
    
    /**
     * 检查用户是否有资源操作权限
     * 检查用户对资源的具体操作权限
     */
    @Query("SELECT COUNT(p) > 0 FROM Permission p JOIN p.roles r JOIN r.users u " +
           "WHERE u.id = :userId AND p.resource = :resource AND p.action = :action " +
           "AND p.status = 'ACTIVE' AND r.status = 'ACTIVE'")
    boolean hasResourcePermission(@Param("userId") Long userId, 
                                 @Param("resource") String resource, 
                                 @Param("action") String action);
    
    /**
     * 构建权限树
     * 获取完整的权限层次结构
     */
    @Query("SELECT p FROM Permission p WHERE p.status = 'ACTIVE' ORDER BY p.parentId, p.sortOrder")
    List<Permission> findPermissionTree();
    
    /**
     * 统计权限数量
     * 按状态统计权限
     */
    @Query("SELECT p.status, COUNT(p) FROM Permission p GROUP BY p.status")
    List<Object[]> countPermissionsByStatus();
    
    /**
     * 统计权限类型分布
     * 按类型统计权限数量
     */
    @Query("SELECT p.permissionType, COUNT(p) FROM Permission p GROUP BY p.permissionType")
    List<Object[]> countPermissionsByType();
    
    /**
     * 查找孤立权限
     * 没有被任何角色使用的权限
     */
    @Query("SELECT p FROM Permission p WHERE p.id NOT IN (SELECT DISTINCT rp.id FROM Role r JOIN r.permissions rp)")
    List<Permission> findOrphanPermissions();
}
