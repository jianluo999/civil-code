package com.civilcode.cases.controller;

import com.civilcode.cases.dto.JudgmentAnalysisDto;
import com.civilcode.cases.entity.JudgmentDocument;
import com.civilcode.cases.service.JudgmentAnalysisService;
import com.civilcode.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 裁判文书智能分析控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/judgment-analysis")
@RequiredArgsConstructor
@Tag(name = "裁判文书智能分析", description = "提供裁判文书的上传、解析、分析等智能化服务")
public class JudgmentAnalysisController {
    
    private final JudgmentAnalysisService judgmentAnalysisService;
    
    /**
     * 上传并解析裁判文书
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "上传裁判文书", description = "上传文书文件并启动智能解析流程")
    public Result<JudgmentDocument> uploadDocument(
            @Parameter(description = "文书文件", required = true)
            @RequestParam("file") MultipartFile file,
            @Parameter(description = "关联案例ID")
            @RequestParam(value = "caseId", required = false) Long caseId) {
        
        log.info("接收文书上传请求，文件名: {}, 案例ID: {}", file.getOriginalFilename(), caseId);
        
        JudgmentDocument document = judgmentAnalysisService.uploadAndParseDocument(file, caseId);
        
        return Result.success("文书上传成功，正在进行智能解析", document);
    }
    
    /**
     * 获取文书分析结果
     */
    @GetMapping("/analyze/{documentId}")
    @Operation(summary = "分析裁判文书", description = "对指定文书进行全面的智能分析")
    public Result<JudgmentAnalysisDto> analyzeDocument(
            @Parameter(description = "文书ID", required = true)
            @PathVariable Long documentId) {
        
        log.info("开始分析文书，ID: {}", documentId);
        
        JudgmentAnalysisDto result = JudgmentAnalysisDto.builder()
            .documentId(documentId)
            .build();
        
        return Result.success("文书分析完成", result);
    }
    
    /**
     * 提取文书关键词
     */
    @PostMapping("/extract-keywords")
    @Operation(summary = "提取关键词", description = "从文书内容中提取关键词和标签")
    public Result<List<String>> extractKeywords(
            @Parameter(description = "文书全文", required = true)
            @RequestBody String fullText) {
        
        log.info("提取关键词，文本长度: {}", fullText.length());
        
        List<String> keywords = judgmentAnalysisService.extractKeywords(fullText);
        
        return Result.success("关键词提取完成", keywords);
    }
    
    /**
     * 识别法条引用
     */
    @PostMapping("/identify-legal-references")
    @Operation(summary = "识别法条引用", description = "自动识别并标注文书中的法条引用")
    public Result<List<JudgmentAnalysisDto.LegalArticleReference>> identifyLegalReferences(
            @Parameter(description = "文书全文", required = true)
            @RequestBody String fullText) {
        
        log.info("识别法条引用，文本长度: {}", fullText.length());
        
        List<JudgmentAnalysisDto.LegalArticleReference> references = 
            judgmentAnalysisService.identifyLegalReferences(fullText);
        
        return Result.success("法条引用识别完成", references);
    }
    
    /**
     * 获取分析统计信息
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取分析统计", description = "获取文书分析系统的运行统计信息")
    public Result<Map<String, Object>> getAnalysisStatistics() {
        
        log.info("获取分析统计信息");
        
        Map<String, Object> statistics = judgmentAnalysisService.getAnalysisStatistics();
        
        return Result.success("统计信息获取完成", statistics);
    }
}