package com.civilcode.user.repository;

import com.civilcode.user.entity.CommunityReply;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * 社区回复数据访问接口 - 智慧延续的数据守护者
 */
@Repository
public interface CommunityReplyRepository extends JpaRepository<CommunityReply, Long> {
    
    /**
     * 根据帖子ID查找回复
     */
    Page<CommunityReply> findByPostIdAndStatusOrderByCreatedAtAsc(
        Long postId, 
        CommunityReply.ReplyStatus status, 
        Pageable pageable);
    
    /**
     * 统计用户回复数
     */
    long countByUserId(Long userId);
    
    /**
     * 统计用户最佳答案数
     */
    long countByUserIdAndIsBestAnswer(Long userId, Boolean isBestAnswer);
    
    /**
     * 统计用户最佳答案数（简化方法）
     */
    default long countBestAnswersByUserId(Long userId) {
        return countByUserIdAndIsBestAnswer(userId, true);
    }
    
    /**
     * 获取回复排行榜
     */
    @Query("SELECT new map(u.username as username, COUNT(r) as replyCount) " +
           "FROM CommunityReply r JOIN User u ON r.userId = u.id " +
           "WHERE r.status = 'NORMAL' " +
           "GROUP BY r.userId, u.username " +
           "ORDER BY COUNT(r) DESC")
    List<Map<String, Object>> getTopRepliers(@Param("limit") int limit);
}
