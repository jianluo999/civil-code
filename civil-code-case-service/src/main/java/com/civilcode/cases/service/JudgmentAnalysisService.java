package com.civilcode.cases.service;

import com.civilcode.cases.dto.JudgmentAnalysisDto;
import com.civilcode.cases.entity.JudgmentDocument;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 裁判文书智能分析服务接口 - 法律智慧的数字化解读
 * 
 * "智能如慧眼，洞察文书之精髓；分析似明镜，映照法理之本质"
 */
public interface JudgmentAnalysisService {
    
    /**
     * 上传并解析裁判文书 - 将纸质智慧转化为数字洞察
     * 
     * @param file 文书文件
     * @param caseId 关联案例ID
     * @return 解析后的文书实体
     */
    JudgmentDocument uploadAndParseDocument(MultipartFile file, Long caseId);
    
    /**
     * 智能解析文书内容 - AI的法律理解力
     * 
     * @param document 待解析的文书
     * @return 解析结果
     */
    JudgmentAnalysisDto analyzeDocument(JudgmentDocument document);
    
    /**
     * 提取案件基本信息 - 从文本中识别结构化信息
     * 
     * @param fullText 文书全文
     * @return 基本信息
     */
    JudgmentAnalysisDto.CaseBasicInfo extractBasicInfo(String fullText);
    
    /**
     * 识别当事人信息 - 诉讼主体的智能识别
     * 
     * @param fullText 文书全文
     * @return 当事人列表
     */
    List<JudgmentAnalysisDto.PartyAnalysis> identifyParties(String fullText);
    
    /**
     * 提取争议焦点 - 矛盾核心的智能定位
     * 
     * @param fullText 文书全文
     * @return 争议焦点列表
     */
    List<JudgmentAnalysisDto.DisputePoint> extractDisputePoints(String fullText);
    
    /**
     * 分析法官观点 - 司法智慧的提炼
     * 
     * @param fullText 文书全文
     * @return 法官观点列表
     */
    List<JudgmentAnalysisDto.JudgeOpinion> analyzeJudgeOpinions(String fullText);
    
    /**
     * 识别法条引用 - 法律依据的自动标注
     * 
     * @param fullText 文书全文
     * @return 法条引用列表
     */
    List<JudgmentAnalysisDto.LegalArticleReference> identifyLegalReferences(String fullText);
    
    /**
     * 分析判决逻辑 - 推理过程的重构
     * 
     * @param fullText 文书全文
     * @return 判决逻辑分析
     */
    JudgmentAnalysisDto.JudgmentLogic analyzeJudgmentLogic(String fullText);
    
    /**
     * 提取关键词 - 文书的语义标签
     * 
     * @param fullText 文书全文
     * @return 关键词列表
     */
    List<String> extractKeywords(String fullText);
    
    /**
     * 情感分析 - 文书的情感色彩识别
     * 
     * @param fullText 文书全文
     * @return 情感分析结果
     */
    JudgmentAnalysisDto.EmotionalAnalysis analyzeEmotion(String fullText);
    
    /**
     * 推荐相似案例 - 历史案例的智能匹配
     * 
     * @param document 当前文书
     * @param limit 推荐数量限制
     * @return 相似案例列表
     */
    List<JudgmentAnalysisDto.SimilarCaseRecommendation> recommendSimilarCases(
        JudgmentDocument document, int limit);
    
    /**
     * 评估解析质量 - AI的自我评价
     * 
     * @param analysisResult 分析结果
     * @return 质量评估
     */
    JudgmentAnalysisDto.QualityAssessment assessQuality(JudgmentAnalysisDto analysisResult);
    
    /**
     * 高亮显示法条引用 - 可视化法律依据
     * 
     * @param fullText 原文
     * @param references 法条引用
     * @return 高亮后的HTML文本
     */
    String highlightLegalReferences(String fullText, 
        List<JudgmentAnalysisDto.LegalArticleReference> references);
    
    /**
     * 生成文书摘要 - 长文的精华提取
     * 
     * @param fullText 文书全文
     * @param maxLength 摘要最大长度
     * @return 智能摘要
     */
    String generateSummary(String fullText, int maxLength);
    
    /**
     * 批量解析文书 - 大规模文书的智能处理
     * 
     * @param documentIds 文书ID列表
     * @return 解析结果映射
     */
    Map<Long, JudgmentAnalysisDto> batchAnalyzeDocuments(List<Long> documentIds);
    
    /**
     * 更新解析结果 - 持续学习和改进
     * 
     * @param documentId 文书ID
     * @param analysisResult 新的分析结果
     * @return 更新是否成功
     */
    boolean updateAnalysisResult(Long documentId, JudgmentAnalysisDto analysisResult);
    
    /**
     * 获取解析统计信息 - 系统运行状态的监控
     * 
     * @return 统计信息
     */
    Map<String, Object> getAnalysisStatistics();
    
    /**
     * 验证文书格式 - 确保文书符合解析要求
     * 
     * @param file 上传的文件
     * @return 验证结果
     */
    boolean validateDocumentFormat(MultipartFile file);
    
    /**
     * 重新解析文书 - 基于新算法的重新处理
     * 
     * @param documentId 文书ID
     * @return 新的解析结果
     */
    JudgmentAnalysisDto reanalyzeDocument(Long documentId);
}