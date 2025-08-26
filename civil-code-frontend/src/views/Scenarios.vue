<template>
  <div class="scenarios-page">
    <!-- 场景选择界面 -->
    <div v-if="!currentScenario" class="scenario-selection">
      <div class="selection-header">
        <h1 class="page-title">法律场景体验</h1>
        <p class="page-subtitle">在生活场景中学习法律，在互动中感悟正义</p>
      </div>
      
      <!-- 场景分类 -->
      <div class="scenario-categories">
        <div 
          v-for="category in displayCategories" 
          :key="category.id"
          @click="selectCategory(category)"
          class="category-card"
          :class="{ active: selectedCategory?.id === category.id }"
        >
          <div class="category-icon">{{ category.icon }}</div>
          <div class="category-name">{{ category.name }}</div>
          <div class="category-count">{{ category.scenarioCount }}个场景</div>
        </div>
      </div>
      
      <!-- 场景列表 -->
      <div class="scenarios-list">
        <div 
          v-for="scenario in filteredScenarios" 
          :key="scenario.id"
          @click="startScenario(scenario)"
          class="scenario-card"
        >
          <div class="scenario-header">
            <div class="scenario-icon">{{ getIconForCategory(scenario.category) }}</div>
            <div class="scenario-info">
              <h3 class="scenario-title">{{ scenario.title }}</h3>
              <p class="scenario-description">{{ scenario.description }}</p>
            </div>
            <div class="scenario-meta">
              <span class="difficulty">{{ scenario.difficulty }}</span>
              <span class="duration">{{ scenario.estimatedDuration }}分钟</span>
            </div>
          </div>
          
          <div class="scenario-tags">
            <span v-for="tag in scenario.tags" :key="tag" class="tag">{{ tag }}</span>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 场景体验界面 -->
    <div v-else class="scenario-experience">
      <ScenarioPlayer 
        :scenario="currentScenario"
        @complete="handleScenarioComplete"
        @exit="exitScenario"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { ElMessage, ElLoading } from 'element-plus'
import ScenarioPlayer from '@/components/scenarios/ScenarioPlayer.vue'
import { useScenarioStore } from '@/stores/scenario'
import { useUserStore } from '@/stores/user'
import { useAppStore } from '@/stores/app'
import type { Scenario } from '@/types/scenario'

// 使用状态管理
const scenarioStore = useScenarioStore()
const userStore = useUserStore()
const appStore = useAppStore()

// 响应式数据
const currentScenario = computed(() => scenarioStore.currentScenario)
const selectedCategory = ref<any>(null)
const loadingLocal = ref(false)

// 从store获取数据
const scenarios = computed(() => scenarioStore.scenarios)
const categories = computed(() => scenarioStore.categories)
const isLoading = computed(() => scenarioStore.isLoading || loadingLocal.value)
const currentPage = computed(() => scenarioStore.currentPage)
const totalPages = computed(() => scenarioStore.totalPages)
const totalCount = computed(() => scenarioStore.totalCount)

// 场景分类（本地数据作为备用）
const scenarioCategories = ref([
  {
    id: 1,
    name: '住宅生活',
    icon: '🏠',
    code: 'RESIDENTIAL',
    scenarioCount: 0
  },
  {
    id: 2,
    name: '商业交易',
    icon: '🏪',
    code: 'COMMERCIAL',
    scenarioCount: 0
  },
  {
    id: 3,
    name: '婚姻家庭',
    icon: '👨‍👩‍👧‍👦',
    code: 'FAMILY',
    scenarioCount: 0
  },
  {
    id: 4,
    name: '工作职场',
    icon: '💼',
    code: 'WORKPLACE',
    scenarioCount: 0
  },
  {
    id: 5,
    name: '交通出行',
    icon: '🚗',
    code: 'TRAFFIC',
    scenarioCount: 0
  },
  {
    id: 6,
    name: '教育学习',
    icon: '🎓',
    code: 'EDUCATION',
    scenarioCount: 0
  }
])

// 计算属性
const filteredScenarios = computed(() => {
  if (!selectedCategory.value) return scenarios.value
  return scenarios.value.filter(s => s.category === selectedCategory.value.code)
})

const displayCategories = computed(() => {
  // 优先使用从服务器获取的分类，如果没有则使用本地分类
  return categories.value.length > 0 ? categories.value.map(cat => ({
    id: cat.code,
    name: cat.name,
    icon: getIconForCategory(cat.code),
    code: cat.code,
    scenarioCount: cat.scenarioCount
  })) : scenarioCategories.value
})

// 辅助函数
const getIconForCategory = (code: string): string => {
  const iconMap: Record<string, string> = {
    'RESIDENTIAL': '🏠',
    'COMMERCIAL': '🏪',
    'FAMILY': '👨‍👩‍👧‍👦',
    'WORKPLACE': '💼',
    'TRAFFIC': '🚗',
    'EDUCATION': '🎓',
    'CONTRACT': '📝',
    'PROPERTY': '🏘️',
    'TORT': '⚖️',
    'INHERITANCE': '👴'
  }
  return iconMap[code] || '📋'
}

// 方法
const loadScenarios = async (categoryCode?: string) => {
  try {
    await scenarioStore.loadScenarios({
      category: categoryCode,
      page: 1
    })
    
    console.log('场景数据加载成功:', scenarios.value.length)
  } catch (error) {
    console.error('加载场景失败:', error)
    appStore.showError('加载失败', '加载场景失败，请稍后重试')
    
    // 显示备用数据
    loadMockScenarios()
  }
}

const loadCategories = async () => {
  try {
    await scenarioStore.loadCategories()
    console.log('分类数据加载成功:', categories.value.length)
  } catch (error) {
    console.warn('加载分类失败，使用默认分类:', error)
  }
}

const selectCategory = (category: any) => {
  if (selectedCategory.value?.id === category.id) {
    selectedCategory.value = null
    scenarioStore.setCategory('')
    loadScenarios() // 加载所有场景
  } else {
    selectedCategory.value = category
    scenarioStore.setCategory(category.code)
    loadScenarios(category.code) // 加载特定分类的场景
  }
}

const startScenario = async (scenario: Scenario) => {
  try {
    if (!userStore.isLoggedIn) {
      appStore.showWarning('需要登录', '请先登录后再开始场景体验')
      return
    }
    
    loadingLocal.value = true
    appStore.showGlobalLoading('正在启动场景...')
    
    console.log('开始场景:', scenario.title)
    const session = await scenarioStore.startScenario(scenario.id)
    
    if (session) {
      appStore.showSuccess('场景启动成功', `欢迎进入「${scenario.title}」场景！`)
    }
  } catch (error: any) {
    console.error('启动场景失败:', error)
    appStore.showError('启动失败', error.message || '场景启动失败，请稍后重试')
  } finally {
    loadingLocal.value = false
    appStore.hideGlobalLoading()
  }
}

const handleScenarioComplete = async (result: any) => {
  try {
    await scenarioStore.endSession()
    
    appStore.showSuccess(
      '场景完成', 
      `恭喜您完成场景学习！得分: ${result.score || 0}`
    )
    
    // 可以在这里记录学习成果
    console.log('场景完成结果:', result)
  } catch (error) {
    console.error('结束场景失败:', error)
  }
}

const exitScenario = async () => {
  try {
    if (scenarioStore.isInSession) {
      await scenarioStore.pauseSession()
    }
    
    // 清空当前场景
    // scenarioStore中会自动处理
    
    appStore.showInfo('退出场景', '已保存当前进度，您可以随时继续')
  } catch (error) {
    console.error('退出场景失败:', error)
  }
}

// 加载模拟数据的备用方法
const loadMockScenarios = () => {
  // 这里可以设置一些模拟数据
  console.log('使用模拟场景数据')
}

// 监听器
watch(() => scenarioStore.error, (error) => {
  if (error) {
    appStore.showError('操作失败', error)
  }
})

// 生命周期
onMounted(async () => {
  // 设置页面标题和面包屑
  appStore.setPageTitle('法律场景体验')
  appStore.setBreadcrumbs([
    { label: '首页', path: '/' },
    { label: '场景体验' }
  ])
  
  // 并行加载数据
  await Promise.all([
    loadCategories(),
    loadScenarios()
  ])
  
  console.log('场景页面初始化完成')
})

</script>