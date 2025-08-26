package com.civilcode.learning.service.impl;

import com.civilcode.learning.dto.LearningRecordDto;
import com.civilcode.learning.service.LearningService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 学习服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LearningServiceImpl implements LearningService {

    // 模拟数据存储
    private final Map<Long, LearningRecordDto> recordStorage = new HashMap<>();
    private Long recordIdCounter = 1L;

    @Override
    public LearningRecordDto startLearning(Long userId, String contentType, Long contentId, String contentTitle) {
        LearningRecordDto record = new LearningRecordDto();
        record.setId(recordIdCounter++);
        record.setUserId(userId);
        record.setContentType(contentType);
        record.setContentId(contentId);
        record.setContentTitle(contentTitle);
        record.setStatus("IN_PROGRESS");
        record.setProgress(0);
        record.setStartTime(LocalDateTime.now());
        record.setStudyDuration(0);
        
        recordStorage.put(record.getId(), record);
        log.info("开始学习记录创建成功: {}", record.getId());
        return record;
    }

    @Override
    public LearningRecordDto updateProgress(Long recordId, Integer progress, Integer studyDuration, Map<String, Object> learningData) {
        LearningRecordDto record = recordStorage.get(recordId);
        if (record == null) {
            throw new RuntimeException("学习记录不存在");
        }
        
        record.setProgress(progress);
        record.setStudyDuration(studyDuration);
        record.setUpdateTime(LocalDateTime.now());
        
        log.info("学习进度更新成功: 记录ID={}, 进度={}", recordId, progress);
        return record;
    }

    @Override
    public LearningRecordDto completeLearning(Long recordId, Integer score, Double accuracy, String notes) {
        LearningRecordDto record = recordStorage.get(recordId);
        if (record == null) {
            throw new RuntimeException("学习记录不存在");
        }
        
        record.setStatus("COMPLETED");
        record.setProgress(100);
        record.setScore(score);
        record.setAccuracy(accuracy);
        record.setNotes(notes);
        record.setEndTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        
        log.info("学习完成: 记录ID={}, 得分={}", recordId, score);
        return record;
    }

    @Override
    public LearningRecordDto pauseLearning(Long recordId) {
        LearningRecordDto record = recordStorage.get(recordId);
        if (record == null) {
            throw new RuntimeException("学习记录不存在");
        }
        
        record.setStatus("PAUSED");
        record.setUpdateTime(LocalDateTime.now());
        
        log.info("学习已暂停: 记录ID={}", recordId);
        return record;
    }

    @Override
    public LearningRecordDto resumeLearning(Long recordId) {
        LearningRecordDto record = recordStorage.get(recordId);
        if (record == null) {
            throw new RuntimeException("学习记录不存在");
        }
        
        record.setStatus("IN_PROGRESS");
        record.setUpdateTime(LocalDateTime.now());
        
        log.info("学习已恢复: 记录ID={}", recordId);
        return record;
    }

    @Override
    public void abandonLearning(Long recordId) {
        LearningRecordDto record = recordStorage.get(recordId);
        if (record == null) {
            throw new RuntimeException("学习记录不存在");
        }
        
        record.setStatus("ABANDONED");
        record.setEndTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        
        log.info("学习已放弃: 记录ID={}", recordId);
    }

    @Override
    public Optional<LearningRecordDto> findById(Long recordId) {
        return Optional.ofNullable(recordStorage.get(recordId));
    }

    @Override
    public Page<LearningRecordDto> findByUserId(Long userId, Pageable pageable) {
        List<LearningRecordDto> userRecords = recordStorage.values().stream()
                .filter(record -> record.getUserId().equals(userId))
                .sorted((r1, r2) -> r2.getStartTime().compareTo(r1.getStartTime()))
                .toList();
        
        return new PageImpl<>(userRecords, pageable, userRecords.size());
    }

    @Override
    public List<LearningRecordDto> findByUserIdAndContentType(Long userId, String contentType) {
        return recordStorage.values().stream()
                .filter(record -> record.getUserId().equals(userId) && record.getContentType().equals(contentType))
                .sorted((r1, r2) -> r2.getStartTime().compareTo(r1.getStartTime()))
                .toList();
    }

    @Override
    public List<LearningRecordDto> findActiveByUserId(Long userId) {
        return recordStorage.values().stream()
                .filter(record -> record.getUserId().equals(userId) && "IN_PROGRESS".equals(record.getStatus()))
                .sorted((r1, r2) -> r2.getStartTime().compareTo(r1.getStartTime()))
                .toList();
    }

    @Override
    public List<LearningRecordDto> findCompletedByUserId(Long userId) {
        return recordStorage.values().stream()
                .filter(record -> record.getUserId().equals(userId) && "COMPLETED".equals(record.getStatus()))
                .sorted((r1, r2) -> r2.getEndTime().compareTo(r1.getEndTime()))
                .toList();
    }

    @Override
    public Map<String, Object> getUserLearningStatistics(Long userId) {
        List<LearningRecordDto> userRecords = recordStorage.values().stream()
                .filter(record -> record.getUserId().equals(userId))
                .toList();
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalRecords", userRecords.size());
        stats.put("completedRecords", userRecords.stream().filter(r -> "COMPLETED".equals(r.getStatus())).count());
        stats.put("totalStudyTime", userRecords.stream().mapToInt(r -> r.getStudyDuration() != null ? r.getStudyDuration() : 0).sum());
        stats.put("averageScore", userRecords.stream()
                .filter(r -> r.getScore() != null)
                .mapToInt(LearningRecordDto::getScore)
                .average().orElse(0.0));
        
        return stats;
    }

    @Override
    public Map<String, Object> getUserLearningOverview(Long userId) {
        Map<String, Object> overview = new HashMap<>();
        overview.put("statistics", getUserLearningStatistics(userId));
        overview.put("activeRecords", findActiveByUserId(userId));
        overview.put("recentCompleted", findCompletedByUserId(userId).stream().limit(5).toList());
        
        return overview;
    }

    @Override
    public Map<String, Object> getUserStudyTimeStatistics(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        List<LearningRecordDto> records = recordStorage.values().stream()
                .filter(record -> record.getUserId().equals(userId))
                .filter(record -> record.getStartTime().isAfter(startDate) && record.getStartTime().isBefore(endDate))
                .toList();
        
        Map<String, Object> timeStats = new HashMap<>();
        timeStats.put("totalTime", records.stream().mapToInt(r -> r.getStudyDuration() != null ? r.getStudyDuration() : 0).sum());
        timeStats.put("recordCount", records.size());
        timeStats.put("averageTime", records.isEmpty() ? 0 : records.stream().mapToInt(r -> r.getStudyDuration() != null ? r.getStudyDuration() : 0).average().orElse(0.0));
        
        return timeStats;
    }

    @Override
    public Map<String, Object> getUserScoreAnalysis(Long userId) {
        List<LearningRecordDto> completedRecords = recordStorage.values().stream()
                .filter(record -> record.getUserId().equals(userId) && "COMPLETED".equals(record.getStatus()) && record.getScore() != null)
                .toList();
        
        Map<String, Object> analysis = new HashMap<>();
        if (!completedRecords.isEmpty()) {
            analysis.put("averageScore", completedRecords.stream().mapToInt(LearningRecordDto::getScore).average().orElse(0.0));
            analysis.put("maxScore", completedRecords.stream().mapToInt(LearningRecordDto::getScore).max().orElse(0));
            analysis.put("minScore", completedRecords.stream().mapToInt(LearningRecordDto::getScore).min().orElse(0));
            analysis.put("totalCompleted", completedRecords.size());
        } else {
            analysis.put("averageScore", 0.0);
            analysis.put("maxScore", 0);
            analysis.put("minScore", 0);
            analysis.put("totalCompleted", 0);
        }
        
        return analysis;
    }

    @Override
    public List<String> getUserLearningRecommendations(Long userId) {
        List<String> recommendations = new ArrayList<>();
        
        Map<String, Object> stats = getUserLearningStatistics(userId);
        Double averageScore = (Double) stats.get("averageScore");
        
        if (averageScore < 60) {
            recommendations.add("建议加强基础知识学习，提高学习效果");
        } else if (averageScore < 80) {
            recommendations.add("学习进展良好，可以尝试更有挑战性的内容");
        } else {
            recommendations.add("学习成绩优秀，建议分享学习经验帮助他人");
        }
        
        recommendations.add("保持规律的学习习惯");
        recommendations.add("多做练习巩固知识点");
        
        return recommendations;
    }

    @Override
    public List<Map<String, Object>> getPopularContent(String contentType, int limit) {
        // 模拟热门内容
        List<Map<String, Object>> popularContent = new ArrayList<>();
        for (int i = 1; i <= limit; i++) {
            Map<String, Object> content = new HashMap<>();
            content.put("id", (long) i);
            content.put("title", contentType + "热门内容" + i);
            content.put("type", contentType);
            content.put("learnerCount", 100 - i);
            popularContent.add(content);
        }
        return popularContent;
    }

    @Override
    public List<Map<String, Object>> getLearningLeaderboard(String period, int limit) {
        // 模拟排行榜
        List<Map<String, Object>> leaderboard = new ArrayList<>();
        for (int i = 1; i <= limit; i++) {
            Map<String, Object> entry = new HashMap<>();
            entry.put("rank", i);
            entry.put("userId", (long) i);
            entry.put("username", "学习者" + i);
            entry.put("score", 100 - i);
            entry.put("studyTime", (100 - i) * 60);
            leaderboard.add(entry);
        }
        return leaderboard;
    }

    @Override
    public Page<LearningRecordDto> searchLearningRecords(String keyword, Pageable pageable) {
        List<LearningRecordDto> searchResults = recordStorage.values().stream()
                .filter(record -> record.getContentTitle() != null && record.getContentTitle().contains(keyword))
                .sorted((r1, r2) -> r2.getStartTime().compareTo(r1.getStartTime()))
                .toList();
        
        return new PageImpl<>(searchResults, pageable, searchResults.size());
    }

    @Override
    public byte[] exportLearningReport(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        // 模拟导出报告
        String report = "学习报告 - 用户ID: " + userId + "\n时间范围: " + startDate + " 至 " + endDate;
        return report.getBytes();
    }

    @Override
    public List<LearningRecordDto> batchImportRecords(List<LearningRecordDto> records) {
        List<LearningRecordDto> importedRecords = new ArrayList<>();
        for (LearningRecordDto record : records) {
            record.setId(recordIdCounter++);
            recordStorage.put(record.getId(), record);
            importedRecords.add(record);
        }
        return importedRecords;
    }

    @Override
    public void deleteLearningRecord(Long recordId) {
        recordStorage.remove(recordId);
        log.info("学习记录已删除: 记录ID={}", recordId);
    }

    @Override
    public Map<String, Object> getSystemLearningStatistics() {
        Map<String, Object> systemStats = new HashMap<>();
        systemStats.put("totalRecords", recordStorage.size());
        systemStats.put("totalUsers", recordStorage.values().stream().map(LearningRecordDto::getUserId).distinct().count());
        systemStats.put("completedRecords", recordStorage.values().stream().filter(r -> "COMPLETED".equals(r.getStatus())).count());
        systemStats.put("activeRecords", recordStorage.values().stream().filter(r -> "IN_PROGRESS".equals(r.getStatus())).count());
        
        return systemStats;
    }
}