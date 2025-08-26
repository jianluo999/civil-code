package com.civilcode.legal.repository;

import com.civilcode.legal.entity.LegalDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 法律文书数据访问层 - 程序正义的文档守护者
 * 
 * "文书如桥梁，连接当事人与法官；数据似明镜，映照程序的每一个细节"
 */
@Repository
public interface LegalDocumentRepository extends JpaRepository<LegalDocument, Long> {
    
    /**
     * 根据诉讼流程ID查找所有相关文书
     */
    List<LegalDocument> findByLitigationIdOrderByCreatedAtDesc(Long litigationId);
    
    /**
     * 根据文书类型查找文书
     */
    Page<LegalDocument> findByDocumentType(LegalDocument.DocumentType documentType, Pageable pageable);
    
    /**
     * 根据文书状态查找文书
     */
    List<LegalDocument> findByStatus(LegalDocument.DocumentStatus status);
    
    /**
     * 根据创建者角色查找文书
     */
    List<LegalDocument> findByCreatorRole(LegalDocument.ParticipantRole creatorRole);
    
    /**
     * 查找待审核的文书 - 需要法官处理的文件
     */
    @Query("SELECT ld FROM LegalDocument ld WHERE ld.status = 'SUBMITTED' " +
           "ORDER BY ld.submitTime ASC")
    List<LegalDocument> findPendingReview();
    
    /**
     * 根据诉讼ID和文书类型查找特定文书
     */
    List<LegalDocument> findByLitigationIdAndDocumentType(
        Long litigationId, LegalDocument.DocumentType documentType);
    
    /**
     * 查找指定时间范围内提交的文书
     */
    @Query("SELECT ld FROM LegalDocument ld WHERE ld.submitTime BETWEEN :startTime AND :endTime")
    List<LegalDocument> findBySubmitTimeRange(
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime);
    
    /**
     * 统计各文书类型的数量
     */
    @Query("SELECT ld.documentType, COUNT(ld) FROM LegalDocument ld " +
           "GROUP BY ld.documentType ORDER BY COUNT(ld) DESC")
    List<Object[]> countByDocumentType();
    
    /**
     * 统计各状态文书的数量
     */
    @Query("SELECT ld.status, COUNT(ld) FROM LegalDocument ld " +
           "GROUP BY ld.status")
    List<Object[]> countByStatus();
    
    /**
     * 查找最近创建的文书
     */
    @Query("SELECT ld FROM LegalDocument ld ORDER BY ld.createdAt DESC")
    List<LegalDocument> findRecentDocuments(Pageable pageable);
    
    /**
     * 根据标题关键词搜索文书
     */
    @Query("SELECT ld FROM LegalDocument ld WHERE ld.title LIKE %:keyword%")
    Page<LegalDocument> searchByTitle(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 根据内容关键词搜索文书
     */
    @Query("SELECT ld FROM LegalDocument ld WHERE ld.content LIKE %:keyword%")
    Page<LegalDocument> searchByContent(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 查找已审核通过的文书
     */
    @Query("SELECT ld FROM LegalDocument ld WHERE ld.status = 'APPROVED' " +
           "ORDER BY ld.reviewTime DESC")
    List<LegalDocument> findApprovedDocuments();
    
    /**
     * 查找被驳回的文书及原因
     */
    @Query("SELECT ld FROM LegalDocument ld WHERE ld.status = 'REJECTED' " +
           "AND ld.reviewComments IS NOT NULL")
    List<LegalDocument> findRejectedDocumentsWithComments();
    
    /**
     * 根据模板ID查找使用该模板的文书
     */
    List<LegalDocument> findByTemplateId(Long templateId);
    
    /**
     * 查找大文件文书 - 超过指定大小的文书
     */
    @Query("SELECT ld FROM LegalDocument ld WHERE ld.fileSize > :sizeThreshold")
    List<LegalDocument> findLargeDocuments(@Param("sizeThreshold") Long sizeThreshold);
    
    /**
     * 查找长时间未审核的文书
     */
    @Query("SELECT ld FROM LegalDocument ld WHERE ld.status = 'SUBMITTED' " +
           "AND ld.submitTime < :threshold")
    List<LegalDocument> findOverdueReviews(@Param("threshold") LocalDateTime threshold);
    
    /**
     * 统计指定诉讼流程的文书完成情况
     */
    @Query("SELECT COUNT(ld), " +
           "COUNT(CASE WHEN ld.status = 'APPROVED' THEN 1 END), " +
           "COUNT(CASE WHEN ld.status = 'REJECTED' THEN 1 END) " +
           "FROM LegalDocument ld WHERE ld.litigationId = :litigationId")
    Object[] getDocumentStats(@Param("litigationId") Long litigationId);
    
    /**
     * 查找需要送达的文书
     */
    @Query("SELECT ld FROM LegalDocument ld WHERE ld.status = 'APPROVED' " +
           "AND ld.documentType IN ('SUMMONS', 'COURT_NOTICE', 'JUDGMENT')")
    List<LegalDocument> findDocumentsForService();
    
    /**
     * 根据创建者角色统计文书数量
     */
    @Query("SELECT ld.creatorRole, COUNT(ld) FROM LegalDocument ld " +
           "GROUP BY ld.creatorRole")
    List<Object[]> countByCreatorRole();
    
    /**
     * 查找包含特定参数的文书
     */
    @Query(value = "SELECT * FROM legal_documents ld WHERE " +
                   "JSON_EXTRACT(ld.document_params, '$.paramName') = :paramValue",
           nativeQuery = true)
    List<LegalDocument> findByDocumentParam(
        @Param("paramValue") String paramValue);
    
    /**
     * 查找审核时间最长的文书
     */
    @Query("SELECT ld FROM LegalDocument ld WHERE ld.submitTime IS NOT NULL " +
           "AND ld.reviewTime IS NOT NULL " +
           "ORDER BY (ld.reviewTime - ld.submitTime) DESC")
    List<LegalDocument> findLongestReviewTime(Pageable pageable);
    
    /**
     * 查找特定诉讼阶段的相关文书
     */
    @Query("SELECT ld FROM LegalDocument ld " +
           "JOIN LitigationProcess lp ON ld.litigationId = lp.id " +
           "WHERE lp.currentStage = :stage")
    List<LegalDocument> findByLitigationStage(
        @Param("stage") com.civilcode.legal.entity.LitigationProcess.LitigationStage stage);
    
    /**
     * 统计月度文书创建趋势
     */
    @Query("SELECT YEAR(ld.createdAt), MONTH(ld.createdAt), COUNT(ld) " +
           "FROM LegalDocument ld " +
           "GROUP BY YEAR(ld.createdAt), MONTH(ld.createdAt) " +
           "ORDER BY YEAR(ld.createdAt) DESC, MONTH(ld.createdAt) DESC")
    List<Object[]> getMonthlyCreationTrend();
    
    /**
     * 查找质量最高的文书 - 基于审核通过率
     */
    @Query("SELECT ld FROM LegalDocument ld WHERE ld.status = 'APPROVED' " +
           "AND ld.reviewComments LIKE '%优秀%'")
    List<LegalDocument> findHighQualityDocuments();
    
    /**
     * 查找需要归档的文书
     */
    @Query("SELECT ld FROM LegalDocument ld " +
           "JOIN LitigationProcess lp ON ld.litigationId = lp.id " +
           "WHERE lp.processStatus = 'COMPLETED' AND ld.status != 'FILED'")
    List<LegalDocument> findDocumentsForArchiving();
}