<template>
  <div class="mobile-home">
    <!-- 移动端导航栏 -->
    <van-nav-bar 
      title="民法典生活游戏" 
      fixed
      placeholder
      :border="false"
    >
      <template #left>
        <div class="nav-logo">⚖️</div>
      </template>
      <template #right>
        <van-icon name="search" size="18" @click="showSearch = true" />
      </template>
    </van-nav-bar>

    <!-- 主要内容区域 -->
    <div class="home-content">
      <!-- 欢迎横幅 -->
      <div class="welcome-banner">
        <div class="banner-content">
          <h2 class="banner-title">📱 掌中法宝</h2>
          <p class="banner-subtitle">法律就是生活，生活处处有法</p>
          <div class="banner-stats">
            <div class="stat-item">
              <span class="stat-number">1260</span>
              <span class="stat-label">法条</span>
            </div>
            <div class="stat-item">
              <span class="stat-number">10000+</span>
              <span class="stat-label">案例</span>
            </div>
            <div class="stat-item">
              <span class="stat-number">24/7</span>
              <span class="stat-label">随身学法</span>
            </div>
          </div>
        </div>
        <div class="banner-decoration">
          <div class="floating-icon">⚖️</div>
          <div class="floating-icon">📚</div>
          <div class="floating-icon">🏛️</div>
        </div>
      </div>

      <!-- 快速入口 -->
      <div class="quick-actions">
        <van-grid :column-num="2" :gutter="12" :border="false">
          <van-grid-item
            v-for="action in quickActions"
            :key="action.name"
            :icon="action.icon"
            :text="action.text"
            :to="action.path"
            class="action-item"
          />
        </van-grid>
      </div>

      <!-- 今日推荐 -->
      <div class="daily-recommendation">
        <div class="section-header">
          <h3 class="section-title">📅 今日推荐</h3>
          <van-button type="primary" size="mini" plain @click="refreshRecommendation">
            换一批
          </van-button>
        </div>
        
        <van-swipe :autoplay="3000" indicator-color="white">
          <van-swipe-item v-for="item in recommendations" :key="item.id">
            <div class="recommendation-card" @click="openRecommendation(item)">
              <div class="card-content">
                <div class="card-icon">{{ item.icon }}</div>
                <div class="card-info">
                  <h4 class="card-title">{{ item.title }}</h4>
                  <p class="card-desc">{{ item.description }}</p>
                  <div class="card-tags">
                    <van-tag 
                      v-for="tag in item.tags" 
                      :key="tag" 
                      size="mini" 
                      type="primary"
                    >
                      {{ tag }}
                    </van-tag>
                  </div>
                </div>
              </div>
            </div>
          </van-swipe-item>
        </van-swipe>
      </div>

      <!-- 学习进度 -->
      <div class="learning-progress">
        <div class="section-header">
          <h3 class="section-title">📈 学习进度</h3>
          <router-link to="/learning" class="more-link">查看详情</router-link>
        </div>
        
        <div class="progress-card">
          <div class="progress-info">
            <div class="progress-text">
              <span class="progress-label">总体进度</span>
              <span class="progress-value">{{ userProgress.percentage }}%</span>
            </div>
            <van-progress 
              :percentage="userProgress.percentage" 
              color="linear-gradient(to right, #1e3a8a, #3b82f6)"
              track-color="#f0f0f0"
            />
          </div>
          <div class="progress-stats">
            <div class="stat">
              <span class="stat-value">{{ userProgress.completedArticles }}</span>
              <span class="stat-label">已学法条</span>
            </div>
            <div class="stat">
              <span class="stat-value">{{ userProgress.studyDays }}</span>
              <span class="stat-label">学习天数</span>
            </div>
            <div class="stat">
              <span class="stat-value">{{ userProgress.achievements }}</span>
              <span class="stat-label">获得成就</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 热门话题 -->
      <div class="hot-topics">
        <div class="section-header">
          <h3 class="section-title">🔥 热门话题</h3>
          <router-link to="/community" class="more-link">更多</router-link>
        </div>
        
        <div class="topics-list">
          <div 
            v-for="topic in hotTopics" 
            :key="topic.id"
            class="topic-item"
            @click="openTopic(topic)"
          >
            <div class="topic-content">
              <h4 class="topic-title">{{ topic.title }}</h4>
              <p class="topic-summary">{{ topic.summary }}</p>
              <div class="topic-meta">
                <span class="topic-replies">{{ topic.replies }}回复</span>
                <span class="topic-time">{{ formatTime(topic.updateTime) }}</span>
              </div>
            </div>
            <div class="topic-icon">💬</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 搜索弹窗 -->
    <van-popup v-model:show="showSearch" position="top" :style="{ height: '100%' }">
      <div class="search-container">
        <van-search
          v-model="searchKeyword"
          placeholder="搜索法条、案例、话题..."
          show-action
          @search="handleSearch"
          @cancel="showSearch = false"
        />
        <div class="search-suggestions">
          <div class="suggestion-title">热门搜索</div>
          <van-tag 
            v-for="tag in searchSuggestions" 
            :key="tag"
            size="medium"
            @click="searchKeyword = tag; handleSearch()"
          >
            {{ tag }}
          </van-tag>
        </div>
      </div>
    </van-popup>

    <!-- 底部标签栏 -->
    <van-tabbar v-model="activeTab" fixed placeholder>
      <van-tabbar-item icon="home-o" to="/">首页</van-tabbar-item>
      <van-tabbar-item icon="location-o" to="/city">城市</van-tabbar-item>
      <van-tabbar-item icon="play-circle-o" to="/scenario">场景</van-tabbar-item>
      <van-tabbar-item icon="records" to="/cases">案例</van-tabbar-item>
      <van-tabbar-item icon="user-o" to="/profile">我的</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'

const router = useRouter()
const activeTab = ref(0)
const showSearch = ref(false)
const searchKeyword = ref('')

// 快速入口
const quickActions = ref([
  { name: 'city', icon: '🏙️', text: '虚拟城市', path: '/city' },
  { name: 'scenario', icon: '🎭', text: '生活场景', path: '/scenario' },
  { name: 'cases', icon: '📚', text: '案例库', path: '/cases' },
  { name: 'community', icon: '👥', text: '法律社区', path: '/community' }
])

// 今日推荐
const recommendations = ref([
  {
    id: 1,
    icon: '🏠',
    title: '购房那些事',
    description: '了解购房过程中的法律风险和权益保护',
    tags: ['物权法', '合同法', '消费者权益']
  },
  {
    id: 2,
    icon: '💼',
    title: '职场维权指南',
    description: '掌握劳动关系中的权利义务',
    tags: ['劳动法', '合同法', '人格权']
  },
  {
    id: 3,
    icon: '👨‍👩‍👧‍👦',
    title: '家庭法律课堂',
    description: '婚姻家庭中的法律智慧',
    tags: ['婚姻法', '继承法', '未成年人保护']
  }
])

// 用户学习进度
const userProgress = ref({
  percentage: 23,
  completedArticles: 289,
  studyDays: 15,
  achievements: 8
})

// 热门话题
const hotTopics = ref([
  {
    id: 1,
    title: '小区停车位归属问题讨论',
    summary: '开发商说停车位是他们的，业主认为应该共有...',
    replies: 156,
    updateTime: new Date(Date.now() - 2 * 60 * 60 * 1000) // 2小时前
  },
  {
    id: 2,
    title: '网购退货遇到的法律问题',
    summary: '商家拒绝退货，说是特殊商品不支持退换...',
    replies: 89,
    updateTime: new Date(Date.now() - 5 * 60 * 60 * 1000) // 5小时前
  },
  {
    id: 3,
    title: '租房押金能否要回来？',
    summary: '房东以各种理由扣押金，该如何维权...',
    replies: 234,
    updateTime: new Date(Date.now() - 1 * 24 * 60 * 60 * 1000) // 1天前
  }
])

// 搜索建议
const searchSuggestions = ref([
  '购房合同', '劳动纠纷', '婚姻财产', '交通事故', '网购维权'
])

onMounted(() => {
  // 移动端首页初始化
  console.log('移动端首页加载完成')
})

// 刷新推荐内容
const refreshRecommendation = () => {
  showToast('正在为您推荐新内容...')
  // 这里可以调用API刷新推荐内容
}

// 打开推荐内容
const openRecommendation = (item: any) => {
  showToast(`正在打开：${item.title}`)
  // 根据推荐类型跳转到相应页面
}

// 打开话题
const openTopic = (topic: any) => {
  router.push(`/community/topic/${topic.id}`)
}

// 处理搜索
const handleSearch = () => {
  if (!searchKeyword.value.trim()) {
    showToast('请输入搜索关键词')
    return
  }
  
  showToast(`搜索：${searchKeyword.value}`)
  showSearch.value = false
  // 跳转到搜索结果页
  router.push(`/search?q=${encodeURIComponent(searchKeyword.value)}`)
}

// 格式化时间
const formatTime = (time: Date) => {
  const now = new Date()
  const diff = now.getTime() - time.getTime()
  const hours = Math.floor(diff / (1000 * 60 * 60))
  const days = Math.floor(hours / 24)
  
  if (days > 0) {
    return `${days}天前`
  } else if (hours > 0) {
    return `${hours}小时前`
  } else {
    return '刚刚'
  }
}
</script>

<style lang="scss" scoped>
.mobile-home {
  min-height: 100vh;
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
}

.nav-logo {
  font-size: 20px;
  animation: mobile-legal-pulse 2s ease-in-out infinite;
}

.home-content {
  padding: var(--mobile-spacing-base);
  padding-bottom: calc(var(--mobile-tabbar-height) + var(--mobile-spacing-base));
}

.welcome-banner {
  background: linear-gradient(135deg, var(--justice-primary), var(--justice-light));
  border-radius: var(--mobile-border-radius-xl);
  padding: var(--mobile-spacing-xl);
  margin-bottom: var(--mobile-spacing-lg);
  position: relative;
  overflow: hidden;
  color: white;
  
  .banner-content {
    position: relative;
    z-index: 2;
  }
  
  .banner-title {
    font-size: var(--mobile-font-size-3xl);
    font-weight: bold;
    margin-bottom: var(--mobile-spacing-sm);
  }
  
  .banner-subtitle {
    font-size: var(--mobile-font-size-base);
    opacity: 0.9;
    margin-bottom: var(--mobile-spacing-lg);
  }
  
  .banner-stats {
    display: flex;
    justify-content: space-between;
    
    .stat-item {
      text-align: center;
      
      .stat-number {
        display: block;
        font-size: var(--mobile-font-size-xl);
        font-weight: bold;
      }
      
      .stat-label {
        font-size: var(--mobile-font-size-sm);
        opacity: 0.8;
      }
    }
  }
  
  .banner-decoration {
    position: absolute;
    top: 0;
    right: 0;
    width: 100%;
    height: 100%;
    z-index: 1;
    
    .floating-icon {
      position: absolute;
      font-size: 24px;
      opacity: 0.2;
      animation: mobile-bounce-in 3s ease-in-out infinite;
      
      &:nth-child(1) {
        top: 20%;
        right: 10%;
        animation-delay: 0s;
      }
      
      &:nth-child(2) {
        top: 60%;
        right: 20%;
        animation-delay: 1s;
      }
      
      &:nth-child(3) {
        top: 40%;
        right: 5%;
        animation-delay: 2s;
      }
    }
  }
}

.quick-actions {
  margin-bottom: var(--mobile-spacing-lg);
  
  :deep(.van-grid-item__content) {
    background: white;
    border-radius: var(--mobile-border-radius-lg);
    box-shadow: var(--mobile-shadow-card);
    padding: var(--mobile-spacing-lg);
    
    &:active {
      background: var(--mobile-touch-feedback-bg);
    }
  }
  
  :deep(.van-grid-item__icon) {
    font-size: 32px;
    margin-bottom: var(--mobile-spacing-sm);
  }
  
  :deep(.van-grid-item__text) {
    font-size: var(--mobile-font-size-base);
    font-weight: 500;
    color: var(--solemnity-court);
  }
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--mobile-spacing-base);
  
  .section-title {
    font-size: var(--mobile-font-size-lg);
    font-weight: 600;
    color: var(--solemnity-court);
    margin: 0;
  }
  
  .more-link {
    color: var(--justice-primary);
    font-size: var(--mobile-font-size-sm);
    text-decoration: none;
  }
}

.daily-recommendation {
  margin-bottom: var(--mobile-spacing-lg);
  
  .recommendation-card {
    background: white;
    border-radius: var(--mobile-border-radius-lg);
    margin: 0 var(--mobile-spacing-xs);
    box-shadow: var(--mobile-shadow-card);
    overflow: hidden;
    
    .card-content {
      padding: var(--mobile-spacing-lg);
      display: flex;
      align-items: flex-start;
      gap: var(--mobile-spacing-base);
      
      .card-icon {
        font-size: 32px;
        flex-shrink: 0;
      }
      
      .card-info {
        flex: 1;
        
        .card-title {
          font-size: var(--mobile-font-size-lg);
          font-weight: 600;
          margin: 0 0 var(--mobile-spacing-sm) 0;
          color: var(--solemnity-court);
        }
        
        .card-desc {
          font-size: var(--mobile-font-size-sm);
          color: var(--solemnity-judgment);
          margin: 0 0 var(--mobile-spacing-base) 0;
          line-height: 1.4;
        }
        
        .card-tags {
          display: flex;
          gap: var(--mobile-spacing-xs);
          flex-wrap: wrap;
        }
      }
    }
  }
}

.learning-progress {
  margin-bottom: var(--mobile-spacing-lg);
  
  .progress-card {
    background: white;
    border-radius: var(--mobile-border-radius-lg);
    padding: var(--mobile-spacing-lg);
    box-shadow: var(--mobile-shadow-card);
    
    .progress-info {
      margin-bottom: var(--mobile-spacing-lg);
      
      .progress-text {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: var(--mobile-spacing-sm);
        
        .progress-label {
          font-size: var(--mobile-font-size-base);
          color: var(--solemnity-court);
        }
        
        .progress-value {
          font-size: var(--mobile-font-size-lg);
          font-weight: bold;
          color: var(--justice-primary);
        }
      }
    }
    
    .progress-stats {
      display: flex;
      justify-content: space-between;
      
      .stat {
        text-align: center;
        
        .stat-value {
          display: block;
          font-size: var(--mobile-font-size-xl);
          font-weight: bold;
          color: var(--justice-primary);
        }
        
        .stat-label {
          font-size: var(--mobile-font-size-sm);
          color: var(--solemnity-judgment);
        }
      }
    }
  }
}

.hot-topics {
  .topics-list {
    background: white;
    border-radius: var(--mobile-border-radius-lg);
    box-shadow: var(--mobile-shadow-card);
    overflow: hidden;
    
    .topic-item {
      display: flex;
      align-items: center;
      padding: var(--mobile-spacing-lg);
      border-bottom: 1px solid #f0f0f0;
      
      &:last-child {
        border-bottom: none;
      }
      
      &:active {
        background: var(--mobile-touch-feedback-bg);
      }
      
      .topic-content {
        flex: 1;
        
        .topic-title {
          font-size: var(--mobile-font-size-base);
          font-weight: 600;
          margin: 0 0 var(--mobile-spacing-xs) 0;
          color: var(--solemnity-court);
        }
        
        .topic-summary {
          font-size: var(--mobile-font-size-sm);
          color: var(--solemnity-judgment);
          margin: 0 0 var(--mobile-spacing-xs) 0;
          line-height: 1.4;
          display: -webkit-box;
          -webkit-line-clamp: 2;
          -webkit-box-orient: vertical;
          overflow: hidden;
        }
        
        .topic-meta {
          display: flex;
          gap: var(--mobile-spacing-base);
          font-size: var(--mobile-font-size-xs);
          color: var(--solemnity-judgment);
        }
      }
      
      .topic-icon {
        font-size: 20px;
        margin-left: var(--mobile-spacing-base);
        opacity: 0.6;
      }
    }
  }
}

.search-container {
  padding: var(--mobile-spacing-base);
  height: 100%;
  background: white;
  
  .search-suggestions {
    margin-top: var(--mobile-spacing-lg);
    
    .suggestion-title {
      font-size: var(--mobile-font-size-base);
      font-weight: 600;
      margin-bottom: var(--mobile-spacing-base);
      color: var(--solemnity-court);
    }
    
    :deep(.van-tag) {
      margin-right: var(--mobile-spacing-sm);
      margin-bottom: var(--mobile-spacing-sm);
    }
  }
}
</style>