package com.civilcode.user.repository;

import com.civilcode.user.entity.CommunityPost;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * 社区帖子数据访问层 - 智慧交流的数据守护者
 */
@Repository
public interface CommunityPostRepository extends JpaRepository<CommunityPost, Long> {
    
    /**
     * 根据分类和类型查找帖子
     */
    Page<CommunityPost> findByCategoryAndPostTypeAndStatusOrderByLastReplyTimeDesc(
        CommunityPost.PostCategory category, 
        CommunityPost.PostType postType, 
        CommunityPost.PostStatus status, 
        Pageable pageable);
    
    /**
     * 根据分类查找帖子
     */
    Page<CommunityPost> findByCategoryAndStatusOrderByLastReplyTimeDesc(
        CommunityPost.PostCategory category, 
        CommunityPost.PostStatus status, 
        Pageable pageable);
    
    /**
     * 根据类型查找帖子
     */
    Page<CommunityPost> findByPostTypeAndStatusOrderByLastReplyTimeDesc(
        CommunityPost.PostType postType, 
        CommunityPost.PostStatus status, 
        Pageable pageable);
    
    /**
     * 查找正常状态的帖子
     */
    Page<CommunityPost> findByStatusOrderByLastReplyTimeDesc(
        CommunityPost.PostStatus status, 
        Pageable pageable);
    
    /**
     * 查找用户发布的帖子
     */
    Page<CommunityPost> findByUserIdAndStatusOrderByCreatedAtDesc(
        Long userId, 
        CommunityPost.PostStatus status, 
        Pageable pageable);
    
    /**
     * 按收藏数排序查找帖子
     */
    Page<CommunityPost> findByStatusOrderByFavoriteCountDesc(
        CommunityPost.PostStatus status, 
        Pageable pageable);
    
    /**
     * 搜索帖子
     */
    @Query("SELECT p FROM CommunityPost p WHERE p.status = 'NORMAL' " +
           "AND (p.title LIKE %:keyword% OR p.content LIKE %:keyword%) " +
           "AND (:category IS NULL OR p.category = :category) " +
           "AND (:postType IS NULL OR p.postType = :postType) " +
           "ORDER BY p.lastReplyTime DESC")
    Page<CommunityPost> searchPosts(
        @Param("keyword") String keyword,
        @Param("category") CommunityPost.PostCategory category,
        @Param("postType") CommunityPost.PostType postType,
        Pageable pageable);
    
    /**
     * 统计用户发帖数
     */
    long countByUserId(Long userId);
    
    /**
     * 统计活跃用户数
     */
    @Query("SELECT COUNT(DISTINCT p.userId) FROM CommunityPost p WHERE p.status = 'NORMAL'")
    long countDistinctUsers();
    
    /**
     * 统计用户获得的总点赞数
     */
    @Query("SELECT COALESCE(SUM(p.likeCount), 0) FROM CommunityPost p WHERE p.userId = :userId")
    long sumLikesByUserId(@Param("userId") Long userId);
    
    /**
     * 获取热门帖子
     */
    @Query("SELECT p FROM CommunityPost p WHERE p.status = 'NORMAL' " +
           "ORDER BY (p.likeCount + p.replyCount + p.viewCount) DESC")
    List<CommunityPost> findHotPosts(@Param("limit") int limit);
    
    /**
     * 获取最新帖子
     */
    @Query("SELECT p FROM CommunityPost p WHERE p.status = 'NORMAL' " +
           "ORDER BY p.createdAt DESC")
    List<CommunityPost> findRecentPosts(@Param("limit") int limit);
    
    /**
     * 获取发帖排行榜
     */
    @Query("SELECT new map(u.username as username, COUNT(p) as postCount) " +
           "FROM CommunityPost p JOIN User u ON p.userId = u.id " +
           "WHERE p.status = 'NORMAL' " +
           "GROUP BY p.userId, u.username " +
           "ORDER BY COUNT(p) DESC")
    List<Map<String, Object>> getTopPosters(@Param("limit") int limit);
    
    /**
     * 获取点赞排行榜
     */
    @Query("SELECT new map(u.username as username, SUM(p.likeCount) as totalLikes) " +
           "FROM CommunityPost p JOIN User u ON p.userId = u.id " +
           "WHERE p.status = 'NORMAL' " +
           "GROUP BY p.userId, u.username " +
           "ORDER BY SUM(p.likeCount) DESC")
    List<Map<String, Object>> getTopLikedUsers(@Param("limit") int limit);
}
