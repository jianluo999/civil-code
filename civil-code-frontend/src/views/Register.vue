<template>
  <div class="register-page">
    <div class="register-container">
      <div class="register-card">
        <div class="register-header">
          <div class="logo">
            <span class="logo-icon">⚖️</span>
            <span class="logo-text">民法典生活游戏</span>
          </div>
          <h2 class="register-title">加入法律学习之旅</h2>
          <p class="register-subtitle">开启您的法律智慧人生</p>
        </div>
        
        <div class="register-form">
          <form @submit.prevent="handleRegister">
            <div class="form-group">
              <label for="username" class="form-label">用户名</label>
              <input
                id="username"
                v-model="registerForm.username"
                type="text"
                class="form-input"
                placeholder="请输入用户名"
                required
              />
            </div>
            
            <div class="form-group">
              <label for="email" class="form-label">邮箱</label>
              <input
                id="email"
                v-model="registerForm.email"
                type="email"
                class="form-input"
                placeholder="请输入邮箱地址"
                required
              />
            </div>
            
            <div class="form-group">
              <label for="password" class="form-label">密码</label>
              <input
                id="password"
                v-model="registerForm.password"
                type="password"
                class="form-input"
                placeholder="请输入密码"
                required
              />
            </div>
            
            <div class="form-group">
              <label for="confirmPassword" class="form-label">确认密码</label>
              <input
                id="confirmPassword"
                v-model="registerForm.confirmPassword"
                type="password"
                class="form-input"
                placeholder="请再次输入密码"
                required
              />
            </div>
            
            <div class="form-options">
              <label class="checkbox-label">
                <input
                  v-model="registerForm.agreementAccepted"
                  type="checkbox"
                  class="checkbox-input"
                  required
                />
                <span class="checkbox-text">
                  我已阅读并同意
                  <a href="#" class="agreement-link">用户协议</a>
                  和
                  <a href="#" class="agreement-link">隐私政策</a>
                </span>
              </label>
            </div>
            
            <button
              type="submit"
              class="register-btn"
              :disabled="loading || !isFormValid"
            >
              <span v-if="loading" class="loading-spinner"></span>
              {{ loading ? '注册中...' : '注册' }}
            </button>
          </form>
          
          <div class="register-footer">
            <p class="login-text">
              已有账号？
              <router-link to="/login" class="login-link">立即登录</router-link>
            </p>
          </div>
        </div>
      </div>
      
      <div class="register-visual">
        <div class="visual-content">
          <h3 class="visual-title">开启法律学习新体验</h3>
          <div class="visual-steps">
            <div class="step">
              <div class="step-icon">1️⃣</div>
              <div class="step-text">注册账号</div>
            </div>
            <div class="step">
              <div class="step-icon">2️⃣</div>
              <div class="step-text">进入虚拟城市</div>
            </div>
            <div class="step">
              <div class="step-icon">3️⃣</div>
              <div class="step-text">体验法律场景</div>
            </div>
            <div class="step">
              <div class="step-icon">4️⃣</div>
              <div class="step-text">提升法律素养</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)

const registerForm = reactive({
  username: '',
  email: '',
  password: '',
  confirmPassword: '',
  agreementAccepted: false
})

const isFormValid = computed(() => {
  return registerForm.username &&
         registerForm.email &&
         registerForm.password &&
         registerForm.confirmPassword &&
         registerForm.password === registerForm.confirmPassword &&
         registerForm.agreementAccepted
})

const handleRegister = async () => {
  if (!isFormValid.value) {
    ElMessage.warning('请填写完整的注册信息')
    return
  }
  
  if (registerForm.password !== registerForm.confirmPassword) {
    ElMessage.error('两次输入的密码不一致')
    return
  }
  
  loading.value = true
  
  try {
    await userStore.register({
      username: registerForm.username,
      email: registerForm.email,
      password: registerForm.password,
      confirmPassword: registerForm.confirmPassword,
      captcha: '', // 暂时不需要验证码
      agreementAccepted: registerForm.agreementAccepted
    })
    
    ElMessage.success('注册成功！请登录')
    router.push('/login')
    
  } catch (error: any) {
    console.error('注册失败:', error)
    ElMessage.error(error.message || '注册失败，请重试')
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.register-page {
  min-height: 100vh;
  background: linear-gradient(135deg, 
    rgba(30, 58, 138, 0.95) 0%, 
    rgba(59, 130, 246, 0.9) 50%, 
    rgba(139, 92, 246, 0.85) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 2rem;
}

.register-container {
  display: grid;
  grid-template-columns: 1fr 1fr;
  max-width: 1000px;
  width: 100%;
  background: white;
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.2);
  overflow: hidden;
  
  @media (max-width: 768px) {
    grid-template-columns: 1fr;
    max-width: 400px;
  }
}

.register-card {
  padding: 3rem;
  
  @media (max-width: 768px) {
    padding: 2rem;
  }
}

.register-header {
  text-align: center;
  margin-bottom: 2rem;
  
  .logo {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 0.5rem;
    margin-bottom: 1rem;
    
    .logo-icon {
      font-size: 2rem;
    }
    
    .logo-text {
      font-size: 1.2rem;
      font-weight: 600;
      color: #1e3a8a;
    }
  }
  
  .register-title {
    font-size: 1.8rem;
    font-weight: 700;
    color: #1e3a8a;
    margin-bottom: 0.5rem;
  }
  
  .register-subtitle {
    color: #6b7280;
    font-size: 1rem;
  }
}

.register-form {
  .form-group {
    margin-bottom: 1.5rem;
    
    .form-label {
      display: block;
      margin-bottom: 0.5rem;
      font-weight: 500;
      color: #374151;
    }
    
    .form-input {
      width: 100%;
      padding: 0.75rem 1rem;
      border: 2px solid #e5e7eb;
      border-radius: 8px;
      font-size: 1rem;
      transition: all 0.3s ease;
      
      &:focus {
        outline: none;
        border-color: #3b82f6;
        box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
      }
      
      &::placeholder {
        color: #9ca3af;
      }
    }
  }
  
  .form-options {
    margin-bottom: 2rem;
    
    .checkbox-label {
      display: flex;
      align-items: flex-start;
      gap: 0.5rem;
      cursor: pointer;
      
      .checkbox-input {
        width: 1rem;
        height: 1rem;
        margin-top: 0.1rem;
      }
      
      .checkbox-text {
        color: #6b7280;
        font-size: 0.9rem;
        line-height: 1.4;
        
        .agreement-link {
          color: #3b82f6;
          text-decoration: none;
          
          &:hover {
            text-decoration: underline;
          }
        }
      }
    }
  }
  
  .register-btn {
    width: 100%;
    padding: 0.875rem;
    background: linear-gradient(135deg, #10b981, #059669);
    color: white;
    border: none;
    border-radius: 8px;
    font-size: 1rem;
    font-weight: 600;
    cursor: pointer;
    transition: all 0.3s ease;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 0.5rem;
    
    &:hover:not(:disabled) {
      background: linear-gradient(135deg, #059669, #047857);
      transform: translateY(-1px);
      box-shadow: 0 4px 12px rgba(16, 185, 129, 0.4);
    }
    
    &:disabled {
      opacity: 0.6;
      cursor: not-allowed;
      transform: none;
    }
    
    .loading-spinner {
      width: 1rem;
      height: 1rem;
      border: 2px solid transparent;
      border-top: 2px solid currentColor;
      border-radius: 50%;
      animation: spin 1s linear infinite;
    }
  }
}

.register-footer {
  text-align: center;
  margin-top: 2rem;
  
  .login-text {
    color: #6b7280;
    font-size: 0.9rem;
    
    .login-link {
      color: #3b82f6;
      text-decoration: none;
      font-weight: 500;
      
      &:hover {
        text-decoration: underline;
      }
    }
  }
}

.register-visual {
  background: linear-gradient(135deg, #1e3a8a, #3b82f6);
  color: white;
  padding: 3rem;
  display: flex;
  align-items: center;
  justify-content: center;
  
  @media (max-width: 768px) {
    display: none;
  }
  
  .visual-content {
    text-align: center;
    
    .visual-title {
      font-size: 1.5rem;
      font-weight: 600;
      margin-bottom: 2rem;
    }
    
    .visual-steps {
      display: flex;
      flex-direction: column;
      gap: 1.5rem;
      
      .step {
        display: flex;
        align-items: center;
        gap: 1rem;
        
        .step-icon {
          font-size: 1.5rem;
        }
        
        .step-text {
          font-size: 1.1rem;
          opacity: 0.9;
        }
      }
    }
  }
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}
</style>