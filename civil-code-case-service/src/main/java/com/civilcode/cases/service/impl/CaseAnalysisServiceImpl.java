package com.civilcode.cases.service.impl;

import com.civilcode.cases.entity.CaseAnalysis;
import com.civilcode.cases.entity.JudgmentDocument;
import com.civilcode.cases.entity.LegalCase;
import com.civilcode.cases.service.CaseAnalysisService;
import com.civilcode.cases.repository.CaseAnalysisRepository;
import com.civilcode.cases.repository.JudgmentDocumentRepository;
import com.civilcode.cases.util.CaseAnalysisUtil;
import com.civilcode.cases.util.LegalAnalysisUtil;
import com.civilcode.cases.util.JudgmentReasoningUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 案例智能分析服务实现类
 * 如法律学者的智慧大脑，深度解析每一个案例的法理精髓
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CaseAnalysisServiceImpl implements CaseAnalysisService {

    private final CaseAnalysisRepository caseAnalysisRepository;
    private final JudgmentDocumentRepository judgmentDocumentRepository;
    private final CaseAnalysisUtil caseAnalysisUtil;
    private final LegalAnalysisUtil legalAnalysisUtil;
    private final JudgmentReasoningUtil judgmentReasoningUtil;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    @Transactional
    public CaseAnalysis analyzeCase(LegalCase legalCase) {
        log.info("开始智能分析案例: {}", legalCase.getCaseNumber());
        
        try {
            // 将之前的分析结果标记为非最新
            caseAnalysisRepository.updateIsLatest(legalCase.getId(), false);

            // 创建新的分析结果
            CaseAnalysis analysis = new CaseAnalysis();
            analysis.setLegalCase(legalCase);
            analysis.setAnalysisTime(LocalDateTime.now());
            analysis.setIsLatest(true);

            // 提取案例关键要素
            analysis.setKeyFactors(extractKeyFactors(legalCase));

            // 进行法律适用分析
            analysis.setLegalAnalysis(analyzeLegalApplication(legalCase));

            // 分析裁判理由
            analysis.setJudgmentReasoning(analyzeJudgmentReasoning(legalCase));

            // 提取相关法条
            analysis.setRelatedLegalProvisions(extractLegalProvisions(legalCase));

            // 生成案例标签
            analysis.setCaseTags(generateCaseTags(legalCase));

            // 计算分析得分
            analysis.setAnalysisScore(calculateAnalysisScore(analysis));

            // 设置版本号
            analysis.setAnalysisVersion("2.0");

            CaseAnalysis savedAnalysis = caseAnalysisRepository.save(analysis);
            log.info("案例分析完成: {}, 得分: {}", legalCase.getCaseNumber(), analysis.getAnalysisScore());
            
            return savedAnalysis;
            
        } catch (Exception e) {
            log.error("案例分析失败: {}", legalCase.getCaseNumber(), e);
            throw new RuntimeException("案例分析失败: " + e.getMessage(), e);
        }
    }

    @Override
    public CaseAnalysis getLatestAnalysis(Long caseId) {
        log.debug("获取最新案例分析: caseId={}", caseId);
        return caseAnalysisRepository.findFirstByCaseIdAndIsLatestTrue(caseId)
                .orElseThrow(() -> new IllegalStateException("未找到案例ID为 " + caseId + " 的分析结果"));
    }

    @Override
    public List<CaseAnalysis> getAnalysisHistory(Long caseId) {
        log.debug("获取案例分析历史: caseId={}", caseId);
        return caseAnalysisRepository.findByCaseIdOrderByAnalysisTimeDesc(caseId);
    }

    @Override
    public Map<String, Object> compareAnalysis(Long analysisId1, Long analysisId2) {
        log.info("比较案例分析结果: {} vs {}", analysisId1, analysisId2);
        
        CaseAnalysis analysis1 = caseAnalysisRepository.findById(analysisId1)
                .orElseThrow(() -> new IllegalArgumentException("分析结果1不存在: " + analysisId1));
        CaseAnalysis analysis2 = caseAnalysisRepository.findById(analysisId2)
                .orElseThrow(() -> new IllegalArgumentException("分析结果2不存在: " + analysisId2));

        Map<String, Object> comparison = new HashMap<>();
        comparison.put("basicInfo", Map.of(
            "analysis1", Map.of(
                "id", analysis1.getId(),
                "version", analysis1.getAnalysisVersion(),
                "score", analysis1.getAnalysisScore(),
                "time", analysis1.getAnalysisTime()
            ),
            "analysis2", Map.of(
                "id", analysis2.getId(),
                "version", analysis2.getAnalysisVersion(),
                "score", analysis2.getAnalysisScore(),
                "time", analysis2.getAnalysisTime()
            )
        ));
        
        comparison.put("keyFactorsDiff", compareText(analysis1.getKeyFactors(), analysis2.getKeyFactors()));
        comparison.put("legalAnalysisDiff", compareText(analysis1.getLegalAnalysis(), analysis2.getLegalAnalysis()));
        comparison.put("judgmentReasoningDiff", compareText(analysis1.getJudgmentReasoning(), analysis2.getJudgmentReasoning()));
        comparison.put("scoreDiff", analysis2.getAnalysisScore() - analysis1.getAnalysisScore());
        comparison.put("tagsDiff", compareTags(analysis1.getCaseTags(), analysis2.getCaseTags()));
        comparison.put("similarity", calculateSimilarity(analysis1, analysis2));

        return comparison;
    }

    // 私有辅助方法

    private String extractKeyFactors(LegalCase legalCase) {
        log.debug("提取案例关键要素: {}", legalCase.getCaseNumber());
        
        try {
            // 获取关联的裁判文书
            JudgmentDocument document = judgmentDocumentRepository.findByCaseId(legalCase.getId())
                .orElseThrow(() -> new RuntimeException("未找到案例ID为 " + legalCase.getId() + " 的裁判文书"));
            
            Map<String, Object> keyFactors = caseAnalysisUtil.extractKeyFactors(legalCase, document);
            return objectMapper.writeValueAsString(keyFactors);
        } catch (Exception e) {
            log.error("提取案例关键要素失败: {}", legalCase.getCaseNumber(), e);
            
            // 备用方案：简单提取
            Map<String, Object> basicFactors = new HashMap<>();
            basicFactors.put("案件类型", legalCase.getCaseType());
            basicFactors.put("案件性质", legalCase.getCategory());
            basicFactors.put("争议金额", "未知");
            basicFactors.put("当事人数量", 2);
            basicFactors.put("案件复杂度", determineCaseComplexity(legalCase));
            
            try {
                return objectMapper.writeValueAsString(basicFactors);
            } catch (Exception ex) {
                return "关键要素提取失败";
            }
        }
    }

    private String analyzeLegalApplication(LegalCase legalCase) {
        log.debug("分析法律适用: {}", legalCase.getCaseNumber());
        
        try {
            // 获取关联的裁判文书
            JudgmentDocument document = judgmentDocumentRepository.findByCaseId(legalCase.getId())
                .orElseThrow(() -> new RuntimeException("未找到案例ID为 " + legalCase.getId() + " 的裁判文书"));
            
            // 先获取案例关键要素作为分析依据
            Map<String, Object> keyFactors = caseAnalysisUtil.extractKeyFactors(legalCase, document);
            
            // 进行法律适用分析
            Map<String, Object> legalAnalysis = legalAnalysisUtil.analyzeLegalApplication(legalCase, keyFactors);
            
            return objectMapper.writeValueAsString(legalAnalysis);
        } catch (Exception e) {
            log.error("法律适用分析失败: {}", legalCase.getCaseNumber(), e);
            
            // 备用方案
            Map<String, Object> basicAnalysis = new HashMap<>();
            basicAnalysis.put("主要法律领域", determineLegalDomain(legalCase));
            basicAnalysis.put("适用法条", extractApplicableLaws(legalCase));
            basicAnalysis.put("法律关系", analyzeLegalRelationship(legalCase));
            basicAnalysis.put("争议焦点", identifyDisputeFocus(legalCase));
            
            try {
                return objectMapper.writeValueAsString(basicAnalysis);
            } catch (Exception ex) {
                return "法律适用分析失败";
            }
        }
    }

    private String analyzeJudgmentReasoning(LegalCase legalCase) {
        log.debug("分析裁判理由: {}", legalCase.getCaseNumber());
        
        try {
            // 获取关联的裁判文书
            JudgmentDocument document = judgmentDocumentRepository.findByCaseId(legalCase.getId())
                .orElseThrow(() -> new RuntimeException("未找到案例ID为 " + legalCase.getId() + " 的裁判文书"));
            
            // 先进行法律适用分析
            Map<String, Object> keyFactors = caseAnalysisUtil.extractKeyFactors(legalCase, document);
            Map<String, Object> legalAnalysis = legalAnalysisUtil.analyzeLegalApplication(
                legalCase,
                keyFactors
            );
            
            // 分析裁判理由
            Map<String, Object> reasoningAnalysis = judgmentReasoningUtil.analyzeJudgmentReasoning(
                legalCase,
                document,
                legalAnalysis
            );
            
            return objectMapper.writeValueAsString(reasoningAnalysis);
        } catch (Exception e) {
            log.error("裁判理由分析失败: {}", legalCase.getCaseNumber(), e);
            
            // 备用方案
            Map<String, Object> basicReasoning = new HashMap<>();
            basicReasoning.put("推理逻辑", analyzeReasoningLogic(legalCase));
            basicReasoning.put("证据链", analyzeEvidenceChain(legalCase));
            basicReasoning.put("法理依据", analyzeLegalBasis(legalCase));
            basicReasoning.put("判决结论", analyzeJudgmentConclusion(legalCase));
            
            try {
                return objectMapper.writeValueAsString(basicReasoning);
            } catch (Exception ex) {
                return "裁判理由分析失败";
            }
        }
    }

    private String extractLegalProvisions(LegalCase legalCase) {
        log.debug("提取相关法条: {}", legalCase.getCaseNumber());
        
        List<String> provisions = new ArrayList<>();
        
        // 根据案件类型提取相关法条
        String caseType = legalCase.getCaseType();
        if (caseType != null) {
            switch (caseType) {
            case "合同纠纷":
                provisions.addAll(Arrays.asList("民法典第464条", "民法典第577条", "民法典第584条"));
                break;
            case "侵权纠纷":
                provisions.addAll(Arrays.asList("民法典第1165条", "民法典第1179条", "民法典第1184条"));
                break;
            case "婚姻家庭":
                provisions.addAll(Arrays.asList("民法典第1076条", "民法典第1087条", "民法典第1067条"));
                break;
            case "物权纠纷":
                provisions.addAll(Arrays.asList("民法典第209条", "民法典第240条", "民法典第267条"));
                break;
            default:
                provisions.addAll(Arrays.asList("民法典第7条", "民法典第8条"));
                break;
            }
        }
        
        // 根据案件性质补充法条
        String category = legalCase.getCategory();
        if (category != null) {
            if (category.contains("违约")) {
                provisions.add("民法典第577条");
            }
            if (category.contains("赔偿")) {
                provisions.add("民法典第584条");
            }
        }
        
        try {
            Map<String, Object> legalProvisions = new HashMap<>();
            legalProvisions.put("主要法条", provisions);
            legalProvisions.put("提取时间", LocalDateTime.now());
            legalProvisions.put("提取方式", "基于案件类型智能匹配");
            return objectMapper.writeValueAsString(legalProvisions);
        } catch (Exception e) {
            log.error("法条序列化失败", e);
            return String.join(",", provisions);
        }
    }

    private String generateCaseTags(LegalCase legalCase) {
        log.debug("生成案例标签: {}", legalCase.getCaseNumber());
        
        Set<String> tags = new HashSet<>();
        
        // 基本标签
        if (legalCase.getCaseType() != null) {
            tags.add(legalCase.getCaseType());
        }
        
        if (legalCase.getCategory() != null) {
            tags.add(legalCase.getCategory());
        }
        
        // 金额标签
        // 由于 LegalCase 中没有 disputeAmount 字段，暂时跳过
        tags.add("一般案件");
        
        // 复杂度标签
        String complexity = determineCaseComplexity(legalCase);
        tags.add(complexity);
        
        // 法域标签
        String legalDomain = determineLegalDomain(legalCase);
        tags.add(legalDomain);
        
        // 特殊标签
        if (legalCase.getSummary() != null) {
            String summary = legalCase.getSummary().toLowerCase();
            if (summary.contains("紧急") || summary.contains("加急")) {
                tags.add("紧急案件");
            }
            if (summary.contains("复杂") || summary.contains("特殊")) {
                tags.add("复杂案件");
            }
            if (summary.contains("典型") || summary.contains("案例")) {
                tags.add("典型案例");
            }
        }
        
        try {
            Map<String, Object> tagData = new HashMap<>();
            tagData.put("标签列表", new ArrayList<>(tags));
            tagData.put("标签数量", tags.size());
            tagData.put("生成时间", LocalDateTime.now());
            return objectMapper.writeValueAsString(tagData);
        } catch (Exception e) {
            log.error("标签序列化失败", e);
            return String.join(",", tags);
        }
    }

    private Integer calculateAnalysisScore(CaseAnalysis analysis) {
        log.debug("计算分析得分");
        
        int score = 0;
        int maxScore = 100;
        
        // 关键要素完整性 (25分)
        if (analysis.getKeyFactors() != null && !analysis.getKeyFactors().trim().isEmpty()) {
            score += 25;
        }
        
        // 法律分析质量 (30分)
        if (analysis.getLegalAnalysis() != null && !analysis.getLegalAnalysis().trim().isEmpty()) {
            score += 30;
            // 如果包含具体法条，额外加分
            if (analysis.getLegalAnalysis().contains("民法典")) {
                score += 5;
            }
        }
        
        // 裁判理由分析 (25分)
        if (analysis.getJudgmentReasoning() != null && !analysis.getJudgmentReasoning().trim().isEmpty()) {
            score += 25;
        }
        
        // 相关法条提取 (10分)
        if (analysis.getRelatedLegalProvisions() != null && !analysis.getRelatedLegalProvisions().trim().isEmpty()) {
            score += 10;
        }
        
        // 标签生成 (5分)
        if (analysis.getCaseTags() != null && !analysis.getCaseTags().trim().isEmpty()) {
            score += 5;
        }
        
        return Math.min(score, maxScore);
    }

    private Map<String, String> compareText(String text1, String text2) {
        Map<String, String> diff = new HashMap<>();
        
        if (text1 == null) text1 = "";
        if (text2 == null) text2 = "";
        
        // 简单的文本比较
        if (text1.equals(text2)) {
            diff.put("status", "identical");
            diff.put("similarity", "100%");
        } else {
            diff.put("status", "different");
            
            // 计算相似度
            double similarity = calculateTextSimilarity(text1, text2);
            diff.put("similarity", String.format("%.1f%%", similarity * 100));
            
            // 简单的增删分析
            if (text2.length() > text1.length()) {
                diff.put("added", "新增内容: " + (text2.length() - text1.length()) + " 个字符");
            } else if (text2.length() < text1.length()) {
                diff.put("removed", "删除内容: " + (text1.length() - text2.length()) + " 个字符");
            } else {
                diff.put("modified", "内容被修改");
            }
        }
        
        return diff;
    }
    
    private Map<String, Object> compareTags(String tags1, String tags2) {
        Map<String, Object> diff = new HashMap<>();
        
        Set<String> set1 = parseTagsFromJson(tags1);
        Set<String> set2 = parseTagsFromJson(tags2);
        
        Set<String> added = new HashSet<>(set2);
        added.removeAll(set1);
        
        Set<String> removed = new HashSet<>(set1);
        removed.removeAll(set2);
        
        Set<String> common = new HashSet<>(set1);
        common.retainAll(set2);
        
        diff.put("added", added);
        diff.put("removed", removed);
        diff.put("common", common);
        diff.put("addedCount", added.size());
        diff.put("removedCount", removed.size());
        diff.put("commonCount", common.size());
        
        return diff;
    }
    
    private double calculateSimilarity(CaseAnalysis analysis1, CaseAnalysis analysis2) {
        double keyFactorsSim = calculateTextSimilarity(analysis1.getKeyFactors(), analysis2.getKeyFactors());
        double legalAnalysisSim = calculateTextSimilarity(analysis1.getLegalAnalysis(), analysis2.getLegalAnalysis());
        double reasoningSim = calculateTextSimilarity(analysis1.getJudgmentReasoning(), analysis2.getJudgmentReasoning());
        
        return (keyFactorsSim + legalAnalysisSim + reasoningSim) / 3.0;
    }
    
    // 更多辅助方法
    
    private String determineCaseComplexity(LegalCase legalCase) {
        int complexityScore = 0;
        
        // 基于案例内容长度判断复杂度
        if (legalCase.getSummary() != null) {
            int contentLength = legalCase.getSummary().length();
            if (contentLength > 1000) {
                complexityScore += 3;
            } else if (contentLength > 500) {
                complexityScore += 2;
            } else {
                complexityScore += 1;
            }
        }
        
        // 基于案件类型判断复杂度
        if (legalCase.getCaseType() != null) {
            String caseType = legalCase.getCaseType().toLowerCase();
            if (caseType.contains("侵权") || caseType.contains("物权")) {
                complexityScore += 2;
            } else {
                complexityScore += 1;
            }
        }
        
        if (complexityScore >= 5) {
            return "高复杂度";
        } else if (complexityScore >= 3) {
            return "中等复杂度";
        } else {
            return "低复杂度";
        }
    }
    
    private String determineLegalDomain(LegalCase legalCase) {
        if (legalCase.getCaseType() == null) {
            return "综合法律";
        }
        
        String caseType = legalCase.getCaseType();
        if (caseType.contains("合同")) {
            return "合同法";
        } else if (caseType.contains("侵权")) {
            return "侵权责任法";
        } else if (caseType.contains("婚姻") || caseType.contains("家庭")) {
            return "婚姻家庭法";
        } else if (caseType.contains("物权") || caseType.contains("房产")) {
            return "物权法";
        } else if (caseType.contains("劳动")) {
            return "劳动法";
        } else if (caseType.contains("公司") || caseType.contains("商事")) {
            return "公司法";
        } else {
            return "民法综合";
        }
    }
    
    private List<String> extractApplicableLaws(LegalCase legalCase) {
        List<String> laws = new ArrayList<>();
        
        // 基础法律
        laws.add("中华人民共和国民法典");
        
        // 根据案件类型添加专门法律
        if (legalCase.getCaseType() != null) {
            String caseType = legalCase.getCaseType();
            if (caseType.contains("劳动")) {
                laws.add("中华人民共和国劳动法");
                laws.add("中华人民共和国劳动合同法");
            } else if (caseType.contains("公司")) {
                laws.add("中华人民共和国公司法");
            } else if (caseType.contains("知识产权")) {
                laws.add("中华人民共和国专利法");
                laws.add("中华人民共和国商标法");
            }
        }
        
        return laws;
    }
    
    private String analyzeLegalRelationship(LegalCase legalCase) {
        if ((legalCase.getPlaintiff() == null || legalCase.getPlaintiff().isEmpty()) && (legalCase.getDefendant() == null || legalCase.getDefendant().isEmpty())) {
            return "法律关系不明确";
        }
        
        String caseType = legalCase.getCaseType();
        if (caseType != null) {
            if (caseType.contains("合同")) {
                return "合同法律关系";
            } else if (caseType.contains("侵权")) {
                return "侵权法律关系";
            } else if (caseType.contains("婚姻")) {
                return "婚姻家庭法律关系";
            } else if (caseType.contains("劳动")) {
                return "劳动法律关系";
            }
        }
        
        return "一般民事法律关系";
    }
    
    private String identifyDisputeFocus(LegalCase legalCase) {
        if (legalCase.getSummary() == null) {
            return "争议焦点待明确";
        }
        
        String summary = legalCase.getSummary();
        if (summary.contains("违约")) {
            return "合同履行争议";
        } else if (summary.contains("赔偿")) {
            return "损害赔偿争议";
        } else if (summary.contains("权属")) {
            return "权属确认争议";
        } else if (summary.contains("解除")) {
            return "合同解除争议";
        } else {
            return "综合性争议";
        }
    }
    
    private String analyzeReasoningLogic(LegalCase legalCase) {
        return "基于事实认定和法律适用的逻辑推理";
    }
    
    private String analyzeEvidenceChain(LegalCase legalCase) {
        return "证据链完整性和证明力分析";
    }
    
    private String analyzeLegalBasis(LegalCase legalCase) {
        return "法理依据和条文适用分析";
    }
    
    private String analyzeJudgmentConclusion(LegalCase legalCase) {
        return "判决结论的合理性和合法性分析";
    }
    
    private double calculateTextSimilarity(String text1, String text2) {
        if (text1 == null || text2 == null) {
            return 0.0;
        }
        
        if (text1.equals(text2)) {
            return 1.0;
        }
        
        // 简单的相似度计算：基于共同词汇的比例
        Set<String> words1 = new HashSet<>(Arrays.asList(text1.split("\\s+")));
        Set<String> words2 = new HashSet<>(Arrays.asList(text2.split("\\s+")));
        
        Set<String> intersection = new HashSet<>(words1);
        intersection.retainAll(words2);
        
        Set<String> union = new HashSet<>(words1);
        union.addAll(words2);
        
        return union.isEmpty() ? 0.0 : (double) intersection.size() / union.size();
    }
    
    private Set<String> parseTagsFromJson(String tagsJson) {
        try {
            if (tagsJson == null || tagsJson.trim().isEmpty()) {
                return new HashSet<>();
            }
            
            @SuppressWarnings("unchecked")
            Map<String, Object> tagData = objectMapper.readValue(tagsJson, Map.class);
            Object tagsList = tagData.get("标签列表");
            
            if (tagsList instanceof List) {
                @SuppressWarnings("unchecked")
                List<String> tags = (List<String>) tagsList;
                return new HashSet<>(tags);
            }
        } catch (Exception e) {
            log.debug("解析标签JSON失败，使用简单分割: {}", tagsJson, e);
            // 备用方案：简单分割
            return new HashSet<>(Arrays.asList(tagsJson.split(",")));
        }
        
        return new HashSet<>();
    }
}
