<template>
  <div class="learning-center">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="container">
        <h1 class="page-title">学习中心</h1>
        <p class="page-subtitle">系统化学习民法典知识，构建完整的法律知识体系</p>
      </div>
    </div>
    
    <!-- 学习进度概览 -->
    <div class="progress-overview">
      <div class="container">
        <div class="progress-cards">
          <div class="progress-card">
            <div class="card-icon">📚</div>
            <div class="card-content">
              <div class="card-title">总体进度</div>
              <div class="progress-bar">
                <div class="progress-fill" :style="{ width: `${overallProgress}%` }"></div>
              </div>
              <div class="progress-text">{{ overallProgress }}% 完成</div>
            </div>
          </div>
          
          <div class="progress-card">
            <div class="card-icon">⚖️</div>
            <div class="card-content">
              <div class="card-title">法律素养</div>
              <div class="progress-bar">
                <div class="progress-fill legal" :style="{ width: `${legalLiteracy}%` }"></div>
              </div>
              <div class="progress-text">{{ legalLiteracy }}% 掌握</div>
            </div>
          </div>
          
          <div class="progress-card">
            <div class="card-icon">🎯</div>
            <div class="card-content">
              <div class="card-title">学习目标</div>
              <div class="goal-text">成为法律达人</div>
              <div class="goal-progress">还需学习 {{ remainingDays }} 天</div>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 学习路径 -->
    <div class="learning-paths">
      <div class="container">
        <h2 class="section-title">学习路径</h2>
        
        <div class="paths-grid">
          <div 
            v-for="path in learningPaths" 
            :key="path.id"
            @click="selectPath(path)"
            class="path-card"
            :class="{ 
              completed: path.completed,
              current: path.isCurrent,
              locked: path.locked 
            }"
          >
            <div class="path-header">
              <div class="path-icon">{{ path.icon }}</div>
              <div class="path-info">
                <h3 class="path-title">{{ path.title }}</h3>
                <p class="path-description">{{ path.description }}</p>
              </div>
              <div class="path-status">
                <div v-if="path.completed" class="status-completed">✅</div>
                <div v-else-if="path.locked" class="status-locked">🔒</div>
                <div v-else class="status-progress">{{ path.progress }}%</div>
              </div>
            </div>
            
            <div class="path-details">
              <div class="path-stats">
                <span class="stat">{{ path.chaptersCount }}章节</span>
                <span class="stat">{{ path.estimatedHours }}小时</span>
                <span class="stat">{{ path.difficulty }}</span>
              </div>
              
              <div class="path-progress-bar">
                <div class="progress-fill" :style="{ width: `${path.progress}%` }"></div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 推荐学习内容 -->
    <div class="recommended-content">
      <div class="container">
        <h2 class="section-title">为您推荐</h2>
        
        <div class="content-tabs">
          <button 
            v-for="tab in contentTabs" 
            :key="tab.id"
            @click="activeTab = tab.id"
            class="tab-btn"
            :class="{ active: activeTab === tab.id }"
          >
            {{ tab.label }}
          </button>
        </div>
        
        <div class="content-list">
          <div 
            v-for="item in filteredContent" 
            :key="item.id"
            class="content-item"
          >
            <div class="item-thumbnail">
              <div class="thumbnail-icon">{{ item.icon }}</div>
            </div>
            
            <div class="item-content">
              <h4 class="item-title">{{ item.title }}</h4>
              <p class="item-description">{{ item.description }}</p>
              
              <div class="item-meta">
                <span class="meta-type">{{ item.type }}</span>
                <span class="meta-duration">{{ item.duration }}</span>
                <span class="meta-difficulty">{{ item.difficulty }}</span>
              </div>
            </div>
            
            <div class="item-actions">
              <button @click="startLearning(item)" class="start-btn">
                开始学习
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'

// 响应式数据
const overallProgress = ref(68)
const legalLiteracy = ref(72)
const remainingDays = ref(45)
const activeTab = ref('articles')

// 内容标签
const contentTabs = ref([
  { id: 'articles', label: '法条学习' },
  { id: 'cases', label: '案例分析' },
  { id: 'scenarios', label: '场景体验' },
  { id: 'tests', label: '练习测试' }
])

// 学习路径
const learningPaths = ref([
  {
    id: 1,
    title: '民法典基础',
    description: '学习民法典的基本原则和核心概念',
    icon: '📖',
    chaptersCount: 8,
    estimatedHours: 12,
    difficulty: '初级',
    progress: 100,
    completed: true,
    isCurrent: false,
    locked: false
  },
  {
    id: 2,
    title: '物权法精要',
    description: '深入理解物权的种类、取得和保护',
    icon: '🏠',
    chaptersCount: 12,
    estimatedHours: 18,
    difficulty: '中级',
    progress: 65,
    completed: false,
    isCurrent: true,
    locked: false
  },
  {
    id: 3,
    title: '合同法实务',
    description: '掌握合同的订立、履行和违约责任',
    icon: '📝',
    chaptersCount: 15,
    estimatedHours: 22,
    difficulty: '中级',
    progress: 0,
    completed: false,
    isCurrent: false,
    locked: false
  },
  {
    id: 4,
    title: '侵权责任法',
    description: '学习侵权行为的认定和责任承担',
    icon: '⚠️',
    chaptersCount: 10,
    estimatedHours: 15,
    difficulty: '高级',
    progress: 0,
    completed: false,
    isCurrent: false,
    locked: true
  }
])

// 推荐内容
const recommendedContent = ref([
  {
    id: 1,
    type: 'articles',
    title: '民法典第275条详解',
    description: '深入解析建筑区划内停车位的归属问题',
    icon: '📚',
    duration: '15分钟',
    difficulty: '中级'
  },
  {
    id: 2,
    type: 'cases',
    title: '停车位纠纷典型案例',
    description: '通过真实案例理解停车位权属争议',
    icon: '⚖️',
    duration: '20分钟',
    difficulty: '中级'
  },
  {
    id: 3,
    type: 'scenarios',
    title: '小区物业纠纷处理',
    description: '模拟真实场景，学习纠纷解决方法',
    icon: '🎭',
    duration: '25分钟',
    difficulty: '中级'
  },
  {
    id: 4,
    type: 'tests',
    title: '物权法基础测试',
    description: '检验您对物权法基本概念的掌握程度',
    icon: '📝',
    duration: '10分钟',
    difficulty: '初级'
  }
])

// 计算属性
const filteredContent = computed(() => {
  return recommendedContent.value.filter(item => item.type === activeTab.value)
})

// 方法
const selectPath = (path: any) => {
  if (path.locked) {
    // 显示解锁提示
    return
  }
  
  console.log('选择学习路径:', path)
  // 这里可以跳转到具体的学习路径页面
}

const startLearning = (item: any) => {
  console.log('开始学习:', item)
  // 根据内容类型跳转到相应页面
  switch (item.type) {
    case 'articles':
      // 跳转到法条学习页面
      break
    case 'cases':
      // 跳转到案例页面
      break
    case 'scenarios':
      // 跳转到场景页面
      break
    case 'tests':
      // 跳转到测试页面
      break
  }
}
</script>