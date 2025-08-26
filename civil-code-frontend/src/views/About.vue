<template>
  <div class="about-page">
    <!-- 关于页面头部 -->
    <section class="about-header">
      <div class="container">
        <h1 class="page-title">关于我们</h1>
        <p class="page-subtitle">让法律如诗般美丽，如歌般动听</p>
      </div>
    </section>

    <!-- 项目介绍 -->
    <section class="project-intro">
      <div class="container">
        <div class="intro-grid">
          <div class="intro-content">
            <h2 class="section-title">民法典生活游戏</h2>
            <p class="intro-text">
              民法典生活游戏是一个创新的法律学习平台，通过游戏化的方式让用户在虚拟城市中体验真实的法律场景。
              我们相信法律不应该是枯燥的条文，而应该是生活中的智慧指南。
            </p>
            <p class="intro-text">
              通过沉浸式的3D虚拟环境、互动式的案例学习和美学化的界面设计，
              我们致力于让每一个用户都能在轻松愉快的氛围中掌握民法典的核心知识。
            </p>
            <div class="feature-highlights">
              <div class="highlight-item">
                <div class="highlight-icon">🏙️</div>
                <div class="highlight-text">虚拟法律城市</div>
              </div>
              <div class="highlight-item">
                <div class="highlight-icon">🎮</div>
                <div class="highlight-text">游戏化学习</div>
              </div>
              <div class="highlight-item">
                <div class="highlight-icon">🎨</div>
                <div class="highlight-text">美学化设计</div>
              </div>
              <div class="highlight-item">
                <div class="highlight-icon">🤝</div>
                <div class="highlight-text">社区互动</div>
              </div>
            </div>
          </div>
          <div class="intro-visual">
            <div class="visual-card">
              <div class="card-icon">⚖️</div>
              <h3>正义与美学的融合</h3>
              <p>将严肃的法律知识与优美的视觉设计相结合，创造独特的学习体验。</p>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 核心功能 -->
    <section class="core-features">
      <div class="container">
        <h2 class="section-title">核心功能</h2>
        <div class="features-grid">
          <div class="feature-card" v-for="feature in coreFeatures" :key="feature.id">
            <div class="feature-icon">{{ feature.icon }}</div>
            <h3 class="feature-title">{{ feature.title }}</h3>
            <p class="feature-description">{{ feature.description }}</p>
            <ul class="feature-points">
              <li v-for="point in feature.points" :key="point">{{ point }}</li>
            </ul>
          </div>
        </div>
      </div>
    </section>

    <!-- 技术架构 -->
    <section class="tech-stack">
      <div class="container">
        <h2 class="section-title">技术架构</h2>
        <div class="tech-grid">
          <div class="tech-category">
            <h3 class="tech-title">前端技术</h3>
            <div class="tech-items">
              <div class="tech-item" v-for="tech in frontendTech" :key="tech.name">
                <div class="tech-icon">{{ tech.icon }}</div>
                <div class="tech-info">
                  <div class="tech-name">{{ tech.name }}</div>
                  <div class="tech-desc">{{ tech.description }}</div>
                </div>
              </div>
            </div>
          </div>
          <div class="tech-category">
            <h3 class="tech-title">后端技术</h3>
            <div class="tech-items">
              <div class="tech-item" v-for="tech in backendTech" :key="tech.name">
                <div class="tech-icon">{{ tech.icon }}</div>
                <div class="tech-info">
                  <div class="tech-name">{{ tech.name }}</div>
                  <div class="tech-desc">{{ tech.description }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 团队介绍 -->
    <section class="team-section">
      <div class="container">
        <h2 class="section-title">开发团队</h2>
        <div class="team-grid">
          <div class="team-member" v-for="member in teamMembers" :key="member.id">
            <div class="member-avatar">{{ member.name[0] }}</div>
            <h3 class="member-name">{{ member.name }}</h3>
            <p class="member-role">{{ member.role }}</p>
            <p class="member-bio">{{ member.bio }}</p>
            <div class="member-skills">
              <span class="skill-tag" v-for="skill in member.skills" :key="skill">
                {{ skill }}
              </span>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 联系我们 -->
    <section class="contact-section">
      <div class="container">
        <div class="contact-grid">
          <div class="contact-info">
            <h2 class="section-title">联系我们</h2>
            <p class="contact-text">
              如果您对我们的项目有任何建议或想法，欢迎随时与我们联系。
              我们期待与您一起推动法律教育的创新发展。
            </p>
            <div class="contact-methods">
              <div class="contact-item">
                <div class="contact-icon">📧</div>
                <div class="contact-details">
                  <div class="contact-label">邮箱</div>
                  <div class="contact-value">contact@civilcode-game.com</div>
                </div>
              </div>
              <div class="contact-item">
                <div class="contact-icon">🌐</div>
                <div class="contact-details">
                  <div class="contact-label">官网</div>
                  <div class="contact-value">www.civilcode-game.com</div>
                </div>
              </div>
              <div class="contact-item">
                <div class="contact-icon">💬</div>
                <div class="contact-details">
                  <div class="contact-label">微信群</div>
                  <div class="contact-value">扫码加入学习交流群</div>
                </div>
              </div>
            </div>
          </div>
          <div class="contact-form">
            <h3>发送消息</h3>
            <form @submit.prevent="submitMessage">
              <div class="form-group">
                <input type="text" v-model="contactForm.name" placeholder="您的姓名" required>
              </div>
              <div class="form-group">
                <input type="email" v-model="contactForm.email" placeholder="您的邮箱" required>
              </div>
              <div class="form-group">
                <textarea v-model="contactForm.message" placeholder="您的消息" rows="5" required></textarea>
              </div>
              <button type="submit" class="btn btn-primary">发送消息</button>
            </form>
          </div>
        </div>
      </div>
    </section>

    <!-- 版权信息 -->
    <footer class="about-footer">
      <div class="container">
        <div class="footer-content">
          <div class="footer-logo">
            <div class="logo-icon">⚖️</div>
            <div class="logo-text">民法典生活游戏</div>
          </div>
          <div class="footer-text">
            <p>&copy; 2024 民法典生活游戏. 保留所有权利.</p>
            <p>让法律学习成为一种美的享受</p>
          </div>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

// 联系表单
const contactForm = ref({
  name: '',
  email: '',
  message: ''
})

// 核心功能
const coreFeatures = ref([
  {
    id: 1,
    icon: '🏙️',
    title: '虚拟法律城市',
    description: '在3D虚拟城市中体验真实的法律场景',
    points: [
      '沉浸式3D环境',
      '真实场景模拟',
      '互动式学习体验',
      '多样化生活场景'
    ]
  },
  {
    id: 2,
    icon: '📚',
    title: '智能学习系统',
    description: '个性化的学习路径和智能推荐',
    points: [
      'AI智能推荐',
      '个性化学习计划',
      '进度跟踪分析',
      '知识图谱构建'
    ]
  },
  {
    id: 3,
    icon: '⚖️',
    title: '案例库系统',
    description: '海量真实案例，深度解析法律条文',
    points: [
      '真实案例库',
      '多维度分析',
      '判决书解读',
      '法条关联分析'
    ]
  },
  {
    id: 4,
    icon: '🤝',
    title: '社区互动',
    description: '与其他学习者交流讨论，共同成长',
    points: [
      '讨论社区',
      '专家答疑',
      '学习小组',
      '经验分享'
    ]
  }
])

// 前端技术栈
const frontendTech = ref([
  { name: 'Vue 3', icon: '🟢', description: '现代化前端框架' },
  { name: 'TypeScript', icon: '🔷', description: '类型安全的JavaScript' },
  { name: 'Vite', icon: '⚡', description: '快速构建工具' },
  { name: 'Pinia', icon: '🍍', description: '状态管理库' },
  { name: 'Three.js', icon: '🎮', description: '3D图形库' },
  { name: 'SCSS', icon: '🎨', description: '样式预处理器' }
])

// 后端技术栈
const backendTech = ref([
  { name: 'Spring Boot', icon: '🍃', description: 'Java企业级框架' },
  { name: 'Spring Cloud', icon: '☁️', description: '微服务架构' },
  { name: 'MySQL', icon: '🐬', description: '关系型数据库' },
  { name: 'Redis', icon: '🔴', description: '内存数据库' },
  { name: 'MongoDB', icon: '🍃', description: '文档数据库' },
  { name: 'Docker', icon: '🐳', description: '容器化部署' }
])

// 团队成员
const teamMembers = ref([
  {
    id: 1,
    name: '张法官',
    role: '项目负责人',
    bio: '资深法律专家，致力于法律教育创新',
    skills: ['法律专业', '项目管理', '教育设计']
  },
  {
    id: 2,
    name: '李工程师',
    role: '技术总监',
    bio: '全栈开发工程师，专注于教育技术',
    skills: ['Vue.js', 'Spring Boot', '系统架构']
  },
  {
    id: 3,
    name: '王设计师',
    role: 'UI/UX设计师',
    bio: '用户体验设计专家，追求美学与功能的平衡',
    skills: ['UI设计', 'UX设计', '交互设计']
  },
  {
    id: 4,
    name: '陈产品',
    role: '产品经理',
    bio: '教育产品专家，深度理解用户需求',
    skills: ['产品设计', '用户研究', '数据分析']
  }
])

// 提交消息
const submitMessage = () => {
  console.log('提交联系消息:', contactForm.value)
  // 这里可以添加实际的提交逻辑
  alert('消息已发送，我们会尽快回复您！')
  
  // 重置表单
  contactForm.value = {
    name: '',
    email: '',
    message: ''
  }
}
</script>

<style lang="scss" scoped>
.about-page {
  min-height: 100vh;
}

// 页面头部
.about-header {
  background: linear-gradient(135deg, #1e3a8a, #3b82f6);
  color: white;
  padding: 4rem 0;
  text-align: center;
}

.page-title {
  font-size: 3.5rem;
  font-weight: 700;
  margin-bottom: 1rem;
}

.page-subtitle {
  font-size: 1.5rem;
  opacity: 0.9;
}

// 项目介绍
.project-intro {
  padding: 4rem 0;
  background: white;
}

.intro-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 4rem;
  align-items: center;
  
  @media (max-width: 768px) {
    grid-template-columns: 1fr;
    gap: 2rem;
  }
}

.section-title {
  font-size: 2.5rem;
  font-weight: 700;
  color: #1e3a8a;
  margin-bottom: 2rem;
}

.intro-text {
  font-size: 1.1rem;
  line-height: 1.8;
  color: #64748b;
  margin-bottom: 1.5rem;
}

.feature-highlights {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1rem;
  margin-top: 2rem;
}

.highlight-item {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 1rem;
  background: #f8fafc;
  border-radius: 8px;
  
  .highlight-icon {
    font-size: 1.5rem;
  }
  
  .highlight-text {
    font-weight: 600;
    color: #1e3a8a;
  }
}

.visual-card {
  background: linear-gradient(135deg, #8b5cf6, #3b82f6);
  color: white;
  padding: 2rem;
  border-radius: 16px;
  text-align: center;
  
  .card-icon {
    font-size: 4rem;
    margin-bottom: 1rem;
  }
  
  h3 {
    font-size: 1.5rem;
    margin-bottom: 1rem;
  }
  
  p {
    opacity: 0.9;
    line-height: 1.6;
  }
}

// 核心功能
.core-features {
  padding: 4rem 0;
  background: #f8fafc;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 2rem;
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
    margin-bottom: 1.5rem;
    line-height: 1.6;
  }
  
  .feature-points {
    list-style: none;
    padding: 0;
    
    li {
      padding: 0.5rem 0;
      color: #475569;
      position: relative;
      padding-left: 1.5rem;
      
      &::before {
        content: '✓';
        position: absolute;
        left: 0;
        color: #059669;
        font-weight: 600;
      }
    }
  }
}

// 技术架构
.tech-stack {
  padding: 4rem 0;
  background: white;
}

.tech-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 3rem;
}

.tech-category {
  .tech-title {
    font-size: 1.5rem;
    font-weight: 600;
    color: #1e3a8a;
    margin-bottom: 1.5rem;
  }
}

.tech-item {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1rem;
  border-radius: 8px;
  margin-bottom: 1rem;
  transition: all 0.3s ease;
  
  &:hover {
    background: #f8fafc;
  }
  
  .tech-icon {
    font-size: 1.5rem;
  }
  
  .tech-name {
    font-weight: 600;
    color: #1e3a8a;
    margin-bottom: 0.25rem;
  }
  
  .tech-desc {
    font-size: 0.875rem;
    color: #64748b;
  }
}

// 团队介绍
.team-section {
  padding: 4rem 0;
  background: #f8fafc;
}

.team-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 2rem;
}

.team-member {
  background: white;
  padding: 2rem;
  border-radius: 16px;
  text-align: center;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  
  &:hover {
    transform: translateY(-4px);
  }
  
  .member-avatar {
    width: 80px;
    height: 80px;
    border-radius: 50%;
    background: linear-gradient(135deg, #8b5cf6, #3b82f6);
    color: white;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 2rem;
    font-weight: 700;
    margin: 0 auto 1rem;
  }
  
  .member-name {
    font-size: 1.25rem;
    font-weight: 600;
    color: #1e3a8a;
    margin-bottom: 0.5rem;
  }
  
  .member-role {
    color: #8b5cf6;
    font-weight: 500;
    margin-bottom: 1rem;
  }
  
  .member-bio {
    color: #64748b;
    line-height: 1.6;
    margin-bottom: 1.5rem;
  }
  
  .member-skills {
    display: flex;
    flex-wrap: wrap;
    gap: 0.5rem;
    justify-content: center;
  }
  
  .skill-tag {
    background: #e0e7ff;
    color: #3730a3;
    padding: 0.25rem 0.75rem;
    border-radius: 12px;
    font-size: 0.875rem;
  }
}

// 联系我们
.contact-section {
  padding: 4rem 0;
  background: white;
}

.contact-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 4rem;
  
  @media (max-width: 768px) {
    grid-template-columns: 1fr;
    gap: 2rem;
  }
}

.contact-text {
  font-size: 1.1rem;
  line-height: 1.8;
  color: #64748b;
  margin-bottom: 2rem;
}

.contact-item {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 1.5rem;
  
  .contact-icon {
    font-size: 1.5rem;
  }
  
  .contact-label {
    font-weight: 600;
    color: #1e3a8a;
    margin-bottom: 0.25rem;
  }
  
  .contact-value {
    color: #64748b;
  }
}

.contact-form {
  background: #f8fafc;
  padding: 2rem;
  border-radius: 16px;
  
  h3 {
    font-size: 1.5rem;
    font-weight: 600;
    color: #1e3a8a;
    margin-bottom: 1.5rem;
  }
  
  .form-group {
    margin-bottom: 1.5rem;
    
    input, textarea {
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
    }
  }
}

.btn {
  padding: 0.75rem 2rem;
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
}

// 页脚
.about-footer {
  background: #1e3a8a;
  color: white;
  padding: 2rem 0;
}

.footer-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  
  @media (max-width: 768px) {
    flex-direction: column;
    gap: 1rem;
    text-align: center;
  }
}

.footer-logo {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  
  .logo-icon {
    font-size: 2rem;
  }
  
  .logo-text {
    font-size: 1.25rem;
    font-weight: 600;
  }
}

.footer-text {
  text-align: right;
  
  @media (max-width: 768px) {
    text-align: center;
  }
  
  p {
    margin-bottom: 0.25rem;
    opacity: 0.9;
  }
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 1rem;
}
</style>