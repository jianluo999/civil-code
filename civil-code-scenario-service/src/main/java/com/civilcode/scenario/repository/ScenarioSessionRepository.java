package com.civilcode.scenario.repository;

import com.civilcode.scenario.entity.ScenarioSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 场景会话数据访问接口
 * 如法庭档案管理员，精心保管每一个场景学习会话的完整记录
 */
@Repository
public interface ScenarioSessionRepository extends MongoRepository<ScenarioSession, String> {
    
    /**
     * 根据会话UUID查找会话
     * 如通过案件编号查找具体案件
     */
    Optional<ScenarioSession> findBySessionUuid(String sessionUuid);
    
    /**
     * 根据用户ID查找活跃会话
     * 如查找某个当事人正在进行的所有案件
     */
    @Query("{'userId': ?0, 'sessionStatus': {$in: ['ACTIVE', 'IN_PROGRESS']}}")
    List<ScenarioSession> findActiveSessionsByUserId(Long userId);
    
    /**
     * 根据用户ID和场景ID查找活跃会话
     * 如查找某个当事人在特定案件类型中的进行中案件
     */
    @Query("{'userId': ?0, 'scenarioId': ?1, 'sessionStatus': {$in: ['ACTIVE', 'IN_PROGRESS']}}")
    Optional<ScenarioSession> findActiveSessionByUserAndScenario(Long userId, String scenarioId);
    
    /**
     * 根据用户ID查找会话历史
     * 如查找某个当事人的所有案件历史
     */
    List<ScenarioSession> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    /**
     * 根据场景ID查找所有会话
     * 如查找某个案件类型的所有审理记录
     */
    List<ScenarioSession> findByScenarioIdOrderByCreatedAtDesc(String scenarioId);
    
    /**
     * 根据会话状态查找会话
     * 如查找所有已完成的案件
     */
    List<ScenarioSession> findBySessionStatus(ScenarioSession.SessionStatus sessionStatus);
    
    /**
     * 查找已完成的会话
     * 如查找所有结案的案件
     */
    @Query(value = "{'sessionStatus': 'COMPLETED'}", sort = "{'endedAt': -1}")
    List<ScenarioSession> findCompletedSessions();
    
    /**
     * 查找用户的已完成会话
     * 如查找某个当事人的所有结案记录
     */
    @Query(value = "{'userId': ?0, 'sessionStatus': 'COMPLETED'}", sort = "{'endedAt': -1}")
    List<ScenarioSession> findCompletedSessionsByUserId(Long userId);
    
    /**
     * 查找长时间未活动的会话
     * 如查找可能需要清理的长期未处理案件
     */
    @Query("{'sessionStatus': {$in: ['ACTIVE', 'IN_PROGRESS', 'PAUSED']}, 'lastActivityAt': {$lt: ?0}}")
    List<ScenarioSession> findInactiveSessions(LocalDateTime threshold);
    
    /**
     * 统计用户的会话数量
     * 如统计某个当事人参与的案件总数
     */
    long countByUserId(Long userId);
    
    // TODO: 以下复杂查询方法需要转换为MongoDB语法，暂时注释以便启动服务
    
    /*
     * 统计用户的已完成会话数量
     * 如统计某个当事人的结案数量
     */
    /*
    @Query("{'userId': ?0, 'sessionStatus': 'COMPLETED'}")
    long countCompletedSessionsByUserId(Long userId);
    */
    
    /*
     * 统计场景的会话数量
     * 如统计某个案件类型的审理总数
     */
    /*
    long countByScenarioId(String scenarioId);
    */
    
    // 更多复杂查询方法暂时注释...
    // 可以在服务正常启动后逐步添加
}