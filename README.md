# 民法典生活游戏 🏛️⚖️

> **法律就是生活，生活处处有法**  
> 一款基于《中华人民共和国民法典》的互动式法律学习游戏平台

## 项目简介

民法典生活游戏是一个创新的法律教育平台，通过模拟真实生活场景，让用户在虚拟的生活中遇到各种法律问题，从买房租房、结婚离婚、工作纠纷到邻里矛盾，每一个生活细节都对应民法典的具体法条。项目不仅是技术的实现，更是法律哲学的数字化表达——通过代码诠释正义，用算法承载公平。

## ✨ 核心特色

### 🎭 生活场景化学习
- **虚拟城市**：完整的城市环境，包含住宅区、商业区、学校、医院等
- **真实场景**：从日常生活中提取法律问题，让学习自然而然
- **互动选择**：每个选择都有法律后果，体验决策的重量

### 📚 海量案例库
- **10000+真实案例**：涵盖民法典七编的所有内容
- **裁判文书集成**：接入中国裁判文书网数据
- **智能分析**：AI辅助案例解读和关联推荐

### 🎨 法律美学设计
- **正义天平**：动态平衡效果展现公正理念
- **情感化界面**：用色彩和动效传达法律的温度
- **诗意表达**：将法理融入诗句，古今智慧对话

### 🤖 AI智能扩展
- **知识图谱**：1260个法条的语义关联网络
- **智能问答**：基于大模型的法律咨询助手
- **个性化推荐**：根据用户特征定制学习内容

## 🏗️ 技术架构

### 后端技术栈
- **SpringBoot 3.2+** - 现代化Java框架
- **Spring Cloud 2023.x** - 微服务治理
- **MySQL 8.0+** - 关系型数据库
- **MongoDB 6.0+** - 文档数据库
- **Redis 7.0+** - 缓存和会话
- **Elasticsearch 8.x** - 全文搜索
- **Neo4j 5.x** - 知识图谱
- **RabbitMQ** - 消息队列

### 前端技术栈
- **Vue 3.4+** - 渐进式前端框架
- **TypeScript 5.x** - 类型安全
- **Vite 5.x** - 现代化构建工具
- **Element Plus** - UI组件库
- **ECharts 5.x** - 数据可视化
- **Three.js** - 3D场景渲染

### 微服务架构
```
├── civil-code-gateway          # API网关
├── civil-code-user-service     # 用户服务
├── civil-code-scenario-service # 场景服务
├── civil-code-case-service     # 案例服务
├── civil-code-learning-service # 学习服务
├── civil-code-community-service# 社区服务
├── civil-code-legal-service    # 法律服务
└── civil-code-ai-service       # AI扩展服务
```

## 🚀 快速开始

### 环境要求
- **JDK 17+**
- **Node.js 18+**
- **Docker & Docker Compose**
- **Maven 3.8+**

### 启动开发环境

1. **克隆项目**
```bash
git clone https://github.com/your-org/civil-code-game.git
cd civil-code-game
```

2. **启动基础服务**
```bash
# 启动数据库和中间件
docker-compose up -d

# 等待服务启动完成（约2-3分钟）
docker-compose ps
```

3. **编译项目**
```bash
# 编译所有模块
mvn clean compile

# 安装依赖到本地仓库
mvn install -DskipTests
```

4. **启动服务**

### 手动启动（推荐开发调试）
```bash
# 启动网关服务
cd civil-code-gateway
mvn spring-boot:run

# 启动用户服务
cd ../civil-code-user-service
mvn spring-boot:run

# 其他服务类似...
```

### 脚本启动（推荐快速启动）

#### Windows PowerShell用户
```powershell
# 使用PowerShell脚本启动所有服务
cd scripts
./start-all-services.ps1
```

#### Windows命令行用户
```cmd
# 使用批处理脚本启动所有服务
cd scripts
start-all-services.bat
```

### 服务端口说明
| 服务名称 | 端口 | 访问路径 |
|---------|------|---------|
| API网关服务 | 8080 | http://localhost:8080 |
| 用户服务 | 8081 | http://localhost:8081 |
| 场景服务 | 8082 | http://localhost:8082 |
| 案例服务 | 8087 | http://localhost:8087 |
| 学习服务 | 8086 | http://localhost:8086 |
| 法律服务 | 8085 | http://localhost:8085 |
| 前端开发服务器 | 3000 | http://localhost:3000 |

5. **访问应用**
- **前端界面**: http://localhost:8080
- **API文档**: http://localhost:8080/doc.html
- **Nacos控制台**: http://localhost:8848/nacos
- **监控面板**: http://localhost:3000

## 📖 使用指南

### 🎮 游戏体验

1. **注册登录**：创建你的虚拟身份
2. **进入城市**：探索虚拟城市的各个区域
3. **触发场景**：在不同场所遇到法律问题
4. **做出选择**：每个选择都有法律依据和后果
5. **学习法条**：通过实际案例理解法律条文
6. **积累成就**：获得"好邻居"、"理性消费者"等称号

### 👨‍🏫 教育功能

1. **课程管理**：教师可以创建和管理法律课程
2. **学生管理**：跟踪学生的学习进度和成绩
3. **案例库**：丰富的真实案例供教学使用
4. **在线考试**：自动化的考试和评分系统

### 🤝 社区互动

1. **问题求助**：向社区寻求法律问题的帮助
2. **经验分享**：分享你的法律学习心得
3. **法律小课堂**：参与社区组织的学习活动
4. **互助小组**：与朋友一起学习法律知识

## 🎯 项目愿景

### 短期目标（6个月）
- ✅ 完成基础架构搭建
- 🔄 实现核心功能模块
- 📱 发布MVP版本
- 👥 积累1000+用户

### 中期目标（1年）
- 🎓 覆盖全部1260个法条
- 📚 集成10000+真实案例
- 🤖 接入AI大模型
- 🏫 服务100+教育机构

### 长期目标（3年）
- 🌍 成为国内领先的法律教育平台
- 🎖️ 获得权威机构认证
- 🔬 推动法律教育创新
- ⚖️ 为普法事业做出贡献

## 🤝 贡献指南

我们欢迎所有形式的贡献！

### 开发贡献
1. Fork 项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启 Pull Request

### 内容贡献
- 📝 提供真实案例
- 🎨 设计界面素材
- 📖 编写教学内容
- 🐛 报告问题和建议

## 📄 开源协议

本项目采用 [MIT License](LICENSE) 开源协议。

## 🙏 致谢

感谢所有为这个项目做出贡献的开发者、法律专家、教育工作者和用户。特别感谢：

- 中国裁判文书网提供的丰富案例资源
- 各大高校法学院的学术支持
- 开源社区提供的优秀技术框架
- 所有参与测试和反馈的用户

## 📞 联系我们

- **项目主页**: https://github.com/your-org/civil-code-game
- **问题反馈**: https://github.com/your-org/civil-code-game/issues
- **邮箱**: civilcode@example.com
- **微信群**: 扫描二维码加入讨论

---

**让法律走进生活，让生活充满正义** ⚖️✨

> "法者，治之端也" —— 《荀子·君道》  
> 愿这个项目能够让更多人理解法律、尊重法律、运用法律，共同构建和谐社会。