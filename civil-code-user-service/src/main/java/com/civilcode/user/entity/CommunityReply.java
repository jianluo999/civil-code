package com.civilcode.user.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 社区回复实体 - 智慧交流的延伸
 * 
 * "回复如甘露，滋润求知的心田；互助似明灯，照亮法理的迷津"
 */
@Entity
@Table(name = "community_replies")
@Data
@EqualsAndHashCode(callSuper = false)
public class CommunityReply {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 关联的帖子ID
     */
    @Column(name = "post_id", nullable = false)
    private Long postId;
    
    /**
     * 回复用户ID
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    /**
     * 父回复ID - 用于楼中楼回复
     */
    @Column(name = "parent_id")
    private Long parentId;
    
    /**
     * 回复内容 - 智慧的分享
     */
    @Lob
    @Column(name = "content", columnDefinition = "TEXT", nullable = false)
    private String content;
    
    /**
     * 回复类型 - 普通回复、最佳答案等
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "reply_type")
    private ReplyType replyType = ReplyType.NORMAL;
    
    /**
     * 是否匿名回复
     */
    @Column(name = "is_anonymous")
    private Boolean isAnonymous = false;
    
    /**
     * 点赞数 - 认可度的体现
     */
    @Column(name = "like_count")
    private Integer likeCount = 0;
    
    /**
     * 是否被采纳为最佳答案
     */
    @Column(name = "is_best_answer")
    private Boolean isBestAnswer = false;
    
    /**
     * 回复状态 - 正常、隐藏、删除等
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private ReplyStatus status = ReplyStatus.NORMAL;
    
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
     * 回复类型枚举
     */
    public enum ReplyType {
        NORMAL("普通回复"),
        ANSWER("解答"),
        SUGGESTION("建议"),
        EXPERIENCE("经验分享"),
        REFERENCE("参考资料"),
        CLARIFICATION("澄清说明");
        
        private final String description;
        
        ReplyType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 回复状态枚举
     */
    public enum ReplyStatus {
        NORMAL("正常"),
        HIDDEN("隐藏"),
        DELETED("已删除"),
        REPORTED("被举报");
        
        private final String description;
        
        ReplyStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}
