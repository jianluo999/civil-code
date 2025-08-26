package com.civilcode.cases.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 裁判文书实体 - 承载司法智慧的数字化载体
 * 每一份判决书都是正义的具体体现，是法官智慧的结晶
 * 
 * "判决如明镜，照见是非曲直；文书似史册，记录正义轨迹"
 */
@Entity
@Table(name = "judgment_documents")
@Data
@EqualsAndHashCode(callSuper = false)
public class JudgmentDocument {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 关联的案例ID - 文书与案例的纽带
     */
    @Column(name = "case_id", nullable = false)
    private Long caseId;
    
    /**
     * 文书标题 - 正义的标题，庄严而准确
     */
    @Column(name = "title", length = 500)
    private String title;
    
    /**
     * 案件编号 - 每个案件的唯一身份标识
     */
    @Column(name = "case_number", length = 100)
    private String caseNumber;
    
    /**
     * 审理法院 - 正义的殿堂
     */
    @Column(name = "court_name", length = 200)
    private String courtName;
    
    /**
     * 审判程序 - 一审、二审、再审等
     */
    @Column(name = "trial_procedure", length = 50)
    private String trialProcedure;
    
    /**
     * 案件类型 - 民事、刑事、行政等
     */
    @Column(name = "case_type", length = 50)
    private String caseType;
    
    /**
     * 文书全文 - 完整的判决书内容，法律智慧的完整记录
     */
    @Lob
    @Column(name = "full_text", columnDefinition = "LONGTEXT")
    private String fullText;
    
    /**
     * 结构化数据 - 从文书中提取的关键信息
     * 包含：当事人信息、争议焦点、法官观点、判决理由等
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "structured_data", columnDefinition = "JSON")
    private Map<String, Object> structuredData;
    
    /**
     * 当事人信息 - 诉讼的主角们
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "parties_info", columnDefinition = "JSON")
    private List<Map<String, Object>> partiesInfo;
    
    /**
     * 争议焦点 - 案件的核心问题
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "dispute_focus", columnDefinition = "JSON")
    private List<String> disputeFocus;
    
    /**
     * 法官观点 - 司法智慧的体现
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "judge_opinions", columnDefinition = "JSON")
    private List<Map<String, Object>> judgeOpinions;
    
    /**
     * 判决理由 - 正义的逻辑推理
     */
    @Lob
    @Column(name = "judgment_reasoning", columnDefinition = "TEXT")
    private String judgmentReasoning;
    
    /**
     * 判决结果 - 正义的最终体现
     */
    @Lob
    @Column(name = "judgment_result", columnDefinition = "TEXT")
    private String judgmentResult;
    
    /**
     * 引用法条 - 法律依据的明确标注
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "cited_articles", columnDefinition = "JSON")
    private List<Map<String, Object>> citedArticles;
    
    /**
     * 关键词 - 便于检索和分类
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "keywords", columnDefinition = "JSON")
    private List<String> keywords;
    
    /**
     * 文书状态 - 原始、已解析、已审核等
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private DocumentStatus status = DocumentStatus.RAW;
    
    /**
     * 解析置信度 - AI解析结果的可信度
     */
    @Column(name = "parse_confidence")
    private Double parseConfidence;
    
    /**
     * 文件路径 - 原始文件的存储位置
     */
    @Column(name = "file_path", length = 500)
    private String filePath;
    
    /**
     * 文件大小 - 字节数
     */
    @Column(name = "file_size")
    private Long fileSize;
    
    /**
     * 文件类型 - PDF、DOC、TXT等
     */
    @Column(name = "file_type", length = 20)
    private String fileType;
    
    /**
     * 审判日期 - 正义实现的时刻
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "judgment_date")
    private LocalDateTime judgmentDate;
    
    /**
     * 上传时间 - 文书进入系统的时刻
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "upload_time")
    private LocalDateTime uploadTime;
    
    /**
     * 解析时间 - AI智能解析完成的时刻
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "parse_time")
    private LocalDateTime parseTime;
    
    /**
     * 创建时间 - 记录的诞生时刻
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    /**
     * 更新时间 - 记录的最后修改时刻
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (uploadTime == null) {
            uploadTime = LocalDateTime.now();
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    /**
     * 文书状态枚举 - 文书生命周期的各个阶段
     */
    public enum DocumentStatus {
        RAW("原始"),           // 刚上传，未处理
        PARSING("解析中"),      // AI正在解析
        PARSED("已解析"),       // 解析完成
        REVIEWED("已审核"),     // 人工审核通过
        PUBLISHED("已发布"),    // 可供用户学习
        ARCHIVED("已归档");     // 归档保存
        
        private final String description;
        
        DocumentStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}