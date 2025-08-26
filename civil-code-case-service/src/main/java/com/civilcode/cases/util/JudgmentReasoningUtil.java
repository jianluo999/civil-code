package com.civilcode.cases.util;

import com.civilcode.cases.entity.LegalCase;
import com.civilcode.cases.entity.JudgmentDocument;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 裁判理由分析工具类
 * 实现对法院裁判理由的深入分析
 */
@Component
@RequiredArgsConstructor
public class JudgmentReasoningUtil {
    
    private final LegalAnalysisUtil legalAnalysisUtil;
    
    // 推理结构关键词
    private static final List<String> REASONING_KEYWORDS = Arrays.asList(
        "首先", "其次", "再次", "最后",
        "一方面", "另一方面",
        "考虑到", "基于", "据此",
        "因此", "所以", "综上"
    );
    
    // 论证方式标记
    private static final Map<String, String> ARGUMENT_PATTERNS = new HashMap<>() {{
        put("类比论证", "与.+案例类似|参照.+案例|如同.+情形");
        put("演绎论证", "根据.+规定.+因此|依据.+可知");
        put("归纳论证", "结合.+情况.+表明|通过.+说明");
        put("价值论证", "为了.+目的|考虑到.+利益|从.+角度");
    }};

    /**
     * 分析裁判理由
     */
    public Map<String, Object> analyzeJudgmentReasoning(LegalCase legalCase, JudgmentDocument document, Map<String, Object> legalAnalysis) {
        Map<String, Object> analysis = new HashMap<>();
        String content = document.getFullText();
        
        // 1. 提取裁判理由部分
        String reasoningContent = extractReasoningContent(content);
        analysis.put("originalReasoning", reasoningContent);
        
        // 2. 分析推理结构
        Map<String, Object> reasoningStructure = analyzeReasoningStructure(reasoningContent);
        analysis.put("reasoningStructure", reasoningStructure);
        
        // 3. 分析论证方式
        Map<String, List<String>> argumentationMethods = analyzeArgumentationMethods(reasoningContent);
        analysis.put("argumentationMethods", argumentationMethods);
        
        // 4. 分析与法条的对应关系
        Map<String, Object> legalCorrespondence = analyzeLegalCorrespondence(
            reasoningContent,
            (Map<String, Object>) legalAnalysis.get("legalProvisions")
        );
        analysis.put("legalCorrespondence", legalCorrespondence);
        
        // 5. 评估推理质量
        Map<String, Object> reasoningQuality = evaluateReasoningQuality(
            reasoningContent,
            reasoningStructure,
            argumentationMethods
        );
        analysis.put("reasoningQuality", reasoningQuality);
        
        return analysis;
    }

    /**
     * 提取裁判理由内容
     */
    private String extractReasoningContent(String content) {
        Pattern pattern = Pattern.compile("本院认为[：:](.*?)判决如下");
        Matcher matcher = pattern.matcher(content);
        return matcher.find() ? matcher.group(1).trim() : "";
    }

    /**
     * 分析推理结构
     */
    private Map<String, Object> analyzeReasoningStructure(String reasoningContent) {
        Map<String, Object> structure = new HashMap<>();
        
        // 1. 识别主要论点
        String mainArgument = extractMainArgument(reasoningContent);
        structure.put("mainArgument", mainArgument);
        
        // 2. 识别次要论点
        List<String> subArguments = extractSubArguments(reasoningContent);
        structure.put("subArguments", subArguments);
        
        // 3. 分析论证层次
        Map<String, List<String>> argumentHierarchy = analyzeArgumentHierarchy(reasoningContent);
        structure.put("hierarchy", argumentHierarchy);
        
        // 4. 识别逻辑关联词
        List<String> logicalConnections = findLogicalConnections(reasoningContent);
        structure.put("logicalConnections", logicalConnections);
        
        return structure;
    }

    /**
     * 提取主要论点
     */
    private String extractMainArgument(String content) {
        // 通常主要论点在"综上"之后或最后一段
        Pattern pattern = Pattern.compile("综上[^。]+。|(?<=。)(?![^。]*。)[^。]+。");
        Matcher matcher = pattern.matcher(content);
        return matcher.find() ? matcher.group().trim() : "";
    }

    /**
     * 提取次要论点
     */
    private List<String> extractSubArguments(String content) {
        List<String> subArguments = new ArrayList<>();
        
        // 按照关键词分割内容
        for (String keyword : REASONING_KEYWORDS) {
            Pattern pattern = Pattern.compile(keyword + "[^，。]*[，。]");
            Matcher matcher = pattern.matcher(content);
            while (matcher.find()) {
                subArguments.add(matcher.group().trim());
            }
        }
        
        return subArguments;
    }

    /**
     * 分析论证层次
     */
    private Map<String, List<String>> analyzeArgumentHierarchy(String content) {
        Map<String, List<String>> hierarchy = new HashMap<>();
        
        // 第一层次：主要论证
        hierarchy.put("firstLevel", Collections.singletonList(extractMainArgument(content)));
        
        // 第二层次：直接支持主论点的论证
        List<String> secondLevel = new ArrayList<>();
        for (String keyword : Arrays.asList("因此", "所以", "据此")) {
            Pattern pattern = Pattern.compile("[^。]*" + keyword + "[^。]+。");
            Matcher matcher = pattern.matcher(content);
            while (matcher.find()) {
                secondLevel.add(matcher.group().trim());
            }
        }
        hierarchy.put("secondLevel", secondLevel);
        
        // 第三层次：支持性事实和理由
        List<String> thirdLevel = new ArrayList<>();
        for (String keyword : Arrays.asList("考虑到", "基于", "鉴于")) {
            Pattern pattern = Pattern.compile(keyword + "[^。]+。");
            Matcher matcher = pattern.matcher(content);
            while (matcher.find()) {
                thirdLevel.add(matcher.group().trim());
            }
        }
        hierarchy.put("thirdLevel", thirdLevel);
        
        return hierarchy;
    }

    /**
     * 查找逻辑关联词
     */
    private List<String> findLogicalConnections(String content) {
        List<String> connections = new ArrayList<>();
        
        for (String keyword : REASONING_KEYWORDS) {
            if (content.contains(keyword)) {
                connections.add(keyword);
            }
        }
        
        return connections;
    }

    /**
     * 分析论证方式
     */
    private Map<String, List<String>> analyzeArgumentationMethods(String content) {
        Map<String, List<String>> methods = new HashMap<>();
        
        // 识别各种论证方式
        for (Map.Entry<String, String> entry : ARGUMENT_PATTERNS.entrySet()) {
            List<String> matches = new ArrayList<>();
            Pattern pattern = Pattern.compile(entry.getValue());
            Matcher matcher = pattern.matcher(content);
            
            while (matcher.find()) {
                matches.add(matcher.group());
            }
            
            if (!matches.isEmpty()) {
                methods.put(entry.getKey(), matches);
            }
        }
        
        return methods;
    }

    /**
     * 分析与法条的对应关系
     */
    private Map<String, Object> analyzeLegalCorrespondence(String reasoningContent, Map<String, Object> legalProvisions) {
        Map<String, Object> correspondence = new HashMap<>();
        
        // 1. 法条引用位置分析
        Map<String, String> citationContext = new HashMap<>();
        if (legalProvisions != null) {
            for (Object provision : legalProvisions.values()) {
                String provisionStr = provision.toString();
                int index = reasoningContent.indexOf(provisionStr);
                if (index != -1) {
                    // 提取法条引用的上下文
                    int start = Math.max(0, index - 50);
                    int end = Math.min(reasoningContent.length(), index + provisionStr.length() + 50);
                    citationContext.put(provisionStr, reasoningContent.substring(start, end));
                }
            }
        }
        correspondence.put("citationContext", citationContext);
        
        // 2. 分析法条适用的完整性
        correspondence.put("completeness", analyzeCitationCompleteness(reasoningContent, legalProvisions));
        
        return correspondence;
    }

    /**
     * 分析法条引用的完整性
     */
    private Map<String, Object> analyzeCitationCompleteness(String content, Map<String, Object> legalProvisions) {
        Map<String, Object> completeness = new HashMap<>();
        
        if (legalProvisions != null) {
            int totalProvisions = legalProvisions.size();
            int citedProvisions = 0;
            
            for (Object provision : legalProvisions.values()) {
                if (content.contains(provision.toString())) {
                    citedProvisions++;
                }
            }
            
            completeness.put("citationRate", totalProvisions > 0 ? 
                (double) citedProvisions / totalProvisions : 0);
            completeness.put("missingCitations", totalProvisions - citedProvisions);
        }
        
        return completeness;
    }

    /**
     * 评估推理质量
     */
    private Map<String, Object> evaluateReasoningQuality(
            String content,
            Map<String, Object> structure,
            Map<String, List<String>> methods) {
        Map<String, Object> quality = new HashMap<>();
        
        // 1. 评估结构完整性
        int structureScore = evaluateStructureCompleteness(structure);
        quality.put("structureScore", structureScore);
        
        // 2. 评估论证多样性
        int methodScore = evaluateArgumentationDiversity(methods);
        quality.put("methodScore", methodScore);
        
        // 3. 评估逻辑连贯性
        int logicScore = evaluateLogicalCoherence(content);
        quality.put("logicScore", logicScore);
        
        // 4. 计算总体评分
        int totalScore = (structureScore + methodScore + logicScore) / 3;
        quality.put("totalScore", totalScore);
        
        // 5. 生成改进建议
        List<String> suggestions = generateImprovementSuggestions(
            structureScore,
            methodScore,
            logicScore
        );
        quality.put("improvementSuggestions", suggestions);
        
        return quality;
    }

    /**
     * 评估结构完整性
     */
    private int evaluateStructureCompleteness(Map<String, Object> structure) {
        int score = 0;
        
        // 检查是否有主要论点
        if (structure.get("mainArgument") != null && 
            !((String) structure.get("mainArgument")).isEmpty()) {
            score += 30;
        }
        
        // 检查次要论点
        List<?> subArguments = (List<?>) structure.get("subArguments");
        if (subArguments != null && !subArguments.isEmpty()) {
            score += Math.min(40, subArguments.size() * 10);
        }
        
        // 检查逻辑关联词
        List<?> connections = (List<?>) structure.get("logicalConnections");
        if (connections != null && !connections.isEmpty()) {
            score += Math.min(30, connections.size() * 5);
        }
        
        return Math.min(100, score);
    }

    /**
     * 评估论证多样性
     */
    private int evaluateArgumentationDiversity(Map<String, List<String>> methods) {
        int score = 0;
        
        // 根据使用的论证方式数量计分
        score += methods.size() * 25;
        
        // 根据每种论证方式的使用频次适当加分
        for (List<String> instances : methods.values()) {
            score += Math.min(10, instances.size() * 2);
        }
        
        return Math.min(100, score);
    }

    /**
     * 评估逻辑连贯性
     */
    private int evaluateLogicalCoherence(String content) {
        int score = 60; // 基础分
        
        // 检查关键逻辑连接词的使用
        for (String keyword : REASONING_KEYWORDS) {
            if (content.contains(keyword)) {
                score += 5;
            }
        }
        
        // 检查是否存在明显的逻辑断裂
        if (!content.contains("但") || !content.contains("然而")) {
            score += 10;
        }
        
        return Math.min(100, score);
    }

    /**
     * 生成改进建议
     */
    private List<String> generateImprovementSuggestions(
            int structureScore,
            int methodScore,
            int logicScore) {
        List<String> suggestions = new ArrayList<>();
        
        if (structureScore < 70) {
            suggestions.add("建议完善论证结构，确保有清晰的主次论点层次");
        }
        
        if (methodScore < 70) {
            suggestions.add("建议增加论证方式的多样性，结合使用类比、演绎等多种论证方法");
        }
        
        if (logicScore < 70) {
            suggestions.add("建议加强逻辑连贯性，使用更多的逻辑关联词以明确论证过程");
        }
        
        return suggestions;
    }
}
