<template>
  <div id="app" class="civil-code-mobile-app">
    <!-- 移动端全局加载指示器 -->
    <van-overlay v-if="isLoading" class="loading-overlay">
      <div class="loading-wrapper">
        <div class="mobile-justice-scale">
          <div class="scale-icon">⚖️</div>
          <van-loading size="24px" color="#1989fa">{{ loadingText }}</van-loading>
        </div>
      </div>
    </van-overlay>
    
    <!-- 主要内容区域 -->
    <router-view v-else />
    
    <!-- 移动端通知组件 -->
    <MobileNotification />
    
    <!-- 移动端法律美学背景 -->
    <div class="mobile-legal-bg">
      <div class="mobile-particles"></div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import MobileNotification from '@/components/common/MobileNotification.vue'

const router = useRouter()
const isLoading = ref(true)
const loadingText = ref('正义之光正在照亮...')

// 移动端加载文案
const loadingTexts = [
  '正义之光正在照亮...',
  '法律智慧正在汇聚...',
  '移动学法正在启动...',
  '掌中法宝正在准备...',
  '随身正义正在加载...'
]

let textIndex = 0
const rotateLoadingText = () => {
  const timer = setInterval(() => {
    if (!isLoading.value) {
      clearInterval(timer)
      return
    }
    textIndex = (textIndex + 1) % loadingTexts.length
    loadingText.value = loadingTexts[textIndex]
  }, 1500)
}

onMounted(async () => {
  // 启动加载文案轮播
  rotateLoadingText()
  
  try {
    // 移动端初始化检查
    await checkMobileEnvironment()
    
    // 模拟初始化过程
    await new Promise(resolve => setTimeout(resolve, 2500))
    
    // 初始化完成
    isLoading.value = false
    
    // 移动端欢迎提示
    showToast({
      message: '📱 欢迎使用移动法律助手',
      icon: 'success',
      duration: 2000
    })
    
    // 导航到首页
    await router.push('/')
    
  } catch (error) {
    console.error('移动端初始化失败:', error)
    isLoading.value = false
    showToast({
      message: '初始化失败，请重试',
      icon: 'fail'
    })
  }
})

// 检查移动端环境
const checkMobileEnvironment = async () => {
  // 检查是否为移动设备
  const isMobile = /Android|webOS|iPhone|iPad|iPod|BlackBerry|IEMobile|Opera Mini/i.test(navigator.userAgent)
  
  if (!isMobile && import.meta.env.PROD) {
    showToast({
      message: '建议在移动设备上使用',
      icon: 'info',
      duration: 3000
    })
  }
  
  // 检查网络状态
  if ('navigator' in window && 'onLine' in navigator) {
    if (!navigator.onLine) {
      showToast({
        message: '网络连接异常',
        icon: 'fail'
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.civil-code-mobile-app {
  width: 100%;
  min-height: 100vh;
  position: relative;
  background: linear-gradient(135deg, 
    var(--justice-blue) 0%, 
    var(--wisdom-gold) 50%, 
    var(--harmony-green) 100%);
  
  // 移动端适配
  -webkit-overflow-scrolling: touch;
  -webkit-tap-highlight-color: transparent;
}

.loading-overlay {
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.7);
  
  .loading-wrapper {
    text-align: center;
    color: white;
    
    .mobile-justice-scale {
      .scale-icon {
        font-size: 48px;
        margin-bottom: 20px;
        animation: mobile-scale-bounce 2s ease-in-out infinite;
      }
    }
  }
}

.mobile-legal-bg {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: -1;
  
  .mobile-particles {
    position: absolute;
    width: 100%;
    height: 100%;
    background-image: 
      radial-gradient(1px 1px at 20px 30px, rgba(255, 215, 0, 0.2), transparent),
      radial-gradient(1px 1px at 40px 70px, rgba(255, 255, 255, 0.1), transparent);
    background-repeat: repeat;
    background-size: 60px 60px;
    animation: mobile-particles-float 25s linear infinite;
  }
}

@keyframes mobile-scale-bounce {
  0%, 100% { transform: scale(1) rotate(0deg); }
  25% { transform: scale(1.1) rotate(-5deg); }
  75% { transform: scale(1.1) rotate(5deg); }
}

@keyframes mobile-particles-float {
  0% { transform: translateY(0px) translateX(0px); }
  100% { transform: translateY(-60px) translateX(-30px); }
}

// 移动端全局样式重置
:deep(.van-nav-bar) {
  background: linear-gradient(90deg, var(--justice-primary), var(--justice-light));
  
  .van-nav-bar__title {
    color: white;
    font-weight: 600;
  }
  
  .van-icon {
    color: white;
  }
}

:deep(.van-tabbar) {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-top: 1px solid rgba(30, 58, 138, 0.1);
  
  .van-tabbar-item {
    &--active {
      color: var(--justice-primary);
    }
  }
}

:deep(.van-button--primary) {
  background: linear-gradient(135deg, var(--justice-primary), var(--justice-light));
  border: none;
  box-shadow: 0 4px 12px rgba(30, 58, 138, 0.3);
}

:deep(.van-cell) {
  &:active {
    background-color: rgba(30, 58, 138, 0.05);
  }
}
</style>