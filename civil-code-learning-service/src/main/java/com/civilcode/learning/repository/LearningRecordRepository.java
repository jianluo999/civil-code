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

/**
 * 学习记录Repository
 */
@Repository
public interface LearningRecordRepository extends JpaRepository<LearningRecord, Long> {
    
    /**
     * 根据用户ID查找学习记录
     */
    Page<LearningRecord> findByUserIdOrderByStartTimeDesc(Long userId, Pageable pageable);
    
    /**
     * 根据用户ID和内容类型查找学习记录
     */
    List<LearningRecord> findByUserIdAndContentTypeOrderByStartTimeDesc(Long userId, String contentType);
    
    /**
     * 根据用户ID和状态查找学习记录
     */
    List<LearningRecord> findByUserIdAndLearningStatusOrderByStartTimeDesc(Long userId, LearningRecord.LearningStatus learningStatus);
    
    /**
     * 统计用户学习记录数量
     */
    long countByUserId(Long userId);
    
    /**
     * 统计用户已完成的学习记录数量
     */
    long countByUserIdAndLearningStatus(Long userId, LearningRecord.LearningStatus learningStatus);
    
    /**
     * 计算用户总学习时长
     */
    @Query("SELECT COALESCE(SUM(lr.studyDuration), 0) FROM LearningRecord lr WHERE lr.userId = :userId")
    Integer sumStudyDurationByUserId(@Param("userId") Long userId);
    
    /**
     * 获取用户平均分数
     */
    @Query("SELECT AVG(lr.score) FROM LearningRecord lr WHERE lr.userId = :userId AND lr.score IS NOT NULL")
    Double getAverageScoreByUserId(@Param("userId") Long userId);
    
    /**
     * 根据时间范围查找学习记录
     */
    List<LearningRecord> findByUserIdAndStartTimeBetween(Long userId, LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 根据关键词搜索学习记录
     */
    @Query("SELECT lr FROM LearningRecord lr WHERE lr.contentTitle LIKE %:keyword%")
    Page<LearningRecord> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
}