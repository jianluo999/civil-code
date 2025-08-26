<template>
  <div class="learning-tracker-page">
    <div class="page-header">
      <h1 class="page-title">学习服务管理</h1>
      <p class="page-description">学习进度跟踪与统计分析，如学者的成长足迹</p>
    </div>

    <div class="page-content">
      <el-tabs v-model="activeTab" class="learning-tabs">
        <!-- 学习记录管理 -->
        <el-tab-pane label="学习记录" name="records">
          <div class="tab-content">
            <div class="toolbar">
              <el-input
                v-model="searchKeyword"
                placeholder="搜索学习记录..."
                style="width: 300px"
                clearable
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="selectedUserId" placeholder="选择用户" clearable filterable>
                <el-option
                  v-for="user in users"
                  :key="user.id"
                  :label="user.nickname"
                  :value="user.id"
                />
              </el-select>
              <el-select v-model="selectedContentType" placeholder="内容类型" clearable>
                <el-option label="全部类型" value="" />
                <el-option label="场景体验" value="SCENARIO" />
                <el-option label="案例学习" value="CASE" />
                <el-option label="法条学习" value="LAW" />
                <el-option label="测试练习" value="TEST" />
              </el-select>
              <el-date-picker
                v-model="dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
              />
              <el-button type="primary" @click="searchRecords">搜索</el-button>
              <el-button type="success" @click="exportRecords">导出记录</el-button>
            </div>

            <el-table :data="learningRecords" style="width: 100%" v-loading="recordsLoading">
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="userNickname" label="用户" width="120" />
              <el-table-column prop="contentTitle" label="学习内容" min-width="200" />
              <el-table-column prop="contentType" label="内容类型" width="120">
                <template #default="scope">
                  <el-tag :type="getContentTypeColor(scope.row.contentType)">
                    {{ getContentTypeName(scope.row.contentType) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="progress" label="进度" width="120">
                <template #default="scope">
                  <el-progress :percentage="scope.row.progress" :color="getProgressColor(scope.row.progress)" />
                </template>
              </el-table-column>
              <el-table-column prop="score" label="得分" width="100">
                <template #default="scope">
                  <el-tag :type="getScoreColor(scope.row.score)">
                    {{ scope.row.score || '--' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="timeSpent" label="学习时长" width="120" />
              <el-table-column prop="status" label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="getStatusColor(scope.row.status)">
                    {{ getStatusName(scope.row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createdAt" label="开始时间" width="180" />
              <el-table-column label="操作" width="200">
                <template #default="scope">
                  <el-button size="small" @click="viewRecord(scope.row)">查看</el-button>
                  <el-button size="small" type="primary" @click="analyzeRecord(scope.row)">分析</el-button>
                  <el-button size="small" type="warning" @click="generateReport(scope.row)">报告</el-button>
                </template>
              </el-table-column>
            </el-table>

            <div class="pagination-container">
              <el-pagination
                v-model:current-page="currentPage"
                v-model:page-size="pageSize"
                :page-sizes="[10, 20, 50]"
                :total="totalRecords"
                layout="total, sizes, prev, pager, next, jumper"
                @size-change="handleSizeChange"
                @current-change="handleCurrentChange"
              />
            </div>
          </div>
        </el-tab-pane>

        <!-- 进度跟踪 -->
        <el-tab-pane label="进度跟踪" name="progress">
          <div class="tab-content">
            <div class="progress-overview">
              <el-row :gutter="20">
                <el-col :span="6">
                  <el-card class="progress-card">
                    <div class="progress-content">
                      <div class="progress-icon">
                        <el-icon><User /></el-icon>
                      </div>
                      <div class="progress-info">
                        <div class="progress-value">{{ progressStats.totalLearners }}</div>
                        <div class="progress-label">总学习者</div>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="6">
                  <el-card class="progress-card">
                    <div class="progress-content">
                      <div class="progress-icon">
                        <el-icon><Clock /></el-icon>
                      </div>
                      <div class="progress-info">
                        <div class="progress-value">{{ progressStats.totalHours }}</div>
                        <div class="progress-label">总学习时长</div>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="6">
                  <el-card class="progress-card">
                    <div class="progress-content">
                      <div class="progress-icon">
                        <el-icon><Trophy /></el-icon>
                      </div>
                      <div class="progress-info">
                        <div class="progress-value">{{ progressStats.completionRate }}%</div>
                        <div class="progress-label">完成率</div>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="6">
                  <el-card class="progress-card">
                    <div class="progress-content">
                      <div class="progress-icon">
                        <el-icon><Star /></el-icon>
                      </div>
                      <div class="progress-info">
                        <div class="progress-value">{{ progressStats.avgScore }}</div>
                        <div class="progress-label">平均得分</div>
                      </div>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
            </div>

            <div class="progress-details">
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-card>
                    <template #header>
                      <div class="card-header">
                        <span>学习进度分布</span>
                      </div>
                    </template>
                    <div class="chart-wrapper">
                      <div ref="progressChart" style="width: 100%; height: 300px;"></div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="12">
                  <el-card>
                    <template #header>
                      <div class="card-header">
                        <span>学习活跃度</span>
                      </div>
                    </template>
                    <div class="chart-wrapper">
                      <div ref="activityChart" style="width: 100%; height: 300px;"></div>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
            </div>

            <el-card class="learner-ranking">
              <template #header>
                <div class="card-header">
                  <span>学习者排行榜</span>
                  <el-button type="primary" size="small" @click="refreshRanking">刷新排行</el-button>
                </div>
              </template>
              <el-table :data="learnerRanking" style="width: 100%">
                <el-table-column prop="rank" label="排名" width="80">
                  <template #default="scope">
                    <el-tag :type="getRankColor(scope.row.rank)" size="small">
                      {{ scope.row.rank }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="nickname" label="用户昵称" />
                <el-table-column prop="totalScore" label="总得分" width="100" />
                <el-table-column prop="completedCount" label="完成数量" width="100" />
                <el-table-column prop="totalTime" label="学习时长" width="120" />
                <el-table-column prop="avgScore" label="平均得分" width="100" />
                <el-table-column prop="lastActiveTime" label="最后活跃" width="180" />
                <el-table-column label="操作" width="150">
                  <template #default="scope">
                    <el-button size="small" @click="viewLearnerDetail(scope.row)">查看详情</el-button>
                    <el-button size="small" type="primary" @click="sendEncouragement(scope.row)">鼓励</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </div>
        </el-tab-pane>

        <!-- 统计分析 -->
        <el-tab-pane label="统计分析" name="statistics">
          <div class="tab-content">
            <div class="stats-filters">
              <el-row :gutter="20">
                <el-col :span="6">
                  <el-select v-model="statsTimeRange" placeholder="时间范围">
                    <el-option label="最近7天" value="7d" />
                    <el-option label="最近30天" value="30d" />
                    <el-option label="最近3个月" value="3m" />
                    <el-option label="最近1年" value="1y" />
                  </el-select>
                </el-col>
                <el-col :span="6">
                  <el-select v-model="statsContentType" placeholder="内容类型">
                    <el-option label="全部类型" value="" />
                    <el-option label="场景体验" value="SCENARIO" />
                    <el-option label="案例学习" value="CASE" />
                    <el-option label="法条学习" value="LAW" />
                    <el-option label="测试练习" value="TEST" />
                  </el-select>
                </el-col>
                <el-col :span="6">
                  <el-button type="primary" @click="generateStats">生成统计</el-button>
                  <el-button type="success" @click="exportStats">导出统计</el-button>
                </el-col>
              </el-row>
            </div>

            <div class="stats-charts">
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-card>
                    <template #header>
                      <div class="chart-header">
                        <span>学习趋势分析</span>
                      </div>
                    </template>
                    <div class="chart-wrapper">
                      <div ref="trendChart" style="width: 100%; height: 300px;"></div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="12">
                  <el-card>
                    <template #header>
                      <div class="chart-header">
                        <span>内容类型偏好</span>
                      </div>
                    </template>
                    <div class="chart-wrapper">
                      <div ref="preferenceChart" style="width: 100%; height: 300px;"></div>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
            </div>

            <div class="stats-summary">
              <el-row :gutter="20">
                <el-col :span="8">
                  <el-card class="summary-card">
                    <div class="summary-content">
                      <h3>学习效果分析</h3>
                      <div class="summary-item">
                        <span class="label">平均完成率:</span>
                        <span class="value">{{ learningStats.avgCompletionRate }}%</span>
                      </div>
                      <div class="summary-item">
                        <span class="label">平均得分:</span>
                        <span class="value">{{ learningStats.avgScore }}分</span>
                      </div>
                      <div class="summary-item">
                        <span class="label">学习效率:</span>
                        <span class="value">{{ learningStats.efficiency }}</span>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="8">
                  <el-card class="summary-card">
                    <div class="summary-content">
                      <h3>用户行为分析</h3>
                      <div class="summary-item">
                        <span class="label">活跃用户数:</span>
                        <span class="value">{{ learningStats.activeUsers }}</span>
                      </div>
                      <div class="summary-item">
                        <span class="label">新增用户数:</span>
                        <span class="value">{{ learningStats.newUsers }}</span>
                      </div>
                      <div class="summary-item">
                        <span class="label">用户留存率:</span>
                        <span class="value">{{ learningStats.retentionRate }}%</span>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="8">
                  <el-card class="summary-card">
                    <div class="summary-content">
                      <h3>内容质量分析</h3>
                      <div class="summary-item">
                        <span class="label">热门内容数:</span>
                        <span class="value">{{ learningStats.popularContent }}</span>
                      </div>
                      <div class="summary-item">
                        <span class="label">难点内容数:</span>
                        <span class="value">{{ learningStats.difficultContent }}</span>
                      </div>
                      <div class="summary-item">
                        <span class="label">内容满意度:</span>
                        <span class="value">{{ learningStats.satisfaction }}%</span>
                      </div>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
            </div>
          </div>
        </el-tab-pane>

        <!-- 学习路径 -->
        <el-tab-pane label="学习路径" name="paths">
          <div class="tab-content">
            <div class="toolbar">
              <el-button type="primary" @click="createLearningPath">创建学习路径</el-button>
              <el-button type="success" @click="importPaths">导入路径</el-button>
            </div>

            <el-table :data="learningPaths" style="width: 100%">
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="name" label="路径名称" />
              <el-table-column prop="description" label="描述" />
              <el-table-column prop="difficulty" label="难度" width="120">
                <template #default="scope">
                  <el-rate v-model="scope.row.difficulty" disabled show-score />
                </template>
              </el-table-column>
              <el-table-column prop="contentCount" label="内容数量" width="100" />
              <el-table-column prop="enrolledCount" label="参与人数" width="100" />
              <el-table-column prop="completionRate" label="完成率" width="120">
                <template #default="scope">
                  <el-progress :percentage="scope.row.completionRate" />
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="scope.row.status === 'ACTIVE' ? 'success' : 'warning'">
                    {{ scope.row.status === 'ACTIVE' ? '激活' : '草稿' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="250">
                <template #default="scope">
                  <el-button size="small" @click="viewPath(scope.row)">查看</el-button>
                  <el-button size="small" type="primary" @click="editPath(scope.row)">编辑</el-button>
                  <el-button size="small" type="warning" @click="managePath(scope.row)">管理</el-button>
                  <el-button size="small" type="danger" @click="deletePath(scope.row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 学习记录详情对话框 -->
    <el-dialog v-model="recordDetailVisible" title="学习记录详情" width="800px">
      <div v-if="selectedRecord" class="record-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="用户">{{ selectedRecord.userNickname }}</el-descriptions-item>
          <el-descriptions-item label="学习内容">{{ selectedRecord.contentTitle }}</el-descriptions-item>
          <el-descriptions-item label="内容类型">{{ getContentTypeName(selectedRecord.contentType) }}</el-descriptions-item>
          <el-descriptions-item label="学习进度">{{ selectedRecord.progress }}%</el-descriptions-item>
          <el-descriptions-item label="得分">{{ selectedRecord.score || '--' }}</el-descriptions-item>
          <el-descriptions-item label="学习时长">{{ selectedRecord.timeSpent }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ getStatusName(selectedRecord.status) }}</el-descriptions-item>
          <el-descriptions-item label="开始时间">{{ selectedRecord.createdAt }}</el-descriptions-item>
        </el-descriptions>
        <div class="record-timeline" v-if="selectedRecord.timeline">
          <h4>学习时间线：</h4>
          <el-timeline>
            <el-timeline-item
              v-for="(item, index) in selectedRecord.timeline"
              :key="index"
              :timestamp="item.timestamp"
            >
              {{ item.description }}
            </el-timeline-item>
          </el-timeline>
        </div>
      </div>
    </el-dialog>
  </div>
</template>