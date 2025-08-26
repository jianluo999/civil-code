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
 * 如教育法般规范学习过程的每一个环节
 */
public interface LearningService {
    
    /**
     * 开始学习
     * 如入学注册，开启知识获取的旅程
     */
    LearningRecordDto startLearning(Long userId, String contentType, Long contentId, String contentTitle);
    
    /**
     * 更新学习进度
     * 如学习日志，记录知识积累的过程
     */
    LearningRecordDto updateProgress(Long recordId, Integer progress, Integer studyDuration, Map<String, Object> learningData);
    
    /**
     * 完成学习
     * 如毕业典礼，标志着学习阶段的完成
     */
    LearningRecordDto completeLearning(Long recordId, Integer score, Double accuracy, String notes);
    
    /**
     * 暂停学习
     * 如课间休息，暂时中断学习过程
     */
    LearningRecordDto pauseLearning(Long recordId);
    
    /**
     * 恢复学习
     * 如重新上课，继续中断的学习过程
     */
    LearningRecordDto resumeLearning(Long recordId);
    
    /**
     * 放弃学习
     * 如退学申请，终止学习过程
     */
    void abandonLearning(Long recordId);
    
    /**
     * 根据ID获取学习记录
     * 如查阅学籍档案
     */
    Optional<LearningRecordDto> findById(Long id);
    
    /**
     * 获取用户的学习记录
     * 如查看个人学习档案
     */
    Page<LearningRecordDto> findByUserId(Long userId, Pageable pageable);
    
    /**
     * 获取用户特定内容的学习记录
     * 如查看某门课程的学习情况
     */
    List<LearningRecordDto> findByUserIdAndContentType(Long userId, String contentType);
    
    /**
     * 获取用户正在进行的学习
     * 如查看当前课程表
     */
    List<LearningRecordDto> findActiveByUserId(Long userId);
    
    /**
     * 获取用户已完成的学习
     * 如查看毕业证书
     */
    List<LearningRecordDto> findCompletedByUserId(Long userId);
    
    /**
     * 获取用户学习统计
     * 如成绩单，展示学习成果
     */
    Map<String, Object> getUserLearningStatistics(Long userId);
    
    /**
     * 获取用户学习进度概览
     * 如学习仪表盘，一目了然的进度展示
     */
    Map<String, Object> getUserLearningOverview(Long userId);
    
    /**
     * 获取用户学习时长统计
     * 如学时统计，记录投入的时间
     */
    Map<String, Object> getUserStudyTimeStatistics(Long userId, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * 获取用户学习成绩分析
     * 如成绩分析报告，了解学习效果
     */
    Map<String, Object> getUserScoreAnalysis(Long userId);
    
    /**
     * 获取用户学习建议
     * 如学习指导，提供个性化建议
     */
    List<String> getUserLearningRecommendations(Long userId);
    
    /**
     * 获取热门学习内容
     * 如热门课程排行榜
     */
    List<Map<String, Object>> getPopularContent(String contentType, int limit);
    
    /**
     * 获取学习排行榜
     * 如学霸榜，激励学习积极性
     */
    List<Map<String, Object>> getLearningLeaderboard(String period, int limit);
    
    /**
     * 搜索学习记录
     * 如档案检索，快速找到相关记录
     */
    Page<LearningRecordDto> searchLearningRecords(String keyword, Pageable pageable);
    
    /**
     * 导出学习报告
     * 如学习证明，生成正式的学习报告
     */
    byte[] exportLearningReport(Long userId, LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * 批量导入学习记录
     * 如成绩录入，批量处理学习数据
     */
    List<LearningRecordDto> batchImportRecords(List<LearningRecordDto> records);
    
    /**
     * 删除学习记录
     * 如档案销毁，清除学习痕迹
     */
    void deleteLearningRecord(Long recordId);
    
    /**
     * 获取系统学习统计
     * 如教育统计，了解整体学习情况
     */
    Map<String, Object> getSystemLearningStatistics();
}