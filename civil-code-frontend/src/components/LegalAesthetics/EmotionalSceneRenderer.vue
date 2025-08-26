<template>
  <div class="emotional-scene-renderer" :class="sceneClasses">
    <!-- 主场景容器 -->
    <div class="scene-container" :style="sceneStyle">
      <!-- 背景层 -->
      <div class="scene-background">
        <!-- 动态粒子效果 -->
        <div class="particles-layer">
          <div 
            v-for="particle in particles" 
            :key="particle.id"
            class="particle"
            :style="particle.style"
          ></div>
        </div>
        
        <!-- 光影效果 -->
        <div class="lighting-layer" :style="lightingStyle">
          <div class="light-source" :style="lightSourceStyle"></div>
          <div class="ambient-glow" :style="ambientGlowStyle"></div>
        </div>
        
        <!-- 情感色彩层 -->
        <div class="emotion-layer" :style="emotionLayerStyle"></div>
      </div>
      
      <!-- 场景内容 -->
      <div class="scene-content">
        <slot></slot>
      </div>
      
      <!-- 法律氛围指示器 -->
      <div class="legal-atmosphere-indicator">
        <div class="atmosphere-icon">{{ atmosphereIcon }}</div>
        <div class="atmosphere-text">{{ atmosphereText }}</div>
        <div class="atmosphere-meter">
          <div 
            class="meter-fill" 
            :style="{ width: `${atmosphereIntensity * 100}%` }"
          ></div>
        </div>
      </div>
      
      <!-- 情感波纹效果 -->
      <div v-if="showRipples" class="emotion-ripples">
        <div 
          v-for="ripple in ripples" 
          :key="ripple.id"
          class="ripple"
          :style="ripple.style"
        ></div>
      </div>
    </div>
    
    <!-- 场景转换遮罩 -->
    <transition name="scene-transition">
      <div v-if="isTransitioning" class="transition-mask" :style="transitionStyle">
        <div class="transition-content">
          <div class="transition-icon">⚖️</div>
          <div class="transition-text">{{ transitionText }}</div>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch, onMounted, onUnmounted } from 'vue'

interface SceneEmotion {
  type: 'solemn' | 'warm' | 'tense' | 'harmonious' | 'mysterious' | 'hopeful'
  intensity: number // 0-1
  primaryColor: string
  secondaryColor: string
  lightDirection: number // 0-360 degrees
  particleCount: number
}

interface Props {
  emotion: SceneEmotion
  showAtmosphere?: boolean
  enableParticles?: boolean
  enableLighting?: boolean
  transitionDuration?: number
  isTransitioning?: boolean
  transitionText?: string
}

const props = withDefaults(defineProps<Props>(), {
  showAtmosphere: true,
  enableParticles: true,
  enableLighting: true,
  transitionDuration: 1000,
  isTransitioning: false,
  transitionText: '场景转换中...'
})

// 粒子系统
const particles = ref<Array<{
  id: number
  style: Record<string, string>
}>>([])

const ripples = ref<Array<{
  id: number
  style: Record<string, string>
}>>([])

const showRipples = ref(false)

// 场景样式计算
const sceneClasses = computed(() => [
  `emotion-${props.emotion.type}`,
  `intensity-${Math.floor(props.emotion.intensity * 10)}`,
  { 'transitioning': props.isTransitioning }
])

const sceneStyle = computed(() => ({
  '--primary-color': props.emotion.primaryColor,
  '--secondary-color': props.emotion.secondaryColor,
  '--intensity': props.emotion.intensity,
  '--transition-duration': `${props.transitionDuration}ms`
}))

// 光影效果
const lightingStyle = computed(() => ({
  opacity: props.enableLighting ? props.emotion.intensity * 0.8 : 0
}))

const lightSourceStyle = computed(() => ({
  background: `radial-gradient(circle, ${props.emotion.primaryColor}40, transparent)`,
  transform: `rotate(${props.emotion.lightDirection}deg) translateY(-50px)`,
  opacity: props.emotion.intensity
}))

const ambientGlowStyle = computed(() => ({
  background: `linear-gradient(${props.emotion.lightDirection}deg, 
    ${props.emotion.primaryColor}20, 
    ${props.emotion.secondaryColor}10, 
    transparent)`,
  opacity: props.emotion.intensity * 0.6
}))

// 情感色彩层
const emotionLayerStyle = computed(() => {
  const gradientDirection = (props.emotion.lightDirection + 90) % 360
  return {
    background: `linear-gradient(${gradientDirection}deg, 
      ${props.emotion.primaryColor}${Math.floor(props.emotion.intensity * 30).toString(16).padStart(2, '0')}, 
      ${props.emotion.secondaryColor}${Math.floor(props.emotion.intensity * 20).toString(16).padStart(2, '0')}, 
      transparent)`,
    mixBlendMode: 'multiply'
  }
})

// 法律氛围指示器
const atmosphereIcon = computed(() => {
  switch (props.emotion.type) {
    case 'solemn': return '🏛️'
    case 'warm': return '🏠'
    case 'tense': return '⚡'
    case 'harmonious': return '🕊️'
    case 'mysterious': return '🔍'
    case 'hopeful': return '🌅'
    default: return '⚖️'
  }
})

const atmosphereText = computed(() => {
  switch (props.emotion.type) {
    case 'solemn': return '庄严肃穆'
    case 'warm': return '温馨和谐'
    case 'tense': return '紧张激烈'
    case 'harmonious': return '平和安详'
    case 'mysterious': return '神秘深邃'
    case 'hopeful': return '充满希望'
    default: return '法律氛围'
  }
})

const atmosphereIntensity = computed(() => props.emotion.intensity)

// 转换样式
const transitionStyle = computed(() => ({
  background: `linear-gradient(45deg, 
    ${props.emotion.primaryColor}80, 
    ${props.emotion.secondaryColor}60)`
}))

// 粒子生成
const generateParticles = () => {
  if (!props.enableParticles) return
  
  particles.value = []
  const count = Math.floor(props.emotion.particleCount * props.emotion.intensity)
  
  for (let i = 0; i < count; i++) {
    particles.value.push({
      id: i,
      style: {
        left: `${Math.random() * 100}%`,
        top: `${Math.random() * 100}%`,
        width: `${Math.random() * 4 + 1}px`,
        height: `${Math.random() * 4 + 1}px`,
        backgroundColor: props.emotion.primaryColor,
        opacity: `${Math.random() * 0.6 + 0.2}`,
        animationDelay: `${Math.random() * 3}s`,
        animationDuration: `${Math.random() * 4 + 2}s`
      }
    })
  }
}

// 情感波纹效果
const triggerEmotionRipple = (x: number, y: number) => {
  const rippleId = Date.now()
  ripples.value.push({
    id: rippleId,
    style: {
      left: `${x}px`,
      top: `${y}px`,
      borderColor: props.emotion.primaryColor,
      animationDuration: `${1 + props.emotion.intensity}s`
    }
  })
  
  setTimeout(() => {
    ripples.value = ripples.value.filter(r => r.id !== rippleId)
  }, (1 + props.emotion.intensity) * 1000)
}

// 监听情感变化
watch(() => props.emotion, () => {
  generateParticles()
  showRipples.value = true
  setTimeout(() => {
    showRipples.value = false
  }, 2000)
}, { deep: true })

// 鼠标交互
const handleMouseMove = (event: MouseEvent) => {
  if (Math.random() < 0.1) { // 10%概率触发波纹
    const rect = (event.currentTarget as HTMLElement).getBoundingClientRect()
    triggerEmotionRipple(
      event.clientX - rect.left,
      event.clientY - rect.top
    )
  }
}

onMounted(() => {
  generateParticles()
})
</script>

<style scoped lang="scss">
.emotional-scene-renderer {
  position: relative;
  width: 100%;
  height: 100%;
  overflow: hidden;
  border-radius: 12px;
  transition: all var(--transition-duration, 1000ms) cubic-bezier(0.4, 0, 0.2, 1);
}

.scene-container {
  position: relative;
  width: 100%;
  height: 100%;
  cursor: pointer;
}

// 背景层
.scene-background {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 1;
}

// 粒子层
.particles-layer {
  position: absolute;
  width: 100%;
  height: 100%;
  pointer-events: none;
  
  .particle {
    position: absolute;
    border-radius: 50%;
    animation: particle-float linear infinite;
  }
}

// 光影层
.lighting-layer {
  position: absolute;
  width: 100%;
  height: 100%;
  pointer-events: none;
  
  .light-source {
    position: absolute;
    top: 20%;
    left: 50%;
    width: 200px;
    height: 200px;
    border-radius: 50%;
    transform-origin: center;
    filter: blur(40px);
  }
  
  .ambient-glow {
    position: absolute;
    width: 100%;
    height: 100%;
    filter: blur(20px);
  }
}

// 情感色彩层
.emotion-layer {
  position: absolute;
  width: 100%;
  height: 100%;
  pointer-events: none;
}

// 场景内容
.scene-content {
  position: relative;
  width: 100%;
  height: 100%;
  z-index: 5;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
}

// 法律氛围指示器
.legal-atmosphere-indicator {
  position: absolute;
  top: 20px;
  right: 20px;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  padding: 12px 16px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  gap: 8px;
  z-index: 6;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  
  .atmosphere-icon {
    font-size: 20px;
  }
  
  .atmosphere-text {
    font-size: 14px;
    font-weight: 500;
    color: #374151;
    white-space: nowrap;
  }
  
  .atmosphere-meter {
    width: 60px;
    height: 4px;
    background: #e5e7eb;
    border-radius: 2px;
    overflow: hidden;
    
    .meter-fill {
      height: 100%;
      background: var(--primary-color);
      transition: width 0.5s ease;
      border-radius: 2px;
    }
  }
}

// 情感波纹
.emotion-ripples {
  position: absolute;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 4;
  
  .ripple {
    position: absolute;
    width: 20px;
    height: 20px;
    border: 2px solid;
    border-radius: 50%;
    transform: translate(-50%, -50%);
    animation: ripple-expand ease-out forwards;
  }
}

// 转换遮罩
.transition-mask {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 10;
  
  .transition-content {
    text-align: center;
    color: white;
    
    .transition-icon {
      font-size: 48px;
      margin-bottom: 16px;
      animation: transition-pulse 1s ease-in-out infinite;
    }
    
    .transition-text {
      font-size: 18px;
      font-weight: 500;
    }
  }
}

// 情感主题样式
.emotion-solemn {
  .scene-container {
    background: linear-gradient(135deg, #f3f4f6, #e5e7eb);
  }
  
  .legal-atmosphere-indicator {
    border-left: 4px solid #374151;
  }
}

.emotion-warm {
  .scene-container {
    background: linear-gradient(135deg, #fef3c7, #fde68a);
  }
  
  .legal-atmosphere-indicator {
    border-left: 4px solid #f59e0b;
  }
}

.emotion-tense {
  .scene-container {
    background: linear-gradient(135deg, #fee2e2, #fecaca);
  }
  
  .legal-atmosphere-indicator {
    border-left: 4px solid #ef4444;
  }
  
  &::before {
    content: '';
    position: absolute;
    width: 100%;
    height: 100%;
    background: radial-gradient(circle, transparent, rgba(239, 68, 68, 0.1));
    animation: tension-pulse 2s ease-in-out infinite;
    z-index: 2;
  }
}

.emotion-harmonious {
  .scene-container {
    background: linear-gradient(135deg, #d1fae5, #a7f3d0);
  }
  
  .legal-atmosphere-indicator {
    border-left: 4px solid #059669;
  }
}

.emotion-mysterious {
  .scene-container {
    background: linear-gradient(135deg, #e0e7ff, #c7d2fe);
  }
  
  .legal-atmosphere-indicator {
    border-left: 4px solid #4f46e5;
  }
  
  .particles-layer .particle {
    box-shadow: 0 0 10px currentColor;
  }
}

.emotion-hopeful {
  .scene-container {
    background: linear-gradient(135deg, #fef3c7, #ddd6fe);
  }
  
  .legal-atmosphere-indicator {
    border-left: 4px solid #8b5cf6;
  }
}

// 强度变化
.intensity-0, .intensity-1, .intensity-2 {
  filter: brightness(0.8) contrast(0.9);
}

.intensity-8, .intensity-9, .intensity-10 {
  filter: brightness(1.1) contrast(1.1) saturate(1.2);
}

// 动画定义
@keyframes particle-float {
  0% {
    transform: translateY(100vh) rotate(0deg);
    opacity: 0;
  }
  10% {
    opacity: 1;
  }
  90% {
    opacity: 1;
  }
  100% {
    transform: translateY(-100px) rotate(360deg);
    opacity: 0;
  }
}

@keyframes ripple-expand {
  0% {
    width: 20px;
    height: 20px;
    opacity: 0.8;
  }
  100% {
    width: 200px;
    height: 200px;
    opacity: 0;
  }
}

@keyframes tension-pulse {
  0%, 100% {
    opacity: 0.1;
  }
  50% {
    opacity: 0.3;
  }
}

@keyframes transition-pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.1);
  }
}

// 转换动画
.scene-transition-enter-active,
.scene-transition-leave-active {
  transition: all 0.8s cubic-bezier(0.4, 0, 0.2, 1);
}

.scene-transition-enter-from,
.scene-transition-leave-to {
  opacity: 0;
  transform: scale(0.95);
}

// 响应式设计
@media (max-width: 768px) {
  .legal-atmosphere-indicator {
    top: 10px;
    right: 10px;
    padding: 8px 12px;
    
    .atmosphere-text {
      font-size: 12px;
    }
    
    .atmosphere-meter {
      width: 40px;
    }
  }
  
  .transition-content {
    .transition-icon {
      font-size: 36px;
    }
    
    .transition-text {
      font-size: 16px;
    }
  }
}
</style>