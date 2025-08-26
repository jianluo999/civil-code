<template>
  <div class="legal-service-page">
    <div class="page-header">
      <h1 class="page-title">法律服务管理</h1>
      <p class="page-description">诉讼模拟与文书生成，如律师的智能助手</p>
    </div>

    <div class="page-content">
      <el-tabs v-model="activeTab" class="legal-tabs">
        <!-- 诉讼模拟管理 -->
        <el-tab-pane label="诉讼模拟" name="litigation">
          <div class="tab-content">
            <div class="toolbar">
              <el-input
                v-model="searchKeyword"
                placeholder="搜索诉讼案例..."
                style="width: 300px"
                clearable
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="selectedCaseType" placeholder="案件类型" clearable>
                <el-option label="全部类型" value="" />
                <el-option label="民事诉讼" value="CIVIL" />
                <el-option label="刑事诉讼" value="CRIMINAL" />
                <el-option label="行政诉讼" value="ADMINISTRATIVE" />
              </el-select>
              <el-select v-model="selectedStatus" placeholder="案件状态" clearable>
                <el-option label="全部状态" value="" />
                <el-option label="准备中" value="PREPARING" />
                <el-option label="进行中" value="IN_PROGRESS" />
                <el-option label="已完成" value="COMPLETED" />
                <el-option label="已暂停" value="PAUSED" />
              </el-select>
              <el-button type="primary" @click="searchLitigations">搜索</el-button>
              <el-button type="success" @click="createLitigation">创建诉讼模拟</el-button>
            </div>

            <el-table :data="litigations" style="width: 100%" v-loading="litigationsLoading">
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="title" label="案件标题" min-width="200" />
              <el-table-column prop="caseType" label="案件类型" width="120">
                <template #default="scope">
                  <el-tag :type="getCaseTypeColor(scope.row.caseType)">
                    {{ getCaseTypeName(scope.row.caseType) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="plaintiff" label="原告" width="120" />
              <el-table-column prop="defendant" label="被告" width="120" />
              <el-table-column prop="currentStage" label="当前阶段" width="120">
                <template #default="scope">
                  <el-tag type="primary">{{ getStageText(scope.row.currentStage) }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="participantCount" label="参与人数" width="100" />
              <el-table-column prop="status" label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="getStatusColor(scope.row.status)">
                    {{ getStatusText(scope.row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createdAt" label="创建时间" width="180" />
              <el-table-column label="操作" width="280">
                <template #default="scope">
                  <el-button size="small" @click="viewLitigation(scope.row)">查看</el-button>
                  <el-button size="small" type="primary" @click="enterSimulation(scope.row)">进入模拟</el-button>
                  <el-button size="small" type="warning" @click="manageProcess(scope.row)">流程管理</el-button>
                  <el-button size="small" type="danger" @click="deleteLitigation(scope.row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>

            <div class="pagination-container">
              <el-pagination
                v-model:current-page="currentPage"
                v-model:page-size="pageSize"
                :page-sizes="[10, 20, 50]"
                :total="totalLitigations"
                layout="total, sizes, prev, pager, next, jumper"
                @size-change="handleSizeChange"
                @current-change="handleCurrentChange"
              />
            </div>
          </div>
        </el-tab-pane>

        <!-- 文书生成 -->
        <el-tab-pane label="文书生成" name="documents">
          <div class="tab-content">
            <div class="document-tools">
              <el-row :gutter="20">
                <el-col :span="6">
                  <el-card class="tool-card" @click="generateDocument('complaint')">
                    <div class="tool-content">
                      <div class="tool-icon">
                        <el-icon><Document /></el-icon>
                      </div>
                      <div class="tool-info">
                        <h3>起诉状</h3>
                        <p>自动生成民事起诉状</p>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="6">
                  <el-card class="tool-card" @click="generateDocument('answer')">
                    <div class="tool-content">
                      <div class="tool-icon">
                        <el-icon><EditPen /></el-icon>
                      </div>
                      <div class="tool-info">
                        <h3>答辩状</h3>
                        <p>自动生成答辩状</p>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="6">
                  <el-card class="tool-card" @click="generateDocument('evidence')">
                    <div class="tool-content">
                      <div class="tool-icon">
                        <el-icon><Files /></el-icon>
                      </div>
                      <div class="tool-info">
                        <h3>证据清单</h3>
                        <p>自动生成证据清单</p>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="6">
                  <el-card class="tool-card" @click="generateDocument('contract')">
                    <div class="tool-content">
                      <div class="tool-icon">
                        <el-icon><Notebook /></el-icon>
                      </div>
                      <div class="tool-info">
                        <h3>合同模板</h3>
                        <p>生成各类合同模板</p>
                      </div>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
            </div>

            <el-card class="document-history">
              <template #header>
                <div class="card-header">
                  <span>文书生成历史</span>
                  <el-button type="primary" size="small" @click="refreshDocuments">刷新</el-button>
                </div>
              </template>
              <el-table :data="documents" style="width: 100%">
                <el-table-column prop="id" label="ID" width="80" />
                <el-table-column prop="title" label="文书标题" />
                <el-table-column prop="type" label="文书类型" width="120">
                  <template #default="scope">
                    <el-tag :type="getDocumentTypeColor(scope.row.type)">
                      {{ getDocumentTypeName(scope.row.type) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="creator" label="创建者" width="120" />
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="scope.row.status === 'COMPLETED' ? 'success' : 'warning'">
                      {{ scope.row.status === 'COMPLETED' ? '已完成' : '生成中' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="createdAt" label="生成时间" width="180" />
                <el-table-column label="操作" width="250">
                  <template #default="scope">
                    <el-button size="small" @click="previewDocument(scope.row)">预览</el-button>
                    <el-button size="small" type="primary" @click="downloadDocument(scope.row)">下载</el-button>
                    <el-button size="small" type="warning" @click="editDocument(scope.row)">编辑</el-button>
                    <el-button size="small" type="danger" @click="deleteDocument(scope.row)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </div>
        </el-tab-pane>

        <!-- 流程管理 -->
        <el-tab-pane label="流程管理" name="process">
          <div class="tab-content">
            <div class="process-overview">
              <el-row :gutter="20">
                <el-col :span="6">
                  <el-card class="process-card">
                    <div class="process-content">
                      <div class="process-icon">
                        <el-icon><Operation /></el-icon>
                      </div>
                      <div class="process-info">
                        <div class="process-value">{{ processStats.totalProcesses }}</div>
                        <div class="process-label">总流程数</div>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="6">
                  <el-card class="process-card">
                    <div class="process-content">
                      <div class="process-icon">
                        <el-icon><Clock /></el-icon>
                      </div>
                      <div class="process-info">
                        <div class="process-value">{{ processStats.activeProcesses }}</div>
                        <div class="process-label">进行中流程</div>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="6">
                  <el-card class="process-card">
                    <div class="process-content">
                      <div class="process-icon">
                        <el-icon><Check /></el-icon>
                      </div>
                      <div class="process-info">
                        <div class="process-value">{{ processStats.completedProcesses }}</div>
                        <div class="process-label">已完成流程</div>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="6">
                  <el-card class="process-card">
                    <div class="process-content">
                      <div class="process-icon">
                        <el-icon><TrendCharts /></el-icon>
                      </div>
                      <div class="process-info">
                        <div class="process-value">{{ processStats.avgDuration }}</div>
                        <div class="process-label">平均时长</div>
                      </div>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
            </div>

            <el-card class="process-templates">
              <template #header>
                <div class="card-header">
                  <span>流程模板管理</span>
                  <el-button type="primary" size="small" @click="createProcessTemplate">创建模板</el-button>
                </div>
              </template>
              <el-table :data="processTemplates" style="width: 100%">
                <el-table-column prop="id" label="ID" width="80" />
                <el-table-column prop="name" label="模板名称" />
                <el-table-column prop="description" label="描述" />
                <el-table-column prop="stageCount" label="阶段数" width="100" />
                <el-table-column prop="usageCount" label="使用次数" width="100" />
                <el-table-column prop="avgDuration" label="平均时长" width="120" />
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="scope.row.status === 'ACTIVE' ? 'success' : 'warning'">
                      {{ scope.row.status === 'ACTIVE' ? '激活' : '草稿' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="200">
                  <template #default="scope">
                    <el-button size="small" @click="viewTemplate(scope.row)">查看</el-button>
                    <el-button size="small" type="primary" @click="editTemplate(scope.row)">编辑</el-button>
                    <el-button size="small" type="danger" @click="deleteTemplate(scope.row)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </div>
        </el-tab-pane>

        <!-- 统计报告 -->
        <el-tab-pane label="统计报告" name="statistics">
          <div class="tab-content">
            <div class="stats-overview">
              <el-row :gutter="20">
                <el-col :span="6">
                  <el-card class="stat-card">
                    <div class="stat-content">
                      <div class="stat-icon">
                        <el-icon><Scale /></el-icon>
                      </div>
                      <div class="stat-info">
                        <div class="stat-value">{{ legalStats.totalCases }}</div>
                        <div class="stat-label">总案件数</div>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="6">
                  <el-card class="stat-card">
                    <div class="stat-content">
                      <div class="stat-icon">
                        <el-icon><Document /></el-icon>
                      </div>
                      <div class="stat-info">
                        <div class="stat-value">{{ legalStats.totalDocuments }}</div>
                        <div class="stat-label">生成文书数</div>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="6">
                  <el-card class="stat-card">
                    <div class="stat-content">
                      <div class="stat-icon">
                        <el-icon><User /></el-icon>
                      </div>
                      <div class="stat-info">
                        <div class="stat-value">{{ legalStats.activeUsers }}</div>
                        <div class="stat-label">活跃用户</div>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="6">
                  <el-card class="stat-card">
                    <div class="stat-content">
                      <div class="stat-icon">
                        <el-icon><Trophy /></el-icon>
                      </div>
                      <div class="stat-info">
                        <div class="stat-value">{{ legalStats.successRate }}%</div>
                        <div class="stat-label">成功率</div>
                      </div>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
            </div>

            <div class="charts-container">
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-card>
                    <template #header>
                      <div class="chart-header">
                        <span>案件类型分布</span>
                      </div>
                    </template>
                    <div class="chart-wrapper">
                      <div ref="caseTypeChart" style="width: 100%; height: 300px;"></div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="12">
                  <el-card>
                    <template #header>
                      <div class="chart-header">
                        <span>月度服务趋势</span>
                      </div>
                    </template>
                    <div class="chart-wrapper">
                      <div ref="serviceTrendChart" style="width: 100%; height: 300px;"></div>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 诉讼详情对话框 -->
    <el-dialog v-model="litigationDetailVisible" title="诉讼案件详情" width="800px">
      <div v-if="selectedLitigation" class="litigation-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="案件标题">{{ selectedLitigation.title }}</el-descriptions-item>
          <el-descriptions-item label="案件类型">{{ getCaseTypeName(selectedLitigation.caseType) }}</el-descriptions-item>
          <el-descriptions-item label="原告">{{ selectedLitigation.plaintiff }}</el-descriptions-item>
          <el-descriptions-item label="被告">{{ selectedLitigation.defendant }}</el-descriptions-item>
          <el-descriptions-item label="当前阶段">{{ getStageText(selectedLitigation.currentStage) }}</el-descriptions-item>
          <el-descriptions-item label="参与人数">{{ selectedLitigation.participantCount }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ getStatusText(selectedLitigation.status) }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ selectedLitigation.createdAt }}</el-descriptions-item>
        </el-descriptions>
        <div class="litigation-description">
          <h4>案件描述：</h4>
          <p>{{ selectedLitigation.description || '案件详细描述...' }}</p>
        </div>
      </div>
    </el-dialog>

    <!-- 文书生成对话框 -->
    <el-dialog v-model="documentGenerateVisible" title="文书生成" width="600px">
      <el-form :model="documentForm" label-width="100px">
        <el-form-item label="文书类型">
          <el-select v-model="documentForm.type" placeholder="请选择文书类型">
            <el-option label="起诉状" value="complaint" />
            <el-option label="答辩状" value="answer" />
            <el-option label="证据清单" value="evidence" />
            <el-option label="合同模板" value="contract" />
          </el-select>
        </el-form-item>
        <el-form-item label="文书标题">
          <el-input v-model="documentForm.title" placeholder="请输入文书标题" />
        </el-form-item>
        <el-form-item label="相关案件">
          <el-select v-model="documentForm.caseId" placeholder="请选择相关案件" clearable>
            <el-option
              v-for="litigation in litigations"
              :key="litigation.id"
              :label="litigation.title"
              :value="litigation.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="documentForm.notes"
            type="textarea"
            :rows="3"
            placeholder="请输入备注信息"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="documentGenerateVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmGenerateDocument">生成文书</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>