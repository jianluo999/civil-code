package com.civilcode.cases.util;

import com.civilcode.cases.entity.LegalCase;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 法律适用分析工具类
 * 实现对案例中法律适用情况的智能分析
 */
@Component
public class LegalAnalysisUtil {

    // 民法典各编的关键词映射
    private static final Map<String, String> CIVIL_CODE_PARTS = new HashMap<>() {{
        put("总则", "第一编");
        put("物权", "第二编");
        put("合同", "第三编");
        put("人格权", "第四编");
        put("婚姻家庭", "第五编");
        put("继承", "第六编");
        put("侵权责任", "第七编");
    }};

    // 法条引用的正则表达式
    private static final Pattern LAW_REFERENCE_PATTERN = 
        Pattern.compile("《中华人民共和国民法典》第[一二三四五六七八九十百千]+条|民法典第[一二三四五六七八九十百千]+条");

    /**
     * 分析案例中的法律适用情况
     */
    public Map<String, Object> analyzeLegalApplication(LegalCase legalCase, Map<String, Object> keyFactors) {
        Map<String, Object> analysis = new HashMap<>();
        String content = legalCase.getJudgmentResult() != null ? legalCase.getJudgmentResult() : "";
        
        // 1. 提取所有引用的法条
        List<String> legalProvisions = extractLegalProvisions(content);
        analysis.put("legalProvisions", legalProvisions);
        
        // 2. 识别涉及的民法典各编
        Map<String, List<String>> involvedParts = identifyInvolvedParts(content, legalProvisions);
        analysis.put("involvedParts", involvedParts);
        
        // 3. 分析法条适用的合理性
        Map<String, Object> applicationAnalysis = analyzeLegalProvisionsApplication(content, legalProvisions, keyFactors);
        analysis.put("applicationAnalysis", applicationAnalysis);
        
        // 4. 分析法律推理逻辑
        List<String> legalReasoning = analyzeLegalReasoning(content, legalProvisions);
        analysis.put("legalReasoning", legalReasoning);
        
        // 5. 评估法律适用的完整性
        Map<String, Object> completenessAnalysis = analyzeLegalApplicationCompleteness(content, keyFactors);
        analysis.put("completenessAnalysis", completenessAnalysis);

        return analysis;
    }

    /**
     * 提取引用的法条
     */
    private List<String> extractLegalProvisions(String content) {
        List<String> provisions = new ArrayList<>();
        Matcher matcher = LAW_REFERENCE_PATTERN.matcher(content);
        while (matcher.find()) {
            provisions.add(matcher.group());
        }
        return provisions;
    }

    /**
     * 识别涉及的民法典各编
     */
    private Map<String, List<String>> identifyInvolvedParts(String content, List<String> provisions) {
        Map<String, List<String>> parts = new HashMap<>();
        
        for (Map.Entry<String, String> part : CIVIL_CODE_PARTS.entrySet()) {
            if (content.contains(part.getKey()) || content.contains(part.getValue())) {
                List<String> relatedProvisions = provisions.stream()
                    .filter(p -> content.contains(part.getKey()) || content.contains(part.getValue()))
                    .toList();
                if (!relatedProvisions.isEmpty()) {
                    parts.put(part.getKey(), relatedProvisions);
                }
            }
        }
        
        return parts;
    }

    /**
     * 分析法条适用的合理性
     */
    private Map<String, Object> analyzeLegalProvisionsApplication(
            String content, 
            List<String> provisions, 
            Map<String, Object> keyFactors) {
        Map<String, Object> analysis = new HashMap<>();
        
        // 1. 检查法条引用的上下文
        Map<String, String> provisionContexts = new HashMap<>();
        for (String provision : provisions) {
            String context = extractProvisionContext(content, provision);
            provisionContexts.put(provision, context);
        }
        analysis.put("provisionContexts", provisionContexts);
        
        // 2. 评估法条适用与案件事实的关联度
        Map<String, Double> factRelevance = new HashMap<>();
        List<String> facts = (List<String>) keyFactors.get("facts");
        if (facts != null) {
            for (String provision : provisions) {
                double relevance = calculateFactRelevance(provision, facts, content);
                factRelevance.put(provision, relevance);
            }
        }
        analysis.put("factRelevance", factRelevance);
        
        // 3. 检查法条之间的逻辑关系
        List<String> logicalRelations = analyzeProvisionLogicRelations(provisions, content);
        analysis.put("logicalRelations", logicalRelations);
        
        return analysis;
    }

    /**
     * 提取法条引用的上下文
     */
    private String extractProvisionContext(String content, String provision) {
        int index = content.indexOf(provision);
        if (index == -1) return "";
        
        // 提取法条前后各100个字符作为上下文
        int start = Math.max(0, index - 100);
        int end = Math.min(content.length(), index + provision.length() + 100);
        return content.substring(start, end);
    }

    /**
     * 计算法条与案件事实的关联度
     */
    private double calculateFactRelevance(String provision, List<String> facts, String content) {
        int relevantFactCount = 0;
        String provisionContext = extractProvisionContext(content, provision);
        
        for (String fact : facts) {
            // 如果事实描述和法条适用的上下文有重叠，增加关联度
            if (containsCommonKeywords(fact, provisionContext)) {
                relevantFactCount++;
            }
        }
        
        return facts.isEmpty() ? 0 : (double) relevantFactCount / facts.size();
    }

    /**
     * 检查两段文本是否包含相同的关键词
     */
    private boolean containsCommonKeywords(String text1, String text2) {
        // 提取关键词（去除常见虚词）
        Set<String> keywords1 = extractKeywords(text1);
        Set<String> keywords2 = extractKeywords(text2);
        
        // 计算共同关键词
        keywords1.retainAll(keywords2);
        return !keywords1.isEmpty();
    }

    /**
     * 提取文本中的关键词
     */
    private Set<String> extractKeywords(String text) {
        Set<String> keywords = new HashSet<>();
        // 简单的分词处理，实际项目中可以使用专业的分词工具
        String[] words = text.split("[，。、；：\"\"（）\\s]+");
        for (String word : words) {
            if (word.length() > 1 && !isStopWord(word)) {
                keywords.add(word);
            }
        }
        return keywords;
    }

    /**
     * 判断是否为停用词
     */
    private boolean isStopWord(String word) {
        Set<String> stopWords = new HashSet<>(Arrays.asList("的", "了", "和", "与", "或", "在", "对", "按", "由", "其"));
        return stopWords.contains(word);
    }

    /**
     * 分析法条之间的逻辑关系
     */
    private List<String> analyzeProvisionLogicRelations(List<String> provisions, String content) {
        List<String> relations = new ArrayList<>();
        
        // 识别法条之间的关系词
        for (int i = 0; i < provisions.size(); i++) {
            for (int j = i + 1; j < provisions.size(); j++) {
                String relation = findRelationBetweenProvisions(
                    provisions.get(i), 
                    provisions.get(j), 
                    content
                );
                if (relation != null) {
                    relations.add(relation);
                }
            }
        }
        
        return relations;
    }

    /**
     * 查找两个法条之间的关系
     */
    private String findRelationBetweenProvisions(String provision1, String provision2, String content) {
        int index1 = content.indexOf(provision1);
        int index2 = content.indexOf(provision2);
        
        if (index1 == -1 || index2 == -1) return null;
        
        // 获取两个法条之间的文本
        String betweenText = content.substring(
            Math.min(index1, index2),
            Math.max(index1 + provision1.length(), index2 + provision2.length())
        );
        
        // 识别关系词
        if (betweenText.contains("结合")) {
            return provision1 + "与" + provision2 + "结合适用";
        } else if (betweenText.contains("同时")) {
            return provision1 + "与" + provision2 + "同时适用";
        }
        
        return null;
    }

    /**
     * 分析法律推理逻辑
     */
    private List<String> analyzeLegalReasoning(String content, List<String> provisions) {
        List<String> reasoning = new ArrayList<>();
        
        // 提取"本院认为"部分
        Pattern pattern = Pattern.compile("本院认为[：:](.*?)判决如下");
        Matcher matcher = pattern.matcher(content);
        
        if (matcher.find()) {
            String opinion = matcher.group(1);
            // 分析每个法条的适用逻辑
            for (String provision : provisions) {
                String reasoningProcess = extractReasoningProcess(opinion, provision);
                if (reasoningProcess != null) {
                    reasoning.add(reasoningProcess);
                }
            }
        }
        
        return reasoning;
    }

    /**
     * 提取某个法条的推理过程
     */
    private String extractReasoningProcess(String opinion, String provision) {
        int index = opinion.indexOf(provision);
        if (index == -1) return null;
        
        // 提取法条适用的上下文
        int start = Math.max(0, index - 50);
        int end = Math.min(opinion.length(), index + provision.length() + 100);
        return opinion.substring(start, end);
    }

    /**
     * 评估法律适用的完整性
     */
    private Map<String, Object> analyzeLegalApplicationCompleteness(
            String content, 
            Map<String, Object> keyFactors) {
        Map<String, Object> completeness = new HashMap<>();
        
        // 1. 检查是否涵盖了所有主要事实
        List<String> facts = (List<String>) keyFactors.get("facts");
        if (facts != null) {
            int coveredFactsCount = 0;
            for (String fact : facts) {
                if (isFactAddressed(fact, content)) {
                    coveredFactsCount++;
                }
            }
            double factCoverage = facts.isEmpty() ? 0 : (double) coveredFactsCount / facts.size();
            completeness.put("factCoverage", factCoverage);
        }
        
        // 2. 检查是否回应了所有诉讼请求
        List<String> claims = (List<String>) keyFactors.get("claims");
        if (claims != null) {
            int addressedClaimsCount = 0;
            for (String claim : claims) {
                if (isClaimAddressed(claim, content)) {
                    addressedClaimsCount++;
                }
            }
            double claimCoverage = claims.isEmpty() ? 0 : (double) addressedClaimsCount / claims.size();
            completeness.put("claimCoverage", claimCoverage);
        }
        
        return completeness;
    }

    /**
     * 检查事实是否被处理
     */
    private boolean isFactAddressed(String fact, String content) {
        String courtOpinion = extractCourtOpinion(content);
        return containsCommonKeywords(fact, courtOpinion);
    }

    /**
     * 检查诉讼请求是否被回应
     */
    private boolean isClaimAddressed(String claim, String content) {
        String judgment = extractJudgment(content);
        return containsCommonKeywords(claim, judgment);
    }

    /**
     * 提取法院观点部分
     */
    private String extractCourtOpinion(String content) {
        Pattern pattern = Pattern.compile("本院认为[：:](.*?)判决如下");
        Matcher matcher = pattern.matcher(content);
        return matcher.find() ? matcher.group(1) : "";
    }

    /**
     * 提取判决部分
     */
    private String extractJudgment(String content) {
        Pattern pattern = Pattern.compile("判决如下[：:](.*?)如不服本判决");
        Matcher matcher = pattern.matcher(content);
        return matcher.find() ? matcher.group(1) : "";
    }
}
