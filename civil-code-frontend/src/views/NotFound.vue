<template>
  <div class="not-found-page">
    <div class="container">
      <div class="not-found-content">
        <!-- 404图标 -->
        <div class="error-visual">
          <div class="error-number">404</div>
          <div class="error-icon">⚖️</div>
        </div>
        
        <!-- 错误信息 -->
        <div class="error-message">
          <h1 class="error-title">页面未找到</h1>
          <p class="error-description">
            抱歉，您访问的页面不存在或已被移动。
            <br>
            让我们帮您找到正确的法律学习路径。
          </p>
        </div>
        
        <!-- 建议操作 -->
        <div class="error-actions">
          <router-link to="/" class="btn btn-primary">
            <span class="btn-icon">🏠</span>
            返回首页
          </router-link>
          <button @click="goBack" class="btn btn-secondary">
            <span class="btn-icon">↩️</span>
            返回上页
          </button>
        </div>
        
        <!-- 推荐链接 -->
        <div class="suggested-links">
          <h3 class="suggestions-title">您可能想要访问：</h3>
          <div class="suggestions-grid">
            <router-link to="/virtual-city" class="suggestion-card">
              <div class="suggestion-icon">🏙️</div>
              <div class="suggestion-content">
                <div class="suggestion-title">虚拟法律城市</div>
                <div class="suggestion-desc">体验3D法律场景</div>
              </div>
            </router-link>
            
            <router-link to="/scenarios" class="suggestion-card">
              <div class="suggestion-icon">⚖️</div>
              <div class="suggestion-content">
                <div class="suggestion-title">法律场景模拟</div>
                <div class="suggestion-desc">互动式案例学习</div>
              </div>
            </router-link>
            
            <router-link to="/cases" class="suggestion-card">
              <div class="suggestion-icon">📚</div>
              <div class="suggestion-content">
                <div class="suggestion-title">案例库</div>
                <div class="suggestion-desc">真实案例分析</div>
              </div>
            </router-link>
            
            <router-link to="/learning" class="suggestion-card">
              <div class="suggestion-icon">🎓</div>
              <div class="suggestion-content">
                <div class="suggestion-title">学习中心</div>
                <div class="suggestion-desc">系统化学习</div>
              </div>
            </router-link>
            
            <router-link to="/community" class="suggestion-card">
              <div class="suggestion-icon">🤝</div>
              <div class="suggestion-content">
                <div class="suggestion-title">学习社区</div>
                <div class="suggestion-desc">交流讨论</div>
              </div>
            </router-link>
            
            <router-link to="/profile" class="suggestion-card">
              <div class="suggestion-icon">👤</div>
              <div class="suggestion-content">
                <div class="suggestion-title">个人中心</div>
                <div class="suggestion-desc">学习进度</div>
              </div>
            </router-link>
          </div>
        </div>
        
        <!-- 搜索框 -->
        <div class="search-section">
          <h3 class="search-title">或者搜索您需要的内容：</h3>
          <div class="search-box">
            <input 
              type="text" 
              v-model="searchQuery" 
              placeholder="搜索法律知识、案例、条文..."
              @keyup.enter="performSearch"
            >
            <button @click="performSearch" class="search-btn">
              🔍
            </button>
          </div>
        </div>
        
        <!-- 联系支持 -->
        <div class="support-section">
          <p class="support-text">
            如果您认为这是一个错误，请
            <a href="mailto:support@civilcode-game.com" class="support-link">联系我们</a>
          </p>
        </div>
      </div>
    </div>
    
    <!-- 背景装饰 -->
    <div class="background-decoration">
      <div class="decoration-item decoration-1">⚖️</div>
      <div class="decoration-item decoration-2">📚</div>
      <div class="decoration-item decoration-3">🏛️</div>
      <div class="decoration-item decoration-4">📖</div>
      <div class="decoration-item decoration-5">🎓</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const searchQuery = ref('')

// 返回上一页
const goBack = () => {
  if (window.history.length > 1) {
    router.go(-1)
  } else {
    router.push('/')
  }
}

// 执行搜索
const performSearch = () => {
  if (searchQuery.value.trim()) {
    // 这里可以跳转到搜索页面或执行搜索逻辑
    console.log('搜索:', searchQuery.value)
    // 暂时跳转到学习中心
    router.push('/learning')
  }
}
</script>

<style lang="scss" scoped>
.not-found-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.container {
  max-width: 800px;
  margin: 0 auto;
  padding: 2rem;
  position: relative;
  z-index: 10;
}

.not-found-content {
  text-align: center;
}

// 错误视觉元素
.error-visual {
  position: relative;
  margin-bottom: 2rem;
  
  .error-number {
    font-size: 8rem;
    font-weight: 900;
    color: #1e3a8a;
    opacity: 0.1;
    line-height: 1;
    
    @media (max-width: 768px) {
      font-size: 6rem;
    }
  }
  
  .error-icon {
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    font-size: 4rem;
    animation: swing 2s ease-in-out infinite;
    
    @media (max-width: 768px) {
      font-size: 3rem;
    }
  }
}

// 错误信息
.error-message {
  margin-bottom: 3rem;
  
  .error-title {
    font-size: 2.5rem;
    font-weight: 700;
    color: #1e3a8a;
    margin-bottom: 1rem;
    
    @media (max-width: 768px) {
      font-size: 2rem;
    }
  }
  
  .error-description {
    font-size: 1.1rem;
    color: #64748b;
    line-height: 1.6;
    max-width: 500px;
    margin: 0 auto;
  }
}

// 操作按钮
.error-actions {
  display: flex;
  gap: 1rem;
  justify-content: center;
  margin-bottom: 3rem;
  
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
  border: none;
  cursor: pointer;
  
  &.btn-primary {
    background: linear-gradient(135deg, #8b5cf6, #3b82f6);
    color: white;
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 8px 25px rgba(139, 92, 246, 0.4);
    }
  }
  
  &.btn-secondary {
    background: white;
    color: #64748b;
    border: 2px solid #e2e8f0;
    
    &:hover {
      background: #f8fafc;
      border-color: #cbd5e1;
      transform: translateY(-2px);
    }
  }
  
  .btn-icon {
    font-size: 1.2rem;
  }
}

// 推荐链接
.suggested-links {
  margin-bottom: 3rem;
  
  .suggestions-title {
    font-size: 1.5rem;
    font-weight: 600;
    color: #1e3a8a;
    margin-bottom: 1.5rem;
  }
}

.suggestions-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1rem;
  max-width: 600px;
  margin: 0 auto;
}

.suggestion-card {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 1rem;
  background: white;
  border-radius: 12px;
  text-decoration: none;
  color: inherit;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  
  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
  }
  
  .suggestion-icon {
    font-size: 1.5rem;
    flex-shrink: 0;
  }
  
  .suggestion-content {
    text-align: left;
    
    .suggestion-title {
      font-weight: 600;
      color: #1e3a8a;
      margin-bottom: 0.25rem;
      font-size: 0.9rem;
    }
    
    .suggestion-desc {
      font-size: 0.8rem;
      color: #64748b;
    }
  }
}

// 搜索区域
.search-section {
  margin-bottom: 2rem;
  
  .search-title {
    font-size: 1.2rem;
    font-weight: 600;
    color: #1e3a8a;
    margin-bottom: 1rem;
  }
}

.search-box {
  display: flex;
  max-width: 400px;
  margin: 0 auto;
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  
  input {
    flex: 1;
    padding: 1rem;
    border: none;
    outline: none;
    font-size: 1rem;
    
    &::placeholder {
      color: #9ca3af;
    }
  }
  
  .search-btn {
    padding: 1rem;
    background: #8b5cf6;
    border: none;
    color: white;
    cursor: pointer;
    font-size: 1.2rem;
    transition: background 0.3s ease;
    
    &:hover {
      background: #7c3aed;
    }
  }
}

// 支持区域
.support-section {
  .support-text {
    color: #64748b;
    font-size: 0.9rem;
    
    .support-link {
      color: #8b5cf6;
      text-decoration: none;
      font-weight: 600;
      
      &:hover {
        text-decoration: underline;
      }
    }
  }
}

// 背景装饰
.background-decoration {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  overflow: hidden;
}

.decoration-item {
  position: absolute;
  font-size: 2rem;
  opacity: 0.1;
  animation: float 6s ease-in-out infinite;
  
  &.decoration-1 {
    top: 10%;
    left: 10%;
    animation-delay: 0s;
  }
  
  &.decoration-2 {
    top: 20%;
    right: 15%;
    animation-delay: 1s;
  }
  
  &.decoration-3 {
    bottom: 30%;
    left: 20%;
    animation-delay: 2s;
  }
  
  &.decoration-4 {
    bottom: 20%;
    right: 10%;
    animation-delay: 3s;
  }
  
  &.decoration-5 {
    top: 50%;
    left: 5%;
    animation-delay: 4s;
  }
}

// 动画
@keyframes swing {
  0%, 100% {
    transform: translate(-50%, -50%) rotate(-5deg);
  }
  50% {
    transform: translate(-50%, -50%) rotate(5deg);
  }
}

@keyframes float {
  0%, 100% {
    transform: translateY(0px);
  }
  50% {
    transform: translateY(-20px);
  }
}

// 响应式设计
@media (max-width: 768px) {
  .suggestions-grid {
    grid-template-columns: 1fr;
  }
  
  .suggestion-card {
    justify-content: center;
    text-align: center;
    
    .suggestion-content {
      text-align: center;
    }
  }
}
</style>