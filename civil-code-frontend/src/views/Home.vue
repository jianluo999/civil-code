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
            <button @click="testBubble" class="btn btn-debug">
              <span class="btn-icon">🫧</span>
              测试气泡 ({{ articlesCache.length }})
            </button>
          </div>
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
            <button @click="testBubble" class="btn btn-debug">
              <span class="btn-icon">🫧</span>
              测试气泡 ({{ articlesCache.length }})
            </button>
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
            <router-link to="/civil-code-browser" class="quick-access-item">
              <span class="quick-icon">📖</span>
              <span class="quick-text">法条浏览</span>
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

    <!-- 民法典气泡动画 -->
    <div class="law-bubble-container">
      <div 
        v-for="bubble in bubbles" 
        :key="bubble.id"
        class="law-bubble"
        :style="bubble.style"
        @animationend="removeBubble(bubble.id)"
        :title="bubble.content"
      >
        <div class="bubble-header">{{ bubble.articleNumber }}</div>
        <div class="bubble-content">{{ bubble.content }}</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { CivilCodeApi, type LegalArticle } from '@/api/civilCode'

// 气泡相关数据
interface Bubble {
  id: number
  articleNumber: string
  content: string
  style: {
    left: string
    animationDelay: string
    animationDuration: string
    fontSize: string
    opacity: string
  }
}

const bubbles = ref<Bubble[]>([])
const articlesCache = ref<LegalArticle[]>([])
let bubbleId = 0
let bubbleInterval: number | null = null
let currentArticleIndex = 0

// 获取所有法条数据
const loadAllArticles = async () => {
  try {
    console.log('开始加载法条数据...')
    
    // 先尝试获取少量数据测试API
    const testResponse = await CivilCodeApi.getArticles({
      page: 0,
      size: 10,
      sort: 'articleNumber',
      order: 'asc'
    })
    
    console.log('API测试响应:', testResponse)
    
    // 检查响应结构
    let articles: LegalArticle[] = []
    if (testResponse && testResponse.content) {
      articles = testResponse.content
    } else if (testResponse && Array.isArray(testResponse)) {
      articles = testResponse
    } else if (testResponse && testResponse.content) {
      articles = testResponse.content
    } else if (testResponse && Array.isArray(testResponse)) {
      articles = testResponse
    }
    
    console.log('解析出的法条数据:', articles)
    
    if (articles.length > 0) {
      // API正常，继续加载所有数据
      const allArticles: LegalArticle[] = []
      let page = 0
      const size = 100
      let hasMore = true
      
      while (hasMore && allArticles.length < 1260) {
        const response = await CivilCodeApi.getArticles({
          page,
          size,
          sort: 'articleNumber',
          order: 'asc'
        })
        
        let pageArticles: LegalArticle[] = []
        if (response && response.content) {
          pageArticles = response.content
        } else if (response && Array.isArray(response)) {
          pageArticles = response
        } else if (response && response.data && response.data.content) {
          pageArticles = response.data.content
        } else if (response && response.data && Array.isArray(response.data)) {
          pageArticles = response.data
        }
        
        if (pageArticles.length > 0) {
          allArticles.push(...pageArticles)
          page++
          hasMore = pageArticles.length === size
          console.log(`已加载 ${allArticles.length} 条法条`)
        } else {
          hasMore = false
        }
      }
      
      articlesCache.value = allArticles.slice(0, 1260)
      console.log(`法条数据加载完成，共 ${articlesCache.value.length} 条`)
      console.log('前3条法条示例:', articlesCache.value.slice(0, 3))
    } else {
      throw new Error('API返回数据格式不正确')
    }
  } catch (error) {
    console.error('加载法条数据失败:', error)
    console.log('使用模拟数据')
    
    // 使用更真实的模拟数据
    articlesCache.value = [
      {
        id: 1,
        articleNumber: '第一条',
        content: '为了保护民事主体的合法权益，调整民事关系，维护社会和经济秩序，适应中国特色社会主义发展要求，弘扬社会主义核心价值观，根据宪法，制定本法。',
        category: '总则编',
        chapter: '第一章 基本规定',
        section: '',
        keywords: '民事主体,合法权益,民事关系',
        explanation: '本条是民法典的立法目的条款',
        importanceLevel: 5,
        difficultyLevel: 2,
        usageFrequency: 5,
        effectiveDate: '2021-01-01',
        status: 'active',
        viewCount: 0,
        citationCount: 0,
        favoriteCount: 0,
        isCore: true,
        isRecommended: true,
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString()
      },
      {
        id: 2,
        articleNumber: '第二条',
        content: '民法调整平等主体的自然人、法人和非法人组织之间的人身关系和财产关系。',
        category: '总则编',
        chapter: '第一章 基本规定',
        section: '',
        keywords: '平等主体,自然人,法人,人身关系,财产关系',
        explanation: '本条规定了民法的调整对象',
        importanceLevel: 5,
        difficultyLevel: 2,
        usageFrequency: 5,
        effectiveDate: '2021-01-01',
        status: 'active',
        viewCount: 0,
        citationCount: 0,
        favoriteCount: 0,
        isCore: true,
        isRecommended: true,
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString()
      }
    ]
    
    // 生成更多模拟数据
    for (let i = 3; i <= 1260; i++) {
      articlesCache.value.push({
        id: i,
        articleNumber: `第${i}条`,
        content: `这是民法典第${i}条的具体内容，规定了相关的法律条文和适用范围。本条文体现了法律的严谨性和实用性。`,
        category: i <= 260 ? '总则编' : i <= 526 ? '物权编' : i <= 988 ? '合同编' : i <= 1050 ? '人格权编' : i <= 1158 ? '婚姻家庭编' : i <= 1232 ? '继承编' : '侵权责任编',
        chapter: `第${Math.ceil(i/50)}章`,
        section: '',
        keywords: `关键词${i}`,
        explanation: `第${i}条的解释说明`,
        importanceLevel: Math.floor(Math.random() * 5) + 1,
        difficultyLevel: Math.floor(Math.random() * 5) + 1,
        usageFrequency: Math.floor(Math.random() * 5) + 1,
        effectiveDate: '2021-01-01',
        status: 'active',
        viewCount: 0,
        citationCount: 0,
        favoriteCount: 0,
        isCore: Math.random() > 0.8,
        isRecommended: Math.random() > 0.9,
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString()
      })
    }
    
    console.log(`模拟数据生成完成，共 ${articlesCache.value.length} 条`)
  }
}

// 创建气泡
const createBubble = () => {
  if (articlesCache.value.length === 0) {
    console.log('法条缓存为空，无法创建气泡')
    return
  }
  
  const article = articlesCache.value[currentArticleIndex]
  if (!article) {
    console.log('无法获取法条:', currentArticleIndex)
    return
  }
  
  console.log('创建气泡 - 法条:', article.articleNumber, '内容长度:', article.content.length)
  
  // 截取内容，避免气泡过长
  let displayContent = article.content || `第${currentArticleIndex + 1}条内容`
  if (displayContent.length > 60) {
    displayContent = displayContent.substring(0, 57) + '...'
  }
  
  const bubble: Bubble = {
    id: bubbleId++,
    articleNumber: article.articleNumber || `第${currentArticleIndex + 1}条`,
    content: displayContent,
    style: {
      left: Math.random() * 85 + 5 + '%', // 5% - 90% 随机位置
      animationDelay: '0s',
      animationDuration: (10 + Math.random() * 6) + 's', // 10-16秒随机动画时长
      fontSize: (0.7 + Math.random() * 0.3) + 'rem', // 0.7-1.0rem 随机字体大小
      opacity: (0.7 + Math.random() * 0.3).toString() // 0.7-1.0 随机透明度
    }
  }
  
  console.log('气泡创建成功:', bubble.articleNumber, bubble.content.substring(0, 20) + '...')
  
  bubbles.value.push(bubble)
  
  // 限制同时显示的气泡数量，避免性能问题
  if (bubbles.value.length > 30) {
    bubbles.value.shift()
  }
  
  // 移动到下一条法条
  currentArticleIndex = (currentArticleIndex + 1) % articlesCache.value.length
}

// 移除气泡
const removeBubble = (id: number) => {
  const index = bubbles.value.findIndex(bubble => bubble.id === id)
  if (index > -1) {
    bubbles.value.splice(index, 1)
  }
}

// 开始气泡动画
const startBubbleAnimation = () => {
  if (articlesCache.value.length === 0) {
    console.log('法条数据未加载完成，延迟启动动画')
    setTimeout(startBubbleAnimation, 2000)
    return
  }
  
  console.log('开始气泡动画')
  bubbleInterval = setInterval(() => {
    createBubble()
  }, 800) // 每800毫秒创建一个气泡，让用户有时间阅读
}

// 停止气泡动画
const stopBubbleAnimation = () => {
  if (bubbleInterval) {
    clearInterval(bubbleInterval)
    bubbleInterval = null
  }
}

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
    icon: '📖',
    title: '民法典法条浏览器',
    description: '浏览和搜索完整的1260条民法典法条，支持分类筛选和关键词搜索。',
    link: '/civil-code-browser'
  },
  {
    id: 10,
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

onMounted(async () => {
  // 页面加载完成后的初始化逻辑
  console.log('民法典生活游戏首页加载完成')
  
  // 先加载法条数据
  await loadAllArticles()
  
  // 延迟3秒后开始气泡动画
  setTimeout(() => {
    startBubbleAnimation()
  }, 3000)
})

onUnmounted(() => {
  // 组件卸载时清理定时器
  stopBubbleAnimation()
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

// 气泡动画容器
.law-bubble-container {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 1000;
  overflow: hidden;
}

// 气泡样式
.law-bubble {
  position: absolute;
  bottom: -150px;
  padding: 12px 16px;
  max-width: 300px;
  min-width: 200px;
  background: linear-gradient(135deg, 
    rgba(139, 92, 246, 0.9) 0%, 
    rgba(59, 130, 246, 0.8) 50%, 
    rgba(16, 185, 129, 0.7) 100%);
  color: white;
  border-radius: 20px;
  font-weight: 500;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.3);
  box-shadow: 
    0 4px 15px rgba(139, 92, 246, 0.3),
    inset 0 1px 0 rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  animation: bubble-float var(--duration, 12s) linear forwards;
  cursor: pointer;
  transition: transform 0.2s ease;
  
  &:hover {
    transform: scale(1.05);
  }
  
  // 气泡内部光效
  &::before {
    content: '';
    position: absolute;
    top: 2px;
    left: 2px;
    right: 2px;
    height: 50%;
    background: linear-gradient(180deg, 
      rgba(255, 255, 255, 0.3) 0%, 
      transparent 100%);
    border-radius: 18px 18px 0 0;
    pointer-events: none;
  }
  
  .bubble-header {
    font-size: 0.9rem;
    font-weight: 700;
    margin-bottom: 4px;
    color: rgba(255, 255, 255, 0.95);
    text-align: center;
  }
  
  .bubble-content {
    font-size: 0.75rem;
    line-height: 1.3;
    color: rgba(255, 255, 255, 0.9);
    text-align: left;
    word-wrap: break-word;
    overflow: hidden;
    display: -webkit-box;
    -webkit-line-clamp: 3;
    -webkit-box-orient: vertical;
  }
  
  // 随机颜色变化
  &:nth-child(5n+1) {
    background: linear-gradient(135deg, 
      rgba(236, 72, 153, 0.9) 0%, 
      rgba(139, 92, 246, 0.8) 100%);
    box-shadow: 
      0 4px 15px rgba(236, 72, 153, 0.3),
      inset 0 1px 0 rgba(255, 255, 255, 0.2);
  }
  
  &:nth-child(5n+2) {
    background: linear-gradient(135deg, 
      rgba(59, 130, 246, 0.9) 0%, 
      rgba(16, 185, 129, 0.8) 100%);
    box-shadow: 
      0 4px 15px rgba(59, 130, 246, 0.3),
      inset 0 1px 0 rgba(255, 255, 255, 0.2);
  }
  
  &:nth-child(5n+3) {
    background: linear-gradient(135deg, 
      rgba(16, 185, 129, 0.9) 0%, 
      rgba(245, 158, 11, 0.8) 100%);
    box-shadow: 
      0 4px 15px rgba(16, 185, 129, 0.3),
      inset 0 1px 0 rgba(255, 255, 255, 0.2);
  }
  
  &:nth-child(5n+4) {
    background: linear-gradient(135deg, 
      rgba(245, 158, 11, 0.9) 0%, 
      rgba(239, 68, 68, 0.8) 100%);
    box-shadow: 
      0 4px 15px rgba(245, 158, 11, 0.3),
      inset 0 1px 0 rgba(255, 255, 255, 0.2);
  }
  
  &:nth-child(5n+5) {
    background: linear-gradient(135deg, 
      rgba(139, 92, 246, 0.9) 0%, 
      rgba(236, 72, 153, 0.8) 100%);
    box-shadow: 
      0 4px 15px rgba(139, 92, 246, 0.3),
      inset 0 1px 0 rgba(255, 255, 255, 0.2);
  }
}

// 气泡漂浮动画
@keyframes bubble-float {
  0% {
    transform: translateY(0) translateX(0) rotate(0deg) scale(0.8);
    opacity: 0;
  }
  
  10% {
    opacity: var(--opacity, 0.8);
    transform: translateY(-10vh) translateX(0) rotate(2deg) scale(1);
  }
  
  25% {
    transform: translateY(-25vh) translateX(-20px) rotate(-1deg) scale(1.05);
  }
  
  50% {
    transform: translateY(-50vh) translateX(15px) rotate(1deg) scale(0.95);
  }
  
  75% {
    transform: translateY(-75vh) translateX(-10px) rotate(-0.5deg) scale(1.02);
  }
  
  90% {
    opacity: var(--opacity, 0.8);
    transform: translateY(-90vh) translateX(5px) rotate(0.5deg) scale(0.9);
  }
  
  100% {
    transform: translateY(-110vh) translateX(0) rotate(0deg) scale(0.7);
    opacity: 0;
  }
}

// 深海背景效果增强
.hero-section {
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: 
      radial-gradient(circle at 20% 80%, rgba(59, 130, 246, 0.1) 0%, transparent 50%),
      radial-gradient(circle at 80% 20%, rgba(139, 92, 246, 0.1) 0%, transparent 50%),
      radial-gradient(circle at 40% 40%, rgba(16, 185, 129, 0.1) 0%, transparent 50%);
    animation: ocean-waves 20s ease-in-out infinite;
    pointer-events: none;
  }
}

// 海浪效果
@keyframes ocean-waves {
  0%, 100% {
    transform: translateY(0px);
    opacity: 0.3;
  }
  50% {
    transform: translateY(-10px);
    opacity: 0.5;
  }
}

// 原有动画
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
