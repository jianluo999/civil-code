<template>
  <div class="community-page">
    <!-- 页面头部 -->
    <section class="community-header">
      <div class="container">
        <h1 class="page-title">法律学习社区</h1>
        <p class="page-description">
          与志同道合的法律学习者交流心得，分享经验，共同成长
        </p>
      </div>
    </section>

    <!-- 社区统计 -->
    <section class="community-stats">
      <div class="container">
        <div class="stats-grid">
          <div class="stat-card" v-for="stat in communityStats" :key="stat.label">
            <div class="stat-icon">{{ stat.icon }}</div>
            <div class="stat-number">{{ stat.value }}</div>
            <div class="stat-label">{{ stat.label }}</div>
          </div>
        </div>
      </div>
    </section>

    <!-- 主要内容区域 -->
    <section class="community-content">
      <div class="container">
        <div class="content-grid">
          <!-- 左侧：讨论区 -->
          <div class="discussions-section">
            <div class="section-header">
              <h2>热门讨论</h2>
              <button class="btn btn-primary" @click="showNewTopicModal = true">
                发起讨论
              </button>
            </div>
            
            <div class="discussions-list">
              <article 
                class="discussion-card" 
                v-for="discussion in discussions" 
                :key="discussion.id"
                @click="viewDiscussion(discussion.id)"
              >
                <div class="discussion-header">
                  <div class="user-info">
                    <div class="user-avatar">{{ discussion.author.name[0] }}</div>
                    <div class="user-details">
                      <div class="user-name">{{ discussion.author.name }}</div>
                      <div class="post-time">{{ formatTime(discussion.createdAt) }}</div>
                    </div>
                  </div>
                  <div class="discussion-category">{{ discussion.category }}</div>
                </div>
                
                <h3 class="discussion-title">{{ discussion.title }}</h3>
                <p class="discussion-excerpt">{{ discussion.excerpt }}</p>
                
                <div class="discussion-footer">
                  <div class="discussion-stats">
                    <span class="stat-item">
                      <span class="icon">💬</span>
                      {{ discussion.replies }}
                    </span>
                    <span class="stat-item">
                      <span class="icon">👍</span>
                      {{ discussion.likes }}
                    </span>
                    <span class="stat-item">
                      <span class="icon">👁️</span>
                      {{ discussion.views }}
                    </span>
                  </div>
                  <div class="discussion-tags">
                    <span 
                      class="tag" 
                      v-for="tag in discussion.tags" 
                      :key="tag"
                    >
                      {{ tag }}
                    </span>
                  </div>
                </div>
              </article>
            </div>
          </div>

          <!-- 右侧：侧边栏 -->
          <aside class="community-sidebar">
            <!-- 学习排行榜 -->
            <div class="sidebar-card">
              <h3 class="card-title">学习排行榜</h3>
              <div class="leaderboard">
                <div 
                  class="leaderboard-item" 
                  v-for="(user, index) in leaderboard" 
                  :key="user.id"
                >
                  <div class="rank">{{ index + 1 }}</div>
                  <div class="user-info">
                    <div class="user-avatar">{{ user.name[0] }}</div>
                    <div class="user-name">{{ user.name }}</div>
                  </div>
                  <div class="user-score">{{ user.score }}分</div>
                </div>
              </div>
            </div>

            <!-- 热门标签 -->
            <div class="sidebar-card">
              <h3 class="card-title">热门标签</h3>
              <div class="popular-tags">
                <span 
                  class="tag-item" 
                  v-for="tag in popularTags" 
                  :key="tag.name"
                  @click="filterByTag(tag.name)"
                >
                  {{ tag.name }} ({{ tag.count }})
                </span>
              </div>
            </div>

            <!-- 最新活动 -->
            <div class="sidebar-card">
              <h3 class="card-title">最新活动</h3>
              <div class="activities">
                <div 
                  class="activity-item" 
                  v-for="activity in recentActivities" 
                  :key="activity.id"
                >
                  <div class="activity-icon">{{ activity.icon }}</div>
                  <div class="activity-content">
                    <div class="activity-title">{{ activity.title }}</div>
                    <div class="activity-time">{{ formatTime(activity.time) }}</div>
                  </div>
                </div>
              </div>
            </div>
          </aside>
        </div>
      </div>
    </section>

    <!-- 新话题模态框 -->
    <div class="modal-overlay" v-if="showNewTopicModal" @click="showNewTopicModal = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>发起新讨论</h3>
          <button class="close-btn" @click="showNewTopicModal = false">×</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="submitNewTopic">
            <div class="form-group">
              <label>讨论标题</label>
              <input 
                type="text" 
                v-model="newTopic.title" 
                placeholder="请输入讨论标题"
                required
              >
            </div>
            <div class="form-group">
              <label>分类</label>
              <select v-model="newTopic.category" required>
                <option value="">请选择分类</option>
                <option value="总则">总则</option>
                <option value="物权">物权</option>
                <option value="合同">合同</option>
                <option value="人格权">人格权</option>
                <option value="婚姻家庭">婚姻家庭</option>
                <option value="继承">继承</option>
                <option value="侵权责任">侵权责任</option>
              </select>
            </div>
            <div class="form-group">
              <label>内容</label>
              <textarea 
                v-model="newTopic.content" 
                placeholder="请详细描述您的问题或想法..."
                rows="6"
                required
              ></textarea>
            </div>
            <div class="form-group">
              <label>标签</label>
              <input 
                type="text" 
                v-model="newTopic.tags" 
                placeholder="请输入标签，用逗号分隔"
              >
            </div>
            <div class="form-actions">
              <button type="button" class="btn btn-secondary" @click="showNewTopicModal = false">
                取消
              </button>
              <button type="submit" class="btn btn-primary">
                发布讨论
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'

// 响应式数据
const showNewTopicModal = ref(false)
const newTopic = ref({
  title: '',
  category: '',
  content: '',
  tags: ''
})

// 社区统计数据
const communityStats = ref([
  { icon: '👥', value: '2,580', label: '活跃用户' },
  { icon: '💬', value: '1,234', label: '讨论话题' },
  { icon: '📚', value: '856', label: '学习笔记' },
  { icon: '🏆', value: '342', label: '优质回答' }
])

// 讨论列表
const discussions = ref([
  {
    id: '1',
    title: '关于民法典中物权变动的几个问题',
    excerpt: '最近在学习物权编时，对于物权变动的生效要件有些疑问，特别是登记对抗主义和登记生效主义的区别...',
    author: { id: '1', name: '法律小白', avatar: '' },
    category: '物权',
    replies: 23,
    likes: 45,
    views: 156,
    tags: ['物权', '登记', '变动'],
    createdAt: new Date('2024-01-20T10:30:00')
  },
  {
    id: '2',
    title: '合同法中的违约责任如何认定？',
    excerpt: '在实际案例中，如何准确认定违约责任？违约金和损害赔偿的关系是什么？',
    author: { id: '2', name: '学法者', avatar: '' },
    category: '合同',
    replies: 18,
    likes: 32,
    views: 89,
    tags: ['合同', '违约', '责任'],
    createdAt: new Date('2024-01-19T15:45:00')
  },
  {
    id: '3',
    title: '人格权保护的新发展',
    excerpt: '民法典人格权编相比以前的法律有哪些创新？网络时代的人格权保护有什么特点？',
    author: { id: '3', name: '权利卫士', avatar: '' },
    category: '人格权',
    replies: 15,
    likes: 28,
    views: 67,
    tags: ['人格权', '网络', '保护'],
    createdAt: new Date('2024-01-18T09:20:00')
  }
])

// 排行榜数据
const leaderboard = ref([
  { id: '1', name: '法律达人', score: 2580 },
  { id: '2', name: '民法专家', score: 2340 },
  { id: '3', name: '学习之星', score: 2156 },
  { id: '4', name: '法条通', score: 1987 },
  { id: '5', name: '案例王', score: 1823 }
])

// 热门标签
const popularTags = ref([
  { name: '物权', count: 156 },
  { name: '合同', count: 134 },
  { name: '侵权', count: 98 },
  { name: '婚姻', count: 87 },
  { name: '继承', count: 76 },
  { name: '人格权', count: 65 }
])

// 最新活动
const recentActivities = ref([
  {
    id: '1',
    icon: '🎉',
    title: '法律知识竞赛开始报名',
    time: new Date('2024-01-20T14:00:00')
  },
  {
    id: '2',
    icon: '📖',
    title: '新增100个经典案例',
    time: new Date('2024-01-19T16:30:00')
  },
  {
    id: '3',
    icon: '🏅',
    title: '月度优秀学习者评选',
    time: new Date('2024-01-18T11:15:00')
  }
])

// 方法
const formatTime = (date: Date) => {
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  
  if (days === 0) {
    const hours = Math.floor(diff / (1000 * 60 * 60))
    if (hours === 0) {
      const minutes = Math.floor(diff / (1000 * 60))
      return `${minutes}分钟前`
    }
    return `${hours}小时前`
  } else if (days === 1) {
    return '昨天'
  } else if (days < 7) {
    return `${days}天前`
  } else {
    return date.toLocaleDateString()
  }
}

const viewDiscussion = (id: string) => {
  // 跳转到讨论详情页
  console.log('查看讨论:', id)
}

const filterByTag = (tagName: string) => {
  // 按标签筛选讨论
  console.log('筛选标签:', tagName)
}

const submitNewTopic = () => {
  // 提交新话题
  console.log('提交新话题:', newTopic.value)
  showNewTopicModal.value = false
  // 重置表单
  newTopic.value = {
    title: '',
    category: '',
    content: '',
    tags: ''
  }
}

onMounted(() => {
  console.log('社区页面加载完成')
})
</script>

<style lang="scss" scoped>
.community-page {
  min-height: 100vh;
  background: #f8fafc;
}

// 页面头部
.community-header {
  background: linear-gradient(135deg, #1e3a8a, #3b82f6);
  color: white;
  padding: 4rem 0;
  text-align: center;
}

.page-title {
  font-size: 3rem;
  font-weight: 700;
  margin-bottom: 1rem;
}

.page-description {
  font-size: 1.2rem;
  opacity: 0.9;
  max-width: 600px;
  margin: 0 auto;
}

// 社区统计
.community-stats {
  padding: 3rem 0;
  background: white;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 2rem;
}

.stat-card {
  text-align: center;
  padding: 2rem;
  
  .stat-icon {
    font-size: 3rem;
    margin-bottom: 1rem;
  }
  
  .stat-number {
    font-size: 2.5rem;
    font-weight: 700;
    color: #1e3a8a;
    margin-bottom: 0.5rem;
  }
  
  .stat-label {
    color: #64748b;
    font-size: 1.1rem;
  }
}

// 主要内容
.community-content {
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

// 讨论区
.discussions-section {
  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 2rem;
    
    h2 {
      font-size: 1.8rem;
      font-weight: 600;
      color: #1e3a8a;
    }
  }
}

.discussion-card {
  background: white;
  border-radius: 12px;
  padding: 1.5rem;
  margin-bottom: 1.5rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  transition: all 0.3s ease;
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
  }
}

.discussion-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: linear-gradient(135deg, #8b5cf6, #3b82f6);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
}

.user-name {
  font-weight: 600;
  color: #1e3a8a;
}

.post-time {
  font-size: 0.875rem;
  color: #64748b;
}

.discussion-category {
  background: #8b5cf6;
  color: white;
  padding: 0.25rem 0.75rem;
  border-radius: 12px;
  font-size: 0.875rem;
  font-weight: 500;
}

.discussion-title {
  font-size: 1.25rem;
  font-weight: 600;
  color: #1e3a8a;
  margin-bottom: 0.75rem;
  line-height: 1.4;
}

.discussion-excerpt {
  color: #64748b;
  line-height: 1.6;
  margin-bottom: 1rem;
}

.discussion-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.discussion-stats {
  display: flex;
  gap: 1rem;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 0.25rem;
  color: #64748b;
  font-size: 0.875rem;
  
  .icon {
    font-size: 1rem;
  }
}

.discussion-tags {
  display: flex;
  gap: 0.5rem;
}

.tag {
  background: #f1f5f9;
  color: #475569;
  padding: 0.25rem 0.5rem;
  border-radius: 6px;
  font-size: 0.75rem;
}

// 侧边栏
.community-sidebar {
  .sidebar-card {
    background: white;
    border-radius: 12px;
    padding: 1.5rem;
    margin-bottom: 1.5rem;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    
    .card-title {
      font-size: 1.2rem;
      font-weight: 600;
      color: #1e3a8a;
      margin-bottom: 1rem;
    }
  }
}

// 排行榜
.leaderboard-item {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.75rem 0;
  border-bottom: 1px solid #f1f5f9;
  
  &:last-child {
    border-bottom: none;
  }
  
  .rank {
    width: 24px;
    height: 24px;
    border-radius: 50%;
    background: #8b5cf6;
    color: white;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 0.875rem;
    font-weight: 600;
  }
  
  .user-info {
    flex: 1;
    display: flex;
    align-items: center;
    gap: 0.5rem;
    
    .user-avatar {
      width: 32px;
      height: 32px;
      font-size: 0.875rem;
    }
    
    .user-name {
      font-size: 0.875rem;
    }
  }
  
  .user-score {
    font-weight: 600;
    color: #8b5cf6;
  }
}

// 热门标签
.popular-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}

.tag-item {
  background: #f1f5f9;
  color: #475569;
  padding: 0.5rem 0.75rem;
  border-radius: 8px;
  font-size: 0.875rem;
  cursor: pointer;
  transition: all 0.3s ease;
  
  &:hover {
    background: #8b5cf6;
    color: white;
  }
}

// 最新活动
.activity-item {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.75rem 0;
  border-bottom: 1px solid #f1f5f9;
  
  &:last-child {
    border-bottom: none;
  }
  
  .activity-icon {
    font-size: 1.5rem;
  }
  
  .activity-title {
    font-weight: 500;
    color: #1e3a8a;
    margin-bottom: 0.25rem;
  }
  
  .activity-time {
    font-size: 0.75rem;
    color: #64748b;
  }
}

// 按钮样式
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

// 模态框
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 12px;
  width: 90%;
  max-width: 600px;
  max-height: 90vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem;
  border-bottom: 1px solid #f1f5f9;
  
  h3 {
    font-size: 1.5rem;
    font-weight: 600;
    color: #1e3a8a;
  }
  
  .close-btn {
    background: none;
    border: none;
    font-size: 1.5rem;
    cursor: pointer;
    color: #64748b;
    
    &:hover {
      color: #1e3a8a;
    }
  }
}

.modal-body {
  padding: 1.5rem;
}

// 表单样式
.form-group {
  margin-bottom: 1.5rem;
  
  label {
    display: block;
    margin-bottom: 0.5rem;
    font-weight: 500;
    color: #1e3a8a;
  }
  
  input, select, textarea {
    width: 100%;
    padding: 0.75rem;
    border: 2px solid #e2e8f0;
    border-radius: 8px;
    font-size: 1rem;
    transition: border-color 0.3s ease;
    
    &:focus {
      outline: none;
      border-color: #8b5cf6;
    }
  }
  
  textarea {
    resize: vertical;
    min-height: 120px;
  }
}

.form-actions {
  display: flex;
  gap: 1rem;
  justify-content: flex-end;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 1rem;
}
</style>