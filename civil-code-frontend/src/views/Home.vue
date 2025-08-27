<template>
  <div class="home-page">
    <!-- 英雄区域 -->
    <section class="hero-section">
      <div class="hero-container">
        <div class="hero-content">
          <h1 class="hero-title">
            <span class="title-line">民法典生活游戏</span>
            <span class="title-subtitle">让法律如诗般美丽，如歌般动听</span>
          </h1>
          <p class="hero-description">
            在虚拟城市中体验真实的法律生活，通过游戏化的方式学习民法典知识，
            感受法律与生活的紧密联系，领悟正义与美学的完美融合。
          </p>
          <div class="hero-actions">
            <router-link to="/virtual-city-3d" class="btn btn-primary">
              <span class="btn-icon">🏙️</span>
              进入3D虚拟城市
            </router-link>
            <router-link to="/legal-aesthetics" class="btn btn-secondary">
              <span class="btn-icon">🎨</span>
              体验法律美学
            </router-link>
            <router-link to="/litigation-simulation" class="btn btn-tertiary">
              <span class="btn-icon">⚖️</span>
              诉讼模拟
            </router-link>
          </div>
        </div>
        <div class="hero-visual">
          <div class="justice-scale-animation">
            <div class="scale-base"></div>
            <div class="scale-beam"></div>
            <div class="scale-left"></div>
            <div class="scale-right"></div>
          </div>
        </div>
      </div>
    </section>

    <!-- 特色功能 -->
    <section class="features-section">
      <div class="container">
        <h2 class="section-title">探索法律世界的多重维度</h2>
        <div class="features-grid">
          <div class="feature-card" v-for="feature in mainFeatures" :key="feature.id">
            <div class="feature-icon">{{ feature.icon }}</div>
            <h3 class="feature-title">{{ feature.title }}</h3>
            <p class="feature-description">{{ feature.description }}</p>
            <router-link :to="feature.link" class="feature-link">
              探索更多 →
            </router-link>
          </div>
        </div>
        
        <!-- 快速访问区域 -->
        <div class="quick-access-section">
          <h3 class="quick-access-title">快速访问</h3>
          <div class="quick-access-grid">
            <router-link to="/profile" class="quick-access-item">
              <span class="quick-icon">👤</span>
              <span class="quick-text">个人中心</span>
            </router-link>
            <router-link to="/about" class="quick-access-item">
              <span class="quick-icon">ℹ️</span>
              <span class="quick-text">关于我们</span>
            </router-link>
            <router-link to="/user-management" class="quick-access-item">
              <span class="quick-icon">👥</span>
              <span class="quick-text">用户管理</span>
            </router-link>
            <router-link to="/gateway-management" class="quick-access-item">
              <span class="quick-icon">🌐</span>
              <span class="quick-text">网关管理</span>
            </router-link>
            <router-link to="/login" class="quick-access-item">
              <span class="quick-icon">🔑</span>
              <span class="quick-text">用户登录</span>
            </router-link>
            <router-link to="/register" class="quick-access-item">
              <span class="quick-icon">📝</span>
              <span class="quick-text">用户注册</span>
            </router-link>
            <router-link to="/litigation-simulation" class="quick-access-item">
              <span class="quick-icon">⚖️</span>
              <span class="quick-text">诉讼模拟</span>
            </router-link>
            <router-link to="/api-test" class="quick-access-item">
              <span class="quick-icon">🔧</span>
              <span class="quick-text">API测试</span>
            </router-link>
          </div>
        </div>
      </div>
    </section>

    <!-- 学习统计 -->
    <section class="stats-section">
      <div class="container">
        <div class="stats-grid">
          <div class="stat-item" v-for="stat in stats" :key="stat.label">
            <div class="stat-number">{{ stat.value }}</div>
            <div class="stat-label">{{ stat.label }}</div>
          </div>
        </div>
      </div>
    </section>

    <!-- 最新动态 -->
    <section class="news-section">
      <div class="container">
        <h2 class="section-title">法律学习新动态</h2>
        <div class="news-grid">
          <article class="news-card" v-for="news in newsItems" :key="news.id">
            <div class="news-meta">
              <span class="news-category">{{ news.category }}</span>
              <span class="news-date">{{ news.date }}</span>
            </div>
            <h3 class="news-title">{{ news.title }}</h3>
            <p class="news-excerpt">{{ news.excerpt }}</p>
            <a href="#" class="news-link">阅读全文</a>
          </article>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'

// 主要特色功能数据（完整版）
const mainFeatures = ref([
  {
    id: 1,
    icon: '🏙️',
    title: '虚拟法律城市',
    description: '在3D虚拟城市中体验真实的法律场景，从日常生活到商业活动，全方位学习民法典。',
    link: '/virtual-city-3d'
  },
  {
    id: 2,
    icon: '⚖️',
    title: '法律场景模拟',
    description: '通过互动式场景模拟，深入理解合同纠纷、侵权责任、婚姻家庭等法律问题。',
    link: '/scenarios'
  },
  {
    id: 3,
    icon: '📚',
    title: '智能案例库',
    description: '海量真实案例，AI智能分析，帮助您从实践中理解法律条文的具体应用。',
    link: '/cases'
  },
  {
    id: 4,
    icon: '🎨',
    title: '法律美学体验',
    description: '独特的视觉设计和交互体验，让法律学习成为一场美的享受。',
    link: '/legal-aesthetics'
  },
  {
    id: 5,
    icon: '📖',
    title: '学习中心',
    description: '系统化的民法典知识学习，个性化学习路径，助您深入掌握法律精髓。',
    link: '/learning'
  },
  {
    id: 6,
    icon: '👥',
    title: '法律社区',
    description: '与法律爱好者交流心得，分享学习经验，共同探讨法律问题。',
    link: '/community'
  },
  {
    id: 7,
    icon: '📊',
    title: '裁判文书分析',
    description: '运用AI技术深度解析裁判文书，提取法律智慧，洞察司法趋势。',
    link: '/judgment-analysis'
  },
  {
    id: 8,
    icon: '⚖️',
    title: '诉讼流程模拟',
    description: '完整体验从起诉到执行的诉讼全流程，学习程序正义的精髓。现已上线！',
    link: '/litigation-simulation'
  },
  {
    id: 9,
    icon: '🏗️',
    title: '虚拟城市管理',
    description: '创建和管理虚拟法律城市，配置场景和规则，打造专属的法律学习环境。',
    link: '/virtual-city-management'
  }
])

// 统计数据
const stats = ref([
  { value: '1,200+', label: '法律条文' },
  { value: '500+', label: '真实案例' },
  { value: '50+', label: '生活场景' },
  { value: '10,000+', label: '学习用户' }
])

// 新闻动态
const newsItems = ref([
  {
    id: 1,
    category: '功能更新',
    date: '2024-01-15',
    title: '虚拟法庭功能正式上线',
    excerpt: '全新的虚拟法庭功能让您可以模拟完整的诉讼流程，从起诉到判决，体验司法程序的严谨与公正。'
  },
  {
    id: 2,
    category: '学习资源',
    date: '2024-01-10',
    title: '新增100个民法典实用案例',
    excerpt: '涵盖物权、合同、侵权责任等各个领域的最新案例，帮助您更好地理解法律条文在实践中的应用。'
  },
  {
    id: 3,
    category: '社区活动',
    date: '2024-01-05',
    title: '法律知识竞赛活动开始报名',
    excerpt: '测试您的法律知识水平，与全国用户一起竞技，丰厚奖品等您来拿！'
  }
])

onMounted(() => {
  // 页面加载完成后的初始化逻辑
  console.log('民法典生活游戏首页加载完成')
})
</script>

<style lang="scss" scoped>
.home-page {
  min-height: 100vh;
}

// 英雄区域
.hero-section {
  min-height: 100vh;
  background: linear-gradient(135deg, 
    rgba(30, 58, 138, 0.95) 0%, 
    rgba(59, 130, 246, 0.9) 50%, 
    rgba(139, 92, 246, 0.85) 100%),
    url('data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"><defs><pattern id="grid" width="10" height="10" patternUnits="userSpaceOnUse"><path d="M 10 0 L 0 0 0 10" fill="none" stroke="rgba(255,255,255,0.1)" stroke-width="0.5"/></pattern></defs><rect width="100" height="100" fill="url(%23grid)"/></svg>');
  display: flex;
  align-items: center;
  position: relative;
  overflow: hidden;
}

.hero-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 4rem;
  align-items: center;
  
  @media (max-width: 768px) {
    grid-template-columns: 1fr;
    gap: 2rem;
    text-align: center;
  }
}

.hero-content {
  color: white;
}

.hero-title {
  font-size: 3.5rem;
  font-weight: 700;
  line-height: 1.2;
  margin-bottom: 1.5rem;
  
  @media (max-width: 768px) {
    font-size: 2.5rem;
  }
  
  .title-line {
    display: block;
    background: linear-gradient(135deg, #ffffff, #f0f9ff);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
  }
  
  .title-subtitle {
    display: block;
    font-size: 1.2rem;
    font-weight: 400;
    opacity: 0.9;
    margin-top: 0.5rem;
  }
}

.hero-description {
  font-size: 1.2rem;
  line-height: 1.6;
  opacity: 0.9;
  margin-bottom: 2rem;
}

.hero-actions {
  display: flex;
  gap: 1rem;
  
  @media (max-width: 768px) {
    flex-direction: column;
    align-items: center;
  }
}

.btn {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  padding: 1rem 2rem;
  border-radius: 12px;
  text-decoration: none;
  font-weight: 600;
  transition: all 0.3s ease;
  
  &.btn-primary {
    background: linear-gradient(135deg, #f59e0b, #fbbf24);
    color: #1e3a8a;
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 8px 25px rgba(245, 158, 11, 0.4);
    }
  }
  
  &.btn-secondary {
    background: rgba(255, 255, 255, 0.2);
    color: white;
    border: 2px solid rgba(255, 255, 255, 0.3);
    
    &:hover {
      background: rgba(255, 255, 255, 0.3);
      transform: translateY(-2px);
    }
  }
  
  &.btn-tertiary {
    background: linear-gradient(135deg, #059669, #10b981);
    color: white;
    
    &:hover {
      background: linear-gradient(135deg, #047857, #059669);
      transform: translateY(-2px);
      box-shadow: 0 8px 25px rgba(5, 150, 105, 0.4);
    }
  }
}

// 正义天平动画
.hero-visual {
  display: flex;
  justify-content: center;
  align-items: center;
}

.justice-scale-animation {
  width: 200px;
  height: 150px;
  position: relative;
  
  .scale-base {
    width: 8px;
    height: 100px;
    background: #ffd700;
    position: absolute;
    left: 50%;
    bottom: 0;
    transform: translateX(-50%);
    border-radius: 4px;
  }
  
  .scale-beam {
    width: 120px;
    height: 6px;
    background: #ffd700;
    position: absolute;
    top: 30px;
    left: 50%;
    transform: translateX(-50%);
    border-radius: 3px;
    animation: balance 4s ease-in-out infinite;
  }
  
  .scale-left,
  .scale-right {
    width: 30px;
    height: 20px;
    background: #ffd700;
    position: absolute;
    top: 36px;
    border-radius: 0 0 15px 15px;
    animation: scale-sway 4s ease-in-out infinite;
  }
  
  .scale-left {
    left: 25px;
    animation-delay: -0.5s;
  }
  
  .scale-right {
    right: 25px;
    animation-delay: 0.5s;
  }
}

// 特色功能区域
.features-section {
  padding: 6rem 0;
  background: #f8fafc;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.section-title {
  text-align: center;
  font-size: 2.5rem;
  font-weight: 700;
  color: #1e3a8a;
  margin-bottom: 3rem;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 2rem;
  margin-bottom: 4rem;
  
  @media (max-width: 768px) {
    grid-template-columns: 1fr;
  }
}

.feature-card {
  background: white;
  padding: 2rem;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  
  &:hover {
    transform: translateY(-8px);
    box-shadow: 0 12px 40px rgba(0, 0, 0, 0.15);
  }
}

.feature-icon {
  font-size: 3rem;
  margin-bottom: 1rem;
}

.feature-title {
  font-size: 1.5rem;
  font-weight: 600;
  color: #1e3a8a;
  margin-bottom: 1rem;
}

.feature-description {
  color: #64748b;
  line-height: 1.6;
  margin-bottom: 1.5rem;
}

.feature-link {
  color: #8b5cf6;
  text-decoration: none;
  font-weight: 600;
  transition: all 0.3s ease;
  
  &:hover {
    color: #7c3aed;
  }
}

// 快速访问区域样式
.quick-access-section {
  margin-top: 3rem;
  text-align: center;
}

.quick-access-title {
  font-size: 1.5rem;
  font-weight: 600;
  color: #1e3a8a;
  margin-bottom: 2rem;
}

.quick-access-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 1.5rem;
  max-width: 800px;
  margin: 0 auto;
}

.quick-access-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
  padding: 1.5rem 1rem;
  background: white;
  border: 2px solid #e2e8f0;
  border-radius: 12px;
  text-decoration: none;
  color: #4b5563;
  transition: all 0.3s ease;
  
  &:hover {
    border-color: #8b5cf6;
    transform: translateY(-4px);
    box-shadow: 0 8px 25px rgba(139, 92, 246, 0.15);
    color: #1e3a8a;
  }
  
  .quick-icon {
    font-size: 2rem;
  }
  
  .quick-text {
    font-weight: 500;
    font-size: 0.9rem;
  }
}

// 统计区域
.stats-section {
  padding: 4rem 0;
  background: linear-gradient(135deg, #1e3a8a, #3b82f6);
  color: white;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 2rem;
  text-align: center;
}

.stat-item {
  .stat-number {
    font-size: 3rem;
    font-weight: 700;
    margin-bottom: 0.5rem;
    background: linear-gradient(135deg, #ffffff, #f0f9ff);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
  }
  
  .stat-label {
    font-size: 1.1rem;
    opacity: 0.9;
  }
}

// 新闻区域
.news-section {
  padding: 6rem 0;
  background: white;
}

.news-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(350px, 1fr));
  gap: 2rem;
}

.news-card {
  padding: 2rem;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  transition: all 0.3s ease;
  
  &:hover {
    border-color: #8b5cf6;
    box-shadow: 0 4px 20px rgba(139, 92, 246, 0.1);
  }
}

.news-meta {
  display: flex;
  gap: 1rem;
  margin-bottom: 1rem;
  
  .news-category {
    background: #8b5cf6;
    color: white;
    padding: 0.25rem 0.75rem;
    border-radius: 6px;
    font-size: 0.875rem;
    font-weight: 500;
  }
  
  .news-date {
    color: #64748b;
    font-size: 0.875rem;
  }
}

.news-title {
  font-size: 1.25rem;
  font-weight: 600;
  color: #1e3a8a;
  margin-bottom: 1rem;
}

.news-excerpt {
  color: #64748b;
  line-height: 1.6;
  margin-bottom: 1rem;
}

.news-link {
  color: #8b5cf6;
  text-decoration: none;
  font-weight: 600;
  
  &:hover {
    color: #7c3aed;
  }
}

// 动画
@keyframes balance {
  0%, 100% { transform: translateX(-50%) rotate(0deg); }
  25% { transform: translateX(-50%) rotate(-2deg); }
  75% { transform: translateX(-50%) rotate(2deg); }
}

@keyframes scale-sway {
  0%, 100% { transform: translateY(0px); }
  50% { transform: translateY(-4px); }
}
</style>