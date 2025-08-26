package com.civilcode.cases.service;

import com.civilcode.cases.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 案例服务接口 - 如法理智慧的传承者
 * 
 * 在这里定义着案例管理的核心契约，
 * 每个方法都承载着法律知识的传播使命，
 * 如灯塔般指引着法理学习的方向。
 * 
 * @author 法律美学架构师
 * @since 2024-01-01
 */
public interface CaseService {

    /**
     * 获取案例列表 - 如翻阅法典般浏览
     * 
     * @param queryDto 查询条件
     * @param pageable 分页信息
     * @return 案例列表
     */
    Page<CaseListDto> getCases(CaseQueryDto queryDto, Pageable pageable);

    /**
     * 获取案例详情 - 如深入研读判决书
     * 
     * @param caseId 案例ID
     * @return 案例详情
     */
    CaseDetailDto getCaseDetail(Long caseId);

    /**
     * 获取案例分类统计 - 如法典目录般分类
     * 
     * @return 分类统计列表
     */
    List<CaseCategoryStatsDto> getCaseCategories();

    /**
     * 获取相关案例推荐 - 如法理脉络般关联
     * 
     * @param caseId 案例ID
     * @param limit 推荐数量
     * @return 相关案例列表
     */
    List<RelatedCaseDto> getRelatedCases(Long caseId, Integer limit);

    /**
     * 案例可视化分析 - 如图表般直观展示
     * 
     * @param caseId 案例ID
     * @return 分析结果
     */
    CaseAnalysisDto getCaseAnalysis(Long caseId);

    /**
     * 智能搜索案例 - 如在法海中寻找明珠
     * 
     * @param searchDto 搜索条件
     * @param pageable 分页信息
     * @return 搜索结果
     */
    Page<CaseSearchResultDto> searchCases(CaseSearchDto searchDto, Pageable pageable);

    /**
     * 获取案例时间线 - 如历史长河般展现
     * 
     * @param caseId 案例ID
     * @return 时间线信息
     */
    CaseTimelineDto getCaseTimeline(Long caseId);

    /**
     * 获取案例统计数据 - 如法理大数据般洞察
     * 
     * @param type 统计类型
     * @param timeRange 时间范围
     * @return 统计数据
     */
    CaseStatisticsDto getCaseStatistics(String type, String timeRange);

    /**
     * 上传案例多媒体 - 如为案例添加生动注解
     * 
     * @param caseId 案例ID
     * @param file 文件
     * @param mediaType 媒体类型
     * @param description 描述
     * @return 媒体信息
     */
    CaseMediaDto uploadCaseMedia(Long caseId, MultipartFile file, String mediaType, String description);

    /**
     * 获取案例学习建议 - 如法理导师般指导
     * 
     * @param caseId 案例ID
     * @param userId 用户ID
     * @return 学习建议
     */
    CaseLearningDto getCaseLearningAdvice(Long caseId, Long userId);

    /**
     * 比较案例 - 如对比判例般深入分析
     * 
     * @param compareRequest 比较请求
     * @return 比较结果
     */
    CaseComparisonDto compareCases(CaseCompareRequestDto compareRequest);

    /**
     * 创建案例 - 如编写新的法理故事
     * 
     * @param createDto 创建信息
     * @return 创建的案例
     */
    CaseDetailDto createCase(CaseCreateDto createDto);

    /**
     * 更新案例 - 如修订法理内容
     * 
     * @param caseId 案例ID
     * @param updateDto 更新信息
     * @return 更新后的案例
     */
    CaseDetailDto updateCase(Long caseId, CaseUpdateDto updateDto);

    /**
     * 删除案例 - 如归档历史文献
     * 
     * @param caseId 案例ID
     */
    void deleteCase(Long caseId);

    /**
     * 收藏案例 - 如珍藏法理珍品
     * 
     * @param caseId 案例ID
     * @param userId 用户ID
     */
    void favoriteCase(Long caseId, Long userId);

    /**
     * 取消收藏案例
     * 
     * @param caseId 案例ID
     * @param userId 用户ID
     */
    void unfavoriteCase(Long caseId, Long userId);

    /**
     * 评价案例 - 如为法理故事打分
     * 
     * @param caseId 案例ID
     * @param userId 用户ID
     * @param rating 评分
     * @param comment 评论
     */
    void rateCase(Long caseId, Long userId, Double rating, String comment);

    /**
     * 增加案例浏览次数
     * 
     * @param caseId 案例ID
     */
    void incrementViewCount(Long caseId);
}