package com.civilcode.cases.util;

import com.civilcode.cases.entity.LegalCase;
import com.civilcode.cases.entity.JudgmentDocument;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 案例分析工具类
 * 实现案例关键要素提取的核心算法
 */
@Component
public class CaseAnalysisUtil {

    // 关键词权重映射
    private static final Map<String, Integer> KEYWORD_WEIGHTS = new HashMap<>() {{
        put("原告", 5);
        put("被告", 5);
        put("诉讼请求", 8);
        put("事实", 7);
        put("理由", 6);
        put("证据", 7);
        put("判决", 9);
        put("法院认为", 10);
    }};

    // 时间相关的正则表达式
    private static final Pattern DATE_PATTERN = 
        Pattern.compile("\\d{4}年\\d{1,2}月\\d{1,2}日|\\d{4}\\.\\d{1,2}\\.\\d{1,2}");

    // 金额相关的正则表达式
    private static final Pattern MONEY_PATTERN = 
        Pattern.compile("人民币([零一二三四五六七八九十百千万亿]+)元|￥\\d+(\\.\\d{1,2})?|\\d+(\\.\\d{1,2})?元");

    /**
     * 提取案例关键要素
     * @param legalCase 法律案例
     * @return 关键要素分析结果
     */
    public Map<String, Object> extractKeyFactors(LegalCase legalCase) {
        Map<String, Object> keyFactors = new HashMap<>();
        JudgmentDocument document = legalCase.getJudgmentDocument();
        String content = document.getContent();

        // 1. 提取案件基本信息
        keyFactors.put("caseType", extractCaseType(content));
        keyFactors.put("courtLevel", extractCourtLevel(content));
        keyFactors.put("dates", extractDates(content));
        keyFactors.put("amounts", extractAmounts(content));

        // 2. 提取当事人信息
        keyFactors.put("parties", extractParties(content));

        // 3. 提取诉讼请求
        keyFactors.put("claims", extractClaims(content));

        // 4. 提取案件事实
        keyFactors.put("facts", extractFacts(content));

        // 5. 提取证据信息
        keyFactors.put("evidence", extractEvidence(content));

        // 6. 提取法院观点
        keyFactors.put("courtOpinion", extractCourtOpinion(content));

        // 7. 提取判决结果
        keyFactors.put("judgment", extractJudgment(content));

        return keyFactors;
    }

    /**
     * 提取案件类型
     */
    private String extractCaseType(String content) {
        // 根据案号和内容特征判断案件类型
        if (content.contains("民事判决")) return "民事案件";
        if (content.contains("刑事判决")) return "刑事案件";
        if (content.contains("行政判决")) return "行政案件";
        return "其他案件";
    }

    /**
     * 提取法院层级
     */
    private String extractCourtLevel(String content) {
        if (content.contains("最高人民法院")) return "最高法院";
        if (content.contains("高级人民法院")) return "高级法院";
        if (content.contains("中级人民法院")) return "中级法院";
        return "基层法院";
    }

    /**
     * 提取时间信息
     */
    private List<String> extractDates(String content) {
        List<String> dates = new ArrayList<>();
        Matcher matcher = DATE_PATTERN.matcher(content);
        while (matcher.find()) {
            dates.add(matcher.group());
        }
        return dates;
    }

    /**
     * 提取金额信息
     */
    private List<String> extractAmounts(String content) {
        List<String> amounts = new ArrayList<>();
        Matcher matcher = MONEY_PATTERN.matcher(content);
        while (matcher.find()) {
            amounts.add(matcher.group());
        }
        return amounts;
    }

    /**
     * 提取当事人信息
     */
    private Map<String, List<String>> extractParties(String content) {
        Map<String, List<String>> parties = new HashMap<>();
        
        // 提取原告信息
        parties.put("plaintiffs", extractPartyInfo(content, "原告"));
        
        // 提取被告信息
        parties.put("defendants", extractPartyInfo(content, "被告"));
        
        // 提取第三人信息
        parties.put("thirdParties", extractPartyInfo(content, "第三人"));
        
        return parties;
    }

    /**
     * 提取当事人具体信息
     */
    private List<String> extractPartyInfo(String content, String partyType) {
        List<String> parties = new ArrayList<>();
        Pattern pattern = Pattern.compile(partyType + "：?(.*?)。|" + partyType + "：?(.*?)，");
        Matcher matcher = pattern.matcher(content);
        while (matcher.find()) {
            String party = matcher.group(1) != null ? matcher.group(1) : matcher.group(2);
            if (party != null && !party.trim().isEmpty()) {
                parties.add(party.trim());
            }
        }
        return parties;
    }

    /**
     * 提取诉讼请求
     */
    private List<String> extractClaims(String content) {
        List<String> claims = new ArrayList<>();
        Pattern pattern = Pattern.compile("诉讼请求：?(.*?)。|请求.*?判决：?(.*?)。");
        Matcher matcher = pattern.matcher(content);
        while (matcher.find()) {
            String claim = matcher.group(1) != null ? matcher.group(1) : matcher.group(2);
            if (claim != null && !claim.trim().isEmpty()) {
                claims.add(claim.trim());
            }
        }
        return claims;
    }

    /**
     * 提取案件事实
     */
    private List<String> extractFacts(String content) {
        List<String> facts = new ArrayList<>();
        // 查找"经审理查明"或"审理认定"后的内容
        Pattern pattern = Pattern.compile("经审理查明[：:](.*?)本院认为|审理认定[：:](.*?)本院认为");
        Matcher matcher = pattern.matcher(content);
        if (matcher.find()) {
            String factsContent = matcher.group(1) != null ? matcher.group(1) : matcher.group(2);
            if (factsContent != null) {
                // 按句号分割内容
                String[] sentences = factsContent.split("。");
                for (String sentence : sentences) {
                    if (!sentence.trim().isEmpty()) {
                        facts.add(sentence.trim());
                    }
                }
            }
        }
        return facts;
    }

    /**
     * 提取证据信息
     */
    private List<String> extractEvidence(String content) {
        List<String> evidence = new ArrayList<>();
        Pattern pattern = Pattern.compile("证据[：:](.*?)。|证明：?(.*?)。");
        Matcher matcher = pattern.matcher(content);
        while (matcher.find()) {
            String evidenceItem = matcher.group(1) != null ? matcher.group(1) : matcher.group(2);
            if (evidenceItem != null && !evidenceItem.trim().isEmpty()) {
                evidence.add(evidenceItem.trim());
            }
        }
        return evidence;
    }

    /**
     * 提取法院观点
     */
    private String extractCourtOpinion(String content) {
        Pattern pattern = Pattern.compile("本院认为[：:](.*?)本院判决|法院认为[：:](.*?)判决如下");
        Matcher matcher = pattern.matcher(content);
        if (matcher.find()) {
            String opinion = matcher.group(1) != null ? matcher.group(1) : matcher.group(2);
            return opinion != null ? opinion.trim() : "";
        }
        return "";
    }

    /**
     * 提取判决结果
     */
    private List<String> extractJudgment(String content) {
        List<String> judgment = new ArrayList<>();
        Pattern pattern = Pattern.compile("判决如下[：:](.*?)如不服本判决|判决主文[：:](.*?)如不服本判决");
        Matcher matcher = pattern.matcher(content);
        if (matcher.find()) {
            String judgmentContent = matcher.group(1) != null ? matcher.group(1) : matcher.group(2);
            if (judgmentContent != null) {
                // 按序号或分号分割判决内容
                String[] items = judgmentContent.split("[\\d、;；]");
                for (String item : items) {
                    if (!item.trim().isEmpty()) {
                        judgment.add(item.trim());
                    }
                }
            }
        }
        return judgment;
    }
}
