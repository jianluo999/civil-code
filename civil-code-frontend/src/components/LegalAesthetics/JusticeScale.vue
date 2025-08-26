<template>
  <div class="justice-scale" :class="scaleClass">
    <!-- 天平支架 -->
    <div class="scale-stand">
      <div class="scale-base"></div>
      <div class="scale-pillar"></div>
    </div>
    
    <!-- 天平横梁 -->
    <div 
      class="scale-beam" 
      :style="{ transform: `rotate(${tiltAngle}deg)` }"
    >
      <!-- 左侧天平盘 -->
      <div class="scale-pan left-pan">
        <div class="pan-plate" :style="{ transform: `translateY(${leftPanOffset}px)` }">
          <div class="weight-indicator" :style="{ opacity: leftWeight }">
            <span class="weight-value">{{ Math.round(leftWeight * 100) }}%</span>
          </div>
        </div>
        <div class="pan-chains"></div>
      </div>
      
      <!-- 右侧天平盘 -->
      <div class="scale-pan right-pan">
        <div class="pan-plate" :style="{ transform: `translateY(${rightPanOffset}px)` }">
          <div class="weight-indicator" :style="{ opacity: rightWeight }">
            <span class="weight-value">{{ Math.round(rightWeight * 100) }}%</span>
          </div>
        </div>
        <div class="pan-chains"></div>
      </div>
    </div>
    
    <!-- 正义光环 -->
    <div 
      class="justice-aura" 
      :style="{ 
        opacity: justiceGlow,
        transform: `scale(${1 + justiceGlow * 0.2})`,
        background: `radial-gradient(circle, ${justiceColor}40 0%, transparent 70%)`
      }"
    ></div>
    
    <!-- 平衡状态指示 -->
    <div class="balance-indicator" :class="balanceState">
      <div class="balance-text">{{ balanceText }}</div>
      <div class="balance-icon">{{ balanceIcon }}</div>
    </div>
    
    <!-- 法理诗句 -->
    <transition name="poetry-fade">
      <div v-if="showPoetry" class="legal-poetry">
        <div class="poetry-text">{{ currentPoetry.verse }}</div>
        <div class="poetry-author">—— {{ currentPoetry.author }}</div>
      </div>
    </transition>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch, onMounted } from 'vue'

interface Props {
  leftWeight: number
  rightWeight: number
  showPoetry?: boolean
  animationDuration?: number
}

const props = withDefaults(defineProps<Props>(), {
  leftWeight: 0.5,
  rightWeight: 0.5,
  showPoetry: true,
  animationDuration: 1000
})

// 计算天平倾斜角度
const tiltAngle = computed(() => {
  const difference = props.leftWeight - props.rightWeight
  return difference * 15 // 最大倾斜15度
})

// 计算天平盘的垂直偏移
const leftPanOffset = computed(() => {
  return (props.rightWeight - props.leftWeight) * 20
})

const rightPanOffset = computed(() => {
  return (props.leftWeight - props.rightWeight) * 20
})

// 计算平衡状态
const balanceState = computed(() => {
  const difference = Math.abs(props.leftWeight - props.rightWeight)
  if (difference < 0.1) return 'balanced'
  if (difference < 0.3) return 'slightly-unbalanced'
  return 'unbalanced'
})

// 平衡状态文本
const balanceText = computed(() => {
  switch (balanceState.value) {
    case 'balanced': return '正义平衡'
    case 'slightly-unbalanced': return '轻微倾斜'
    case 'unbalanced': return '失衡状态'
    default: return '正义天平'
  }
})

// 平衡状态图标
const balanceIcon = computed(() => {
  switch (balanceState.value) {
    case 'balanced': return '⚖️'
    case 'slightly-unbalanced': return '⚠️'
    case 'unbalanced': return '❌'
    default: return '⚖️'
  }
})

// 正义光芒强度
const justiceGlow = computed(() => {
  const balance = 1 - Math.abs(props.leftWeight - props.rightWeight)
  return Math.max(0.2, balance)
})

// 正义颜色
const justiceColor = computed(() => {
  const balance = 1 - Math.abs(props.leftWeight - props.rightWeight)
  if (balance > 0.8) return '#059669' // 和谐绿
  if (balance > 0.5) return '#f59e0b' // 警告金
  return '#ef4444' // 失衡红
})

// 天平样式类
const scaleClass = computed(() => [
  `balance-${balanceState.value}`,
  { 'glowing': justiceGlow.value > 0.7 }
])

// 法理诗句
const poetryCollection = [
  {
    verse: '权利如星辰，照耀每个人的夜空',
    author: '法理之光'
  },
  {
    verse: '义务似大地，承载社会的根基',
    author: '责任之重'
  },
  {
    verse: '正义若天平，在动态中寻求平衡',
    author: '平衡之道'
  },
  {
    verse: '法律如江河，润泽万物而不争',
    author: '法之源流'
  }
]

const currentPoetry = ref(poetryCollection[0])

// 监听权重变化，触发诗句更新
watch([() => props.leftWeight, () => props.rightWeight], () => {
  if (props.showPoetry) {
    const randomIndex = Math.floor(Math.random() * poetryCollection.length)
    currentPoetry.value = poetryCollection[randomIndex]
  }
}, { deep: true })

onMounted(() => {
  // 初始化动画
  setTimeout(() => {
    const randomIndex = Math.floor(Math.random() * poetryCollection.length)
    currentPoetry.value = poetryCollection[randomIndex]
  }, 500)
})
</script>

<style scoped lang="scss">
.justice-scale {
  position: relative;
  width: 300px;
  height: 250px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  
  // 基础动画
  transition: all 0.8s cubic-bezier(0.4, 0, 0.2, 1);
  
  &.glowing {
    filter: drop-shadow(0 0 20px rgba(5, 150, 105, 0.3));
  }
}

// 天平支架
.scale-stand {
  position: absolute;
  bottom: 20px;
  z-index: 1;
  
  .scale-base {
    width: 80px;
    height: 12px;
    background: linear-gradient(135deg, #374151, #6b7280);
    border-radius: 6px;
    box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
  }
  
  .scale-pillar {
    width: 6px;
    height: 120px;
    background: linear-gradient(to right, #374151, #4b5563, #374151);
    margin: 0 auto;
    border-radius: 3px;
    box-shadow: inset 0 0 4px rgba(0, 0, 0, 0.3);
  }
}

// 天平横梁
.scale-beam {
  position: absolute;
  top: 50px;
  width: 200px;
  height: 4px;
  background: linear-gradient(to right, #d97706, #f59e0b, #d97706);
  border-radius: 2px;
  transform-origin: center;
  transition: transform 0.8s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
  z-index: 2;
}

// 天平盘
.scale-pan {
  position: absolute;
  top: -30px;
  
  &.left-pan {
    left: -20px;
  }
  
  &.right-pan {
    right: -20px;
  }
  
  .pan-plate {
    width: 60px;
    height: 60px;
    background: radial-gradient(circle, #fbbf24, #f59e0b);
    border-radius: 50%;
    border: 2px solid #d97706;
    display: flex;
    align-items: center;
    justify-content: center;
    transition: transform 0.8s cubic-bezier(0.4, 0, 0.2, 1);
    box-shadow: 
      0 4px 8px rgba(0, 0, 0, 0.2),
      inset 0 2px 4px rgba(255, 255, 255, 0.3);
  }
  
  .weight-indicator {
    text-align: center;
    color: #92400e;
    font-weight: bold;
    font-size: 12px;
    transition: opacity 0.3s ease;
  }
  
  .pan-chains {
    position: absolute;
    top: -30px;
    left: 50%;
    transform: translateX(-50%);
    width: 2px;
    height: 30px;
    background: repeating-linear-gradient(
      to bottom,
      #6b7280 0px,
      #6b7280 3px,
      transparent 3px,
      transparent 6px
    );
  }
}

// 正义光环
.justice-aura {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  border-radius: 50%;
  pointer-events: none;
  transition: all 0.8s ease;
  z-index: 0;
}

// 平衡状态指示器
.balance-indicator {
  position: absolute;
  bottom: -40px;
  text-align: center;
  transition: all 0.3s ease;
  
  .balance-text {
    font-size: 14px;
    font-weight: 600;
    margin-bottom: 4px;
  }
  
  .balance-icon {
    font-size: 20px;
  }
  
  &.balanced {
    color: #059669;
    .balance-text {
      text-shadow: 0 0 8px rgba(5, 150, 105, 0.5);
    }
  }
  
  &.slightly-unbalanced {
    color: #f59e0b;
  }
  
  &.unbalanced {
    color: #ef4444;
    animation: warning-pulse 2s ease-in-out infinite;
  }
}

// 法理诗句
.legal-poetry {
  position: absolute;
  top: -80px;
  left: 50%;
  transform: translateX(-50%);
  text-align: center;
  max-width: 250px;
  
  .poetry-text {
    font-size: 16px;
    color: #1e3a8a;
    font-weight: 500;
    line-height: 1.4;
    margin-bottom: 8px;
    text-shadow: 0 1px 2px rgba(30, 58, 138, 0.1);
  }
  
  .poetry-author {
    font-size: 12px;
    color: #6b7280;
    font-style: italic;
  }
}

// 动画效果
@keyframes warning-pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.6; }
}

.poetry-fade-enter-active,
.poetry-fade-leave-active {
  transition: all 0.8s ease;
}

.poetry-fade-enter-from,
.poetry-fade-leave-to {
  opacity: 0;
  transform: translateX(-50%) translateY(-10px);
}

// 响应式设计
@media (max-width: 768px) {
  .justice-scale {
    width: 250px;
    height: 200px;
  }
  
  .scale-beam {
    width: 160px;
  }
  
  .scale-pan .pan-plate {
    width: 50px;
    height: 50px;
  }
  
  .legal-poetry {
    max-width: 200px;
    
    .poetry-text {
      font-size: 14px;
    }
  }
}
</style>