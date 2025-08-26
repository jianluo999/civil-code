package com.civilcode.cases.controller;

import com.civilcode.cases.entity.CaseAnalysis;
import com.civilcode.cases.entity.LegalCase;
import com.civilcode.cases.service.CaseAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 案例分析控制器
 */
@RestController
@RequestMapping("/api/v1/case-analysis")
@RequiredArgsConstructor
public class CaseAnalysisController {

    private final CaseAnalysisService caseAnalysisService;

    /**
     * 对案例进行智能分析
     */
    @PostMapping("/{caseId}/analyze")
    public ResponseEntity<CaseAnalysis> analyzeCase(@PathVariable Long caseId, @RequestBody LegalCase legalCase) {
        CaseAnalysis analysis = caseAnalysisService.analyzeCase(legalCase);
        return ResponseEntity.ok(analysis);
    }

    /**
     * 获取案例的最新分析结果
     */
    @GetMapping("/{caseId}/latest")
    public ResponseEntity<CaseAnalysis> getLatestAnalysis(@PathVariable Long caseId) {
        CaseAnalysis analysis = caseAnalysisService.getLatestAnalysis(caseId);
        return ResponseEntity.ok(analysis);
    }

    /**
     * 获取案例的分析历史
     */
    @GetMapping("/{caseId}/history")
    public ResponseEntity<List<CaseAnalysis>> getAnalysisHistory(@PathVariable Long caseId) {
        List<CaseAnalysis> history = caseAnalysisService.getAnalysisHistory(caseId);
        return ResponseEntity.ok(history);
    }

    /**
     * 比较两个版本的分析结果
     */
    @GetMapping("/compare")
    public ResponseEntity<Map<String, Object>> compareAnalysis(
            @RequestParam Long analysisId1,
            @RequestParam Long analysisId2) {
        Map<String, Object> comparison = caseAnalysisService.compareAnalysis(analysisId1, analysisId2);
        return ResponseEntity.ok(comparison);
    }
}
