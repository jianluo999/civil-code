<template>
  <div class="service-dashboard">
    <div class="dashboard-header">
      <h1 class="dashboard-title">民法典生活游戏 - 微服务管理中心</h1>
      <p class="dashboard-description">六大核心微服务，构建完整的法律学习生态系统</p>
    </div>

    <div class="services-grid">
      <div class="service-card gateway-service" @click="navigateToService('gateway-management')">
        <div class="service-icon">
          <el-icon><Connection /></el-icon>
        </div>
        <div class="service-content">
          <h3 class="service-title">网关服务</h3>
          <p class="service-description">API网关管理，如法院大门般守护着每一个请求的正义通道</p>
          <div class="service-stats">
            <div class="stat-item">
              <span class="stat-label">路由数量:</span>
              <span class="stat-value">{{ gatewayStats.routes }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">请求量:</span>
              <span class="stat-value">{{ gatewayStats.requests }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">状态:</span>
              <el-tag type="success" size="small">运行中</el-tag>
            </div>
          </div>
        </div>
        <div class="service-arrow">
          <el-icon><ArrowRight /></el-icon>
        </div>
      </div>

      <div class="service-card user-service" @click="navigateToService('user-management')">
        <div class="service-icon">
          <el-icon><User /></el-icon>
        </div>
        <div class="service-content">
          <h3 class="service-title">用户服务</h3>
          <p class="service-description">用户管理与权限控制，如民法典中的权利主体管理</p>
          <div class="service-stats">
            <div class="stat-item">
              <span class="stat-label">用户总数:</span>
              <span class="stat-value">{{ userStats.totalUsers }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">活跃用户:</span>
              <span class="stat-value">{{ userStats.activeUsers }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">状态:</span>
              <el-tag type="success" size="small">运行中</el-tag>
            </div>
          </div>
        </div>
        <div class="service-arrow">
          <el-icon><ArrowRight /></el-icon>
        </div>
      </div>

      <div class="service-card scenario-service" @click="navigateToService('scenario-experience')">
        <div class="service-icon">
          <el-icon><OfficeBuilding /></el-icon>
        </div>
        <div class="service-content">
          <h3 class="service-title">场景服务</h3>
          <p class="service-description">虚拟城市场景体验，如身临其境的法律世界</p>
          <div class="service-stats">
            <div class="stat-item">
              <span class="stat-label">场景数量:</span>
              <span class="stat-value">{{ scenarioStats.totalScenarios }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">体验次数:</span>
              <span class="stat-value">{{ scenarioStats.experiences }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">状态:</span>
              <el-tag type="success" size="small">运行中</el-tag>
            </div>
          </div>
        </div>
        <div class="service-arrow">
          <el-icon><ArrowRight /></el-icon>
        </div>
      </div>

      <div class="service-card case-service" @click="navigateToService('case-library')">
        <div class="service-icon">
          <el-icon><Files /></el-icon>
        </div>
        <div class="service-content">
          <h3 class="service-title">案例服务</h3>
          <p class="service-description">智能案例分析与判决书管理，如法官的智慧宝库</p>
          <div class="service-stats">
            <div class="stat-item">
              <span class="stat-label">案例总数:</span>
              <span class="stat-value">{{ caseStats.totalCases }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">判决书:</span>
              <span class="stat-value">{{ caseStats.judgments }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">状态:</span>
              <el-tag type="success" size="small">运行中</el-tag>
            </div>
          </div>
        </div>
        <div class="service-arrow">
          <el-icon><ArrowRight /></el-icon>
        </div>
      </div>

      <div class="service-card learning-service" @click="navigateToService('learning-tracker')">
        <div class="service-icon">
          <el-icon><Reading /></el-icon>
        </div>
        <div class="service-content">
          <h3 class="service-title">学习服务</h3>
          <p class="service-description">学习进度跟踪与统计分析，如学者的成长足迹</p>
          <div class="service-stats">
            <div class="stat-item">
              <span class="stat-label">学习记录:</span>
              <span class="stat-value">{{ learningStats.records }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">完成率:</span>
              <span class="stat-value">{{ learningStats.completionRate }}%</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">状态:</span>
              <el-tag type="success" size="small">运行中</el-tag>
            </div>
          </div>
        </div>
        <div class="service-arrow">
          <el-icon><ArrowRight /></el-icon>
        </div>
      </div>

      <div class="service-card legal-service" @click="navigateToService('legal-service')">
        <div class="service-icon">
          <el-icon><Scale /></el-icon>
        </div>
        <div class="service-content">
          <h3 class="service-title">法律服务</h3>
          <p class="service-description">诉讼模拟与文书生成，如律师的智能助手</p>
          <div class="service-stats">
            <div class="stat-item">
              <span class="stat-label">模拟案件:</span>
              <span class="stat-value">{{ legalStats.simulations }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">生成文书:</span>
              <span class="stat-value">{{ legalStats.documents }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">状态:</span>
              <el-tag type="success" size="small">运行中</el-tag>
            </div>
          </div>
        </div>
        <div class="service-arrow">
          <el-icon><ArrowRight /></el-icon>
        </div>
      </div>
    </div>

    <div class="system-overview">
      <el-row :gutter="20">
        <el-col :span="8">
          <el-card class="overview-card">
            <div class="overview-content">
              <div class="overview-icon">
                <el-icon><DataAnalysis /></el-icon>
              </div>
              <div class="overview-info">
                <h3>系统总览</h3>
                <div class="overview-stats">
                  <div class="overview-stat">
                    <span class="label">微服务数量:</span>
                    <span class="value">6个</span>
                  </div>
                  <div class="overview-stat">
                    <span class="label">运行状态:</span>
                    <el-tag type="success" size="small">全部正常</el-tag>
                  </div>
                  <div class="overview-stat">
                    <span class="label">系统负载:</span>
                    <span class="value">正常</span>
                  </div>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card class="overview-card">
            <div class="overview-content">
              <div class="overview-icon">
                <el-icon><TrendCharts /></el-icon>
              </div>
              <div class="overview-info">
                <h3>使用统计</h3>
                <div class="overview-stats">
                  <div class="overview-stat">
                    <span class="label">日活跃用户:</span>
                    <span class="value">{{ systemStats.dailyActiveUsers }}</span>
                  </div>
                  <div class="overview-stat">
                    <span class="label">今日请求量:</span>
                    <span class="value">{{ systemStats.dailyRequests }}</span>
                  </div>
                  <div class="overview-stat">
                    <span class="label">响应时间:</span>
                    <span class="value">{{ systemStats.avgResponseTime }}ms</span>
                  </div>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card class="overview-card">
            <div class="overview-content">
              <div class="overview-icon">
                <el-icon><Monitor /></el-icon>
              </div>
              <div class="overview-info">
                <h3>系统监控</h3>
                <div class="overview-stats">
                  <div class="overview-stat">
                    <span class="label">CPU使用率:</span>
                    <span class="value">{{ systemStats.cpuUsage }}%</span>
                  </div>
                  <div class="overview-stat">
                    <span class="label">内存使用率:</span>
                    <span class="value">{{ systemStats.memoryUsage }}%</span>
                  </div>
                  <div class="overview-stat">
                    <span class="label">磁盘使用率:</span>
                    <span class="value">{{ systemStats.diskUsage }}%</span>
                  </div>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <div class="quick-actions">
      <h3 class="actions-title">快速操作</h3>
      <div class="actions-grid">
        <el-button type="primary" size="large" @click="refreshAllServices">
          <el-icon><Refresh /></el-icon>
          刷新所有服务
        </el-button>
        <el-button type="success" size="large" @click="viewSystemLogs">
          <el-icon><Document /></el-icon>
          查看系统日志
        </el-button>
        <el-button type="warning" size="large" @click="exportSystemReport">
          <el-icon><Download /></el-icon>
          导出系统报告
        </el-button>
        <el-button type="info" size="large" @click="systemSettings">
          <el-icon><Setting /></el-icon>
          系统设置
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { 
  Connection, 
  User, 
  OfficeBuilding, 
  Files, 
  Reading, 
  Scale,
  ArrowRight,
  DataAnalysis,
  TrendCharts,
  Monitor,
  Refresh,
  Document,
  Download,
  Setting
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()

// 各服务统计数据
const gatewayStats = ref({
  routes: 15,
  requests: '12.5K'
})

const userStats = ref({
  totalUsers: 1234,
  activeUsers: 567
})

const scenarioStats = ref({
  totalScenarios: 45,
  experiences: '8.9K'
})

const caseStats = ref({
  totalCases: 234,
  judgments: 567
})

const learningStats = ref({
  records: '15.6K',
  completionRate: 78
})

const legalStats = ref({
  simulations: 156,
  documents: 423
})

// 系统统计数据
const systemStats = ref({
  dailyActiveUsers: 892,
  dailyRequests: '45.2K',
  avgResponseTime: 125,
  cpuUsage: 45,
  memoryUsage: 62,
  diskUsage: 38
})

// 导航到指定服务
const navigateToService = (serviceName: string) => {
  router.push({ name: serviceName })
}

// 快速操作函数
const refreshAllServices = () => {
  ElMessage.success('正在刷新所有服务状态...')
}

const viewSystemLogs = () => {
  ElMessage.info('系统日志查看功能开发中...')
}

const exportSystemReport = () => {
  ElMessage.success('正在导出系统报告...')
}

const systemSettings = () => {
  ElMessage.info('系统设置功能开发中...')
}

// 页面加载时获取数据
onMounted(() => {
  // 这里可以添加获取实时数据的逻辑
})
</script>

<style scoped lang="scss">
.service-dashboard {
  padding: 30px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  min-height: 100vh;
}

.dashboard-header {
  text-align: center;
  margin-bottom: 40px;
  
  .dashboard-title {
    font-size: 36px;
    font-weight: 700;
    color: white;
    margin-bottom: 15px;
    text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
  }
  
  .dashboard-description {
    font-size: 18px;
    color: rgba(255, 255, 255, 0.9);
    margin: 0;
  }
}

.services-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 25px;
  margin-bottom: 40px;
}

.service-card {
  background: white;
  border-radius: 16px;
  padding: 25px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 20px;
  position: relative;
  overflow: hidden;
  
  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 12px 40px rgba(0, 0, 0, 0.15);
  }
  
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 4px;
    background: linear-gradient(90deg, #667eea, #764ba2);
  }
  
  .service-icon {
    width: 60px;
    height: 60px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 28px;
    color: white;
    flex-shrink: 0;
  }
  
  .service-content {
    flex: 1;
    
    .service-title {
      font-size: 20px;
      font-weight: 600;
      color: #1e3a8a;
      margin: 0 0 8px 0;
    }
    
    .service-description {
      font-size: 14px;
      color: #64748b;
      margin: 0 0 15px 0;
      line-height: 1.5;
    }
    
    .service-stats {
      display: flex;
      gap: 15px;
      flex-wrap: wrap;
      
      .stat-item {
        display: flex;
        align-items: center;
        gap: 5px;
        font-size: 12px;
        
        .stat-label {
          color: #64748b;
        }
        
        .stat-value {
          font-weight: 600;
          color: #1e3a8a;
        }
      }
    }
  }
  
  .service-arrow {
    font-size: 20px;
    color: #94a3b8;
    transition: all 0.3s ease;
  }
  
  &:hover .service-arrow {
    color: #1e3a8a;
    transform: translateX(5px);
  }
}

// 各服务特色颜色
.gateway-service .service-icon {
  background: linear-gradient(135deg, #667eea, #764ba2);
}

.user-service .service-icon {
  background: linear-gradient(135deg, #f093fb, #f5576c);
}

.scenario-service .service-icon {
  background: linear-gradient(135deg, #4facfe, #00f2fe);
}

.case-service .service-icon {
  background: linear-gradient(135deg, #43e97b, #38f9d7);
}

.learning-service .service-icon {
  background: linear-gradient(135deg, #fa709a, #fee140);
}

.legal-service .service-icon {
  background: linear-gradient(135deg, #a8edea, #fed6e3);
}

.system-overview {
  margin-bottom: 40px;
}

.overview-card {
  height: 100%;
  
  :deep(.el-card__body) {
    padding: 25px;
  }
}

.overview-content {
  display: flex;
  align-items: center;
  gap: 20px;
  
  .overview-icon {
    width: 50px;
    height: 50px;
    border-radius: 50%;
    background: linear-gradient(135deg, #667eea, #764ba2);
    display: flex;
    align-items: center;
    justify-content: center;
    color: white;
    font-size: 24px;
    flex-shrink: 0;
  }
  
  .overview-info {
    flex: 1;
    
    h3 {
      font-size: 18px;
      font-weight: 600;
      color: #1e3a8a;
      margin: 0 0 15px 0;
    }
    
    .overview-stats {
      display: flex;
      flex-direction: column;
      gap: 8px;
      
      .overview-stat {
        display: flex;
        justify-content: space-between;
        align-items: center;
        font-size: 14px;
        
        .label {
          color: #64748b;
        }
        
        .value {
          font-weight: 600;
          color: #1e3a8a;
        }
      }
    }
  }
}

.quick-actions {
  background: white;
  border-radius: 16px;
  padding: 30px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  
  .actions-title {
    font-size: 20px;
    font-weight: 600;
    color: #1e3a8a;
    margin: 0 0 20px 0;
    text-align: center;
  }
  
  .actions-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
    gap: 15px;
    
    .el-button {
      height: 50px;
      font-size: 16px;
      font-weight: 500;
    }
  }
}

// 响应式设计
@media (max-width: 768px) {
  .service-dashboard {
    padding: 20px;
  }
  
  .services-grid {
    grid-template-columns: 1fr;
  }
  
  .service-card {
    flex-direction: column;
    text-align: center;
    
    .service-content {
      .service-stats {
        justify-content: center;
      }
    }
  }
  
  .actions-grid {
    grid-template-columns: 1fr;
  }
}
</style>