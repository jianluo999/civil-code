package com.civilcode.cases.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 法律案例实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "legal_cases")
public class LegalCase {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "案件编号不能为空")
    @Size(max = 100, message = "案件编号长度不能超过100个字符")
    @Column(name = "case_number", unique = true, nullable = false, length = 100)
    private String caseNumber;
    
    @NotBlank(message = "案例标题不能为空")
    @Size(max = 300, message = "案例标题长度不能超过300个字符")
    @Column(nullable = false, length = 300)
    private String title;
    
    @Size(max = 2000, message = "案例摘要长度不能超过2000个字符")
    @Column(length = 2000)
    private String summary;
    
    @Column(name = "case_type", length = 50)
    private String caseType;
    
    @Column(name = "case_category", length = 50)
    private String category;
    
    @Column(name = "court_name", length = 200)
    private String courtName;
    
    @Column(name = "court_level", length = 50)
    private String courtLevel;
    
    @Column(name = "judgment_date")
    private LocalDate judgmentDate;
    
    @Column(name = "plaintiff", length = 200)
    private String plaintiff;
    
    @Column(name = "defendant", length = 200)
    private String defendant;
    
    @Column(name = "case_background", columnDefinition = "TEXT")
    private String caseBackground;
    
    @Column(name = "dispute_focus", columnDefinition = "TEXT")
    private String disputeFocus;
    
    @Column(name = "court_opinion", columnDefinition = "TEXT")
    private String courtOpinion;
    
    @Column(name = "judgment_result", columnDefinition = "TEXT")
    private String judgmentResult;
    
    @Column(name = "legal_basis", columnDefinition = "TEXT")
    private String legalBasis;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "key_points", columnDefinition = "JSON")
    private List<String> keyPoints;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "tags", columnDefinition = "JSON")
    private List<String> tags;
    
    @Column(name = "difficulty_level", length = 20)
    private String difficultyLevel;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "documents", columnDefinition = "JSON")
    private List<String> documents;
    
    @Column(name = "view_count", nullable = false)
    private Long viewCount = 0L;
    
    @Column(name = "like_count", nullable = false)
    private Long likeCount = 0L;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    /**
     * 案件类型枚举
     */
    public enum CaseType {
        CIVIL("民事案件"),
        CRIMINAL("刑事案件"),
        ADMINISTRATIVE("行政案件"),
        COMMERCIAL("商事案件");
        
        private final String description;
        
        CaseType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 案件分类枚举
     */
    public enum CaseCategory {
        PROPERTY_RIGHTS("物权纠纷"),
        CONTRACT_LAW("合同纠纷"),
        PERSONALITY_RIGHTS("人格权纠纷"),
        MARRIAGE_FAMILY("婚姻家庭纠纷"),
        INHERITANCE("继承纠纷"),
        TORT_LIABILITY("侵权责任纠纷");
        
        private final String description;
        
        CaseCategory(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 案件状态枚举
     */
    public enum CaseStatus {
        DRAFT("草稿"),
        PENDING_REVIEW("待审核"),
        APPROVED("已审核"),
        PUBLISHED("已发布"),
        ARCHIVED("已归档");
        
        private final String description;
        
        CaseStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 难度等级枚举
     */
    public enum DifficultyLevel {
        BEGINNER("初级"),
        INTERMEDIATE("中级"),
        ADVANCED("高级"),
        EXPERT("专家级");
        
        private final String description;
        
        DifficultyLevel(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}