package com.civilcode.user.service;

import com.civilcode.user.entity.CommunityPost;
import com.civilcode.user.entity.CommunityReply;
import com.civilcode.user.entity.StudyGroup;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

/**
 * 社区服务接口 - 法律学习共同体的数字化桥梁
 * 
 * "社区如家园，汇聚求知的心灵；服务似纽带，连接智慧与温暖"
 */
public interface CommunityService {
    
    // ==================== 帖子管理 ====================
    
    /**
     * 发布帖子 - 分享智慧的起点
     */
    CommunityPost createPost(Long userId, String title, String content, 
        CommunityPost.PostType postType, CommunityPost.PostCategory category, List<String> tags);
    
    /**
     * 获取帖子列表 - 智慧的汇聚
     */
    Page<CommunityPost> getPosts(CommunityPost.PostCategory category, 
        CommunityPost.PostType postType, String keyword, Pageable pageable);
    
    /**
     * 获取帖子详情 - 深入的了解
     */
    CommunityPost getPostDetails(Long postId);
    
    /**
     * 更新帖子 - 智慧的完善
     */
    CommunityPost updatePost(Long postId, Long userId, String title, String content, List<String> tags);
    
    /**
     * 删除帖子 - 内容的管理
     */
    boolean deletePost(Long postId, Long userId);
    
    /**
     * 点赞帖子 - 认可的表达
     */
    boolean likePost(Long postId, Long userId);
    
    /**
     * 收藏帖子 - 价值的保存
     */
    boolean favoritePost(Long postId, Long userId);
    
    /**
     * 获取用户发布的帖子
     */
    Page<CommunityPost> getUserPosts(Long userId, Pageable pageable);
    
    /**
     * 获取用户收藏的帖子
     */
    Page<CommunityPost> getUserFavoritePosts(Long userId, Pageable pageable);
    
    // ==================== 回复管理 ====================
    
    /**
     * 发布回复 - 智慧的延续
     */
    CommunityReply createReply(Long postId, Long userId, String content, 
        Long parentId, CommunityReply.ReplyType replyType);
    
    /**
     * 获取帖子的回复列表
     */
    Page<CommunityReply> getPostReplies(Long postId, Pageable pageable);
    
    /**
     * 更新回复
     */
    CommunityReply updateReply(Long replyId, Long userId, String content);
    
    /**
     * 删除回复
     */
    boolean deleteReply(Long replyId, Long userId);
    
    /**
     * 点赞回复
     */
    boolean likeReply(Long replyId, Long userId);
    
    /**
     * 采纳最佳答案 - 智慧的认可
     */
    boolean adoptBestAnswer(Long postId, Long replyId, Long userId);
    
    // ==================== 学习小组管理 ====================
    
    /**
     * 创建学习小组 - 团体学习的开始
     */
    StudyGroup createStudyGroup(Long creatorId, String groupName, String description,
        StudyGroup.GroupType groupType, StudyGroup.StudyArea studyArea, Integer maxMembers);
    
    /**
     * 获取学习小组列表
     */
    Page<StudyGroup> getStudyGroups(StudyGroup.StudyArea studyArea, 
        StudyGroup.GroupType groupType, String keyword, Pageable pageable);
    
    /**
     * 获取学习小组详情
     */
    StudyGroup getStudyGroupDetails(Long groupId);
    
    /**
     * 加入学习小组 - 共同学习的开始
     */
    boolean joinStudyGroup(Long groupId, Long userId);
    
    /**
     * 退出学习小组
     */
    boolean leaveStudyGroup(Long groupId, Long userId);
    
    /**
     * 获取用户加入的学习小组
     */
    List<StudyGroup> getUserStudyGroups(Long userId);
    
    /**
     * 更新学习小组信息
     */
    StudyGroup updateStudyGroup(Long groupId, Long userId, String groupName, 
        String description, String groupRules);
    
    /**
     * 解散学习小组
     */
    boolean disbandStudyGroup(Long groupId, Long creatorId);
    
    // ==================== 社区活动管理 ====================
    
    /**
     * 创建社区活动 - 集体智慧的展现
     */
    Map<String, Object> createCommunityActivity(Long organizerId, String activityName,
        String description, String activityType, Map<String, Object> activityData);
    
    /**
     * 获取社区活动列表
     */
    Page<Map<String, Object>> getCommunityActivities(String activityType, Pageable pageable);
    
    /**
     * 参与社区活动
     */
    boolean participateInActivity(Long activityId, Long userId);
    
    /**
     * 获取用户参与的活动
     */
    List<Map<String, Object>> getUserActivities(Long userId);
    
    // ==================== 社区统计与分析 ====================
    
    /**
     * 获取社区统计信息 - 活跃度的量化
     */
    Map<String, Object> getCommunityStatistics();
    
    /**
     * 获取用户社区贡献统计
     */
    Map<String, Object> getUserCommunityStats(Long userId);
    
    /**
     * 获取热门帖子 - 智慧的精华
     */
    List<CommunityPost> getHotPosts(int limit);
    
    /**
     * 获取推荐帖子 - 个性化的推荐
     */
    List<CommunityPost> getRecommendedPosts(Long userId, int limit);
    
    /**
     * 搜索帖子 - 智慧的检索
     */
    Page<CommunityPost> searchPosts(String keyword, CommunityPost.PostCategory category,
        CommunityPost.PostType postType, Pageable pageable);
    
    /**
     * 获取用户的社区荣誉 - 贡献的认可
     */
    Map<String, Object> getUserCommunityHonors(Long userId);
    
    /**
     * 举报不当内容 - 社区的自净
     */
    boolean reportContent(Long userId, String contentType, Long contentId, String reason);
    
    /**
     * 获取社区排行榜 - 激励的展示
     */
    Map<String, List<Map<String, Object>>> getCommunityLeaderboards();
}
