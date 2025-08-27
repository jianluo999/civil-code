<template>
  <div class="litigation-simulation">
    <div class="container">
      <!-- 页面头部 -->
      <div class="page-header">
        <h1 class="page-title">
          <span class="title-icon">⚖️</span>
          诉讼流程模拟
        </h1>
        <p class="page-description">
          体验完整的诉讼流程，从起诉到执行，学习程序正义的精髓
        </p>
      </div>

      <!-- 功能导航 -->
      <div class="function-nav">
        <button 
          v-for="tab in functionTabs" 
          :key="tab.id"
          :class="['nav-btn', { active: activeTab === tab.id }]"
          @click="activeTab = tab.id"
        >
          <span class="nav-icon">{{ tab.icon }}</span>
          {{ tab.name }}
        </button>
      </div>

      <!-- 创建新诉讼 -->
      <div v-if="activeTab === 'create'" class="create-litigation">
        <div class="form-card">
          <h2>创建新的诉讼模拟</h2>
          <form @submit.prevent="createLitigation" class="litigation-form">
            <div class="form-group">
              <label>案件标题</label>
              <input 
                v-model="newLitigation.title" 
                type="text" 
                placeholder="请输入案件标题"
                required
              />
            </div>
            
            <div class="form-group">
              <label>案件类型</label>
              <select v-model="newLitigation.caseType" required>
                <option value="">请选择案件类型</option>
                <option value="CONTRACT_DISPUTE">合同纠纷</option>
                <option value="TORT_LIABILITY">侵权责任</option>
                <option value="PROPERTY_RIGHTS">物权纠纷</option>
                <option value="MARRIAGE_FAMILY">婚姻家庭</option>
                <option value="INHERITANCE">继承纠纷</option>
                <option value="LABOR_DISPUTE">劳动争议</option>
              </select>
            </div>
            
            <div class="form-group">
              <label>模拟模式</label>
              <select v-model="newLitigation.simulationMode">
                <option value="LEARNING">学习模式</option>
                <option value="PRACTICE">实践模式</option>
                <option value="EXAMINATION">考试模式</option>
              </select>
            </div>
            
            <button type="submit" class="btn btn-primary" :disabled="isCreating">
              {{ isCreating ? '创建中...' : '开始诉讼模拟' }}
            </button>
          </form>
        </div>
      </div>

      <!-- 诉讼流程展示 -->
      <div v-if="activeTab === 'process'" class="litigation-process">
        <div v-if="currentLitigation" class="process-container">
          <div class="litigation-info">
            <h2>{{ currentLitigation.title }}</h2>
            <div class="info-tags">
              <span class="tag">{{ getCaseTypeText(currentLitigation.caseType) }}</span>
              <span class="tag">{{ getStageText(currentLitigation.currentStage) }}</span>
              <span class="tag">进度: {{ currentLitigation.completionPercentage }}%</span>
            </div>
          </div>

          <!-- 诉讼流程步骤 -->
          <div class="litigation-steps">
            <div 
              v-for="(step, index) in litigationSteps" 
              :key="step.stage"
              :class="['step', { 
                active: currentLitigation.currentStage === step.stage,
                completed: getStageOrder(currentLitigation.currentStage) > index
              }]"
            >
              <div class="step-number">{{ index + 1 }}</div>
              <div class="step-content">
                <h3 class="step-title">{{ step.title }}</h3>
                <p class="step-description">{{ step.description }}</p>
                <div class="step-actions" v-if="currentLitigation.currentStage === step.stage">
                  <button class="btn btn-primary" @click="advanceStage(step.stage)">
                    {{ step.actionText }}
                  </button>
                  <button class="btn btn-secondary" @click="getStageGuidance(step.stage)">
                    获取指导
                  </button>
                </div>
              </div>
            </div>
          </div>

          <!-- 当前阶段详情 -->
          <div class="current-stage-detail" v-if="stageGuidance">
            <h3>当前阶段指导</h3>
            <div class="guidance-content">
              <p>{{ stageGuidance.description }}</p>
              <div class="guidance-tips">
                <h4>操作提示：</h4>
                <ul>
                  <li v-for="tip in stageGuidance.tips" :key="tip">{{ tip }}</li>
                </ul>
              </div>
            </div>
          </div>
        </div>
        
        <div v-else class="no-litigation">
          <div class="empty-state">
            <span class="empty-icon">📋</span>
            <h3>暂无进行中的诉讼</h3>
            <p>请先创建一个新的诉讼模拟</p>
            <button class="btn btn-primary" @click="activeTab = 'create'">
              创建诉讼
            </button>
          </div>
        </div>
      </div>

      <!-- 诉讼历史 -->
      <div v-if="activeTab === 'history'" class="litigation-history">
        <h2>诉讼历史记录</h2>
        <div v-if="litigationHistory.length > 0" class="history-list">
          <div 
            v-for="litigation in litigationHistory" 
            :key="litigation.id"
            class="history-item"
            @click="selectLitigation(litigation)"
          >
            <div class="history-info">
              <h3>{{ litigation.title }}</h3>
              <div class="history-meta">
                <span>{{ getCaseTypeText(litigation.caseType) }}</span>
                <span>{{ getStageText(litigation.currentStage) }}</span>
                <span>{{ formatDate(litigation.createdAt) }}</span>
              </div>
            </div>
            <div class="history-progress">
              <div class="progress-bar">
                <div 
                  class="progress-fill" 
                  :style="{ width: litigation.completionPercentage + '%' }"
                ></div>
              </div>
              <span class="progress-text">{{ litigation.completionPercentage }}%</span>
            </div>
          </div>
        </div>
        
        <div v-else class="no-history">
          <div class="empty-state">
            <span class="empty-icon">📚</span>
            <h3>暂无历史记录</h3>
            <p>开始您的第一个诉讼模拟吧</p>
          </div>
        </div>
      </div>

      <!-- 统计信息 -->
      <div v-if="activeTab === 'stats'" class="litigation-stats">
        <h2>诉讼统计信息</h2>
        <div class="stats-grid">
          <div class="stat-card" v-for="stat in statistics" :key="stat.label">
            <div class="stat-icon">{{ stat.icon }}</div>
            <div class="stat-content">
              <div class="stat-value">{{ stat.value }}</div>
              <div class="stat-label">{{ stat.label }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-if="isLoading" class="loading-overlay">
      <div class="loading-spinner"></div>
      <p>正在处理中...</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { LitigationApi } from '@/api/litigation'

// 响应式数据
const activeTab = ref('create')
const isLoading = ref(false)
const isCreating = ref(false)
const currentLitigation = ref(null)
const litigationHistory = ref([])
const stageGuidance = ref(null)

// 功能标签页
const functionTabs = ref([
  { id: 'create', name: '创建诉讼', icon: '➕' },
  { id: 'process', name: '诉讼流程', icon: '⚖️' },
  { id: 'history', name: '历史记录', icon: '📚' },
  { id: 'stats', name: '统计信息', icon: '📊' }
])

// 新诉讼表单数据
const newLitigation = ref({
  title: '',
  caseType: '',
  simulationMode: 'LEARNING'
})

// 诉讼流程步骤
const litigationSteps = ref([
  {
    stage: 'PREPARATION',
    title: '案件准备',
    description: '收集证据，准备起诉材料，分析案件事实和法律关系',
    actionText: '完成准备'
  },
  {
    stage: 'FILING',
    title: '提起诉讼',
    description: '向有管辖权的法院提交起诉状和相关证据材料',
    actionText: '提交起诉'
  },
  {
    stage: 'ACCEPTANCE',
    title: '法院受理',
    description: '法院审查起诉材料，决定是否受理案件',
    actionText: '等待受理'
  },
  {
    stage: 'PRE_TRIAL',
    title: '庭前准备',
    description: '法院安排开庭时间，通知各方当事人，进行庭前调解',
    actionText: '庭前准备'
  },
  {
    stage: 'TRIAL',
    title: '法庭审理',
    description: '开庭审理，法庭调查，法庭辩论，听取各方最后陈述',
    actionText: '参加庭审'
  },
  {
    stage: 'JUDGMENT',
    title: '判决下达',
    description: '法院根据事实和法律作出判决，并送达各方当事人',
    actionText: '接收判决'
  },
  {
    stage: 'EXECUTION',
    title: '执行程序',
    description: '申请强制执行或当事人自动履行判决内容',
    actionText: '申请执行'
  }
])

// 统计信息
const statistics = ref([
  { icon: '📋', label: '总诉讼数', value: '0' },
  { icon: '✅', label: '已完成', value: '0' },
  { icon: '⏳', label: '进行中', value: '0' },
  { icon: '📊', label: '平均完成率', value: '0%' }
])

// 计算属性
const getStageOrder = (stage: string) => {
  return litigationSteps.value.findIndex(step => step.stage === stage)
}

// 方法
const createLitigation = async () => {
  if (!newLitigation.value.title || !newLitigation.value.caseType) {
    alert('请填写完整信息')
    return
  }

  isCreating.value = true
  try {
    const response = await LitigationApi.createLitigation({
      userId: 1, // 临时用户ID
      caseTitle: newLitigation.value.title,
      caseType: newLitigation.value.caseType,
      simulationMode: newLitigation.value.simulationMode
    })
    
    currentLitigation.value = response.data
    litigationHistory.value.unshift(response.data)
    activeTab.value = 'process'
    
    // 重置表单
    newLitigation.value = {
      title: '',
      caseType: '',
      simulationMode: 'LEARNING'
    }
    
    alert('诉讼模拟创建成功！')
  } catch (error) {
    console.error('创建诉讼失败:', error)
    // 如果API调用失败，使用模拟数据
    const mockLitigation = {
      id: Date.now(),
      title: newLitigation.value.title,
      caseType: newLitigation.value.caseType,
      simulationMode: newLitigation.value.simulationMode,
      currentStage: 'PREPARATION',
      completionPercentage: 0,
      createdAt: new Date().toISOString()
    }
    
    currentLitigation.value = mockLitigation
    litigationHistory.value.unshift(mockLitigation)
    activeTab.value = 'process'
    
    // 重置表单
    newLitigation.value = {
      title: '',
      caseType: '',
      simulationMode: 'LEARNING'
    }
    
    alert('诉讼模拟创建成功！（使用演示模式）')
  } finally {
    isCreating.value = false
  }
}

const advanceStage = async (currentStage: string) => {
  if (!currentLitigation.value) return
  
  isLoading.value = true
  try {
    const nextStageIndex = getStageOrder(currentStage) + 1
    if (nextStageIndex < litigationSteps.value.length) {
      const nextStage = litigationSteps.value[nextStageIndex].stage
      
      try {
        const response = await LitigationApi.advanceStage(
          currentLitigation.value.id,
          nextStage,
          {}
        )
        
        currentLitigation.value = response.data
        alert(`成功推进到${litigationSteps.value[nextStageIndex].title}阶段`)
      } catch (apiError) {
        // API调用失败时使用本地模拟
        currentLitigation.value.currentStage = nextStage
        currentLitigation.value.completionPercentage = Math.round((nextStageIndex + 1) / litigationSteps.value.length * 100)
        alert(`成功推进到${litigationSteps.value[nextStageIndex].title}阶段（演示模式）`)
      }
    } else {
      alert('诉讼流程已完成！')
    }
  } catch (error) {
    console.error('推进阶段失败:', error)
    alert('操作失败，请稍后重试')
  } finally {
    isLoading.value = false
  }
}

const getStageGuidance = async (stage: string) => {
  if (!currentLitigation.value) return
  
  try {
    const response = await LitigationApi.getStageGuidance(currentLitigation.value.id)
    stageGuidance.value = {
      description: response.data.stageDescription,
      tips: response.data.tips || response.data.instructions || []
    }
  } catch (error) {
    console.error('获取指导失败:', error)
    // API调用失败时使用默认指导
    const guidanceMap = {
      'PREPARATION': {
        description: '案件准备阶段是诉讼的基础，需要充分收集证据和准备材料。',
        tips: ['收集相关合同、票据等书面证据', '整理证人证言和专家意见', '分析案件的法律关系和争议焦点', '准备起诉状和证据清单']
      },
      'FILING': {
        description: '向法院提起诉讼，需要提交完整的起诉材料。',
        tips: ['确认法院管辖权', '准备起诉状正本和副本', '提交证据材料', '缴纳诉讼费用']
      },
      'ACCEPTANCE': {
        description: '法院审查起诉材料，决定是否受理案件。',
        tips: ['等待法院审查结果', '补充完善材料（如需要）', '关注受理通知书', '准备应诉准备']
      },
      'PRE_TRIAL': {
        description: '庭前准备阶段，法院安排开庭并进行庭前调解。',
        tips: ['准备庭审材料', '整理证据清单', '准备代理词', '了解庭审程序']
      },
      'TRIAL': {
        description: '法庭审理阶段，进行正式的庭审程序。',
        tips: ['按时出庭', '有序举证质证', '进行法庭辩论', '作最后陈述']
      },
      'JUDGMENT': {
        description: '法院作出判决并送达各方当事人。',
        tips: ['仔细阅读判决书', '了解判决理由', '考虑是否上诉', '准备执行程序']
      },
      'EXECUTION': {
        description: '执行判决，实现胜诉权益。',
        tips: ['申请强制执行', '提供被执行人财产线索', '配合执行程序', '监督执行进度']
      }
    }
    
    stageGuidance.value = guidanceMap[stage] || {
      description: '这是当前阶段的操作指导',
      tips: ['仔细阅读相关法律条文', '准备必要的证据材料', '咨询专业法律意见']
    }
  }
}

const selectLitigation = (litigation: any) => {
  currentLitigation.value = litigation
  activeTab.value = 'process'
}

// 辅助方法
const getCaseTypeText = (caseType: string) => {
  const types = {
    'CONTRACT_DISPUTE': '合同纠纷',
    'TORT_LIABILITY': '侵权责任',
    'PROPERTY_RIGHTS': '物权纠纷',
    'MARRIAGE_FAMILY': '婚姻家庭',
    'INHERITANCE': '继承纠纷',
    'LABOR_DISPUTE': '劳动争议'
  }
  return types[caseType] || caseType
}

const getStageText = (stage: string) => {
  const step = litigationSteps.value.find(s => s.stage === stage)
  return step ? step.title : stage
}

const formatDate = (dateString: string) => {
  return new Date(dateString).toLocaleDateString('zh-CN')
}

// 生命周期
onMounted(() => {
  // 初始化统计数据
  statistics.value = [
    { icon: '📋', label: '总诉讼数', value: litigationHistory.value.length.toString() },
    { icon: '✅', label: '已完成', value: '0' },
    { icon: '⏳', label: '进行中', value: '0' },
    { icon: '📊', label: '平均完成率', value: '0%' }
  ]
})
</script>

<style lang="scss" scoped>
.litigation-simulation {
  min-height: 100vh;
  padding: 2rem 0;
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.page-header {
  text-align: center;
  margin-bottom: 3rem;
}

.page-title {
  font-size: 2.5rem;
  font-weight: 700;
  color: #1e3a8a;
  margin-bottom: 1rem;
  
  .title-icon {
    margin-right: 0.5rem;
  }
}

.page-description {
  font-size: 1.2rem;
  color: #64748b;
}

.function-nav {
  display: flex;
  gap: 1rem;
  margin-bottom: 3rem;
  justify-content: center;
  flex-wrap: wrap;
}

.nav-btn {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.75rem 1.5rem;
  border: 2px solid #e2e8f0;
  background: white;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: 500;
  
  &:hover {
    border-color: #8b5cf6;
    transform: translateY(-2px);
  }
  
  &.active {
    background: #8b5cf6;
    color: white;
    border-color: #8b5cf6;
  }
}

.form-card {
  background: white;
  padding: 2rem;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  max-width: 600px;
  margin: 0 auto;
  
  h2 {
    color: #1e3a8a;
    margin-bottom: 2rem;
    text-align: center;
  }
}

.litigation-form {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  
  label {
    font-weight: 600;
    color: #374151;
  }
  
  input, select {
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
}

.litigation-info {
  background: white;
  padding: 1.5rem;
  border-radius: 12px;
  margin-bottom: 2rem;
  
  h2 {
    color: #1e3a8a;
    margin-bottom: 1rem;
  }
}

.info-tags {
  display: flex;
  gap: 0.5rem;
  flex-wrap: wrap;
}

.tag {
  background: #8b5cf6;
  color: white;
  padding: 0.25rem 0.75rem;
  border-radius: 6px;
  font-size: 0.875rem;
  font-weight: 500;
}

.litigation-steps {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
  margin-bottom: 2rem;
}

.step {
  display: flex;
  align-items: flex-start;
  gap: 1.5rem;
  padding: 1.5rem;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  
  &.active {
    border-left: 4px solid #8b5cf6;
    transform: translateX(8px);
    box-shadow: 0 4px 20px rgba(139, 92, 246, 0.2);
  }
  
  &.completed {
    background: #f0fdf4;
    border-left: 4px solid #10b981;
  }
}

.step-number {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #e2e8f0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  color: #64748b;
  flex-shrink: 0;
  
  .step.active & {
    background: #8b5cf6;
    color: white;
  }
  
  .step.completed & {
    background: #10b981;
    color: white;
  }
}

.step-content {
  flex: 1;
}

.step-title {
  font-size: 1.25rem;
  font-weight: 600;
  color: #1e3a8a;
  margin-bottom: 0.5rem;
}

.step-description {
  color: #64748b;
  line-height: 1.6;
  margin-bottom: 1rem;
}

.step-actions {
  display: flex;
  gap: 1rem;
}

.current-stage-detail {
  background: white;
  padding: 2rem;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  
  h3 {
    color: #1e3a8a;
    margin-bottom: 1rem;
  }
}

.guidance-content {
  .guidance-tips {
    margin-top: 1rem;
    
    h4 {
      color: #374151;
      margin-bottom: 0.5rem;
    }
    
    ul {
      padding-left: 1.5rem;
      
      li {
        color: #64748b;
        margin-bottom: 0.25rem;
      }
    }
  }
}

.empty-state {
  text-align: center;
  padding: 3rem;
  
  .empty-icon {
    font-size: 4rem;
    margin-bottom: 1rem;
    display: block;
  }
  
  h3 {
    color: #1e3a8a;
    margin-bottom: 0.5rem;
  }
  
  p {
    color: #64748b;
    margin-bottom: 2rem;
  }
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.history-item {
  background: white;
  padding: 1.5rem;
  border-radius: 12px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  transition: all 0.3s ease;
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  }
}

.history-info {
  margin-bottom: 1rem;
  
  h3 {
    color: #1e3a8a;
    margin-bottom: 0.5rem;
  }
}

.history-meta {
  display: flex;
  gap: 1rem;
  font-size: 0.875rem;
  color: #64748b;
}

.history-progress {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.progress-bar {
  flex: 1;
  height: 8px;
  background: #e2e8f0;
  border-radius: 4px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: #8b5cf6;
  transition: width 0.3s ease;
}

.progress-text {
  font-size: 0.875rem;
  font-weight: 600;
  color: #8b5cf6;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 2rem;
}

.stat-card {
  background: white;
  padding: 2rem;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  gap: 1.5rem;
  
  .stat-icon {
    font-size: 3rem;
  }
  
  .stat-value {
    font-size: 2rem;
    font-weight: 700;
    color: #1e3a8a;
  }
  
  .stat-label {
    color: #64748b;
    font-weight: 500;
  }
}

.btn {
  padding: 0.75rem 1.5rem;
  border: none;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  text-decoration: none;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  
  &.btn-primary {
    background: #8b5cf6;
    color: white;
    
    &:hover:not(:disabled) {
      background: #7c3aed;
      transform: translateY(-2px);
    }
    
    &:disabled {
      background: #d1d5db;
      cursor: not-allowed;
      transform: none;
    }
  }
  
  &.btn-secondary {
    background: #f1f5f9;
    color: #64748b;
    
    &:hover:not(:disabled) {
      background: #e2e8f0;
      transform: translateY(-2px);
    }
  }
}

.loading-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  
  .loading-spinner {
    width: 40px;
    height: 40px;
    border: 4px solid #e2e8f0;
    border-top: 4px solid #8b5cf6;
    border-radius: 50%;
    animation: spin 1s linear infinite;
    margin-bottom: 1rem;
  }
  
  p {
    color: white;
    font-size: 1.1rem;
  }
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

@media (max-width: 768px) {
  .function-nav {
    flex-direction: column;
    align-items: center;
  }
  
  .step {
    flex-direction: column;
    text-align: center;
  }
  
  .step-actions {
    justify-content: center;
  }
  
  .history-meta {
    flex-direction: column;
    gap: 0.5rem;
  }
}
</style>