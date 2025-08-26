<template>
  <div class="legal-concept-visualizer">
    <!-- 权利的视觉表达 -->
    <div v-if="concept.type === 'right'" class="concept-container rights-container">
      <div class="rights-core" :style="rightsStyle">
        <div class="rights-rays">
          <div 
            v-for="(ray, index) in 8" 
            :key="index"
            class="ray"
            :style="{ 
              transform: `rotate(${index * 45}deg)`,
              animationDelay: `${index * 0.1}s`
            }"
          ></div>
        </div>
        <div class="concept-icon">{{ concept.icon }}</div>
        <div class="concept-label">{{ concept.name }}</div>
      </div>
      <div class="concept-description">{{ concept.description }}</div>
    </div>
    
    <!-- 义务的视觉表达 -->
    <div v-else-if="concept.type === 'obligation'" class="concept-container obligations-container">
      <div class="obligations-foundation" :style="obligationsStyle">
        <div class="foundation-layers">
          <div 
            v-for="layer in 4" 
            :key="layer"
            class="foundation-layer"
            :style="{ 
              animationDelay: `${layer * 0.2}s`,
              transform: `translateY(${layer * 2}px)`
            }"
          ></div>
        </div>
        <div class="concept-icon">{{ concept.icon }}</div>
        <div class="concept-label">{{ concept.name }}</div>
      </div>
      <div class="concept-description">{{ concept.description }}</div>
    </div>
    
    <!-- 正义的视觉表达 -->
    <div v-else-if="concept.type === 'justice'" class="concept-container justice-container">
      <div class="justice-balance" :style="justiceStyle">
        <div class="balance-glow"></div>
        <div class="concept-icon">{{ concept.icon }}</div>
        <div class="concept-label">{{ concept.name }}</div>
      </div>
      <div class="concept-description">{{ concept.description }}</div>
    </div>
    
    <!-- 法律关系的视觉表达 -->
    <div v-else-if="concept.type === 'relationship'" class="concept-container relationship-container">
      <div class="relationship-network" :style="relationshipStyle">
        <div class="network-nodes">
          <div 
            v-for="(node, index) in concept.nodes" 
            :key="index"
            class="network-node"
            :style="{ 
              left: `${node.x}%`,
              top: `${node.y}%`,
              animationDelay: `${index * 0.3}s`
            }"
          >
            {{ node.label }}
          </div>
        </div>
        <div class="network-connections">
          <svg class="connections-svg" viewBox="0 0 200 200">
            <path 
              v-for="(connection, index) in concept.connections"
              :key="index"
              :d="connection.path"
              class="connection-line"
              :style="{ animationDelay: `${index * 0.2}s` }"
            />
          </svg>
        </div>
        <div class="concept-icon">{{ concept.icon }}</div>
        <div class="concept-label">{{ concept.name }}</div>
      </div>
      <div class="concept-description">{{ concept.description }}</div>
    </div>
    
    <!-- 法理智慧卡片 -->
    <transition name="wisdom-slide">
      <div v-if="showWisdom" class="wisdom-card">
        <div class="wisdom-header">
          <div class="wisdom-title">法理智慧</div>
          <button @click="closeWisdom" class="close-btn">×</button>
        </div>
        <div class="wisdom-content">
          <div class="ancient-wisdom">
            <div class="wisdom-quote">"{{ concept.ancientWisdom?.quote }}"</div>
            <div class="wisdom-author">—— {{ concept.ancientWisdom?.author }}</div>
          </div>
          <div class="modern-interpretation">
            <div class="interpretation-title">现代诠释</div>
            <div class="interpretation-text">{{ concept.ancientWisdom?.modernInterpretation }}</div>
          </div>
        </div>
      </div>
    </transition>
    
    <!-- 情感化背景 -->
    <div class="emotional-background" :class="emotionalClass"></div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, onMounted } from 'vue'

interface LegalConcept {
  type: 'right' | 'obligation' | 'justice' | 'relationship'
  name: string
  description: string
  icon: string
  intensity?: number
  emotion?: 'solemn' | 'warm' | 'harmonious' | 'tense'
  nodes?: Array<{ x: number; y: number; label: string }>
  connections?: Array<{ path: string }>
  ancientWisdom?: {
    quote: string
    author: string
    modernInterpretation: string
  }
}

interface Props {
  concept: LegalConcept
  showWisdom?: boolean
  animated?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  showWisdom: false,
  animated: true
})

const emit = defineEmits<{
  'wisdom-close': []
}>()

// 权利样式
const rightsStyle = computed(() => ({
  '--intensity': props.concept.intensity || 0.8,
  '--glow-color': `rgba(245, 158, 11, ${(props.concept.intensity || 0.8) * 0.6})`
}))

// 义务样式
const obligationsStyle = computed(() => ({
  '--stability': props.concept.intensity || 0.9,
  '--foundation-color': `rgba(55, 65, 81, ${(props.concept.intensity || 0.9) * 0.8})`
}))

// 正义样式
const justiceStyle = computed(() => ({
  '--balance': props.concept.intensity || 0.7,
  '--justice-color': `rgba(5, 150, 105, ${(props.concept.intensity || 0.7) * 0.7})`
}))

// 关系样式
const relationshipStyle = computed(() => ({
  '--connection-strength': props.concept.intensity || 0.6,
  '--network-color': `rgba(59, 130, 246, ${(props.concept.intensity || 0.6) * 0.5})`
}))

// 情感化样式类
const emotionalClass = computed(() => [
  `emotion-${props.concept.emotion || 'harmonious'}`,
  { 'animated': props.animated }
])

const showWisdom = ref(props.showWisdom)

const closeWisdom = () => {
  showWisdom.value = false
  emit('wisdom-close')
}

onMounted(() => {
  if (props.animated) {
    // 启动动画序列
    setTimeout(() => {
      showWisdom.value = props.showWisdom
    }, 1000)
  }
})
</script>

<style scoped lang="scss">
.legal-concept-visualizer {
  position: relative;
  width: 100%;
  max-width: 400px;
  margin: 0 auto;
  padding: 20px;
  overflow: hidden;
}

// 概念容器基础样式
.concept-container {
  position: relative;
  text-align: center;
  z-index: 2;
}

// 权利的视觉表达
.rights-container {
  .rights-core {
    position: relative;
    width: 120px;
    height: 120px;
    margin: 0 auto 20px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    background: radial-gradient(circle, var(--glow-color), transparent);
    border-radius: 50%;
    
    .rights-rays {
      position: absolute;
      width: 100%;
      height: 100%;
      
      .ray {
        position: absolute;
        top: 10px;
        left: 50%;
        width: 2px;
        height: 40px;
        background: linear-gradient(to bottom, #f59e0b, transparent);
        transform-origin: bottom center;
        animation: ray-pulse 2s ease-in-out infinite;
        
        &:nth-child(odd) {
          background: linear-gradient(to bottom, #fbbf24, transparent);
        }
      }
    }
  }
}

// 义务的视觉表达
.obligations-container {
  .obligations-foundation {
    position: relative;
    width: 140px;
    height: 100px;
    margin: 0 auto 20px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    
    .foundation-layers {
      position: absolute;
      bottom: 0;
      width: 100%;
      
      .foundation-layer {
        width: 100%;
        height: 20px;
        background: var(--foundation-color);
        margin-bottom: 2px;
        border-radius: 2px;
        animation: foundation-settle 3s ease-out infinite;
        
        &:nth-child(1) { width: 100%; }
        &:nth-child(2) { width: 85%; margin: 0 auto 2px; }
        &:nth-child(3) { width: 70%; margin: 0 auto 2px; }
        &:nth-child(4) { width: 55%; margin: 0 auto 2px; }
      }
    }
  }
}

// 正义的视觉表达
.justice-container {
  .justice-balance {
    position: relative;
    width: 120px;
    height: 120px;
    margin: 0 auto 20px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    
    .balance-glow {
      position: absolute;
      width: 100%;
      height: 100%;
      background: radial-gradient(circle, var(--justice-color), transparent);
      border-radius: 50%;
      animation: justice-pulse 3s ease-in-out infinite;
    }
  }
}

// 法律关系的视觉表达
.relationship-container {
  .relationship-network {
    position: relative;
    width: 200px;
    height: 200px;
    margin: 0 auto 20px;
    
    .network-nodes {
      position: relative;
      width: 100%;
      height: 100%;
      
      .network-node {
        position: absolute;
        width: 40px;
        height: 40px;
        background: var(--network-color);
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 12px;
        color: white;
        font-weight: bold;
        animation: node-pulse 2s ease-in-out infinite;
        transform: translate(-50%, -50%);
      }
    }
    
    .network-connections {
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      
      .connections-svg {
        width: 100%;
        height: 100%;
        
        .connection-line {
          stroke: var(--network-color);
          stroke-width: 2;
          fill: none;
          stroke-dasharray: 5,5;
          animation: connection-flow 3s linear infinite;
        }
      }
    }
  }
}

// 通用概念样式
.concept-icon {
  font-size: 32px;
  margin-bottom: 8px;
  z-index: 3;
  position: relative;
}

.concept-label {
  font-size: 16px;
  font-weight: 600;
  color: #1e3a8a;
  z-index: 3;
  position: relative;
}

.concept-description {
  font-size: 14px;
  color: #6b7280;
  line-height: 1.5;
  max-width: 300px;
  margin: 0 auto;
}

// 法理智慧卡片
.wisdom-card {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 320px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
  z-index: 10;
  
  .wisdom-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px 20px;
    border-bottom: 1px solid #e5e7eb;
    
    .wisdom-title {
      font-size: 18px;
      font-weight: 600;
      color: #1e3a8a;
    }
    
    .close-btn {
      background: none;
      border: none;
      font-size: 24px;
      color: #6b7280;
      cursor: pointer;
      padding: 0;
      width: 30px;
      height: 30px;
      display: flex;
      align-items: center;
      justify-content: center;
      border-radius: 50%;
      transition: background-color 0.2s;
      
      &:hover {
        background-color: #f3f4f6;
      }
    }
  }
  
  .wisdom-content {
    padding: 20px;
    
    .ancient-wisdom {
      margin-bottom: 20px;
      
      .wisdom-quote {
        font-size: 16px;
        color: #374151;
        font-style: italic;
        line-height: 1.6;
        margin-bottom: 8px;
      }
      
      .wisdom-author {
        font-size: 14px;
        color: #6b7280;
        text-align: right;
      }
    }
    
    .modern-interpretation {
      .interpretation-title {
        font-size: 14px;
        font-weight: 600;
        color: #1e3a8a;
        margin-bottom: 8px;
      }
      
      .interpretation-text {
        font-size: 14px;
        color: #4b5563;
        line-height: 1.5;
      }
    }
  }
}

// 情感化背景
.emotional-background {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  border-radius: 12px;
  pointer-events: none;
  z-index: 1;
  
  &.emotion-solemn {
    background: linear-gradient(135deg, rgba(55, 65, 81, 0.1), rgba(75, 85, 99, 0.05));
  }
  
  &.emotion-warm {
    background: linear-gradient(135deg, rgba(245, 158, 11, 0.1), rgba(251, 191, 36, 0.05));
  }
  
  &.emotion-harmonious {
    background: linear-gradient(135deg, rgba(5, 150, 105, 0.1), rgba(16, 185, 129, 0.05));
  }
  
  &.emotion-tense {
    background: linear-gradient(135deg, rgba(239, 68, 68, 0.1), rgba(248, 113, 113, 0.05));
  }
  
  &.animated {
    animation: background-breathe 4s ease-in-out infinite;
  }
}

// 动画定义
@keyframes ray-pulse {
  0%, 100% { opacity: 0.6; transform: scaleY(1); }
  50% { opacity: 1; transform: scaleY(1.2); }
}

@keyframes foundation-settle {
  0% { transform: translateY(2px); }
  50% { transform: translateY(0); }
  100% { transform: translateY(2px); }
}

@keyframes justice-pulse {
  0%, 100% { opacity: 0.4; transform: scale(1); }
  50% { opacity: 0.8; transform: scale(1.1); }
}

@keyframes node-pulse {
  0%, 100% { transform: translate(-50%, -50%) scale(1); }
  50% { transform: translate(-50%, -50%) scale(1.1); }
}

@keyframes connection-flow {
  0% { stroke-dashoffset: 0; }
  100% { stroke-dashoffset: 20; }
}

@keyframes background-breathe {
  0%, 100% { opacity: 0.8; }
  50% { opacity: 1; }
}

// 过渡动画
.wisdom-slide-enter-active,
.wisdom-slide-leave-active {
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.wisdom-slide-enter-from,
.wisdom-slide-leave-to {
  opacity: 0;
  transform: translate(-50%, -50%) scale(0.9);
}

// 响应式设计
@media (max-width: 768px) {
  .legal-concept-visualizer {
    padding: 15px;
  }
  
  .wisdom-card {
    width: 280px;
    
    .wisdom-content {
      padding: 15px;
    }
  }
  
  .relationship-network {
    width: 160px;
    height: 160px;
  }
}
</style>