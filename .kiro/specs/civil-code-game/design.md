# 民法典生活游戏设计文档

## 概述

本设计文档基于需求文档，详细阐述了民法典生活游戏的系统架构、核心组件、数据模型、用户界面设计和技术实现方案。系统不仅是技术的实现，更是法律哲学的数字化表达——通过代码诠释正义，用算法承载公平，让每一个交互都体现法律的理性之美和人文关怀。

### 设计哲学

**正义的算法化表达**：系统的每一个判断逻辑都体现着法律的公正原则，让机器也能理解什么是公平、什么是正义。

**权利的数字化保护**：在虚拟世界中构建完整的权利体系，让用户在游戏中感受到权利的神圣不可侵犯。

**秩序的美学呈现**：通过优雅的界面设计和流畅的交互体验，展现法律秩序的内在美感。

**智慧的传承载体**：系统承载着千年法律智慧的传承，让古老的法理在现代技术中焕发新的生命力。

## 架构设计

### 整体架构

系统采用前后端分离的微服务架构，主要包括以下层次：

```mermaid
graph TB
    A[前端层 - Vue3] --> B[API网关 - Spring Cloud Gateway]
    B --> C[业务服务层]
    C --> D[数据访问层]
    C --> E[缓存层 - Redis]
    D --> F[数据存储层]
    
    subgraph "业务服务层"
        C1[用户服务]
        C2[场景服务]
        C3[案例服务]
        C4[学习服务]
        C5[社区服务]
        C6[法律服务]
        C7[AI扩展服务]
    end
    
    subgraph "数据存储层"
        F1[MySQL - 业务数据]
        F2[MongoDB - 文档数据]
        F3[Elasticsearch - 搜索引擎]
        F4[Vector DB - 向量数据库]
        F5[MinIO - 文件存储]
    end
```

### 核心服务架构

#### 1. 用户服务 (User Service)
- **功能**：用户注册、登录、个人信息管理、权限控制
- **技术栈**：SpringBoot3 + Spring Security + JWT
- **数据存储**：MySQL (用户基本信息) + Redis (会话缓存)

#### 2. 场景服务 (Scenario Service)
- **功能**：生活场景管理、场景触发、互动逻辑
- **技术栈**：SpringBoot3 + Spring State Machine
- **数据存储**：MySQL (场景配置) + MongoDB (场景内容)

#### 3. 案例服务 (Case Service)
- **功能**：案例管理、裁判文书解析、案例推荐
- **技术栈**：SpringBoot3 + Apache Tika + NLP工具
- **数据存储**：MongoDB (案例文档) + Elasticsearch (全文搜索)

#### 4. 学习服务 (Learning Service)
- **功能**：学习进度跟踪、成就系统、个性化推荐
- **技术栈**：SpringBoot3 + Spring Data JPA
- **数据存储**：MySQL (学习记录) + Redis (实时数据)

#### 5. 社区服务 (Community Service)
- **功能**：用户互动、讨论区、活动管理
- **技术栈**：SpringBoot3 + WebSocket + RabbitMQ
- **数据存储**：MySQL (社区数据) + Redis (实时消息)

#### 6. 法律服务 (Legal Service)
- **功能**：法条管理、知识图谱、法律咨询
- **技术栈**：SpringBoot3 + Neo4j + Apache Jena
- **数据存储**：Neo4j (知识图谱) + MySQL (法条数据)

#### 7. AI扩展服务 (AI Extension Service)
- **功能**：预留AI接口、向量搜索、智能问答
- **技术栈**：SpringBoot3 + Python集成 + FastAPI
- **数据存储**：Vector DB (向量数据) + Redis (模型缓存)

## 组件设计

### 前端组件架构

```mermaid
graph TD
    A[App.vue] --> B[Layout组件]
    B --> C[Header组件]
    B --> D[Sidebar组件]
    B --> E[Main组件]
    
    E --> F[城市场景组件]
    E --> G[学习中心组件]
    E --> H[案例库组件]
    E --> I[社区组件]
    E --> J[个人中心组件]
    
    F --> F1[住宅区场景]
    F --> F2[商业区场景]
    F --> F3[学校场景]
    F --> F4[医院场景]
    
    G --> G1[法条学习]
    G --> G2[互动练习]
    G --> G3[进度跟踪]
    
    H --> H1[案例浏览]
    H --> H2[案例搜索]
    H --> H3[案例分析]
```

### 核心业务组件

#### 1. 虚拟城市引擎
```typescript
interface VirtualCity {
  districts: District[];
  currentUser: User;
  activeScenarios: Scenario[];
  
  // 场景触发机制
  triggerScenario(location: Location, user: User): Scenario;
  
  // 用户行为追踪
  trackUserAction(action: UserAction): void;
  
  // 法条关联
  linkLegalArticle(scenario: Scenario): LegalArticle[];
}
```

#### 2. 场景互动引擎
```typescript
interface ScenarioEngine {
  // 场景状态管理
  currentState: ScenarioState;
  availableChoices: Choice[];
  
  // 选择处理
  processChoice(choice: Choice): ScenarioResult;
  
  // 法律后果模拟
  simulateLegalConsequence(choice: Choice): Consequence;
  
  // 学习内容推送
  pushLearningContent(result: ScenarioResult): LearningContent;
}
```

#### 3. 案例分析引擎
```typescript
interface CaseAnalysisEngine {
  // 案例解析 - 从文字中提炼法律的精神内核
  parseJudgmentDocument(document: string): ParsedCase;
  
  // 相似案例推荐 - 在历史的回响中寻找正义的轨迹
  findSimilarCases(currentCase: Case): Case[];
  
  // 法条关联分析 - 编织法律条文间的逻辑之网
  analyzeLegalArticles(case: Case): LegalArticleAnalysis;
  
  // 可视化生成 - 让抽象的法理具象为美的形式
  generateVisualization(case: Case): Visualization;
  
  // 正义度量 - 量化每个判决中正义的分量
  measureJusticeLevel(case: Case): JusticeMetrics;
  
  // 人文关怀分析 - 发现判决中的温度与情感
  analyzeHumanConcern(case: Case): HumanConcernAnalysis;
}
```

#### 4. 法律哲学引擎
```typescript
interface LegalPhilosophyEngine {
  // 正义原则映射 - 将抽象的正义原则转化为具体的系统规则
  mapJusticePrinciples(scenario: Scenario): JusticePrinciple[];
  
  // 道德推理 - 在法律条文背后探寻道德的根基
  performMoralReasoning(dilemma: MoralDilemma): MoralJudgment;
  
  // 权利冲突调解 - 在权利碰撞中寻找平衡点
  resolveRightsConflict(conflict: RightsConflict): Resolution;
  
  // 法理美学生成 - 为每个法律概念创造美的表达
  generateLegalAesthetics(concept: LegalConcept): AestheticRepresentation;
  
  // 智慧传承 - 连接古今法律智慧的桥梁
  connectWisdomTradition(modernCase: Case): WisdomConnection;
}
```

## 数据模型设计

### 核心实体关系图

```mermaid
erDiagram
    USER ||--o{ USER_PROFILE : has
    USER ||--o{ LEARNING_RECORD : creates
    USER ||--o{ COMMUNITY_POST : publishes
    
    SCENARIO ||--o{ SCENARIO_CHOICE : contains
    SCENARIO ||--|| LEGAL_ARTICLE : references
    SCENARIO_CHOICE ||--o{ CHOICE_CONSEQUENCE : leads_to
    
    CASE ||--o{ CASE_LEGAL_ARTICLE : cites
    CASE ||--|| JUDGMENT_DOCUMENT : based_on
    
    LEGAL_ARTICLE ||--o{ KNOWLEDGE_GRAPH_NODE : represents
    KNOWLEDGE_GRAPH_NODE ||--o{ KNOWLEDGE_GRAPH_EDGE : connects
    
    LEARNING_RECORD ||--|| USER : belongs_to
    LEARNING_RECORD ||--|| LEGAL_ARTICLE : studies
    
    USER {
        bigint id PK
        string username
        string email
        string password_hash
        enum user_type
        datetime created_at
        datetime updated_at
    }
    
    USER_PROFILE {
        bigint id PK
        bigint user_id FK
        int age
        string occupation
        string education
        json life_status
        json preferences
    }
    
    SCENARIO {
        bigint id PK
        string title
        text description
        enum category
        json location_config
        json trigger_conditions
        text background_story
        datetime created_at
    }
    
    SCENARIO_CHOICE {
        bigint id PK
        bigint scenario_id FK
        string choice_text
        text legal_basis
        json consequences
        boolean is_correct
        int order_index
    }
    
    LEGAL_ARTICLE {
        bigint id PK
        string article_number
        text content
        enum category
        json keywords
        text explanation
        datetime effective_date
    }
    
    CASE {
        bigint id PK
        string case_number
        string title
        text summary
        enum case_type
        json parties
        text legal_issues
        text judgment_result
        datetime judgment_date
    }
    
    JUDGMENT_DOCUMENT {
        bigint id PK
        bigint case_id FK
        text full_text
        json structured_data
        string file_path
        datetime upload_date
    }
    
    LEARNING_RECORD {
        bigint id PK
        bigint user_id FK
        bigint article_id FK
        enum learning_type
        json progress_data
        int score
        datetime learned_at
    }
```

### 关键数据结构

#### 1. 场景配置数据结构
```json
{
  "scenarioId": "housing_purchase_001",
  "title": "首次购房记",
  "category": "property_rights",
  "location": {
    "district": "residential",
    "building": "real_estate_agency"
  },
  "triggerConditions": {
    "userAge": {"min": 22, "max": 65},
    "userStatus": ["single", "married"],
    "previousScenarios": []
  },
  "storyFlow": [
    {
      "step": 1,
      "description": "你来到房产中介，看中了一套二手房...",
      "choices": [
        {
          "id": "choice_1",
          "text": "立即签订购房合同",
          "legalBasis": "民法典第464条",
          "consequences": {
            "immediate": "签订合同",
            "potential_risks": ["合同陷阱", "产权问题"]
          }
        },
        {
          "id": "choice_2", 
          "text": "要求查看房屋产权证书",
          "legalBasis": "民法典第209条",
          "consequences": {
            "immediate": "核实产权",
            "benefits": ["避免产权纠纷", "保护合法权益"]
          }
        }
      ]
    }
  ],
  "relatedArticles": ["第209条", "第464条", "第470条"],
  "learningObjectives": [
    "了解不动产物权登记制度",
    "掌握合同订立的基本原则",
    "学会保护购房者权益"
  ]
}
```

#### 2. 案例数据结构
```json
{
  "caseId": "case_2023_001",
  "title": "小区停车位归属纠纷案",
  "category": "property_rights",
  "parties": {
    "plaintiff": "业主张某",
    "defendant": "物业公司"
  },
  "caseBackground": {
    "summary": "业主购买商品房后，发现小区停车位被物业公司对外出租...",
    "keyFacts": [
      "开发商未明确停车位归属",
      "物业公司擅自出租停车位",
      "业主认为停车位应属业主共有"
    ]
  },
  "legalIssues": [
    "小区停车位的归属问题",
    "物业公司是否有权出租停车位",
    "业主共有权的范围"
  ],
  "applicableLaw": [
    {
      "article": "第275条",
      "content": "建筑区划内，规划用于停放汽车的车位、车库的归属...",
      "relevance": "直接适用"
    }
  ],
  "judgmentResult": {
    "ruling": "停车位归业主共有，物业公司停止对外出租",
    "reasoning": "根据民法典第275条规定...",
    "compensation": "退还不当收益"
  },
  "lifeInsights": [
    "购房时要明确停车位归属",
    "业主有权监督物业公司行为",
    "共有权益需要业主共同维护"
  ],
  "relatedCases": ["case_2022_156", "case_2023_089"],
  "multimedia": {
    "images": ["parking_lot.jpg", "property_certificate.jpg"],
    "videos": ["court_hearing.mp4"],
    "animations": ["ownership_explanation.gif"]
  }
}
```

## 用户界面设计

### 设计原则

1. **生活化界面**：采用贴近生活的视觉设计，在日常中发现法律的诗意
2. **直观操作**：简化操作流程，让复杂的法理变得触手可及
3. **情景代入**：通过角色扮演感受法律主体的尊严与责任
4. **渐进式学习**：如登山般层层递进，在攀登中领悟法律的高度
5. **多媒体融合**：用艺术的语言诠释法律的理性与感性

### 美学理念

**对称与平衡**：界面设计体现法律天平的对称美学，每一个元素的布局都追求视觉与逻辑的平衡。

**光影与层次**：用光影效果表现法律的明暗对比，正义之光照亮黑暗，层次分明地展现法律关系的复杂性。

**色彩的象征**：
- 深蓝色代表法律的庄严与理性
- 金色象征正义的光辉与权威  
- 绿色体现生命权的珍贵与和谐
- 红色警示违法的危险与后果

**动效的哲学**：每一个动画效果都有其深层含义——权利的流转如水般自然，义务的承担如山般厚重，正义的实现如光般迅速而准确。

### 主要界面设计

#### 1. 虚拟城市主界面
```vue
<template>
  <div class="virtual-city">
    <!-- 城市全景 -->
    <div class="city-panorama">
      <CityMap 
        :districts="cityDistricts"
        :user-location="userLocation"
        @district-click="enterDistrict"
      />
    </div>
    
    <!-- 用户状态栏 -->
    <UserStatusBar 
      :user="currentUser"
      :achievements="userAchievements"
      :legal-knowledge-level="legalLevel"
    />
    
    <!-- 场景提示 -->
    <ScenarioNotification 
      v-if="availableScenarios.length > 0"
      :scenarios="availableScenarios"
      @scenario-select="startScenario"
    />
    
    <!-- 快捷功能 -->
    <QuickActions>
      <ActionButton icon="book" @click="openLearningCenter">学习中心</ActionButton>
      <ActionButton icon="case" @click="openCaseLibrary">案例库</ActionButton>
      <ActionButton icon="community" @click="openCommunity">社区</ActionButton>
      <ActionButton icon="help" @click="openLegalAid">法律援助</ActionButton>
    </QuickActions>
  </div>
</template>
```

#### 2. 场景互动界面
```vue
<template>
  <div class="scenario-interaction" :class="scenarioMood">
    <!-- 场景背景 - 每个背景都是一幅法律生活的画卷 -->
    <ScenarioBackground 
      :scenario="currentScenario" 
      :lighting="scenarioLighting"
      :atmosphere="legalAtmosphere"
    />
    
    <!-- 正义天平 - 始终提醒用户权衡利弊 -->
    <JusticeScale 
      :left-weight="currentChoiceWeight.left"
      :right-weight="currentChoiceWeight.right"
      :balance-state="justiceBalance"
    />
    
    <!-- 角色对话 - 每句话都承载着法律的温度 -->
    <DialogueBox 
      :characters="scenarioCharacters"
      :current-dialogue="currentDialogue"
      :emotional-tone="dialogueEmotion"
      @dialogue-complete="showChoices"
    />
    
    <!-- 选择面板 - 人生的十字路口，法律的分水岭 -->
    <ChoicePanel 
      v-if="showChoicePanel"
      :choices="availableChoices"
      :moral-implications="choiceMorality"
      @choice-select="processChoice"
      @choice-hover="previewConsequences"
    />
    
    <!-- 法律智慧卡片 - 古今法理的对话 -->
    <LegalWisdomCard 
      v-if="showLegalCard"
      :article="relatedArticle"
      :philosophical-context="articlePhilosophy"
      :historical-wisdom="ancientWisdom"
      @close="closeLegalCard"
    />
    
    <!-- 结果展示 - 选择的回响，正义的回音 -->
    <ResultDisplay 
      v-if="showResult"
      :result="choiceResult"
      :consequences="legalConsequences"
      :justice-impact="justiceImpact"
      :moral-reflection="moralReflection"
      @continue="nextStep"
    />
    
    <!-- 法理诗句 - 在关键时刻显现的法律格言 -->
    <LegalPoetry 
      v-if="showPoetry"
      :verse="currentLegalVerse"
      :author="verseAuthor"
      :context="poetryContext"
    />
  </div>
</template>

<style scoped>
.scenario-interaction {
  /* 基础布局体现法律的秩序美 */
  display: grid;
  grid-template-areas: 
    "scale background background"
    "dialogue dialogue dialogue"
    "choices choices choices"
    "wisdom wisdom wisdom";
  grid-template-columns: 200px 1fr 200px;
  min-height: 100vh;
  background: linear-gradient(135deg, 
    var(--justice-blue) 0%, 
    var(--wisdom-gold) 50%, 
    var(--harmony-green) 100%);
}

.scenario-interaction.solemn {
  /* 庄严场景 - 法庭、仲裁等 */
  filter: contrast(1.2) brightness(0.9);
}

.scenario-interaction.warm {
  /* 温馨场景 - 家庭、社区等 */
  filter: sepia(0.1) brightness(1.1);
}

.scenario-interaction.tense {
  /* 紧张场景 - 冲突、纠纷等 */
  animation: subtle-pulse 3s ease-in-out infinite;
}

@keyframes subtle-pulse {
  0%, 100% { box-shadow: inset 0 0 20px rgba(255, 0, 0, 0.1); }
  50% { box-shadow: inset 0 0 40px rgba(255, 0, 0, 0.2); }
}
</style>
```

#### 3. 案例学习界面
```vue
<template>
  <div class="case-study">
    <!-- 案例导航 -->
    <CaseNavigation 
      :categories="caseCategories"
      :current-category="selectedCategory"
      @category-change="filterCases"
    />
    
    <!-- 案例列表 -->
    <CaseList 
      :cases="filteredCases"
      :loading="loading"
      @case-select="openCase"
    />
    
    <!-- 案例详情 -->
    <CaseDetail 
      v-if="selectedCase"
      :case="selectedCase"
      :judgment-document="judgmentDocument"
      @related-case="loadRelatedCase"
    />
    
    <!-- 可视化分析 -->
    <CaseVisualization 
      :case-data="selectedCase"
      :analysis-result="analysisResult"
    />
    
    <!-- 学习笔记 -->
    <StudyNotes 
      :case-id="selectedCase.id"
      :user-notes="userNotes"
      @save-note="saveStudyNote"
    />
  </div>
</template>
```

## 技术实现方案

### 后端技术栈

#### 1. 核心框架
- **SpringBoot 3.2+**：主要应用框架
- **Spring Cloud 2023.x**：微服务治理
- **Spring Security 6.x**：安全认证
- **Spring Data JPA**：数据访问层

#### 2. 数据存储
- **MySQL 8.0+**：主要业务数据存储
- **MongoDB 6.0+**：文档和非结构化数据
- **Redis 7.0+**：缓存和会话存储
- **Elasticsearch 8.x**：全文搜索引擎
- **Neo4j 5.x**：知识图谱存储
- **Milvus/Weaviate**：向量数据库（AI扩展）

#### 3. 消息队列
- **RabbitMQ**：异步消息处理
- **Apache Kafka**：大数据流处理

#### 4. 文件存储
- **MinIO**：对象存储服务
- **FastDFS**：分布式文件系统

### 前端技术栈

#### 1. 核心框架
- **Vue 3.4+**：前端框架，如法律条文般结构清晰
- **TypeScript 5.x**：类型安全，如法律定义般精确无误
- **Vite 5.x**：构建工具，如正义般快速而准确
- **Pinia**：状态管理，如法律体系般井然有序

#### 2. UI组件库
- **Element Plus**：基础组件库，构建界面的基石
- **Ant Design Vue**：企业级组件，体现专业的法律品质
- **自定义组件**：场景化专用组件，每一个都是法律美学的体现

#### 3. 可视化库
- **ECharts 5.x**：数据可视化，让数字诉说正义的故事
- **D3.js**：自定义图表，绘制法律关系的复杂之美
- **Three.js**：3D场景渲染，构建立体的法律世界
- **Lottie**：动画效果，让法理如诗般流动
- **Particles.js**：粒子效果，象征法律精神的无处不在

#### 4. 美学增强库
- **GSAP**：高级动画库，创造如交响乐般的交互体验
- **Framer Motion**：动效库，让每个动作都有法理的韵律
- **Canvas API**：自定义绘图，手绘正义的轮廓
- **Web Audio API**：音效处理，为法律场景配上恰当的音乐

#### 5. 哲学工具库
- **Axios**：HTTP客户端，连接现实与虚拟的桥梁
- **Day.js**：日期处理，记录法律时效的每一刻
- **Lodash**：工具函数，如法律原则般实用而优雅
- **Socket.io**：实时通信，让正义的声音即时传达

### 部署架构

#### 1. 容器化部署
```yaml
# docker-compose.yml
version: '3.8'
services:
  # API网关
  gateway:
    image: civil-code-game/gateway:latest
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
    depends_on:
      - redis
      - mysql
  
  # 用户服务
  user-service:
    image: civil-code-game/user-service:latest
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - DATABASE_URL=jdbc:mysql://mysql:3306/civil_code_game
    depends_on:
      - mysql
      - redis
  
  # 场景服务
  scenario-service:
    image: civil-code-game/scenario-service:latest
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - MONGODB_URI=mongodb://mongodb:27017/scenarios
    depends_on:
      - mongodb
  
  # 数据库服务
  mysql:
    image: mysql:8.0
    environment:
      - MYSQL_ROOT_PASSWORD=root_password
      - MYSQL_DATABASE=civil_code_game
    volumes:
      - mysql_data:/var/lib/mysql
  
  mongodb:
    image: mongo:6.0
    volumes:
      - mongodb_data:/data/db
  
  redis:
    image: redis:7.0
    volumes:
      - redis_data:/data
  
  elasticsearch:
    image: elasticsearch:8.11.0
    environment:
      - discovery.type=single-node
      - xpack.security.enabled=false
    volumes:
      - es_data:/usr/share/elasticsearch/data

volumes:
  mysql_data:
  mongodb_data:
  redis_data:
  es_data:
```

#### 2. Kubernetes部署
```yaml
# k8s-deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: civil-code-game-app
spec:
  replicas: 3
  selector:
    matchLabels:
      app: civil-code-game
  template:
    metadata:
      labels:
        app: civil-code-game
    spec:
      containers:
      - name: app
        image: civil-code-game/app:latest
        ports:
        - containerPort: 8080
        env:
        - name: SPRING_PROFILES_ACTIVE
          value: "k8s"
        - name: DATABASE_URL
          valueFrom:
            secretKeyRef:
              name: db-secret
              key: url
        resources:
          requests:
            memory: "512Mi"
            cpu: "250m"
          limits:
            memory: "1Gi"
            cpu: "500m"
---
apiVersion: v1
kind: Service
metadata:
  name: civil-code-game-service
spec:
  selector:
    app: civil-code-game
  ports:
  - port: 80
    targetPort: 8080
  type: LoadBalancer
```

## 错误处理

### 统一异常处理
```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException e) {
        ErrorResponse error = ErrorResponse.builder()
            .code(e.getErrorCode())
            .message(e.getMessage())
            .timestamp(LocalDateTime.now())
            .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
    
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(ValidationException e) {
        ErrorResponse error = ErrorResponse.builder()
            .code("VALIDATION_ERROR")
            .message("输入数据验证失败")
            .details(e.getValidationErrors())
            .timestamp(LocalDateTime.now())
            .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception e) {
        log.error("未处理的异常", e);
        ErrorResponse error = ErrorResponse.builder()
            .code("INTERNAL_ERROR")
            .message("系统内部错误，请稍后重试")
            .timestamp(LocalDateTime.now())
            .build();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
```

### 前端错误处理
```typescript
// 全局错误处理
app.config.errorHandler = (err: Error, instance, info) => {
  console.error('Vue错误:', err, info);
  
  // 发送错误报告
  errorReportService.report({
    error: err.message,
    stack: err.stack,
    component: instance?.$options.name,
    info: info,
    timestamp: new Date().toISOString()
  });
  
  // 用户友好提示
  ElMessage.error('系统出现异常，请刷新页面重试');
};

// HTTP错误拦截
axios.interceptors.response.use(
  response => response,
  error => {
    const { status, data } = error.response || {};
    
    switch (status) {
      case 401:
        ElMessage.error('登录已过期，请重新登录');
        router.push('/login');
        break;
      case 403:
        ElMessage.error('权限不足，无法访问');
        break;
      case 500:
        ElMessage.error('服务器错误，请稍后重试');
        break;
      default:
        ElMessage.error(data?.message || '网络错误，请检查网络连接');
    }
    
    return Promise.reject(error);
  }
);
```

## 法律美学实现细节

### 视觉语言系统

#### 1. 法律概念的视觉化
```typescript
interface LegalConceptVisualization {
  // 权利的视觉表达 - 如光芒般闪耀
  visualizeRights(rights: Right[]): VisualElement {
    return {
      shape: 'radiant-circle',
      color: 'golden-light',
      animation: 'gentle-pulse',
      symbolism: '权利如太阳般照耀每个人'
    };
  }
  
  // 义务的视觉表达 - 如大地般承载
  visualizeObligations(obligations: Obligation[]): VisualElement {
    return {
      shape: 'solid-foundation',
      color: 'earth-brown',
      texture: 'stable-pattern',
      symbolism: '义务如大地般承载责任'
    };
  }
  
  // 正义的视觉表达 - 如天平般平衡
  visualizeJustice(justiceLevel: number): VisualElement {
    return {
      shape: 'balanced-scale',
      color: `hsl(${justiceLevel * 60}, 70%, 50%)`, // 从红到绿的渐变
      animation: 'balance-sway',
      symbolism: '正义在动态平衡中实现'
    };
  }
}
```

#### 2. 情感化的法律场景
```scss
// 法律情感色彩系统
:root {
  // 正义系列
  --justice-primary: #1e3a8a;    // 深邃的正义蓝
  --justice-light: #3b82f6;      // 希望的天空蓝
  --justice-glow: #60a5fa;       // 智慧的光芒蓝
  
  // 温情系列  
  --warmth-family: #f59e0b;      // 家庭的温暖金
  --warmth-care: #fbbf24;        // 关爱的柔和黄
  --warmth-protection: #fcd34d;  // 保护的守护光
  
  // 庄严系列
  --solemnity-court: #374151;    // 法庭的庄严灰
  --solemnity-law: #4b5563;      // 法律的威严色
  --solemnity-judgment: #6b7280; // 判决的公正灰
  
  // 和谐系列
  --harmony-nature: #059669;     // 自然的和谐绿
  --harmony-peace: #10b981;      // 和平的宁静绿
  --harmony-balance: #34d399;    // 平衡的生命绿
}

// 场景情感渲染
.scenario-emotional-layer {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  
  &.justice-moment {
    background: radial-gradient(
      circle at center,
      rgba(30, 58, 138, 0.1) 0%,
      rgba(59, 130, 246, 0.05) 50%,
      transparent 100%
    );
    animation: justice-aura 4s ease-in-out infinite;
  }
  
  &.moral-dilemma {
    background: linear-gradient(
      45deg,
      rgba(239, 68, 68, 0.1) 0%,
      rgba(245, 158, 11, 0.1) 50%,
      rgba(16, 185, 129, 0.1) 100%
    );
    animation: moral-tension 3s ease-in-out infinite alternate;
  }
}

@keyframes justice-aura {
  0%, 100% { opacity: 0.3; transform: scale(1); }
  50% { opacity: 0.6; transform: scale(1.02); }
}

@keyframes moral-tension {
  0% { filter: hue-rotate(0deg); }
  100% { filter: hue-rotate(30deg); }
}
```

### 交互哲学设计

#### 1. 选择的重量感
```typescript
interface ChoiceWeightSystem {
  // 为每个选择赋予道德重量
  calculateMoralWeight(choice: Choice): MoralWeight {
    const factors = {
      consequenceGravity: this.assessConsequences(choice.consequences),
      affectedParties: this.countAffectedParties(choice),
      legalPrecedent: this.evaluatePrecedent(choice),
      socialImpact: this.measureSocialImpact(choice)
    };
    
    return {
      weight: this.computeWeight(factors),
      visualization: this.createWeightVisualization(factors),
      hapticFeedback: this.generateHapticPattern(factors)
    };
  }
  
  // 选择时的视觉反馈
  renderChoiceWeight(weight: MoralWeight): VisualFeedback {
    return {
      buttonPressure: weight.weight * 0.1, // 按钮下沉深度
      colorIntensity: weight.weight * 0.8,  // 颜色饱和度
      glowRadius: weight.weight * 5,        // 光晕半径
      animationSpeed: 1 / weight.weight     // 动画速度反比
    };
  }
}
```

#### 2. 时间的法律意义
```typescript
interface LegalTimeSystem {
  // 诉讼时效的视觉化
  visualizeLimitationPeriod(startDate: Date, limitYears: number): TimeVisualization {
    const remaining = this.calculateRemainingTime(startDate, limitYears);
    
    return {
      clockType: 'hourglass', // 沙漏象征时间流逝
      sandColor: remaining > 0.5 ? 'golden' : 'crimson',
      flowSpeed: 1 / remaining, // 时间越少流速越快
      warningPulse: remaining < 0.1 // 临近时效时脉动警告
    };
  }
  
  // 合同期限的诗意表达
  visualizeContractDuration(contract: Contract): PoetryVisualization {
    const metaphors = {
      shortTerm: '如春花般短暂而美好',
      mediumTerm: '如四季般循环而稳定', 
      longTerm: '如山川般持久而深远',
      perpetual: '如星辰般永恒而闪耀'
    };
    
    return {
      metaphor: metaphors[this.classifyDuration(contract.duration)],
      visualStyle: this.createDurationAesthetics(contract),
      backgroundMusic: this.selectDurationMusic(contract)
    };
  }
}
```

### 法律智慧的传承表达

#### 1. 古今对话系统
```typescript
interface WisdomDialogueSystem {
  // 连接古代法理与现代条文
  createWisdomBridge(modernArticle: LegalArticle): WisdomBridge {
    const ancientWisdom = this.findAncientWisdom(modernArticle);
    const philosophers = this.getRelevantPhilosophers(modernArticle);
    
    return {
      ancientQuote: ancientWisdom.quote,
      philosopher: ancientWisdom.author,
      modernInterpretation: this.interpretForModern(ancientWisdom),
      visualConnection: this.createTimeBridge(ancientWisdom, modernArticle),
      dialogueAnimation: this.animateWisdomFlow(ancientWisdom, modernArticle)
    };
  }
  
  // 法理诗句生成
  generateLegalPoetry(legalConcept: LegalConcept): LegalPoetry {
    const templates = {
      rights: '权利如{metaphor}，{action}于{domain}之中',
      obligations: '义务似{metaphor}，{action}在{domain}之上',
      justice: '正义若{metaphor}，{action}于{domain}之间'
    };
    
    return {
      verse: this.fillTemplate(templates[legalConcept.type], legalConcept),
      rhythm: this.createRhythm(legalConcept),
      calligraphy: this.generateCalligraphy(legalConcept),
      backgroundImagery: this.selectImagery(legalConcept)
    };
  }
}
```

### 数据的诗意存储

#### 1. 知识图谱的美学结构
```cypher
// Neo4j中的法律美学建模
CREATE (justice:Concept {
  name: "正义",
  essence: "法律的灵魂",
  visualization: "天平与光芒",
  color: "#1e3a8a",
  symbol: "⚖️"
})

CREATE (fairness:Concept {
  name: "公平", 
  essence: "正义的体现",
  visualization: "均匀的分配",
  color: "#059669",
  symbol: "🤝"
})

CREATE (order:Concept {
  name: "秩序",
  essence: "社会的基石", 
  visualization: "有序的排列",
  color: "#374151",
  symbol: "🏛️"
})

// 创建美学关系
CREATE (justice)-[:MANIFESTS_AS {
  relationship: "正义通过公平得以彰显",
  visualization: "golden_thread",
  strength: 0.9
}]->(fairness)

CREATE (fairness)-[:MAINTAINS {
  relationship: "公平维护社会秩序",
  visualization: "supporting_pillars", 
  strength: 0.8
}]->(order)

// 法条的诗意标注
MATCH (article:LegalArticle {number: "第1条"})
SET article.poetry = "法律之源，如江河之始，润泽万物而不争"
SET article.metaphor = "江河之源"
SET article.emotion = "庄严而温和"
```

## 测试策略

### 美学测试框架
```typescript
describe('法律美学测试', () => {
  test('正义天平的平衡动画应该体现公正', async () => {
    const scale = new JusticeScale();
    const leftWeight = 0.6;
    const rightWeight = 0.4;
    
    scale.setWeights(leftWeight, rightWeight);
    
    // 测试视觉平衡
    expect(scale.getTiltAngle()).toBeCloseTo(-12); // 向重的一边倾斜
    expect(scale.getBalanceColor()).toBe('#f59e0b'); // 不平衡时显示警告色
    
    // 测试平衡时的美学效果
    scale.setWeights(0.5, 0.5);
    expect(scale.getTiltAngle()).toBe(0);
    expect(scale.getBalanceColor()).toBe('#059669'); // 平衡时显示和谐绿
    expect(scale.getGlowIntensity()).toBeGreaterThan(0.8); // 平衡时发出正义之光
  });
  
  test('法律诗句应该与法条内容相呼应', () => {
    const article = new LegalArticle('第1条', '为了保护民事主体的合法权益...');
    const poetry = wisdomSystem.generatePoetry(article);
    
    expect(poetry.verse).toContain('权益');
    expect(poetry.metaphor).toBeDefined();
    expect(poetry.emotion).toMatch(/庄严|温和|坚定/);
    expect(poetry.rhythm).toHaveProperty('beats');
  });
});
```

### 单元测试
```java
@ExtendWith(MockitoExtension.class)
class ScenarioServiceTest {
    
    @Mock
    private ScenarioRepository scenarioRepository;
    
    @Mock
    private LegalArticleService legalArticleService;
    
    @InjectMocks
    private ScenarioService scenarioService;
    
    @Test
    void shouldTriggerScenarioWhenConditionsMet() {
        // Given
        User user = createTestUser();
        Location location = new Location("residential", "real_estate_agency");
        Scenario expectedScenario = createTestScenario();
        
        when(scenarioRepository.findByLocationAndTriggerConditions(location, user))
            .thenReturn(Optional.of(expectedScenario));
        
        // When
        Optional<Scenario> result = scenarioService.triggerScenario(location, user);
        
        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(expectedScenario.getId());
        verify(scenarioRepository).findByLocationAndTriggerConditions(location, user);
    }
}
```

### 集成测试
```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
class ScenarioControllerIntegrationTest {
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Autowired
    private ScenarioRepository scenarioRepository;
    
    @Test
    void shouldReturnAvailableScenarios() {
        // Given
        Scenario scenario = createAndSaveTestScenario();
        String url = "/api/scenarios/available?userId=1&location=residential";
        
        // When
        ResponseEntity<List<ScenarioDto>> response = restTemplate.exchange(
            url, HttpMethod.GET, null, 
            new ParameterizedTypeReference<List<ScenarioDto>>() {}
        );
        
        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0).getId()).isEqualTo(scenario.getId());
    }
}
```

### 前端测试
```typescript
// 组件测试
import { mount } from '@vue/test-utils';
import { describe, it, expect, vi } from 'vitest';
import ScenarioChoice from '@/components/ScenarioChoice.vue';

describe('ScenarioChoice', () => {
  it('should emit choice-select when choice is clicked', async () => {
    const choices = [
      { id: '1', text: '选择A', legalBasis: '第1条' },
      { id: '2', text: '选择B', legalBasis: '第2条' }
    ];
    
    const wrapper = mount(ScenarioChoice, {
      props: { choices }
    });
    
    await wrapper.find('[data-testid="choice-1"]').trigger('click');
    
    expect(wrapper.emitted('choice-select')).toBeTruthy();
    expect(wrapper.emitted('choice-select')[0]).toEqual([choices[0]]);
  });
});

// E2E测试
import { test, expect } from '@playwright/test';

test('用户可以完成完整的场景学习流程', async ({ page }) => {
  await page.goto('/');
  
  // 登录
  await page.fill('[data-testid="username"]', 'testuser');
  await page.fill('[data-testid="password"]', 'password');
  await page.click('[data-testid="login-button"]');
  
  // 进入住宅区
  await page.click('[data-testid="residential-district"]');
  
  // 触发购房场景
  await page.click('[data-testid="real-estate-agency"]');
  
  // 做出选择
  await page.click('[data-testid="choice-2"]');
  
  // 验证学习内容显示
  await expect(page.locator('[data-testid="legal-article"]')).toBeVisible();
  await expect(page.locator('[data-testid="legal-article"]')).toContainText('第209条');
  
  // 完成场景
  await page.click('[data-testid="continue-button"]');
  
  // 验证学习记录
  await page.goto('/profile/learning-history');
  await expect(page.locator('[data-testid="completed-scenarios"]')).toContainText('首次购房记');
});
```

这个设计文档涵盖了系统的核心架构、组件设计、数据模型、用户界面和技术实现方案。接下来我们可以进入任务规划阶段。