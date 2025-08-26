package com.civilcode.learning.service;

import com.civilcode.learning.dto.LearningRecordDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 学习服务接口
 */
public interface LearningService {
    
    /**
     * 开始学习
     */
    LearningRecordDto startLearning(Long userId, String contentType, Long contentId, String contentTitle);
    
    /**
     * 更新学习进度
     */
    LearningRecordDto updateProgress(Long recordId, Integer progress, Integer studyDuration, Map<String, Object> learningData);
    
    /**
     * 完成学习
     */
    LearningRecordDto completeLearning(Long recordId, Integer score, Double accuracy, String notes);
    
    /**
     * 暂停学习
     */
    LearningRecordDto pauseLearning(Long recordId);
    
    /**
     * 恢复学习
     */
    LearningRecordDto resumeLearning(Long recordId);
    
    /**
     * 放弃学习
     */
    void abandonLearning(Long recordId);
    
    /**
     * 根据ID查找学习记录
     */
    Optional<LearningRecordDto> findById(Long recordId);
    
    /**
     * 获取用户学习记录
     */
    Page<LearningRecordDto> findByUserId(Long userId, Pageable pageable);
    
    /**
     * 获取用户特定内容类型的学习记录
     */
    List<LearningRecordDto> findByUserIdAndContentType(Long userId, String contentType);
    
    /**
     * 获取用户正在进行的学习
     */
    List<LearningRecordDto> findActiveByUserId(Long userId);
    
    /**
     * 获取用户已完成的学习
     */
    List<LearningRecordDto> findCompletedByUserId(Long userId);
    
    /**
     * 获取用户学习统计
     */
    Map<String, Object> getUserLearningStatistics(Long userId);
    
    /**
     * 获取用户学习概览
     */
    Map<String, Object> getUserLearningOverview(Long userId);
    
    /**
     * 获取用户学习时长统计
     */
    Map<String, Object> getUserStudyTimeStatistics(Long userId, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * 获取用户成绩分析
     */
    Map<String, Object> getUserScoreAnalysis(Long userId);
    
    /**
     * 获取用户学习建议
     */
    List<String> getUserLearningRecommendations(Long userId);
    
    /**
     * 获取热门学习内容
     */
    List<Map<String, Object>> getPopularContent(String contentType, int limit);
    
    /**
     * 获取学习排行榜
     */
    List<Map<String, Object>> getLearningLeaderboard(String period, int limit);
    
    /**
     * 搜索学习记录
     */
    Page<LearningRecordDto> searchLearningRecords(String keyword, Pageable pageable);
    
    /**
     * 导出学习报告
     */
    byte[] exportLearningReport(Long userId, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * 批量导入学习记录
     */
    List<LearningRecordDto> batchImportRecords(List<LearningRecordDto> records);
    
    /**
     * 删除学习记录
     */
    void deleteLearningRecord(Long recordId);
    
    /**
     * 获取系统学习统计
     */
    Map<String, Object> getSystemLearningStatistics();
}