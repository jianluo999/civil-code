<template>
  <div class="legal-poetry-display" :class="displayMode">
    <!-- 诗句展示区 -->
    <div class="poetry-container" :style="containerStyle">
      <!-- 古代智慧 -->
      <div v-if="showAncientWisdom" class="ancient-wisdom-section">
        <div class="wisdom-header">
          <div class="dynasty-seal">{{ ancientWisdom.dynasty }}</div>
          <div class="wisdom-title">古代法理</div>
        </div>
        <div class="ancient-quote">
          <div class="quote-text">{{ ancientWisdom.quote }}</div>
          <div class="quote-author">—— {{ ancientWisdom.author }}</div>
          <div class="quote-context">{{ ancientWisdom.context }}</div>
        </div>
      </div>
      
      <!-- 现代诗句 -->
      <div class="modern-poetry-section">
        <div class="poetry-header">
          <div class="poetry-icon">⚖️</div>
          <div class="poetry-title">法理诗韵</div>
        </div>
        <div class="poetry-content">
          <div class="verse-lines">
            <div 
              v-for="(line, index) in verseLines" 
              :key="index"
              class="verse-line"
              :style="{ animationDelay: `${index * 0.5}s` }"
            >
              {{ line }}
            </div>
          </div>
          <div class="poetry-metadata">
            <div class="legal-concept">{{ poetry.legalConcept }}</div>
            <div class="creation-time">{{ formatTime(poetry.createdAt) }}</div>
          </div>
        </div>
      </div>
      
      <!-- 古今对话桥梁 -->
      <div v-if="showDialogue" class="wisdom-bridge">
        <div class="bridge-visual">
          <div class="ancient-side">
            <div class="time-label">古</div>
            <div class="wisdom-essence">{{ ancientWisdom.essence }}</div>
          </div>
          <div class="bridge-connection">
            <div class="connection-line"></div>
            <div class="bridge-icon">🌉</div>
            <div class="flow-particles">
              <div 
                v-for="particle in 5" 
                :key="particle"
                class="wisdom-particle"
                :style="{ animationDelay: `${particle * 0.3}s` }"
              ></div>
            </div>
          </div>
          <div class="modern-side">
            <div class="time-label">今</div>
            <div class="modern-interpretation">{{ poetry.modernInterpretation }}</div>
          </div>
        </div>
      </div>
      
      <!-- 法理美学元素 -->
      <div class="aesthetic-elements">
        <!-- 书法效果 -->
        <div v-if="showCalligraphy" class="calligraphy-overlay">
          <svg class="calligraphy-svg" viewBox="0 0 400 200">
            <path 
              v-for="(stroke, index) in calligraphyStrokes"
              :key="index"
              :d="stroke.path"
              class="calligraphy-stroke"
              :style="{ 
                animationDelay: `${index * 0.2}s`,
                strokeWidth: stroke.width 
              }"
            />
          </svg>
        </div>
        
        <!-- 印章效果 -->
        <div v-if="showSeal" class="traditional-seal">
          <div class="seal-border"></div>
          <div class="seal-text">{{ sealText }}</div>
        </div>
        
        <!-- 竹简效果 -->
        <div v-if="displayMode === 'scroll'" class="bamboo-scroll">
          <div class="scroll-rod left-rod"></div>
          <div class="scroll-rod right-rod"></div>
          <div class="scroll-texture"></div>
        </div>
      </div>
    </div>
    
    <!-- 交互控制 -->
    <div class="poetry-controls">
      <button 
        @click="toggleAncientWisdom" 
        class="control-btn"
        :class="{ active: showAncientWisdom }"
      >
        古代智慧
      </button>
      <button 
        @click="toggleDialogue" 
        class="control-btn"
        :class="{ active: showDialogue }"
      >
        古今对话
      </button>
      <button 
        @click="toggleCalligraphy" 
        class="control-btn"
        :class="{ active: showCalligraphy }"
      >
        书法美学
      </button>
      <button 
        @click="generateNewPoetry" 
        class="control-btn generate-btn"
      >
        重新生成
      </button>
    </div>
    
    <!-- 背景装饰 -->
    <div class="decorative-background">
      <div class="ink-wash-effect"></div>
      <div class="paper-texture"></div>
      <div class="golden-ratio-grid"></div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch, onMounted } from 'vue'

interface AncientWisdom {
  dynasty: string
  quote: string
  author: string
  context: string
  essence: string
}

interface LegalPoetry {
  verse: string
  legalConcept: string
  modernInterpretation: string
  createdAt: Date
  emotion: 'solemn' | 'warm' | 'harmonious' | 'inspiring'
  rhythm: {
    pattern: string
    beats: number[]
  }
}

interface CalligraphyStroke {
  path: string
  width: number
}

interface Props {
  poetry: LegalPoetry
  ancientWisdom?: AncientWisdom
  displayMode?: 'modern' | 'traditional' | 'scroll'
  autoPlay?: boolean
  showControls?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  displayMode: 'modern',
  autoPlay: true,
  showControls: true
})

const emit = defineEmits<{
  'poetry-change': [poetry: LegalPoetry]
  'wisdom-connect': [ancient: AncientWisdom, modern: LegalPoetry]
}>()

// 响应式状态
const showAncientWisdom = ref(!!props.ancientWisdom)
const showDialogue = ref(false)
const showCalligraphy = ref(props.displayMode === 'traditional')
const showSeal = ref(props.displayMode !== 'modern')

// 计算属性
const verseLines = computed(() => {
  return props.poetry.verse.split(/[，。；！？]/).filter(line => line.trim())
})

const containerStyle = computed(() => {
  const emotionColors = {
    solemn: { primary: '#374151', secondary: '#6b7280', accent: '#d1d5db' },
    warm: { primary: '#92400e', secondary: '#d97706', accent: '#fbbf24' },
    harmonious: { primary: '#065f46', secondary: '#059669', accent: '#34d399' },
    inspiring: { primary: '#1e3a8a', secondary: '#3b82f6', accent: '#93c5fd' }
  }
  
  const colors = emotionColors[props.poetry.emotion]
  return {
    '--primary-color': colors.primary,
    '--secondary-color': colors.secondary,
    '--accent-color': colors.accent
  }
})

const sealText = computed(() => {
  const concepts = {
    '权利': '权',
    '义务': '义', 
    '正义': '正',
    '公平': '公',
    '法理': '法'
  }
  return concepts[props.poetry.legalConcept as keyof typeof concepts] || '法'
})

// 书法笔画数据
const calligraphyStrokes = ref<CalligraphyStroke[]>([])

// 诗句库
const poetryLibrary = [
  {
    verse: '权利如星辰，照耀每个人的夜空，义务似大地，承载社会的根基',
    legalConcept: '权利义务',
    modernInterpretation: '现代民法典确立了权利与义务的对等关系，体现了法律的平衡之美',
    createdAt: new Date(),
    emotion: 'solemn' as const,
    rhythm: { pattern: '七言', beats: [7, 7, 7, 7] }
  },
  {
    verse: '正义若天平，在动态中寻求平衡，公平如江河，润泽万物而不争',
    legalConcept: '正义公平',
    modernInterpretation: '司法实践中的正义不是静态的，而是在具体案件中实现动态平衡',
    createdAt: new Date(),
    emotion: 'harmonious' as const,
    rhythm: { pattern: '七言', beats: [7, 7, 7, 7] }
  },
  {
    verse: '法律如明灯，指引人生的方向，道德为基石，筑就社会的和谐',
    legalConcept: '法理道德',
    modernInterpretation: '法律与道德相辅相成，共同构建现代文明社会的价值体系',
    createdAt: new Date(),
    emotion: 'inspiring' as const,
    rhythm: { pattern: '七言', beats: [7, 7, 7, 7] }
  }
]

const ancientWisdomLibrary = [
  {
    dynasty: '春秋',
    quote: '礼者，所以定亲疏，决嫌疑，别同异，明是非也',
    author: '荀子',
    context: '《荀子·礼论》',
    essence: '礼制规范社会秩序'
  },
  {
    dynasty: '汉代',
    quote: '法者，天下之程式也，万事之仪表也',
    author: '管子',
    context: '《管子·明法》',
    essence: '法律是社会的标准'
  },
  {
    dynasty: '唐代',
    quote: '法令者，民之命也，为治之本也',
    author: '商鞅',
    context: '《商君书·定分》',
    essence: '法令关乎民生根本'
  }
]

// 方法
const toggleAncientWisdom = () => {
  showAncientWisdom.value = !showAncientWisdom.value
}

const toggleDialogue = () => {
  showDialogue.value = !showDialogue.value
  if (showDialogue.value && !showAncientWisdom.value) {
    showAncientWisdom.value = true
  }
}

const toggleCalligraphy = () => {
  showCalligraphy.value = !showCalligraphy.value
  if (showCalligraphy.value) {
    generateCalligraphy()
  }
}

const generateNewPoetry = () => {
  const randomPoetry = poetryLibrary[Math.floor(Math.random() * poetryLibrary.length)]
  emit('poetry-change', randomPoetry)
}

const generateCalligraphy = () => {
  // 简化的书法笔画生成
  calligraphyStrokes.value = [
    { path: 'M50,50 Q100,30 150,50 T250,50', width: 3 },
    { path: 'M80,20 L80,80 M60,50 L100,50', width: 2 },
    { path: 'M200,30 Q220,50 200,70 Q180,50 200,30', width: 2.5 }
  ]
}

const formatTime = (date: Date) => {
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  })
}

// 监听器
watch(() => props.poetry, () => {
  if (showCalligraphy.value) {
    generateCalligraphy()
  }
}, { deep: true })

onMounted(() => {
  if (props.autoPlay) {
    setTimeout(() => {
      showDialogue.value = true
    }, 2000)
  }
  
  if (showCalligraphy.value) {
    generateCalligraphy()
  }
})
</script>

<style scoped lang="scss">
.legal-poetry-display {
  position: relative;
  width: 100%;
  max-width: 800px;
  margin: 0 auto;
  padding: 30px;
  border-radius: 16px;
  overflow: hidden;
  
  &.traditional {
    background: linear-gradient(135deg, #fef7cd, #fef3c7);
    box-shadow: inset 0 0 50px rgba(146, 64, 14, 0.1);
  }
  
  &.scroll {
    background: linear-gradient(to right, #8b4513, #deb887, #8b4513);
    padding: 40px 60px;
  }
  
  &.modern {
    background: linear-gradient(135deg, #f8fafc, #f1f5f9);
    border: 1px solid #e2e8f0;
  }
}

.poetry-container {
  position: relative;
  z-index: 2;
}

// 古代智慧区域
.ancient-wisdom-section {
  margin-bottom: 40px;
  padding: 24px;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 12px;
  border-left: 4px solid var(--primary-color);
  
  .wisdom-header {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 16px;
    
    .dynasty-seal {
      background: var(--primary-color);
      color: white;
      padding: 4px 12px;
      border-radius: 20px;
      font-size: 12px;
      font-weight: 600;
    }
    
    .wisdom-title {
      font-size: 18px;
      font-weight: 600;
      color: var(--primary-color);
    }
  }
  
  .ancient-quote {
    .quote-text {
      font-size: 20px;
      line-height: 1.8;
      color: #374151;
      margin-bottom: 12px;
      font-family: 'KaiTi', serif;
      text-align: center;
    }
    
    .quote-author {
      text-align: right;
      color: #6b7280;
      font-size: 16px;
      margin-bottom: 8px;
    }
    
    .quote-context {
      text-align: right;
      color: #9ca3af;
      font-size: 14px;
      font-style: italic;
    }
  }
}

// 现代诗句区域
.modern-poetry-section {
  margin-bottom: 30px;
  
  .poetry-header {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 20px;
    
    .poetry-icon {
      font-size: 24px;
    }
    
    .poetry-title {
      font-size: 20px;
      font-weight: 600;
      color: var(--primary-color);
    }
  }
  
  .poetry-content {
    .verse-lines {
      margin-bottom: 20px;
      
      .verse-line {
        font-size: 18px;
        line-height: 2;
        color: #1f2937;
        text-align: center;
        margin-bottom: 8px;
        opacity: 0;
        animation: verse-appear 0.8s ease-out forwards;
        font-weight: 500;
      }
    }
    
    .poetry-metadata {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding-top: 16px;
      border-top: 1px solid #e5e7eb;
      
      .legal-concept {
        background: var(--accent-color);
        color: var(--primary-color);
        padding: 4px 12px;
        border-radius: 16px;
        font-size: 14px;
        font-weight: 500;
      }
      
      .creation-time {
        color: #6b7280;
        font-size: 14px;
      }
    }
  }
}

// 古今对话桥梁
.wisdom-bridge {
  margin: 40px 0;
  
  .bridge-visual {
    display: grid;
    grid-template-columns: 1fr auto 1fr;
    gap: 20px;
    align-items: center;
    
    .ancient-side, .modern-side {
      padding: 20px;
      border-radius: 12px;
      text-align: center;
      
      .time-label {
        font-size: 24px;
        font-weight: bold;
        color: var(--primary-color);
        margin-bottom: 12px;
      }
      
      .wisdom-essence, .modern-interpretation {
        font-size: 14px;
        line-height: 1.6;
        color: #4b5563;
      }
    }
    
    .ancient-side {
      background: linear-gradient(135deg, #fef7cd, #fde68a);
    }
    
    .modern-side {
      background: linear-gradient(135deg, #dbeafe, #bfdbfe);
    }
    
    .bridge-connection {
      position: relative;
      display: flex;
      flex-direction: column;
      align-items: center;
      
      .connection-line {
        width: 60px;
        height: 2px;
        background: linear-gradient(to right, var(--primary-color), var(--secondary-color));
        margin-bottom: 8px;
      }
      
      .bridge-icon {
        font-size: 20px;
        margin-bottom: 8px;
      }
      
      .flow-particles {
        position: absolute;
        width: 100%;
        height: 2px;
        top: 0;
        
        .wisdom-particle {
          position: absolute;
          width: 4px;
          height: 4px;
          background: var(--accent-color);
          border-radius: 50%;
          animation: particle-flow 2s linear infinite;
        }
      }
    }
  }
}

// 美学元素
.aesthetic-elements {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 1;
}

.calligraphy-overlay {
  position: absolute;
  top: 20px;
  right: 20px;
  width: 200px;
  height: 100px;
  opacity: 0.3;
  
  .calligraphy-svg {
    width: 100%;
    height: 100%;
    
    .calligraphy-stroke {
      stroke: var(--primary-color);
      fill: none;
      stroke-linecap: round;
      stroke-linejoin: round;
      stroke-dasharray: 200;
      stroke-dashoffset: 200;
      animation: calligraphy-draw 2s ease-out forwards;
    }
  }
}

.traditional-seal {
  position: absolute;
  bottom: 20px;
  right: 20px;
  width: 60px;
  height: 60px;
  background: #dc2626;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  transform: rotate(-5deg);
  
  .seal-border {
    position: absolute;
    width: 90%;
    height: 90%;
    border: 2px solid #fef2f2;
    border-radius: 4px;
  }
  
  .seal-text {
    color: #fef2f2;
    font-size: 24px;
    font-weight: bold;
    font-family: 'KaiTi', serif;
  }
}

.bamboo-scroll {
  .scroll-rod {
    position: absolute;
    top: 0;
    width: 20px;
    height: 100%;
    background: linear-gradient(to right, #8b4513, #a0522d, #8b4513);
    border-radius: 10px;
    
    &.left-rod {
      left: 0;
    }
    
    &.right-rod {
      right: 0;
    }
  }
  
  .scroll-texture {
    position: absolute;
    width: 100%;
    height: 100%;
    background: repeating-linear-gradient(
      90deg,
      transparent,
      transparent 2px,
      rgba(139, 69, 19, 0.1) 2px,
      rgba(139, 69, 19, 0.1) 4px
    );
  }
}

// 控制按钮
.poetry-controls {
  display: flex;
  justify-content: center;
  gap: 12px;
  margin-top: 30px;
  z-index: 3;
  position: relative;
  
  .control-btn {
    padding: 8px 16px;
    border: 2px solid var(--primary-color);
    background: transparent;
    color: var(--primary-color);
    border-radius: 20px;
    font-size: 14px;
    cursor: pointer;
    transition: all 0.3s ease;
    
    &:hover {
      background: var(--primary-color);
      color: white;
    }
    
    &.active {
      background: var(--primary-color);
      color: white;
    }
    
    &.generate-btn {
      background: var(--accent-color);
      color: var(--primary-color);
      border-color: var(--accent-color);
      
      &:hover {
        background: var(--primary-color);
        color: white;
      }
    }
  }
}

// 装饰背景
.decorative-background {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
  
  .ink-wash-effect {
    position: absolute;
    width: 100%;
    height: 100%;
    background: radial-gradient(
      ellipse at 20% 30%,
      rgba(55, 65, 81, 0.05) 0%,
      transparent 50%
    ),
    radial-gradient(
      ellipse at 80% 70%,
      rgba(107, 114, 128, 0.03) 0%,
      transparent 50%
    );
  }
  
  .paper-texture {
    position: absolute;
    width: 100%;
    height: 100%;
    background-image: 
      radial-gradient(circle at 25% 25%, rgba(255, 255, 255, 0.3) 1px, transparent 1px),
      radial-gradient(circle at 75% 75%, rgba(0, 0, 0, 0.05) 1px, transparent 1px);
    background-size: 20px 20px;
  }
  
  .golden-ratio-grid {
    position: absolute;
    width: 100%;
    height: 100%;
    background-image: 
      linear-gradient(rgba(245, 158, 11, 0.1) 1px, transparent 1px),
      linear-gradient(90deg, rgba(245, 158, 11, 0.1) 1px, transparent 1px);
    background-size: 61.8% 38.2%;
  }
}

// 动画定义
@keyframes verse-appear {
  0% {
    opacity: 0;
    transform: translateY(20px);
  }
  100% {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes calligraphy-draw {
  0% {
    stroke-dashoffset: 200;
  }
  100% {
    stroke-dashoffset: 0;
  }
}

@keyframes particle-flow {
  0% {
    left: 0;
    opacity: 0;
  }
  50% {
    opacity: 1;
  }
  100% {
    left: 100%;
    opacity: 0;
  }
}

// 响应式设计
@media (max-width: 768px) {
  .legal-poetry-display {
    padding: 20px;
  }
  
  .wisdom-bridge .bridge-visual {
    grid-template-columns: 1fr;
    gap: 15px;
    
    .bridge-connection {
      order: 2;
      
      .connection-line {
        width: 2px;
        height: 30px;
      }
    }
  }
  
  .poetry-controls {
    flex-wrap: wrap;
    gap: 8px;
    
    .control-btn {
      font-size: 12px;
      padding: 6px 12px;
    }
  }
}
</style>