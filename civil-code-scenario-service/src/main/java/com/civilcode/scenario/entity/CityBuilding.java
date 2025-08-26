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
 * 城市建筑实体类
 * 如法律殿堂的具体体现，每座建筑都承载着特定的法律功能
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Document(collection = "city_buildings")
public class CityBuilding {
    
    /**
     * 建筑ID
     */
    @Id
    private String id;
    
    /**
     * 所属区域ID - 引用关系
     */
    @Indexed
    @Field("district_id")
    private String districtId;
    
    /**
     * 建筑名称 - 如"正义法院"、"和谐调解中心"
     */
    @NotBlank(message = "建筑名称不能为空")
    @Size(max = 100, message = "建筑名称长度不能超过100个字符")
    @Field("name")
    private String name;
    
    /**
     * 建筑编码 - 如建筑的门牌号
     */
    @NotBlank(message = "建筑编码不能为空")
    @Size(max = 50, message = "建筑编码长度不能超过50个字符")
    @Field("code")
    private String code;
    
    /**
     * 建筑类型
     */
    @Indexed
    @Field("building_type")
    private BuildingType buildingType;
    
    /**
     * 建筑描述 - 建筑的法律功能说明
     */
    @Size(max = 500, message = "建筑描述长度不能超过500个字符")
    @Field("description")
    private String description;
    
    /**
     * 建筑状态
     */
    @Indexed
    @Field("status")
    private BuildingStatus status = BuildingStatus.ACTIVE;
    
    /**
     * 建筑坐标 - JSON格式存储精确位置
     */
    @Field("coordinates")
    private Map<String, Object> coordinates;
    
    /**
     * 建筑配置 - JSON格式存储建筑设置
     */
    @Field("building_config")
    private Map<String, Object> buildingConfig;
    
    /**
     * 外观样式 - JSON格式存储3D模型和材质
     */
    @Field("appearance")
    private Map<String, Object> appearance;
    
    /**
     * 内部布局 - JSON格式存储房间和功能区
     */
    @Field("interior_layout")
    private Map<String, Object> interiorLayout;
    
    /**
     * 交互功能 - JSON格式存储可交互的功能
     */
    @Field("interactive_functions")
    private Map<String, Object> interactiveFunctions;
    
    /**
     * 相关场景 - JSON数组格式存储可触发的场景
     */
    @Field("related_scenarios")
    private List<String> relatedScenarios;
    
    /**
     * 相关法条 - JSON数组格式存储
     */
    @Field("related_articles")
    private List<String> relatedArticles;
    
    /**
     * 开放时间 - JSON格式存储营业时间
     */
    @Field("opening_hours")
    private Map<String, Object> openingHours;
    
    /**
     * 访问权限 - JSON格式存储访问条件
     */
    @Field("access_permissions")
    private Map<String, Object> accessPermissions;
    
    /**
     * 最大容量
     */
    @Field("max_capacity")
    private Integer maxCapacity = 50;
    
    /**
     * 当前人数
     */
    @Field("current_occupancy")
    private Integer currentOccupancy = 0;
    
    /**
     * 访问次数
     */
    @Field("visit_count")
    private Long visitCount = 0L;
    
    /**
     * 建筑等级 - 影响功能和外观
     */
    @Field("building_level")
    private Integer buildingLevel = 1;
    
    /**
     * 是否为地标建筑
     */
    @Field("is_landmark")
    private Boolean isLandmark = false;
    
    /**
     * 排序号
     */
    @Field("sort_order")
    private Integer sortOrder = 0;
    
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
     * 建筑类型枚举
     */
    public enum BuildingType {
        COURT("法院"),
        POLICE_STATION("派出所"),
        LAW_FIRM("律师事务所"),
        NOTARY_OFFICE("公证处"),
        MEDIATION_CENTER("调解中心"),
        LEGAL_AID_CENTER("法律援助中心"),
        RESIDENTIAL("住宅"),
        COMMERCIAL("商业"),
        OFFICE("办公"),
        GOVERNMENT("政府机关"),
        SCHOOL("学校"),
        HOSPITAL("医院"),
        BANK("银行"),
        RESTAURANT("餐厅"),
        SHOPPING_MALL("商场"),
        LIBRARY("图书馆"),
        MUSEUM("博物馆"),
        PARK("公园");
        
        private final String description;
        
        BuildingType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 建筑状态枚举
     */
    public enum BuildingStatus {
        ACTIVE("开放"),
        MAINTENANCE("维护中"),
        CONSTRUCTION("建设中"),
        CLOSED("关闭"),
        RESTRICTED("限制访问");
        
        private final String description;
        
        BuildingStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}