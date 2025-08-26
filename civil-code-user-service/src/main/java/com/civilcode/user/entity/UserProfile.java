package com.civilcode.user.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.type.SqlTypes;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.Map;
import org.hibernate.annotations.JdbcTypeCode;
import com.civilcode.user.entity.User;

/**
 * 用户配置实体类
 * 如个人档案般详细记录用户的生活状态和学习偏好
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "user_profiles")
public class UserProfile {
    
    /**
     * 配置ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 关联用户 - 一对一关系
     */
    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;
    
    /**
     * 生活状态 - 影响学习内容推荐的重要因素
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "life_status", length = 20)
    private LifeStatus lifeStatus;
    
    /**
     * 婚姻状况 - 影响婚姻家庭法学习
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "marital_status", length = 20)
    private MaritalStatus maritalStatus;
    
    /**
     * 是否有子女
     */
    @Column(name = "has_children")
    private Boolean hasChildren = false;
    
    /**
     * 子女数量
     */
    @Min(value = 0, message = "子女数量不能为负数")
    @Max(value = 20, message = "子女数量不能超过20")
    @Column(name = "children_count")
    private Integer childrenCount = 0;
    
    /**
     * 是否有房产
     */
    @Column(name = "has_property")
    private Boolean hasProperty = false;
    
    /**
     * 是否有车辆
     */
    @Column(name = "has_vehicle")
    private Boolean hasVehicle = false;
    
    /**
     * 工作性质
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "work_nature", length = 20)
    private WorkNature workNature;
    
    /**
     * 收入水平
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "income_level", length = 20)
    private IncomeLevel incomeLevel;
    
    /**
     * 居住地区类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "residence_type", length = 20)
    private ResidenceType residenceType;
    
    /**
     * 法律知识水平
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "legal_knowledge_level", length = 20)
    private LegalKnowledgeLevel legalKnowledgeLevel;
    
    /**
     * 学习偏好 - JSON格式存储
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "learning_preferences", columnDefinition = "JSON")
    private Map<String, Object> learningPreferences;
    
    /**
     * 兴趣标签 - JSON格式存储
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "interest_tags", columnDefinition = "JSON")
    private Map<String, Object> interestTags;
    
    /**
     * 个人简介
     */
    @Size(max = 500, message = "个人简介长度不能超过500个字符")
    @Column(name = "bio", length = 500)
    private String bio;
    
    /**
     * 个性签名
     */
    @Size(max = 200, message = "个性签名长度不能超过200个字符")
    @Column(name = "signature", length = 200)
    private String signature;
    
    /**
     * 隐私设置 - JSON格式存储
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "privacy_settings", columnDefinition = "JSON")
    private Map<String, Object> privacySettings;
    
    /**
     * 通知设置 - JSON格式存储
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "notification_settings", columnDefinition = "JSON")
    private Map<String, Object> notificationSettings;
    
    /**
     * 主题偏好
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "theme_preference", length = 20)
    private ThemePreference themePreference = ThemePreference.AUTO;
    
    /**
     * 语言偏好
     */
    @Column(name = "language_preference", length = 10)
    private String languagePreference = "zh-CN";
    
    /**
     * 时区设置
     */
    @Column(name = "timezone", length = 50)
    private String timezone = "Asia/Shanghai";
    
    /**
     * 创建时间
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    /**
     * 生活状态枚举
     */
    public enum LifeStatus {
        STUDENT("学生"),
        WORKING("在职"),
        UNEMPLOYED("待业"),
        RETIRED("退休"),
        ENTREPRENEUR("创业");
        
        private final String description;
        
        LifeStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 婚姻状况枚举
     */
    public enum MaritalStatus {
        SINGLE("单身"),
        MARRIED("已婚"),
        DIVORCED("离异"),
        WIDOWED("丧偶");
        
        private final String description;
        
        MaritalStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 工作性质枚举
     */
    public enum WorkNature {
        GOVERNMENT("政府机关"),
        ENTERPRISE("企业"),
        INSTITUTION("事业单位"),
        FREELANCE("自由职业"),
        STUDENT("学生"),
        OTHER("其他");
        
        private final String description;
        
        WorkNature(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 收入水平枚举
     */
    public enum IncomeLevel {
        LOW("低收入"),
        MEDIUM_LOW("中低收入"),
        MEDIUM("中等收入"),
        MEDIUM_HIGH("中高收入"),
        HIGH("高收入");
        
        private final String description;
        
        IncomeLevel(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 居住地区类型枚举
     */
    public enum ResidenceType {
        URBAN("城市"),
        SUBURBAN("郊区"),
        RURAL("农村");
        
        private final String description;
        
        ResidenceType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 法律知识水平枚举
     */
    public enum LegalKnowledgeLevel {
        BEGINNER("初学者"),
        BASIC("基础"),
        INTERMEDIATE("中级"),
        ADVANCED("高级"),
        EXPERT("专家");
        
        private final String description;
        
        LegalKnowledgeLevel(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 主题偏好枚举
     */
    public enum ThemePreference {
        LIGHT("浅色主题"),
        DARK("深色主题"),
        AUTO("自动切换");
        
        private final String description;
        
        ThemePreference(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}
