<template>
  <div class="legal-aesthetics-demo">
    <div class="demo-header">
      <h1 class="demo-title">法律美学组件展示</h1>
      <p class="demo-subtitle">体验法律与艺术的完美融合</p>
    </div>
    
    <div class="demo-sections">
      <!-- 正义天平展示 -->
      <section class="demo-section">
        <div class="section-header">
          <h2 class="section-title">正义天平</h2>
          <p class="section-description">动态展现权利义务的平衡之美</p>
        </div>
        <div class="section-content">
          <div class="justice-scale-container">
            <JusticeScale 
              :left-weight="scaleWeights.left"
              :right-weight="scaleWeights.right"
              :show-poetry="true"
            />
          </div>
          <div class="scale-controls">
            <div class="weight-control">
              <label>左侧权重</label>
              <input 
                v-model.number="scaleWeights.left" 
                type="range" 
                min="0" 
                max="1" 
                step="0.1"
                class="weight-slider"
              />
              <span>{{ Math.round(scaleWeights.left * 100) }}%</span>
            </div>
            <div class="weight-control">
              <label>右侧权重</label>
              <input 
                v-model.number="scaleWeights.right" 
                type="range" 
                min="0" 
                max="1" 
                step="0.1"
                class="weight-slider"
              />
              <span>{{ Math.round(scaleWeights.right * 100) }}%</span>
            </div>
          </div>
        </div>
      </section>
      
      <!-- 法律概念可视化展示 -->
      <section class="demo-section">
        <div class="section-header">
          <h2 class="section-title">法律概念可视化</h2>
          <p class="section-description">将抽象的法律概念转化为直观的视觉表达</p>
        </div>
        <div class="section-content">
          <div class="concept-selector">
            <button 
              v-for="concept in conceptExamples" 
              :key="concept.type"
              @click="selectedConcept = concept"
              class="concept-btn"
              :class="{ active: selectedConcept.type === concept.type }"
            >
              {{ concept.icon }} {{ concept.name }}
            </button>
          </div>
          <div class="concept-visualizer-container">
            <LegalConceptVisualizer 
              :concept="selectedConcept"
              :show-wisdom="showConceptWisdom"
              :animated="true"
              @wisdom-close="showConceptWisdom = false"
            />
            <button 
              @click="showConceptWisdom = !showConceptWisdom"
              class="wisdom-toggle-btn"
            >
              {{ showConceptWisdom ? '隐藏' : '显示' }}法理智慧
            </button>
          </div>
        </div>
      </section>
      
      <!-- 情感化场景渲染展示 -->
      <section class="demo-section">
        <div class="section-header">
          <h2 class="section-title">情感化场景渲染</h2>
          <p class="section-description">为不同的法律场景营造相应的情感氛围</p>
        </div>
        <div class="section-content">
          <div class="scene-selector">
            <button 
              v-for="(emotion, key) in sceneEmotions" 
              :key="key"
              @click="selectedEmotion = emotion"
              class="scene-btn"
              :class="{ active: selectedEmotion.type === emotion.type }"
            >
              {{ getEmotionIcon(emotion.type) }} {{ getEmotionName(emotion.type) }}
            </button>
          </div>
          <div class="scene-renderer-container">
            <EmotionalSceneRenderer 
              :emotion="selectedEmotion"
              :show-atmosphere="true"
              :enable-particles="enableParticles"
              :enable-lighting="enableLighting"
              :is-transitioning="isSceneTransitioning"
              :transition-text="sceneTransitionText"
              @mousemove="handleSceneMouseMove"
            >
              <div class="scene-demo-content">
                <div class="scene-title">{{ getEmotionName(selectedEmotion.type) }}场景</div>
                <div class="scene-description">{{ getEmotionDescription(selectedEmotion.type) }}</div>
              </div>
            </EmotionalSceneRenderer>
          </div>
          <div class="scene-controls">
            <label class="control-item">
              <input v-model="enableParticles" type="checkbox" />
              启用粒子效果
            </label>
            <label class="control-item">
              <input v-model="enableLighting" type="checkbox" />
              启用光影效果
            </label>
            <button @click="triggerSceneTransition" class="transition-btn">
              场景转换
            </button>
          </div>
        </div>
      </section>
      
      <!-- 法理诗句展示 -->
      <section class="demo-section">
        <div class="section-header">
          <h2 class="section-title">法理诗句与古今对话</h2>
          <p class="section-description">用诗意的语言传承法律智慧</p>
        </div>
        <div class="section-content">
          <div class="poetry-mode-selector">
            <button 
              v-for="mode in poetryModes" 
              :key="mode.value"
              @click="selectedPoetryMode = mode.value"
              class="mode-btn"
              :class="{ active: selectedPoetryMode === mode.value }"
            >
              {{ mode.label }}
            </button>
          </div>
          <div class="poetry-display-container">
            <LegalPoetryDisplay 
              :poetry="selectedPoetry"
              :ancient-wisdom="selectedAncientWisdom"
              :display-mode="selectedPoetryMode"
              :auto-play="true"
              :show-controls="true"
              @poetry-change="handlePoetryChange"
              @wisdom-connect="handleWisdomConnect"
            />
          </div>
        </div>
      </section>
    </div>
    
    <!-- 全局配置面板 -->
    <div class="config-panel" :class="{ open: showConfigPanel }">
      <button @click="showConfigPanel = !showConfigPanel" class="config-toggle">
        ⚙️ {{ showConfigPanel ? '隐藏' : '显示' }}配置
      </button>
      <div v-if="showConfigPanel" class="config-content">
        <h3>全局配置</h3>
        <div class="config-group">
          <label>主题选择</label>
          <select v-model="selectedTheme" @change="applyTheme">
            <option value="classical">古典庄严</option>
            <option value="modern">现代简约</option>
            <option value="warm">温馨和谐</option>
          </select>
        </div>
        <div class="config-group">
          <label>
            <input v-model="globalConfig.enableAnimations" type="checkbox" />
            启用动画效果
          </label>
        </div>
        <div class="config-group">
          <label>
            <input v-model="globalConfig.enableSoundEffects" type="checkbox" />
            启用音效
          </label>
        </div>
        <div class="config-group">
          <label>
            <input v-model="globalConfig.culturalElements.showCalligraphy" type="checkbox" />
            显示书法元素
          </label>
        </div>
        <div class="config-group">
          <label>
            <input v-model="globalConfig.culturalElements.showAncientWisdom" type="checkbox" />
            显示古代智慧
          </label>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import {
  JusticeScale,
  LegalConceptVisualizer,
  EmotionalSceneRenderer,
  LegalPoetryDisplay
} from '@/components/LegalAesthetics'
import type {
  LegalConcept,
  SceneEmotion,
  LegalPoetry,
  AncientWisdom,
  LegalAestheticConfig
} from '@/components/LegalAesthetics/types'
import { SCENE_EMOTIONS, LEGAL_AESTHETIC_THEMES } from '@/components/LegalAesthetics/types'

// 正义天平权重
const scaleWeights = reactive({
  left: 0.6,
  right: 0.4
})

// 法律概念示例
const conceptExamples: LegalConcept[] = [
  {
    type: 'right',
    name: '权利',
    description: '法律赋予主体的权能，如阳光般照耀每个人',
    icon: '☀️',
    intensity: 0.8,
    emotion: 'warm',
    ancientWisdom: {
      dynasty: '春秋',
      quote: '民为贵，社稷次之，君为轻',
      author: '孟子',
      context: '《孟子·尽心下》',
      essence: '人民权利至上'
    }
  },
  {
    type: 'obligation',
    name: '义务',
    description: '法律规定主体应当履行的责任，如大地般承载万物',
    icon: '🏔️',
    intensity: 0.9,
    emotion: 'solemn',
    ancientWisdom: {
      dynasty: '汉代',
      quote: '天下兴亡，匹夫有责',
      author: '顾炎武',
      context: '《日知录》',
      essence: '个人责任与社会义务'
    }
  },
  {
    type: 'justice',
    name: '正义',
    description: '法律追求的最高价值，在平衡中实现公正',
    icon: '⚖️',
    intensity: 0.7,
    emotion: 'harmonious',
    ancientWisdom: {
      dynasty: '唐代',
      quote: '法者，天下之程式也',
      author: '韩非子',
      context: '《韩非子·有度》',
      essence: '法律是社会的准则'
    }
  },
  {
    type: 'relationship',
    name: '法律关系',
    description: '主体间由法律规范调整的社会关系网络',
    icon: '🕸️',
    intensity: 0.6,
    emotion: 'harmonious',
    nodes: [
      { x: 20, y: 20, label: '甲' },
      { x: 80, y: 20, label: '乙' },
      { x: 50, y: 80, label: '法' }
    ],
    connections: [
      { path: 'M40,40 Q50,30 60,40' },
      { path: 'M40,40 Q45,60 50,80' },
      { path: 'M60,40 Q55,60 50,80' }
    ]
  }
]

const selectedConcept = ref<LegalConcept>(conceptExamples[0])
const showConceptWisdom = ref(false)

// 情感场景
const sceneEmotions = SCENE_EMOTIONS
const selectedEmotion = ref<SceneEmotion>(sceneEmotions.courtroom)
const enableParticles = ref(true)
const enableLighting = ref(true)
const isSceneTransitioning = ref(false)
const sceneTransitionText = ref('场景转换中...')

// 法理诗句
const poetryExamples: LegalPoetry[] = [
  {
    verse: '权利如星辰，照耀每个人的夜空，义务似大地，承载社会的根基',
    legalConcept: '权利义务',
    modernInterpretation: '现代民法典确立了权利与义务的对等关系，体现了法律的平衡之美',
    createdAt: new Date(),
    emotion: 'solemn',
    rhythm: { pattern: '七言', beats: [7, 7, 7, 7] }
  },
  {
    verse: '正义若天平，在动态中寻求平衡，公平如江河，润泽万物而不争',
    legalConcept: '正义公平',
    modernInterpretation: '司法实践中的正义不是静态的，而是在具体案件中实现动态平衡',
    createdAt: new Date(),
    emotion: 'harmonious',
    rhythm: { pattern: '七言', beats: [7, 7, 7, 7] }
  }
]

const ancientWisdomExamples: AncientWisdom[] = [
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
  }
]

const selectedPoetry = ref<LegalPoetry>(poetryExamples[0])
const selectedAncientWisdom = ref<AncientWisdom>(ancientWisdomExamples[0])

const poetryModes = [
  { value: 'modern', label: '现代风格' },
  { value: 'traditional', label: '传统风格' },
  { value: 'scroll', label: '竹简风格' }
]
const selectedPoetryMode = ref<'modern' | 'traditional' | 'scroll'>('modern')

// 全局配置
const showConfigPanel = ref(false)
const selectedTheme = ref('classical')
const globalConfig = reactive<LegalAestheticConfig>({
  theme: LEGAL_AESTHETIC_THEMES.classical,
  enableAnimations: true,
  enableParticles: true,
  enableSoundEffects: false,
  culturalElements: {
    showCalligraphy: true,
    showSeals: true,
    showAncientWisdom: true,
    preferredDynasty: '春秋'
  },
  accessibility: {
    reduceMotion: false,
    highContrast: false,
    largeText: false
  }
})

// 方法
const getEmotionIcon = (type: string) => {
  const icons = {
    solemn: '🏛️',
    warm: '🏠',
    tense: '⚡',
    harmonious: '🕊️',
    mysterious: '🔍',
    hopeful: '🌅'
  }
  return icons[type as keyof typeof icons] || '⚖️'
}

const getEmotionName = (type: string) => {
  const names = {
    solemn: '庄严肃穆',
    warm: '温馨和谐',
    tense: '紧张激烈',
    harmonious: '平和安详',
    mysterious: '神秘深邃',
    hopeful: '充满希望'
  }
  return names[type as keyof typeof names] || '法律氛围'
}

const getEmotionDescription = (type: string) => {
  const descriptions = {
    solemn: '如法庭般庄严神圣，体现法律的威严与公正',
    warm: '如家庭般温馨和睦，展现法律的人文关怀',
    tense: '如冲突般紧张激烈，警示违法的严重后果',
    harmonious: '如和解般平和安详，彰显法律的调和功能',
    mysterious: '如探案般神秘深邃，揭示法律的智慧深度',
    hopeful: '如黎明般充满希望，传递法律的正面力量'
  }
  return descriptions[type as keyof typeof descriptions] || '法律场景的情感表达'
}

const handleSceneMouseMove = (event: MouseEvent) => {
  // 处理场景鼠标移动事件
  console.log('Scene mouse move:', event)
}

const triggerSceneTransition = () => {
  isSceneTransitioning.value = true
  sceneTransitionText.value = '正义之光正在照耀...'
  
  setTimeout(() => {
    // 随机切换到另一个场景
    const emotions = Object.values(sceneEmotions)
    const currentIndex = emotions.findIndex(e => e.type === selectedEmotion.value.type)
    const nextIndex = (currentIndex + 1) % emotions.length
    selectedEmotion.value = emotions[nextIndex]
    
    setTimeout(() => {
      isSceneTransitioning.value = false
    }, 500)
  }, 1000)
}

const handlePoetryChange = (poetry: LegalPoetry) => {
  selectedPoetry.value = poetry
}

const handleWisdomConnect = (ancient: AncientWisdom, modern: LegalPoetry) => {
  console.log('Wisdom connected:', ancient, modern)
}

const applyTheme = () => {
  globalConfig.theme = LEGAL_AESTHETIC_THEMES[selectedTheme.value]
  // 应用主题到全局CSS变量
  const root = document.documentElement
  const theme = globalConfig.theme
  
  root.style.setProperty('--legal-primary', theme.colors.primary)
  root.style.setProperty('--legal-secondary', theme.colors.secondary)
  root.style.setProperty('--legal-accent', theme.colors.accent)
  root.style.setProperty('--legal-background', theme.colors.background)
}

onMounted(() => {
  applyTheme()
})
</script>

<style scoped lang="scss">
.legal-aesthetics-demo {
  min-height: 100vh;
  background: linear-gradient(135deg, #f8fafc, #f1f5f9);
  padding: 20px;
}

.demo-header {
  text-align: center;
  margin-bottom: 40px;
  
  .demo-title {
    font-size: 36px;
    font-weight: 700;
    color: var(--legal-primary, #1e3a8a);
    margin-bottom: 12px;
    text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  }
  
  .demo-subtitle {
    font-size: 18px;
    color: #6b7280;
    font-weight: 400;
  }
}

.demo-sections {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 60px;
}

.demo-section {
  background: white;
  border-radius: 16px;
  padding: 40px;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
  border: 1px solid #e2e8f0;
}

.section-header {
  text-align: center;
  margin-bottom: 30px;
  
  .section-title {
    font-size: 28px;
    font-weight: 600;
    color: var(--legal-primary, #1e3a8a);
    margin-bottom: 8px;
  }
  
  .section-description {
    font-size: 16px;
    color: #6b7280;
    line-height: 1.6;
  }
}

.section-content {
  display: flex;
  flex-direction: column;
  gap: 30px;
}

// 正义天平相关样式
.justice-scale-container {
  display: flex;
  justify-content: center;
  padding: 40px 0;
}

.scale-controls {
  display: flex;
  justify-content: center;
  gap: 40px;
  
  .weight-control {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 8px;
    
    label {
      font-weight: 500;
      color: #374151;
    }
    
    .weight-slider {
      width: 150px;
      height: 6px;
      border-radius: 3px;
      background: #e5e7eb;
      outline: none;
      
      &::-webkit-slider-thumb {
        appearance: none;
        width: 20px;
        height: 20px;
        border-radius: 50%;
        background: var(--legal-primary, #1e3a8a);
        cursor: pointer;
      }
    }
    
    span {
      font-weight: 600;
      color: var(--legal-primary, #1e3a8a);
    }
  }
}

// 概念选择器样式
.concept-selector, .scene-selector, .poetry-mode-selector {
  display: flex;
  justify-content: center;
  gap: 12px;
  flex-wrap: wrap;
}

.concept-btn, .scene-btn, .mode-btn {
  padding: 12px 20px;
  border: 2px solid var(--legal-primary, #1e3a8a);
  background: transparent;
  color: var(--legal-primary, #1e3a8a);
  border-radius: 25px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  
  &:hover {
    background: var(--legal-primary, #1e3a8a);
    color: white;
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(30, 58, 138, 0.3);
  }
  
  &.active {
    background: var(--legal-primary, #1e3a8a);
    color: white;
    box-shadow: 0 4px 12px rgba(30, 58, 138, 0.3);
  }
}

.concept-visualizer-container, .scene-renderer-container, .poetry-display-container {
  position: relative;
  min-height: 400px;
  display: flex;
  justify-content: center;
  align-items: center;
}

.wisdom-toggle-btn {
  position: absolute;
  top: 20px;
  right: 20px;
  padding: 8px 16px;
  background: var(--legal-accent, #93c5fd);
  color: var(--legal-primary, #1e3a8a);
  border: none;
  border-radius: 20px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
  
  &:hover {
    background: var(--legal-primary, #1e3a8a);
    color: white;
  }
}

// 场景控制样式
.scene-controls {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 20px;
  flex-wrap: wrap;
  
  .control-item {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 14px;
    color: #374151;
    cursor: pointer;
    
    input[type="checkbox"] {
      width: 18px;
      height: 18px;
      accent-color: var(--legal-primary, #1e3a8a);
    }
  }
  
  .transition-btn {
    padding: 10px 20px;
    background: var(--legal-accent, #93c5fd);
    color: var(--legal-primary, #1e3a8a);
    border: none;
    border-radius: 20px;
    font-weight: 500;
    cursor: pointer;
    transition: all 0.3s ease;
    
    &:hover {
      background: var(--legal-primary, #1e3a8a);
      color: white;
      transform: translateY(-2px);
    }
  }
}

.scene-demo-content {
  text-align: center;
  color: white;
  
  .scene-title {
    font-size: 24px;
    font-weight: 600;
    margin-bottom: 12px;
    text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
  }
  
  .scene-description {
    font-size: 16px;
    line-height: 1.6;
    max-width: 400px;
    margin: 0 auto;
    text-shadow: 0 1px 2px rgba(0, 0, 0, 0.3);
  }
}

// 配置面板样式
.config-panel {
  position: fixed;
  top: 20px;
  right: 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.15);
  border: 1px solid #e2e8f0;
  z-index: 1000;
  transition: all 0.3s ease;
  
  &:not(.open) {
    .config-content {
      display: none;
    }
  }
  
  .config-toggle {
    width: 100%;
    padding: 12px 16px;
    background: var(--legal-primary, #1e3a8a);
    color: white;
    border: none;
    border-radius: 12px;
    font-size: 14px;
    cursor: pointer;
    transition: all 0.3s ease;
    
    &:hover {
      background: var(--legal-secondary, #3b82f6);
    }
  }
  
  .config-content {
    padding: 20px;
    width: 250px;
    
    h3 {
      margin: 0 0 16px 0;
      font-size: 16px;
      color: var(--legal-primary, #1e3a8a);
    }
    
    .config-group {
      margin-bottom: 16px;
      
      label {
        display: flex;
        align-items: center;
        gap: 8px;
        font-size: 14px;
        color: #374151;
        cursor: pointer;
        
        input[type="checkbox"] {
          accent-color: var(--legal-primary, #1e3a8a);
        }
      }
      
      select {
        width: 100%;
        padding: 8px 12px;
        border: 1px solid #d1d5db;
        border-radius: 6px;
        font-size: 14px;
        background: white;
        
        &:focus {
          outline: none;
          border-color: var(--legal-primary, #1e3a8a);
          box-shadow: 0 0 0 3px rgba(30, 58, 138, 0.1);
        }
      }
    }
  }
}

// 响应式设计
@media (max-width: 768px) {
  .legal-aesthetics-demo {
    padding: 15px;
  }
  
  .demo-header .demo-title {
    font-size: 28px;
  }
  
  .demo-sections {
    gap: 40px;
  }
  
  .demo-section {
    padding: 25px;
  }
  
  .section-header .section-title {
    font-size: 24px;
  }
  
  .scale-controls {
    flex-direction: column;
    gap: 20px;
  }
  
  .concept-selector, .scene-selector, .poetry-mode-selector {
    gap: 8px;
  }
  
  .concept-btn, .scene-btn, .mode-btn {
    padding: 10px 16px;
    font-size: 13px;
  }
  
  .config-panel {
    position: relative;
    top: auto;
    right: auto;
    margin: 20px 0;
    
    .config-content {
      width: 100%;
    }
  }
}
</style>