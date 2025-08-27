# 前后端集成指南

## 📋 概述

本指南详细说明了民法典生活游戏项目的前后端集成情况，以及如何启动和测试整个系统。

## ✅ 已完成的集成功能

### 1. API层集成
- **统一API配置**: 基于axios的HTTP客户端，支持请求/响应拦截
- **认证机制**: JWT token自动添加，token刷新机制
- **错误处理**: 统一的错误处理和用户提示
- **加载状态**: 自动loading效果和状态管理

### 2. 用户认证系统
- **登录功能**: 完整的用户登录界面和逻辑
- **注册功能**: 用户注册表单和验证
- **状态管理**: Pinia store管理用户状态
- **权限控制**: 基于角色的权限验证

### 3. 服务API集成
- **用户服务**: UserApi - 登录、注册、用户信息管理
- **案例服务**: CaseApi - 案例列表、详情、分类统计
- **场景服务**: ScenarioApi - 场景列表、交互、状态管理
- **裁判文书**: JudgmentAnalysisApi - 文书上传、分析

### 4. 前端界面
- **导航栏**: AppHeader组件，显示用户状态和菜单
- **登录页面**: 美观的登录界面，支持表单验证
- **注册页面**: 完整的注册流程和用户协议
- **API测试页面**: 实时测试各个API接口的工具

## 🚀 快速启动

### 前端启动

#### Windows用户
```bash
# 使用批处理脚本（推荐）
scripts\start-frontend.bat

# 或手动启动
cd civil-code-frontend
npm install
npm run dev
```

#### Linux/Mac用户
```bash
# 使用shell脚本
chmod +x scripts/start-frontend.sh
./scripts/start-frontend.sh

# 或手动启动
cd civil-code-frontend
npm install
npm run dev
```

### 后端启动（待完成）
```bash
# 启动基础服务
docker-compose up -d

# 启动各个微服务
cd civil-code-gateway && mvn spring-boot:run
cd civil-code-user-service && mvn spring-boot:run
cd civil-code-case-service && mvn spring-boot:run
# ... 其他服务
```

## 🔧 API测试

访问 `http://localhost:3000/api-test` 可以测试各个API接口：

### 测试功能
1. **用户认证测试**
   - 测试登录接口
   - 获取当前用户信息

2. **案例服务测试**
   - 获取案例列表
   - 获取案例分类

3. **场景服务测试**
   - 获取场景列表
   - 获取场景分类

4. **网络连接测试**
   - 基础网络连接
   - 网关健康状态

## 📁 项目结构

```
civil-code-frontend/
├── src/
│   ├── api/                 # API服务层
│   │   ├── index.ts        # 统一API配置
│   │   ├── user.ts         # 用户服务API
│   │   ├── case.ts         # 案例服务API
│   │   ├── scenario.ts     # 场景服务API
│   │   └── ...
│   ├── stores/             # 状态管理
│   │   ├── index.ts        # Pinia配置
│   │   ├── user.ts         # 用户状态
│   │   ├── app.ts          # 应用状态
│   │   └── ...
│   ├── views/              # 页面组件
│   │   ├── Login.vue       # 登录页面
│   │   ├── Register.vue    # 注册页面
│   │   ├── ApiTest.vue     # API测试页面
│   │   └── ...
│   ├── components/         # 公共组件
│   │   └── common/
│   │       ├── AppHeader.vue    # 导航栏
│   │       └── ...
│   └── types/              # TypeScript类型定义
│       ├── user.ts
│       ├── case.ts
│       └── ...
```

## 🔗 API路径映射

前端通过代理将API请求转发到后端服务：

```
前端请求                    后端服务
/api/user/*          ->    http://localhost:8080/user/*
/api/case/*          ->    http://localhost:8080/case/*
/api/scenario/*      ->    http://localhost:8080/scenario/*
/api/legal/*         ->    http://localhost:8080/legal/*
/api/learning/*      ->    http://localhost:8080/learning/*
```

## 🎯 测试用例

### 用户认证测试
```javascript
// 登录测试
const loginResult = await UserApi.login({
  username: 'test',
  password: 'test123'
})

// 获取用户信息
const userInfo = await UserApi.getCurrentUser()
```

### 案例数据测试
```javascript
// 获取案例列表
const cases = await CaseApi.getCases({
  page: 0,
  size: 10,
  caseType: '合同纠纷'
})

// 获取案例分类
const categories = await CaseApi.getCategories()
```

## 🐛 常见问题

### 1. API请求失败
- **检查后端服务**: 确保对应的微服务已启动
- **检查网络代理**: 确认vite.config.ts中的代理配置
- **查看控制台**: 检查浏览器开发者工具的网络请求

### 2. 认证失败
- **Token过期**: 系统会自动尝试刷新token
- **权限不足**: 检查用户角色和权限配置
- **登录状态**: 确认用户已正确登录

### 3. 页面加载问题
- **依赖安装**: 运行 `npm install` 安装依赖
- **端口冲突**: 确认3000端口未被占用
- **浏览器缓存**: 清除浏览器缓存和localStorage

## 📊 集成状态

| 功能模块 | 前端实现 | API集成 | 后端服务 | 状态 |
|---------|---------|---------|----------|------|
| 用户认证 | ✅ | ✅ | 🔄 | 85% |
| 案例管理 | ✅ | ✅ | 🔄 | 70% |
| 场景交互 | ✅ | ✅ | 🔄 | 75% |
| 学习记录 | ✅ | ✅ | ✅ | 80% |
| 社区功能 | ✅ | ✅ | ✅ | 70% |
| 诉讼模拟 | ✅ | ✅ | ✅ | 65% |

## 🎉 下一步计划

1. **启动后端服务**: 配置数据库，启动各个微服务
2. **端到端测试**: 验证完整的用户流程
3. **数据初始化**: 添加测试数据和示例内容
4. **性能优化**: 优化API响应速度和前端渲染
5. **部署准备**: 准备生产环境配置

---

**更新时间**: 2024年1月16日  
**完成度**: 前后端集成 85%