package com.civilcode.scenario.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 虚拟城市实体类
 * 如法律世界的缩影，每一个角落都蕴含着法理的智慧
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Document(collection = "virtual_cities")
public class VirtualCity {
    
    /**
     * 城市ID
     */
    @Id
    private String id;
    
    /**
     * 城市编码 - 如城市的身份证号
     */
    @NotBlank(message = "城市编码不能为空")
    @Size(max = 50, message = "城市编码长度不能超过50个字符")
    @Indexed(unique = true)
    @Field("code")
    private String code;
    
    /**
     * 城市名称 - 如法律之都的美名
     */
    @NotBlank(message = "城市名称不能为空")
    @Size(max = 100, message = "城市名称长度不能超过100个字符")
    @Field("name")
    private String name;
    
    /**
     * 城市描述 - 城市的法律文化底蕴
     */
    @Size(max = 1000, message = "城市描述长度不能超过1000个字符")
    @Field("description")
    private String description;
    
    /**
     * 城市状态
     */
    @Indexed
    @Field("status")
    private CityStatus status = CityStatus.ACTIVE;
    
    /**
     * 城市配置 - JSON格式存储城市的各种设置
     */
    @Field("city_config")
    private Map<String, Object> cityConfig;
    
    /**
     * 城市地图数据 - JSON格式存储地图信息
     */
    @Field("map_data")
    private Map<String, Object> mapData;
    
    /**
     * 天气系统 - JSON格式存储天气配置
     */
    @Field("weather_system")
    private Map<String, Object> weatherSystem;
    
    /**
     * 时间系统 - JSON格式存储时间配置
     */
    @Field("time_system")
    private Map<String, Object> timeSystem;
    
    /**
     * 经济系统 - JSON格式存储经济配置
     */
    @Field("economy_system")
    private Map<String, Object> economySystem;
    
    /**
     * 法律环境 - JSON格式存储法律氛围配置
     */
    @Field("legal_environment")
    private Map<String, Object> legalEnvironment;
    
    /**
     * 城市主题 - 如正义、和谐、繁荣等
     */
    @Field("city_theme")
    private CityTheme cityTheme;
    
    /**
     * 最大在线用户数
     */
    @Field("max_online_users")
    private Integer maxOnlineUsers = 1000;
    
    /**
     * 当前在线用户数
     */
    @Field("current_online_users")
    private Integer currentOnlineUsers = 0;
    
    /**
     * 城市版本号
     */
    @Field("version")
    private String version = "1.0.0";
    
    /**
     * 是否为默认城市
     */
    @Indexed
    @Field("is_default")
    private Boolean isDefault = false;
    
    /**
     * 创建者ID
     */
    @Field("creator_id")
    private String creatorId;
    
    /**
     * 区域ID列表 - 引用关系
     */
    @Field("district_ids")
    private List<String> districtIds;
    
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
    @Field("updated_at")
    private LocalDateTime updatedAt;
    
    /**
     * 城市状态枚举
     */
    public enum CityStatus {
        ACTIVE("运行中"),
        MAINTENANCE("维护中"),
        SUSPENDED("已暂停"),
        ARCHIVED("已归档");
        
        private final String description;
        
        CityStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 城市主题枚举
     */
    public enum CityTheme {
        JUSTICE("正义之城"),
        HARMONY("和谐之城"),
        PROSPERITY("繁荣之城"),
        WISDOM("智慧之城"),
        INNOVATION("创新之城"),
        TRADITION("传统之城");
        
        private final String description;
        
        CityTheme(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}