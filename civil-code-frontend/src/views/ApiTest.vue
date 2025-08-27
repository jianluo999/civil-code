<template>
  <div class="api-test-page">
    <div class="container">
      <div class="page-header">
        <h1 class="page-title">API 集成测试</h1>
        <p class="page-subtitle">测试前后端API连接状态</p>
      </div>
      
      <div class="test-sections">
        <!-- 用户API测试 -->
        <div class="test-section">
          <h2 class="section-title">用户服务 API 测试</h2>
          
          <div class="test-group">
            <h3>用户认证测试</h3>
            <div class="test-controls">
              <button @click="testLogin" class="test-btn" :disabled="loading">
                {{ loading ? '测试中...' : '测试登录' }}
              </button>
              <button @click="testGetCurrentUser" class="test-btn" :disabled="loading">
                {{ loading ? '测试中...' : '获取当前用户' }}
              </button>
            </div>
            
            <div v-if="userTestResult" class="test-result">
              <h4>测试结果:</h4>
              <pre>{{ JSON.stringify(userTestResult, null, 2) }}</pre>
            </div>
          </div>
        </div>
        
        <!-- 案例API测试 -->
        <div class="test-section">
          <h2 class="section-title">案例服务 API 测试</h2>
          
          <div class="test-group">
            <h3>案例数据测试</h3>
            <div class="test-controls">
              <button @click="testGetCases" class="test-btn" :disabled="loading">
                {{ loading ? '测试中...' : '获取案例列表' }}
              </button>
              <button @click="testGetCategories" class="test-btn" :disabled="loading">
                {{ loading ? '测试中...' : '获取案例分类' }}
              </button>
            </div>
            
            <div v-if="caseTestResult" class="test-result">
              <h4>测试结果:</h4>
              <pre>{{ JSON.stringify(caseTestResult, null, 2) }}</pre>
            </div>
          </div>
        </div>
        
        <!-- 场景API测试 -->
        <div class="test-section">
          <h2 class="section-title">场景服务 API 测试</h2>
          
          <div class="test-group">
            <h3>场景数据测试</h3>
            <div class="test-controls">
              <button @click="testGetScenarios" class="test-btn" :disabled="loading">
                {{ loading ? '测试中...' : '获取场景列表' }}
              </button>
              <button @click="testGetScenarioCategories" class="test-btn" :disabled="loading">
                {{ loading ? '测试中...' : '获取场景分类' }}
              </button>
            </div>
            
            <div v-if="scenarioTestResult" class="test-result">
              <h4>测试结果:</h4>
              <pre>{{ JSON.stringify(scenarioTestResult, null, 2) }}</pre>
            </div>
          </div>
        </div>
        
        <!-- 网络连接测试 -->
        <div class="test-section">
          <h2 class="section-title">网络连接测试</h2>
          
          <div class="test-group">
            <h3>基础连接测试</h3>
            <div class="test-controls">
              <button @click="testNetworkConnection" class="test-btn" :disabled="loading">
                {{ loading ? '测试中...' : '测试网络连接' }}
              </button>
              <button @click="testGatewayHealth" class="test-btn" :disabled="loading">
                {{ loading ? '测试中...' : '测试网关健康状态' }}
              </button>
            </div>
            
            <div v-if="networkTestResult" class="test-result">
              <h4>测试结果:</h4>
              <pre>{{ JSON.stringify(networkTestResult, null, 2) }}</pre>
            </div>
          </div>
        </div>
        
        <!-- 测试日志 -->
        <div class="test-section">
          <h2 class="section-title">测试日志</h2>
          
          <div class="test-logs">
            <div v-for="(log, index) in testLogs" :key="index" class="log-entry" :class="log.type">
              <span class="log-time">{{ log.time }}</span>
              <span class="log-message">{{ log.message }}</span>
            </div>
          </div>
          
          <button @click="clearLogs" class="clear-btn">清空日志</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { UserApi } from '@/api/user'
import { CaseApi } from '@/api/case'
import { ScenarioApi } from '@/api/scenario'
import { request } from '@/api/index'

const loading = ref(false)
const userTestResult = ref(null)
const caseTestResult = ref(null)
const scenarioTestResult = ref(null)
const networkTestResult = ref(null)

const testLogs = ref<Array<{
  time: string
  message: string
  type: 'info' | 'success' | 'error'
}>>([])

const addLog = (message: string, type: 'info' | 'success' | 'error' = 'info') => {
  testLogs.value.unshift({
    time: new Date().toLocaleTimeString(),
    message,
    type
  })
}

const testLogin = async () => {
  loading.value = true
  addLog('开始测试用户登录API...', 'info')
  
  try {
    const result = await UserApi.login({
      username: 'test',
      password: 'test123'
    })
    
    userTestResult.value = result
    addLog('用户登录API测试成功', 'success')
  } catch (error: any) {
    userTestResult.value = { error: error.message }
    addLog(`用户登录API测试失败: ${error.message}`, 'error')
  } finally {
    loading.value = false
  }
}

const testGetCurrentUser = async () => {
  loading.value = true
  addLog('开始测试获取当前用户API...', 'info')
  
  try {
    const result = await UserApi.getCurrentUser()
    userTestResult.value = result
    addLog('获取当前用户API测试成功', 'success')
  } catch (error: any) {
    userTestResult.value = { error: error.message }
    addLog(`获取当前用户API测试失败: ${error.message}`, 'error')
  } finally {
    loading.value = false
  }
}

const testGetCases = async () => {
  loading.value = true
  addLog('开始测试获取案例列表API...', 'info')
  
  try {
    const result = await CaseApi.getCases({
      page: 0,
      size: 10
    })
    
    caseTestResult.value = result
    addLog('获取案例列表API测试成功', 'success')
  } catch (error: any) {
    caseTestResult.value = { error: error.message }
    addLog(`获取案例列表API测试失败: ${error.message}`, 'error')
  } finally {
    loading.value = false
  }
}

const testGetCategories = async () => {
  loading.value = true
  addLog('开始测试获取案例分类API...', 'info')
  
  try {
    const result = await CaseApi.getCategories()
    caseTestResult.value = result
    addLog('获取案例分类API测试成功', 'success')
  } catch (error: any) {
    caseTestResult.value = { error: error.message }
    addLog(`获取案例分类API测试失败: ${error.message}`, 'error')
  } finally {
    loading.value = false
  }
}

const testGetScenarios = async () => {
  loading.value = true
  addLog('开始测试获取场景列表API...', 'info')
  
  try {
    const result = await ScenarioApi.getScenarios({
      page: 0,
      size: 10
    })
    
    scenarioTestResult.value = result
    addLog('获取场景列表API测试成功', 'success')
  } catch (error: any) {
    scenarioTestResult.value = { error: error.message }
    addLog(`获取场景列表API测试失败: ${error.message}`, 'error')
  } finally {
    loading.value = false
  }
}

const testGetScenarioCategories = async () => {
  loading.value = true
  addLog('开始测试获取场景分类API...', 'info')
  
  try {
    const result = await ScenarioApi.getCategories()
    scenarioTestResult.value = result
    addLog('获取场景分类API测试成功', 'success')
  } catch (error: any) {
    scenarioTestResult.value = { error: error.message }
    addLog(`获取场景分类API测试失败: ${error.message}`, 'error')
  } finally {
    loading.value = false
  }
}

const testNetworkConnection = async () => {
  loading.value = true
  addLog('开始测试网络连接...', 'info')
  
  try {
    const result = await request.get('/health')
    networkTestResult.value = result
    addLog('网络连接测试成功', 'success')
  } catch (error: any) {
    networkTestResult.value = { error: error.message }
    addLog(`网络连接测试失败: ${error.message}`, 'error')
  } finally {
    loading.value = false
  }
}

const testGatewayHealth = async () => {
  loading.value = true
  addLog('开始测试网关健康状态...', 'info')
  
  try {
    const result = await request.get('/actuator/health')
    networkTestResult.value = result
    addLog('网关健康状态测试成功', 'success')
  } catch (error: any) {
    networkTestResult.value = { error: error.message }
    addLog(`网关健康状态测试失败: ${error.message}`, 'error')
  } finally {
    loading.value = false
  }
}

const clearLogs = () => {
  testLogs.value = []
  addLog('日志已清空', 'info')
}
</script>

<style lang="scss" scoped>
.api-test-page {
  min-height: 100vh;
  background: #f8fafc;
  padding: 2rem 0;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 1rem;
}

.page-header {
  text-align: center;
  margin-bottom: 3rem;
  
  .page-title {
    font-size: 2.5rem;
    font-weight: 700;
    color: #1e3a8a;
    margin-bottom: 0.5rem;
  }
  
  .page-subtitle {
    font-size: 1.2rem;
    color: #6b7280;
  }
}

.test-sections {
  display: grid;
  gap: 2rem;
}

.test-section {
  background: white;
  border-radius: 12px;
  padding: 2rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  
  .section-title {
    font-size: 1.5rem;
    font-weight: 600;
    color: #1e3a8a;
    margin-bottom: 1.5rem;
    border-bottom: 2px solid #e5e7eb;
    padding-bottom: 0.5rem;
  }
}

.test-group {
  margin-bottom: 2rem;
  
  h3 {
    font-size: 1.2rem;
    font-weight: 500;
    color: #374151;
    margin-bottom: 1rem;
  }
}

.test-controls {
  display: flex;
  gap: 1rem;
  margin-bottom: 1.5rem;
  flex-wrap: wrap;
}

.test-btn {
  padding: 0.75rem 1.5rem;
  background: linear-gradient(135deg, #3b82f6, #1e40af);
  color: white;
  border: none;
  border-radius: 8px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  
  &:hover:not(:disabled) {
    background: linear-gradient(135deg, #2563eb, #1d4ed8);
    transform: translateY(-1px);
    box-shadow: 0 4px 12px rgba(59, 130, 246, 0.4);
  }
  
  &:disabled {
    opacity: 0.6;
    cursor: not-allowed;
    transform: none;
  }
}

.clear-btn {
  padding: 0.5rem 1rem;
  background: #dc2626;
  color: white;
  border: none;
  border-radius: 6px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  
  &:hover {
    background: #b91c1c;
  }
}

.test-result {
  background: #f8fafc;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 1rem;
  
  h4 {
    font-size: 1rem;
    font-weight: 500;
    color: #374151;
    margin-bottom: 0.5rem;
  }
  
  pre {
    background: #1f2937;
    color: #f9fafb;
    padding: 1rem;
    border-radius: 6px;
    overflow-x: auto;
    font-size: 0.875rem;
    line-height: 1.5;
  }
}

.test-logs {
  background: #1f2937;
  border-radius: 8px;
  padding: 1rem;
  max-height: 400px;
  overflow-y: auto;
  margin-bottom: 1rem;
  
  .log-entry {
    display: flex;
    gap: 1rem;
    padding: 0.5rem 0;
    border-bottom: 1px solid #374151;
    font-family: 'Courier New', monospace;
    font-size: 0.875rem;
    
    &:last-child {
      border-bottom: none;
    }
    
    &.info {
      color: #93c5fd;
    }
    
    &.success {
      color: #86efac;
    }
    
    &.error {
      color: #fca5a5;
    }
    
    .log-time {
      color: #9ca3af;
      min-width: 80px;
    }
    
    .log-message {
      flex: 1;
    }
  }
}

// 响应式设计
@media (max-width: 768px) {
  .page-header .page-title {
    font-size: 2rem;
  }
  
  .test-section {
    padding: 1.5rem;
  }
  
  .test-controls {
    flex-direction: column;
  }
  
  .test-btn {
    width: 100%;
  }
}
</style>