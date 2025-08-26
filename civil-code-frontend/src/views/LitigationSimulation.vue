<template>
  <div class="litigation-simulation-page">
    <div class="page-header">
      <h1 class="page-title">诉讼流程模拟</h1>
      <p class="page-description">完整体验从起诉到执行的诉讼全流程</p>
    </div>

    <div class="page-content">
      <el-tabs v-model="activeTab" class="simulation-tabs" @tab-change="handleTabChange">
        <el-tab-pane label="案件创建" name="create">
          <div class="tab-content">
            <el-card>
              <template #header>
                <div class="card-header">
                  <span>创建新的诉讼案件</span>
                </div>
              </template>
              <div class="create-form">
                <el-form :model="caseForm" label-width="120px" :rules="caseFormRules" ref="caseFormRef">
                  <el-row :gutter="20">
                    <el-col :span="12">
                      <el-form-item label="用户ID" prop="userId">
                        <el-input v-model="caseForm.userId" placeholder="请输入用户ID" />
                      </el-form-item>
                    </el-col>
                    <el-col :span="12">
                      <el-form-item label="案件标题" prop="caseTitle">
                        <el-input v-model="caseForm.caseTitle" placeholder="请输入案件标题" />
                      </el-form-item>
                    </el-col>
                  </el-row>
                  <el-row :gutter="20">
                    <el-col :span="12">
                      <el-form-item label="案件类型" prop="caseType">
                        <el-select v-model="caseForm.caseType" placeholder="请选择案件类型" style="width: 100%">
                          <el-option label="民事案件" value="CIVIL" />
                          <el-option label="刑事案件" value="CRIMINAL" />
                          <el-option label="行政案件" value="ADMINISTRATIVE" />
                        </el-select>
                      </el-form-item>
                    </el-col>
                    <el-col :span="12">
                      <el-form-item label="模拟模式" prop="simulationMode">
                        <el-select v-model="caseForm.simulationMode" placeholder="请选择模拟模式" style="width: 100%">
                          <el-option label="学习模式" value="LEARNING" />
                          <el-option label="考试模式" value="EXAM" />
                          <el-option label="实战模式" value="PRACTICE" />
                        </el-select>
                      </el-form-item>
                    </el-col>
                  </el-row>
                  <el-form-item label="案件描述">
                    <el-input 
                      v-model="caseForm.description" 
                      type="textarea" 
                      :rows="4" 
                      placeholder="请输入案件描述"
                    />
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" @click="submitCaseForm">创建案件</el-button>
                  </el-form-item>
                </el-form>
              </div>
            </el-card>
          </div>
        </el-tab-pane>

        <el-tab-pane label="流程推进" name="process" :disabled="!currentLitigation">
          <div class="tab-content">
            <div class="process-overview" v-if="currentLitigation">
              <el-card>
                <template #header>
                  <div class="card-header">
                    <span>案件信息</span>
                  </div>
                </template>
                <div class="case-info">
                  <el-descriptions :column="3" border>
                    <el-descriptions-item label="案件ID">{{ currentLitigation.id }}</el-descriptions-item>
                    <el-descriptions-item label="案件标题">{{ currentLitigation.caseTitle }}</el-descriptions-item>
                    <el-descriptions-item label="案件类型">{{ getCaseTypeText(currentLitigation.caseType) }}</el-descriptions-item>
                    <el-descriptions-item label="当前阶段">{{ getCurrentStageText(currentLitigation.currentStage) }}</el-descriptions-item>
                    <el-descriptions-item label="模拟模式">{{ getSimulationModeText(currentLitigation.simulationMode) }}</el-descriptions-item>
                    <el-descriptions-item label="案件状态">{{ currentLitigation.processStatus }}</el-descriptions-item>
                  </el-descriptions>
                </div>
              </el-card>

              <el-card class="stage-card">
                <template #header>
                  <div class="card-header">
                    <span>阶段操作</span>
                  </div>
                </template>
                <div class="stage-content">
                  <div class="stage-progress">
                    <el-steps :active="getStageIndex(currentLitigation.currentStage)" finish-status="success">
                      <el-step 
                        v-for="stage in litigationStages" 
                        :key="stage.value" 
                        :title="stage.label"
                        :description="stage.description"
                      />
                    </el-steps>
                  </div>

                  <div class="stage-action">
                    <el-form :model="stageForm" label-width="100px">
                      <el-form-item label="下一阶段">
                        <el-select v-model="stageForm.nextStage" placeholder="请选择下一阶段" style="width: 100%">
                          <el-option 
                            v-for="stage in getNextStages(currentLitigation.currentStage)" 
                            :key="stage.value" 
                            :label="stage.label" 
                            :value="stage.value"
                          />
                        </el-select>
                      </el-form-item>
                      <el-form-item label="阶段数据">
                        <el-input 
                          v-model="stageForm.stageData" 
                          type="textarea" 
                          :rows="4" 
                          placeholder="请输入阶段相关数据（JSON格式）"
                        />
                      </el-form-item>
                      <el-form-item>
                        <el-button type="primary" @click="advanceStage">推进到下一阶段</el-button>
                        <el-button @click="getStageGuidance">获取阶段指导</el-button>
                      </el-form-item>
                    </el-form>
                  </div>
                </div>
              </el-card>
            </div>
            <div class="no-case" v-else>
              <el-empty description="请先创建案件">
                <el-button type="primary" @click="activeTab = 'create'">创建案件</el-button>
              </el-empty>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="文书生成" name="documents" :disabled="!currentLitigation">
          <div class="tab-content">
            <div class="documents-content" v-if="currentLitigation">
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-card>
                    <template #header>
                      <div class="card-header">
                        <span>生成法律文书</span>
                      </div>
                    </template>
                    <div class="document-form">
                      <el-form :model="documentForm" label-width="100px">
                        <el-form-item label="文书类型">
                          <el-select v-model="documentForm.documentType" placeholder="请选择文书类型" style="width: 100%">
                            <el-option label="起诉状" value="COMPLAINT" />
                            <el-option label="答辩状" value="DEFENSE" />
                            <el-option label="证据清单" value="EVIDENCE_LIST" />
                            <el-option label="代理词" value="PROXY_STATEMENT" />
                            <el-option label="判决书" value="JUDGMENT" />
                          </el-select>
                        </el-form-item>
                        <el-form-item label="文书参数">
                          <el-input 
                            v-model="documentForm.documentParams" 
                            type="textarea" 
                            :rows="6" 
                            placeholder="请输入文书参数（JSON格式）"
                          />
                        </el-form-item>
                        <el-form-item>
                          <el-button type="primary" @click="generateDocument">生成文书</el-button>
                        </el-form-item>
                      </el-form>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="12">
                  <el-card>
                    <template #header>
                      <div class="card-header">
                        <span>已生成文书</span>
                      </div>
                    </template>
                    <div class="generated-documents">
                      <el-table :data="generatedDocuments" style="width: 100%">
                        <el-table-column prop="title" label="文书标题" />
                        <el-table-column prop="documentType" label="类型" />
                        <el-table-column label="操作" width="120">
                          <template #default="scope">
                            <el-button size="small" @click="viewDocument(scope.row)">查看</el-button>
                          </template>
                        </el-table-column>
                      </el-table>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
            </div>
            <div class="no-case" v-else>
              <el-empty description="请先创建案件">
                <el-button type="primary" @click="activeTab = 'create'">创建案件</el-button>
              </el-empty>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="费用计算" name="fees" :disabled="!currentLitigation">
          <div class="tab-content">
            <div class="fees-content" v-if="currentLitigation">
              <el-card>
                <template #header>
                  <div class="card-header">
                    <span>诉讼费用计算</span>
                  </div>
                </template>
                <div class="fees-calculator">
                  <el-button type="primary" @click="calculateFees">计算诉讼费用</el-button>
                  <div class="fees-result" v-if="feeCalculation">
                    <el-divider />
                    <el-descriptions :column="1" border>
                      <el-descriptions-item label="总费用">
                        <span class="fee-amount">¥{{ feeCalculation.totalFee.toLocaleString() }}</span>
                      </el-descriptions-item>
                      <el-descriptions-item label="案件受理费">
                        ¥{{ (feeCalculation.feeDetails?.caseAcceptanceFee || 0).toLocaleString() }}
                      </el-descriptions-item>
                      <el-descriptions-item label="申请费">
                        ¥{{ (feeCalculation.feeDetails?.applicationFee || 0).toLocaleString() }}
                      </el-descriptions-item>
                      <el-descriptions-item label="其他费用">
                        ¥{{ (feeCalculation.feeDetails?.otherFees || 0).toLocaleString() }}
                      </el-descriptions-item>
                    </el-descriptions>
                    <div class="fee-calculation-details" v-if="feeCalculation.calculation">
                      <h4>计算说明</h4>
                      <p>{{ feeCalculation.calculation }}</p>
                    </div>
                  </div>
                </div>
              </el-card>
            </div>
            <div class="no-case" v-else>
              <el-empty description="请先创建案件">
                <el-button type="primary" @click="activeTab = 'create'">创建案件</el-button>
              </el-empty>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="庭审模拟" name="hearing" :disabled="!currentLitigation">
          <div class="tab-content">
            <div class="hearing-content" v-if="currentLitigation">
              <el-card>
                <template #header>
                  <div class="card-header">
                    <span>庭审模拟</span>
                  </div>
                </template>
                <div class="hearing-simulator">
                  <el-alert
                    title="庭审模拟说明"
                    type="info"
                    description="在此模拟法庭审理过程，包括法庭调查、法庭辩论等环节"
                    show-icon
                    style="margin-bottom: 20px;"
                  />
                  <el-button type="primary" @click="startHearingSimulation">开始庭审模拟</el-button>
                  <div class="hearing-result" v-if="hearingResult">
                    <el-divider />
                    <el-descriptions :column="1" border>
                      <el-descriptions-item label="庭审记录">{{ hearingResult.trialRecord }}</el-descriptions-item>
                      <el-descriptions-item label="判决结果">{{ hearingResult.judgment }}</el-descriptions-item>
                      <el-descriptions-item label="后续步骤">
                        <el-tag 
                          v-for="step in hearingResult.nextSteps" 
                          :key="step"
                          style="margin-right: 10px;"
                        >
                          {{ step }}
                        </el-tag>
                      </el-descriptions-item>
                    </el-descriptions>
                  </div>
                </div>
              </el-card>
            </div>
            <div class="no-case" v-else>
              <el-empty description="请先创建案件">
                <el-button type="primary" @click="activeTab = 'create'">创建案件</el-button>
              </el-empty>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="判决执行" name="execution" :disabled="!currentLitigation">
          <div class="tab-content">
            <div class="execution-content" v-if="currentLitigation">
              <el-card>
                <template #header>
                  <div class="card-header">
                    <span>判决执行</span>
                  </div>
                </template>
                <div class="execution-form">
                  <el-form :model="executionForm" label-width="120px">
                    <el-form-item label="执行方式">
                      <el-select v-model="executionForm.executionMethod" placeholder="请选择执行方式" style="width: 100%">
                        <el-option label="自动履行" value="AUTOMATIC" />
                        <el-option label="强制执行" value="ENFORCEMENT" />
                        <el-option label="和解执行" value="SETTLEMENT" />
                      </el-select>
                    </el-form-item>
                    <el-form-item label="执行计划">
                      <el-input 
                        v-model="executionForm.executionPlan" 
                        type="textarea" 
                        :rows="6" 
                        placeholder="请输入执行计划（JSON格式）"
                      />
                    </el-form-item>
                    <el-form-item>
                      <el-button type="primary" @click="executeJudgment">执行判决</el-button>
                    </el-form-item>
                  </el-form>
                </div>
              </el-card>
            </div>
            <div class="no-case" v-else>
              <el-empty description="请先创建案件">
                <el-button type="primary" @click="activeTab = 'create'">创建案件</el-button>
              </el-empty>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 文书查看对话框 -->
    <el-dialog v-model="documentDialogVisible" title="文书详情" width="600px">
      <div v-if="selectedDocument" class="document-preview">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="文书标题">{{ selectedDocument.title }}</el-descriptions-item>
          <el-descriptions-item label="文书类型">{{ selectedDocument.documentType }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ selectedDocument.createdAt }}</el-descriptions-item>
        </el-descriptions>
        <div class="document-content-preview">
          <h4>文书内容</h4>
          <div class="content-text">{{ selectedDocument.content }}</div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { LitigationApi } from '@/api/user'
import type { LitigationProcessDto, LegalDocumentDto } from '@/api/user'

// 页面状态
const activeTab = ref('create')
const documentDialogVisible = ref(false)
const selectedDocument = ref<LegalDocumentDto | null>(null)

// 当前诉讼案件
const currentLitigation = ref<LitigationProcessDto | null>(null)

// 表单引用
const caseFormRef = ref<FormInstance>()

// 案件创建表单
const caseForm = reactive({
  userId: '',
  caseTitle: '',
  caseType: 'CIVIL',
  simulationMode: 'LEARNING',
  description: ''
})

// 案件创建表单规则
const caseFormRules = reactive<FormRules>({
  userId: [{ required: true, message: '请输入用户ID', trigger: 'blur' }],
  caseTitle: [{ required: true, message: '请输入案件标题', trigger: 'blur' }],
  caseType: [{ required: true, message: '请选择案件类型', trigger: 'change' }],
  simulationMode: [{ required: true, message: '请选择模拟模式', trigger: 'change' }]
})

// 阶段推进表单
const stageForm = reactive({
  nextStage: '',
  stageData: ''
})

// 文书生成表单
const documentForm = reactive({
  documentType: '',
  documentParams: ''
})

// 生成的文书列表
const generatedDocuments = ref<LegalDocumentDto[]>([])

// 费用计算结果
const feeCalculation = ref<any>(null)

// 庭审模拟结果
const hearingResult = ref<any>(null)

// 判决执行表单
const executionForm = reactive({
  executionMethod: '',
  executionPlan: ''
})

// 诉讼阶段定义
const litigationStages = [
  { value: 'PREPARATION', label: '准备阶段', description: '案件准备和材料收集' },
  { value: 'FILING', label: '起诉阶段', description: '提交起诉状和相关材料' },
  { value: 'ACCEPTANCE', label: '受理阶段', description: '法院受理案件' },
  { value: 'SERVICE', label: '送达阶段', description: '向被告送达起诉状' },
  { value: 'DEFENSE', label: '答辩阶段', description: '被告提交答辩状' },
  { value: 'EVIDENCE_EXCHANGE', label: '证据交换', description: '双方交换证据' },
  { value: 'PRE_TRIAL', label: '庭前准备', description: '庭前会议和调解' },
  { value: 'TRIAL', label: '开庭审理', description: '正式开庭审理' },
  { value: 'JUDGMENT', label: '判决阶段', description: '法院作出判决' },
  { value: 'APPEAL', label: '上诉阶段', description: '不服判决可以上诉' },
  { value: 'ENFORCEMENT', label: '执行阶段', description: '判决执行' },
  { value: 'COMPLETION', label: '结案阶段', description: '案件结束' }
]

// 提交案件创建表单
const submitCaseForm = async (formEl: FormInstance | undefined) => {
  if (!formEl) return
  await formEl.validate(async (valid, fields) => {
    if (valid) {
      try {
        const response = await LitigationApi.createLitigation({
          userId: parseInt(caseForm.userId),
          caseTitle: caseForm.caseTitle,
          caseType: caseForm.caseType as any,
          simulationMode: caseForm.simulationMode as any,
          description: caseForm.description
        })
        currentLitigation.value = response.data
        activeTab.value = 'process'
        console.log('案件创建成功:', response.data)
      } catch (error) {
        console.error('案件创建失败:', error)
      }
    } else {
      console.log('表单验证失败:', fields)
    }
  })
}

// 推进到下一阶段
const advanceStage = async () => {
  if (!currentLitigation.value) return
  try {
    let stageData = {}
    if (stageForm.stageData) {
      stageData = JSON.parse(stageForm.stageData)
    }
    
    const response = await LitigationApi.advanceStage(currentLitigation.value.id, {
      nextStage: stageForm.nextStage as any,
      stageData
    })
    currentLitigation.value = response.data
    console.log('阶段推进成功:', response.data)
  } catch (error) {
    console.error('阶段推进失败:', error)
  }
}

// 获取阶段指导
const getStageGuidance = async () => {
  if (!currentLitigation.value) return
  try {
    const response = await LitigationApi.getStageGuidance(currentLitigation.value.id)
    console.log('阶段指导:', response.data)
    // 可以显示指导信息给用户
  } catch (error) {
    console.error('获取阶段指导失败:', error)
  }
}

// 生成文书
const generateDocument = async () => {
  if (!currentLitigation.value) return
  try {
    let documentParams = {}
    if (documentForm.documentParams) {
      documentParams = JSON.parse(documentForm.documentParams)
    }
    
    const response = await LitigationApi.generateDocument(currentLitigation.value.id, {
      documentType: documentForm.documentType as any,
      documentParams
    })
    generatedDocuments.value.push(response.data)
    console.log('文书生成成功:', response.data)
  } catch (error) {
    console.error('文书生成失败:', error)
  }
}

// 查看文书
const viewDocument = (document: LegalDocumentDto) => {
  selectedDocument.value = document
  documentDialogVisible.value = true
}

// 计算费用
const calculateFees = async () => {
  if (!currentLitigation.value) return
  try {
    const response = await LitigationApi.calculateFees(currentLitigation.value.id)
    feeCalculation.value = response.data
    console.log('费用计算成功:', response.data)
  } catch (error) {
    console.error('费用计算失败:', error)
  }
}

// 开始庭审模拟
const startHearingSimulation = async () => {
  if (!currentLitigation.value) return
  try {
    // 模拟庭审数据
    const trialData = {
      participants: [],
      evidence: [],
      arguments: []
    }
    
    const response = await LitigationApi.simulateTrial(currentLitigation.value.id, trialData)
    hearingResult.value = response.data
    console.log('庭审模拟成功:', response.data)
  } catch (error) {
    console.error('庭审模拟失败:', error)
  }
}

// 执行判决
const executeJudgment = async () => {
  if (!currentLitigation.value) return
  try {
    let executionPlan = {}
    if (executionForm.executionPlan) {
      executionPlan = JSON.parse(executionForm.executionPlan)
    }
    
    const response = await LitigationApi.executeJudgment(currentLitigation.value.id, {
      executionMethod: executionForm.executionMethod,
      executionPlan
    })
    currentLitigation.value = response.data
    console.log('判决执行成功:', response.data)
  } catch (error) {
    console.error('判决执行失败:', error)
  }
}

// 获取案件类型文本
const getCaseTypeText = (type: string) => {
  switch (type) {
    case 'CIVIL': return '民事案件'
    case 'CRIMINAL': return '刑事案件'
    case 'ADMINISTRATIVE': return '行政案件'
    default: return type
  }
}

// 获取当前阶段文本
const getCurrentStageText = (stage: string) => {
  const stageObj = litigationStages.find(s => s.value === stage)
  return stageObj ? stageObj.label : stage
}

// 获取模拟模式文本
const getSimulationModeText = (mode: string) => {
  switch (mode) {
    case 'LEARNING': return '学习模式'
    case 'EXAM': return '考试模式'
    case 'PRACTICE': return '实战模式'
    default: return mode
  }
}

// 获取阶段索引
const getStageIndex = (stage: string) => {
  return litigationStages.findIndex(s => s.value === stage)
}

// 获取下一阶段选项
const getNextStages = (currentStage: string) => {
  const currentIndex = getStageIndex(currentStage)
  return litigationStages.slice(currentIndex + 1, currentIndex + 4) // 显示接下来的3个阶段
}

// 处理标签页切换
const handleTabChange = (tabName: string) => {
  console.log('切换到标签页:', tabName)
}

// 页面加载时初始化
onMounted(() => {
  // 可以从用户状态获取默认用户ID
  caseForm.userId = '1'
})
</script>

<style scoped lang="scss">
.litigation-simulation-page {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 70px);
}

.page-header {
  margin-bottom: 30px;
  
  .page-title {
    font-size: 28px;
    font-weight: 600;
    color: #1e3a8a;
    margin-bottom: 10px;
  }
  
  .page-description {
    font-size: 16px;
    color: #64748b;
  }
}

.page-content {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.simulation-tabs {
  :deep(.el-tabs__header) {
    margin-bottom: 30px;
  }
  
  :deep(.el-tabs__item) {
    font-size: 16px;
    font-weight: 500;
  }
}

.card-header {
  font-weight: 600;
  color: #1e3a8a;
  font-size: 18px;
}

.create-form {
  padding: 20px 0;
}

.case-info {
  padding: 20px 0;
}

.stage-card {
  margin-top: 20px;
}

.stage-progress {
  margin-bottom: 30px;
}

.stage-action {
  padding: 20px;
  background: #f8fafc;
  border-radius: 8px;
}

.documents-content {
  .document-form {
    padding: 20px 0;
  }
  
  .generated-documents {
    padding: 20px 0;
  }
}

.fees-content {
  .fees-calculator {
    padding: 20px 0;
  }
  
  .fees-result {
    margin-top: 20px;
  }
  
  .fee-amount {
    font-size: 24px;
    font-weight: 700;
    color: #1e3a8a;
  }
  
  .fee-calculation-details {
    margin-top: 20px;
    
    h4 {
      font-size: 16px;
      color: #1e3a8a;
      margin-bottom: 10px;
    }
    
    p {
      line-height: 1.6;
      color: #64748b;
    }
  }
}

.hearing-content {
  .hearing-simulator {
    padding: 20px 0;
  }
  
  .hearing-result {
    margin-top: 20px;
  }
}

.execution-content {
  .execution-form {
    padding: 20px 0;
  }
}

.no-case {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 400px;
}

.document-preview {
  .document-content-preview {
    margin-top: 20px;
    
    h4 {
      font-size: 16px;
      color: #1e3a8a;
      margin-bottom: 10px;
    }
    
    .content-text {
      line-height: 1.6;
      color: #64748b;
      white-space: pre-wrap;
      background: #f8fafc;
      padding: 15px;
      border-radius: 8px;
    }
  }
}

.tab-content {
  min-height: 400px;
}
</style>