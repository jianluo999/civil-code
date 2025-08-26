<template>
  <div class="litigation-simulation">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">
          <i class="el-icon-scale"></i>
          诉讼流程模拟
        </h1>
        <p class="page-subtitle">
          "程序如明灯，照亮正义之路；模拟似演练，让复杂的诉讼变得可感可知"
        </p>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="showCreateDialog = true">
          <i class="el-icon-plus"></i>
          创建新案件
        </el-button>
      </div>
    </div>

    <!-- 案件列表 -->
    <div v-if="!currentLitigation" class="litigation-list">
      <div class="list-header">
        <h2>我的诉讼案件</h2>
        <div class="filter-controls">
          <el-select v-model="filterStatus" placeholder="筛选状态" clearable>
            <el-option label="进行中" value="ACTIVE" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="已暂停" value="SUSPENDED" />
          </el-select>
          <el-select v-model="filterType" placeholder="案件类型" clearable>
            <el-option label="民事" value="CIVIL" />
            <el-option label="商事" value="COMMERCIAL" />
            <el-option label="劳动争议" value="LABOR" />
          </el-select>
        </div>
      </div>

      <div class="litigation-cards">
        <div 
          v-for="litigation in filteredLitigations" 
          :key="litigation.id"
          class="litigation-card"
          @click="enterLitigation(litigation)"
        >
          <div class="card-header">
            <div class="case-info">
              <h3 class="case-title">{{ litigation.caseTitle }}</h3>
              <p class="case-number">{{ litigation.caseNumber }}</p>
            </div>
            <div class="case-status">
              <el-tag :type="getStatusType(litigation.processStatus)">
                {{ getStatusText(litigation.processStatus) }}
              </el-tag>
            </div>
          </div>
          
          <div class="card-body">
            <div class="progress-info">
              <div class="progress-label">
                当前阶段: {{ getStageText(litigation.currentStage) }}
              </div>
              <el-progress 
                :percentage="litigation.completionRate" 
                :stroke-width="8"
                :color="getProgressColor(litigation.completionRate)"
              />
            </div>
            
            <div class="case-meta">
              <div class="meta-item">
                <i class="el-icon-office-building"></i>
                {{ litigation.courtName }}
              </div>
              <div class="meta-item">
                <i class="el-icon-time"></i>
                {{ formatTime(litigation.createdAt) }}
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>  
  <!-- 诉讼流程主界面 -->
    <div v-if="currentLitigation" class="litigation-process">
      <!-- 流程导航 -->
      <div class="process-navigation">
        <div class="nav-header">
          <el-button @click="backToList" icon="el-icon-back">
            返回列表
          </el-button>
          <div class="case-info">
            <h2>{{ currentLitigation.caseTitle }}</h2>
            <span class="case-number">{{ currentLitigation.caseNumber }}</span>
          </div>
        </div>
        
        <!-- 流程步骤 -->
        <div class="process-steps">
          <el-steps 
            :active="getCurrentStepIndex()" 
            :process-status="getProcessStatus()"
            align-center
          >
            <el-step 
              v-for="(stage, index) in litigationStages" 
              :key="stage.value"
              :title="stage.label"
              :description="getStepDescription(stage.value)"
              :status="getStepStatus(stage.value, index)"
            />
          </el-steps>
        </div>
      </div>

      <!-- 当前阶段内容 -->
      <div class="stage-content">
        <el-card class="stage-card">
          <template #header>
            <div class="stage-header">
              <h3>{{ getCurrentStageTitle() }}</h3>
              <div class="stage-actions">
                <el-button 
                  v-if="canAdvanceStage()" 
                  type="primary" 
                  @click="advanceStage"
                >
                  进入下一阶段
                </el-button>
                <el-button @click="showGuidance = true">
                  查看指南
                </el-button>
              </div>
            </div>
          </template>

          <!-- 阶段具体内容 -->
          <div class="stage-body">
            <!-- 准备阶段 -->
            <div v-if="currentLitigation.currentStage === 'PREPARATION'" class="preparation-stage">
              <PreparationStage 
                :litigation="currentLitigation"
                @task-complete="handleTaskComplete"
              />
            </div>

            <!-- 立案阶段 -->
            <div v-else-if="currentLitigation.currentStage === 'FILING'" class="filing-stage">
              <FilingStage 
                :litigation="currentLitigation"
                @document-generated="handleDocumentGenerated"
              />
            </div>

            <!-- 庭审阶段 -->
            <div v-else-if="currentLitigation.currentStage === 'FIRST_HEARING'" class="hearing-stage">
              <HearingStage 
                :litigation="currentLitigation"
                @hearing-complete="handleHearingComplete"
              />
            </div>

            <!-- 判决阶段 -->
            <div v-else-if="currentLitigation.currentStage === 'JUDGMENT'" class="judgment-stage">
              <JudgmentStage 
                :litigation="currentLitigation"
                @judgment-generated="handleJudgmentGenerated"
              />
            </div>

            <!-- 执行阶段 -->
            <div v-else-if="currentLitigation.currentStage === 'EXECUTION'" class="execution-stage">
              <ExecutionStage 
                :litigation="currentLitigation"
                @execution-complete="handleExecutionComplete"
              />
            </div>

            <!-- 其他阶段的通用显示 -->
            <div v-else class="generic-stage">
              <div class="stage-info">
                <h4>{{ getCurrentStageTitle() }}</h4>
                <p>{{ getCurrentStageDescription() }}</p>
              </div>
              
              <div class="stage-tasks">
                <h5>当前任务</h5>
                <ul>
                  <li v-for="task in currentStageTasks" :key="task">
                    {{ task }}
                  </li>
                </ul>
              </div>
            </div>
          </div>
        </el-card>
      </div>

      <!-- 侧边栏信息 -->
      <div class="sidebar-info">
        <!-- 案件信息 -->
        <el-card class="info-card">
          <template #header>
            <span>案件信息</span>
          </template>
          <div class="case-details">
            <div class="detail-item">
              <label>案件类型:</label>
              <span>{{ getCaseTypeText(currentLitigation.caseType) }}</span>
            </div>
            <div class="detail-item">
              <label>审理法院:</label>
              <span>{{ currentLitigation.courtName }}</span>
            </div>
            <div class="detail-item">
              <label>审判程序:</label>
              <span>{{ getTrialProcedureText(currentLitigation.trialProcedure) }}</span>
            </div>
            <div class="detail-item">
              <label>完成度:</label>
              <el-progress 
                :percentage="currentLitigation.completionRate"
                :stroke-width="6"
              />
            </div>
          </div>
        </el-card>

        <!-- 当事人信息 -->
        <el-card class="info-card">
          <template #header>
            <span>当事人</span>
          </template>
          <div class="parties-info">
            <div 
              v-for="party in currentLitigation.partiesInfo" 
              :key="party.name"
              class="party-item"
            >
              <div class="party-role">{{ party.role }}</div>
              <div class="party-name">{{ party.name || '待填写' }}</div>
            </div>
          </div>
        </el-card>

        <!-- 费用信息 -->
        <el-card class="info-card">
          <template #header>
            <span>诉讼费用</span>
          </template>
          <div class="fee-info">
            <div class="fee-item">
              <label>预估费用:</label>
              <span class="fee-amount">
                ¥{{ currentLitigation.litigationFee || '待计算' }}
              </span>
            </div>
            <el-button size="small" @click="calculateFees">
              重新计算
            </el-button>
          </div>
        </el-card>
      </div>
    </div>    <!-- 创
建案件对话框 -->
    <el-dialog
      v-model="showCreateDialog"
      title="创建新的诉讼案件"
      width="600px"
    >
      <el-form :model="createForm" label-width="100px">
        <el-form-item label="案件标题" required>
          <el-input 
            v-model="createForm.caseTitle" 
            placeholder="请输入案件标题"
          />
        </el-form-item>
        
        <el-form-item label="案件类型" required>
          <el-select v-model="createForm.caseType" placeholder="选择案件类型">
            <el-option label="民事纠纷" value="CIVIL" />
            <el-option label="商事纠纷" value="COMMERCIAL" />
            <el-option label="劳动争议" value="LABOR" />
            <el-option label="知识产权" value="INTELLECTUAL_PROPERTY" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="模拟模式">
          <el-radio-group v-model="createForm.simulationMode">
            <el-radio label="LEARNING">学习模式</el-radio>
            <el-radio label="PRACTICE">练习模式</el-radio>
            <el-radio label="EXAM">考试模式</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="案件描述">
          <el-input 
            v-model="createForm.description" 
            type="textarea" 
            :rows="4"
            placeholder="简要描述案件情况"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="createLitigation">创建案件</el-button>
      </template>
    </el-dialog>

    <!-- 阶段指南对话框 -->
    <el-dialog
      v-model="showGuidance"
      title="阶段操作指南"
      width="800px"
    >
      <div v-if="stageGuidance" class="guidance-content">
        <div class="guidance-section">
          <h4>当前阶段: {{ stageGuidance.stageDescription }}</h4>
          <div class="instructions">
            <h5>操作说明:</h5>
            <ul>
              <li v-for="instruction in stageGuidance.instructions" :key="instruction">
                {{ instruction }}
              </li>
            </ul>
          </div>
          
          <div class="required-documents">
            <h5>所需文书:</h5>
            <ul>
              <li v-for="doc in stageGuidance.requiredDocuments" :key="doc">
                {{ doc }}
              </li>
            </ul>
          </div>
          
          <div class="tips">
            <h5>温馨提示:</h5>
            <ul>
              <li v-for="tip in stageGuidance.tips" :key="tip">
                {{ tip }}
              </li>
            </ul>
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 文书生成对话框 -->
    <el-dialog
      v-model="showDocumentDialog"
      title="生成法律文书"
      width="700px"
    >
      <el-form :model="documentForm" label-width="100px">
        <el-form-item label="文书类型" required>
          <el-select v-model="documentForm.documentType" placeholder="选择文书类型">
            <el-option label="起诉状" value="COMPLAINT" />
            <el-option label="答辩书" value="ANSWER" />
            <el-option label="证据清单" value="EVIDENCE_LIST" />
            <el-option label="申请书" value="APPLICATION" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="文书参数">
          <el-input 
            v-model="documentForm.params" 
            type="textarea" 
            :rows="6"
            placeholder="请输入文书相关参数（JSON格式）"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="showDocumentDialog = false">取消</el-button>
        <el-button type="primary" @click="generateDocument">生成文书</el-button>
      </template>
    </el-dialog>
  </div>
</template><script set
up lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 响应式数据
const showCreateDialog = ref(false)
const showGuidance = ref(false)
const showDocumentDialog = ref(false)
const currentLitigation = ref<any>(null)
const litigationList = ref<any[]>([])
const stageGuidance = ref<any>(null)
const filterStatus = ref('')
const filterType = ref('')

// 表单数据
const createForm = reactive({
  caseTitle: '',
  caseType: '',
  simulationMode: 'LEARNING',
  description: ''
})

const documentForm = reactive({
  documentType: '',
  params: ''
})

// 诉讼阶段定义
const litigationStages = [
  { value: 'PREPARATION', label: '准备阶段' },
  { value: 'FILING', label: '立案' },
  { value: 'SERVICE', label: '送达' },
  { value: 'RESPONSE', label: '答辩' },
  { value: 'EVIDENCE_EXCHANGE', label: '证据交换' },
  { value: 'MEDIATION', label: '调解' },
  { value: 'TRIAL_PREPARATION', label: '庭前准备' },
  { value: 'FIRST_HEARING', label: '开庭审理' },
  { value: 'DELIBERATION', label: '合议庭评议' },
  { value: 'JUDGMENT', label: '宣判' },
  { value: 'APPEAL_PERIOD', label: '上诉期' },
  { value: 'EXECUTION', label: '执行' },
  { value: 'COMPLETED', label: '结案' }
]

// 计算属性
const filteredLitigations = computed(() => {
  return litigationList.value.filter(litigation => {
    const statusMatch = !filterStatus.value || litigation.processStatus === filterStatus.value
    const typeMatch = !filterType.value || litigation.caseType === filterType.value
    return statusMatch && typeMatch
  })
})

const currentStageTasks = computed(() => {
  if (!currentLitigation.value) return []
  
  const stage = currentLitigation.value.currentStage
  const taskMap: Record<string, string[]> = {
    'PREPARATION': ['收集相关证据材料', '确定当事人信息', '分析案件争议焦点'],
    'FILING': ['填写起诉状', '准备证据清单', '缴纳诉讼费用'],
    'SERVICE': ['等待法院送达', '确认送达回证', '准备答辩材料'],
    'FIRST_HEARING': ['参加庭前会议', '进行法庭辩论', '提交最终意见'],
    'JUDGMENT': ['等待法院判决', '分析判决结果', '决定是否上诉'],
    'EXECUTION': ['申请强制执行', '配合执行程序', '监督执行进度']
  }
  
  return taskMap[stage] || ['按照程序要求完成相关操作']
})

// 方法
const createLitigation = async () => {
  if (!createForm.caseTitle || !createForm.caseType) {
    ElMessage.error('请填写必要信息')
    return
  }
  
  try {
    const response = await fetch('/api/litigation-simulation/create', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        userId: 1, // 临时用户ID
        caseTitle: createForm.caseTitle,
        caseType: createForm.caseType,
        simulationMode: createForm.simulationMode
      })
    })
    
    const result = await response.json()
    if (result.success) {
      ElMessage.success('案件创建成功')
      showCreateDialog.value = false
      loadLitigationList()
      
      // 重置表单
      Object.assign(createForm, {
        caseTitle: '',
        caseType: '',
        simulationMode: 'LEARNING',
        description: ''
      })
    } else {
      ElMessage.error('创建失败: ' + result.message)
    }
  } catch (error) {
    ElMessage.error('创建请求失败')
    console.error('创建错误:', error)
  }
}

const enterLitigation = (litigation: any) => {
  currentLitigation.value = litigation
  loadStageGuidance()
}

const backToList = () => {
  currentLitigation.value = null
}

const advanceStage = async () => {
  if (!currentLitigation.value) return
  
  try {
    const currentStageIndex = litigationStages.findIndex(
      stage => stage.value === currentLitigation.value.currentStage
    )
    
    if (currentStageIndex < litigationStages.length - 1) {
      const nextStage = litigationStages[currentStageIndex + 1].value
      
      const response = await fetch(`/api/litigation-simulation/${currentLitigation.value.id}/advance`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          nextStage: nextStage,
          stageData: {}
        })
      })
      
      const result = await response.json()
      if (result.success) {
        currentLitigation.value = result.data
        ElMessage.success(`成功进入${getStageText(nextStage)}阶段`)
        loadStageGuidance()
      } else {
        ElMessage.error('推进失败: ' + result.message)
      }
    }
  } catch (error) {
    ElMessage.error('推进请求失败')
    console.error('推进错误:', error)
  }
}

const loadStageGuidance = async () => {
  if (!currentLitigation.value) return
  
  try {
    const response = await fetch(`/api/litigation-simulation/${currentLitigation.value.id}/guidance`)
    const result = await response.json()
    if (result.success) {
      stageGuidance.value = result.data
    }
  } catch (error) {
    console.error('加载指南失败:', error)
  }
}

const loadLitigationList = async () => {
  try {
    const response = await fetch('/api/litigation-simulation/user/1/history')
    const result = await response.json()
    if (result.success) {
      litigationList.value = result.data
    }
  } catch (error) {
    console.error('加载列表失败:', error)
  }
}

const calculateFees = async () => {
  if (!currentLitigation.value) return
  
  try {
    const response = await fetch(`/api/litigation-simulation/${currentLitigation.value.id}/calculate-fees`)
    const result = await response.json()
    if (result.success) {
      currentLitigation.value.litigationFee = result.data.totalFee
      ElMessage.success('费用计算完成')
    }
  } catch (error) {
    ElMessage.error('费用计算失败')
  }
}//
 辅助方法
const getStatusType = (status: string) => {
  const typeMap: Record<string, string> = {
    'ACTIVE': 'success',
    'COMPLETED': 'info',
    'SUSPENDED': 'warning',
    'TERMINATED': 'danger'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status: string) => {
  const textMap: Record<string, string> = {
    'ACTIVE': '进行中',
    'COMPLETED': '已完成',
    'SUSPENDED': '已暂停',
    'TERMINATED': '已终结'
  }
  return textMap[status] || '未知'
}

const getStageText = (stage: string) => {
  const stageObj = litigationStages.find(s => s.value === stage)
  return stageObj ? stageObj.label : stage
}

const getCaseTypeText = (type: string) => {
  const typeMap: Record<string, string> = {
    'CIVIL': '民事纠纷',
    'COMMERCIAL': '商事纠纷',
    'LABOR': '劳动争议',
    'INTELLECTUAL_PROPERTY': '知识产权'
  }
  return typeMap[type] || type
}

const getTrialProcedureText = (procedure: string) => {
  const procedureMap: Record<string, string> = {
    'FIRST_INSTANCE': '一审',
    'SECOND_INSTANCE': '二审',
    'RETRIAL': '再审',
    'EXECUTION': '执行'
  }
  return procedureMap[procedure] || procedure
}

const getCurrentStepIndex = () => {
  if (!currentLitigation.value) return 0
  return litigationStages.findIndex(stage => stage.value === currentLitigation.value.currentStage)
}

const getProcessStatus = () => {
  if (!currentLitigation.value) return 'process'
  return currentLitigation.value.processStatus === 'COMPLETED' ? 'success' : 'process'
}

const getStepDescription = (stage: string) => {
  const descriptions: Record<string, string> = {
    'PREPARATION': '收集证据，准备材料',
    'FILING': '提交起诉状，立案受理',
    'SERVICE': '法院送达，通知当事人',
    'FIRST_HEARING': '开庭审理，法庭辩论',
    'JUDGMENT': '法官判决，宣告结果',
    'EXECUTION': '执行判决，实现正义'
  }
  return descriptions[stage] || ''
}

const getStepStatus = (stage: string, index: number) => {
  const currentIndex = getCurrentStepIndex()
  if (index < currentIndex) return 'success'
  if (index === currentIndex) return 'process'
  return 'wait'
}

const getCurrentStageTitle = () => {
  if (!currentLitigation.value) return ''
  return getStageText(currentLitigation.value.currentStage)
}

const getCurrentStageDescription = () => {
  if (!currentLitigation.value) return ''
  return getStepDescription(currentLitigation.value.currentStage)
}

const canAdvanceStage = () => {
  if (!currentLitigation.value) return false
  const currentIndex = getCurrentStepIndex()
  return currentIndex < litigationStages.length - 1 && 
         currentLitigation.value.processStatus === 'ACTIVE'
}

const getProgressColor = (percentage: number) => {
  if (percentage < 30) return '#f56c6c'
  if (percentage < 70) return '#e6a23c'
  return '#67c23a'
}

const formatTime = (time: string) => {
  return new Date(time).toLocaleDateString()
}

// 事件处理
const handleTaskComplete = (taskData: any) => {
  ElMessage.success('任务完成')
  // 更新当前诉讼状态
}

const handleDocumentGenerated = (document: any) => {
  ElMessage.success('文书生成成功')
  // 处理文书生成结果
}

const handleHearingComplete = (hearingResult: any) => {
  ElMessage.success('庭审完成')
  // 处理庭审结果
}

const handleJudgmentGenerated = (judgment: any) => {
  ElMessage.success('判决生成完成')
  // 处理判决结果
}

const handleExecutionComplete = (executionResult: any) => {
  ElMessage.success('执行完成')
  // 处理执行结果
}

const generateDocument = async () => {
  if (!documentForm.documentType) {
    ElMessage.error('请选择文书类型')
    return
  }
  
  try {
    let params = {}
    if (documentForm.params) {
      params = JSON.parse(documentForm.params)
    }
    
    const response = await fetch(`/api/litigation-simulation/${currentLitigation.value.id}/generate-document`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        documentType: documentForm.documentType,
        documentParams: params
      })
    })
    
    const result = await response.json()
    if (result.success) {
      ElMessage.success('文书生成成功')
      showDocumentDialog.value = false
      // 重置表单
      Object.assign(documentForm, {
        documentType: '',
        params: ''
      })
    } else {
      ElMessage.error('生成失败: ' + result.message)
    }
  } catch (error) {
    ElMessage.error('生成请求失败')
    console.error('生成错误:', error)
  }
}

// 生命周期
onMounted(() => {
  loadLitigationList()
})
</script><
style scoped lang="scss">
.litigation-simulation {
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  min-height: 100vh;

  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 30px;
    padding: 20px;
    background: white;
    border-radius: 12px;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);

    .header-content {
      .page-title {
        font-size: 28px;
        color: #1e3a8a;
        margin: 0 0 8px 0;
        display: flex;
        align-items: center;
        gap: 12px;
      }

      .page-subtitle {
        color: #6b7280;
        font-style: italic;
        margin: 0;
      }
    }
  }

  .litigation-list {
    .list-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;

      h2 {
        color: #1e3a8a;
        margin: 0;
      }

      .filter-controls {
        display: flex;
        gap: 12px;
      }
    }

    .litigation-cards {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
      gap: 20px;

      .litigation-card {
        background: white;
        border-radius: 12px;
        padding: 20px;
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
        cursor: pointer;
        transition: all 0.3s ease;

        &:hover {
          transform: translateY(-4px);
          box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
        }

        .card-header {
          display: flex;
          justify-content: space-between;
          align-items: flex-start;
          margin-bottom: 16px;

          .case-info {
            flex: 1;

            .case-title {
              font-size: 18px;
              font-weight: 600;
              color: #1f2937;
              margin: 0 0 4px 0;
            }

            .case-number {
              color: #6b7280;
              font-size: 14px;
              margin: 0;
            }
          }
        }

        .card-body {
          .progress-info {
            margin-bottom: 16px;

            .progress-label {
              font-size: 14px;
              color: #4b5563;
              margin-bottom: 8px;
            }
          }

          .case-meta {
            display: flex;
            flex-direction: column;
            gap: 8px;

            .meta-item {
              display: flex;
              align-items: center;
              gap: 8px;
              font-size: 14px;
              color: #6b7280;

              i {
                width: 16px;
              }
            }
          }
        }
      }
    }
  }

  .litigation-process {
    display: grid;
    grid-template-columns: 1fr 300px;
    gap: 20px;

    .process-navigation {
      grid-column: 1 / -1;
      background: white;
      border-radius: 12px;
      padding: 20px;
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
      margin-bottom: 20px;

      .nav-header {
        display: flex;
        align-items: center;
        gap: 20px;
        margin-bottom: 30px;

        .case-info {
          h2 {
            margin: 0 0 4px 0;
            color: #1e3a8a;
          }

          .case-number {
            color: #6b7280;
            font-size: 14px;
          }
        }
      }

      .process-steps {
        .el-steps {
          margin: 20px 0;
        }
      }
    }

    .stage-content {
      .stage-card {
        .stage-header {
          display: flex;
          justify-content: space-between;
          align-items: center;

          h3 {
            margin: 0;
            color: #1e3a8a;
          }

          .stage-actions {
            display: flex;
            gap: 12px;
          }
        }

        .stage-body {
          padding: 20px 0;

          .generic-stage {
            .stage-info {
              margin-bottom: 20px;

              h4 {
                color: #1f2937;
                margin: 0 0 8px 0;
              }

              p {
                color: #6b7280;
                margin: 0;
              }
            }

            .stage-tasks {
              h5 {
                color: #1f2937;
                margin: 0 0 12px 0;
              }

              ul {
                margin: 0;
                padding-left: 20px;

                li {
                  color: #4b5563;
                  margin-bottom: 8px;
                }
              }
            }
          }
        }
      }
    }

    .sidebar-info {
      display: flex;
      flex-direction: column;
      gap: 20px;

      .info-card {
        .case-details,
        .parties-info,
        .fee-info {
          .detail-item,
          .party-item,
          .fee-item {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 12px;

            label {
              font-weight: 600;
              color: #4b5563;
            }

            span {
              color: #1f2937;
            }

            .fee-amount {
              font-weight: 600;
              color: #059669;
            }
          }

          .party-item {
            flex-direction: column;
            align-items: flex-start;
            padding: 8px;
            background: #f9fafb;
            border-radius: 6px;

            .party-role {
              font-size: 12px;
              color: #6b7280;
            }

            .party-name {
              font-weight: 600;
              color: #1f2937;
            }
          }
        }
      }
    }
  }

  .guidance-content {
    .guidance-section {
      h4 {
        color: #1e3a8a;
        margin: 0 0 16px 0;
      }

      .instructions,
      .required-documents,
      .tips {
        margin-bottom: 20px;

        h5 {
          color: #1f2937;
          margin: 0 0 8px 0;
        }

        ul {
          margin: 0;
          padding-left: 20px;

          li {
            color: #4b5563;
            margin-bottom: 4px;
          }
        }
      }
    }
  }
}

// 响应式设计
@media (max-width: 768px) {
  .litigation-simulation {
    .litigation-process {
      grid-template-columns: 1fr;

      .sidebar-info {
        order: -1;
      }
    }

    .litigation-cards {
      grid-template-columns: 1fr;
    }
  }
}
</style>