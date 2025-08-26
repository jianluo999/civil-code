package com.civilcode.learning.repository;

import com.civilcode.learning.entity.LearningRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 学习记录数据访问接口
 * 如成长档案管理员，细心记录每一次法律学习的足迹
 */
@Repository
public interface LearningRecordRepository extends JpaRepository<LearningRecord, Long> {
    
    /**
     * 根据用户ID查找学习记录（按创建时间倒序）
     */
    Page<LearningRecord> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    
    /**
     * 根据用户ID和内容类型查找学习记录
     */
    List<LearningRecord> findByUserIdAndContentType(Long userId, String contentType);
    
    /**
     * 查找用户正在进行的学习记录
     */
    @Query("SELECT lr FROM LearningRecord lr WHERE lr.userId = :userId AND lr.learningStatus = 'IN_PROGRESS'")
    List<LearningRecord> findActiveByUserId(@Param("userId") Long userId);
    
    /**
     * 查找用户已完成的学习记录
     */
    @Query("SELECT lr FROM LearningRecord lr WHERE lr.userId = :userId AND lr.learningStatus = 'COMPLETED'")
    List<LearningRecord> findCompletedByUserId(@Param("userId") Long userId);
    
    /**
     * 查找用户特定内容的活跃学习记录
     */
    @Query("SELECT lr FROM LearningRecord lr WHERE lr.userId = :userId AND lr.contentType = :contentType AND lr.contentId = :contentId AND lr.learningStatus = 'IN_PROGRESS'")
    Optional<LearningRecord> findActiveByUserIdAndContent(@Param("userId") Long userId, @Param("contentType") String contentType, @Param("contentId") Long contentId);
    
    /**
     * 统计用户学习记录总数
     */
    long countByUserId(Long userId);
    
    /**
     * 统计用户已完成的学习记录数
     */
    @Query("SELECT COUNT(lr) FROM LearningRecord lr WHERE lr.userId = :userId AND lr.learningStatus = 'COMPLETED'")
    long countCompletedByUserId(@Param("userId") Long userId);
    
    /**
     * 统计用户进行中的学习记录数
     */
    @Query("SELECT COUNT(lr) FROM LearningRecord lr WHERE lr.userId = :userId AND lr.learningStatus = 'IN_PROGRESS'")
    long countInProgressByUserId(@Param("userId") Long userId);
    
    /**
     * 计算用户总学习时长
     */
    @Query("SELECT SUM(lr.studyDuration) FROM LearningRecord lr WHERE lr.userId = :userId")
    Integer sumStudyDurationByUserId(@Param("userId") Long userId);
    
    /**
     * 计算用户平均得分
     */
    @Query("SELECT AVG(lr.score) FROM LearningRecord lr WHERE lr.userId = :userId AND lr.score IS NOT NULL")
    Double averageScoreByUserId(@Param("userId") Long userId);
    
    /**
     * 获取用户最高得分
     */
    @Query("SELECT MAX(lr.score) FROM LearningRecord lr WHERE lr.userId = :userId")
    Integer maxScoreByUserId(@Param("userId") Long userId);
    
    /**
     * 获取用户最近的学习记录（前5条）
     */
    List<LearningRecord> findTop5ByUserIdOrderByUpdatedAtDesc(Long userId);
    
    /**
     * 按内容类型统计用户学习记录数
     */
    @Query("SELECT lr.contentType, COUNT(lr) FROM LearningRecord lr WHERE lr.userId = :userId GROUP BY lr.contentType")
    List<Object[]> countByUserIdGroupByContentType(@Param("userId") Long userId);
    
    /**
     * 计算指定时间段内的学习时长
     */
    @Query("SELECT SUM(lr.studyDuration) FROM LearningRecord lr WHERE lr.userId = :userId AND lr.createdAt BETWEEN :startDate AND :endDate")
    Integer sumStudyDurationByUserIdAndPeriod(@Param("userId") Long userId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    /**
     * 获取每日学习时长统计
     */
    @Query("SELECT DATE(lr.createdAt), SUM(lr.studyDuration) FROM LearningRecord lr WHERE lr.userId = :userId AND lr.createdAt BETWEEN :startDate AND :endDate GROUP BY DATE(lr.createdAt)")
    List<Object[]> getDailyStudyTimeByUserIdAndPeriod(@Param("userId") Long userId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    /**
     * 获取用户成绩分布统计
     */
    @Query("SELECT CASE WHEN lr.score >= 90 THEN 'A' WHEN lr.score >= 80 THEN 'B' WHEN lr.score >= 70 THEN 'C' WHEN lr.score >= 60 THEN 'D' ELSE 'F' END, COUNT(lr) FROM LearningRecord lr WHERE lr.userId = :userId AND lr.score IS NOT NULL GROUP BY CASE WHEN lr.score >= 90 THEN 'A' WHEN lr.score >= 80 THEN 'B' WHEN lr.score >= 70 THEN 'C' WHEN lr.score >= 60 THEN 'D' ELSE 'F' END")
    List<Object[]> getScoreDistributionByUserId(@Param("userId") Long userId);
    
    /**
     * 获取用户最近完成的学习记录（前10条）
     */
    @Query("SELECT lr FROM LearningRecord lr WHERE lr.userId = :userId AND lr.learningStatus = 'COMPLETED' ORDER BY lr.completedTime DESC")
    List<LearningRecord> findTop10CompletedByUserIdOrderByCompletedTimeDesc(@Param("userId") Long userId);
    
    /**
     * 查找用户指定时间后的学习记录
     */
    List<LearningRecord> findByUserIdAndCreatedAtAfter(Long userId, LocalDateTime after);
    
    /**
     * 查找热门学习内容
     */
    @Query("SELECT lr.contentId, lr.contentTitle, COUNT(lr), AVG(lr.score) FROM LearningRecord lr WHERE lr.contentType = :contentType GROUP BY lr.contentId, lr.contentTitle ORDER BY COUNT(lr) DESC")
    List<Object[]> findPopularContentByType(@Param("contentType") String contentType, Pageable pageable);
    
    /**
     * 获取学习排行榜
     */
    @Query("SELECT lr.userId, SUM(lr.studyDuration), COUNT(lr), AVG(lr.score) FROM LearningRecord lr WHERE lr.createdAt >= :startDate GROUP BY lr.userId ORDER BY SUM(lr.studyDuration) DESC")
    List<Object[]> getLearningLeaderboard(@Param("startDate") LocalDateTime startDate, Pageable pageable);
    
    /**
     * 根据关键词搜索学习记录
     */
    @Query("SELECT lr FROM LearningRecord lr WHERE lr.contentTitle LIKE %:keyword% OR lr.notes LIKE %:keyword%")
    Page<LearningRecord> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 统计不同学习状态的记录数量
     */
    long countByLearningStatus(LearningRecord.LearningStatus learningStatus);
    
    /**
     * 统计系统中不同用户的数量
     */
    @Query("SELECT COUNT(DISTINCT lr.userId) FROM LearningRecord lr")
    long countDistinctUsers();
    
    /**
     * 按内容类型统计记录数量
     */
    @Query("SELECT lr.contentType, COUNT(lr) FROM LearningRecord lr GROUP BY lr.contentType")
    List<Object[]> countGroupByContentType();
}