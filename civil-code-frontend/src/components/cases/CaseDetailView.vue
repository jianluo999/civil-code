<template>
  <div class="case-detail-view">
    <!-- 头部操作栏 -->
    <div class="detail-header">
      <div class="header-left">
        <h2 class="case-title">{{ caseData.title }}</h2>
        <div class="case-meta">
          <span class="case-number">{{ caseData.caseNumber }}</span>
          <span class="case-type">{{ caseData.caseType }}</span>
        </div>
      </div>
      
      <div class="header-actions">
        <button @click="toggleFavorite" class="action-btn" :class="{ active: isFavorited }">
          {{ isFavorited ? '❤️' : '🤍' }} {{ isFavorited ? '已收藏' : '收藏' }}
        </button>
        <button @click="showRatingModal = true" class="action-btn">
          ⭐ 评价
        </button>
        <button @click="$emit('close')" class="close-btn">
          ✕
        </button>
      </div>
    </div>
    
    <!-- 案例内容 -->
    <div class="detail-content">
      <!-- 案例概要 -->
      <section class="content-section">
        <h3 class="section-title">案例概要</h3>
        <div class="case-summary">
          {{ caseData.summary }}
        </div>
        
        <div class="case-basic-info">
          <div class="info-grid">
            <div class="info-item">
              <label>判决日期</label>
              <span>{{ formatDate(caseData.judgmentDate) }}</span>
            </div>
            <div class="info-item">
              <label>难度等级</label>
              <span class="difficulty-badge" :class="`difficulty-${caseData.difficultyLevel}`">
                {{ caseData.difficultyLevel }}
              </span>
            </div>
            <div class="info-item">
              <label>浏览次数</label>
              <span>{{ caseData.viewCount }}</span>
            </div>
            <div class="info-item">
              <label>案例评分</label>
              <span class="rating">
                ⭐ {{ caseData.rating }} / 5.0
              </span>
            </div>
          </div>
        </div>
      </section>
      
      <!-- 当事人信息 -->
      <section class="content-section">
        <h3 class="section-title">当事人信息</h3>
        <div class="parties-info">
          <div class="party-item">
            <div class="party-label">原告</div>
            <div class="party-name">{{ caseData.parties?.plaintiff }}</div>
          </div>
          <div class="vs-divider">VS</div>
          <div class="party-item">
            <div class="party-label">被告</div>
            <div class="party-name">{{ caseData.parties?.defendant }}</div>
          </div>
          <div v-if="caseData.parties?.thirdParty" class="party-item">
            <div class="party-label">第三人</div>
            <div class="party-name">{{ caseData.parties.thirdParty }}</div>
          </div>
        </div>
      </section>
      
      <!-- 涉及法条 -->
      <section class="content-section">
        <h3 class="section-title">涉及法条</h3>
        <div class="legal-articles">
          <div 
            v-for="article in caseData.relatedArticles" 
            :key="article"
            class="article-item"
            @click="showArticleDetail(article)"
          >
            <div class="article-number">{{ article }}</div>
            <div class="article-preview">
              点击查看条文内容
            </div>
          </div>
        </div>
      </section>
      
      <!-- 案例标签 -->
      <section class="content-section" v-if="caseData.tags?.length">
        <h3 class="section-title">案例标签</h3>
        <div class="case-tags">
          <span v-for="tag in caseData.tags" :key="tag" class="tag">
            {{ tag }}
          </span>
        </div>
      </section>
      
      <!-- 多媒体内容 -->
      <section class="content-section" v-if="caseData.hasMultimedia">
        <h3 class="section-title">多媒体内容</h3>
        <div class="multimedia-content">
          <div class="media-placeholder">
            📎 此案例包含图片、视频等多媒体内容
          </div>
        </div>
      </section>
      
      <!-- 学习建议 -->
      <section class="content-section">
        <h3 class="section-title">学习建议</h3>
        <div class="learning-suggestions">
          <div class="suggestion-item">
            <div class="suggestion-icon">💡</div>
            <div class="suggestion-content">
              <h4>重点关注</h4>
              <p>理解物权确认的法律要件和举证责任分配</p>
            </div>
          </div>
          <div class="suggestion-item">
            <div class="suggestion-icon">📚</div>
            <div class="suggestion-content">
              <h4>延伸学习</h4>
              <p>建议学习相关的物权保护和侵权责任条文</p>
            </div>
          </div>
          <div class="suggestion-item">
            <div class="suggestion-icon">⚠️</div>
            <div class="suggestion-content">
              <h4>实务提醒</h4>
              <p>在类似纠纷中要注意收集和保存相关证据</p>
            </div>
          </div>
        </div>
      </section>
      
      <!-- 相关案例推荐 -->
      <section class="content-section">
        <h3 class="section-title">相关案例推荐</h3>
        <div class="related-cases">
          <div class="related-case-item" v-for="i in 3" :key="i">
            <div class="related-case-title">
              相关案例标题 {{ i }}
            </div>
            <div class="related-case-similarity">
              相似度: 85%
            </div>
          </div>
        </div>
      </section>
    </div>
    
    <!-- 评价弹窗 -->
    <div v-if="showRatingModal" class="rating-modal-overlay" @click="showRatingModal = false">
      <div class="rating-modal" @click.stop>
        <div class="modal-header">
          <h3>评价案例</h3>
          <button @click="showRatingModal = false" class="modal-close">✕</button>
        </div>
        
        <div class="modal-content">
          <div class="rating-section">
            <label>案例评分</label>
            <div class="star-rating">
              <span 
                v-for="star in 5" 
                :key="star"
                @click="userRating = star"
                class="star"
                :class="{ active: star <= userRating }"
              >
                ⭐
              </span>
            </div>
          </div>
          
          <div class="comment-section">
            <label>评价内容（可选）</label>
            <textarea 
              v-model="userComment" 
              placeholder="分享您对这个案例的看法..."
              class="comment-textarea"
            ></textarea>
          </div>
        </div>
        
        <div class="modal-actions">
          <button @click="showRatingModal = false" class="cancel-btn">取消</button>
          <button @click="submitRating" class="submit-btn">提交评价</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'

interface Props {
  caseData: any
}

const props = defineProps<Props>()
const emit = defineEmits<{
  close: []
  favorite: [caseId: number]
  rate: [caseId: number, rating: number, comment?: string]
}>()

// 响应式数据
const isFavorited = ref(false)
const showRatingModal = ref(false)
const userRating = ref(0)
const userComment = ref('')

// 方法
const toggleFavorite = () => {
  isFavorited.value = !isFavorited.value
  emit('favorite', props.caseData.id)
}

const submitRating = () => {
  if (userRating.value > 0) {
    emit('rate', props.caseData.id, userRating.value, userComment.value)
    showRatingModal.value = false
    userRating.value = 0
    userComment.value = ''
  }
}

const formatDate = (date: string) => {
  return new Date(date).toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  })
}

const showArticleDetail = (article: string) => {
  console.log('查看法条详情:', article)
  // 这里可以打开法条详情弹窗或跳转到法条页面
}
</script>

<style scoped lang="scss">
.case-detail-view {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: white;
  border-radius: 12px;
  overflow: hidden;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 1.5rem;
  border-bottom: 1px solid #e2e8f0;
  background: #f8fafc;
  
  .header-left {
    flex: 1;
    
    .case-title {
      font-size: 1.3rem;
      font-weight: 600;
      color: #1e3a8a;
      margin: 0 0 0.5rem 0;
      line-height: 1.4;
    }
    
    .case-meta {
      display: flex;
      gap: 1rem;
      
      .case-number {
        color: #6b7280;
        font-size: 0.9rem;
      }
      
      .case-type {
        background: #e0e7ff;
        color: #3730a3;
        padding: 0.2rem 0.5rem;
        border-radius: 4px;
        font-size: 0.8rem;
      }
    }
  }
  
  .header-actions {
    display: flex;
    gap: 0.5rem;
    
    .action-btn {
      padding: 0.5rem 1rem;
      border: 1px solid #d1d5db;
      background: white;
      border-radius: 6px;
      cursor: pointer;
      transition: all 0.3s ease;
      font-size: 0.9rem;
      
      &:hover {
        background: #f3f4f6;
      }
      
      &.active {
        background: #fef2f2;
        border-color: #fca5a5;
        color: #dc2626;
      }
    }
    
    .close-btn {
      padding: 0.5rem;
      border: none;
      background: none;
      cursor: pointer;
      font-size: 1.2rem;
      color: #6b7280;
      
      &:hover {
        color: #374151;
      }
    }
  }
}

.detail-content {
  flex: 1;
  overflow-y: auto;
  padding: 1.5rem;
  
  .content-section {
    margin-bottom: 2rem;
    
    &:last-child {
      margin-bottom: 0;
    }
    
    .section-title {
      font-size: 1.1rem;
      font-weight: 600;
      color: #1e3a8a;
      margin-bottom: 1rem;
      display: flex;
      align-items: center;
      
      &::before {
        content: '';
        width: 4px;
        height: 1.2rem;
        background: #1e3a8a;
        margin-right: 0.5rem;
        border-radius: 2px;
      }
    }
  }
}

.case-summary {
  color: #4b5563;
  line-height: 1.7;
  margin-bottom: 1.5rem;
}

.case-basic-info {
  .info-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 1rem;
    
    .info-item {
      display: flex;
      flex-direction: column;
      gap: 0.3rem;
      
      label {
        font-size: 0.9rem;
        color: #6b7280;
        font-weight: 500;
      }
      
      span {
        font-weight: 600;
        color: #374151;
      }
      
      .difficulty-badge {
        padding: 0.2rem 0.5rem;
        border-radius: 4px;
        font-size: 0.8rem;
        width: fit-content;
        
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
      
      .rating {
        color: #f59e0b;
      }
    }
  }
}

.parties-info {
  display: flex;
  align-items: center;
  gap: 1.5rem;
  flex-wrap: wrap;
  
  .party-item {
    text-align: center;
    
    .party-label {
      font-size: 0.9rem;
      color: #6b7280;
      margin-bottom: 0.3rem;
    }
    
    .party-name {
      font-weight: 600;
      color: #1e3a8a;
      padding: 0.5rem 1rem;
      background: #f0f9ff;
      border-radius: 6px;
    }
  }
  
  .vs-divider {
    font-weight: 700;
    color: #ef4444;
    font-size: 1.2rem;
  }
}

.legal-articles {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  
  .article-item {
    display: flex;
    align-items: center;
    gap: 1rem;
    padding: 0.75rem;
    background: #f8fafc;
    border: 1px solid #e2e8f0;
    border-radius: 6px;
    cursor: pointer;
    transition: all 0.3s ease;
    
    &:hover {
      background: #f0f9ff;
      border-color: #3b82f6;
    }
    
    .article-number {
      background: #1e3a8a;
      color: white;
      padding: 0.3rem 0.6rem;
      border-radius: 4px;
      font-weight: 600;
      font-size: 0.9rem;
    }
    
    .article-preview {
      color: #6b7280;
      font-size: 0.9rem;
    }
  }
}

.case-tags {
  display: flex;
  gap: 0.5rem;
  flex-wrap: wrap;
  
  .tag {
    background: #e0e7ff;
    color: #3730a3;
    padding: 0.3rem 0.6rem;
    border-radius: 4px;
    font-size: 0.8rem;
  }
}

.multimedia-content {
  .media-placeholder {
    padding: 2rem;
    background: #f9fafb;
    border: 2px dashed #d1d5db;
    border-radius: 8px;
    text-align: center;
    color: #6b7280;
  }
}

.learning-suggestions {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  
  .suggestion-item {
    display: flex;
    gap: 1rem;
    padding: 1rem;
    background: #f8fafc;
    border-radius: 8px;
    border-left: 4px solid #3b82f6;
    
    .suggestion-icon {
      font-size: 1.5rem;
      flex-shrink: 0;
    }
    
    .suggestion-content {
      h4 {
        font-size: 1rem;
        font-weight: 600;
        color: #1e3a8a;
        margin-bottom: 0.3rem;
      }
      
      p {
        color: #4b5563;
        line-height: 1.5;
        margin: 0;
      }
    }
  }
}

.related-cases {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  
  .related-case-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 0.75rem;
    background: #f8fafc;
    border-radius: 6px;
    cursor: pointer;
    transition: all 0.3s ease;
    
    &:hover {
      background: #f0f9ff;
    }
    
    .related-case-title {
      color: #1e3a8a;
      font-weight: 500;
    }
    
    .related-case-similarity {
      color: #10b981;
      font-size: 0.9rem;
      font-weight: 600;
    }
  }
}

// 评价弹窗样式
.rating-modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.rating-modal {
  background: white;
  border-radius: 12px;
  width: 90%;
  max-width: 400px;
  max-height: 80vh;
  overflow: hidden;
  
  .modal-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 1.5rem;
    border-bottom: 1px solid #e2e8f0;
    
    h3 {
      margin: 0;
      color: #1e3a8a;
    }
    
    .modal-close {
      background: none;
      border: none;
      font-size: 1.2rem;
      cursor: pointer;
      color: #6b7280;
    }
  }
  
  .modal-content {
    padding: 1.5rem;
    
    .rating-section {
      margin-bottom: 1.5rem;
      
      label {
        display: block;
        margin-bottom: 0.5rem;
        font-weight: 500;
        color: #374151;
      }
      
      .star-rating {
        display: flex;
        gap: 0.2rem;
        
        .star {
          font-size: 1.5rem;
          cursor: pointer;
          opacity: 0.3;
          transition: all 0.2s ease;
          
          &.active {
            opacity: 1;
          }
          
          &:hover {
            opacity: 0.8;
          }
        }
      }
    }
    
    .comment-section {
      label {
        display: block;
        margin-bottom: 0.5rem;
        font-weight: 500;
        color: #374151;
      }
      
      .comment-textarea {
        width: 100%;
        min-height: 80px;
        padding: 0.75rem;
        border: 1px solid #d1d5db;
        border-radius: 6px;
        resize: vertical;
        font-family: inherit;
        
        &:focus {
          outline: none;
          border-color: #3b82f6;
          box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
        }
      }
    }
  }
  
  .modal-actions {
    display: flex;
    gap: 1rem;
    padding: 1.5rem;
    border-top: 1px solid #e2e8f0;
    
    .cancel-btn, .submit-btn {
      flex: 1;
      padding: 0.75rem;
      border-radius: 6px;
      cursor: pointer;
      transition: all 0.3s ease;
    }
    
    .cancel-btn {
      background: #f3f4f6;
      border: 1px solid #d1d5db;
      color: #374151;
      
      &:hover {
        background: #e5e7eb;
      }
    }
    
    .submit-btn {
      background: #1e3a8a;
      border: 1px solid #1e3a8a;
      color: white;
      
      &:hover {
        background: #3b82f6;
      }
    }
  }
}

// 响应式设计
@media (max-width: 768px) {
  .detail-header {
    flex-direction: column;
    gap: 1rem;
    
    .header-actions {
      width: 100%;
      justify-content: space-between;
    }
  }
  
  .case-basic-info .info-grid {
    grid-template-columns: 1fr;
  }
  
  .parties-info {
    flex-direction: column;
    gap: 1rem;
  }
  
  .rating-modal {
    width: 95%;
    margin: 1rem;
  }
}
</style>