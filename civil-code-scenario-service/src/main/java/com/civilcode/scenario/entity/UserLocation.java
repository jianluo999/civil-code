package com.civilcode.scenario.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 用户位置实体类
 * 如法律主体在虚拟世界中的足迹，记录每一次法律学习的地理轨迹
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Document(collection = "user_locations")
public class UserLocation {
    
    /**
     * 位置记录ID
     */
    @Id
    private String id;
    
    /**
     * 用户ID - 位置的主人
     */
    @Indexed
    @Field("user_id")
    private Long userId;
    
    /**
     * 所在城市ID
     */
    @Indexed
    @Field("city_id")
    private String cityId;
    
    /**
     * 所在区域ID
     */
    @Indexed
    @Field("district_id")
    private String districtId;
    
    /**
     * 所在建筑ID
     */
    @Indexed
    @Field("building_id")
    private String buildingId;
    
    /**
     * 精确坐标 - JSON格式存储x,y,z坐标
     */
    @Field("coordinates")
    private Map<String, Object> coordinates;
    
    /**
     * 用户状态
     */
    @Field("user_status")
    private UserStatus userStatus = UserStatus.IDLE;
    
    /**
     * 用户活动
     */
    @Field("current_activity")
    private UserActivity currentActivity;
    
    /**
     * 移动状态
     */
    @Field("movement_status")
    private MovementStatus movementStatus = MovementStatus.STATIONARY;
    
    /**
     * 朝向角度（0-360度）
     */
    @Field("facing_direction")
    private Double facingDirection = 0.0;
    
    /**
     * 移动速度
     */
    @Field("movement_speed")
    private Double movementSpeed = 0.0;
    
    /**
     * 在线状态
     */
    @Field("is_online")
    private Boolean isOnline = true;
    
    /**
     * 最后活动时间
     */
    @Field("last_activity_time")
    private LocalDateTime lastActivityTime = LocalDateTime.now();
    
    /**
     * 会话ID - 用于关联用户的游戏会话
     */
    @Field("session_id")
    private String sessionId;
    
    /**
     * 位置历史 - JSON格式存储最近的位置变化
     */
    @Field("location_history")
    private Map<String, Object> locationHistory;
    
    /**
     * 用户偏好 - JSON格式存储位置相关的偏好设置
     */
    @Field("user_preferences")
    private Map<String, Object> userPreferences;
    
    /**
     * 创建时间
     */
    @CreatedDate
    @Field("created_at")
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @LastModifiedDate
    @Indexed
    @Field("updated_at")
    private LocalDateTime updatedAt;
    
    /**
     * 用户状态枚举
     */
    public enum UserStatus {
        IDLE("空闲"),
        LEARNING("学习中"),
        INTERACTING("交互中"),
        MOVING("移动中"),
        IN_SCENARIO("场景中"),
        IN_MEETING("会议中"),
        AWAY("离开"),
        BUSY("忙碌");
        
        private final String description;
        
        UserStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 用户活动枚举
     */
    public enum UserActivity {
        EXPLORING("探索"),
        STUDYING_LAW("学习法条"),
        READING_CASE("阅读案例"),
        PARTICIPATING_SCENARIO("参与场景"),
        CHATTING("聊天"),
        SHOPPING("购物"),
        DINING("用餐"),
        EXERCISING("运动"),
        ATTENDING_COURT("出庭"),
        CONSULTING_LAWYER("咨询律师"),
        MEDIATING("调解"),
        TEACHING("教学"),
        RESEARCHING("研究");
        
        private final String description;
        
        UserActivity(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 移动状态枚举
     */
    public enum MovementStatus {
        STATIONARY("静止"),
        WALKING("步行"),
        RUNNING("跑步"),
        TELEPORTING("传送"),
        FLYING("飞行");
        
        private final String description;
        
        MovementStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 检查用户是否在线且活跃
     */
    public boolean isActiveOnline() {
        return isOnline && lastActivityTime.isAfter(LocalDateTime.now().minusMinutes(5));
    }
    
    /**
     * 检查用户是否可以交互
     */
    public boolean canInteract() {
        return isActiveOnline() && 
               (userStatus == UserStatus.IDLE || userStatus == UserStatus.INTERACTING);
    }
    
    /**
     * 更新最后活动时间
     */
    public void updateLastActivity() {
        this.lastActivityTime = LocalDateTime.now();
    }
    
    /**
     * 设置用户离线
     */
    public void setOffline() {
        this.isOnline = false;
        this.userStatus = UserStatus.AWAY;
        this.movementStatus = MovementStatus.STATIONARY;
        this.movementSpeed = 0.0;
    }
    
    /**
     * 设置用户上线
     */
    public void setOnline(String sessionId) {
        this.isOnline = true;
        this.sessionId = sessionId;
        this.userStatus = UserStatus.IDLE;
        this.lastActivityTime = LocalDateTime.now();
    }
    
    /**
     * 计算与另一个位置的距离
     */
    public double calculateDistance(UserLocation other) {
        if (this.coordinates == null || other.coordinates == null) {
            return Double.MAX_VALUE;
        }
        
        // 简化的2D距离计算
        Double x1 = (Double) this.coordinates.get("x");
        Double y1 = (Double) this.coordinates.get("y");
        Double x2 = (Double) other.coordinates.get("x");
        Double y2 = (Double) other.coordinates.get("y");
        
        if (x1 == null || y1 == null || x2 == null || y2 == null) {
            return Double.MAX_VALUE;
        }
        
        return Math.sqrt(Math.pow(x2 - x1, 2) + Math.pow(y2 - y1, 2));
    }
    
    /**
     * 检查是否在同一个建筑内
     */
    public boolean isInSameBuilding(UserLocation other) {
        return this.buildingId != null && 
               this.buildingId.equals(other.buildingId);
    }
    
    /**
     * 检查是否在同一个区域内
     */
    public boolean isInSameDistrict(UserLocation other) {
        return this.districtId != null && 
               this.districtId.equals(other.districtId);
    }
    
    /**
     * 检查是否在同一个城市内
     */
    public boolean isInSameCity(UserLocation other) {
        return this.cityId != null && 
               this.cityId.equals(other.cityId);
    }
}