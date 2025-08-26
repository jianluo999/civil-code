<template>
  <div class="scenario-experience-page">
    <div class="page-header">
      <h1 class="page-title">场景服务管理</h1>
      <p class="page-description">虚拟城市场景体验，如身临其境的法律世界</p>
    </div>

    <div class="page-content">
      <el-tabs v-model="activeTab" class="scenario-tabs">
        <!-- 虚拟城市管理 -->
        <el-tab-pane label="虚拟城市" name="city">
          <div class="tab-content">
            <div class="city-overview">
              <el-row :gutter="20">
                <el-col :span="8">
                  <el-card class="city-card">
                    <div class="city-info">
                      <div class="city-icon">
                        <el-icon><OfficeBuilding /></el-icon>
                      </div>
                      <div class="city-details">
                        <h3>{{ cityInfo.name }}</h3>
                        <p>{{ cityInfo.description }}</p>
                        <div class="city-stats">
                          <span>场景数: {{ cityInfo.scenarioCount }}</span>
                          <span>用户数: {{ cityInfo.userCount }}</span>
                        </div>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="16">
                  <el-card class="city-map">
                    <template #header>
                      <div class="card-header">
                        <span>城市地图</span>
                        <el-button type="primary" size="small" @click="editCityMap">编辑地图</el-button>
                      </div>
                    </template>
                    <div class="map-container">
                      <div class="map-placeholder">
                        <el-icon><Location /></el-icon>
                        <p>虚拟城市地图展示区域</p>
                        <p class="map-desc">包含法院、律师事务所、公证处等法律场所</p>
                      </div>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
            </div>

            <el-card class="city-buildings">
              <template #header>
                <div class="card-header">
                  <span>城市建筑管理</span>
                  <el-button type="primary" size="small" @click="addBuilding">添加建筑</el-button>
                </div>
              </template>
              <el-table :data="buildings" style="width: 100%">
                <el-table-column prop="name" label="建筑名称" />
                <el-table-column prop="type" label="建筑类型" width="120">
                  <template #default="scope">
                    <el-tag :type="getBuildingTypeColor(scope.row.type)">
                      {{ scope.row.type }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="address" label="地址" />
                <el-table-column prop="scenarioCount" label="场景数量" width="100" />
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="scope.row.status === '开放' ? 'success' : 'warning'">
                      {{ scope.row.status }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="200">
                  <template #default="scope">
                    <el-button size="small" @click="viewBuilding(scope.row)">查看</el-button>
                    <el-button size="small" type="primary" @click="editBuilding(scope.row)">编辑</el-button>
                    <el-button size="small" type="danger" @click="deleteBuilding(scope.row)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </div>
        </el-tab-pane>

        <!-- 场景管理 -->
        <el-tab-pane label="场景管理" name="scenarios">
          <div class="tab-content">
            <div class="toolbar">
              <el-input
                v-model="scenarioSearchKeyword"
                placeholder="搜索场景..."
                style="width: 300px"
                clearable
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="selectedCategory" placeholder="场景分类" clearable>
                <el-option label="全部分类" value="" />
                <el-option label="合同纠纷" value="CONTRACT" />
                <el-option label="物权纠纷" value="PROPERTY" />
                <el-option label="人格权" value="PERSONALITY" />
                <el-option label="婚姻家庭" value="FAMILY" />
              </el-select>
              <el-button type="primary" @click="searchScenarios">搜索</el-button>
              <el-button type="success" @click="createScenario">创建场景</el-button>
            </div>

            <el-table :data="scenarios" style="width: 100%" v-loading="scenariosLoading">
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="title" label="场景标题" />
              <el-table-column prop="category" label="分类" width="120">
                <template #default="scope">
                  <el-tag :type="getCategoryColor(scope.row.category)">
                    {{ getCategoryName(scope.row.category) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="difficulty" label="难度" width="100">
                <template #default="scope">
                  <el-rate v-model="scope.row.difficulty" disabled show-score />
                </template>
              </el-table-column>
              <el-table-column prop="participantCount" label="参与人数" width="100" />
              <el-table-column prop="status" label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="scope.row.status === 'ACTIVE' ? 'success' : 'info'">
                    {{ scope.row.status === 'ACTIVE' ? '激活' : '草稿' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createdAt" label="创建时间" width="180" />
              <el-table-column label="操作" width="250">
                <template #default="scope">
                  <el-button size="small" @click="previewScenario(scope.row)">预览</el-button>
                  <el-button size="small" type="primary" @click="editScenario(scope.row)">编辑</el-button>
                  <el-button size="small" type="warning" @click="manageChoices(scope.row)">选择管理</el-button>
                  <el-button size="small" type="danger" @click="deleteScenario(scope.row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>

            <div class="pagination-container">
              <el-pagination
                v-model:current-page="scenarioCurrentPage"
                v-model:page-size="scenarioPageSize"
                :page-sizes="[10, 20, 50]"
                :total="totalScenarios"
                layout="total, sizes, prev, pager, next, jumper"
                @size-change="handleScenarioSizeChange"
                @current-change="handleScenarioCurrentChange"
              />
            </div>
          </div>
        </el-tab-pane>

        <!-- 互动选择管理 -->
        <el-tab-pane label="互动选择" name="choices">
          <div class="tab-content">
            <div class="choice-stats">
              <el-row :gutter="20">
                <el-col :span="6">
                  <el-card class="stat-card">
                    <div class="stat-content">
                      <div class="stat-icon">
                        <el-icon><Select /></el-icon>
                      </div>
                      <div class="stat-info">
                        <div class="stat-value">{{ choiceStats.totalChoices }}</div>
                        <div class="stat-label">总选择数</div>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="6">
                  <el-card class="stat-card">
                    <div class="stat-content">
                      <div class="stat-icon">
                        <el-icon><Check /></el-icon>
                      </div>
                      <div class="stat-info">
                        <div class="stat-value">{{ choiceStats.correctChoices }}</div>
                        <div class="stat-label">正确选择</div>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="6">
                  <el-card class="stat-card">
                    <div class="stat-content">
                      <div class="stat-icon">
                        <el-icon><Close /></el-icon>
                      </div>
                      <div class="stat-info">
                        <div class="stat-value">{{ choiceStats.wrongChoices }}</div>
                        <div class="stat-label">错误选择</div>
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
                        <div class="stat-value">{{ choiceStats.accuracy }}%</div>
                        <div class="stat-label">准确率</div>
                      </div>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
            </div>

            <el-card class="choice-analysis">
              <template #header>
                <div class="card-header">
                  <span>选择分析</span>
                  <el-button type="primary" size="small" @click="exportChoiceData">导出数据</el-button>
                </div>
              </template>
              <el-table :data="choiceAnalysis" style="width: 100%">
                <el-table-column prop="scenarioTitle" label="场景标题" />
                <el-table-column prop="choiceText" label="选择内容" />
                <el-table-column prop="selectCount" label="选择次数" width="100" />
                <el-table-column prop="correctRate" label="正确率" width="100">
                  <template #default="scope">
                    <el-progress :percentage="scope.row.correctRate" :color="getProgressColor(scope.row.correctRate)" />
                  </template>
                </el-table-column>
                <el-table-column prop="avgTime" label="平均用时" width="120" />
                <el-table-column label="操作" width="150">
                  <template #default="scope">
                    <el-button size="small" @click="viewChoiceDetail(scope.row)">详情</el-button>
                    <el-button size="small" type="primary" @click="optimizeChoice(scope.row)">优化</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </div>
        </el-tab-pane>

        <!-- 统计分析 -->
        <el-tab-pane label="统计分析" name="statistics">
          <div class="tab-content">
            <div class="stats-overview">
              <el-row :gutter="20">
                <el-col :span="6">
                  <el-card class="stat-card">
                    <div class="stat-content">
                      <div class="stat-icon">
                        <el-icon><DataAnalysis /></el-icon>
                      </div>
                      <div class="stat-info">
                        <div class="stat-value">{{ scenarioStats.totalScenarios }}</div>
                        <div class="stat-label">总场景数</div>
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
                        <div class="stat-value">{{ scenarioStats.activeUsers }}</div>
                        <div class="stat-label">活跃用户</div>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="6">
                  <el-card class="stat-card">
                    <div class="stat-content">
                      <div class="stat-icon">
                        <el-icon><Timer /></el-icon>
                      </div>
                      <div class="stat-info">
                        <div class="stat-value">{{ scenarioStats.avgCompletionTime }}</div>
                        <div class="stat-label">平均完成时间</div>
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
                        <div class="stat-value">{{ scenarioStats.completionRate }}%</div>
                        <div class="stat-label">完成率</div>
                      </div>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 场景预览对话框 -->
    <el-dialog v-model="scenarioPreviewVisible" title="场景预览" width="800px">
      <div v-if="selectedScenario" class="scenario-preview">
        <h3>{{ selectedScenario.title }}</h3>
        <p class="scenario-description">{{ selectedScenario.description }}</p>
        <div class="scenario-content">
          <h4>场景内容：</h4>
          <p>{{ selectedScenario.content }}</p>
        </div>
        <div class="scenario-choices" v-if="selectedScenario.choices">
          <h4>选择选项：</h4>
          <div v-for="(choice, index) in selectedScenario.choices" :key="index" class="choice-item">
            <el-tag :type="choice.isCorrect ? 'success' : 'info'">
              选项{{ index + 1 }}: {{ choice.text }}
            </el-tag>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>