package com.civilcode.scenario.repository;

import com.civilcode.scenario.entity.UserLocation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 用户位置数据访问接口
 * 如足迹追踪器，记录用户在法律学习路上的每一步
 */
@Repository
public interface UserLocationRepository extends MongoRepository<UserLocation, String> {
    
    /**
     * 根据用户ID查找当前位置
     */
    Optional<UserLocation> findFirstByUserIdOrderByUpdatedAtDesc(String userId);
    
    /**
     * 根据用户ID查找位置历史
     */
    List<UserLocation> findByUserIdOrderByUpdatedAtDesc(String userId);
    
    /**
     * 根据城市ID查找所有用户
     */
    List<UserLocation> findByCityId(String cityId);
    
    /**
     * 根据区域ID查找所有用户
     */
    List<UserLocation> findByDistrictId(String districtId);
    
    /**
     * 根据建筑ID查找所有用户
     */
    List<UserLocation> findByBuildingId(String buildingId);
    
    /**
     * 查找在线用户
     */
    List<UserLocation> findByIsOnlineTrue();
    
    /**
     * 根据用户状态查找用户
     */
    List<UserLocation> findByUserStatus(UserLocation.UserStatus userStatus);
    
    /**
     * 根据用户活动查找用户
     */
    List<UserLocation> findByCurrentActivity(UserLocation.UserActivity currentActivity);
    
    /**
     * 根据移动状态查找用户
     */
    List<UserLocation> findByMovementStatus(UserLocation.MovementStatus movementStatus);
    
    /**
     * 查找特定时间范围内的活跃用户
     */
    @Query("{'lastActivityTime': {$gte: ?0}}")
    List<UserLocation> findActiveUsersSince(LocalDateTime since);
    
    /**
     * 查找特定区域的在线用户数量
     */
    @Query(value = "{'districtId': ?0, 'isOnline': true}", count = true)
    long countOnlineUsersByDistrict(String districtId);
    
    /**
     * 查找特定建筑的在线用户数量
     */
    @Query(value = "{'buildingId': ?0, 'isOnline': true}", count = true)
    long countOnlineUsersByBuilding(String buildingId);
    
    /**
     * 根据会话ID查找用户位置
     */
    Optional<UserLocation> findBySessionId(String sessionId);
    
    /**
     * 查找移动中的用户
     */
    @Query("{'movementStatus': 'MOVING'}")
    List<UserLocation> findMovingUsers();
    
    /**
     * 查找学习中的用户
     */
    @Query("{'userStatus': 'LEARNING'}")
    List<UserLocation> findLearningUsers();
    
    /**
     * 查找场景中的用户
     */
    @Query("{'userStatus': 'IN_SCENARIO'}")
    List<UserLocation> findUsersInScenario();
}