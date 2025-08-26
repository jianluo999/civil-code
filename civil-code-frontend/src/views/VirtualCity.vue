<template>
  <div class="virtual-city-page">
    <div class="page-header">
      <h1 class="page-title">虚拟城市服务</h1>
      <p class="page-description">法律虚拟城市的创建与管理</p>
    </div>

    <div class="page-content">
      <el-tabs v-model="activeTab" class="city-tabs">
        <el-tab-pane label="城市管理" name="cities">
          <div class="tab-content">
            <div class="toolbar">
              <el-button type="primary" @click="createCityDialogVisible = true">创建城市</el-button>
              <el-button @click="refreshCities">刷新</el-button>
            </div>

            <el-table :data="citiesList" style="width: 100%" v-loading="citiesLoading">
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="name" label="城市名称" />
              <el-table-column prop="description" label="描述" show-overflow-tooltip />
              <el-table-column prop="districtCount" label="区域数" width="100" />
              <el-table-column prop="buildingCount" label="建筑数" width="100" />
              <el-table-column prop="isActive" label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="scope.row.isActive ? 'success' : 'danger'">
                    {{ scope.row.isActive ? '启用' : '禁用' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createTime" label="创建时间" width="180" />
              <el-table-column label="操作" width="200">
                <template #default="scope">
                  <el-button size="small" @click="viewCityDetail(scope.row)">查看</el-button>
                  <el-button size="small" type="primary" @click="editCity(scope.row)">编辑</el-button>
                  <el-button 
                    size="small" 
                    :type="scope.row.isActive ? 'warning' : 'success'"
                    @click="toggleCityStatus(scope.row)"
                  >
                    {{ scope.row.isActive ? '禁用' : '启用' }}
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

        <el-tab-pane label="区域管理" name="districts">
          <div class="tab-content">
            <div class="toolbar">
              <el-select v-model="selectedCity" placeholder="选择城市" @change="fetchDistricts">
                <el-option 
                  v-for="city in citiesList" 
                  :key="city.id" 
                  :label="city.name" 
                  :value="city.id"
                />
              </el-select>
              <el-button type="primary" :disabled="!selectedCity" @click="createDistrictDialogVisible = true">创建区域</el-button>
              <el-button :disabled="!selectedCity" @click="refreshDistricts">刷新</el-button>
            </div>

            <el-table :data="districtsList" style="width: 100%" v-loading="districtsLoading">
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="name" label="区域名称" />
              <el-table-column prop="description" label="描述" show-overflow-tooltip />
              <el-table-column prop="buildingCount" label="建筑数" width="100" />
              <el-table-column prop="isActive" label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="scope.row.isActive ? 'success' : 'danger'">
                    {{ scope.row.isActive ? '启用' : '禁用' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="200">
                <template #default="scope">
                  <el-button size="small" @click="viewDistrictDetail(scope.row)">查看</el-button>
                  <el-button size="small" type="primary" @click="editDistrict(scope.row)">编辑</el-button>
                  <el-button 
                    size="small" 
                    :type="scope.row.isActive ? 'warning' : 'success'"
                    @click="toggleDistrictStatus(scope.row)"
                  >
                    {{ scope.row.isActive ? '禁用' : '启用' }}
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

        <el-tab-pane label="建筑管理" name="buildings">
          <div class="tab-content">
            <div class="toolbar">
              <el-select v-model="selectedCityForBuilding" placeholder="选择城市" @change="fetchBuildings">
                <el-option 
                  v-for="city in citiesList" 
                  :key="city.id" 
                  :label="city.name" 
                  :value="city.id"
                />
              </el-select>
              <el-select v-model="selectedDistrict" placeholder="选择区域" @change="fetchBuildings">
                <el-option 
                  v-for="district in districtsList" 
                  :key="district.id" 
                  :label="district.name" 
                  :value="district.id"
                />
              </el-select>
              <el-button type="primary" :disabled="!selectedCityForBuilding" @click="createBuildingDialogVisible = true">创建建筑</el-button>
              <el-button :disabled="!selectedCityForBuilding" @click="refreshBuildings">刷新</el-button>
            </div>

            <el-table :data="buildingsList" style="width: 100%" v-loading="buildingsLoading">
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="name" label="建筑名称" />
              <el-table-column prop="description" label="描述" show-overflow-tooltip />
              <el-table-column prop="buildingType" label="建筑类型" width="120" />
              <el-table-column prop="isActive" label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="scope.row.isActive ? 'success' : 'danger'">
                    {{ scope.row.isActive ? '启用' : '禁用' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="200">
                <template #default="scope">
                  <el-button size="small" @click="viewBuildingDetail(scope.row)">查看</el-button>
                  <el-button size="small" type="primary" @click="editBuilding(scope.row)">编辑</el-button>
                  <el-button 
                    size="small" 
                    :type="scope.row.isActive ? 'warning' : 'success'"
                    @click="toggleBuildingStatus(scope.row)"
                  >
                    {{ scope.row.isActive ? '禁用' : '启用' }}
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

        <el-tab-pane label="统计信息" name="statistics">
          <div class="tab-content">
            <el-row :gutter="20">
              <el-col :span="6">
                <el-card class="stat-card">
                  <div class="stat-content">
                    <div class="stat-icon">
                      <el-icon><OfficeBuilding /></el-icon>
                    </div>
                    <div class="stat-info">
                      <div class="stat-value">{{ cityStats.totalCities }}</div>
                      <div class="stat-label">总城市数</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="stat-card">
                  <div class="stat-content">
                    <div class="stat-icon">
                      <el-icon><MapLocation /></el-icon>
                    </div>
                    <div class="stat-info">
                      <div class="stat-value">{{ cityStats.totalDistricts }}</div>
                      <div class="stat-label">总区域数</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="stat-card">
                  <div class="stat-content">
                    <div class="stat-icon">
                      <el-icon><HomeFilled /></el-icon>
                    </div>
                    <div class="stat-info">
                      <div class="stat-value">{{ cityStats.totalBuildings }}</div>
                      <div class="stat-label">总建筑数</div>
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
                      <div class="stat-value">{{ cityStats.activeUsers }}</div>
                      <div class="stat-label">活跃用户</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>

            <el-card class="detail-stats-card" style="margin-top: 20px">
              <template #header>
                <div class="card-header">
                  <span>虚拟城市详细统计</span>
                </div>
              </template>
              <div class="detail-stats-content">
                <el-descriptions :column="2" border>
                  <el-descriptions-item label="热门城市">{{ cityStats.popularCities.join(', ') }}</el-descriptions-item>
                  <el-descriptions-item label="热门区域">{{ cityStats.popularDistricts.join(', ') }}</el-descriptions-item>
                  <el-descriptions-item label="建筑类型分布">{{ cityStats.buildingTypeDistribution }}</el-descriptions-item>
                  <el-descriptions-item label="平均访问时长">{{ cityStats.avgVisitTime }}分钟</el-descriptions-item>
                </el-descriptions>
              </div>
            </el-card>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 创建城市对话框 -->
    <el-dialog v-model="createCityDialogVisible" title="创建新城市" width="500px">
      <el-form :model="cityForm" label-width="100px">
        <el-form-item label="城市名称" prop="name">
          <el-input v-model="cityForm.name" placeholder="请输入城市名称" />
        </el-form-item>
        <el-form-item label="城市描述" prop="description">
          <el-input 
            v-model="cityForm.description" 
            type="textarea" 
            :rows="3" 
            placeholder="请输入城市描述"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="createCityDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitCity">创建</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 创建区域对话框 -->
    <el-dialog v-model="createDistrictDialogVisible" title="创建新区域" width="500px">
      <el-form :model="districtForm" label-width="100px">
        <el-form-item label="所属城市">
          <el-select v-model="districtForm.cityId" placeholder="请选择城市" style="width: 100%">
            <el-option 
              v-for="city in citiesList" 
              :key="city.id" 
              :label="city.name" 
              :value="city.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="区域名称" prop="name">
          <el-input v-model="districtForm.name" placeholder="请输入区域名称" />
        </el-form-item>
        <el-form-item label="区域描述" prop="description">
          <el-input 
            v-model="districtForm.description" 
            type="textarea" 
            :rows="3" 
            placeholder="请输入区域描述"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="createDistrictDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitDistrict">创建</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 创建建筑对话框 -->
    <el-dialog v-model="createBuildingDialogVisible" title="创建新建筑" width="500px">
      <el-form :model="buildingForm" label-width="100px">
        <el-form-item label="所属城市">
          <el-select v-model="buildingForm.cityId" placeholder="请选择城市" style="width: 100%" @change="onCityChangeForBuilding">
            <el-option 
              v-for="city in citiesList" 
              :key="city.id" 
              :label="city.name" 
              :value="city.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="所属区域">
          <el-select v-model="buildingForm.districtId" placeholder="请选择区域" style="width: 100%">
            <el-option 
              v-for="district in districtsForBuilding" 
              :key="district.id" 
              :label="district.name" 
              :value="district.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="建筑名称" prop="name">
          <el-input v-model="buildingForm.name" placeholder="请输入建筑名称" />
        </el-form-item>
        <el-form-item label="建筑类型" prop="buildingType">
          <el-select v-model="buildingForm.buildingType" placeholder="请选择建筑类型" style="width: 100%">
            <el-option label="法院" value="COURT" />
            <el-option label="律师事务所" value="LAW_FIRM" />
            <el-option label="公证处" value="NOTARY" />
            <el-option label="调解中心" value="MEDIATION" />
            <el-option label="法律援助中心" value="LEGAL_AID" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="建筑描述" prop="description">
          <el-input 
            v-model="buildingForm.description" 
            type="textarea" 
            :rows="3" 
            placeholder="请输入建筑描述"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="createBuildingDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitBuilding">创建</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { 
  OfficeBuilding, MapLocation, HomeFilled, User 
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 页面状态
const activeTab = ref('cities')
const citiesLoading = ref(false)
const districtsLoading = ref(false)
const buildingsLoading = ref(false)
const createCityDialogVisible = ref(false)
const createDistrictDialogVisible = ref(false)
const createBuildingDialogVisible = ref(false)

// 城市数据
const citiesList = ref([
  {
    id: 1,
    name: '正义城',
    description: '以公平正义为主题的虚拟法律城市',
    districtCount: 8,
    buildingCount: 45,
    isActive: true,
    createTime: '2023-12-01 09:00:00'
  },
  {
    id: 2,
    name: '和谐市',
    description: '注重社会和谐与法律平衡的虚拟城市',
    districtCount: 6,
    buildingCount: 32,
    isActive: true,
    createTime: '2023-12-15 14:30:00'
  }
])

// 区域数据
const districtsList = ref([
  {
    id: 101,
    name: '民事法律区',
    description: '处理民事法律事务的区域',
    buildingCount: 12,
    isActive: true,
    cityId: 1
  },
  {
    id: 102,
    name: '刑事司法区',
    description: '处理刑事司法事务的区域',
    buildingCount: 8,
    isActive: true,
    cityId: 1
  }
])

// 建筑数据
const buildingsList = ref([
  {
    id: 1001,
    name: '正义法院',
    description: '处理各类案件的主要法院',
    buildingType: 'COURT',
    isActive: true,
    districtId: 101
  },
  {
    id: 1002,
    name: '和谐律师事务所',
    description: '提供专业法律服务的律师事务所',
    buildingType: 'LAW_FIRM',
    isActive: true,
    districtId: 101
  }
])

// 选择状态
const selectedCity = ref('')
const selectedCityForBuilding = ref('')
const selectedDistrict = ref('')
const districtsForBuilding = ref([])

// 表单数据
const cityForm = ref({
  name: '',
  description: ''
})

const districtForm = ref({
  cityId: '',
  name: '',
  description: ''
})

const buildingForm = ref({
  cityId: '',
  districtId: '',
  name: '',
  buildingType: '',
  description: ''
})

// 统计数据
const cityStats = ref({
  totalCities: 12,
  totalDistricts: 68,
  totalBuildings: 324,
  activeUsers: 1256,
  popularCities: ['正义城', '和谐市', '法治区'],
  popularDistricts: ['民事法律区', '刑事司法区', '行政服务区'],
  buildingTypeDistribution: '法院:30%, 律所:25%, 公证:15%, 调解:20%, 法援:10%',
  avgVisitTime: 45
})

// 获取城市列表
const fetchCities = async () => {
  try {
    citiesLoading.value = true
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 800))
    ElMessage.success('城市列表刷新成功')
  } catch (error) {
    ElMessage.error('获取城市列表失败')
  } finally {
    citiesLoading.value = false
  }
}

// 获取区域列表
const fetchDistricts = async () => {
  if (!selectedCity.value) return
  
  try {
    districtsLoading.value = true
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 800))
    ElMessage.success('区域列表刷新成功')
  } catch (error) {
    ElMessage.error('获取区域列表失败')
  } finally {
    districtsLoading.value = false
  }
}

// 获取建筑列表
const fetchBuildings = async () => {
  if (!selectedCityForBuilding.value) return
  
  try {
    buildingsLoading.value = true
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 800))
    ElMessage.success('建筑列表刷新成功')
  } catch (error) {
    ElMessage.error('获取建筑列表失败')
  } finally {
    buildingsLoading.value = false
  }
}

// 刷新数据
const refreshCities = () => {
  fetchCities()
}

const refreshDistricts = () => {
  fetchDistricts()
}

const refreshBuildings = () => {
  fetchBuildings()
}

// 创建城市
const submitCity = () => {
  if (!cityForm.value.name) {
    ElMessage.warning('请输入城市名称')
    return
  }
  
  ElMessage.success('城市创建成功')
  createCityDialogVisible.value = false
  // 重置表单
  cityForm.value = {
    name: '',
    description: ''
  }
  fetchCities()
}

// 创建区域
const submitDistrict = () => {
  if (!districtForm.value.cityId || !districtForm.value.name) {
    ElMessage.warning('请选择城市并输入区域名称')
    return
  }
  
  ElMessage.success('区域创建成功')
  createDistrictDialogVisible.value = false
  // 重置表单
  districtForm.value = {
    cityId: '',
    name: '',
    description: ''
  }
  fetchDistricts()
}

// 创建建筑
const submitBuilding = () => {
  if (!buildingForm.value.cityId || !buildingForm.value.districtId || !buildingForm.value.name) {
    ElMessage.warning('请选择城市和区域并输入建筑名称')
    return
  }
  
  ElMessage.success('建筑创建成功')
  createBuildingDialogVisible.value = false
  // 重置表单
  buildingForm.value = {
    cityId: '',
    districtId: '',
    name: '',
    buildingType: '',
    description: ''
  }
  fetchBuildings()
}

// 查看详情
const viewCityDetail = (city: any) => {
  ElMessage.info(`查看城市${city.name}的详细信息`)
}

const viewDistrictDetail = (district: any) => {
  ElMessage.info(`查看区域${district.name}的详细信息`)
}

const viewBuildingDetail = (building: any) => {
  ElMessage.info(`查看建筑${building.name}的详细信息`)
}

// 编辑
const editCity = (city: any) => {
  ElMessage.info(`编辑城市${city.name}`)
}

const editDistrict = (district: any) => {
  ElMessage.info(`编辑区域${district.name}`)
}

const editBuilding = (building: any) => {
  ElMessage.info(`编辑建筑${building.name}`)
}

// 切换状态
const toggleCityStatus = (city: any) => {
  const action = city.isActive ? '禁用' : '启用'
  ElMessageBox.confirm(`确定要${action}城市"${city.name}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    city.isActive = !city.isActive
    ElMessage.success(`城市${action}成功`)
  }).catch(() => {
    // 取消操作
  })
}

const toggleDistrictStatus = (district: any) => {
  const action = district.isActive ? '禁用' : '启用'
  ElMessageBox.confirm(`确定要${action}区域"${district.name}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    district.isActive = !district.isActive
    ElMessage.success(`区域${action}成功`)
  }).catch(() => {
    // 取消操作
  })
}

const toggleBuildingStatus = (building: any) => {
  const action = building.isActive ? '禁用' : '启用'
  ElMessageBox.confirm(`确定要${action}建筑"${building.name}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    building.isActive = !building.isActive
    ElMessage.success(`建筑${action}成功`)
  }).catch(() => {
    // 取消操作
  })
}

// 建筑表单城市选择变化
const onCityChangeForBuilding = (cityId: string) => {
  // 根据选择的城市获取对应的区域列表
  districtsForBuilding.value = districtsList.value.filter(district => district.cityId === parseInt(cityId))
  buildingForm.value.districtId = ''
}

onMounted(() => {
  fetchCities()
})
</script>

<style scoped lang="scss">
.virtual-city-page {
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
  
  .toolbar {
    margin-bottom: 20px;
    display: flex;
    align-items: center;
    gap: 10px;
    flex-wrap: wrap;
  }
  
  .stat-card {
    .stat-content {
      display: flex;
      align-items: center;
      padding: 20px;
      
      .stat-icon {
        font-size: 28px;
        color: #1e3a8a;
        margin-right: 15px;
      }
      
      .stat-info {
        .stat-value {
          font-size: 24px;
          font-weight: 600;
          color: #1e3a8a;
        }
        
        .stat-label {
          font-size: 14px;
          color: #64748b;
          margin-top: 4px;
        }
      }
    }
  }
  
  .detail-stats-card {
    .card-header {
      font-weight: 600;
      color: #1e3a8a;
    }
  }
}
</style>