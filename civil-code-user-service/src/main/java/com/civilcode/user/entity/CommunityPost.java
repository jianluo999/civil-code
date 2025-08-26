package com.civilcode.user.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 社区帖子实体 - 法律智慧交流的载体
 * 
 * "帖子如桥梁，连接求助与帮助；社区似家园，汇聚法律学习的温暖"
 */
@Entity
@Table(name = "community_posts")
@Data
@EqualsAndHashCode(callSuper = false)
public class CommunityPost {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 发帖用户ID
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    /**
     * 帖子标题 - 问题或分享的核心
     */
    @Column(name = "title", length = 200, nullable = false)
    private String title;
    
    /**
     * 帖子内容 - 详细的描述或分享
     */
    @Lob
    @Column(name = "content", columnDefinition = "TEXT", nullable = false)
    private String content;
    
    /**
     * 帖子类型 - 求助、分享、讨论等
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "post_type")
    private PostType postType;
    
    /**
     * 帖子分类 - 按法律领域分类
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "category")
    private PostCategory category;
    
    /**
     * 标签列表 - 便于检索和分类
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "tags", columnDefinition = "JSON")
    private List<String> tags;
    
    /**
     * 帖子状态 - 正常、置顶、精华、已解决等
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private PostStatus status = PostStatus.NORMAL;
    
    /**
     * 是否匿名发布
     */
    @Column(name = "is_anonymous")
    private Boolean isAnonymous = false;
    
    /**
     * 浏览次数 - 关注度的体现
     */
    @Column(name = "view_count")
    private Integer viewCount = 0;
    
    /**
     * 点赞数 - 认可度的量化
     */
    @Column(name = "like_count")
    private Integer likeCount = 0;
    
    /**
     * 回复数 - 互动热度
     */
    @Column(name = "reply_count")
    private Integer replyCount = 0;
    
    /**
     * 收藏数 - 价值的认可
     */
    @Column(name = "favorite_count")
    private Integer favoriteCount = 0;
    
    /**
     * 最后回复时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "last_reply_time")
    private LocalDateTime lastReplyTime;
    
    /**
     * 最后回复用户ID
     */
    @Column(name = "last_reply_user_id")
    private Long lastReplyUserId;
    
    /**
     * 是否已解决
     */
    @Column(name = "is_resolved")
    private Boolean isResolved = false;
    
    /**
     * 最佳答案ID
     */
    @Column(name = "best_answer_id")
    private Long bestAnswerId;
    
    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "created_at", nullable = false, updatable = false)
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
     * 帖子类型枚举
     */
    public enum PostType {
        HELP("求助"),
        SHARE("分享"),
        DISCUSSION("讨论"),
        QUESTION("提问"),
        EXPERIENCE("经验"),
        CASE_ANALYSIS("案例分析"),
        STUDY_GROUP("学习小组"),
        ACTIVITY("活动");
        
        private final String description;
        
        PostType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 帖子分类枚举
     */
    public enum PostCategory {
        CIVIL_LAW("民法"),
        CONTRACT_LAW("合同法"),
        PROPERTY_LAW("物权法"),
        FAMILY_LAW("婚姻家庭"),
        INHERITANCE_LAW("继承法"),
        TORT_LAW("侵权责任"),
        LABOR_LAW("劳动法"),
        CONSUMER_LAW("消费者权益"),
        REAL_ESTATE("房地产"),
        INTELLECTUAL_PROPERTY("知识产权"),
        GENERAL("综合讨论");
        
        private final String description;
        
        PostCategory(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 帖子状态枚举
     */
    public enum PostStatus {
        NORMAL("正常"),
        PINNED("置顶"),
        FEATURED("精华"),
        RESOLVED("已解决"),
        CLOSED("已关闭"),
        DELETED("已删除");
        
        private final String description;
        
        PostStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}
