package com.civilcode.learning.service.impl;

import com.civilcode.learning.dto.LearningRecordDto;
import com.civilcode.learning.entity.LearningRecord;
import com.civilcode.learning.repository.LearningRecordRepository;
import com.civilcode.learning.service.LearningService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 学习服务实现类
 * 如教育管理系统，全面管理学习过程的每一个细节
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(rollbackFor = Exception.class)
public class LearningServiceImpl implements LearningService {
    
    private final LearningRecordRepository learningRecordRepository;
    
    @Override
    public LearningRecordDto startLearning(Long userId, String contentType, Long contentId, String contentTitle) {
        log.info("开始学习: 用户ID={}, 内容类型={}, 内容ID={}", userId, contentType, contentId);
        
        // 检查是否已有进行中的学习记录
        Optional<LearningRecord> existingRecord = learningRecordRepository
            .findActiveByUserIdAndContent(userId, contentType, contentId);
        
        if (existingRecord.isPresent()) {
            log.info("发现已存在的学习记录，继续之前的学习: {}", existingRecord.get().getId());
            return convertToDto(existingRecord.get());
        }
        
        // 创建新的学习记录
        LearningRecord record = new LearningRecord();
        record.setUserId(userId);
        record.setContentType(contentType);
        record.setContentId(contentId);
        record.setContentTitle(contentTitle);
        record.setLearningStatus(LearningRecord.LearningStatus.IN_PROGRESS);
        record.setProgress(0);
        record.setStudyDuration(0);
        record.setScore(0);
        record.setAccuracy(0.0);
        record.setStartTime(LocalDateTime.now());
        record.setLearningData(new HashMap<>());
        
        LearningRecord savedRecord = learningRecordRepository.save(record);
        log.info("学习记录创建成功: ID={}", savedRecord.getId());
        
        return convertToDto(savedRecord);
    }
    
    @Override
    public LearningRecordDto updateProgress(Long recordId, Integer progress, Integer studyDuration, Map<String, Object> learningData) {
        log.info("更新学习进度: 记录ID={}, 进度={}, 学习时长={}", recordId, progress, studyDuration);
        
        LearningRecord record = learningRecordRepository.findById(recordId)
            .orElseThrow(() -> new RuntimeException("学习记录不存在"));
        
        // 更新进度信息
        record.setProgress(progress);
        record.setStudyDuration(record.getStudyDuration() + studyDuration);
        
        // 合并学习数据
        if (learningData != null && !learningData.isEmpty()) {
            Map<String, Object> currentData = record.getLearningData();
            if (currentData == null) {
                currentData = new HashMap<>();
            }
            currentData.putAll(learningData);
            record.setLearningData(currentData);
        }
        
        // 如果进度达到100%，自动标记为已完成
        if (progress >= 100) {
            record.setLearningStatus(LearningRecord.LearningStatus.COMPLETED);
            record.setCompletedTime(LocalDateTime.now());
        }
        
        LearningRecord savedRecord = learningRecordRepository.save(record);
        log.info("学习进度更新成功: ID={}, 新进度={}", recordId, progress);
        
        return convertToDto(savedRecord);
    }
    
    @Override
    public LearningRecordDto completeLearning(Long recordId, Integer score, Double accuracy, String notes) {
        log.info("完成学习: 记录ID={}, 得分={}, 正确率={}", recordId, score, accuracy);
        
        LearningRecord record = learningRecordRepository.findById(recordId)
            .orElseThrow(() -> new RuntimeException("学习记录不存在"));
        
        // 更新完成信息
        record.setLearningStatus(LearningRecord.LearningStatus.COMPLETED);
        record.setProgress(100);
        record.setScore(score);
        record.setAccuracy(accuracy);
        record.setNotes(notes);
        record.setCompletedTime(LocalDateTime.now());
        
        LearningRecord savedRecord = learningRecordRepository.save(record);
        log.info("学习完成: ID={}, 最终得分={}", recordId, score);
        
        return convertToDto(savedRecord);
    }
    
    @Override
    public LearningRecordDto pauseLearning(Long recordId) {
        log.info("暂停学习: 记录ID={}", recordId);
        
        LearningRecord record = learningRecordRepository.findById(recordId)
            .orElseThrow(() -> new RuntimeException("学习记录不存在"));
        
        record.setLearningStatus(LearningRecord.LearningStatus.PAUSED);
        
        LearningRecord savedRecord = learningRecordRepository.save(record);
        log.info("学习已暂停: ID={}", recordId);
        
        return convertToDto(savedRecord);
    }
    
    @Override
    public LearningRecordDto resumeLearning(Long recordId) {
        log.info("恢复学习: 记录ID={}", recordId);
        
        LearningRecord record = learningRecordRepository.findById(recordId)
            .orElseThrow(() -> new RuntimeException("学习记录不存在"));
        
        record.setLearningStatus(LearningRecord.LearningStatus.IN_PROGRESS);
        
        LearningRecord savedRecord = learningRecordRepository.save(record);
        log.info("学习已恢复: ID={}", recordId);
        
        return convertToDto(savedRecord);
    }
    
    @Override
    public void abandonLearning(Long recordId) {
        log.info("放弃学习: 记录ID={}", recordId);
        
        LearningRecord record = learningRecordRepository.findById(recordId)
            .orElseThrow(() -> new RuntimeException("学习记录不存在"));
        
        record.setLearningStatus(LearningRecord.LearningStatus.ABANDONED);
        
        learningRecordRepository.save(record);
        log.info("学习已放弃: ID={}", recordId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<LearningRecordDto> findById(Long id) {
        return learningRecordRepository.findById(id)
            .map(this::convertToDto);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<LearningRecordDto> findByUserId(Long userId, Pageable pageable) {
        return learningRecordRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
            .map(this::convertToDto);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LearningRecordDto> findByUserIdAndContentType(Long userId, String contentType) {
        return learningRecordRepository.findByUserIdAndContentType(userId, contentType)
            .stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LearningRecordDto> findActiveByUserId(Long userId) {
        return learningRecordRepository.findActiveByUserId(userId)
            .stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<LearningRecordDto> findCompletedByUserId(Long userId) {
        return learningRecordRepository.findCompletedByUserId(userId)
            .stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getUserLearningStatistics(Long userId) {
        log.info("获取用户学习统计: 用户ID={}", userId);
        
        Map<String, Object> statistics = new HashMap<>();
        
        // 基础统计
        long totalRecords = learningRecordRepository.countByUserId(userId);
        long completedRecords = learningRecordRepository.countCompletedByUserId(userId);
        long inProgressRecords = learningRecordRepository.countInProgressByUserId(userId);
        
        statistics.put("totalRecords", totalRecords);
        statistics.put("completedRecords", completedRecords);
        statistics.put("inProgressRecords", inProgressRecords);
        statistics.put("completionRate", totalRecords > 0 ? (double) completedRecords / totalRecords * 100 : 0);
        
        // 学习时长统计
        Integer totalStudyTime = learningRecordRepository.sumStudyDurationByUserId(userId);
        statistics.put("totalStudyTime", totalStudyTime != null ? totalStudyTime : 0);
        
        // 平均得分
        Double averageScore = learningRecordRepository.averageScoreByUserId(userId);
        statistics.put("averageScore", averageScore != null ? averageScore : 0);
        
        // 最高得分
        Integer maxScore = learningRecordRepository.maxScoreByUserId(userId);
        statistics.put("maxScore", maxScore != null ? maxScore : 0);
        
        return statistics;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getUserLearningOverview(Long userId) {
        log.info("获取用户学习概览: 用户ID={}", userId);
        
        Map<String, Object> overview = new HashMap<>();
        
        // 获取基础统计
        Map<String, Object> statistics = getUserLearningStatistics(userId);
        overview.putAll(statistics);
        
        // 最近学习记录
        List<LearningRecord> recentRecords = learningRecordRepository
            .findTop5ByUserIdOrderByUpdatedAtDesc(userId);
        overview.put("recentRecords", recentRecords.stream()
            .map(this::convertToDto)
            .collect(Collectors.toList()));
        
        // 学习内容类型分布
        List<Object[]> contentTypeStats = learningRecordRepository.countByUserIdGroupByContentType(userId);
        Map<String, Long> contentTypeDistribution = contentTypeStats.stream()
            .collect(Collectors.toMap(
                arr -> (String) arr[0],
                arr -> (Long) arr[1]
            ));
        overview.put("contentTypeDistribution", contentTypeDistribution);
        
        return overview;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getUserStudyTimeStatistics(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        log.info("获取用户学习时长统计: 用户ID={}, 开始日期={}, 结束日期={}", userId, startDate, endDate);
        
        Map<String, Object> timeStats = new HashMap<>();
        
        // 指定时间段内的学习时长
        Integer periodStudyTime = learningRecordRepository
            .sumStudyDurationByUserIdAndPeriod(userId, startDate, endDate);
        timeStats.put("periodStudyTime", periodStudyTime != null ? periodStudyTime : 0);
        
        // 每日学习时长分布
        List<Object[]> dailyStats = learningRecordRepository
            .getDailyStudyTimeByUserIdAndPeriod(userId, startDate, endDate);
        Map<String, Integer> dailyDistribution = dailyStats.stream()
            .collect(Collectors.toMap(
                arr -> arr[0].toString(),
                arr -> ((Number) arr[1]).intValue()
            ));
        timeStats.put("dailyDistribution", dailyDistribution);
        
        return timeStats;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getUserScoreAnalysis(Long userId) {
        log.info("获取用户成绩分析: 用户ID={}", userId);
        
        Map<String, Object> scoreAnalysis = new HashMap<>();
        
        // 成绩分布
        List<Object[]> scoreDistribution = learningRecordRepository.getScoreDistributionByUserId(userId);
        Map<String, Long> distribution = scoreDistribution.stream()
            .collect(Collectors.toMap(
                arr -> arr[0].toString(),
                arr -> (Long) arr[1]
            ));
        scoreAnalysis.put("scoreDistribution", distribution);
        
        // 成绩趋势（最近10次学习）
        List<LearningRecord> recentScores = learningRecordRepository
            .findTop10CompletedByUserIdOrderByCompletedTimeDesc(userId);
        List<Map<String, Object>> scoreTrend = recentScores.stream()
            .map(record -> {
                Map<String, Object> point = new HashMap<>();
                point.put("date", record.getCompletedTime());
                point.put("score", record.getScore());
                point.put("contentTitle", record.getContentTitle());
                return point;
            })
            .collect(Collectors.toList());
        scoreAnalysis.put("scoreTrend", scoreTrend);
        
        return scoreAnalysis;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<String> getUserLearningRecommendations(Long userId) {
        log.info("获取用户学习建议: 用户ID={}", userId);
        
        List<String> recommendations = new ArrayList<>();
        
        // 获取用户统计信息
        Map<String, Object> stats = getUserLearningStatistics(userId);
        double completionRate = (Double) stats.get("completionRate");
        double averageScore = (Double) stats.get("averageScore");
        
        // 基于完成率的建议
        if (completionRate < 50) {
            recommendations.add("建议制定学习计划，提高学习完成率");
        } else if (completionRate > 80) {
            recommendations.add("学习完成率很高，继续保持良好的学习习惯");
        }
        
        // 基于平均分的建议
        if (averageScore < 60) {
            recommendations.add("建议加强基础知识学习，提高学习质量");
        } else if (averageScore > 85) {
            recommendations.add("学习成绩优秀，可以尝试更有挑战性的内容");
        }
        
        // 基于学习活跃度的建议
        List<LearningRecord> recentRecords = learningRecordRepository
            .findByUserIdAndCreatedAtAfter(userId, LocalDateTime.now().minusDays(7));
        if (recentRecords.isEmpty()) {
            recommendations.add("最近一周没有学习记录，建议保持学习的连续性");
        }
        
        return recommendations;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getPopularContent(String contentType, int limit) {
        log.info("获取热门学习内容: 内容类型={}, 限制数量={}", contentType, limit);
        
        List<Object[]> popularContent = learningRecordRepository
            .findPopularContentByType(contentType, limit);
        
        return popularContent.stream()
            .map(arr -> {
                Map<String, Object> content = new HashMap<>();
                content.put("contentId", arr[0]);
                content.put("contentTitle", arr[1]);
                content.put("learnerCount", arr[2]);
                content.put("averageScore", arr[3]);
                return content;
            })
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getLearningLeaderboard(String period, int limit) {
        log.info("获取学习排行榜: 周期={}, 限制数量={}", period, limit);
        
        LocalDateTime startDate = calculatePeriodStartDate(period);
        List<Object[]> leaderboard = learningRecordRepository
            .getLearningLeaderboard(startDate, limit);
        
        return leaderboard.stream()
            .map(arr -> {
                Map<String, Object> entry = new HashMap<>();
                entry.put("userId", arr[0]);
                entry.put("totalStudyTime", arr[1]);
                entry.put("completedCount", arr[2]);
                entry.put("averageScore", arr[3]);
                return entry;
            })
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<LearningRecordDto> searchLearningRecords(String keyword, Pageable pageable) {
        return learningRecordRepository.searchByKeyword(keyword, pageable)
            .map(this::convertToDto);
    }
    
    @Override
    @Transactional(readOnly = true)
    public byte[] exportLearningReport(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        log.info("导出学习报告: 用户ID={}, 开始日期={}, 结束日期={}", userId, startDate, endDate);
        
        // TODO: 实现学习报告导出功能
        // 这里应该生成PDF或Excel格式的学习报告
        return new byte[0];
    }
    
    @Override
    public List<LearningRecordDto> batchImportRecords(List<LearningRecordDto> records) {
        log.info("批量导入学习记录: 数量={}", records.size());
        
        List<LearningRecord> entities = records.stream()
            .map(this::convertToEntity)
            .collect(Collectors.toList());
        
        List<LearningRecord> savedRecords = learningRecordRepository.saveAll(entities);
        
        return savedRecords.stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }
    
    @Override
    public void deleteLearningRecord(Long recordId) {
        log.info("删除学习记录: ID={}", recordId);
        
        if (!learningRecordRepository.existsById(recordId)) {
            throw new RuntimeException("学习记录不存在");
        }
        
        learningRecordRepository.deleteById(recordId);
        log.info("学习记录删除成功: ID={}", recordId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getSystemLearningStatistics() {
        log.info("获取系统学习统计");
        
        Map<String, Object> systemStats = new HashMap<>();
        
        // 总体统计
        long totalRecords = learningRecordRepository.count();
        long totalUsers = learningRecordRepository.countDistinctUsers();
        long completedRecords = learningRecordRepository.countByLearningStatus(LearningRecord.LearningStatus.COMPLETED);
        
        systemStats.put("totalRecords", totalRecords);
        systemStats.put("totalUsers", totalUsers);
        systemStats.put("completedRecords", completedRecords);
        systemStats.put("systemCompletionRate", totalRecords > 0 ? (double) completedRecords / totalRecords * 100 : 0);
        
        // 内容类型分布
        List<Object[]> contentTypeStats = learningRecordRepository.countGroupByContentType();
        Map<String, Long> contentTypeDistribution = contentTypeStats.stream()
            .collect(Collectors.toMap(
                arr -> (String) arr[0],
                arr -> (Long) arr[1]
            ));
        systemStats.put("contentTypeDistribution", contentTypeDistribution);
        
        return systemStats;
    }
    
    /**
     * 转换实体为DTO
     */
    private LearningRecordDto convertToDto(LearningRecord record) {
        LearningRecordDto dto = new LearningRecordDto();
        dto.setId(record.getId());
        dto.setUserId(record.getUserId());
        dto.setContentType(record.getContentType());
        dto.setContentId(record.getContentId());
        dto.setContentTitle(record.getContentTitle());
        dto.setLearningStatus(record.getLearningStatus().name());
        dto.setProgress(record.getProgress());
        dto.setStudyDuration(record.getStudyDuration());
        dto.setScore(record.getScore());
        dto.setAccuracy(record.getAccuracy());
        dto.setNotes(record.getNotes());
        dto.setTags(record.getTags());
        dto.setLearningData(record.getLearningData());
        dto.setStartTime(record.getStartTime());
        dto.setCompletedTime(record.getCompletedTime());
        dto.setCreatedAt(record.getCreatedAt());
        dto.setUpdatedAt(record.getUpdatedAt());
        return dto;
    }
    
    /**
     * 转换DTO为实体
     */
    private LearningRecord convertToEntity(LearningRecordDto dto) {
        LearningRecord record = new LearningRecord();
        record.setUserId(dto.getUserId());
        record.setContentType(dto.getContentType());
        record.setContentId(dto.getContentId());
        record.setContentTitle(dto.getContentTitle());
        record.setLearningStatus(LearningRecord.LearningStatus.valueOf(dto.getLearningStatus()));
        record.setProgress(dto.getProgress());
        record.setStudyDuration(dto.getStudyDuration());
        record.setScore(dto.getScore());
        record.setAccuracy(dto.getAccuracy());
        record.setNotes(dto.getNotes());
        record.setTags(dto.getTags());
        record.setLearningData(dto.getLearningData());
        record.setStartTime(dto.getStartTime());
        record.setCompletedTime(dto.getCompletedTime());
        return record;
    }
    
    /**
     * 计算周期开始日期
     */
    private LocalDateTime calculatePeriodStartDate(String period) {
        LocalDateTime now = LocalDateTime.now();
        switch (period.toLowerCase()) {
            case "day":
                return now.minusDays(1);
            case "week":
                return now.minusDays(7);
            case "month":
                return now.minusMonths(1);
            case "year":
                return now.minusYears(1);
            default:
                return now.minusDays(7); // 默认一周
        }
    }
}