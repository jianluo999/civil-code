<template>
  <div class="egg-ui">
    <!-- 蛋仔风格顶部导航 -->
    <header class="egg-header">
      <div class="header-content">
        <div class="logo-section">
          <div class="egg-logo">
            <div class="logo-egg">🥚</div>
            <span class="logo-text">蛋仔民法典</span>
          </div>
        </div>
        
        <nav class="main-nav">
          <div class="nav-item" v-for="item in navItems" :key="item.key" 
               :class="{ active: activeNav === item.key }"
               @click="setActiveNav(item.key)">
            <div class="nav-icon">{{ item.icon }}</div>
            <span class="nav-text">{{ item.label }}</span>
          </div>
        </nav>
        
        <div class="user-section">
          <div class="user-avatar">
            <EggCharacter type="citizen" :name="userName" />
          </div>
        </div>
      </div>
    </header>
    
    <!-- 蛋仔风格侧边栏 -->
    <aside class="egg-sidebar" :class="{ collapsed: sidebarCollapsed }">
      <div class="sidebar-toggle" @click="toggleSidebar">
        <div class="toggle-icon">{{ sidebarCollapsed ? '👉' : '👈' }}</div>
      </div>
      
      <div class="sidebar-content">
        <div class="sidebar-section">
          <h3 class="section-title">快速导航</h3>
          <div class="quick-actions">
            <div v-for="action in quickActions" :key="action.key" 
                 class="action-item egg-btn primary"
                 @click="handleQuickAction(action.key)">
              <span class="action-icon">{{ action.icon }}</span>
              <span class="action-text" v-if="!sidebarCollapsed">{{ action.label }}</span>
            </div>
          </div>
        </div>
        
        <div class="sidebar-section" v-if="!sidebarCollapsed">
          <h3 class="section-title">学习进度</h3>
          <div class="progress-card egg-card">
            <div class="progress-item">
              <span class="progress-label">民法典基础</span>
              <div class="egg-progress">
                <div class="progress-bar" :style="{ width: '75%' }"></div>
              </div>
              <span class="progress-value">75%</span>
            </div>
            <div class="progress-item">
              <span class="progress-label">案例分析</span>
              <div class="egg-progress">
                <div class="progress-bar" :style="{ width: '45%' }"></div>
              </div>
              <span class="progress-value">45%</span>
            </div>
          </div>
        </div>
      </div>
    </aside>
    
    <!-- 主内容区域 -->
    <main class="egg-main" :class="{ 'sidebar-collapsed': sidebarCollapsed }">
      <slot></slot>
    </main>
    
    <!-- 蛋仔风格浮动按钮 -->
    <div class="floating-actions">
      <div class="fab-item" v-for="fab in fabItems" :key="fab.key"
           :class="fab.class"
           @click="handleFabClick(fab.key)">
        <span class="fab-icon">{{ fab.icon }}</span>
      </div>
    </div>
    
    <!-- 蛋仔风格通知 -->
    <div class="egg-notifications">
      <transition-group name="notification" tag="div">
        <div v-for="notification in notifications" :key="notification.id"
             class="notification-item egg-card"
             :class="notification.type">
          <div class="notification-icon">{{ getNotificationIcon(notification.type) }}</div>
          <div class="notification-content">
            <div class="notification-title">{{ notification.title }}</div>
            <div class="notification-message">{{ notification.message }}</div>
          </div>
          <button class="notification-close" @click="removeNotification(notification.id)">×</button>
        </div>
      </transition-group>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import EggCharacter from './EggCharacter.vue'

interface NavItem {
  key: string
  label: string
  icon: string
}

interface QuickAction {
  key: string
  label: string
  icon: string
}

interface FabItem {
  key: string
  icon: string
  class: string
}

interface Notification {
  id: string
  type: 'success' | 'warning' | 'error' | 'info'
  title: string
  message: string
}

const activeNav = ref('home')
const sidebarCollapsed = ref(false)
const userName = ref('小蛋仔')

const navItems: NavItem[] = [
  { key: 'home', label: '首页', icon: '🏠' },
  { key: 'city', label: '虚拟城市', icon: '🏙️' },
  { key: 'cases', label: '案例库', icon: '📚' },
  { key: 'learning', label: '学习中心', icon: '🎓' },
  { key: 'community', label: '社区', icon: '👥' }
]

const quickActions: QuickAction[] = [
  { key: 'new-case', label: '新建案例', icon: '➕' },
  { key: 'search', label: '搜索', icon: '🔍' },
  { key: 'favorites', label: '收藏', icon: '⭐' },
  { key: 'history', label: '历史', icon: '📖' }
]

const fabItems: FabItem[] = [
  { key: 'help', icon: '❓', class: 'fab-help' },
  { key: 'chat', icon: '💬', class: 'fab-chat' },
  { key: 'settings', icon: '⚙️', class: 'fab-settings' }
]

const notifications = ref<Notification[]>([
  {
    id: '1',
    type: 'success',
    title: '学习完成',
    message: '恭喜你完成了民法典第一章的学习！'
  }
])

const setActiveNav = (key: string) => {
  activeNav.value = key
}

const toggleSidebar = () => {
  sidebarCollapsed.value = !sidebarCollapsed.value
}

const handleQuickAction = (key: string) => {
  console.log('Quick action:', key)
}

const handleFabClick = (key: string) => {
  console.log('FAB click:', key)
}

const getNotificationIcon = (type: string) => {
  const icons = {
    success: '✅',
    warning: '⚠️',
    error: '❌',
    info: 'ℹ️'
  }
  return icons[type as keyof typeof icons] || 'ℹ️'
}

const removeNotification = (id: string) => {
  const index = notifications.value.findIndex(n => n.id === id)
  if (index > -1) {
    notifications.value.splice(index, 1)
  }
}
</script>

<style lang="scss" scoped>
@import '@/styles/egg-party-theme.scss';

.egg-ui {
  min-height: 100vh;
  background: var(--egg-bg-primary);
  position: relative;
}

.egg-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 70px;
  background: var(--egg-bg-card);
  box-shadow: var(--egg-shadow-md);
  z-index: 1000;
  
  .header-content {
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 var(--egg-space-lg);
    max-width: 1400px;
    margin: 0 auto;
  }
}

.logo-section {
  .egg-logo {
    display: flex;
    align-items: center;
    gap: var(--egg-space-md);
    
    .logo-egg {
      font-size: 32px;
      animation: eggWobble 3s ease-in-out infinite;
    }
    
    .logo-text {
      font-size: var(--egg-text-xl);
      font-weight: 700;
      background: var(--egg-gradient-primary);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
    }
  }
}

.main-nav {
  display: flex;
  gap: var(--egg-space-md);
  
  .nav-item {
    display: flex;
    align-items: center;
    gap: var(--egg-space-sm);
    padding: var(--egg-space-md) var(--egg-space-lg);
    border-radius: var(--egg-radius-full);
    cursor: pointer;
    transition: all var(--egg-duration-normal);
    
    &:hover {
      background: var(--egg-bg-secondary);
      transform: translateY(-2px);
    }
    
    &.active {
      background: var(--egg-gradient-primary);
      color: var(--egg-text-white);
      box-shadow: var(--egg-shadow-md);
    }
    
    .nav-icon {
      font-size: var(--egg-text-lg);
    }
    
    .nav-text {
      font-weight: 600;
    }
  }
}

.user-section {
  .user-avatar {
    cursor: pointer;
    transition: transform var(--egg-duration-normal);
    
    &:hover {
      transform: scale(1.1);
    }
  }
}

.egg-sidebar {
  position: fixed;
  top: 70px;
  left: 0;
  width: 280px;
  height: calc(100vh - 70px);
  background: var(--egg-bg-card);
  box-shadow: var(--egg-shadow-md);
  transition: all var(--egg-duration-normal);
  z-index: 900;
  overflow-y: auto;
  
  &.collapsed {
    width: 80px;
  }
  
  .sidebar-toggle {
    position: absolute;
    top: var(--egg-space-lg);
    right: -15px;
    width: 30px;
    height: 30px;
    background: var(--egg-gradient-secondary);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    box-shadow: var(--egg-shadow-md);
    z-index: 10;
    
    .toggle-icon {
      font-size: 14px;
    }
  }
  
  .sidebar-content {
    padding: var(--egg-space-xl) var(--egg-space-lg);
  }
}

.sidebar-section {
  margin-bottom: var(--egg-space-xl);
  
  .section-title {
    font-size: var(--egg-text-lg);
    font-weight: 600;
    color: var(--egg-text-primary);
    margin-bottom: var(--egg-space-md);
  }
}

.quick-actions {
  display: flex;
  flex-direction: column;
  gap: var(--egg-space-sm);
  
  .action-item {
    display: flex;
    align-items: center;
    gap: var(--egg-space-md);
    padding: var(--egg-space-md);
    border-radius: var(--egg-radius-lg);
    cursor: pointer;
    
    .action-icon {
      font-size: var(--egg-text-lg);
      min-width: 24px;
    }
  }
}

.progress-card {
  .progress-item {
    display: flex;
    align-items: center;
    gap: var(--egg-space-md);
    margin-bottom: var(--egg-space-md);
    
    .progress-label {
      font-size: var(--egg-text-sm);
      color: var(--egg-text-secondary);
      min-width: 80px;
    }
    
    .egg-progress {
      flex: 1;
    }
    
    .progress-value {
      font-size: var(--egg-text-sm);
      font-weight: 600;
      color: var(--egg-primary);
      min-width: 40px;
    }
  }
}

.egg-main {
  margin-left: 280px;
  margin-top: 70px;
  padding: var(--egg-space-xl);
  transition: margin-left var(--egg-duration-normal);
  
  &.sidebar-collapsed {
    margin-left: 80px;
  }
}

.floating-actions {
  position: fixed;
  bottom: var(--egg-space-xl);
  right: var(--egg-space-xl);
  display: flex;
  flex-direction: column;
  gap: var(--egg-space-md);
  z-index: 1000;
  
  .fab-item {
    width: 56px;
    height: 56px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    box-shadow: var(--egg-shadow-lg);
    transition: all var(--egg-duration-normal);
    
    &:hover {
      transform: scale(1.1);
      box-shadow: var(--egg-shadow-xl);
    }
    
    &.fab-help {
      background: var(--egg-gradient-primary);
    }
    
    &.fab-chat {
      background: var(--egg-gradient-secondary);
    }
    
    &.fab-settings {
      background: linear-gradient(135deg, var(--egg-purple) 0%, var(--egg-blue) 100%);
    }
    
    .fab-icon {
      font-size: var(--egg-text-xl);
      color: var(--egg-text-white);
    }
  }
}

.egg-notifications {
  position: fixed;
  top: 90px;
  right: var(--egg-space-xl);
  width: 320px;
  z-index: 1100;
  
  .notification-item {
    display: flex;
    align-items: flex-start;
    gap: var(--egg-space-md);
    padding: var(--egg-space-lg);
    margin-bottom: var(--egg-space-md);
    border-left: 4px solid;
    
    &.success {
      border-left-color: var(--egg-green);
      background: rgba(0, 184, 148, 0.1);
    }
    
    &.warning {
      border-left-color: var(--egg-yellow);
      background: rgba(253, 203, 110, 0.1);
    }
    
    &.error {
      border-left-color: var(--egg-red);
      background: rgba(232, 67, 147, 0.1);
    }
    
    &.info {
      border-left-color: var(--egg-blue);
      background: rgba(108, 92, 231, 0.1);
    }
    
    .notification-icon {
      font-size: var(--egg-text-lg);
    }
    
    .notification-content {
      flex: 1;
      
      .notification-title {
        font-weight: 600;
        margin-bottom: var(--egg-space-xs);
      }
      
      .notification-message {
        font-size: var(--egg-text-sm);
        color: var(--egg-text-secondary);
      }
    }
    
    .notification-close {
      background: none;
      border: none;
      font-size: var(--egg-text-lg);
      cursor: pointer;
      color: var(--egg-text-secondary);
      
      &:hover {
        color: var(--egg-text-primary);
      }
    }
  }
}

.notification-enter-active,
.notification-leave-active {
  transition: all var(--egg-duration-normal);
}

.notification-enter-from {
  opacity: 0;
  transform: translateX(100%);
}

.notification-leave-to {
  opacity: 0;
  transform: translateX(100%);
}

@media (max-width: 768px) {
  .egg-sidebar {
    transform: translateX(-100%);
    
    &.collapsed {
      transform: translateX(0);
    }
  }
  
  .egg-main {
    margin-left: 0;
    
    &.sidebar-collapsed {
      margin-left: 80px;
    }
  }
  
  .main-nav {
    display: none;
  }
}
</style>