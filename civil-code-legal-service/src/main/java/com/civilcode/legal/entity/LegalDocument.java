package com.civilcode.legal.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 法律文书实体 - 诉讼过程中的重要载体
 * 
 * "文书如桥梁，连接事实与法律；每一份文件都是正义路上的里程碑"
 */
@Entity
@Table(name = "legal_documents")
@Data
@EqualsAndHashCode(callSuper = false)
public class LegalDocument {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 关联的诉讼流程ID
     */
    @Column(name = "litigation_id", nullable = false)
    private Long litigationId;
    
    /**
     * 文书类型 - 起诉状、答辩书、判决书等
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "document_type")
    private DocumentType documentType;
    
    /**
     * 文书标题
     */
    @Column(name = "title", length = 500)
    private String title;
    
    /**
     * 文书内容 - 完整的文书正文
     */
    @Lob
    @Column(name = "content", columnDefinition = "LONGTEXT")
    private String content;
    
    /**
     * 文书模板ID - 关联的模板
     */
    @Column(name = "template_id")
    private Long templateId;
    
    /**
     * 文书状态 - 草稿、已提交、已审核等
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private DocumentStatus status = DocumentStatus.DRAFT;
    
    /**
     * 创建者角色 - 原告、被告、法官等
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "creator_role")
    private ParticipantRole creatorRole;
    
    /**
     * 文书参数 - 用于模板填充的数据
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "document_params", columnDefinition = "JSON")
    private Map<String, Object> documentParams;
    
    /**
     * 审核意见 - 法官或书记员的审核反馈
     */
    @Lob
    @Column(name = "review_comments", columnDefinition = "TEXT")
    private String reviewComments;
    
    /**
     * 文件路径 - 如果有附件文件
     */
    @Column(name = "file_path", length = 500)
    private String filePath;
    
    /**
     * 文件大小
     */
    @Column(name = "file_size")
    private Long fileSize;
    
    /**
     * 提交时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "submit_time")
    private LocalDateTime submitTime;
    
    /**
     * 审核时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "review_time")
    private LocalDateTime reviewTime;
    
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
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    /**
     * 文书类型枚举
     */
    public enum DocumentType {
        COMPLAINT("起诉状"),
        ANSWER("答辩书"),
        EVIDENCE_LIST("证据清单"),
        WITNESS_TESTIMONY("证人证言"),
        EXPERT_OPINION("专家意见"),
        COURT_NOTICE("法院通知"),
        SUMMONS("传票"),
        MEDIATION_AGREEMENT("调解协议"),
        JUDGMENT("判决书"),
        RULING("裁定书"),
        EXECUTION_NOTICE("执行通知书"),
        APPEAL("上诉状"),
        COUNTER_APPEAL("反诉状"),
        APPLICATION("申请书"),
        MOTION("申请书"),
        BRIEF("代理词"),
        SETTLEMENT_AGREEMENT("和解协议");
        
        private final String description;
        
        DocumentType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 文书状态枚举
     */
    public enum DocumentStatus {
        DRAFT("草稿"),
        SUBMITTED("已提交"),
        UNDER_REVIEW("审核中"),
        APPROVED("已通过"),
        REJECTED("已驳回"),
        SERVED("已送达"),
        FILED("已归档");
        
        private final String description;
        
        DocumentStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 参与者角色枚举
     */
    public enum ParticipantRole {
        PLAINTIFF("原告"),
        DEFENDANT("被告"),
        THIRD_PARTY("第三人"),
        PLAINTIFF_LAWYER("原告律师"),
        DEFENDANT_LAWYER("被告律师"),
        JUDGE("法官"),
        CLERK("书记员"),
        BAILIFF("法警"),
        WITNESS("证人"),
        EXPERT("专家"),
        INTERPRETER("翻译员");
        
        private final String description;
        
        ParticipantRole(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}