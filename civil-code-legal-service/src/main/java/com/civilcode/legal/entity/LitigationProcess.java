package com.civilcode.legal.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 诉讼流程实体 - 正义实现的完整轨迹
 * 
 * "诉讼如江河，从源头到入海，每一个环节都承载着对公正的追求"
 */
@Entity
@Table(name = "litigation_processes")
@Data
@EqualsAndHashCode(callSuper = false)
public class LitigationProcess {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 案件编号 - 每个诉讼的唯一标识
     */
    @Column(name = "case_number", unique = true, nullable = false)
    private String caseNumber;
    
    /**
     * 案件标题 - 争议的核心概括
     */
    @Column(name = "case_title", length = 500)
    private String caseTitle;
    
    /**
     * 案件类型 - 民事、刑事、行政等
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "case_type")
    private CaseType caseType;
    
    /**
     * 当前流程阶段 - 诉讼进行到的环节
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "current_stage")
    private LitigationStage currentStage = LitigationStage.PREPARATION;
    
    /**
     * 流程状态 - 进行中、已结案、中止等
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "process_status")
    private ProcessStatus processStatus = ProcessStatus.ACTIVE;
    
    /**
     * 审理法院 - 正义的殿堂
     */
    @Column(name = "court_name", length = 200)
    private String courtName;
    
    /**
     * 审判程序 - 一审、二审、再审等
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "trial_procedure")
    private TrialProcedure trialProcedure;
    
    /**
     * 当事人信息 - 诉讼的主角们
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "parties_info", columnDefinition = "JSON")
    private List<Map<String, Object>> partiesInfo;
    
    /**
     * 案件事实 - 争议的客观基础
     */
    @Lob
    @Column(name = "case_facts", columnDefinition = "TEXT")
    private String caseFacts;
    
    /**
     * 诉讼请求 - 当事人的主张
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "litigation_claims", columnDefinition = "JSON")
    private List<String> litigationClaims;
    
    /**
     * 争议焦点 - 分歧的核心
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "dispute_points", columnDefinition = "JSON")
    private List<String> disputePoints;
    
    /**
     * 适用法条 - 法律依据
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "applicable_laws", columnDefinition = "JSON")
    private List<Map<String, Object>> applicableLaws;
    
    /**
     * 证据清单 - 事实的支撑
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "evidence_list", columnDefinition = "JSON")
    private List<Map<String, Object>> evidenceList;
    
    /**
     * 诉讼费用 - 正义的成本
     */
    @Column(name = "litigation_fee", precision = 10, scale = 2)
    private BigDecimal litigationFee;
    
    /**
     * 流程步骤记录 - 每一步的详细轨迹
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "process_steps", columnDefinition = "JSON")
    private List<Map<String, Object>> processSteps;
    
    /**
     * 判决结果 - 正义的最终体现
     */
    @Lob
    @Column(name = "judgment_result", columnDefinition = "TEXT")
    private String judgmentResult;
    
    /**
     * 执行情况 - 判决的落实
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "execution_status", columnDefinition = "JSON")
    private Map<String, Object> executionStatus;
    
    /**
     * 用户ID - 体验者的标识
     */
    @Column(name = "user_id")
    private Long userId;
    
    /**
     * 模拟模式 - 教学、练习、考试等
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "simulation_mode")
    private SimulationMode simulationMode = SimulationMode.LEARNING;
    
    /**
     * 完成度 - 流程进展百分比
     */
    @Column(name = "completion_rate")
    private Integer completionRate = 0;
    
    /**
     * 学习评分 - 用户表现评价
     */
    @Column(name = "learning_score")
    private Integer learningScore;
    
    /**
     * 开始时间 - 诉讼启动时刻
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "start_time")
    private LocalDateTime startTime;
    
    /**
     * 结束时间 - 诉讼终结时刻
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "end_time")
    private LocalDateTime endTime;
    
    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (startTime == null) {
            startTime = LocalDateTime.now();
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    /**
     * 案件类型枚举
     */
    public enum CaseType {
        CIVIL("民事"),
        CRIMINAL("刑事"),
        ADMINISTRATIVE("行政"),
        COMMERCIAL("商事"),
        LABOR("劳动争议"),
        INTELLECTUAL_PROPERTY("知识产权");
        
        private final String description;
        
        CaseType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 诉讼阶段枚举 - 正义实现的步骤
     */
    public enum LitigationStage {
        PREPARATION("准备阶段"),
        FILING("立案"),
        SERVICE("送达"),
        RESPONSE("答辩"),
        EVIDENCE_EXCHANGE("证据交换"),
        MEDIATION("调解"),
        TRIAL_PREPARATION("庭前准备"),
        FIRST_HEARING("开庭审理"),
        DELIBERATION("合议庭评议"),
        JUDGMENT("宣判"),
        APPEAL_PERIOD("上诉期"),
        EXECUTION("执行"),
        COMPLETED("结案");
        
        private final String description;
        
        LitigationStage(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 流程状态枚举
     */
    public enum ProcessStatus {
        ACTIVE("进行中"),
        SUSPENDED("中止"),
        TERMINATED("终结"),
        COMPLETED("已结案"),
        APPEALED("已上诉");
        
        private final String description;
        
        ProcessStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 审判程序枚举
     */
    public enum TrialProcedure {
        FIRST_INSTANCE("一审"),
        SECOND_INSTANCE("二审"),
        RETRIAL("再审"),
        EXECUTION("执行");
        
        private final String description;
        
        TrialProcedure(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 模拟模式枚举
     */
    public enum SimulationMode {
        LEARNING("学习模式"),
        PRACTICE("练习模式"),
        EXAM("考试模式"),
        DEMO("演示模式");
        
        private final String description;
        
        SimulationMode(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}