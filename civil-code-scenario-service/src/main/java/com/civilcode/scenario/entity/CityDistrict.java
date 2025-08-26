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
 * 城市区域实体类
 * 如法律世界的不同领域，每个区域都有其独特的法律特色
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Document(collection = "city_districts")
public class CityDistrict {
    
    /**
     * 区域ID
     */
    @Id
    private String id;
    
    /**
     * 所属城市ID - 引用关系
     */
    @Indexed
    @Field("city_id")
    private String cityId;
    
    /**
     * 区域名称 - 如"正义广场"、"和谐社区"
     */
    @NotBlank(message = "区域名称不能为空")
    @Size(max = 100, message = "区域名称长度不能超过100个字符")
    @Field("name")
    private String name;
    
    /**
     * 区域编码 - 如区域的门牌号
     */
    @NotBlank(message = "区域编码不能为空")
    @Size(max = 50, message = "区域编码长度不能超过50个字符")
    @Field("code")
    private String code;
    
    /**
     * 区域类型
     */
    @Indexed
    @Field("district_type")
    private DistrictType districtType;
    
    /**
     * 区域描述 - 区域的法律文化特色
     */
    @Size(max = 500, message = "区域描述长度不能超过500个字符")
    @Field("description")
    private String description;
    
    /**
     * 区域状态
     */
    @Indexed
    @Field("status")
    private DistrictStatus status = DistrictStatus.ACTIVE;
    
    /**
     * 区域坐标 - JSON格式存储位置信息
     */
    @Field("coordinates")
    private Map<String, Object> coordinates;
    
    /**
     * 区域配置 - JSON格式存储区域设置
     */
    @Field("district_config")
    private Map<String, Object> districtConfig;
    
    /**
     * 视觉样式 - JSON格式存储外观配置
     */
    @Field("visual_style")
    private Map<String, Object> visualStyle;
    
    /**
     * 准入条件 - JSON格式存储进入条件
     */
    @Field("entry_requirements")
    private Map<String, Object> entryRequirements;
    
    /**
     * 相关法条 - JSON数组格式存储
     */
    @Field("related_articles")
    private List<String> relatedArticles;
    
    /**
     * 区域特色 - JSON数组格式存储特色标签
     */
    @Field("features")
    private List<String> features;
    
    /**
     * 最大容量
     */
    @Field("max_capacity")
    private Integer maxCapacity = 100;
    
    /**
     * 当前人数
     */
    @Field("current_population")
    private Integer currentPopulation = 0;
    
    /**
     * 访问次数
     */
    @Field("visit_count")
    private Long visitCount = 0L;
    
    /**
     * 排序号
     */
    @Field("sort_order")
    private Integer sortOrder = 0;
    
    /**
     * 是否推荐
     */
    @Field("is_recommended")
    private Boolean isRecommended = false;
    
    /**
     * 建筑ID列表 - 引用关系
     */
    @Field("building_ids")
    private List<String> buildingIds;
    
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
     * 区域类型枚举
     */
    public enum DistrictType {
        RESIDENTIAL("住宅区"),
        COMMERCIAL("商业区"),
        GOVERNMENT("政府区"),
        EDUCATIONAL("教育区"),
        MEDICAL("医疗区"),
        LEGAL("法律区"),
        CULTURAL("文化区"),
        RECREATIONAL("娱乐区"),
        INDUSTRIAL("工业区"),
        TRANSPORTATION("交通区");
        
        private final String description;
        
        DistrictType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 区域状态枚举
     */
    public enum DistrictStatus {
        ACTIVE("开放"),
        MAINTENANCE("维护中"),
        CONSTRUCTION("建设中"),
        CLOSED("关闭"),
        RESTRICTED("限制访问");
        
        private final String description;
        
        DistrictStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 检查区域是否可访问
     */
    public boolean isAccessible() {
        return DistrictStatus.ACTIVE.equals(status);
    }
    
    /**
     * 检查是否可以进入区域
     */
    public boolean canEnter() {
        return isAccessible() && currentPopulation < maxCapacity;
    }
    
    /**
     * 增加当前人数
     */
    public void incrementPopulation() {
        if (currentPopulation < maxCapacity) {
            this.currentPopulation++;
        }
    }
    
    /**
     * 减少当前人数
     */
    public void decrementPopulation() {
        if (currentPopulation > 0) {
            this.currentPopulation--;
        }
    }
    
    /**
     * 增加访问次数
     */
    public void incrementVisitCount() {
        this.visitCount++;
    }
    
    /**
     * 获取区域拥挤程度
     */
    public double getCrowdingLevel() {
        if (maxCapacity == 0) {
            return 0.0;
        }
        return (double) currentPopulation / maxCapacity;
    }
    
    /**
     * 获取区域完整标识
     */
    public String getFullIdentifier() {
        return (cityId != null ? cityId : "UNKNOWN") + "_" + code;
    }
}