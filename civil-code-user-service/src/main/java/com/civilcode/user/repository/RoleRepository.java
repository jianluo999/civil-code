package com.civilcode.user.repository;

import com.civilcode.user.entity.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 角色数据访问接口
 * 如法律档案管理员，精确管理每一个角色的权利与义务
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    
    /**
     * 根据角色编码查找角色
     * 如通过法条编号查找具体条文
     */
    Optional<Role> findByCode(String code);
    
    /**
     * 根据角色名称查找角色
     * 如通过法律概念查找相关条文
     */
    Optional<Role> findByName(String name);
    
    /**
     * 根据角色状态查找角色列表
     * 如查找所有有效的法律条文
     */
    List<Role> findByStatus(Role.RoleStatus status);
    
    /**
     * 根据角色类型查找角色列表
     * 如按法律类别分类查找
     */
    List<Role> findByRoleType(Role.RoleType roleType);
    
    /**
     * 查找所有激活状态的角色
     * 如查找所有现行有效的法律条文
     */
    @Query("SELECT r FROM Role r WHERE r.status = 'ACTIVE' ORDER BY r.sortOrder ASC")
    List<Role> findAllActiveRoles();
    
    /**
     * 根据用户ID查找用户拥有的角色
     * 如查找某个法律主体拥有的所有身份
     */
    @Query("SELECT r FROM Role r JOIN r.users u WHERE u.id = :userId AND r.status = 'ACTIVE'")
    List<Role> findRolesByUserId(@Param("userId") Long userId);
    
    /**
     * 查找系统内置角色
     * 如查找基础的法律概念
     */
    List<Role> findByIsSystemTrue();
    
    /**
     * 根据角色编码列表查找角色
     * 如批量查找多个法条
     */
    List<Role> findByCodeIn(List<String> codes);
    
    /**
     * 分页查询角色，支持按名称模糊搜索
     * 如在法律条文中进行模糊搜索
     */
    @Query("SELECT r FROM Role r WHERE (:name IS NULL OR r.name LIKE %:name%) " +
           "AND (:status IS NULL OR r.status = :status) " +
           "ORDER BY r.sortOrder ASC")
    Page<Role> findRolesWithFilters(@Param("name") String name, 
                                   @Param("status") Role.RoleStatus status, 
                                   Pageable pageable);
    
    /**
     * 统计指定状态的角色数量
     * 如统计有效法条的数量
     */
    long countByStatus(Role.RoleStatus status);
    
    /**
     * 检查角色编码是否存在
     * 如检查法条编号是否重复
     */
    boolean existsByCode(String code);
    
    /**
     * 检查角色名称是否存在
     * 如检查法律概念是否重复
     */
    boolean existsByName(String name);
    
    /**
     * 查找拥有指定权限的角色
     * 如查找拥有特定权利的法律主体
     */
    @Query("SELECT DISTINCT r FROM Role r JOIN r.permissions p WHERE p.id = :permissionId AND r.status = 'ACTIVE'")
    List<Role> findRolesByPermissionId(@Param("permissionId") Long permissionId);
    
    /**
     * 查找排序号大于指定值的角色
     * 用于角色排序调整
     */
    List<Role> findBySortOrderGreaterThanOrderBySortOrderAsc(Integer sortOrder);
}
