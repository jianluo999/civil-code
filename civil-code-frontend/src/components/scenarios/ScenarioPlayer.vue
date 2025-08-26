<template>
  <div class="scenario-player">
    <!-- 场景背景 -->
    <EmotionalSceneRenderer 
      :emotion="currentEmotion"
      :show-atmosphere="true"
      :enable-particles="true"
      :enable-lighting="true"
    >
      <!-- 场景内容区域 -->
      <div class="scenario-content">
        <!-- 场景标题栏 -->
        <div class="scenario-header">
          <div class="scenario-info">
            <h2 class="scenario-title">{{ scenario.title }}</h2>
            <div class="scenario-progress">
              <div class="progress-bar">
                <div class="progress-fill" :style="{ width: `${progress}%` }"></div>
              </div>
              <span class="progress-text">{{ currentStep }}/{{ totalSteps }}</span>
            </div>
          </div>
          
          <div class="scenario-controls">
            <button @click="togglePause" class="control-btn">
              {{ isPaused ? '▶️' : '⏸️' }}
            </button>
            <button @click="$emit('exit')" class="control-btn exit-btn">
              ❌ 退出
            </button>
          </div>
        </div>
        
        <!-- 主要场景区域 -->
        <div class="main-scene">
          <!-- 角色对话区 -->
          <div class="dialogue-section">
            <div v-if="currentDialogue" class="dialogue-box">
              <div class="character-avatar">
                <div class="avatar-image">{{ currentDialogue.character.avatar }}</div>
                <div class="character-name">{{ currentDialogue.character.name }}</div>
              </div>
              
              <div class="dialogue-content">
                <div class="dialogue-text">{{ displayedText }}</div>
                <div v-if="isTypingComplete" class="dialogue-actions">
                  <button @click="nextDialogue" class="next-btn">继续 →</button>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 选择面板 -->
          <div v-if="showChoices" class="choices-section">
            <div class="choices-title">请选择您的行动：</div>
            <div class="choices-list">
              <div 
                v-for="choice in currentChoices" 
                :key="choice.id"
                @click="makeChoice(choice)"
                class="choice-item"
                :class="{ 
                  correct: choice.isCorrect,
                  risky: choice.isRisky 
                }"
              >
                <div class="choice-text">{{ choice.text }}</div>
                <div class="choice-consequence">{{ choice.consequence }}</div>
                <div v-if="choice.legalBasis" class="choice-legal">
                  依据：{{ choice.legalBasis }}
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 正义天平 -->
        <div class="justice-scale-container">
          <JusticeScale 
            :left-weight="justiceBalance.left"
            :right-weight="justiceBalance.right"
            :show-poetry="false"
          />
        </div>
      </div>
    </EmotionalSceneRenderer>
    
    <!-- 法律知识卡片 -->
    <transition name="card-slide">
      <div v-if="showLegalCard" class="legal-knowledge-card">
        <div class="card-header">
          <h3>相关法条</h3>
          <button @click="closeLegalCard" class="close-btn">×</button>
        </div>
        <div class="card-content">
          <div class="article-number">{{ currentLegalCard.article }}</div>
          <div class="article-content">{{ currentLegalCard.content }}</div>
          <div class="article-explanation">{{ currentLegalCard.explanation }}</div>
        </div>
      </div>
    </transition>
    
    <!-- 结果展示 -->
    <transition name="result-fade">
      <div v-if="showResult" class="scenario-result">
        <div class="result-content">
          <div class="result-header">
            <div class="result-icon">{{ scenarioResult.icon }}</div>
            <h2 class="result-title">{{ scenarioResult.title }}</h2>
          </div>
          
          <div class="result-details">
            <div class="result-score">
              <div class="score-label">本次得分</div>
              <div class="score-value">{{ scenarioResult.score }}/100</div>
            </div>
            
            <div class="result-analysis">
              <h4>分析总结</h4>
              <p>{{ scenarioResult.analysis }}</p>
            </div>
            
            <div class="result-learning">
              <h4>学习要点</h4>
              <ul>
                <li v-for="point in scenarioResult.learningPoints" :key="point">
                  {{ point }}
                </li>
              </ul>
            </div>
          </div>
          
          <div class="result-actions">
            <button @click="restartScenario" class="action-btn secondary">
              重新体验
            </button>
            <button @click="completeScenario" class="action-btn primary">
              完成学习
            </button>
          </div>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { EmotionalSceneRenderer, JusticeScale } from '@/components/LegalAesthetics'
import type { SceneEmotion } from '@/components/LegalAesthetics/types'

interface Props {
  scenario: any
}

const props = defineProps<Props>()
const emit = defineEmits<{
  complete: [result: any]
  exit: []
}>()

// 响应式数据
const currentStep = ref(1)
const totalSteps = ref(5)
const isPaused = ref(false)
const currentDialogue = ref(null)
const currentChoices = ref([])
const showChoices = ref(false)
const showLegalCard = ref(false)
const showResult = ref(false)
const currentLegalCard = ref(null)
const scenarioResult = ref(null)
const displayedText = ref('')
const isTypingComplete = ref(false)

// 正义天平状态
const justiceBalance = ref({
  left: 0.5,
  right: 0.5
})

// 场景情感
const currentEmotion = ref<SceneEmotion>({
  type: 'harmonious',
  intensity: 0.6,
  primaryColor: '#059669',
  secondaryColor: '#34d399',
  lightDirection: 90,
  particleCount: 25
})

// 计算属性
const progress = computed(() => (currentStep.value / totalSteps.value) * 100)

// 场景数据
const scenarioData = ref({
  steps: [
    {
      id: 1,
      type: 'dialogue',
      character: { name: '张先生', avatar: '👨' },
      text: '我在小区买了房子，但是发现停车位被物业公司对外出租了，这合理吗？',
      emotion: 'tense'
    },
    {
      id: 2,
      type: 'choice',
      question: '面对这种情况，您认为应该怎么办？',
      choices: [
        {
          id: 1,
          text: '直接找物业理论，要求立即停止出租',
          consequence: '可能引发冲突，效果有限',
          isCorrect: false,
          isRisky: true,
          legalBasis: null
        },
        {
          id: 2,
          text: '查看购房合同和相关法律条文，了解停车位归属',
          consequence: '理性分析，为维权做准备',
          isCorrect: true,
          isRisky: false,
          legalBasis: '民法典第275条'
        },
        {
          id: 3,
          text: '忍气吞声，自己想办法解决停车问题',
          consequence: '放弃维权，问题得不到解决',
          isCorrect: false,
          isRisky: false,
          legalBasis: null
        }
      ]
    }
  ]
})

// 方法
const startScenario = () => {
  currentStep.value = 1
  loadStep(1)
}

const loadStep = (stepNumber: number) => {
  const step = scenarioData.value.steps[stepNumber - 1]
  if (!step) return
  
  if (step.type === 'dialogue') {
    currentDialogue.value = step
    showChoices.value = false
    typeText(step.text)
    
    // 更新情感
    if (step.emotion) {
      updateEmotion(step.emotion)
    }
  } else if (step.type === 'choice') {
    currentDialogue.value = null
    currentChoices.value = step.choices
    showChoices.value = true
  }
}

const typeText = (text: string) => {
  displayedText.value = ''
  isTypingComplete.value = false
  
  let index = 0
  const typeInterval = setInterval(() => {
    if (index < text.length) {
      displayedText.value += text[index]
      index++
    } else {
      clearInterval(typeInterval)
      isTypingComplete.value = true
    }
  }, 50)
}

const nextDialogue = () => {
  currentStep.value++
  if (currentStep.value <= totalSteps.value) {
    loadStep(currentStep.value)
  } else {
    completeScenario()
  }
}

const makeChoice = (choice: any) => {
  // 更新正义天平
  if (choice.isCorrect) {
    justiceBalance.value.right = Math.min(1, justiceBalance.value.right + 0.2)
    justiceBalance.value.left = Math.max(0, justiceBalance.value.left - 0.2)
  } else {
    justiceBalance.value.left = Math.min(1, justiceBalance.value.left + 0.2)
    justiceBalance.value.right = Math.max(0, justiceBalance.value.right - 0.2)
  }
  
  // 显示法律知识卡片
  if (choice.legalBasis) {
    showLegalKnowledge(choice.legalBasis)
  }
  
  // 继续下一步
  setTimeout(() => {
    nextDialogue()
  }, 2000)
}

const showLegalKnowledge = (article: string) => {
  currentLegalCard.value = {
    article: article,
    content: '建筑区划内，规划用于停放汽车的车位、车库的归属，由当事人通过出售、附赠或者出租等方式约定。',
    explanation: '这条法律明确了停车位归属应当通过合同约定，物业公司无权擅自处置。'
  }
  showLegalCard.value = true
}

const closeLegalCard = () => {
  showLegalCard.value = false
}

const updateEmotion = (emotionType: string) => {
  const emotions = {
    tense: {
      type: 'tense' as const,
      intensity: 0.8,
      primaryColor: '#ef4444',
      secondaryColor: '#f87171',
      lightDirection: 180,
      particleCount: 40
    },
    harmonious: {
      type: 'harmonious' as const,
      intensity: 0.6,
      primaryColor: '#059669',
      secondaryColor: '#34d399',
      lightDirection: 90,
      particleCount: 25
    }
  }
  
  currentEmotion.value = emotions[emotionType as keyof typeof emotions] || emotions.harmonious
}

const togglePause = () => {
  isPaused.value = !isPaused.value
}

const completeScenario = () => {
  const score = Math.round(justiceBalance.value.right * 100)
  
  scenarioResult.value = {
    icon: score >= 80 ? '🏆' : score >= 60 ? '👍' : '📚',
    title: score >= 80 ? '优秀完成！' : score >= 60 ? '良好表现！' : '继续努力！',
    score: score,
    analysis: '您在处理停车位纠纷时表现出了理性和法律意识，通过查阅相关法条来维护自己的权益是正确的做法。',
    learningPoints: [
      '停车位归属应当通过合同约定确定',
      '物业公司无权擅自处置业主共有的停车位',
      '维权时应当依法理性，收集相关证据'
    ]
  }
  
  showResult.value = true
}

const restartScenario = () => {
  showResult.value = false
  justiceBalance.value = { left: 0.5, right: 0.5 }
  startScenario()
}

const handleComplete = () => {
  emit('complete', scenarioResult.value)
}

// 生命周期
onMounted(() => {
  startScenario()
})
</script>