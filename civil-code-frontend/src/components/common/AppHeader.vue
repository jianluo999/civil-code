<template>
  <header class="app-header">
    <div class="header-container">
      <!-- Logo和标题 -->
      <div class="header-brand">
        <router-link to="/" class="brand-link">
          <span class="brand-icon">⚖️</span>
          <span class="brand-text">民法典生活游戏</span>
        </router-link>
      </div>
      
      <!-- 导航菜单 -->
      <nav class="header-nav">
        <router-link to="/virtual-city" class="nav-link">虚拟城市</router-link>
        <router-link to="/scenarios" class="nav-link">法律场景</router-link>
        <router-link to="/cases" class="nav-link">案例库</router-link>
        <router-link to="/learning" class="nav-link">学习中心</router-link>
        <router-link to="/community" class="nav-link">法律社区</router-link>
      </nav>
      
      <!-- 用户区域 -->
      <div class="header-user">
        <div v-if="userStore.isLoggedIn" class="user-info">
          <div class="user-avatar">
            <img v-if="userStore.currentUser?.avatar" :src="userStore.currentUser.avatar" alt="头像" />
            <span v-else class="avatar-placeholder">{{ userStore.userName.charAt(0) }}</span>
          </div>
          
          <div class="user-dropdown">
            <button class="user-name" @click="toggleDropdown">
              {{ userStore.userName }}
              <span class="dropdown-arrow">▼</span>
            </button>
            
            <div v-if="showDropdown" class="dropdown-menu">
              <router-link to="/profile" class="dropdown-item" @click="closeDropdown">
                <span class="item-icon">👤</span>
                个人中心
              </router-link>
              <router-link to="/learning-tracker" class="dropdown-item" @click="closeDropdown">
                <span class="item-icon">📊</span>
                学习进度
              </router-link>
              <div class="dropdown-divider"></div>
              <button @click="handleLogout" class="dropdown-item logout-btn">
                <span class="item-icon">🚪</span>
                退出登录
              </button>
            </div>
          </div>
        </div>
        
        <div v-else class="auth-buttons">
          <router-link to="/login" class="auth-btn login-btn">登录</router-link>
          <router-link to="/register" class="auth-btn register-btn">注册</router-link>
        </div>
      </div>
    </div>
  </header>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const showDropdown = ref(false)

const toggleDropdown = () => {
  showDropdown.value = !showDropdown.value
}

const closeDropdown = () => {
  showDropdown.value = false
}

const handleLogout = async () => {
  try {
    await userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/')
  } catch (error) {
    console.error('退出登录失败:', error)
  } finally {
    closeDropdown()
  }
}

// 点击外部关闭下拉菜单
const handleClickOutside = (event: Event) => {
  const target = event.target as HTMLElement
  if (!target.closest('.user-dropdown')) {
    closeDropdown()
  }
}

onMounted(() => {
  document.addEventListener('click', handleClickOutside)
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
})
</script>

<style lang="scss" scoped>
.app-header {
  background: white;
  border-bottom: 1px solid #e5e7eb;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 1rem;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 4rem;
}

.header-brand {
  .brand-link {
    display: flex;
    align-items: center;
    gap: 0.5rem;
    text-decoration: none;
    color: #1e3a8a;
    font-weight: 600;
    font-size: 1.1rem;
    
    .brand-icon {
      font-size: 1.5rem;
    }
    
    &:hover {
      color: #3b82f6;
    }
  }
}

.header-nav {
  display: flex;
  gap: 2rem;
  
  @media (max-width: 768px) {
    display: none;
  }
  
  .nav-link {
    text-decoration: none;
    color: #4b5563;
    font-weight: 500;
    padding: 0.5rem 0;
    border-bottom: 2px solid transparent;
    transition: all 0.3s ease;
    
    &:hover {
      color: #1e3a8a;
      border-bottom-color: #3b82f6;
    }
    
    &.router-link-active {
      color: #1e3a8a;
      border-bottom-color: #1e3a8a;
    }
  }
}

.header-user {
  .user-info {
    display: flex;
    align-items: center;
    gap: 0.75rem;
    
    .user-avatar {
      width: 2rem;
      height: 2rem;
      border-radius: 50%;
      overflow: hidden;
      background: #e5e7eb;
      display: flex;
      align-items: center;
      justify-content: center;
      
      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
      }
      
      .avatar-placeholder {
        color: #6b7280;
        font-weight: 600;
        font-size: 0.875rem;
      }
    }
    
    .user-dropdown {
      position: relative;
      
      .user-name {
        display: flex;
        align-items: center;
        gap: 0.5rem;
        background: none;
        border: none;
        color: #374151;
        font-weight: 500;
        cursor: pointer;
        padding: 0.5rem;
        border-radius: 6px;
        transition: all 0.3s ease;
        
        &:hover {
          background: #f3f4f6;
        }
        
        .dropdown-arrow {
          font-size: 0.75rem;
          transition: transform 0.3s ease;
        }
      }
      
      .dropdown-menu {
        position: absolute;
        top: 100%;
        right: 0;
        background: white;
        border: 1px solid #e5e7eb;
        border-radius: 8px;
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
        min-width: 160px;
        padding: 0.5rem 0;
        margin-top: 0.25rem;
        
        .dropdown-item {
          display: flex;
          align-items: center;
          gap: 0.5rem;
          padding: 0.75rem 1rem;
          color: #374151;
          text-decoration: none;
          transition: all 0.3s ease;
          border: none;
          background: none;
          width: 100%;
          text-align: left;
          cursor: pointer;
          
          &:hover {
            background: #f3f4f6;
            color: #1e3a8a;
          }
          
          .item-icon {
            font-size: 0.875rem;
          }
          
          &.logout-btn {
            color: #dc2626;
            
            &:hover {
              background: #fef2f2;
              color: #dc2626;
            }
          }
        }
        
        .dropdown-divider {
          height: 1px;
          background: #e5e7eb;
          margin: 0.5rem 0;
        }
      }
    }
  }
  
  .auth-buttons {
    display: flex;
    gap: 0.75rem;
    
    .auth-btn {
      padding: 0.5rem 1rem;
      border-radius: 6px;
      text-decoration: none;
      font-weight: 500;
      transition: all 0.3s ease;
      
      &.login-btn {
        color: #1e3a8a;
        border: 1px solid #e5e7eb;
        
        &:hover {
          background: #f3f4f6;
          border-color: #1e3a8a;
        }
      }
      
      &.register-btn {
        background: #1e3a8a;
        color: white;
        
        &:hover {
          background: #1d4ed8;
        }
      }
    }
  }
}

// 响应式设计
@media (max-width: 768px) {
  .header-container {
    padding: 0 1rem;
  }
  
  .header-brand .brand-text {
    display: none;
  }
  
  .auth-buttons {
    .auth-btn {
      padding: 0.4rem 0.8rem;
      font-size: 0.875rem;
    }
  }
}
</style>