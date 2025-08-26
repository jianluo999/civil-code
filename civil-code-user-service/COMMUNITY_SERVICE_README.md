# 社区服务 (Community Service) 使用说明

## 概述

社区服务是民法典学习平台的核心功能模块，为法律学习者提供了一个温暖、智慧的交流平台。通过帖子发布、回复互动、学习小组等功能，促进法律知识的传播和学习者之间的交流。

## 核心功能

### 1. 帖子管理 📝

#### 发布帖子
```java
CommunityPost post = communityService.createPost(
    userId,                    // 用户ID
    "帖子标题",                // 标题
    "帖子内容",                // 内容
    PostType.QUESTION,         // 帖子类型：求助、分享、讨论等
    PostCategory.CIVIL_LAW,    // 法律领域分类
    Arrays.asList("标签1", "标签2") // 标签列表
);
```

#### 帖子类型 (PostType)
- `HELP` - 求助
- `SHARE` - 分享
- `DISCUSSION` - 讨论
- `QUESTION` - 提问
- `EXPERIENCE` - 经验
- `CASE_ANALYSIS` - 案例分析
- `STUDY_GROUP` - 学习小组
- `ACTIVITY` - 活动

#### 法律领域分类 (PostCategory)
- `CIVIL_LAW` - 民法
- `CONTRACT_LAW` - 合同法
- `PROPERTY_LAW` - 物权法
- `FAMILY_LAW` - 婚姻家庭
- `INHERITANCE_LAW` - 继承法
- `TORT_LAW` - 侵权责任
- `LABOR_LAW` - 劳动法
- `CONSUMER_LAW` - 消费者权益
- `REAL_ESTATE` - 房地产
- `INTELLECTUAL_PROPERTY` - 知识产权
- `GENERAL` - 综合讨论

### 2. 回复互动 💬

#### 发布回复
```java
CommunityReply reply = communityService.createReply(
    postId,                    // 帖子ID
    userId,                    // 用户ID
    "回复内容",                // 回复内容
    parentReplyId,             // 父回复ID（用于嵌套回复）
    ReplyType.NORMAL           // 回复类型
);
```

#### 采纳最佳答案
```java
boolean success = communityService.adoptBestAnswer(
    postId,    // 帖子ID
    replyId,   // 回复ID
    userId     // 帖子作者ID
);
```

### 3. 学习小组 👥

#### 创建学习小组
```java
StudyGroup group = communityService.createStudyGroup(
    creatorId,                 // 创建者ID
    "小组名称",                // 小组名称
    "小组描述",                // 小组描述
    GroupType.STUDY,           // 小组类型
    StudyArea.CIVIL_LAW,       // 学习领域
    20                         // 最大成员数
);
```

#### 小组类型 (GroupType)
- `STUDY` - 学习小组
- `DISCUSSION` - 讨论小组
- `PRACTICE` - 练习小组
- `CASE_ANALYSIS` - 案例分析小组
- `EXAM_PREP` - 考试准备小组
- `PROFESSIONAL` - 专业交流小组

#### 学习领域 (StudyArea)
- `CIVIL_LAW` - 民法
- `CONTRACT_LAW` - 合同法
- `PROPERTY_LAW` - 物权法
- `FAMILY_LAW` - 婚姻家庭法
- `INHERITANCE_LAW` - 继承法
- `TORT_LAW` - 侵权责任法
- `COMPREHENSIVE` - 综合学习

### 4. 社区统计与荣誉 🏆

#### 获取社区统计
```java
Map<String, Object> stats = communityService.getCommunityStatistics();
// 返回：总帖子数、总回复数、总学习小组数、活跃用户数
```

#### 获取用户荣誉
```java
Map<String, Object> honors = communityService.getUserCommunityHonors(userId);
// 返回：荣誉列表、用户等级
```

#### 用户等级系统
- **初学者** - 贡献值 < 5
- **新手用户** - 贡献值 5-19
- **热心用户** - 贡献值 20-49
- **活跃用户** - 贡献值 50-99
- **法律达人** - 贡献值 ≥ 100

### 5. 搜索与推荐 🔍

#### 搜索帖子
```java
Page<CommunityPost> posts = communityService.searchPosts(
    "关键词",                   // 搜索关键词
    PostCategory.CIVIL_LAW,    // 法律领域（可选）
    PostType.QUESTION,         // 帖子类型（可选）
    pageable                   // 分页参数
);
```

#### 获取热门帖子
```java
List<CommunityPost> hotPosts = communityService.getHotPosts(10);
```

#### 获取推荐帖子
```java
List<CommunityPost> recommendedPosts = communityService.getRecommendedPosts(userId, 10);
```

## 权限控制

### 帖子操作权限
- **修改帖子**：只有帖子作者可以修改
- **删除帖子**：只有帖子作者可以删除
- **采纳最佳答案**：只有帖子作者可以采纳

### 学习小组权限
- **修改小组信息**：只有小组创建者可以修改
- **解散小组**：只有小组创建者可以解散
- **退出小组**：创建者不能退出（需要先转让或解散）

## 数据模型

### CommunityPost (社区帖子)
```java
@Entity
@Table(name = "community_posts")
public class CommunityPost {
    private Long id;                    // 帖子ID
    private Long userId;                 // 发帖用户ID
    private String title;                // 标题
    private String content;              // 内容
    private PostType postType;           // 帖子类型
    private PostCategory category;       // 法律领域分类
    private List<String> tags;           // 标签列表
    private PostStatus status;           // 帖子状态
    private Integer viewCount;           // 浏览次数
    private Integer likeCount;           // 点赞数
    private Integer replyCount;          // 回复数
    private Integer favoriteCount;       // 收藏数
    private Boolean isResolved;          // 是否已解决
    private Long bestAnswerId;           // 最佳答案ID
    private LocalDateTime createdAt;     // 创建时间
    private LocalDateTime updatedAt;     // 更新时间
}
```

### CommunityReply (社区回复)
```java
@Entity
@Table(name = "community_replies")
public class CommunityReply {
    private Long id;                     // 回复ID
    private Long postId;                  // 帖子ID
    private Long userId;                  // 回复用户ID
    private String content;               // 回复内容
    private Long parentReplyId;           // 父回复ID
    private ReplyType replyType;          // 回复类型
    private Boolean isBestAnswer;         // 是否最佳答案
    private Integer likeCount;            // 点赞数
    private LocalDateTime createdAt;      // 创建时间
    private LocalDateTime updateTime;     // 更新时间
}
```

### StudyGroup (学习小组)
```java
@Entity
@Table(name = "study_groups")
public class StudyGroup {
    private Long id;                      // 小组ID
    private String groupName;              // 小组名称
    private String description;            // 小组描述
    private GroupType groupType;           // 小组类型
    private StudyArea studyArea;           // 学习领域
    private Long creatorId;                // 创建者ID
    private GroupStatus status;            // 小组状态
    private Boolean isPublic;              // 是否公开
    private Integer maxMembers;            // 最大成员数
    private Integer currentMembers;        // 当前成员数
    private String groupRules;             // 小组规则
    private Integer activityScore;         // 活跃度评分
    private LocalDateTime createdAt;       // 创建时间
    private LocalDateTime updatedAt;       // 更新时间
}
```

## 使用示例

### 完整的帖子发布流程
```java
@Service
public class PostService {
    
    @Autowired
    private CommunityService communityService;
    
    public void createLegalQuestion(Long userId, String question, String details) {
        // 1. 创建帖子
        CommunityPost post = communityService.createPost(
            userId,
            question,
            details,
            PostType.QUESTION,
            PostCategory.CIVIL_LAW,
            Arrays.asList("民法", "问题", "求助")
        );
        
        // 2. 获取帖子详情（会增加浏览次数）
        CommunityPost postDetails = communityService.getPostDetails(post.getId());
        
        // 3. 点赞帖子
        communityService.likePost(post.getId(), userId);
        
        // 4. 收藏帖子
        communityService.favoritePost(post.getId(), userId);
    }
}
```

### 学习小组管理
```java
@Service
public class StudyGroupService {
    
    @Autowired
    private CommunityService communityService;
    
    public void manageStudyGroup(Long userId) {
        // 1. 创建学习小组
        StudyGroup group = communityService.createStudyGroup(
            userId,
            "民法学习小组",
            "专注于民法知识的学习和讨论",
            GroupType.STUDY,
            StudyArea.CIVIL_LAW,
            30
        );
        
        // 2. 其他用户加入小组
        communityService.joinStudyGroup(group.getId(), 2L);
        communityService.joinStudyGroup(group.getId(), 3L);
        
        // 3. 更新小组信息
        communityService.updateStudyGroup(
            group.getId(),
            userId,
            "民法学习小组（更新）",
            "专注于民法知识的学习和讨论，欢迎加入！",
            "1. 尊重他人\n2. 积极发言\n3. 分享知识"
        );
    }
}
```

## 注意事项

1. **事务管理**：所有修改操作都使用了 `@Transactional` 注解，确保数据一致性
2. **权限验证**：在修改和删除操作前会验证用户权限
3. **异常处理**：使用 `BusinessException` 处理业务逻辑异常
4. **性能优化**：使用分页查询避免大量数据加载
5. **数据完整性**：删除回复时会自动更新帖子的回复数

## 扩展功能

### 待实现的功能
- 用户收藏关系表（目前使用简化实现）
- 成员关系表（目前使用简化实现）
- 举报处理机制
- 内容审核系统
- 实时通知系统
- 积分奖励机制

### 建议的改进
1. 添加帖子内容审核功能
2. 实现用户关注机制
3. 添加帖子推荐算法
4. 实现学习进度跟踪
5. 添加小组活动管理

---

*"代码如纽带，连接每一颗求知的心；服务似桥梁，传递法理的温暖与智慧"*
