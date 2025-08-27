package com.civilcode.scenario.repository;

import com.civilcode.scenario.entity.Scenario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 场景数据访问接口
 * 如生活剧本的管理者，精心编排每一个法律情境的演出
 */
@Repository
public interface ScenarioRepository extends MongoRepository<Scenario, String> {
    
    /**
     * 根据场景编码查找场景
     * 如通过剧本编号查找具体剧目
     */
    Optional<Scenario> findByCode(String code);
    
    /**
     * 根据场景状态查找场景列表
     * 如查找所有正在上演的剧目
     */
    List<Scenario> findByStatus(Scenario.ScenarioStatus status);
    
    /**
     * 根据场景状态分页查找场景列表
     * 如分页查找所有正在上演的剧目
     */
    Page<Scenario> findByStatus(Scenario.ScenarioStatus status, Pageable pageable);
    
    /**
     * 根据分类和状态分页查找场景列表
     * 如按法律领域和状态分类查找相关场景
     */
    Page<Scenario> findByCategoryAndStatus(Scenario.ScenarioCategory category, Scenario.ScenarioStatus status, Pageable pageable);
    
    /**
     * 根据场景类别查找场景列表
     * 如按法律领域分类查找相关场景
     */
    List<Scenario> findByCategory(Scenario.ScenarioCategory category);
    
    /**
     * 根据难度等级查找场景列表
     * 如按学习难度筛选适合的场景
     */
    List<Scenario> findByDifficultyLevel(Scenario.DifficultyLevel difficultyLevel);
    
    /**
     * 查找所有已发布的场景
     * 如查找所有可以观看的剧目
     */
    @Query("{'status': 'PUBLISHED', 'publishedAt': {$ne: null}}")
    List<Scenario> findAllPublishedScenarios();
    
    /**
     * 查找推荐的场景
     * 如查找精品推荐剧目
     */
    @Query("{'status': 'PUBLISHED', 'isRecommended': true}")
    List<Scenario> findRecommendedScenarios();
    
    /**
     * 根据用户特征查找适合的场景
     * 如根据观众喜好推荐合适的剧目
     */
    @Query("{'status': 'PUBLISHED', $and: [" +
           "  {$or: [{'category': ?0}, {?0: null}]}," +
           "  {$or: [{'difficultyLevel': ?1}, {?1: null}]}" +
           "]}")
    List<Scenario> findScenariosForUser(Scenario.ScenarioCategory category,
                                       Scenario.DifficultyLevel difficultyLevel);
    
    /**
     * 分页查询场景，支持多条件筛选
     * 如在剧目库中进行综合搜索
     */
    @Query("{ $and: [" +
           "  {$or: [{'title': {$regex: ?0, $options: 'i'}}, {?0: null}]}," +
           "  {$or: [{'category': ?1}, {?1: null}]}," +
           "  {$or: [{'status': ?2}, {?2: null}]}," +
           "  {$or: [{'difficultyLevel': ?3}, {?3: null}]}" +
           "]}")
    Page<Scenario> findScenariosWithFilters(String title,
                                           Scenario.ScenarioCategory category,
                                           Scenario.ScenarioStatus status,
                                           Scenario.DifficultyLevel difficultyLevel,
                                           Pageable pageable);
    
    /**
     * 根据创建者查找场景
     * 如查找某个编剧的所有作品
     */
    List<Scenario> findByCreatorIdOrderByCreatedAtDesc(Long creatorId);
    
    /**
     * 查找最近发布的场景
     * 如查找最新上映的剧目
     */
    @Query("{'status': 'PUBLISHED', 'publishedAt': {$gte: ?0}}")
    List<Scenario> findRecentlyPublishedScenarios(LocalDateTime since);
    
    /**
     * 根据相关法条查找场景
     * 如根据法律条文查找相关的生活场景
     */
    @Query("{'status': 'PUBLISHED', 'relatedArticles': ?0}")
    List<Scenario> findScenariosByRelatedArticle(String articleNumber);
    
    /**
     * 统计各类别场景数量
     * 如统计各个法律领域的场景分布
     * 注意：MongoDB聚合操作需要在Service层实现
     */
    // @Aggregation 管道需要在Service层实现
    // List<Object[]> countScenariosByCategory();
    
    /**
     * 统计各难度等级场景数量
     * 如统计不同难度的场景分布
     * 注意：MongoDB聚合操作需要在Service层实现
     */
    // @Aggregation 管道需要在Service层实现
    // List<Object[]> countScenariosByDifficultyLevel();
    
    /**
     * 检查场景编码是否存在
     * 如检查剧本编号是否重复
     */
    boolean existsByCode(String code);
    
    /**
     * 查找需要审核的场景
     * 如查找等待审查的剧本
     */
    List<Scenario> findByStatusOrderByCreatedAtAsc(Scenario.ScenarioStatus status);
    
    /**
     * 根据标签查找场景
     * 如根据主题标签查找相关场景
     */
    @Query("{'status': 'PUBLISHED', 'tags': {$in: [?0]}}")
    List<Scenario> findScenariosByTag(String tag);
    
    /**
     * 查找热门场景（根据参与人数等指标）
     * 如查找最受欢迎的剧目
     */
    @Query(value = "{'status': 'PUBLISHED'}", sort = "{'isRecommended': -1, 'sortOrder': 1}")
    List<Scenario> findPopularScenarios(Pageable pageable);
    
    /**
     * 搜索场景（支持关键词、分类、难度筛选）
     */
    @Query("{ 'available': true, $and: [" +
           "  {$or: [{'title': {$regex: ?0, $options: 'i'}}, {'description': {$regex: ?0, $options: 'i'}}, {?0: null}]}," +
           "  {$or: [{'category': ?1}, {?1: null}]}," +
           "  {$or: [{'difficultyLevel': ?2}, {?2: null}]}" +
           "]}")
    Page<Scenario> searchScenarios(String keyword, 
                                  String category, 
                                  String difficulty, 
                                  Pageable pageable);
    
    /**
     * 查找热门场景（基于时间段）
     */
    @Query(value = "{'available': true, 'createdAt': {$gte: ?0}}", sort = "{'isRecommended': -1}")
    List<Scenario> findPopularScenarios(LocalDateTime startDate, Pageable pageable);
    
    /**
     * 按分类统计场景数量
     */
    // MongoDB聚合操作需要在Service层实现
    // List<Object[]> countByCategory();
    
    /**
     * 根据分类统计场景数量
     * @param category 场景分类
     * @return 场景数量
     */
    long countByCategory(Scenario.ScenarioCategory category);
}