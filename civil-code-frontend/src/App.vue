<template>
  <div id="app" class="civil-code-app">
    <!-- 全局加载指示器 -->
    <div v-if="isLoading" class="global-loading">
      <div class="loading-content">
        <div class="justice-scale">
          <div class="scale-beam"></div>
          <div class="scale-left"></div>
          <div class="scale-right"></div>
        </div>
        <p class="loading-text">{{ loadingText }}</p>
      </div>
    </div>
    
    <!-- 应用主体 -->
    <div v-else class="app-main">
      <!-- 导航栏 -->
      <AppHeader />
      
      <!-- 主要内容区域 -->
      <main class="main-content">
        <router-view v-slot="{ Component }">
          <transition name="page" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
      
      <!-- 页脚 -->
      <footer class="main-footer">
        <div class="footer-container">
          <div class="footer-content">
            <div class="footer-section">
              <h3 class="footer-title">民法典生活游戏</h3>
              <p class="footer-description">
                用美学诠释法理，用艺术传承智慧。在生活中学习法律，在游戏中感悟正义。
              </p>
            </div>
            
            <div class="footer-section">
              <h4 class="footer-subtitle">核心功能</h4>
              <div class="footer-links">
                <router-link to="/virtual-city">虚拟城市</router-link>
                <router-link to="/scenarios">法律场景</router-link>
                <router-link to="/cases">案例库</router-link>
                <router-link to="/learning">学习中心</router-link>
                <router-link to="/legal-aesthetics">法律美学</router-link>
                <router-link to="/community">法律社区</router-link>
              </div>
            </div>
            
            <div class="footer-section">
              <h4 class="footer-subtitle">管理功能</h4>
              <div class="footer-links">
                <router-link to="/user-management">用户管理</router-link>
                <router-link to="/scenario-experience">场景体验</router-link>
                <router-link to="/case-library">案例浏览</router-link>
                <router-link to="/learning-tracker">学习跟踪</router-link>
                <router-link to="/legal-service">法律服务</router-link>
                <router-link to="/litigation-simulation">诉讼模拟</router-link>
              </div>
            </div>
          </div>
          
          <div class="footer-bottom">
            <p>&copy; 2024 民法典生活游戏. 让法律如诗般美丽，如歌般动听.</p>
          </div>
        </div>
      </footer>
    </div>
    
    <!-- 全局通知组件 -->
    <GlobalNotification v-if="!isLoading" />
    
    <!-- 法律美学背景效果 -->
    <div class="legal-aesthetics-bg">
      <div class="justice-particles"></div>
      <div class="law-lines"></div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import AppHeader from '@/components/common/AppHeader.vue'
import GlobalNotification from '@/components/common/GlobalNotification.vue'

const router = useRouter()
const isLoading = ref(true)
const loadingText = ref('正义之光正在照亮...')

// 加载文案轮播
const loadingTexts = [
  '正义之光正在照亮...',
  '法律智慧正在汇聚...',
  '生活场景正在构建...',
  '权利义务正在平衡...',
  '法理精神正在传承...'
]

let textIndex = 0
const rotateLoadingText = () => {
  setInterval(() => {
    textIndex = (textIndex + 1) % loadingTexts.length
    loadingText.value = loadingTexts[textIndex]
  }, 2000)
}



onMounted(async () => {
  // 启动加载文案轮播
  rotateLoadingText()
  
  try {
    // 模拟初始化过程
    await new Promise(resolve => setTimeout(resolve, 2000))
    
    // 初始化完成
    isLoading.value = false
    
    console.log(`
⚖️ 民法典生活游戏前端启动成功 ⚖️

🎨 界面如诗，体验如画
💫 交互如舞，动效如歌  
🌟 设计如光，照亮法理
✨ 代码如诗，优雅永恒

版本: 1.0.0
环境: ${import.meta.env.MODE}
`)
    
  } catch (error) {
    console.error('应用初始化失败:', error)
    isLoading.value = false
  }
})

onUnmounted(() => {
  // 清理工作
})
</script>

<style lang="scss">
// 全局样式重置
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Inter', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
  line-height: 1.6;
  color: #333;
  background: #ffffff;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

.civil-code-app {
  width: 100%;
  min-height: 100vh;
  position: relative;
  background: linear-gradient(135deg, 
    var(--justice-blue, #1e3a8a) 0%, 
    var(--wisdom-gold, #f59e0b) 50%, 
    var(--harmony-green, #059669) 100%);
}

.app-main {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #ffffff;
}

.global-loading {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, 
    rgba(30, 58, 138, 0.95) 0%, 
    rgba(245, 158, 11, 0.95) 50%, 
    rgba(5, 150, 105, 0.95) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
  
  .loading-content {
    text-align: center;
    color: white;
    
    .justice-scale {
      width: 80px;
      height: 60px;
      margin: 0 auto 30px;
      position: relative;
      
      .scale-beam {
        width: 60px;
        height: 4px;
        background: #ffd700;
        position: absolute;
        top: 20px;
        left: 10px;
        border-radius: 2px;
        animation: balance 3s ease-in-out infinite;
      }
      
      .scale-left,
      .scale-right {
        width: 20px;
        height: 15px;
        background: #ffd700;
        position: absolute;
        top: 25px;
        border-radius: 0 0 10px 10px;
        animation: scale-sway 3s ease-in-out infinite;
      }
      
      .scale-left {
        left: 5px;
        animation-delay: -0.5s;
      }
      
      .scale-right {
        right: 5px;
        animation-delay: 0.5s;
      }
    }
    
    .loading-text {
      font-size: 18px;
      font-weight: 500;
      margin: 0;
      opacity: 0.9;
      animation: text-glow 2s ease-in-out infinite alternate;
    }
  }
}

.legal-aesthetics-bg {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: -1;
  
  .justice-particles {
    position: absolute;
    width: 100%;
    height: 100%;
    background-image: 
      radial-gradient(2px 2px at 20px 30px, rgba(255, 215, 0, 0.3), transparent),
      radial-gradient(2px 2px at 40px 70px, rgba(255, 255, 255, 0.2), transparent),
      radial-gradient(1px 1px at 90px 40px, rgba(255, 215, 0, 0.4), transparent);
    background-repeat: repeat;
    background-size: 100px 100px;
    animation: particles-float 20s linear infinite;
  }
  
  .law-lines {
    position: absolute;
    width: 100%;
    height: 100%;
    background-image: 
      linear-gradient(90deg, transparent 98%, rgba(255, 215, 0, 0.1) 100%),
      linear-gradient(0deg, transparent 98%, rgba(255, 255, 255, 0.05) 100%);
    background-size: 50px 50px;
    animation: lines-move 15s linear infinite;
  }
}

@keyframes balance {
  0%, 100% { transform: rotate(0deg); }
  25% { transform: rotate(-2deg); }
  75% { transform: rotate(2deg); }
}

@keyframes scale-sway {
  0%, 100% { transform: translateY(0px); }
  50% { transform: translateY(-3px); }
}

@keyframes text-glow {
  0% { text-shadow: 0 0 10px rgba(255, 215, 0, 0.5); }
  100% { text-shadow: 0 0 20px rgba(255, 215, 0, 0.8); }
}

@keyframes particles-float {
  0% { transform: translateY(0px); }
  100% { transform: translateY(-100px); }
}

@keyframes lines-move {
  0% { transform: translate(0, 0); }
  100% { transform: translate(50px, 50px); }
}



// 主要内容区域
.main-content {
  flex: 1;
}

// 页面转换动画
.page-enter-active,
.page-leave-active {
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.page-enter-from {
  opacity: 0;
  transform: translateY(20px);
}

.page-leave-to {
  opacity: 0;
  transform: translateY(-20px);
}

// 页脚样式
.main-footer {
  background: linear-gradient(135deg, #1e3a8a, #3b82f6);
  color: white;
  padding: 3rem 0 1rem;
  margin-top: auto;
}

.footer-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.footer-content {
  display: grid;
  grid-template-columns: 2fr 1fr 1fr;
  gap: 3rem;
  margin-bottom: 2rem;
  
  @media (max-width: 768px) {
    grid-template-columns: 1fr;
    gap: 2rem;
  }
}

.footer-section {
  .footer-title {
    font-size: 1.5rem;
    font-weight: 700;
    margin-bottom: 1rem;
    background: linear-gradient(135deg, #ffffff, #f0f9ff);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
  }
  
  .footer-subtitle {
    font-size: 1.1rem;
    font-weight: 600;
    margin-bottom: 1rem;
    opacity: 0.9;
  }
  
  .footer-description {
    opacity: 0.8;
    line-height: 1.6;
  }
}

.footer-links {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  
  a {
    color: rgba(255, 255, 255, 0.8);
    text-decoration: none;
    transition: all 0.3s ease;
    
    &:hover {
      color: white;
      transform: translateX(4px);
    }
  }
}

.footer-bottom {
  text-align: center;
  padding-top: 2rem;
  border-top: 1px solid rgba(255, 255, 255, 0.2);
  opacity: 0.7;
}

// 滚动条美化
::-webkit-scrollbar {
  width: 8px;
}

::-webkit-scrollbar-track {
  background: #f1f5f9;
}

::-webkit-scrollbar-thumb {
  background: linear-gradient(135deg, #8b5cf6, #a78bfa);
  border-radius: 4px;
  
  &:hover {
    background: linear-gradient(135deg, #7c3aed, #8b5cf6);
  }
}

// 选择文本样式
::selection {
  background: rgba(139, 92, 246, 0.2);
  color: #1e3a8a;
}

// 焦点样式
:focus-visible {
  outline: 2px solid #8b5cf6;
  outline-offset: 2px;
}
</style>