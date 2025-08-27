<template>
  <div class="civil-code-browser">
    <div class="container">
      <!-- 页面头部 -->
      <div class="page-header">
        <h1 class="page-title">
          <span class="title-icon">📖</span>
          民法典法条浏览器
        </h1>
        <p class="page-description">
          浏览和搜索完整的民法典法条，深入学习法律条文
        </p>
      </div>

      <!-- 搜索和筛选 -->
      <div class="search-section">
        <div class="search-bar">
          <el-input
            v-model="searchQuery"
            placeholder="搜索法条内容、关键词..."
            size="large"
            clearable
            @input="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>
        
        <div class="filter-bar">
          <el-select v-model="selectedCategory" placeholder="选择分类" clearable @change="handleFilter">
            <el-option label="总则编" value="GENERAL_PROVISIONS" />
            <el-option label="物权编" value="PROPERTY_RIGHTS" />
            <el-option label="合同编" value="CONTRACTS" />
            <el-option label="人格权编" value="PERSONALITY_RIGHTS" />
            <el-option label="婚姻家庭编" value="MARRIAGE_FAMILY" />
            <el-option label="继承编" value="INHERITANCE" />
            <el-option label="侵权责任编" value="TORT_LIABILITY" />
          </el-select>
          
          <el-select v-model="selectedImportance" placeholder="重要程度" clearable @change="handleFilter">
            <el-option label="核心条文 (9-10分)" value="9-10" />
            <el-option label="重要条文 (7-8分)" value="7-8" />
            <el-option label="一般条文 (5-6分)" value="5-6" />
            <el-option label="基础条文 (1-4分)" value="1-4" />
          </el-select>
        </div>
      </div>

      <!-- 统计信息 -->
      <div class="stats-section">
        <div class="stat-card" v-for="stat in statistics" :key="stat.label">
          <div class="stat-number">{{ stat.value }}</div>
          <div class="stat-label">{{ stat.label }}</div>
        </div>
      </div>

      <!-- 法条列表 -->
      <div class="articles-section">
        <div v-if="isLoading" class="loading-state">
          <el-skeleton :rows="5" animated />
        </div>
        
        <div v-else-if="articles.length === 0" class="empty-state">
          <el-empty description="暂无符合条件的法条" />
        </div>
        
        <div v-else class="articles-list">
          <div 
            v-for="article in articles" 
            :key="article.id"
            class="article-card"
            @click="selectArticle(article)"
          >
            <div class="article-header">
              <span class="article-number">{{ article.articleNumber }}</span>
              <div class="article-meta">
                <el-tag :type="getCategoryType(article.category)" size="small">
                  {{ getCategoryText(article.category) }}
                </el-tag>
                <el-rate 
                  v-model="article.importanceLevel" 
                  disabled 
                  show-score 
                  text-color="#ff9900"
                  score-template="{value}分"
                  size="small"
                />
              </div>
            </div>
            
            <div class="article-content">
              <h3 class="article-title">{{ article.title || article.content.substring(0, 50) + '...' }}</h3>
              <p class="article-text">{{ article.content }}</p>
            </div>
            
            <div class="article-footer">
              <div class="article-tags">
                <el-tag 
                  v-for="keyword in getKeywords(article.keywords)" 
                  :key="keyword"
                  size="small"
                  effect="plain"
                >
                  {{ keyword }}
                </el-tag>
              </div>
              <div class="article-chapter">{{ article.chapter }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template><
script setup lang="ts">
import { ref, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'

// 响应式数据
const searchQuery = ref('')
const selectedCategory = ref('')
const selectedImportance = ref('')
const articles = ref([])
const isLoading = ref(false)

// 统计信息
const statistics = ref([
  { label: '总法条数', value: '1260' },
  { label: '核心条文', value: '126' },
  { label: '重要条文', value: '378' },
  { label: '已学习', value: '0' }
])

// 方法
const handleSearch = async () => {
  if (searchQuery.value.length < 2) return
  
  isLoading.value = true
  try {
    // 模拟API调用 - 实际应该调用后端搜索接口
    await new Promise(resolve => setTimeout(resolve, 500))
    
    // 模拟搜索结果
    articles.value = generateMockArticles().filter(article => 
      article.content.includes(searchQuery.value) ||
      article.keywords.includes(searchQuery.value)
    )
  } catch (error) {
    console.error('搜索失败:', error)
  } finally {
    isLoading.value = false
  }
}

const handleFilter = async () => {
  isLoading.value = true
  try {
    await new Promise(resolve => setTimeout(resolve, 300))
    
    let filtered = generateMockArticles()
    
    if (selectedCategory.value) {
      filtered = filtered.filter(article => article.category === selectedCategory.value)
    }
    
    if (selectedImportance.value) {
      const [min, max] = selectedImportance.value.split('-').map(Number)
      filtered = filtered.filter(article => 
        article.importanceLevel >= min && article.importanceLevel <= max
      )
    }
    
    articles.value = filtered
  } catch (error) {
    console.error('筛选失败:', error)
  } finally {
    isLoading.value = false
  }
}

const selectArticle = (article: any) => {
  // 显示法条详情
  console.log('选中法条:', article)
  // 这里可以打开详情弹窗或跳转到详情页
}

const getCategoryType = (category: string) => {
  const types = {
    'GENERAL_PROVISIONS': 'primary',
    'PROPERTY_RIGHTS': 'success',
    'CONTRACTS': 'warning',
    'PERSONALITY_RIGHTS': 'info',
    'MARRIAGE_FAMILY': 'danger',
    'INHERITANCE': 'primary',
    'TORT_LIABILITY': 'warning'
  }
  return types[category] || 'info'
}

const getCategoryText = (category: string) => {
  const texts = {
    'GENERAL_PROVISIONS': '总则编',
    'PROPERTY_RIGHTS': '物权编',
    'CONTRACTS': '合同编',
    'PERSONALITY_RIGHTS': '人格权编',
    'MARRIAGE_FAMILY': '婚姻家庭编',
    'INHERITANCE': '继承编',
    'TORT_LIABILITY': '侵权责任编'
  }
  return texts[category] || category
}

const getKeywords = (keywords: string) => {
  try {
    return JSON.parse(keywords || '[]').slice(0, 3)
  } catch {
    return []
  }
}

// 生成模拟数据
const generateMockArticles = () => {
  return [
    {
      id: 1,
      articleNumber: '第一条',
      title: '民法典的立法目的',
      content: '为了保护民事主体的合法权益，调整民事关系，维护社会和经济秩序，适应中国特色社会主义发展要求，弘扬社会主义核心价值观，根据宪法，制定本法。',
      category: 'GENERAL_PROVISIONS',
      chapter: '第一编 总则 第一章 基本规定',
      keywords: '["民事权利", "民事义务", "基本原则"]',
      importanceLevel: 9
    },
    {
      id: 2,
      articleNumber: '第二条',
      title: '民法的调整对象',
      content: '民法调整平等主体的自然人、法人和非法人组织之间的人身关系和财产关系。',
      category: 'GENERAL_PROVISIONS',
      chapter: '第一编 总则 第一章 基本规定',
      keywords: '["自然人", "法人", "人身关系", "财产关系"]',
      importanceLevel: 8
    }
  ]
}

// 生命周期
onMounted(() => {
  // 初始加载数据
  handleFilter()
})
</script><
style lang="scss" scoped>
.civil-code-browser {
  min-height: 100vh;
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  padding: 2rem 0;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.page-header {
  text-align: center;
  margin-bottom: 3rem;
  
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
}

.search-section {
  background: white;
  padding: 2rem;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  margin-bottom: 2rem;
  
  .search-bar {
    margin-bottom: 1.5rem;
  }
  
  .filter-bar {
    display: flex;
    gap: 1rem;
    flex-wrap: wrap;
  }
}

.stats-section {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1.5rem;
  margin-bottom: 2rem;
}

.stat-card {
  background: white;
  padding: 1.5rem;
  border-radius: 12px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  text-align: center;
  
  .stat-number {
    font-size: 2rem;
    font-weight: 700;
    color: #1e3a8a;
    margin-bottom: 0.5rem;
  }
  
  .stat-label {
    color: #64748b;
    font-weight: 500;
  }
}

.articles-section {
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.loading-state,
.empty-state {
  padding: 3rem;
}

.articles-list {
  display: flex;
  flex-direction: column;
}

.article-card {
  padding: 2rem;
  border-bottom: 1px solid #e2e8f0;
  cursor: pointer;
  transition: all 0.3s ease;
  
  &:hover {
    background: #f8fafc;
    transform: translateX(4px);
  }
  
  &:last-child {
    border-bottom: none;
  }
}

.article-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
  
  .article-number {
    font-size: 1.2rem;
    font-weight: 700;
    color: #8b5cf6;
    background: rgba(139, 92, 246, 0.1);
    padding: 0.25rem 0.75rem;
    border-radius: 6px;
  }
  
  .article-meta {
    display: flex;
    align-items: center;
    gap: 1rem;
  }
}

.article-content {
  margin-bottom: 1.5rem;
  
  .article-title {
    font-size: 1.1rem;
    font-weight: 600;
    color: #1e3a8a;
    margin-bottom: 0.5rem;
  }
  
  .article-text {
    color: #374151;
    line-height: 1.6;
    font-size: 0.95rem;
  }
}

.article-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  
  .article-tags {
    display: flex;
    gap: 0.5rem;
    flex-wrap: wrap;
  }
  
  .article-chapter {
    color: #64748b;
    font-size: 0.875rem;
    font-weight: 500;
  }
}

@media (max-width: 768px) {
  .page-header .page-title {
    font-size: 2rem;
  }
  
  .search-section {
    padding: 1.5rem;
  }
  
  .filter-bar {
    flex-direction: column;
  }
  
  .article-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 1rem;
  }
  
  .article-footer {
    flex-direction: column;
    align-items: flex-start;
    gap: 1rem;
  }
}
</style>