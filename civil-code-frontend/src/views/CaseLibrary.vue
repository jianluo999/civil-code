<template>
  <div class="case-library-page">
    <div class="page-header">
      <h1 class="page-title">案例服务管理</h1>
      <p class="page-description">智能案例分析与判决书管理，如法官的智慧宝库</p>
    </div>

    <div class="page-content">
      <el-tabs v-model="activeTab" class="case-tabs">
        <!-- 案例管理 -->
        <el-tab-pane label="案例管理" name="cases">
          <div class="tab-content">
            <div class="toolbar">
              <el-input
                v-model="searchKeyword"
                placeholder="搜索案例..."
                style="width: 300px"
                clearable
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="selectedCaseType" placeholder="案例类型" clearable>
                <el-option label="全部类型" value="" />
                <el-option label="合同纠纷" value="CONTRACT" />
                <el-option label="物权纠纷" value="PROPERTY" />
                <el-option label="人格权纠纷" value="PERSONALITY" />
                <el-option label="婚姻家庭" value="FAMILY" />
                <el-option label="侵权责任" value="TORT" />
              </el-select>
              <el-select v-model="selectedDifficulty" placeholder="难度等级" clearable>
                <el-option label="全部难度" value="" />
                <el-option label="初级" value="1" />
                <el-option label="中级" value="2" />
                <el-option label="高级" value="3" />
                <el-option label="专家" value="4" />
              </el-select>
              <el-button type="primary" @click="searchCases">搜索</el-button>
              <el-button type="success" @click="createCase">新增案例</el-button>
              <el-button type="info" @click="importCases">批量导入</el-button>
            </div>

            <el-table :data="cases" style="width: 100%" v-loading="casesLoading">
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="title" label="案例标题" min-width="200" />
              <el-table-column prop="caseType" label="类型" width="120">
                <template #default="scope">
                  <el-tag :type="getCaseTypeColor(scope.row.caseType)">
                    {{ getCaseTypeName(scope.row.caseType) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="difficulty" label="难度" width="120">
                <template #default="scope">
                  <el-rate v-model="scope.row.difficulty" disabled show-score />
                </template>
              </el-table-column>
              <el-table-column prop="court" label="审理法院" width="150" />
              <el-table-column prop="caseDate" label="案例日期" width="120" />
              <el-table-column prop="viewCount" label="浏览量" width="100" />
              <el-table-column prop="status" label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="scope.row.status === 'PUBLISHED' ? 'success' : 'warning'">
                    {{ scope.row.status === 'PUBLISHED' ? '已发布' : '草稿' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="280">
                <template #default="scope">
                  <el-button size="small" @click="viewCase(scope.row)">查看</el-button>
                  <el-button size="small" type="primary" @click="editCase(scope.row)">编辑</el-button>
                  <el-button size="small" type="warning" @click="analyzeCase(scope.row)">分析</el-button>
                  <el-button size="small" type="info" @click="generateSummary(scope.row)">摘要</el-button>
                  <el-button size="small" type="danger" @click="deleteCase(scope.row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>

            <div class="pagination-container">
              <el-pagination
                v-model:current-page="currentPage"
                v-model:page-size="pageSize"
                :page-sizes="[10, 20, 50]"
                :total="totalCases"
                layout="total, sizes, prev, pager, next, jumper"
                @size-change="handleSizeChange"
                @current-change="handleCurrentChange"
              />
            </div>
          </div>
        </el-tab-pane>

        <!-- 智能分析 -->
        <el-tab-pane label="智能分析" name="analysis">
          <div class="tab-content">
            <div class="analysis-tools">
              <el-row :gutter="20">
                <el-col :span="8">
                  <el-card class="tool-card">
                    <div class="tool-content">
                      <div class="tool-icon">
                        <el-icon><DataAnalysis /></el-icon>
                      </div>
                      <div class="tool-info">
                        <h3>案例要素提取</h3>
                        <p>自动提取案例中的关键法律要素</p>
                        <el-button type="primary" size="small" @click="extractElements">开始提取</el-button>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="8">
                  <el-card class="tool-card">
                    <div class="tool-content">
                      <div class="tool-icon">
                        <el-icon><TrendCharts /></el-icon>
                      </div>
                      <div class="tool-info">
                        <h3>相似案例匹配</h3>
                        <p>基于AI算法匹配相似案例</p>
                        <el-button type="primary" size="small" @click="matchSimilarCases">开始匹配</el-button>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="8">
                  <el-card class="tool-card">
                    <div class="tool-content">
                      <div class="tool-icon">
                        <el-icon><Document /></el-icon>
                      </div>
                      <div class="tool-info">
                        <h3>判决预测</h3>
                        <p>基于历史数据预测判决结果</p>
                        <el-button type="primary" size="small" @click="predictJudgment">开始预测</el-button>
                      </div>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
            </div>

            <el-card class="analysis-results">
              <template #header>
                <div class="card-header">
                  <span>分析结果</span>
                  <el-button type="primary" size="small" @click="exportAnalysis">导出分析</el-button>
                </div>
              </template>
              <div class="results-content">
                <el-empty v-if="!analysisResults.length" description="暂无分析结果" />
                <div v-else>
                  <div v-for="result in analysisResults" :key="result.id" class="result-item">
                    <div class="result-header">
                      <h4>{{ result.title }}</h4>
                      <el-tag :type="result.type === 'SUCCESS' ? 'success' : 'warning'">
                        {{ result.type === 'SUCCESS' ? '成功' : '处理中' }}
                      </el-tag>
                    </div>
                    <div class="result-content">
                      <p>{{ result.content }}</p>
                    </div>
                    <div class="result-actions">
                      <el-button size="small" @click="viewAnalysisDetail(result)">查看详情</el-button>
                      <el-button size="small" type="primary" @click="applyAnalysis(result)">应用结果</el-button>
                    </div>
                  </div>
                </div>
              </div>
            </el-card>
          </div>
        </el-tab-pane>

        <!-- 判决书管理 -->
        <el-tab-pane label="判决书管理" name="judgments">
          <div class="tab-content">
            <div class="toolbar">
              <el-input
                v-model="judgmentSearchKeyword"
                placeholder="搜索判决书..."
                style="width: 300px"
                clearable
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="selectedJudgmentType" placeholder="判决类型" clearable>
                <el-option label="全部类型" value="" />
                <el-option label="民事判决书" value="CIVIL" />
                <el-option label="刑事判决书" value="CRIMINAL" />
                <el-option label="行政判决书" value="ADMINISTRATIVE" />
              </el-select>
              <el-date-picker
                v-model="judgmentDateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
              />
              <el-button type="primary" @click="searchJudgments">搜索</el-button>
              <el-button type="success" @click="uploadJudgment">上传判决书</el-button>
            </div>

            <el-table :data="judgments" style="width: 100%" v-loading="judgmentsLoading">
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="caseNumber" label="案件编号" width="150" />
              <el-table-column prop="title" label="案件名称" min-width="200" />
              <el-table-column prop="court" label="审理法院" width="150" />
              <el-table-column prop="judge" label="审判长" width="120" />
              <el-table-column prop="judgmentDate" label="判决日期" width="120" />
              <el-table-column prop="type" label="类型" width="120">
                <template #default="scope">
                  <el-tag :type="getJudgmentTypeColor(scope.row.type)">
                    {{ getJudgmentTypeName(scope.row.type) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="scope.row.status === 'PROCESSED' ? 'success' : 'warning'">
                    {{ scope.row.status === 'PROCESSED' ? '已处理' : '处理中' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="250">
                <template #default="scope">
                  <el-button size="small" @click="viewJudgment(scope.row)">查看</el-button>
                  <el-button size="small" type="primary" @click="parseJudgment(scope.row)">解析</el-button>
                  <el-button size="small" type="warning" @click="extractKeywords(scope.row)">提取关键词</el-button>
                  <el-button size="small" type="danger" @click="deleteJudgment(scope.row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>

            <div class="pagination-container">
              <el-pagination
                v-model:current-page="judgmentCurrentPage"
                v-model:page-size="judgmentPageSize"
                :page-sizes="[10, 20, 50]"
                :total="totalJudgments"
                layout="total, sizes, prev, pager, next, jumper"
                @size-change="handleJudgmentSizeChange"
                @current-change="handleJudgmentCurrentChange"
              />
            </div>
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
                        <el-icon><Files /></el-icon>
                      </div>
                      <div class="stat-info">
                        <div class="stat-value">{{ caseStats.totalCases }}</div>
                        <div class="stat-label">总案例数</div>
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
                        <div class="stat-value">{{ caseStats.totalJudgments }}</div>
                        <div class="stat-label">判决书数量</div>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="6">
                  <el-card class="stat-card">
                    <div class="stat-content">
                      <div class="stat-icon">
                        <el-icon><View /></el-icon>
                      </div>
                      <div class="stat-info">
                        <div class="stat-value">{{ caseStats.totalViews }}</div>
                        <div class="stat-label">总浏览量</div>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="6">
                  <el-card class="stat-card">
                    <div class="stat-content">
                      <div class="stat-icon">
                        <el-icon><TrendCharts /></el-icon>
                      </div>
                      <div class="stat-info">
                        <div class="stat-value">{{ caseStats.analysisCount }}</div>
                        <div class="stat-label">分析次数</div>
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
                        <span>案例类型分布</span>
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
                        <span>月度案例增长</span>
                      </div>
                    </template>
                    <div class="chart-wrapper">
                      <div ref="caseGrowthChart" style="width: 100%; height: 300px;"></div>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 案例详情对话框 -->
    <el-dialog v-model="caseDetailVisible" title="案例详情" width="800px">
      <div v-if="selectedCase" class="case-detail">
        <h3>{{ selectedCase.title }}</h3>
        <div class="case-meta">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="案例类型">{{ getCaseTypeName(selectedCase.caseType) }}</el-descriptions-item>
            <el-descriptions-item label="难度等级">{{ selectedCase.difficulty }}星</el-descriptions-item>
            <el-descriptions-item label="审理法院">{{ selectedCase.court }}</el-descriptions-item>
            <el-descriptions-item label="案例日期">{{ selectedCase.caseDate }}</el-descriptions-item>
            <el-descriptions-item label="浏览量">{{ selectedCase.viewCount }}</el-descriptions-item>
            <el-descriptions-item label="状态">{{ selectedCase.status === 'PUBLISHED' ? '已发布' : '草稿' }}</el-descriptions-item>
          </el-descriptions>
        </div>
        <div class="case-content">
          <h4>案例内容：</h4>
          <p>{{ selectedCase.content || '案例内容详情...' }}</p>
        </div>
      </div>
    </el-dialog>
  </div>
</template>