<template>
  <div class="profile-page">
    <!-- 个人资料头部 -->
    <section class="profile-header">
      <div class="container">
        <div class="profile-banner">
          <div class="profile-info">
            <div class="avatar-section">
              <div class="user-avatar">{{ userProfile.name[0] }}</div>
              <button class="edit-avatar-btn">📷</button>
            </div>
            <div class="user-details">
              <h1 class="user-name">{{ userProfile.name }}</h1>
              <p class="user-title">{{ userProfile.title }}</p>
              <div class="user-stats">
                <div class="stat-item">
                  <span class="stat-number">{{ userProfile.studyDays }}</span>
                  <span class="stat-label">学习天数</span>
                </div>
                <div class="stat-item">
                  <span class="stat-number">{{ userProfile.totalScore }}</span>
                  <span class="stat-label">总积分</span>
                </div>
                <div class="stat-item">
                  <span class="stat-number">{{ userProfile.completedCourses }}</span>
                  <span class="stat-label">完成课程</span>
                </div>
              </div>
            </div>
          </div>
          <div class="profile-actions">
            <button class="btn btn-primary">编辑资料</button>
            <button class="btn btn-secondary">导出学习报告</button>
          </div>
        </div>
      </div>
    </section>

    <!-- 主要内容区域 -->
    <section class="profile-content">
      <div class="container">
        <div class="content-grid">
          <!-- 左侧：学习进度 -->
          <div class="main-content">
            <!-- 学习概览 -->
            <div class="section-card">
              <h2 class="section-title">学习概览</h2>
              <div class="overview-grid">
                <div class="overview-item">
                  <div class="overview-icon">📚</div>
                  <div class="overview-content">
                    <div class="overview-number">{{ learningOverview.articlesRead }}</div>
                    <div class="overview-label">已读文章</div>
                  </div>
                </div>
                <div class="overview-item">
                  <div class="overview-icon">⏱️</div>
                  <div class="overview-content">
                    <div class="overview-number">{{ learningOverview.studyTime }}h</div>
                    <div class="overview-label">学习时长</div>
                  </div>
                </div>
                <div class="overview-item">
                  <div class="overview-icon">🎯</div>
                  <div class="overview-content">
                    <div class="overview-number">{{ learningOverview.accuracy }}%</div>
                    <div class="overview-label">答题准确率</div>
                  </div>
                </div>
                <div class="overview-item">
                  <div class="overview-icon">🏆</div>
                  <div class="overview-content">
                    <div class="overview-number">{{ learningOverview.rank }}</div>
                    <div class="overview-label">全站排名</div>
                  </div>
                </div>
              </div>
            </div>

            <!-- 学习进度 -->
            <div class="section-card">
              <h2 class="section-title">学习进度</h2>
              <div class="progress-list">
                <div class="progress-item" v-for="progress in learningProgress" :key="progress.category">
                  <div class="progress-header">
                    <span class="progress-category">{{ progress.category }}</span>
                    <span class="progress-percentage">{{ progress.percentage }}%</span>
                  </div>
                  <div class="progress-bar">
                    <div class="progress-fill" :style="{ width: progress.percentage + '%' }"></div>
                  </div>
                  <div class="progress-details">
                    <span>{{ progress.completed }}/{{ progress.total }} 已完成</span>
                  </div>
                </div>
              </div>
            </div>

            <!-- 最近学习记录 -->
            <div class="section-card">
              <h2 class="section-title">最近学习记录</h2>
              <div class="study-records">
                <div class="record-item" v-for="record in recentStudyRecords" :key="record.id">
                  <div class="record-icon">{{ record.icon }}</div>
                  <div class="record-content">
                    <div class="record-title">{{ record.title }}</div>
                    <div class="record-details">
                      <span class="record-category">{{ record.category }}</span>
                      <span class="record-score">得分: {{ record.score }}分</span>
                    </div>
                  </div>
                  <div class="record-time">{{ formatTime(record.time) }}</div>
                </div>
              </div>
            </div>
          </div>

          <!-- 右侧：侧边栏 -->
          <aside class="profile-sidebar">
            <!-- 学习目标 -->
            <div class="sidebar-card">
              <h3 class="card-title">学习目标</h3>
              <div class="study-goals">
                <div class="goal-item" v-for="goal in studyGoals" :key="goal.id">
                  <div class="goal-header">
                    <span class="goal-title">{{ goal.title }}</span>
                    <span class="goal-progress">{{ goal.current }}/{{ goal.target }}</span>
                  </div>
                  <div class="goal-bar">
                    <div class="goal-fill" :style="{ width: (goal.current / goal.target * 100) + '%' }"></div>
                  </div>
                </div>
              </div>
            </div>

            <!-- 推荐学习 -->
            <div class="sidebar-card">
              <h3 class="card-title">推荐学习</h3>
              <div class="recommendations">
                <div class="recommendation-item" v-for="rec in recommendations" :key="rec.id">
                  <div class="rec-icon">{{ rec.icon }}</div>
                  <div class="rec-content">
                    <div class="rec-title">{{ rec.title }}</div>
                    <div class="rec-description">{{ rec.description }}</div>
                  </div>
                </div>
              </div>
            </div>
          </aside>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

// 用户资料
const userProfile = ref({
  name: '法律学习者',
  title: '民法典研究生',
  studyDays: 128,
  totalScore: 2580,
  completedCourses: 15
})

// 学习概览
const learningOverview = ref({
  articlesRead: 156,
  studyTime: 89,
  accuracy: 87,
  rank: 23
})

// 学习进度
const learningProgress = ref([
  { category: '总则编', completed: 12, total: 15, percentage: 80 },
  { category: '物权编', completed: 8, total: 12, percentage: 67 },
  { category: '合同编', completed: 15, total: 20, percentage: 75 },
  { category: '人格权编', completed: 6, total: 8, percentage: 75 }
])

// 最近学习记录
const recentStudyRecords = ref([
  {
    id: '1',
    icon: '📖',
    title: '物权变动的生效要件',
    category: '物权编',
    score: 92,
    time: new Date('2024-01-20T14:30:00')
  },
  {
    id: '2',
    icon: '⚖️',
    title: '合同违约责任案例分析',
    category: '合同编',
    score: 88,
    time: new Date('2024-01-19T16:45:00')
  }
])

// 学习目标
const studyGoals = ref([
  { id: '1', title: '每日学习', current: 5, target: 7 },
  { id: '2', title: '本月完成课程', current: 3, target: 5 }
])

// 推荐学习
const recommendations = ref([
  {
    id: '1',
    icon: '📖',
    title: '物权法深度解析',
    description: '基于您的学习进度推荐'
  },
  {
    id: '2',
    icon: '⚖️',
    title: '合同纠纷案例集',
    description: '提升实务能力'
  }
])

// 方法
const formatTime = (date: Date) => {
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  
  if (days === 0) {
    const hours = Math.floor(diff / (1000 * 60 * 60))
    return hours === 0 ? '刚刚' : `${hours}小时前`
  } else if (days === 1) {
    return '昨天'
  } else {
    return `${days}天前`
  }
}
</script>

<style lang="scss" scoped>
.profile-page {
  min-height: 100vh;
  background: #f8fafc;
}

.profile-header {
  background: linear-gradient(135deg, #1e3a8a, #3b82f6);
  color: white;
  padding: 3rem 0;
}

.profile-banner {
  display: flex;
  justify-content: space-between;
  align-items: center;
  
  @media (max-width: 768px) {
    flex-direction: column;
    gap: 2rem;
  }
}

.profile-info {
  display: flex;
  align-items: center;
  gap: 2rem;
}

.avatar-section {
  position: relative;
  
  .user-avatar {
    width: 120px;
    height: 120px;
    border-radius: 50%;
    background: linear-gradient(135deg, #8b5cf6, #f59e0b);
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 3rem;
    font-weight: 700;
    color: white;
  }
  
  .edit-avatar-btn {
    position: absolute;
    bottom: 0;
    right: 0;
    width: 40px;
    height: 40px;
    border-radius: 50%;
    background: #8b5cf6;
    border: none;
    color: white;
    font-size: 1.2rem;
    cursor: pointer;
  }
}

.user-name {
  font-size: 2.5rem;
  font-weight: 700;
  margin-bottom: 0.5rem;
}

.user-title {
  font-size: 1.2rem;
  opacity: 0.9;
  margin-bottom: 1.5rem;
}

.user-stats {
  display: flex;
  gap: 2rem;
  
  .stat-item {
    text-align: center;
    
    .stat-number {
      display: block;
      font-size: 2rem;
      font-weight: 700;
      margin-bottom: 0.25rem;
    }
    
    .stat-label {
      font-size: 0.875rem;
      opacity: 0.8;
    }
  }
}

.profile-actions {
  display: flex;
  gap: 1rem;
}

.profile-content {
  padding: 3rem 0;
}

.content-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 3rem;
  
  @media (max-width: 768px) {
    grid-template-columns: 1fr;
  }
}

.section-card, .sidebar-card {
  background: white;
  border-radius: 12px;
  padding: 2rem;
  margin-bottom: 2rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.section-title, .card-title {
  font-size: 1.5rem;
  font-weight: 600;
  color: #1e3a8a;
  margin-bottom: 1.5rem;
}

.overview-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1.5rem;
}

.overview-item {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1rem;
  background: #f8fafc;
  border-radius: 8px;
  
  .overview-icon {
    font-size: 2rem;
  }
  
  .overview-number {
    font-size: 1.5rem;
    font-weight: 700;
    color: #1e3a8a;
  }
  
  .overview-label {
    color: #64748b;
    font-size: 0.875rem;
  }
}

.progress-item {
  margin-bottom: 1.5rem;
}

.progress-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.5rem;
  
  .progress-category {
    font-weight: 600;
    color: #1e3a8a;
  }
  
  .progress-percentage {
    font-weight: 600;
    color: #8b5cf6;
  }
}

.progress-bar {
  height: 8px;
  background: #e2e8f0;
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 0.5rem;
  
  .progress-fill {
    height: 100%;
    background: linear-gradient(135deg, #8b5cf6, #3b82f6);
    transition: width 0.3s ease;
  }
}

.progress-details {
  font-size: 0.875rem;
  color: #64748b;
}

.record-item {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1rem;
  border-bottom: 1px solid #f1f5f9;
  
  .record-icon {
    font-size: 1.5rem;
  }
  
  .record-content {
    flex: 1;
    
    .record-title {
      font-weight: 600;
      color: #1e3a8a;
      margin-bottom: 0.25rem;
    }
    
    .record-details {
      display: flex;
      gap: 1rem;
      font-size: 0.875rem;
      
      .record-category {
        color: #8b5cf6;
      }
      
      .record-score {
        color: #059669;
      }
    }
  }
  
  .record-time {
    font-size: 0.875rem;
    color: #64748b;
  }
}

.goal-item {
  margin-bottom: 1rem;
}

.goal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.5rem;
  
  .goal-title {
    font-weight: 500;
    color: #1e3a8a;
  }
  
  .goal-progress {
    font-size: 0.875rem;
    color: #8b5cf6;
  }
}

.goal-bar {
  height: 6px;
  background: #e2e8f0;
  border-radius: 3px;
  overflow: hidden;
  
  .goal-fill {
    height: 100%;
    background: #8b5cf6;
    transition: width 0.3s ease;
  }
}

.recommendation-item {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.75rem 0;
  border-bottom: 1px solid #f1f5f9;
  
  .rec-icon {
    font-size: 1.5rem;
  }
  
  .rec-title {
    font-weight: 500;
    color: #1e3a8a;
    margin-bottom: 0.25rem;
  }
  
  .rec-description {
    font-size: 0.875rem;
    color: #64748b;
  }
}

.btn {
  padding: 0.75rem 1.5rem;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  border: none;
  
  &.btn-primary {
    background: #8b5cf6;
    color: white;
    
    &:hover {
      background: #7c3aed;
    }
  }
  
  &.btn-secondary {
    background: #f1f5f9;
    color: #475569;
    
    &:hover {
      background: #e2e8f0;
    }
  }
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 1rem;
}
</style>