<template>
  <div class="judgment-analysis">
    <!-- 页面标题 - 智慧分析的门户 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">
          <i class="el-icon-document-checked"></i>
          裁判文书智能分析
        </h1>
        <p class="page-subtitle">
          "文书如明镜，映照法理之光；智能似慧眼，洞察正义之源"
        </p>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="showUploadDialog = true">
          <i class="el-icon-upload"></i>
          上传文书
        </el-button>
      </div>
    </div>

    <!-- 功能导航 -->
    <div class="function-nav">
      <el-tabs v-model="activeTab" @tab-click="handleTabClick">
        <el-tab-pane label="文书上传" name="upload">
          <i class="el-icon-upload2"></i>
        </el-tab-pane>
        <el-tab-pane label="智能分析" name="analysis">
          <i class="el-icon-cpu"></i>
        </el-tab-pane>
        <el-tab-pane label="法条标注" name="annotation">
          <i class="el-icon-price-tag"></i>
        </el-tab-pane>
        <el-tab-pane label="相似案例" name="similar">
          <i class="el-icon-connection"></i>
        </el-tab-pane>
        <el-tab-pane label="统计分析" name="statistics">
          <i class="el-icon-data-analysis"></i>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 文书上传区域 -->
    <div v-show="activeTab === 'upload'" class="upload-section">
      <div class="upload-area">
        <el-upload
          ref="uploadRef"
          class="document-upload"
          drag
          :action="uploadUrl"
          :before-upload="beforeUpload"
          :on-success="handleUploadSuccess"
          :on-error="handleUploadError"
          :show-file-list="false"
          accept=".pdf,.doc,.docx,.txt"
        >
          <div class="upload-content">
            <i class="el-icon-upload upload-icon"></i>
            <div class="upload-text">
              <p class="upload-title">将文书拖拽到此处，或点击上传</p>
              <p class="upload-hint">支持 PDF、DOC、DOCX、TXT 格式</p>
            </div>
          </div>
        </el-upload>
      </div>

      <!-- 上传历史 -->
      <div class="upload-history">
        <h3>最近上传的文书</h3>
        <el-table :data="recentDocuments" style="width: 100%">
          <el-table-column prop="title" label="文书标题" min-width="200">
            <template #default="{ row }">
              <div class="document-title">
                <i class="el-icon-document"></i>
                {{ row.title }}
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="caseNumber" label="案件编号" width="150" />
          <el-table-column prop="courtName" label="审理法院" width="180" />
          <el-table-column prop="status" label="处理状态" width="120">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="uploadTime" label="上传时间" width="180">
            <template #default="{ row }">
              {{ formatTime(row.uploadTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200">
            <template #default="{ row }">
              <el-button size="small" @click="analyzeDocument(row.id)">
                分析
              </el-button>
              <el-button size="small" type="success" @click="viewAnalysis(row.id)">
                查看
              </el-button>
              <el-button size="small" type="danger" @click="deleteDocument(row.id)">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <!-- 智能分析结果 -->
    <div v-show="activeTab === 'analysis'" class="analysis-section">
      <div v-if="currentAnalysis" class="analysis-content">
        <!-- 分析概览 -->
        <div class="analysis-overview">
          <el-card class="overview-card">
            <template #header>
              <div class="card-header">
                <span>分析概览</span>
                <el-tag type="success">
                  质量评分: {{ (currentAnalysis.qualityAssessment?.overallScore * 100).toFixed(1) }}分
                </el-tag>
              </div>
            </template>
            
            <div class="overview-grid">
              <div class="overview-item">
                <div class="item-label">案件类型</div>
                <div class="item-value">{{ currentAnalysis.caseBasicInfo?.caseType }}</div>
              </div>
              <div class="overview-item">
                <div class="item-label">审理法院</div>
                <div class="item-value">{{ currentAnalysis.caseBasicInfo?.courtName }}</div>
              </div>
              <div class="overview-item">
                <div class="item-label">审判程序</div>
                <div class="item-value">{{ currentAnalysis.caseBasicInfo?.trialProcedure }}</div>
              </div>
              <div class="overview-item">
                <div class="item-label">判决日期</div>
                <div class="item-value">{{ formatDate(currentAnalysis.caseBasicInfo?.judgmentDate) }}</div>
              </div>
            </div>
          </el-card>
        </div>

        <!-- 当事人信息 -->
        <div class="parties-section">
          <el-card>
            <template #header>
              <span>当事人信息</span>
            </template>
            <div class="parties-grid">
              <div 
                v-for="party in currentAnalysis.partiesAnalysis" 
                :key="party.name"
                class="party-card"
              >
                <div class="party-header">
                  <div class="party-role" :class="getRoleClass(party.role)">
                    {{ party.role }}
                  </div>
                  <div class="party-type">{{ party.type }}</div>
                </div>
                <div class="party-name">{{ party.name }}</div>
                <div class="party-description">{{ party.description }}</div>
              </div>
            </div>
          </el-card>
        </div>

        <!-- 争议焦点 -->
        <div class="dispute-section">
          <el-card>
            <template #header>
              <span>争议焦点</span>
            </template>
            <div class="dispute-list">
              <div 
                v-for="(dispute, index) in currentAnalysis.disputePoints" 
                :key="index"
                class="dispute-item"
              >
                <div class="dispute-header">
                  <div class="dispute-index">{{ index + 1 }}</div>
                  <div class="dispute-title">{{ dispute.title }}</div>
                  <div class="dispute-importance">
                    <el-rate 
                      v-model="dispute.importance" 
                      :max="1" 
                      disabled 
                      show-score
                    />
                  </div>
                </div>
                <div class="dispute-description">{{ dispute.description }}</div>
                <div class="dispute-category">
                  <el-tag size="small">{{ dispute.category }}</el-tag>
                </div>
              </div>
            </div>
          </el-card>
        </div>

        <!-- 法官观点 -->
        <div class="judge-opinions-section">
          <el-card>
            <template #header>
              <span>法官观点</span>
            </template>
            <div class="opinions-list">
              <div 
                v-for="(opinion, index) in currentAnalysis.judgeOpinions" 
                :key="index"
                class="opinion-item"
              >
                <div class="opinion-header">
                  <div class="opinion-topic">{{ opinion.topic }}</div>
                  <div class="opinion-confidence">
                    置信度: {{ (opinion.confidence * 100).toFixed(1) }}%
                  </div>
                </div>
                <div class="opinion-content">{{ opinion.content }}</div>
                <div class="opinion-reasoning">
                  <strong>推理过程:</strong> {{ opinion.reasoning }}
                </div>
                <div class="opinion-conclusion">
                  <strong>结论:</strong> {{ opinion.conclusion }}
                </div>
              </div>
            </div>
          </el-card>
        </div>

        <!-- 法条引用 -->
        <div class="legal-references-section">
          <el-card>
            <template #header>
              <span>法条引用分析</span>
            </template>
            <div class="references-list">
              <div 
                v-for="(ref, index) in currentAnalysis.legalReferences" 
                :key="index"
                class="reference-item"
              >
                <div class="reference-header">
                  <div class="reference-article">{{ ref.articleNumber }}</div>
                  <div class="reference-type">{{ ref.applicationType }}</div>
                  <div class="reference-count">引用 {{ ref.citationCount }} 次</div>
                </div>
                <div class="reference-content">{{ ref.articleContent }}</div>
                <div class="reference-context">
                  <strong>引用上下文:</strong> {{ ref.citationContext }}
                </div>
                <div class="reference-interpretation">
                  <strong>法官解释:</strong> {{ ref.interpretation }}
                </div>
              </div>
            </div>
          </el-card>
        </div>

        <!-- 判决逻辑 -->
        <div class="judgment-logic-section">
          <el-card>
            <template #header>
              <span>判决逻辑分析</span>
            </template>
            <div class="logic-analysis">
              <div class="logic-structure">
                <div class="logic-item">
                  <div class="logic-label">大前提 (法律规范)</div>
                  <div class="logic-content">{{ currentAnalysis.judgmentLogic?.majorPremise }}</div>
                </div>
                <div class="logic-arrow">↓</div>
                <div class="logic-item">
                  <div class="logic-label">小前提 (案件事实)</div>
                  <div class="logic-content">{{ currentAnalysis.judgmentLogic?.minorPremise }}</div>
                </div>
                <div class="logic-arrow">↓</div>
                <div class="logic-item">
                  <div class="logic-label">结论 (判决结果)</div>
                  <div class="logic-content">{{ currentAnalysis.judgmentLogic?.conclusion }}</div>
                </div>
              </div>
              <div class="logic-meta">
                <div class="logic-type">逻辑类型: {{ currentAnalysis.judgmentLogic?.logicType }}</div>
                <div class="logic-strength">
                  逻辑强度: 
                  <el-progress 
                    :percentage="(currentAnalysis.judgmentLogic?.logicStrength * 100)" 
                    :stroke-width="8"
                    status="success"
                  />
                </div>
              </div>
            </div>
          </el-card>
        </div>

        <!-- 情感分析 -->
        <div class="emotion-analysis-section">
          <el-card>
            <template #header>
              <span>情感分析</span>
            </template>
            <div class="emotion-content">
              <div class="emotion-overview">
                <div class="emotion-tone">整体语调: {{ currentAnalysis.emotionalAnalysis?.overallTone }}</div>
              </div>
              <div class="emotion-scores">
                <div class="score-item">
                  <div class="score-label">客观性</div>
                  <el-progress 
                    :percentage="(currentAnalysis.emotionalAnalysis?.objectivity * 100)" 
                    color="#409EFF"
                  />
                </div>
                <div class="score-item">
                  <div class="score-label">严厉程度</div>
                  <el-progress 
                    :percentage="(currentAnalysis.emotionalAnalysis?.severity * 100)" 
                    color="#F56C6C"
                  />
                </div>
                <div class="score-item">
                  <div class="score-label">同理心</div>
                  <el-progress 
                    :percentage="(currentAnalysis.emotionalAnalysis?.empathy * 100)" 
                    color="#67C23A"
                  />
                </div>
              </div>
            </div>
          </el-card>
        </div>
      </div>

      <div v-else class="no-analysis">
        <el-empty description="请先上传并分析文书">
          <el-button type="primary" @click="activeTab = 'upload'">
            去上传文书
          </el-button>
        </el-empty>
      </div>
    </div>

    <!-- 法条标注 -->
    <div v-show="activeTab === 'annotation'" class="annotation-section">
      <div class="annotation-content">
        <div class="annotation-toolbar">
          <el-button @click="highlightReferences">高亮法条</el-button>
          <el-button @click="exportAnnotation">导出标注</el-button>
        </div>
        <div class="document-viewer" v-html="highlightedText"></div>
      </div>
    </div>

    <!-- 相似案例 -->
    <div v-show="activeTab === 'similar'" class="similar-section">
      <div class="similar-cases">
        <div 
          v-for="similar in similarCases" 
          :key="similar.caseId"
          class="similar-case-card"
        >
          <div class="case-header">
            <div class="case-title">{{ similar.caseTitle }}</div>
            <div class="similarity-score">
              相似度: {{ (similar.similarity * 100).toFixed(1) }}%
            </div>
          </div>
          <div class="similarity-reason">{{ similar.similarityReason }}</div>
          <div class="common-points">
            <div class="points-label">共同点:</div>
            <div class="points-list">
              <el-tag 
                v-for="point in similar.commonPoints" 
                :key="point"
                size="small"
                class="point-tag"
              >
                {{ point }}
              </el-tag>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 统计分析 -->
    <div v-show="activeTab === 'statistics'" class="statistics-section">
      <div class="stats-grid">
        <el-card class="stat-card">
          <div class="stat-number">{{ statistics.totalDocuments || 0 }}</div>
          <div class="stat-label">总文书数</div>
        </el-card>
        <el-card class="stat-card">
          <div class="stat-number">{{ statistics.analyzedDocuments || 0 }}</div>
          <div class="stat-label">已分析</div>
        </el-card>
        <el-card class="stat-card">
          <div class="stat-number">{{ (statistics.averageScore * 100).toFixed(1) || 0 }}%</div>
          <div class="stat-label">平均质量</div>
        </el-card>
        <el-card class="stat-card">
          <div class="stat-number">{{ statistics.totalReferences || 0 }}</div>
          <div class="stat-label">法条引用</div>
        </el-card>
      </div>
    </div>

    <!-- 上传对话框 -->
    <el-dialog
      v-model="showUploadDialog"
      title="上传裁判文书"
      width="600px"
    >
      <el-form :model="uploadForm" label-width="100px">
        <el-form-item label="关联案例">
          <el-select v-model="uploadForm.caseId" placeholder="选择关联案例" clearable>
            <el-option
              v-for="case in availableCases"
              :key="case.id"
              :label="case.title"
              :value="case.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="文书文件">
          <el-upload
            ref="dialogUploadRef"
            :auto-upload="false"
            :show-file-list="true"
            accept=".pdf,.doc,.docx,.txt"
          >
            <el-button>选择文件</el-button>
          </el-upload>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="showUploadDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmUpload">确认上传</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { TabsPaneContext } from 'element-plus'

// 响应式数据
const activeTab = ref('upload')
const showUploadDialog = ref(false)
const currentAnalysis = ref<any>(null)
const recentDocuments = ref<any[]>([])
const similarCases = ref<any[]>([])
const highlightedText = ref('')
const statistics = ref<any>({})
const availableCases = ref<any[]>([])

const uploadForm = reactive({
  caseId: null
})

const uploadUrl = '/api/judgment-analysis/upload'

// 方法
const handleTabClick = (tab: TabsPaneContext) => {
  console.log('切换标签:', tab.name)
}

const beforeUpload = (file: File) => {
  const isValidFormat = ['pdf', 'doc', 'docx', 'txt'].includes(
    file.name.split('.').pop()?.toLowerCase() || ''
  )
  
  if (!isValidFormat) {
    ElMessage.error('只支持 PDF、DOC、DOCX、TXT 格式的文件')
    return false
  }
  
  const isLt50M = file.size / 1024 / 1024 < 50
  if (!isLt50M) {
    ElMessage.error('文件大小不能超过 50MB')
    return false
  }
  
  return true
}

const handleUploadSuccess = (response: any) => {
  ElMessage.success('文书上传成功，正在进行智能分析')
  loadRecentDocuments()
}

const handleUploadError = (error: any) => {
  ElMessage.error('文书上传失败，请重试')
  console.error('上传错误:', error)
}

const analyzeDocument = async (documentId: number) => {
  try {
    // 调用分析接口
    const response = await fetch(`/api/judgment-analysis/analyze/${documentId}`)
    const result = await response.json()
    
    if (result.success) {
      currentAnalysis.value = result.data
      activeTab.value = 'analysis'
      ElMessage.success('文书分析完成')
    } else {
      ElMessage.error('分析失败: ' + result.message)
    }
  } catch (error) {
    ElMessage.error('分析请求失败')
    console.error('分析错误:', error)
  }
}

const viewAnalysis = (documentId: number) => {
  // 查看已有的分析结果
  analyzeDocument(documentId)
}

const deleteDocument = async (documentId: number) => {
  try {
    await ElMessageBox.confirm('确定要删除这个文书吗？', '确认删除', {
      type: 'warning'
    })
    
    // 调用删除接口
    ElMessage.success('文书删除成功')
    loadRecentDocuments()
  } catch (error) {
    // 用户取消删除
  }
}

const confirmUpload = () => {
  // 确认上传逻辑
  showUploadDialog.value = false
}

const highlightReferences = () => {
  // 高亮法条引用
  if (currentAnalysis.value?.legalReferences) {
    // 模拟高亮文本
    highlightedText.value = '这是高亮后的文书内容...'
  }
}

const exportAnnotation = () => {
  ElMessage.success('标注导出成功')
}

const loadRecentDocuments = () => {
  // 加载最近的文书
  recentDocuments.value = [
    {
      id: 1,
      title: '张某与李某合同纠纷案',
      caseNumber: '(2023)京01民初123号',
      courtName: '北京市第一中级人民法院',
      status: 'PARSED',
      uploadTime: new Date()
    }
  ]
}

const loadStatistics = () => {
  // 加载统计数据
  statistics.value = {
    totalDocuments: 156,
    analyzedDocuments: 142,
    averageScore: 0.85,
    totalReferences: 1248
  }
}

// 辅助方法
const getStatusType = (status: string) => {
  const typeMap: Record<string, string> = {
    'RAW': 'info',
    'PARSING': 'warning',
    'PARSED': 'success',
    'REVIEWED': 'success',
    'PUBLISHED': 'success'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status: string) => {
  const textMap: Record<string, string> = {
    'RAW': '待处理',
    'PARSING': '解析中',
    'PARSED': '已解析',
    'REVIEWED': '已审核',
    'PUBLISHED': '已发布'
  }
  return textMap[status] || '未知'
}

const getRoleClass = (role: string) => {
  const classMap: Record<string, string> = {
    '原告': 'plaintiff',
    '被告': 'defendant',
    '第三人': 'third-party'
  }
  return classMap[role] || 'other'
}

const formatTime = (time: Date) => {
  return new Date(time).toLocaleString()
}

const formatDate = (date: string) => {
  return date ? new Date(date).toLocaleDateString() : ''
}

// 生命周期
onMounted(() => {
  loadRecentDocuments()
  loadStatistics()
})
</script>

<style scoped lang="scss">
.judgment-analysis {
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

  .function-nav {
    margin-bottom: 30px;
    background: white;
    border-radius: 12px;
    padding: 20px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  }

  .upload-section {
    .upload-area {
      margin-bottom: 30px;

      .document-upload {
        .upload-content {
          padding: 40px;
          text-align: center;

          .upload-icon {
            font-size: 48px;
            color: #409EFF;
            margin-bottom: 16px;
          }

          .upload-title {
            font-size: 18px;
            color: #303133;
            margin: 0 0 8px 0;
          }

          .upload-hint {
            color: #909399;
            margin: 0;
          }
        }
      }
    }

    .upload-history {
      background: white;
      border-radius: 12px;
      padding: 20px;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);

      h3 {
        margin: 0 0 20px 0;
        color: #1e3a8a;
      }

      .document-title {
        display: flex;
        align-items: center;
        gap: 8px;
      }
    }
  }

  .analysis-section {
    .analysis-content {
      display: flex;
      flex-direction: column;
      gap: 20px;

      .analysis-overview {
        .overview-card {
          .card-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
          }

          .overview-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
            gap: 20px;

            .overview-item {
              .item-label {
                color: #6b7280;
                font-size: 14px;
                margin-bottom: 4px;
              }

              .item-value {
                font-size: 16px;
                font-weight: 600;
                color: #1f2937;
              }
            }
          }
        }
      }

      .parties-section {
        .parties-grid {
          display: grid;
          grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
          gap: 16px;

          .party-card {
            border: 1px solid #e5e7eb;
            border-radius: 8px;
            padding: 16px;
            background: #f9fafb;

            .party-header {
              display: flex;
              justify-content: space-between;
              align-items: center;
              margin-bottom: 8px;

              .party-role {
                padding: 4px 8px;
                border-radius: 4px;
                font-size: 12px;
                font-weight: 600;

                &.plaintiff {
                  background: #dbeafe;
                  color: #1e40af;
                }

                &.defendant {
                  background: #fee2e2;
                  color: #dc2626;
                }

                &.third-party {
                  background: #f3e8ff;
                  color: #7c3aed;
                }
              }

              .party-type {
                font-size: 12px;
                color: #6b7280;
              }
            }

            .party-name {
              font-size: 16px;
              font-weight: 600;
              margin-bottom: 8px;
            }

            .party-description {
              font-size: 14px;
              color: #6b7280;
            }
          }
        }
      }

      .dispute-section {
        .dispute-list {
          display: flex;
          flex-direction: column;
          gap: 16px;

          .dispute-item {
            border: 1px solid #e5e7eb;
            border-radius: 8px;
            padding: 16px;

            .dispute-header {
              display: flex;
              align-items: center;
              gap: 12px;
              margin-bottom: 8px;

              .dispute-index {
                width: 24px;
                height: 24px;
                border-radius: 50%;
                background: #3b82f6;
                color: white;
                display: flex;
                align-items: center;
                justify-content: center;
                font-size: 12px;
                font-weight: 600;
              }

              .dispute-title {
                flex: 1;
                font-weight: 600;
              }
            }

            .dispute-description {
              margin-bottom: 8px;
              color: #4b5563;
            }
          }
        }
      }

      .judge-opinions-section {
        .opinions-list {
          display: flex;
          flex-direction: column;
          gap: 16px;

          .opinion-item {
            border: 1px solid #e5e7eb;
            border-radius: 8px;
            padding: 16px;
            background: #fefefe;

            .opinion-header {
              display: flex;
              justify-content: space-between;
              align-items: center;
              margin-bottom: 12px;

              .opinion-topic {
                font-weight: 600;
                color: #1f2937;
              }

              .opinion-confidence {
                font-size: 12px;
                color: #059669;
              }
            }

            .opinion-content {
              margin-bottom: 12px;
              line-height: 1.6;
            }

            .opinion-reasoning,
            .opinion-conclusion {
              margin-bottom: 8px;
              font-size: 14px;
              color: #4b5563;
            }
          }
        }
      }

      .legal-references-section {
        .references-list {
          display: flex;
          flex-direction: column;
          gap: 16px;

          .reference-item {
            border: 1px solid #e5e7eb;
            border-radius: 8px;
            padding: 16px;
            background: #f8fafc;

            .reference-header {
              display: flex;
              align-items: center;
              gap: 12px;
              margin-bottom: 12px;

              .reference-article {
                font-weight: 600;
                color: #1e40af;
              }

              .reference-type {
                padding: 2px 6px;
                background: #dbeafe;
                color: #1e40af;
                border-radius: 4px;
                font-size: 12px;
              }

              .reference-count {
                font-size: 12px;
                color: #6b7280;
              }
            }

            .reference-content {
              margin-bottom: 8px;
              padding: 8px;
              background: #f1f5f9;
              border-radius: 4px;
              font-size: 14px;
            }

            .reference-context,
            .reference-interpretation {
              margin-bottom: 8px;
              font-size: 14px;
              color: #4b5563;
            }
          }
        }
      }

      .judgment-logic-section {
        .logic-analysis {
          .logic-structure {
            display: flex;
            flex-direction: column;
            align-items: center;
            gap: 16px;
            margin-bottom: 20px;

            .logic-item {
              width: 100%;
              max-width: 600px;
              border: 2px solid #e5e7eb;
              border-radius: 8px;
              padding: 16px;
              text-align: center;

              .logic-label {
                font-weight: 600;
                color: #1e40af;
                margin-bottom: 8px;
              }

              .logic-content {
                color: #4b5563;
                line-height: 1.6;
              }
            }

            .logic-arrow {
              font-size: 24px;
              color: #3b82f6;
              font-weight: bold;
            }
          }

          .logic-meta {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 16px;
            background: #f8fafc;
            border-radius: 8px;

            .logic-type {
              font-weight: 600;
              color: #1f2937;
            }

            .logic-strength {
              display: flex;
              align-items: center;
              gap: 12px;
              min-width: 200px;
            }
          }
        }
      }

      .emotion-analysis-section {
        .emotion-content {
          .emotion-overview {
            margin-bottom: 20px;
            text-align: center;

            .emotion-tone {
              font-size: 18px;
              font-weight: 600;
              color: #1f2937;
            }
          }

          .emotion-scores {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
            gap: 20px;

            .score-item {
              .score-label {
                margin-bottom: 8px;
                font-weight: 600;
                color: #4b5563;
              }
            }
          }
        }
      }
    }

    .no-analysis {
      text-align: center;
      padding: 60px 20px;
      background: white;
      border-radius: 12px;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    }
  }

  .annotation-section {
    .annotation-content {
      background: white;
      border-radius: 12px;
      padding: 20px;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);

      .annotation-toolbar {
        margin-bottom: 20px;
        display: flex;
        gap: 12px;
      }

      .document-viewer {
        border: 1px solid #e5e7eb;
        border-radius: 8px;
        padding: 20px;
        background: #fefefe;
        min-height: 400px;
        line-height: 1.8;
      }
    }
  }

  .similar-section {
    .similar-cases {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
      gap: 20px;

      .similar-case-card {
        background: white;
        border-radius: 12px;
        padding: 20px;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);

        .case-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 12px;

          .case-title {
            font-weight: 600;
            color: #1f2937;
          }

          .similarity-score {
            color: #059669;
            font-weight: 600;
          }
        }

        .similarity-reason {
          margin-bottom: 12px;
          color: #6b7280;
        }

        .common-points {
          .points-label {
            font-weight: 600;
            margin-bottom: 8px;
          }

          .points-list {
            display: flex;
            flex-wrap: wrap;
            gap: 8px;

            .point-tag {
              margin: 0;
            }
          }
        }
      }
    }
  }

  .statistics-section {
    .stats-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
      gap: 20px;

      .stat-card {
        text-align: center;
        padding: 30px 20px;

        .stat-number {
          font-size: 36px;
          font-weight: bold;
          color: #1e40af;
          margin-bottom: 8px;
        }

        .stat-label {
          color: #6b7280;
          font-size: 14px;
        }
      }
    }
  }
}
</style>