package com.civilcode.user.repository;

import com.civilcode.user.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 用户配置数据访问接口
 * 如个人档案管理般详细记录用户信息
 */
@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {
    
    /**
     * 根据用户ID查找配置
     * 获取用户的详细配置信?
     */
    Optional<UserProfile> findByUserId(Long userId);
    
    /**
     * 根据生活状态查找用户配?
     * 按生活状态分类用?
     */
    List<UserProfile> findByLifeStatus(UserProfile.LifeStatus lifeStatus);
    
    /**
     * 根据婚姻状况查找用户配置
     * 婚姻家庭法相关用户分?
     */
    List<UserProfile> findByMaritalStatus(UserProfile.MaritalStatus maritalStatus);
    
    /**
     * 查找有子女的用户
     * 涉及子女权益的用户群?
     */
    List<UserProfile> findByHasChildrenTrue();
    
    /**
     * 查找有房产的用户
     * 物权法相关用户群?
     */
    List<UserProfile> findByHasPropertyTrue();
    
    /**
     * 查找有车辆的用户
     * 交通法规相关用户群?
     */
    List<UserProfile> findByHasVehicleTrue();
    
    /**
     * 根据工作性质查找用户配置
     * 按职业类型分类用?
     */
    List<UserProfile> findByWorkNature(UserProfile.WorkNature workNature);
    
    /**
     * 根据收入水平查找用户配置
     * 按经济状况分类用?
     */
    List<UserProfile> findByIncomeLevel(UserProfile.IncomeLevel incomeLevel);
    
    /**
     * 根据居住地区类型查找用户配置
     * 按地域分类用?
     */
    List<UserProfile> findByResidenceType(UserProfile.ResidenceType residenceType);
    
    /**
     * 根据法律知识水平查找用户配置
     * 按法律基础分类用户
     */
    List<UserProfile> findByLegalKnowledgeLevel(UserProfile.LegalKnowledgeLevel level);
    
    /**
     * 根据主题偏好查找用户配置
     * 按界面偏好分类用?
     */
    List<UserProfile> findByThemePreference(UserProfile.ThemePreference themePreference);
    
    /**
     * 根据语言偏好查找用户配置
     * 按语言设置分类用户
     */
    List<UserProfile> findByLanguagePreference(String languagePreference);
    
    /**
     * 查找在职用户
     * 劳动法相关用户群?
     */
    @Query("SELECT up FROM UserProfile up WHERE up.lifeStatus = 'WORKING'")
    List<UserProfile> findWorkingUsers();
    
    /**
     * 查找退休用?
     * 养老保障相关用户群?
     */
    @Query("SELECT up FROM UserProfile up WHERE up.lifeStatus = 'RETIRED'")
    List<UserProfile> findRetiredUsers();
    
    /**
     * 查找创业用户
     * 商事法律相关用户群体
     */
    @Query("SELECT up FROM UserProfile up WHERE up.lifeStatus = 'ENTREPRENEUR'")
    List<UserProfile> findEntrepreneurUsers();
    
    /**
     * 根据子女数量范围查找用户
     * 多子女家庭用户群?
     */
    @Query("SELECT up FROM UserProfile up WHERE up.childrenCount BETWEEN :minCount AND :maxCount")
    List<UserProfile> findByChildrenCountRange(@Param("minCount") Integer minCount, 
                                              @Param("maxCount") Integer maxCount);
    
    /**
     * 查找单身用户
     * 个人权益相关用户群体
     */
    @Query("SELECT up FROM UserProfile up WHERE up.maritalStatus = 'SINGLE'")
    List<UserProfile> findSingleUsers();
    
    /**
     * 查找已婚用户
     * 夫妻关系相关用户群体
     */
    @Query("SELECT up FROM UserProfile up WHERE up.maritalStatus = 'MARRIED'")
    List<UserProfile> findMarriedUsers();
    
    /**
     * 查找离异用户
     * 离婚法律相关用户群体
     */
    @Query("SELECT up FROM UserProfile up WHERE up.maritalStatus = 'DIVORCED'")
    List<UserProfile> findDivorcedUsers();
    
    /**
     * 查找政府机关工作用户
     * 公务员群?
     */
    @Query("SELECT up FROM UserProfile up WHERE up.workNature = 'GOVERNMENT'")
    List<UserProfile> findGovernmentWorkers();
    
    /**
     * 查找企业工作用户
     * 企业员工群体
     */
    @Query("SELECT up FROM UserProfile up WHERE up.workNature = 'ENTERPRISE'")
    List<UserProfile> findEnterpriseWorkers();
    
    /**
     * 查找自由职业用户
     * 灵活就业群体
     */
    @Query("SELECT up FROM UserProfile up WHERE up.workNature = 'FREELANCE'")
    List<UserProfile> findFreelanceWorkers();
    
    /**
     * 查找城市用户
     * 城市法律环境用户
     */
    @Query("SELECT up FROM UserProfile up WHERE up.residenceType = 'URBAN'")
    List<UserProfile> findUrbanUsers();
    
    /**
     * 查找农村用户
     * 农村法律环境用户
     */
    @Query("SELECT up FROM UserProfile up WHERE up.residenceType = 'RURAL'")
    List<UserProfile> findRuralUsers();
    
    /**
     * 查找法律初学?
     * 基础普法目标用户
     */
    @Query("SELECT up FROM UserProfile up WHERE up.legalKnowledgeLevel = 'BEGINNER'")
    List<UserProfile> findLegalBeginners();
    
    /**
     * 查找法律专家
     * 高级法律内容用户
     */
    @Query("SELECT up FROM UserProfile up WHERE up.legalKnowledgeLevel = 'EXPERT'")
    List<UserProfile> findLegalExperts();
    
    /**
     * 统计用户配置分布
     * 生活状态分布统?
     */
    @Query("SELECT up.lifeStatus, COUNT(up) FROM UserProfile up GROUP BY up.lifeStatus")
    List<Object[]> countByLifeStatus();
    
    /**
     * 统计婚姻状况分布
     * 婚姻状态分布统?
     */
    @Query("SELECT up.maritalStatus, COUNT(up) FROM UserProfile up GROUP BY up.maritalStatus")
    List<Object[]> countByMaritalStatus();
    
    /**
     * 统计工作性质分布
     * 职业分布统计
     */
    @Query("SELECT up.workNature, COUNT(up) FROM UserProfile up GROUP BY up.workNature")
    List<Object[]> countByWorkNature();
    
    /**
     * 统计收入水平分布
     * 经济状况分布统计
     */
    @Query("SELECT up.incomeLevel, COUNT(up) FROM UserProfile up GROUP BY up.incomeLevel")
    List<Object[]> countByIncomeLevel();
    
    /**
     * 统计居住地区分布
     * 地域分布统计
     */
    @Query("SELECT up.residenceType, COUNT(up) FROM UserProfile up GROUP BY up.residenceType")
    List<Object[]> countByResidenceType();
    
    /**
     * 统计法律知识水平分布
     * 用户法律基础分布统计
     */
    @Query("SELECT up.legalKnowledgeLevel, COUNT(up) FROM UserProfile up GROUP BY up.legalKnowledgeLevel")
    List<Object[]> countByLegalKnowledgeLevel();
    
    /**
     * 检查用户配置是否存?
     * 确保用户配置的唯一?
     */
    boolean existsByUserId(Long userId);
}