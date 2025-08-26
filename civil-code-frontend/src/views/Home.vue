<template>
  <div class="home-page">
    <!-- 英雄区域 -->
    <section class="hero-section">
      <EmotionalSceneRenderer 
        :emotion="heroEmotion"
        :show-atmosphere="true"
        :enable-particles="true"
        :enable-lighting="true"
      >
        <div class="hero-content">
          <h1 class="hero-title">民法典生活游戏</h1>
          <p class="hero-subtitle">在生活中学习法律，在游戏中感悟正义</p>
          <div class="hero-actions">
            <button 
              @click="quickStartScenario" 
              class="hero-btn primary"
              :disabled="!isLoggedIn"
            >
              {{ isLoggedIn ? '快速开始体验' : '请先登录' }}
            </button>
            <router-link to="/virtual-city" class="hero-btn secondary">
              进入虚拟城市
            </router-link>
            <router-link to="/legal-aesthetics" class="hero-btn secondary">
              体验法律美学
            </router-link>
          </div>
        </div>
      </EmotionalSceneRenderer>
    </section>
    
    <!-- 特色功能展示 -->
    <section class="features-section">
      <div class="container">
        <div class="section-header">
          <h2 class="section-title">核心特色</h2>
          <p class="section-subtitle">用美学诠释法理，用艺术传承智慧</p>
        </div>
        
        <div class="features-grid">
          <!-- 正义天平特色 -->
          <div class="feature-card">
            <div class="feature-visual">
              <JusticeScale 
                :left-weight="0.5"
                :right-weight="0.5"
                :show-poetry="false"
              />
            </div>
            <div class="feature-content">
              <h3 class="feature-title">正义天平</h3>
              <p class="feature-description">
                动态展现权利义务的平衡之美，让抽象的法律概念变得直观可感
              </p>
            </div>
          </div>
          
          <!-- 法律概念可视化 -->
          <div class="feature-card">
            <div class="feature-visual">
              <LegalConceptVisualizer 
                :concept="sampleConcept"
                :show-wisdom="false"
                :animated="true"
              />
            </div>
            <div class="feature-content">
              <h3 class="feature-title">概念可视化</h3>
              <p class="feature-description">
                将权利、义务、正义等法律概念转化为生动的视觉表达
              </p>
            </div>
          </div>
          
          <!-- 法理诗句 -->
          <div class="feature-card">
            <div class="feature-visual">
              <LegalPoetryDisplay 
                :poetry="samplePoetry"
                :display-mode="'modern'"
                :auto-play="false"
                :show-controls="false"
              />
            </div>
            <div class="feature-content">
              <h3 class="feature-title">法理诗韵</h3>
              <p class="feature-description">
                用诗意的语言传承法律智慧，连接古今法理的桥梁
              </p>
            </div>
          </div>
          
          <!-- 裁判文书智能分析 -->
          <div class="feature-card">
            <div class="feature-visual">
              <div class="document-analysis-visual">
                <div class="document-icon">
                  <i class="el-icon-document-checked"></i>
                </div>
                <div class="analysis-waves">
                  <div class="wave wave-1"></div>
                  <div class="wave wave-2"></div>
                  <div class="wave wave-3"></div>
                </div>
              </div>
            </div>
            <div class="feature-content">
              <h3 class="feature-title">智能文书分析</h3>
              <p class="feature-description">
                运用AI技术深度解析裁判文书，提取法律智慧的精华
              </p>
              <router-link to="/judgment-analysis" class="feature-link">
                体验智能分析 →
              </router-link>
            </div>
          </div>
        </div>
      </div>
    </section>
    
    <!-- 学习路径 -->
    <section class="learning-path-section">
      <div class="container">
        <div class="section-header">
          <h2 class="section-title">学习路径</h2>
          <p class="section-subtitle">循序渐进，从生活中感悟法律真谛</p>
        </div>
        
        <div class="learning-path">
          <div class="path-step" v-for="(step, index) in learningSteps" :key="index">
            <div class="step-number">{{ index + 1 }}</div>
            <div class="step-content">
              <h3 class="step-title">{{ step.title }}</h3>
              <p class="step-description">{{ step.description }}</p>
              <router-link :to="step.link" class="step-link">
                开始学习 →
              </router-link>
            </div>
            <div v-if="index < learningSteps.length - 1" class="step-connector"></div>
          </div>
        </div>
      </div>
    </section>
    
    <!-- 统计数据 -->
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
    
    <!-- 底部行动号召 -->
    <section class="cta-section">
      <div class="container">
        <div class="cta-content">
          <h2 class="cta-title">开启你的法律美学之旅</h2>
          <p class="cta-description">
            在这里，法律不再是冰冷的条文，而是生活的智慧，艺术的表达
          </p>
          <div class="cta-actions">
            <router-link to="/virtual-city" class="cta-btn primary">
              立即开始
            </router-link>
            <router-link to="/about" class="cta-btn secondary">
              了解更多
            </router-link>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import {
  JusticeScale,
  LegalConceptVisualizer,
  EmotionalSceneRenderer,
  LegalPoetryDisplay
} from '@/components/LegalAesthetics'
import type { SceneEmotion, LegalConcept, LegalPoetry } from '@/components/LegalAesthetics/types'
import { useUserStore } from '@/stores/user'
import { useScenarioStore } from '@/stores/scenario'
import { useLearningStore } from '@/stores/learning'
import { useAppStore } from '@/stores/app'
import { ElMessage } from 'element-plus'

// 使用状态管理
const userStore = useUserStore()
const scenarioStore = useScenarioStore()
const learningStore = useLearningStore()
const appStore = useAppStore()

// 英雄区域情感
const heroEmotion: SceneEmotion = {
  type: 'hopeful',
  intensity: 0.8,
  primaryColor: '#8b5cf6',
  secondaryColor: '#a78bfa',
  lightDirection: 45,
  particleCount: 30
}

// 示例法律概念
const sampleConcept: LegalConcept = {
  type: 'justice',
  name: '正义',
  description: '法律追求的最高价值',
  icon: '⚖️',
  intensity: 0.7,
  emotion: 'harmonious'
}

// 示例诗句
const samplePoetry: LegalPoetry = {
  verse: '法律如明灯，指引人生的方向',
  legalConcept: '法理道德',
  modernInterpretation: '法律与道德相辅相成，共同构建现代文明社会',
  createdAt: new Date(),
  emotion: 'inspiring',
  rhythm: { pattern: '七言', beats: [7, 7] }
}

// 计算属性 - 从状态管理获取实时数据
const userStats = computed(() => learningStore.learningStats)
const userName = computed(() => userStore.userName)
const legalLiteracy = computed(() => userStore.legalLiteracy)
const totalScenarios = computed(() => scenarioStore.totalCount)
const isLoggedIn = computed(() => userStore.isLoggedIn)

// 学习路径
const learningSteps = [
  {
    title: '虚拟城市探索',
    description: '在3D虚拟城市中体验真实的法律生活场景',
    link: '/virtual-city'
  },
  {
    title: '场景互动学习',
    description: '通过生活化的场景互动，学习民法典知识',
    link: '/scenarios'
  },
  {
    title: '案例深度分析',
    description: '研读真实案例，理解法律条文的实际应用',
    link: '/cases'
  },
  {
    title: '社区交流分享',
    description: '与其他学习者交流心得，共同进步',
    link: '/community'
  }
]

// 统计数据 - 使用计算属性显示实时数据
const stats = computed(() => [
  { 
    value: '1,260', 
    label: '民法典条文'
  },
  { 
    value: totalScenarios.value ? totalScenarios.value.toLocaleString() + '+' : '50+', 
    label: '生活场景'
  },
  { 
    value: userStats.value ? userStats.value.completedCases.toLocaleString() + '+' : '10,000+', 
    label: '真实案例'
  },
  { 
    value: isLoggedIn.value ? legalLiteracy.value + '级' : '100+', 
    label: isLoggedIn.value ? '你的法律素养' : '法理诗句'
  }
])

// 方法
const loadInitialData = async () => {
  try {
    // 并行加载初始数据
    await Promise.all([
      scenarioStore.loadScenarios({ size: 5 }), // 加载一些示例场景
      learningStore.loadLearningStats(), // 加载学习统计
    ])
  } catch (error) {
    console.warn('加载初始数据失败:', error)
  }
}

const quickStartScenario = async () => {
  try {
    if (!isLoggedIn.value) {
      appStore.showWarning('需要登录', '请先登录后再开始体验')
      return
    }
    
    // 获取推荐场景
    await scenarioStore.loadScenarios({ isRecommended: true, size: 1 })
    
    if (scenarioStore.scenarios.length > 0) {
      const recommendedScenario = scenarioStore.scenarios[0]
      await scenarioStore.startScenario(recommendedScenario.id)
      
      // 跳转到场景页面
      await navigateTo('/scenarios')
    }
  } catch (error: any) {
    appStore.showError('启动失败', error.message || '无法启动场景，请稍后重试')
  }
}

const navigateTo = (path: string) => {
  // 这里应该使用Vue Router，但由于没有导入router，我们使用简单的跳转
  window.location.href = path
}

// 监听器
watch(() => userStore.currentUser, (user) => {
  if (user) {
    // 用户登录后重新加载数据
    loadInitialData()
  }
})

// 生命周期
onMounted(async () => {
  // 设置页面标题
  appStore.setPageTitle('民法典生活游戏')
  appStore.setBreadcrumbs([
    { label: '首页' }
  ])
  
  // 加载初始数据
  await loadInitialData()
  
  console.log('主页初始化完成')
})
</script>

<style scoped lang="scss">
.home-page {
  min-height: 100vh;
}

// 英雄区域
.hero-section {
  height: 100vh;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.hero-content {
  text-align: center;
  color: white;
  z-index: 10;
  max-width: 800px;
  padding: 0 20px;
  
  .hero-title {
    font-size: 4rem;
    font-weight: 700;
    margin-bottom: 1.5rem;
    text-shadow: 0 4px 8px rgba(0, 0, 0, 0.3);
    background: linear-gradient(135deg, #ffffff, #f0f9ff);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
  }
  
  .hero-subtitle {
    font-size: 1.5rem;
    margin-bottom: 3rem;
    text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
    line-height: 1.6;
  }
  
  .hero-actions {
    display: flex;
    gap: 1.5rem;
    justify-content: center;
    flex-wrap: wrap;
  }
  
  .hero-btn {
    padding: 1rem 2rem;
    border-radius: 50px;
    font-size: 1.1rem;
    font-weight: 600;
    text-decoration: none;
    transition: all 0.3s ease;
    display: inline-flex;
    align-items: center;
    gap: 0.5rem;
    
    &.primary {
      background: linear-gradient(135deg, #8b5cf6, #a78bfa);
      color: white;
      box-shadow: 0 8px 25px rgba(139, 92, 246, 0.3);
      
      &:hover {
        transform: translateY(-3px);
        box-shadow: 0 12px 35px rgba(139, 92, 246, 0.4);
      }
    }
    
    &.secondary {
      background: rgba(255, 255, 255, 0.2);
      color: white;
      border: 2px solid rgba(255, 255, 255, 0.3);
      backdrop-filter: blur(10px);
      
      &:hover {
        background: rgba(255, 255, 255, 0.3);
        transform: translateY(-3px);
      }
    }
  }
}

// 通用容器
.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

// 通用区域头部
.section-header {
  text-align: center;
  margin-bottom: 4rem;
  
  .section-title {
    font-size: 2.5rem;
    font-weight: 700;
    color: #1e3a8a;
    margin-bottom: 1rem;
  }
  
  .section-subtitle {
    font-size: 1.2rem;
    color: #6b7280;
    line-height: 1.6;
  }
}

// 特色功能区域
.features-section {
  padding: 6rem 0;
  background: linear-gradient(135deg, #f8fafc, #f1f5f9);
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(350px, 1fr));
  gap: 3rem;
}

.feature-card {
  background: white;
  border-radius: 20px;
  padding: 2.5rem;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
  border: 1px solid #e2e8f0;
  transition: all 0.3s ease;
  
  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 20px 40px rgba(0, 0, 0, 0.15);
  }
  
  .feature-visual {
    height: 200px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 2rem;
    border-radius: 12px;
    background: linear-gradient(135deg, #f8fafc, #e2e8f0);
  }
  
  .feature-content {
    text-align: center;
    
    .feature-title {
      font-size: 1.5rem;
      font-weight: 600;
      color: #1e3a8a;
      margin-bottom: 1rem;
    }
    
    .feature-description {
      color: #6b7280;
      line-height: 1.6;
      margin-bottom: 1rem;
    }
    
    .feature-link {
      display: inline-block;
      color: #1e3a8a;
      text-decoration: none;
      font-weight: 600;
      transition: color 0.3s ease;
      
      &:hover {
        color: #3b82f6;
      }
    }
  }
}

// 学习路径区域
.learning-path-section {
  padding: 6rem 0;
  background: white;
}

.learning-path {
  display: flex;
  flex-direction: column;
  gap: 2rem;
  max-width: 800px;
  margin: 0 auto;
}

.path-step {
  display: flex;
  align-items: center;
  gap: 2rem;
  position: relative;
  
  .step-number {
    width: 60px;
    height: 60px;
    border-radius: 50%;
    background: linear-gradient(135deg, #8b5cf6, #a78bfa);
    color: white;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 1.5rem;
    font-weight: 700;
    flex-shrink: 0;
  }
  
  .step-content {
    flex: 1;
    padding: 1.5rem;
    background: #f8fafc;
    border-radius: 12px;
    border-left: 4px solid #8b5cf6;
    
    .step-title {
      font-size: 1.3rem;
      font-weight: 600;
      color: #1e3a8a;
      margin-bottom: 0.5rem;
    }
    
    .step-description {
      color: #6b7280;
      margin-bottom: 1rem;
      line-height: 1.6;
    }
    
    .step-link {
      color: #8b5cf6;
      text-decoration: none;
      font-weight: 500;
      transition: all 0.3s ease;
      
      &:hover {
        color: #7c3aed;
        text-decoration: underline;
      }
    }
  }
  
  .step-connector {
    position: absolute;
    left: 29px;
    top: 60px;
    width: 2px;
    height: 2rem;
    background: linear-gradient(to bottom, #8b5cf6, #a78bfa);
  }
}

// 统计数据区域
.stats-section {
  padding: 4rem 0;
  background: linear-gradient(135deg, #1e3a8a, #3b82f6);
  color: white;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 2rem;
}

.stat-item {
  text-align: center;
  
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

// 行动号召区域
.cta-section {
  padding: 6rem 0;
  background: linear-gradient(135deg, #f8fafc, #f1f5f9);
}

.cta-content {
  text-align: center;
  max-width: 600px;
  margin: 0 auto;
  
  .cta-title {
    font-size: 2.5rem;
    font-weight: 700;
    color: #1e3a8a;
    margin-bottom: 1.5rem;
  }
  
  .cta-description {
    font-size: 1.2rem;
    color: #6b7280;
    margin-bottom: 3rem;
    line-height: 1.6;
  }
  
  .cta-actions {
    display: flex;
    gap: 1.5rem;
    justify-content: center;
    flex-wrap: wrap;
  }
  
  .cta-btn {
    padding: 1rem 2rem;
    border-radius: 50px;
    font-size: 1.1rem;
    font-weight: 600;
    text-decoration: none;
    transition: all 0.3s ease;
    
    &.primary {
      background: linear-gradient(135deg, #8b5cf6, #a78bfa);
      color: white;
      box-shadow: 0 8px 25px rgba(139, 92, 246, 0.3);
      
      &:hover {
        transform: translateY(-3px);
        box-shadow: 0 12px 35px rgba(139, 92, 246, 0.4);
      }
    }
    
    &.secondary {
      background: transparent;
      color: #8b5cf6;
      border: 2px solid #8b5cf6;
      
      &:hover {
        background: #8b5cf6;
        color: white;
        transform: translateY(-3px);
      }
    }
  }
}

// 响应式设计
@media (max-width: 768px) {
  .hero-content {
    .hero-title {
      font-size: 2.5rem;
    }
    
    .hero-subtitle {
      font-size: 1.2rem;
    }
    
    .hero-actions {
      flex-direction: column;
      align-items: center;
    }
  }
  
  .features-grid {
    grid-template-columns: 1fr;
  }
  
  .path-step {
    flex-direction: column;
    text-align: center;
    
    .step-connector {
      display: none;
    }
  }
  
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .section-header .section-title {
    font-size: 2rem;
  }
  
  .cta-content .cta-title {
    font-size: 2rem;
  }
}
</style>
// 文书分析
可视化样式
.document-analysis-visual {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  
  .document-icon {
    font-size: 48px;
    color: #1e3a8a;
    z-index: 2;
    position: relative;
  }
  
  .analysis-waves {
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    
    .wave {
      position: absolute;
      border: 2px solid #3b82f6;
      border-radius: 50%;
      opacity: 0;
      animation: wave-pulse 2s infinite;
      
      &.wave-1 {
        width: 60px;
        height: 60px;
        margin: -30px 0 0 -30px;
        animation-delay: 0s;
      }
      
      &.wave-2 {
        width: 80px;
        height: 80px;
        margin: -40px 0 0 -40px;
        animation-delay: 0.3s;
      }
      
      &.wave-3 {
        width: 100px;
        height: 100px;
        margin: -50px 0 0 -50px;
        animation-delay: 0.6s;
      }
    }
  }
}

@keyframes wave-pulse {
  0% {
    opacity: 0;
    transform: scale(0.5);
  }
  50% {
    opacity: 0.6;
    transform: scale(1);
  }
  100% {
    opacity: 0;
    transform: scale(1.2);
  }
}