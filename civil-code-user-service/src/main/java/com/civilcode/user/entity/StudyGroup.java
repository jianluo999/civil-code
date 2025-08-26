package com.civilcode.user.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 学习小组实体类
 */
@Entity
@Table(name = "study_groups")
public class StudyGroup {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 小组名称
     */
    @Column(name = "group_name", length = 100, nullable = false)
    private String groupName;
    
    /**
     * 小组描述
     */
    @Lob
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    /**
     * 小组类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "group_type")
    private GroupType groupType;
    
    /**
     * 学习领域
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "study_area")
    private StudyArea studyArea;
    
    /**
     * 创建者ID
     */
    @Column(name = "creator_id", nullable = false)
    private Long creatorId;
    
    /**
     * 小组状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private GroupStatus status = GroupStatus.ACTIVE;
    
    /**
     * 是否公开
     */
    @Column(name = "is_public")
    private Boolean isPublic = true;
    
    /**
     * 最大成员数
     */
    @Column(name = "max_members")
    private Integer maxMembers = 50;
    
    /**
     * 当前成员数
     */
    @Column(name = "current_members")
    private Integer currentMembers = 1;
    
    /**
     * 学习计划
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "study_plan", columnDefinition = "JSON")
    private List<Object> studyPlan;
    
    /**
     * 小组规则
     */
    @Lob
    @Column(name = "group_rules", columnDefinition = "TEXT")
    private String groupRules;
    
    /**
     * 标签
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "tags", columnDefinition = "JSON")
    private List<String> tags;
    
    /**
     * 活动分数
     */
    @Column(name = "activity_score")
    private Integer activityScore = 0;
    
    /**
     * 最后活动时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "last_activity_time")
    private LocalDateTime lastActivityTime;
    
    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        lastActivityTime = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    /**
     * 小组类型枚举
     */
    public enum GroupType {
        STUDY("学习小组"),
        DISCUSSION("讨论小组"),
        PRACTICE("练习小组"),
        CASE_ANALYSIS("案例分析小组"),
        EXAM_PREP("考试准备小组"),
        PROFESSIONAL("专业交流小组");
        
        private final String description;
        
        GroupType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 学习领域枚举
     */
    public enum StudyArea {
        CIVIL_LAW("民法"),
        CONTRACT_LAW("合同法"),
        PROPERTY_LAW("物权法"),
        FAMILY_LAW("婚姻家庭法"),
        INHERITANCE_LAW("继承法"),
        TORT_LAW("侵权责任法"),
        COMPREHENSIVE("综合学习");
        
        private final String description;
        
        StudyArea(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 小组状态枚举
     */
    public enum GroupStatus {
        ACTIVE("活跃"),
        INACTIVE("不活跃"),
        SUSPENDED("暂停"),
        DISBANDED("已解散");
        
        private final String description;
        
        GroupStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getGroupName() {
        return groupName;
    }
    
    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public GroupType getGroupType() {
        return groupType;
    }
    
    public void setGroupType(GroupType groupType) {
        this.groupType = groupType;
    }
    
    public StudyArea getStudyArea() {
        return studyArea;
    }
    
    public void setStudyArea(StudyArea studyArea) {
        this.studyArea = studyArea;
    }
    
    public Long getCreatorId() {
        return creatorId;
    }
    
    public void setCreatorId(Long creatorId) {
        this.creatorId = creatorId;
    }
    
    public GroupStatus getStatus() {
        return status;
    }
    
    public void setStatus(GroupStatus status) {
        this.status = status;
    }
    
    public Boolean getIsPublic() {
        return isPublic;
    }
    
    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }
    
    public Integer getMaxMembers() {
        return maxMembers;
    }
    
    public void setMaxMembers(Integer maxMembers) {
        this.maxMembers = maxMembers;
    }
    
    public Integer getCurrentMembers() {
        return currentMembers;
    }
    
    public void setCurrentMembers(Integer currentMembers) {
        this.currentMembers = currentMembers;
    }
    
    public List<Object> getStudyPlan() {
        return studyPlan;
    }
    
    public void setStudyPlan(List<Object> studyPlan) {
        this.studyPlan = studyPlan;
    }
    
    public String getGroupRules() {
        return groupRules;
    }
    
    public void setGroupRules(String groupRules) {
        this.groupRules = groupRules;
    }
    
    public List<String> getTags() {
        return tags;
    }
    
    public void setTags(List<String> tags) {
        this.tags = tags;
    }
    
    public Integer getActivityScore() {
        return activityScore;
    }
    
    public void setActivityScore(Integer activityScore) {
        this.activityScore = activityScore;
    }
    
    public LocalDateTime getLastActivityTime() {
        return lastActivityTime;
    }
    
    public void setLastActivityTime(LocalDateTime lastActivityTime) {
        this.lastActivityTime = lastActivityTime;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
