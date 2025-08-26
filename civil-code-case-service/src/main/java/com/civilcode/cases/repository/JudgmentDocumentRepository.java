package com.civilcode.cases.repository;

import com.civilcode.cases.entity.JudgmentDocument;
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
 * 裁判文书数据访问层 - 连接智慧与存储的桥梁
 * 
 * "数据如江河，仓储似大海，查询若明灯，照亮法理之路"
 */
@Repository
public interface JudgmentDocumentRepository extends JpaRepository<JudgmentDocument, Long> {
    
    /**
     * 根据案例ID查找文书 - 案例与文书的天然联系
     */
    Optional<JudgmentDocument> findByCaseId(Long caseId);
    
    /**
     * 根据案件编号查找文书 - 通过编号追溯正义轨迹
     */
    Optional<JudgmentDocument> findByCaseNumber(String caseNumber);
    
    /**
     * 根据文书状态查找 - 按处理阶段分类管理
     */
    List<JudgmentDocument> findByStatus(JudgmentDocument.DocumentStatus status);
    
    /**
     * 根据法院名称查找文书 - 按司法管辖区域检索
     */
    Page<JudgmentDocument> findByCourtNameContaining(String courtName, Pageable pageable);
    
    /**
     * 根据案件类型查找文书 - 按法律领域分类
     */
    Page<JudgmentDocument> findByCaseType(String caseType, Pageable pageable);
    
    /**
     * 根据审判程序查找文书 - 按审级分类
     */
    Page<JudgmentDocument> findByTrialProcedure(String trialProcedure, Pageable pageable);
    
    /**
     * 根据时间范围查找文书 - 按时间维度检索正义记录
     */
    @Query("SELECT jd FROM JudgmentDocument jd WHERE jd.judgmentDate BETWEEN :startDate AND :endDate")
    Page<JudgmentDocument> findByJudgmentDateBetween(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate,
        Pageable pageable
    );
    
    /**
     * 根据关键词搜索文书 - 在法律海洋中精准定位
     */
    @Query("SELECT jd FROM JudgmentDocument jd WHERE " +
           "jd.title LIKE %:keyword% OR " +
           "jd.judgmentReasoning LIKE %:keyword% OR " +
           "jd.judgmentResult LIKE %:keyword%")
    Page<JudgmentDocument> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 查找引用特定法条的文书 - 追踪法条的司法实践
     */
    @Query(value = "SELECT * FROM judgment_documents jd WHERE " +
                   "JSON_SEARCH(jd.cited_articles, 'one', :articleNumber) IS NOT NULL",
           nativeQuery = true)
    List<JudgmentDocument> findByCitedArticle(@Param("articleNumber") String articleNumber);
    
    /**
     * 查找高置信度的解析文书 - 筛选AI解析质量高的文书
     */
    @Query("SELECT jd FROM JudgmentDocument jd WHERE jd.parseConfidence >= :minConfidence")
    List<JudgmentDocument> findByHighConfidence(@Param("minConfidence") Double minConfidence);
    
    /**
     * 统计各状态文书数量 - 了解文书处理进度
     */
    @Query("SELECT jd.status, COUNT(jd) FROM JudgmentDocument jd GROUP BY jd.status")
    List<Object[]> countByStatus();
    
    /**
     * 统计各法院文书数量 - 了解案件分布情况
     */
    @Query("SELECT jd.courtName, COUNT(jd) FROM JudgmentDocument jd GROUP BY jd.courtName ORDER BY COUNT(jd) DESC")
    List<Object[]> countByCourt();
    
    /**
     * 统计各案件类型数量 - 了解案件类型分布
     */
    @Query("SELECT jd.caseType, COUNT(jd) FROM JudgmentDocument jd GROUP BY jd.caseType ORDER BY COUNT(jd) DESC")
    List<Object[]> countByCaseType();
    
    /**
     * 查找需要解析的文书 - 待AI处理的文书队列
     */
    @Query("SELECT jd FROM JudgmentDocument jd WHERE jd.status = 'RAW' ORDER BY jd.uploadTime ASC")
    List<JudgmentDocument> findPendingParsing(Pageable pageable);
    
    /**
     * 查找相似案例的文书 - 基于关键词相似度
     */
    @Query(value = "SELECT jd.* FROM judgment_documents jd WHERE " +
                   "MATCH(jd.title, jd.judgment_reasoning) AGAINST(:searchText IN NATURAL LANGUAGE MODE) " +
                   "AND jd.id != :excludeId ORDER BY " +
                   "MATCH(jd.title, jd.judgment_reasoning) AGAINST(:searchText IN NATURAL LANGUAGE MODE) DESC",
           nativeQuery = true)
    List<JudgmentDocument> findSimilarDocuments(
        @Param("searchText") String searchText,
        @Param("excludeId") Long excludeId,
        Pageable pageable
    );
    
    /**
     * 查找最近上传的文书 - 获取最新的司法动态
     */
    @Query("SELECT jd FROM JudgmentDocument jd ORDER BY jd.uploadTime DESC")
    List<JudgmentDocument> findRecentUploads(Pageable pageable);
    
    /**
     * 根据文件类型统计 - 了解文书格式分布
     */
    @Query("SELECT jd.fileType, COUNT(jd), AVG(jd.fileSize) FROM JudgmentDocument jd GROUP BY jd.fileType")
    List<Object[]> getFileTypeStatistics();
    
    /**
     * 查找解析失败的文书 - 需要人工干预的文书
     */
    @Query("SELECT jd FROM JudgmentDocument jd WHERE jd.status = 'PARSING' AND jd.parseTime < :timeThreshold")
    List<JudgmentDocument> findFailedParsing(@Param("timeThreshold") LocalDateTime timeThreshold);
}