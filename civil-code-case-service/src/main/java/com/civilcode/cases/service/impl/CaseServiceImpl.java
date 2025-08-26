package com.civilcode.cases.service.impl;

import com.civilcode.cases.dto.*;
import com.civilcode.cases.entity.LegalCase;
import com.civilcode.cases.repository.LegalCaseRepository;
import com.civilcode.cases.service.CaseService;
import com.civilcode.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 案例服务实现 - 如法理智慧的守护者
 * 
 * 在这里实现着案例管理的核心逻辑，
 * 每个方法都体现着对法律知识的敬畏，
 * 如工匠般精心雕琢每一个功能。
 * 
 * @author 法律美学架构师
 * @since 2024-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CaseServiceImpl implements CaseService {

    private final LegalCaseRepository caseRepository;

    @Override
    public Page<CaseListDto> getCases(CaseQueryDto queryDto, Pageable pageable) {
        log.info("查询案例列表 - 查询条件: {}", queryDto);
        
        try {
            // 构建查询条件 - 使用现有的Repository方法
            Page<LegalCase> casePage;
            if (queryDto.getKeyword() != null && !queryDto.getKeyword().trim().isEmpty()) {
                casePage = caseRepository.searchCasesByKeyword(queryDto.getKeyword(), pageable);
            } else {
                casePage = caseRepository.findAll(pageable);
            }
            
            // 转换为DTO
            List<CaseListDto> caseDtos = casePage.getContent().stream()
                .map(this::convertToCaseListDto)
                .collect(Collectors.toList());
            
            return new PageImpl<>(caseDtos, pageable, casePage.getTotalElements());
            
        } catch (Exception e) {
            log.error("查询案例列表失败", e);
            throw new BusinessException.SystemException("查询案例列表失败", e);
        }
    }
    
    @Override
    public CaseDetailDto getCaseDetail(Long caseId) {
        log.info("获取案例详情: ID={}", caseId);
        
        LegalCase legalCase = caseRepository.findById(caseId)
            .orElseThrow(() -> new BusinessException.CaseException("案例不存在"));
        
        return convertToCaseDetailDto(legalCase);
    }
    
    @Override
    @Transactional
    public CaseDetailDto createCase(CaseCreateDto createDto) {
        log.info("创建案例: {}", createDto.getTitle());
        
        try {
            LegalCase legalCase = convertToEntity(createDto);
            legalCase.setCreatedAt(LocalDateTime.now());
            legalCase.setUpdatedAt(LocalDateTime.now());
            
            LegalCase savedCase = caseRepository.save(legalCase);
            
            log.info("案例创建成功: ID={}", savedCase.getId());
            return convertToCaseDetailDto(savedCase);
            
        } catch (Exception e) {
            log.error("创建案例失败", e);
            throw new BusinessException.SystemException("创建案例失败", e);
        }
    }
    
    @Override
    @Transactional
    public CaseDetailDto updateCase(Long caseId, CaseUpdateDto updateDto) {
        log.info("更新案例: ID={}", caseId);
        
        LegalCase existingCase = caseRepository.findById(caseId)
            .orElseThrow(() -> new BusinessException.CaseException("案例不存在"));
        
        // 更新案例信息
        updateCaseFields(existingCase, updateDto);
        existingCase.setUpdatedAt(LocalDateTime.now());
        
        LegalCase savedCase = caseRepository.save(existingCase);
        
        log.info("案例更新成功: ID={}", caseId);
        return convertToCaseDetailDto(savedCase);
    }
    
    @Override
    @Transactional
    public void deleteCase(Long caseId) {
        log.info("删除案例: ID={}", caseId);
        
        if (!caseRepository.existsById(caseId)) {
            throw new BusinessException.CaseException("案例不存在");
        }
        
        caseRepository.deleteById(caseId);
        log.info("案例删除成功: ID={}", caseId);
    }
    
    List<CaseListDto> searchCases(String keyword) {
        log.info("搜索案例: 关键词={}", keyword);
        
        // 使用现有的搜索方法
        Page<LegalCase> casePage = caseRepository.searchCasesByKeyword(keyword, Pageable.unpaged());
        
        return casePage.getContent().stream()
            .map(this::convertToCaseListDto)
            .collect(Collectors.toList());
    }
    
    List<CaseListDto> getCasesByCategory(String category) {
        log.info("按分类获取案例: 分类={}", category);
        
        // 使用基本的查询方法
        List<LegalCase> cases = caseRepository.findAll().stream()
            .filter(c -> category.equals(c.getCategory()))
            .collect(Collectors.toList());
        
        return cases.stream()
            .map(this::convertToCaseListDto)
            .collect(Collectors.toList());
    }
    
    List<CaseListDto> getRecommendedCases(Long userId, int limit) {
        log.info("获取推荐案例: 用户ID={}, 限制数量={}", userId, limit);
        
        // 使用现有的推荐案例方法
        List<LegalCase> recommendedCases = caseRepository.findRecommendedCases();
        
        return recommendedCases.stream()
            .limit(limit)
            .map(this::convertToCaseListDto)
            .collect(Collectors.toList());
    }
    
    CaseAnalysisDto analyzeCaseComplexity(Long caseId) {
        log.info("分析案例复杂度: ID={}", caseId);
        
        LegalCase legalCase = caseRepository.findById(caseId)
            .orElseThrow(() -> new BusinessException.CaseException("案例不存在"));
        
        return performCaseAnalysis(legalCase);
    }
    
    @Override
    public List<CaseCategoryStatsDto> getCategoryStatistics() {
        log.info("获取案例分类统计");
        
        // 使用现有的统计方法
        List<Object[]> stats = caseRepository.countCasesByCaseCategory();
        
        return stats.stream()
            .map(arr -> {
                CaseCategoryStatsDto dto = new CaseCategoryStatsDto();
                dto.setCategory((String) arr[0]);
                dto.setCount(((Long) arr[1]).intValue());
                return dto;
            })
            .collect(Collectors.toList());
    }
    
    String uploadCaseDocument(Long caseId, MultipartFile file) {
        log.info("上传案例文档: 案例ID={}, 文件名={}", caseId, file.getOriginalFilename());
        
        if (!caseRepository.existsById(caseId)) {
            throw new BusinessException.CaseException("案例不存在");
        }
        
        try {
            // TODO: 实现文件上传逻辑
            // 这里应该将文件保存到文件系统或对象存储
            String fileUrl = saveFile(file);
            
            // 更新案例的文档URL
            LegalCase legalCase = caseRepository.findById(caseId).get();
            List<String> documents = legalCase.getDocuments();
            if (documents == null) {
                documents = new ArrayList<>();
            }
            documents.add(fileUrl);
            legalCase.setDocuments(documents);
            caseRepository.save(legalCase);
            
            log.info("案例文档上传成功: URL={}", fileUrl);
            return fileUrl;
            
        } catch (Exception e) {
            log.error("上传案例文档失败", e);
            throw new BusinessException.SystemException("上传案例文档失败", e);
        }
    }
    
    /**
     * 转换为案例列表DTO
     */
    private CaseListDto convertToCaseListDto(LegalCase legalCase) {
        CaseListDto dto = new CaseListDto();
        dto.setId(legalCase.getId());
        dto.setCaseNumber(legalCase.getCaseNumber());
        dto.setTitle(legalCase.getTitle());
        dto.setCaseType(legalCase.getCaseType());
        dto.setSummary(legalCase.getSummary());
        dto.setTags(legalCase.getTags());
        dto.setDifficultyLevel(legalCase.getDifficultyLevel());
        dto.setJudgmentDate(legalCase.getJudgmentDate() != null ? legalCase.getJudgmentDate().atStartOfDay() : null);
        dto.setCreatedAt(legalCase.getCreatedAt());
        return dto;
    }
    
    /**
     * 转换为案例详情DTO
     */
    private CaseDetailDto convertToCaseDetailDto(LegalCase legalCase) {
        CaseDetailDto dto = new CaseDetailDto();
        dto.setId(legalCase.getId());
        dto.setCaseNumber(legalCase.getCaseNumber());
        dto.setTitle(legalCase.getTitle());
        dto.setCaseType(legalCase.getCaseType());
        dto.setSummary(legalCase.getSummary());
        dto.setTags(legalCase.getTags());
        dto.setDifficultyLevel(legalCase.getDifficultyLevel());
        dto.setJudgmentDate(legalCase.getJudgmentDate() != null ? legalCase.getJudgmentDate().atStartOfDay() : null);
        dto.setCreatedAt(legalCase.getCreatedAt());
        dto.setUpdatedAt(legalCase.getUpdatedAt());
        return dto;
    }
    
    /**
     * 转换为实体
     */
    private LegalCase convertToEntity(CaseDetailDto dto) {
        LegalCase entity = new LegalCase();
        entity.setCaseNumber(dto.getCaseNumber());
        entity.setTitle(dto.getTitle());
        entity.setCaseType(dto.getCaseType());
        entity.setSummary(dto.getSummary());
        entity.setTags(dto.getTags());
        entity.setDifficultyLevel(dto.getDifficultyLevel());
        if (dto.getJudgmentDate() != null) {
            entity.setJudgmentDate(dto.getJudgmentDate().toLocalDate());
        }
        return entity;
    }
    
    /**
     * 转换CaseCreateDto为实体
     */
    private LegalCase convertToEntity(CaseCreateDto dto) {
        LegalCase entity = new LegalCase();
        entity.setCaseNumber(dto.getCaseNumber());
        entity.setTitle(dto.getTitle());
        entity.setCaseType(dto.getCaseType());
        entity.setSummary(dto.getSummary());
        entity.setTags(dto.getTags());
        entity.setDifficultyLevel(dto.getDifficultyLevel());
        if (dto.getJudgmentDate() != null) {
            entity.setJudgmentDate(dto.getJudgmentDate().toLocalDate());
        }
        return entity;
    }
    
    /**
     * 更新案例字段
     */
    private void updateCaseFields(LegalCase entity, CaseDetailDto dto) {
        if (dto.getTitle() != null) entity.setTitle(dto.getTitle());
        if (dto.getCaseType() != null) entity.setCaseType(dto.getCaseType());
        if (dto.getSummary() != null) entity.setSummary(dto.getSummary());
        if (dto.getTags() != null) entity.setTags(dto.getTags());
        if (dto.getDifficultyLevel() != null) entity.setDifficultyLevel(dto.getDifficultyLevel());
        if (dto.getJudgmentDate() != null) entity.setJudgmentDate(dto.getJudgmentDate().toLocalDate());
    }
    
    /**
     * 更新案例字段 - CaseUpdateDto版本
     */
    private void updateCaseFields(LegalCase entity, CaseUpdateDto dto) {
        if (dto.getTitle() != null) entity.setTitle(dto.getTitle());
        if (dto.getCaseType() != null) entity.setCaseType(dto.getCaseType());
        if (dto.getSummary() != null) entity.setSummary(dto.getSummary());
        if (dto.getTags() != null) entity.setTags(dto.getTags());
        if (dto.getDifficultyLevel() != null) entity.setDifficultyLevel(dto.getDifficultyLevel());
        if (dto.getJudgmentDate() != null) entity.setJudgmentDate(dto.getJudgmentDate().toLocalDate());
    }
    
    /**
     * 执行案例分析
     */
    private CaseAnalysisDto performCaseAnalysis(LegalCase legalCase) {
        // 分析案例复杂度
        int complexityScore = calculateComplexityScore(legalCase);
        
        // 分析涉及的法律领域
        List<String> legalAreas = analyzeLegalAreas(legalCase);
        
        // 分析关键法条
        List<String> keyArticles = extractKeyArticles(legalCase);
        
        // 分析学习难度
        String difficultyLevel = assessDifficultyLevel(legalCase);
        
        CaseAnalysisDto analysis = CaseAnalysisDto.builder()
                .caseId(legalCase.getId())
                .complexityScore((double) complexityScore)
                .legalAreas(legalAreas)
                .keyArticles(keyArticles)
                .difficultyLevel(difficultyLevel)
                .build();
        
        return analysis;
    }
    
    /**
     * 计算复杂度分数
     */
    private int calculateComplexityScore(LegalCase legalCase) {
        int score = 0;
        
        // 基于案例内容长度
        if (legalCase.getCaseBackground() != null) {
            score += Math.min(legalCase.getCaseBackground().length() / 100, 20);
        }
        
        // 基于争议焦点数量
        if (legalCase.getDisputeFocus() != null) {
            score += legalCase.getDisputeFocus().split("；|;").length * 5;
        }
        
        // 基于法律依据数量
        if (legalCase.getLegalBasis() != null) {
            score += legalCase.getLegalBasis().split("；|;").length * 3;
        }
        
        return Math.min(score, 100);
    }
    
    /**
     * 分析法律领域
     */
    private List<String> analyzeLegalAreas(LegalCase legalCase) {
        List<String> areas = new ArrayList<>();
        
        // 基于案例分类
        if (legalCase.getCategory() != null) {
            areas.add(legalCase.getCategory());
        }
        
        // 基于关键词分析
        String content = (legalCase.getCaseBackground() + " " + 
                         legalCase.getDisputeFocus() + " " + 
                         legalCase.getLegalBasis()).toLowerCase();
        
        if (content.contains("合同") || content.contains("违约")) {
            areas.add("合同法");
        }
        if (content.contains("侵权") || content.contains("损害赔偿")) {
            areas.add("侵权责任法");
        }
        if (content.contains("物权") || content.contains("所有权")) {
            areas.add("物权法");
        }
        
        return areas.stream().distinct().collect(Collectors.toList());
    }
    
    /**
     * 提取关键法条
     */
    private List<String> extractKeyArticles(LegalCase legalCase) {
        List<String> articles = new ArrayList<>();
        
        if (legalCase.getLegalBasis() != null) {
            String[] parts = legalCase.getLegalBasis().split("；|;|，|,");
            for (String part : parts) {
                if (part.contains("第") && part.contains("条")) {
                    articles.add(part.trim());
                }
            }
        }
        
        return articles;
    }
    
    /**
     * 评估难度等级
     */
    private String assessDifficultyLevel(LegalCase legalCase) {
        int complexityScore = calculateComplexityScore(legalCase);
        
        if (complexityScore < 30) {
            return "初级";
        } else if (complexityScore < 60) {
            return "中级";
        } else {
            return "高级";
        }
    }
    
    /**
     * 保存文件
     */
    private String saveFile(MultipartFile file) {
        // TODO: 实现实际的文件保存逻辑
        // 这里应该保存到文件系统或对象存储服务
        return "/uploads/cases/" + System.currentTimeMillis() + "_" + file.getOriginalFilename();
    }

    @Override
    public List<CaseCategoryStatsDto> getCaseCategories() {
        log.info("获取案例分类统计");
        
        // 使用现有的统计方法
        List<Object[]> stats = caseRepository.countCasesByCaseCategory();
        
        return stats.stream()
            .map(arr -> {
                CaseCategoryStatsDto dto = new CaseCategoryStatsDto();
                dto.setCategory((String) arr[0]);
                dto.setCount(((Long) arr[1]).intValue());
                return dto;
            })
            .collect(Collectors.toList());
    }

    @Override
    public List<RelatedCaseDto> getRelatedCases(Long caseId, Integer limit) {
        log.info("获取相关案例推荐 - 案例ID: {}, 数量: {}", caseId, limit);
        
        return createMockRelatedCases(limit);
    }

    @Override
    public CaseAnalysisDto getCaseAnalysis(Long caseId) {
        log.info("获取案例可视化分析 - ID: {}", caseId);
        
        return createMockCaseAnalysis(caseId);
    }

    @Override
    public Page<CaseSearchResultDto> searchCases(CaseSearchDto searchDto, Pageable pageable) {
        log.info("智能搜索案例 - 搜索条件: {}", searchDto);
        
        List<CaseSearchResultDto> mockResults = createMockSearchResults();
        
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), mockResults.size());
        List<CaseSearchResultDto> pagedResults = mockResults.subList(start, end);
        
        return new PageImpl<>(pagedResults, pageable, mockResults.size());
    }

    // 其他方法的简化实现...
    
    @Override
    public CaseTimelineDto getCaseTimeline(Long caseId) {
        return createMockTimeline(caseId);
    }

    @Override
    public CaseStatisticsDto getCaseStatistics(String type, String timeRange) {
        return createMockStatistics(type, timeRange);
    }

    @Override
    @Transactional
    public CaseMediaDto uploadCaseMedia(Long caseId, MultipartFile file, String mediaType, String description) {
        // 实际实现中会处理文件上传
        return CaseMediaDto.builder()
                .id(System.currentTimeMillis())
                .caseId(caseId)
                .mediaType(mediaType)
                .fileName(file.getOriginalFilename())
                .fileSize(file.getSize())
                .description(description)
                .uploadTime(LocalDateTime.now())
                .build();
    }

    @Override
    public CaseLearningDto getCaseLearningAdvice(Long caseId, Long userId) {
        return createMockLearningAdvice(caseId, userId);
    }

    @Override
    public CaseComparisonDto compareCases(CaseCompareRequestDto compareRequest) {
        return createMockComparison(compareRequest);
    }

    @Override
    @Transactional
    public void favoriteCase(Long caseId, Long userId) {
        // 实际实现中会处理收藏逻辑
    }

    @Override
    @Transactional
    public void unfavoriteCase(Long caseId, Long userId) {
        log.info("取消收藏案例 - 案例ID: {}, 用户ID: {}", caseId, userId);
        // 实际实现中会处理取消收藏逻辑
    }

    @Override
    @Transactional
    public void rateCase(Long caseId, Long userId, Double rating, String comment) {
        log.info("评价案例 - 案例ID: {}, 用户ID: {}, 评分: {}", caseId, userId, rating);
        // 实际实现中会处理评价逻辑
    }

    @Override
    @Transactional
    public void incrementViewCount(Long caseId) {
        log.debug("增加案例浏览次数 - ID: {}", caseId);
        // 实际实现中会更新浏览次数
    }

    // 私有辅助方法
    private boolean applyFilters(CaseListDto caseDto, CaseQueryDto queryDto) {
        // 实现筛选逻辑
        return true;
    }

    private List<CaseListDto> createMockCaseList() {
        // 创建模拟案例列表数据
        return Arrays.asList(
                CaseListDto.builder()
                        .id(1L)
                        .caseNumber("CASE-2024-001")
                        .title("小区停车位归属纠纷案")
                        .caseType("物权纠纷")
                        .summary("业主与物业公司就小区停车位归属产生争议...")
                        .relatedArticles(Arrays.asList("第275条", "第276条"))
                        .parties(CaseListDto.CasePartyDto.builder()
                                .plaintiff("张某")
                                .defendant("某物业公司")
                                .build())
                        .judgmentResult("支持原告诉讼请求")
                        .difficultyLevel("中级")
                        .tags(Arrays.asList("物权", "停车位", "业主权益"))
                        .judgmentDate(LocalDateTime.now().minusDays(30))
                        .createdAt(LocalDateTime.now().minusDays(60))
                        .updatedAt(LocalDateTime.now().minusDays(1))
                        .status("已发布")
                        .viewCount(1250)
                        .favoriteCount(89)
                        .rating(4.5)
                        .hasMultimedia(true)
                        .thumbnailUrl("/images/cases/case-001-thumb.jpg")
                        .build()
        );
    }

    private CaseDetailDto createMockCaseDetail(Long caseId) {
        // 创建模拟案例详情数据
        return CaseDetailDto.builder()
                .id(caseId)
                .caseNumber("CASE-2024-001")
                .title("小区停车位归属纠纷案")
                .caseType("物权纠纷")
                .summary("业主购买商品房后，发现小区停车位被物业公司对外出租...")
                .build();
    }

    // 其他模拟数据创建方法...
    private List<RelatedCaseDto> createMockRelatedCases(Integer limit) {
        return new ArrayList<>();
    }

    private CaseAnalysisDto createMockCaseAnalysis(Long caseId) {
        return CaseAnalysisDto.builder().build();
    }

    private List<CaseSearchResultDto> createMockSearchResults() {
        return new ArrayList<>();
    }

    private CaseTimelineDto createMockTimeline(Long caseId) {
        return CaseTimelineDto.builder().build();
    }

    private CaseStatisticsDto createMockStatistics(String type, String timeRange) {
        return CaseStatisticsDto.builder().build();
    }

    private CaseLearningDto createMockLearningAdvice(Long caseId, Long userId) {
        return CaseLearningDto.builder().build();
    }

    private CaseComparisonDto createMockComparison(CaseCompareRequestDto compareRequest) {
        return CaseComparisonDto.builder().build();
    }
}