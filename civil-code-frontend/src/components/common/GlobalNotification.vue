<template>
  <div class="global-notification">
    <!-- 通知消息列表 -->
    <transition-group name="notification" tag="div" class="notification-list">
      <div 
        v-for="notification in notifications" 
        :key="notification.id"
        class="notification-item"
        :class="[`notification-${notification.type}`, { 'notification-dismissible': notification.dismissible }]"
      >
        <div class="notification-icon">
          {{ getNotificationIcon(notification.type) }}
        </div>
        <div class="notification-content">
          <div class="notification-title">{{ notification.title }}</div>
          <div v-if="notification.message" class="notification-message">{{ notification.message }}</div>
        </div>
        <button 
          v-if="notification.dismissible"
          @click="dismissNotification(notification.id)"
          class="notification-close"
        >
          ×
        </button>
      </div>
    </transition-group>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'

interface Notification {
  id: string
  type: 'success' | 'error' | 'warning' | 'info' | 'legal'
  title: string
  message?: string
  duration?: number
  dismissible?: boolean
}

const notifications = ref<Notification[]>([])

// 获取通知图标
const getNotificationIcon = (type: string) => {
  const icons = {
    success: '✅',
    error: '❌',
    warning: '⚠️',
    info: 'ℹ️',
    legal: '⚖️'
  }
  return icons[type as keyof typeof icons] || 'ℹ️'
}

// 添加通知
const addNotification = (notification: Omit<Notification, 'id'>) => {
  const id = Date.now().toString()
  const newNotification: Notification = {
    id,
    dismissible: true,
    duration: 5000,
    ...notification
  }
  
  notifications.value.push(newNotification)
  
  // 自动移除通知
  if (newNotification.duration && newNotification.duration > 0) {
    setTimeout(() => {
      dismissNotification(id)
    }, newNotification.duration)
  }
}

// 移除通知
const dismissNotification = (id: string) => {
  const index = notifications.value.findIndex(n => n.id === id)
  if (index > -1) {
    notifications.value.splice(index, 1)
  }
}

// 清空所有通知
const clearAllNotifications = () => {
  notifications.value = []
}

// 暴露方法给全局使用
const showSuccess = (title: string, message?: string) => {
  addNotification({ type: 'success', title, message })
}

const showError = (title: string, message?: string) => {
  addNotification({ type: 'error', title, message })
}

const showWarning = (title: string, message?: string) => {
  addNotification({ type: 'warning', title, message })
}

const showInfo = (title: string, message?: string) => {
  addNotification({ type: 'info', title, message })
}

const showLegal = (title: string, message?: string) => {
  addNotification({ type: 'legal', title, message })
}

// 将方法挂载到全局
if (typeof window !== 'undefined') {
  (window as any).$notify = {
    success: showSuccess,
    error: showError,
    warning: showWarning,
    info: showInfo,
    legal: showLegal,
    clear: clearAllNotifications
  }
}

onMounted(() => {
  // 显示欢迎通知
  setTimeout(() => {
    showLegal('欢迎来到民法典生活游戏', '在这里，法律不再是冰冷的条文，而是生活的智慧')
  }, 3000)
})
</script>

<style scoped lang="scss">
.global-notification {
  position: fixed;
  top: 90px;
  right: 20px;
  z-index: 9999;
  max-width: 400px;
  width: 100%;
  
  @media (max-width: 768px) {
    left: 20px;
    right: 20px;
    max-width: none;
  }
}

.notification-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.notification-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 16px;
  border-radius: 12px;
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  position: relative;
  overflow: hidden;
  
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    width: 4px;
    height: 100%;
    background: currentColor;
  }
  
  &.notification-success {
    background: rgba(16, 185, 129, 0.95);
    color: white;
    
    &::before {
      background: #10b981;
    }
  }
  
  &.notification-error {
    background: rgba(239, 68, 68, 0.95);
    color: white;
    
    &::before {
      background: #ef4444;
    }
  }
  
  &.notification-warning {
    background: rgba(245, 158, 11, 0.95);
    color: white;
    
    &::before {
      background: #f59e0b;
    }
  }
  
  &.notification-info {
    background: rgba(59, 130, 246, 0.95);
    color: white;
    
    &::before {
      background: #3b82f6;
    }
  }
  
  &.notification-legal {
    background: rgba(139, 92, 246, 0.95);
    color: white;
    
    &::before {
      background: #8b5cf6;
    }
  }
}

.notification-icon {
  font-size: 20px;
  flex-shrink: 0;
  margin-top: 2px;
}

.notification-content {
  flex: 1;
  
  .notification-title {
    font-size: 16px;
    font-weight: 600;
    margin-bottom: 4px;
    line-height: 1.4;
  }
  
  .notification-message {
    font-size: 14px;
    opacity: 0.9;
    line-height: 1.5;
  }
}

.notification-close {
  background: none;
  border: none;
  color: currentColor;
  font-size: 20px;
  cursor: pointer;
  padding: 0;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  transition: all 0.2s ease;
  flex-shrink: 0;
  
  &:hover {
    background: rgba(255, 255, 255, 0.2);
  }
}

// 动画效果
.notification-enter-active {
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.notification-leave-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 1, 1);
}

.notification-enter-from {
  opacity: 0;
  transform: translateX(100%) scale(0.9);
}

.notification-leave-to {
  opacity: 0;
  transform: translateX(100%) scale(0.9);
}

.notification-move {
  transition: transform 0.3s ease;
}
</style>