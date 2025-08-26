package com.civilcode.user.controller;

import com.civilcode.common.result.Result;
import com.civilcode.user.entity.CommunityPost;
import com.civilcode.user.entity.CommunityReply;
import com.civilcode.user.entity.StudyGroup;
import com.civilcode.user.service.CommunityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.ArrayList;

/**
 * 社区控制器 - 法律学习共同体的交互入口
 * 
 * "控制器如桥梁，连接用户与智慧；接口似纽带，传递温暖与关怀"
 */
@Slf4j
@RestController
@RequestMapping("/api/community")
@RequiredArgsConstructor
@Tag(name = "社区互助", description = "提供法律学习社区的互助交流功能")
public class CommunityController {
    
    private final CommunityService communityService;
    
    // ==================== 帖子相关接口 ====================
    
    /**
     * 发布帖子 - 分享智慧的起点
     */
    @PostMapping("/posts")
    @Operation(summary = "发布帖子", description = "在社区发布新的帖子")
    public Result<CommunityPost> createPost(
            @Parameter(description = "用户ID", required = true)
            @RequestParam Long userId,
            @Parameter(description = "帖子标题", required = true)
            @RequestParam String title,
            @Parameter(description = "帖子内容", required = true)
            @RequestParam String content,
            @Parameter(description = "帖子类型", required = true)
            @RequestParam CommunityPost.PostType postType,
            @Parameter(description = "帖子分类", required = true)
            @RequestParam CommunityPost.PostCategory category,
            @Parameter(description = "标签列表")
            @RequestParam(required = false) List<String> tags) {
        
        log.info("用户{}发布帖子: {}", userId, title);
        
        CommunityPost post = communityService.createPost(userId, title, content, postType, category, tags);
        
        return Result.success("帖子发布成功", post);
    }
    
    /**
     * 获取帖子列表 - 智慧的汇聚
     */
    @GetMapping("/posts")
    @Operation(summary = "获取帖子列表", description = "获取社区帖子列表，支持分类和搜索")
    public Result<Page<CommunityPost>> getPosts(
            @Parameter(description = "帖子分类")
            @RequestParam(required = false) CommunityPost.PostCategory category,
            @Parameter(description = "帖子类型")
            @RequestParam(required = false) CommunityPost.PostType postType,
            @Parameter(description = "搜索关键词")
            @RequestParam(required = false) String keyword,
            @Parameter(description = "页码")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小")
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<CommunityPost> posts = communityService.getPosts(category, postType, keyword, pageable);
        
        return Result.success("帖子列表获取成功", posts);
    }
    
    /**
     * 获取帖子详情 - 深入的了解
     */
    @GetMapping("/posts/{postId}")
    @Operation(summary = "获取帖子详情", description = "获取指定帖子的详细信息")
    public Result<CommunityPost> getPostDetails(
            @Parameter(description = "帖子ID", required = true)
            @PathVariable Long postId) {
        
        CommunityPost post = communityService.getPostDetails(postId);
        
        return Result.success("帖子详情获取成功", post);
    }
    
    /**
     * 点赞帖子 - 认同的表达
     */
    @PostMapping("/posts/{postId}/like")
    @Operation(summary = "点赞帖子", description = "为帖子点赞表示认同")
    public Result<Boolean> likePost(
            @Parameter(description = "帖子ID", required = true)
            @PathVariable Long postId,
            @Parameter(description = "用户ID", required = true)
            @RequestParam Long userId) {
        
        boolean success = communityService.likePost(postId, userId);
        
        return Result.success("点赞成功", success);
    }
    
    /**
     * 收藏帖子 - 价值的保存
     */
    @PostMapping("/posts/{postId}/favorite")
    @Operation(summary = "收藏帖子", description = "收藏有价值的帖子")
    public Result<Boolean> favoritePost(
            @Parameter(description = "帖子ID", required = true)
            @PathVariable Long postId,
            @Parameter(description = "用户ID", required = true)
            @RequestParam Long userId) {
        
        boolean success = communityService.favoritePost(postId, userId);
        
        return Result.success("收藏成功", success);
    }
    
    /**
     * 更新帖子 - 智慧的迭代
     */
    @PutMapping("/posts/{postId}")
    @Operation(summary = "更新帖子", description = "更新已发布的帖子内容")
    public Result<CommunityPost> updatePost(
            @Parameter(description = "帖子ID", required = true)
            @PathVariable Long postId,
            @Parameter(description = "用户ID", required = true)
            @RequestParam Long userId,
            @Parameter(description = "帖子标题")
            @RequestParam(required = false) String title,
            @Parameter(description = "帖子内容")
            @RequestParam(required = false) String content,
            @Parameter(description = "标签列表")
            @RequestParam(required = false) List<String> tags) {
        
        log.info("用户{}更新帖子: {}", userId, postId);
        
        CommunityPost post = communityService.updatePost(postId, userId, title, content, tags);
        
        return Result.success("帖子更新成功", post);
    }
    
    /**
     * 删除帖子 - 责任的体现
     */
    @DeleteMapping("/posts/{postId}")
    @Operation(summary = "删除帖子", description = "删除用户发布的帖子")
    public Result<Boolean> deletePost(
            @Parameter(description = "帖子ID", required = true)
            @PathVariable Long postId,
            @Parameter(description = "用户ID", required = true)
            @RequestParam Long userId) {
        
        log.info("用户{}删除帖子: {}", userId, postId);
        
        boolean success = communityService.deletePost(postId, userId);
        
        return Result.success("帖子删除成功", success);
    }
    
    // ==================== 回复相关接口 ====================
    
    /**
     * 发布回复 - 思想的碰撞
     */
    @PostMapping("/posts/{postId}/replies")
    @Operation(summary = "发布回复", description = "为帖子发布回复")
    public Result<CommunityReply> createReply(
            @Parameter(description = "帖子ID", required = true)
            @PathVariable Long postId,
            @Parameter(description = "用户ID", required = true)
            @RequestParam Long userId,
            @Parameter(description = "回复内容", required = true)
            @RequestParam String content,
            @Parameter(description = "父回复ID")
            @RequestParam(required = false) Long parentReplyId,
            @Parameter(description = "回复类型")
            @RequestParam(defaultValue = "COMMENT") CommunityReply.ReplyType replyType) {
        
        log.info("用户{}为帖子{}发布回复", userId, postId);
        
        CommunityReply reply = communityService.createReply(postId, userId, content, parentReplyId, replyType);
        
        return Result.success("回复发布成功", reply);
    }
    
    /**
     * 获取帖子回复 - 智慧的延伸
     */
    @GetMapping("/posts/{postId}/replies")
    @Operation(summary = "获取帖子回复", description = "获取指定帖子的回复列表")
    public Result<Page<CommunityReply>> getReplies(
            @Parameter(description = "帖子ID", required = true)
            @PathVariable Long postId,
            @Parameter(description = "页码")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小")
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<CommunityReply> replies = communityService.getPostReplies(postId, pageable);
        
        return Result.success("回复列表获取成功", replies);
    }
    
    /**
     * 点赞回复 - 认同的传递
     */
    @PostMapping("/replies/{replyId}/like")
    @Operation(summary = "点赞回复", description = "为回复点赞")
    public Result<Boolean> likeReply(
            @Parameter(description = "回复ID", required = true)
            @PathVariable Long replyId,
            @Parameter(description = "用户ID", required = true)
            @RequestParam Long userId) {
        
        boolean success = communityService.likeReply(replyId, userId);
        
        return Result.success("回复点赞成功", success);
    }
    
    /**
     * 删除回复 - 责任的体现
     */
    @DeleteMapping("/replies/{replyId}")
    @Operation(summary = "删除回复", description = "删除用户发布的回复")
    public Result<Boolean> deleteReply(
            @Parameter(description = "回复ID", required = true)
            @PathVariable Long replyId,
            @Parameter(description = "用户ID", required = true)
            @RequestParam Long userId) {
        
        log.info("用户{}删除回复: {}", userId, replyId);
        
        boolean success = communityService.deleteReply(replyId, userId);
        
        return Result.success("回复删除成功", success);
    }
    
    // ==================== 学习小组相关接口 ====================
    
    /**
     * 创建学习小组 - 协作的开始
     */
    @PostMapping("/study-groups")
    @Operation(summary = "创建学习小组", description = "创建新的法律学习小组")
    public Result<StudyGroup> createStudyGroup(
            @Parameter(description = "用户ID", required = true)
            @RequestParam Long userId,
            @Parameter(description = "小组名称", required = true)
            @RequestParam String name,
            @Parameter(description = "小组描述", required = true)
            @RequestParam String description,
            @RequestParam(required = true) StudyGroup.GroupType groupType,
            @Parameter(description = "学习领域")
            @RequestParam(required = false) StudyGroup.StudyArea studyArea,
            @Parameter(description = "最大成员数")
            @RequestParam(defaultValue = "50") int maxMembers) {
        
        log.info("用户{}创建学习小组: {}", userId, name);
        
        StudyGroup group = communityService.createStudyGroup(userId, name, description, groupType, studyArea, maxMembers);
        
        return Result.success("学习小组创建成功", group);
    }
    
    /**
     * 获取学习小组列表 - 机会的发现
     */
    @GetMapping("/study-groups")
    @Operation(summary = "获取学习小组列表", description = "获取可加入的学习小组列表")
    public Result<Page<StudyGroup>> getStudyGroups(
            @Parameter(description = "学习领域")
            @RequestParam(required = false) StudyGroup.StudyArea studyArea,
            @Parameter(description = "小组类型")
            @RequestParam(required = false) StudyGroup.GroupType groupType,
            @Parameter(description = "搜索关键词")
            @RequestParam(required = false) String keyword,
            @Parameter(description = "页码")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小")
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<StudyGroup> groups = communityService.getStudyGroups(studyArea, groupType, keyword, pageable);
        
        return Result.success("学习小组列表获取成功", groups);
    }
    
    /**
     * 加入学习小组 - 成长的开始
     */
    @PostMapping("/study-groups/{groupId}/join")
    @Operation(summary = "加入学习小组", description = "申请加入指定的学习小组")
    public Result<Boolean> joinStudyGroup(
            @Parameter(description = "小组ID", required = true)
            @PathVariable Long groupId,
            @Parameter(description = "用户ID", required = true)
            @RequestParam Long userId) {
        
        log.info("用户{}申请加入学习小组: {}", userId, groupId);
        
        boolean success = communityService.joinStudyGroup(groupId, userId);
        
        return Result.success("申请加入成功", success);
    }
    
    /**
     * 获取学习小组详情 - 深入的了解
     */
    @GetMapping("/study-groups/{groupId}")
    @Operation(summary = "获取学习小组详情", description = "获取指定学习小组的详细信息")
    public Result<StudyGroup> getStudyGroupDetails(
            @Parameter(description = "小组ID", required = true)
            @PathVariable Long groupId) {
        
        StudyGroup group = communityService.getStudyGroupDetails(groupId);
        
        return Result.success("学习小组详情获取成功", group);
    }
    
    // ==================== 统计相关接口 ====================
    
    /**
     * 获取社区统计信息 - 数据的洞察
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取社区统计", description = "获取社区的整体统计信息")
    public Result<Map<String, Object>> getCommunityStatistics() {
        
        Map<String, Object> statistics = communityService.getCommunityStatistics();
        
        return Result.success("社区统计信息获取成功", statistics);
    }
    
    /**
     * 获取用户活跃度排名 - 榜样的力量
     */
    @GetMapping("/rankings/active-users")
    @Operation(summary = "获取活跃用户排名", description = "获取社区活跃用户排行榜")
    public Result<List<Map<String, Object>>> getActiveUserRankings(
            @Parameter(description = "排名数量")
            @RequestParam(defaultValue = "10") int limit) {
        
        // TODO: 实现getActiveUserRankings方法
        List<Map<String, Object>> rankings = new ArrayList<>();
        // List<Map<String, Object>> rankings = communityService.getActiveUserRankings(limit);
        
        return Result.success("活跃用户排名获取成功", rankings);
    }
}
