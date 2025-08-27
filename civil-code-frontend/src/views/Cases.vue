<template>
  <div class="cases-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="container">
        <div class="header-content">
          <h1 class="page-title">案例库</h1>
          <p class="page-subtitle">真实案例，生动诠释法律条文</p>
        </div>
        
        <!-- 搜索和筛选区域 -->
        <div class="search-filter-section">
          <div class="search-box">
            <input 
              v-model="searchKeyword" 
              type="text" 
              placeholder="搜索案例标题、关键词..."
              class="search-input"
              @keyup.enter="handleSearch"
            />
            <button @click="handleSearch" class="search-btn">
              🔍 搜索
            </button>
          </div>
          
          <div class="filter-controls">
            <select v-model="selectedCategory" @change="handleFilter" class="filter-select">
              <option value="">全部分类</option>
              <option v-for="category in categories" :key="category.category" :value="category.category">
                {{ category.category }} ({{ category.count }})
              </option>
            </select>
            
            <select v-model="selectedDifficulty" @change="handleFilter" class="filter-select">
              <option value="">全部难度</option>
              <option value="初级">初级</option>
              <option value="中级">中级</option>
              <option value="高级">高级</option>
              <option value="专家">专家</option>
            </select>
            
            <select v-model="sortBy" @change="handleSort" class="filter-select">
              <option value="judgmentDate">按判决日期</option>
              <option value="viewCount">按浏览量</option>
              <option value="rating">按评分</option>
              <option value="createdAt">按创建时间</option>
            </select>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 统计概览 -->
    <div class="stats-overview">
      <div class="container">
        <div class="stats-grid">
          <div class="stat-card" v-for="stat in statistics" :key="stat.label">
            <div class="stat-icon">{{ stat.icon }}</div>
            <div class="stat-content">
              <div class="stat-number">{{ stat.value }}</div>
              <div class="stat-label">{{ stat.label }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 分类标签 -->
    <div class="category-tags">
      <div class="container">
        <div class="tags-wrapper">
          <button 
            v-for="category in categories" 
            :key="category.category"
            @click="selectCategory(category.category)"
            class="category-tag"
            :class="{ active: selectedCategory === category.category }"
          >
            {{ category.icon }} {{ category.category }}
            <span class="tag-count">{{ category.count }}</span>
          </button>
        </div>
      </div>
    </div>
    
    <!-- 案例列表 -->
    <div class="cases-content">
      <div class="container">
        <div class="content-layout">
          <!-- 左侧案例列表 -->
          <div class="cases-list">
            <div class="list-header">
              <h2 class="list-title">案例列表</h2>
              <div class="list-meta">
                共找到 {{ totalCases }} 个案例
              </div>
            </div>
            
            <div v-if="loading" class="loading-state">
              <div class="loading-spinner"></div>
              <p>正在加载案例...</p>
            </div>
            
            <div v-else-if="cases.length === 0" class="empty-state">
              <div class="empty-icon">📚</div>
              <h3>暂无案例</h3>
              <p>请尝试调整搜索条件</p>
            </div>
            
            <div v-else class="case-items">
              <div 
                v-for="caseItem in cases" 
                :key="caseItem.id"
                @click="selectCase(caseItem)"
                class="case-item"
                :class="{ active: selectedCase?.id === caseItem.id }"
              >
                <div class="case-header">
                  <h3 class="case-title">{{ caseItem.title }}</h3>
                  <div class="case-meta">
                    <span class="case-type">{{ caseItem.caseType }}</span>
                    <span class="case-difficulty" :class="`difficulty-${caseItem.difficultyLevel}`">
                      {{ caseItem.difficultyLevel }}
                    </span>
                  </div>
                </div>
                
                <div class="case-summary">
                  {{ caseItem.summary }}
                </div>
                
                <div class="case-details">
                  <div class="case-parties">
                    <span class="party">{{ caseItem.parties?.plaintiff }}</span>
                    <span class="vs">vs</span>
                    <span class="party">{{ caseItem.parties?.defendant }}</span>
                  </div>
                  
                  <div class="case-articles">
                    <span v-for="article in caseItem.relatedArticles" :key="article" class="article-tag">
                      {{ article }}
                    </span>
                  </div>
                </div>
                
                <div class="case-footer">
                  <div class="case-stats">
                    <span class="stat">👁️ {{ caseItem.viewCount }}</span>
                    <span class="stat">⭐ {{ caseItem.rating }}</span>
                    <span class="stat">❤️ {{ caseItem.favoriteCount }}</span>
                  </div>
                  
                  <div class="case-date">
                    {{ formatDate(caseItem.judgmentDate) }}
                  </div>
                </div>
                
                <div v-if="caseItem.hasMultimedia" class="multimedia-indicator">
                  📎 包含多媒体内容
                </div>
              </div>
            </div>
            
            <!-- 分页 -->
            <div v-if="totalPages > 1" class="pagination">
              <button 
                @click="changePage(currentPage - 1)"
                :disabled="currentPage === 1"
                class="page-btn"
              >
                上一页
              </button>
              
              <span class="page-info">
                第 {{ currentPage }} 页，共 {{ totalPages }} 页
              </span>
              
              <button 
                @click="changePage(currentPage + 1)"
                :disabled="currentPage === totalPages"
                class="page-btn"
              >
                下一页
              </button>
            </div>
          </div>
          
          <!-- 右侧案例详情 -->
          <div class="case-detail-panel" v-if="selectedCase">
            <CaseDetailView 
              :case-data="selectedCase"
              @close="selectedCase = null"
              @favorite="handleFavorite"
              @rate="handleRate"
            />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import CaseDetailView from '@/components/cases/CaseDetailView.vue'
import { CaseApi } from '@/api/case'

// 响应式数据
const loading = ref(false)
const searchKeyword = ref('')
const selectedCategory = ref('')
const selectedDifficulty = ref('')
const sortBy = ref('judgmentDate')
const currentPage = ref(1)
const pageSize = ref(10)

const cases = ref([])
const selectedCase = ref(null)
const categories = ref([])
const totalCases = ref(0)

// 统计数据
const statistics = ref([
  { icon: '📚', label: '总案例数', value: '10,000+' },
  { icon: '⚖️', label: '涉及法条', value: '1,260' },
  { icon: '🏛️', label: '审理法院', value: '500+' },
  { icon: '📈', label: '月更新', value: '200+' }
])

// 计算属性
const totalPages = computed(() => Math.ceil(totalCases.value / pageSize.value))

// 方法
const handleSearch = async () => {
  loading.value = true
  try {
    await loadCases()
  } finally {
    loading.value = false
  }
}

const handleFilter = async () => {
  currentPage.value = 1
  await loadCases()
}

const handleSort = async () => {
  await loadCases()
}

const selectCategory = (category: string) => {
  selectedCategory.value = selectedCategory.value === category ? '' : category
  handleFilter()
}

const selectCase = async (caseItem: any) => {
  selectedCase.value = caseItem
  // 这里可以加载案例详情
  try {
    // const detail = await caseApi.getCaseDetail(caseItem.id)
    // selectedCase.value = detail
  } catch (error) {
    console.error('加载案例详情失败:', error)
  }
}

const changePage = (page: number) => {
  if (page >= 1 && page <= totalPages.value) {
    currentPage.value = page
    loadCases()
  }
}

const handleFavorite = (caseId: number) => {
  console.log('收藏案例:', caseId)
  // 实现收藏逻辑
}

const handleRate = (caseId: number, rating: number) => {
  console.log('评价案例:', caseId, rating)
  // 实现评价逻辑
}

const formatDate = (date: string) => {
  return new Date(date).toLocaleDateString('zh-CN')
}

const loadCases = async () => {
  loading.value = true
  try {
    // 调用真实API
    const response = await CaseApi.getCases({
      page: currentPage.value - 1, // 后端通常从0开始
      size: pageSize.value,
      caseType: selectedCategory.value || undefined,
      keyword: searchKeyword.value || undefined,
      sortBy: sortBy.value,
      sortDirection: 'desc'
    })
    
    if (response.data) {
      cases.value = response.data.content || []
      totalCases.value = response.data.totalElements || 0
    }
  } catch (error) {
    console.error('加载案例失败:', error)
    // 如果API调用失败，使用模拟数据作为后备
    cases.value = [
      {
        id: 1,
        caseNumber: 'CASE-2024-001',
        title: '小区停车位归属纠纷案',
        caseType: '物权纠纷',
        summary: '业主与物业公司就小区停车位归属产生争议，涉及建筑区划内停车位的权属认定问题...',
        parties: {
          plaintiff: '张某',
          defendant: '某物业公司'
        },
        relatedArticles: ['第275条', '第276条'],
        difficultyLevel: '中级',
        viewCount: 1250,
        rating: 4.5,
        favoriteCount: 89,
        judgmentDate: '2024-01-15',
        hasMultimedia: true
      },
      {
        id: 2,
        caseNumber: 'CASE-2024-002',
        title: '网购商品质量纠纷案',
        caseType: '合同纠纷',
        summary: '消费者通过网络购买商品后发现质量问题，要求退货退款，商家拒绝承担责任...',
        parties: {
          plaintiff: '李某',
          defendant: '某电商公司'
        },
        relatedArticles: ['第563条', '第582条'],
        difficultyLevel: '初级',
        viewCount: 890,
        rating: 4.2,
        favoriteCount: 56,
        judgmentDate: '2024-01-20',
        hasMultimedia: false
      }
    ]
    totalCases.value = 2
  } finally {
    loading.value = false
  }
}

const loadCategories = async () => {
  try {
    // 调用真实API
    const response = await CaseApi.getCategories()
    if (response.data) {
      categories.value = response.data.map(cat => ({
        category: cat.category || cat.name,
        count: cat.count || 0,
        icon: cat.icon || '📚',
        color: cat.color || '#3b82f6'
      }))
    }
  } catch (error) {
    console.error('加载分类失败:', error)
    // 如果API调用失败，使用模拟数据作为后备
    categories.value = [
      { category: '物权纠纷', count: 1250, icon: '🏠', color: '#3b82f6' },
      { category: '合同纠纷', count: 2100, icon: '📝', color: '#10b981' },
      { category: '侵权责任', count: 890, icon: '⚠️', color: '#f59e0b' },
      { category: '婚姻家庭', count: 680, icon: '👨‍👩‍👧‍👦', color: '#ef4444' },
      { category: '继承纠纷', count: 420, icon: '🏛️', color: '#8b5cf6' }
    ]
  }
}

// 生命周期
onMounted(async () => {
  await Promise.all([
    loadCases(),
    loadCategories()
  ])
})
</script>

<style scoped lang="scss">
.cases-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #f8fafc, #f1f5f9);
}

.page-header {
  background: linear-gradient(135deg, #1e3a8a, #3b82f6);
  color: white;
  padding: 3rem 0 2rem;
  
  .header-content {
    text-align: center;
    margin-bottom: 2rem;
    
    .page-title {
      font-size: 2.5rem;
      font-weight: 700;
      margin-bottom: 0.5rem;
    }
    
    .page-subtitle {
      font-size: 1.2rem;
      opacity: 0.9;
    }
  }
}

.search-filter-section {
  max-width: 800px;
  margin: 0 auto;
  
  .search-box {
    display: flex;
    gap: 1rem;
    margin-bottom: 1.5rem;
    
    .search-input {
      flex: 1;
      padding: 0.75rem 1rem;
      border: none;
      border-radius: 8px;
      font-size: 1rem;
      
      &:focus {
        outline: none;
        box-shadow: 0 0 0 3px rgba(255, 255, 255, 0.3);
      }
    }
    
    .search-btn {
      padding: 0.75rem 1.5rem;
      background: rgba(255, 255, 255, 0.2);
      color: white;
      border: 1px solid rgba(255, 255, 255, 0.3);
      border-radius: 8px;
      cursor: pointer;
      transition: all 0.3s ease;
      
      &:hover {
        background: rgba(255, 255, 255, 0.3);
      }
    }
  }
  
  .filter-controls {
    display: flex;
    gap: 1rem;
    justify-content: center;
    flex-wrap: wrap;
    
    .filter-select {
      padding: 0.5rem 1rem;
      border: 1px solid rgba(255, 255, 255, 0.3);
      border-radius: 6px;
      background: rgba(255, 255, 255, 0.1);
      color: white;
      cursor: pointer;
      
      option {
        color: #333;
      }
    }
  }
}

.stats-overview {
  padding: 2rem 0;
  background: white;
  
  .stats-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
    gap: 2rem;
    
    .stat-card {
      display: flex;
      align-items: center;
      gap: 1rem;
      padding: 1.5rem;
      background: #f8fafc;
      border-radius: 12px;
      border: 1px solid #e2e8f0;
      
      .stat-icon {
        font-size: 2rem;
      }
      
      .stat-content {
        .stat-number {
          font-size: 1.5rem;
          font-weight: 700;
          color: #1e3a8a;
        }
        
        .stat-label {
          color: #6b7280;
          font-size: 0.9rem;
        }
      }
    }
  }
}

.category-tags {
  padding: 1.5rem 0;
  background: white;
  border-bottom: 1px solid #e2e8f0;
  
  .tags-wrapper {
    display: flex;
    gap: 1rem;
    flex-wrap: wrap;
    justify-content: center;
    
    .category-tag {
      display: flex;
      align-items: center;
      gap: 0.5rem;
      padding: 0.5rem 1rem;
      background: #f1f5f9;
      border: 1px solid #e2e8f0;
      border-radius: 20px;
      cursor: pointer;
      transition: all 0.3s ease;
      
      &:hover {
        background: #e2e8f0;
        transform: translateY(-1px);
      }
      
      &.active {
        background: #1e3a8a;
        color: white;
        border-color: #1e3a8a;
      }
      
      .tag-count {
        background: rgba(0, 0, 0, 0.1);
        padding: 0.2rem 0.5rem;
        border-radius: 10px;
        font-size: 0.8rem;
      }
    }
  }
}

.cases-content {
  padding: 2rem 0;
  
  .content-layout {
    display: grid;
    grid-template-columns: 1fr 400px;
    gap: 2rem;
    
    @media (max-width: 1024px) {
      grid-template-columns: 1fr;
    }
  }
}

.cases-list {
  .list-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 1.5rem;
    
    .list-title {
      font-size: 1.5rem;
      font-weight: 600;
      color: #1e3a8a;
    }
    
    .list-meta {
      color: #6b7280;
    }
  }
  
  .loading-state, .empty-state {
    text-align: center;
    padding: 3rem;
    
    .loading-spinner {
      width: 40px;
      height: 40px;
      border: 4px solid #e2e8f0;
      border-top: 4px solid #1e3a8a;
      border-radius: 50%;
      animation: spin 1s linear infinite;
      margin: 0 auto 1rem;
    }
    
    .empty-icon {
      font-size: 3rem;
      margin-bottom: 1rem;
    }
  }
  
  .case-items {
    display: flex;
    flex-direction: column;
    gap: 1rem;
    
    .case-item {
      background: white;
      border: 1px solid #e2e8f0;
      border-radius: 12px;
      padding: 1.5rem;
      cursor: pointer;
      transition: all 0.3s ease;
      position: relative;
      
      &:hover {
        border-color: #1e3a8a;
        box-shadow: 0 4px 12px rgba(30, 58, 138, 0.1);
        transform: translateY(-2px);
      }
      
      &.active {
        border-color: #1e3a8a;
        box-shadow: 0 4px 12px rgba(30, 58, 138, 0.15);
      }
      
      .case-header {
        display: flex;
        justify-content: space-between;
        align-items: flex-start;
        margin-bottom: 1rem;
        
        .case-title {
          font-size: 1.1rem;
          font-weight: 600;
          color: #1e3a8a;
          margin: 0;
          flex: 1;
        }
        
        .case-meta {
          display: flex;
          gap: 0.5rem;
          
          .case-type {
            background: #e0e7ff;
            color: #3730a3;
            padding: 0.2rem 0.5rem;
            border-radius: 4px;
            font-size: 0.8rem;
          }
          
          .case-difficulty {
            padding: 0.2rem 0.5rem;
            border-radius: 4px;
            font-size: 0.8rem;
            
            &.difficulty-初级 {
              background: #dcfce7;
              color: #166534;
            }
            
            &.difficulty-中级 {
              background: #fef3c7;
              color: #92400e;
            }
            
            &.difficulty-高级 {
              background: #fee2e2;
              color: #991b1b;
            }
            
            &.difficulty-专家 {
              background: #f3e8ff;
              color: #6b21a8;
            }
          }
        }
      }
      
      .case-summary {
        color: #4b5563;
        line-height: 1.6;
        margin-bottom: 1rem;
      }
      
      .case-details {
        margin-bottom: 1rem;
        
        .case-parties {
          display: flex;
          align-items: center;
          gap: 0.5rem;
          margin-bottom: 0.5rem;
          
          .party {
            background: #f1f5f9;
            padding: 0.2rem 0.5rem;
            border-radius: 4px;
            font-size: 0.9rem;
          }
          
          .vs {
            color: #6b7280;
            font-weight: 600;
          }
        }
        
        .case-articles {
          display: flex;
          gap: 0.5rem;
          flex-wrap: wrap;
          
          .article-tag {
            background: #1e3a8a;
            color: white;
            padding: 0.2rem 0.5rem;
            border-radius: 4px;
            font-size: 0.8rem;
          }
        }
      }
      
      .case-footer {
        display: flex;
        justify-content: space-between;
        align-items: center;
        
        .case-stats {
          display: flex;
          gap: 1rem;
          
          .stat {
            color: #6b7280;
            font-size: 0.9rem;
          }
        }
        
        .case-date {
          color: #6b7280;
          font-size: 0.9rem;
        }
      }
      
      .multimedia-indicator {
        position: absolute;
        top: 1rem;
        right: 1rem;
        background: #10b981;
        color: white;
        padding: 0.2rem 0.5rem;
        border-radius: 4px;
        font-size: 0.8rem;
      }
    }
  }
  
  .pagination {
    display: flex;
    justify-content: center;
    align-items: center;
    gap: 1rem;
    margin-top: 2rem;
    
    .page-btn {
      padding: 0.5rem 1rem;
      background: #1e3a8a;
      color: white;
      border: none;
      border-radius: 6px;
      cursor: pointer;
      transition: all 0.3s ease;
      
      &:hover:not(:disabled) {
        background: #3b82f6;
      }
      
      &:disabled {
        background: #9ca3af;
        cursor: not-allowed;
      }
    }
    
    .page-info {
      color: #6b7280;
    }
  }
}

.case-detail-panel {
  background: white;
  border-radius: 12px;
  border: 1px solid #e2e8f0;
  height: fit-content;
  position: sticky;
  top: 2rem;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

// 响应式设计
@media (max-width: 768px) {
  .page-header {
    padding: 2rem 0 1.5rem;
    
    .header-content .page-title {
      font-size: 2rem;
    }
  }
  
  .search-filter-section {
    .search-box {
      flex-direction: column;
    }
    
    .filter-controls {
      .filter-select {
        flex: 1;
        min-width: 120px;
      }
    }
  }
  
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .category-tags .tags-wrapper {
    justify-content: flex-start;
    overflow-x: auto;
    padding-bottom: 0.5rem;
  }
  
  .content-layout {
    grid-template-columns: 1fr;
  }
  
  .case-detail-panel {
    position: static;
  }
}
</style>