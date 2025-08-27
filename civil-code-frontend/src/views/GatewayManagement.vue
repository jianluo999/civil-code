<template>
  <div class="gateway-management-page">
    <div class="page-header">
      <h1 class="page-title">网关服务管理</h1>
      <p class="page-description">API网关状态监控与路由管理</p>
    </div>

    <div class="page-content">
      <el-tabs v-model="activeTab" class="gateway-tabs">
        <el-tab-pane label="网关状态" name="status">
          <div class="tab-content">
            <el-row :gutter="20">
              <el-col :span="8">
                <el-card class="status-card">
                  <div class="status-content">
                    <div class="status-icon">
                      <el-icon><Connection /></el-icon>
                    </div>
                    <div class="status-info">
                      <div class="status-value">{{ gatewayStatus.status }}</div>
                      <div class="status-label">网关状态</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="8">
                <el-card class="status-card">
                  <div class="status-content">
                    <div class="status-icon">
                      <el-icon><Timer /></el-icon>
                    </div>
                    <div class="status-info">
                      <div class="status-value">{{ gatewayStatus.uptime }}</div>
                      <div class="status-label">运行时长</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="8">
                <el-card class="status-card">
                  <div class="status-content">
                    <div class="status-icon">
                      <el-icon><DataAnalysis /></el-icon>
                    </div>
                    <div class="status-info">
                      <div class="status-value">{{ gatewayStatus.version }}</div>
                      <div class="status-label">网关版本</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>

            <el-card class="detail-card">
              <template #header>
                <div class="card-header">
                  <span>网关详细信息</span>
                </div>
              </template>
              <div class="detail-content">
                <el-descriptions :column="2" border>
                  <el-descriptions-item label="网关名称">{{ gatewayStatus.gateway }}</el-descriptions-item>
                  <el-descriptions-item label="描述">{{ gatewayStatus.description }}</el-descriptions-item>
                  <el-descriptions-item label="检查时间">{{ gatewayStatus.timestamp }}</el-descriptions-item>
                </el-descriptions>
              </div>
            </el-card>
          </div>
        </el-tab-pane>

        <el-tab-pane label="路由配置" name="routes">
          <div class="tab-content">
            <div class="toolbar">
              <el-button type="primary" @click="refreshRoutes">刷新路由</el-button>
            </div>

            <el-table :data="routesList" style="width: 100%" v-loading="routesLoading">
              <el-table-column prop="id" label="路由ID" width="180" />
              <el-table-column prop="uri" label="目标URI" width="200" />
              <el-table-column label="谓词">
                <template #default="scope">
                  <el-tag v-for="(predicate, index) in scope.row.predicates" :key="index" style="margin-right: 5px">
                    {{ predicate }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="过滤器">
                <template #default="scope">
                  <el-tag v-for="(filter, index) in scope.row.filters" :key="index" style="margin-right: 5px">
                    {{ filter }}
                  </el-tag>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

        <el-tab-pane label="统计信息" name="statistics">
          <div class="tab-content">
            <el-card class="stats-card">
              <template #header>
                <div class="card-header">
                  <span>网关统计信息</span>
                </div>
              </template>
              <div class="stats-content">
                <el-descriptions :column="1" border>
                  <el-descriptions-item label="统计时间">{{ statsInfo.timestamp }}</el-descriptions-item>
                  <el-descriptions-item label="运行信息">{{ statsInfo.message }}</el-descriptions-item>
                </el-descriptions>
              </div>
            </el-card>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { Connection, Timer, DataAnalysis } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
// 修复导入路径
import api from '../api'

// 页面状态
const activeTab = ref('status')
const routesLoading = ref(false)

// 网关状态数据
const gatewayStatus = ref({
  status: 'UP',
  timestamp: new Date().toLocaleString(),
  gateway: '民法典生活游戏API网关',
  version: '1.0.0',
  description: '如法院大门般守护着每一个请求的正义通道',
  uptime: '1天 2小时 30分钟 15秒'
})

// 路由列表数据
const routesList = ref([
  {
    id: 'user-service',
    uri: 'lb://civil-code-user-service',
    predicates: ['Path=/api/user/**'],
    filters: ['StripPrefix=2', 'CircuitBreaker', 'RequestRateLimiter']
  },
  {
    id: 'scenario-service',
    uri: 'lb://civil-code-scenario-service',
    predicates: ['Path=/api/scenarios/**'],
    filters: ['StripPrefix=2', 'CircuitBreaker', 'RequestRateLimiter']
  },
  {
    id: 'case-service',
    uri: 'lb://civil-code-case-service',
    predicates: ['Path=/api/case/**'],
    filters: ['StripPrefix=2', 'CircuitBreaker', 'RequestRateLimiter']
  },
  {
    id: 'learning-service',
    uri: 'lb://civil-code-learning-service',
    predicates: ['Path=/api/learning/**'],
    filters: ['StripPrefix=2', 'CircuitBreaker', 'RequestRateLimiter']
  },
  {
    id: 'legal-service',
    uri: 'lb://civil-code-legal-service',
    predicates: ['Path=/api/legal/**'],
    filters: ['StripPrefix=2', 'CircuitBreaker', 'RequestRateLimiter']
  }
])

// 统计信息数据
const statsInfo = ref({
  timestamp: new Date().toLocaleString(),
  message: '网关如正义天平般平衡着每一个请求'
})

// 刷新路由列表
const refreshRoutes = async () => {
  try {
    routesLoading.value = true
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 1000))
    ElMessage.success('路由列表刷新成功')
  } catch (error) {
    ElMessage.error('刷新路由列表失败')
  } finally {
    routesLoading.value = false
  }
}

// 获取网关状态
const fetchGatewayStatus = async () => {
  try {
    // 模拟API调用
    const response = await api.get('/gateway/health')
    gatewayStatus.value = {
      ...gatewayStatus.value,
      ...response.data
    }
  } catch (error) {
    console.error('获取网关状态失败:', error)
  }
}

// 获取路由信息
const fetchRoutes = async () => {
  try {
    routesLoading.value = true
    // 模拟API调用
    const response = await api.get('/gateway/routes')
    routesList.value = response.data.routes || []
  } catch (error) {
    console.error('获取路由信息失败:', error)
  } finally {
    routesLoading.value = false
  }
}

onMounted(() => {
  fetchGatewayStatus()
  fetchRoutes()
})
</script>

<style scoped lang="scss">
.gateway-management-page {
  .page-header {
    margin-bottom: 20px;
    
    .page-title {
      font-size: 24px;
      font-weight: 600;
      color: #1e3a8a;
      margin-bottom: 8px;
    }
    
    .page-description {
      color: #64748b;
      font-size: 14px;
    }
  }
  
  .status-card {
    .status-content {
      display: flex;
      align-items: center;
      padding: 20px;
      
      .status-icon {
        font-size: 32px;
        color: #1e3a8a;
        margin-right: 15px;
      }
      
      .status-info {
        .status-value {
          font-size: 20px;
          font-weight: 600;
          color: #1e3a8a;
        }
        
        .status-label {
          font-size: 14px;
          color: #64748b;
          margin-top: 4px;
        }
      }
    }
  }
  
  .detail-card, .stats-card {
    margin-top: 20px;
    
    .card-header {
      font-weight: 600;
      color: #1e3a8a;
    }
  }
  
  .toolbar {
    margin-bottom: 20px;
  }
}
</style>