package com.civilcode.user.service.impl;

import com.civilcode.common.exception.BusinessException;
import com.civilcode.user.entity.CommunityPost;
import com.civilcode.user.entity.CommunityReply;
import com.civilcode.user.entity.StudyGroup;
import com.civilcode.user.repository.CommunityPostRepository;
import com.civilcode.user.repository.CommunityReplyRepository;
import com.civilcode.user.repository.StudyGroupRepository;
import com.civilcode.user.service.CommunityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 社区服务实现 - 法律学习共同体的温暖实现
 * 
 * "代码如纽带，连接每一颗求知的心；服务似桥梁，传递法理的温暖与智慧"
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CommunityServiceImpl implements CommunityService {
    
    private final CommunityPostRepository postRepository;
    private final CommunityReplyRepository replyRepository;
    private final StudyGroupRepository studyGroupRepository;
    
    @Override
    @Transactional
    public CommunityPost createPost(Long userId, String title, String content, 
            CommunityPost.PostType postType, CommunityPost.PostCategory category, List<String> tags) {
        
        log.info("用户{}发布帖子: {}", userId, title);
        
        CommunityPost post = new CommunityPost();
        post.setUserId(userId);
        post.setTitle(title);
        post.setContent(content);
        post.setPostType(postType);
        post.setCategory(category);
        post.setTags(tags);
        
        post = postRepository.save(post);
        
        log.info("帖子发布成功，ID: {}", post.getId());
        return post;
    }
    
    @Override
    public Page<CommunityPost> getPosts(CommunityPost.PostCategory category, 
            CommunityPost.PostType postType, String keyword, Pageable pageable) {
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            return postRepository.searchPosts(keyword, category, postType, pageable);
        }
        
        if (category != null && postType != null) {
            return postRepository.findByCategoryAndPostTypeAndStatusOrderByLastReplyTimeDesc(
                category, postType, CommunityPost.PostStatus.NORMAL, pageable);
        } else if (category != null) {
            return postRepository.findByCategoryAndStatusOrderByLastReplyTimeDesc(
                category, CommunityPost.PostStatus.NORMAL, pageable);
        } else if (postType != null) {
            return postRepository.findByPostTypeAndStatusOrderByLastReplyTimeDesc(
                postType, CommunityPost.PostStatus.NORMAL, pageable);
        }
        
        return postRepository.findByStatusOrderByLastReplyTimeDesc(
            CommunityPost.PostStatus.NORMAL, pageable);
    }
    
    @Override
    @Transactional
    public CommunityPost getPostDetails(Long postId) {
        CommunityPost post = postRepository.findById(postId)
            .orElseThrow(() -> new BusinessException("帖子不存在", "POST_NOT_FOUND"));
        
        // 增加浏览次数
        post.setViewCount(post.getViewCount() + 1);
        postRepository.save(post);
        
        return post;
    }
    
    @Override
    @Transactional
    public CommunityPost updatePost(Long postId, Long userId, String title, String content, List<String> tags) {
        CommunityPost post = postRepository.findById(postId)
            .orElseThrow(() -> new BusinessException("帖子不存在", "POST_NOT_FOUND"));
        
        if (!post.getUserId().equals(userId)) {
            throw new BusinessException("只能修改自己的帖子", "PERMISSION_DENIED");
        }
        
        post.setTitle(title);
        post.setContent(content);
        post.setTags(tags);
        // 使用正确的字段名
        post.setUpdatedAt(LocalDateTime.now());
        
        return postRepository.save(post);
    }
    
    @Override
    @Transactional
    public boolean deletePost(Long postId, Long userId) {
        CommunityPost post = postRepository.findById(postId)
            .orElseThrow(() -> new BusinessException("帖子不存在", "POST_NOT_FOUND"));
        
        if (!post.getUserId().equals(userId)) {
            throw new BusinessException("只能删除自己的帖子", "PERMISSION_DENIED");
        }
        
        postRepository.delete(post);
        log.info("帖子删除成功，ID: {}", postId);
        return true;
    }
    
    @Override
    @Transactional
    public boolean likePost(Long postId, Long userId) {
        CommunityPost post = postRepository.findById(postId)
            .orElseThrow(() -> new BusinessException("帖子不存在", "POST_NOT_FOUND"));
        
        // 简化实现：直接增加点赞数（实际应该检查是否已点赞）
        post.setLikeCount(post.getLikeCount() + 1);
        postRepository.save(post);
        
        return true;
    }
    
    @Override
    @Transactional
    public boolean favoritePost(Long postId, Long userId) {
        CommunityPost post = postRepository.findById(postId)
            .orElseThrow(() -> new BusinessException("帖子不存在", "POST_NOT_FOUND"));
        
        // 简化实现：直接增加收藏数（实际应该维护用户收藏关系表）
        post.setFavoriteCount(post.getFavoriteCount() + 1);
        postRepository.save(post);
        
        return true;
    }
    
    @Override
    public Page<CommunityPost> getUserPosts(Long userId, Pageable pageable) {
        return postRepository.findByUserIdAndStatusOrderByCreatedAtDesc(
            userId, CommunityPost.PostStatus.NORMAL, pageable);
    }
    
    @Override
    public Page<CommunityPost> getUserFavoritePosts(Long userId, Pageable pageable) {
        // 简化实现：返回热门帖子（实际应该查询用户收藏表）
        return postRepository.findByStatusOrderByFavoriteCountDesc(
            CommunityPost.PostStatus.NORMAL, pageable);
    }
    
    @Override
    @Transactional
    public CommunityReply createReply(Long postId, Long userId, String content, 
            Long parentId, CommunityReply.ReplyType replyType) {
        
        log.info("用户{}回复帖子{}", userId, postId);
        
        // 验证帖子存在
        CommunityPost post = postRepository.findById(postId)
            .orElseThrow(() -> new BusinessException("帖子不存在", "POST_NOT_FOUND"));
        
        CommunityReply reply = new CommunityReply();
        reply.setPostId(postId);
        reply.setUserId(userId);
        reply.setContent(content);
        reply.setParentId(parentId);
        reply.setReplyType(replyType);
        
        reply = replyRepository.save(reply);
        
        // 更新帖子的回复数和最后回复时间
        post.setReplyCount(post.getReplyCount() + 1);
        post.setLastReplyTime(LocalDateTime.now());
        post.setLastReplyUserId(userId);
        postRepository.save(post);
        
        log.info("回复发布成功，ID: {}", reply.getId());
        return reply;
    }
    
    @Override
    public Page<CommunityReply> getPostReplies(Long postId, Pageable pageable) {
        return replyRepository.findByPostIdAndStatusOrderByCreatedAtAsc(
            postId, CommunityReply.ReplyStatus.NORMAL, pageable);
    }
    
    @Override
    @Transactional
    public CommunityReply updateReply(Long replyId, Long userId, String content) {
        CommunityReply reply = replyRepository.findById(replyId)
            .orElseThrow(() -> new BusinessException("回复不存在", "REPLY_NOT_FOUND"));
        
        if (!reply.getUserId().equals(userId)) {
            throw new BusinessException("只能修改自己的回复", "PERMISSION_DENIED");
        }
        
        reply.setContent(content);
        reply.setUpdatedAt(LocalDateTime.now());
        
        return replyRepository.save(reply);
    }
    
    @Override
    @Transactional
    public boolean deleteReply(Long replyId, Long userId) {
        CommunityReply reply = replyRepository.findById(replyId)
            .orElseThrow(() -> new BusinessException("回复不存在", "REPLY_NOT_FOUND"));
        
        if (!reply.getUserId().equals(userId)) {
            throw new BusinessException("只能删除自己的回复", "PERMISSION_DENIED");
        }
        
        replyRepository.delete(reply);
        
        // 更新帖子的回复数
        CommunityPost post = postRepository.findById(reply.getPostId())
            .orElseThrow(() -> new BusinessException("帖子不存在", "POST_NOT_FOUND"));
        post.setReplyCount(Math.max(0, post.getReplyCount() - 1));
        postRepository.save(post);
        
        log.info("回复删除成功，ID: {}", replyId);
        return true;
    }
    
    @Override
    @Transactional
    public boolean likeReply(Long replyId, Long userId) {
        CommunityReply reply = replyRepository.findById(replyId)
            .orElseThrow(() -> new BusinessException("回复不存在", "REPLY_NOT_FOUND"));
        
        reply.setLikeCount(reply.getLikeCount() + 1);
        replyRepository.save(reply);
        
        return true;
    }
    
    @Override
    @Transactional
    public boolean adoptBestAnswer(Long postId, Long replyId, Long userId) {
        CommunityPost post = postRepository.findById(postId)
            .orElseThrow(() -> new BusinessException("帖子不存在", "POST_NOT_FOUND"));
        
        if (!post.getUserId().equals(userId)) {
            throw new BusinessException("只有帖子作者可以采纳最佳答案", "PERMISSION_DENIED");
        }
        
        CommunityReply reply = replyRepository.findById(replyId)
            .orElseThrow(() -> new BusinessException("回复不存在", "REPLY_NOT_FOUND"));
        
        // 设置最佳答案
        post.setBestAnswerId(replyId);
        post.setIsResolved(true);
        postRepository.save(post);
        
        reply.setIsBestAnswer(true);
        replyRepository.save(reply);
        
        return true;
    }
    
    @Override
    @Transactional
    public StudyGroup createStudyGroup(Long creatorId, String groupName, String description,
            StudyGroup.GroupType groupType, StudyGroup.StudyArea studyArea, Integer maxMembers) {
        
        log.info("用户{}创建学习小组: {}", creatorId, groupName);
        
        StudyGroup group = new StudyGroup();
        group.setCreatorId(creatorId);
        group.setGroupName(groupName);
        group.setDescription(description);
        group.setGroupType(groupType);
        group.setStudyArea(studyArea);
        group.setMaxMembers(maxMembers);
        group.setCurrentMembers(1);
        
        group = studyGroupRepository.save(group);
        
        log.info("学习小组创建成功，ID: {}", group.getId());
        return group;
    }
    
    @Override
    public Page<StudyGroup> getStudyGroups(StudyGroup.StudyArea studyArea, 
            StudyGroup.GroupType groupType, String keyword, Pageable pageable) {
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            return studyGroupRepository.searchGroups(keyword, studyArea, groupType, pageable);
        }
        
        if (studyArea != null && groupType != null) {
            return studyGroupRepository.findByStudyAreaAndGroupTypeAndStatusOrderByActivityScoreDesc(
                studyArea, groupType, StudyGroup.GroupStatus.ACTIVE, pageable);
        } else if (studyArea != null) {
            return studyGroupRepository.findByStudyAreaAndStatusOrderByActivityScoreDesc(
                studyArea, StudyGroup.GroupStatus.ACTIVE, pageable);
        } else if (groupType != null) {
            return studyGroupRepository.findByGroupTypeAndStatusOrderByActivityScoreDesc(
                groupType, StudyGroup.GroupStatus.ACTIVE, pageable);
        }
        
        return studyGroupRepository.findByStatusOrderByActivityScoreDesc(
            StudyGroup.GroupStatus.ACTIVE, pageable);
    }
    
    @Override
    public StudyGroup getStudyGroupDetails(Long groupId) {
        return studyGroupRepository.findById(groupId)
            .orElseThrow(() -> new BusinessException("学习小组不存在", "GROUP_NOT_FOUND"));
    }
    
    @Override
    @Transactional
    public boolean joinStudyGroup(Long groupId, Long userId) {
        StudyGroup group = studyGroupRepository.findById(groupId)
            .orElseThrow(() -> new BusinessException("学习小组不存在", "GROUP_NOT_FOUND"));
        
        // 简化实现：检查当前成员数（实际应该维护成员关系表）
        if (group.getCurrentMembers() >= group.getMaxMembers()) {
            throw new BusinessException("学习小组已满员", "GROUP_FULL");
        }
        
        group.setCurrentMembers(group.getCurrentMembers() + 1);
        
        studyGroupRepository.save(group);
        log.info("用户{}加入学习小组{}", userId, groupId);
        return true;
    }
    
    @Override
    @Transactional
    public boolean leaveStudyGroup(Long groupId, Long userId) {
        StudyGroup group = studyGroupRepository.findById(groupId)
            .orElseThrow(() -> new BusinessException("学习小组不存在", "GROUP_NOT_FOUND"));
        
        if (group.getCreatorId().equals(userId)) {
            throw new BusinessException("小组创建者不能退出，请先转让组长或解散小组", "CREATOR_CANNOT_LEAVE");
        }
        
        group.setCurrentMembers(Math.max(1, group.getCurrentMembers() - 1));
        
        studyGroupRepository.save(group);
        log.info("用户{}退出学习小组{}", userId, groupId);
        return true;
    }
    
    @Override
    public List<StudyGroup> getUserStudyGroups(Long userId) {
        // 简化实现：返回用户创建的小组（实际应该查询成员关系表）
        return studyGroupRepository.findByCreatorIdAndStatusOrderByCreatedAtDesc(
            userId, StudyGroup.GroupStatus.ACTIVE);
    }
    
    @Override
    @Transactional
    public StudyGroup updateStudyGroup(Long groupId, Long userId, String groupName, 
            String description, String groupRules) {
        
        StudyGroup group = studyGroupRepository.findById(groupId)
            .orElseThrow(() -> new BusinessException("学习小组不存在", "GROUP_NOT_FOUND"));
        
        if (!group.getCreatorId().equals(userId)) {
            throw new BusinessException("只有小组创建者可以修改小组信息", "PERMISSION_DENIED");
        }
        
        group.setGroupName(groupName);
        group.setDescription(description);
        group.setGroupRules(groupRules);
        
        return studyGroupRepository.save(group);
    }
    
    @Override
    @Transactional
    public boolean disbandStudyGroup(Long groupId, Long creatorId) {
        StudyGroup group = studyGroupRepository.findById(groupId)
            .orElseThrow(() -> new BusinessException("学习小组不存在", "GROUP_NOT_FOUND"));
        
        if (!group.getCreatorId().equals(creatorId)) {
            throw new BusinessException("只有小组创建者可以解散小组", "PERMISSION_DENIED");
        }
        
        studyGroupRepository.delete(group);
        log.info("学习小组解散成功，ID: {}", groupId);
        return true;
    }
    
    @Override
    public Map<String, Object> createCommunityActivity(Long organizerId, String activityName,
            String description, String activityType, Map<String, Object> activityData) {
        Map<String, Object> activity = new HashMap<>();
        activity.put("id", System.currentTimeMillis());
        activity.put("organizerId", organizerId);
        activity.put("activityName", activityName);
        activity.put("description", description);
        activity.put("activityType", activityType);
        activity.put("createdAt", LocalDateTime.now());
        return activity;
    }
    
    @Override
    public Page<Map<String, Object>> getCommunityActivities(String activityType, Pageable pageable) {
        // 简化实现：返回空页面
        return Page.empty(pageable);
    }
    
    @Override
    public boolean participateInActivity(Long activityId, Long userId) {
        return true;
    }
    
    @Override
    public List<Map<String, Object>> getUserActivities(Long userId) {
        return new ArrayList<>();
    }
    
    @Override
    public Map<String, Object> getCommunityStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalPosts", postRepository.count());
        stats.put("totalReplies", replyRepository.count());
        stats.put("totalStudyGroups", studyGroupRepository.count());
        stats.put("activeUsers", postRepository.countDistinctUsers());
        return stats;
    }
    
    @Override
    public Map<String, Object> getUserCommunityStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("postCount", postRepository.countByUserId(userId));
        stats.put("replyCount", replyRepository.countByUserId(userId));
        stats.put("totalLikes", postRepository.sumLikesByUserId(userId));
        stats.put("bestAnswers", replyRepository.countBestAnswersByUserId(userId));
        return stats;
    }
    
    @Override
    public List<CommunityPost> getHotPosts(int limit) {
        return postRepository.findHotPosts(limit);
    }
    
    @Override
    public List<CommunityPost> getRecommendedPosts(Long userId, int limit) {
        // 简化实现：返回最新帖子
        return postRepository.findRecentPosts(limit);
    }
    
    @Override
    public Page<CommunityPost> searchPosts(String keyword, CommunityPost.PostCategory category,
            CommunityPost.PostType postType, Pageable pageable) {
        return postRepository.searchPosts(keyword, category, postType, pageable);
    }
    
    @Override
    public Map<String, Object> getUserCommunityHonors(Long userId) {
        Map<String, Object> honors = new HashMap<>();
        
        // 根据用户贡献计算荣誉
        Map<String, Object> stats = getUserCommunityStats(userId);
        List<String> honorList = new ArrayList<>();
        
        if ((Long) stats.get("postCount") > 10) {
            honorList.add("活跃发帖者");
        }
        if ((Long) stats.get("bestAnswers") > 5) {
            honorList.add("优秀解答者");
        }
        if ((Long) stats.get("totalLikes") > 50) {
            honorList.add("受欢迎用户");
        }
        
        honors.put("honors", honorList);
        honors.put("level", calculateUserLevel(stats));
        return honors;
    }
    
    @Override
    public boolean reportContent(Long userId, String contentType, Long contentId, String reason) {
        log.info("用户{}举报{}内容，ID: {}, 原因: {}", userId, contentType, contentId, reason);
        // 简化实现：记录日志
        return true;
    }
    
    @Override
    public Map<String, List<Map<String, Object>>> getCommunityLeaderboards() {
        Map<String, List<Map<String, Object>>> leaderboards = new HashMap<>();
        
        // 发帖排行榜
        List<Map<String, Object>> postLeaders = postRepository.getTopPosters(10);
        leaderboards.put("topPosters", postLeaders);
        
        // 回复排行榜
        List<Map<String, Object>> replyLeaders = replyRepository.getTopRepliers(10);
        leaderboards.put("topRepliers", replyLeaders);
        
        // 点赞排行榜
        List<Map<String, Object>> likeLeaders = postRepository.getTopLikedUsers(10);
        leaderboards.put("topLiked", likeLeaders);
        
        return leaderboards;
    }
    
    private String calculateUserLevel(Map<String, Object> stats) {
        long totalContribution = (Long) stats.get("postCount") + 
                               (Long) stats.get("replyCount") + 
                               (Long) stats.get("bestAnswers") * 2;
        
        if (totalContribution >= 100) return "法律达人";
        if (totalContribution >= 50) return "活跃用户";
        if (totalContribution >= 20) return "热心用户";
        if (totalContribution >= 5) return "新手用户";
        return "初学者";
    }
}
