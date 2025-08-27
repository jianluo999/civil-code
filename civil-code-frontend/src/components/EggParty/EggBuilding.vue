<template>
  <div class="egg-building" :class="[`building-${type}`, { 'is-interactive': isInteractive }]" @click="handleClick">
    <div class="building-body">
      <div class="building-roof"></div>
      <div class="building-main">
        <div class="building-windows">
          <div v-for="window in windows" :key="window" class="window" :class="{ 'lit': Math.random() > 0.5 }"></div>
        </div>
        <div class="building-door">
          <div class="door-handle"></div>
        </div>
      </div>
      <div class="building-sign" v-if="name">
        <span>{{ name }}</span>
      </div>
    </div>
    <div class="building-shadow"></div>
    <div class="interaction-indicator" v-if="isInteractive">
      <div class="indicator-icon">💬</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'

interface Props {
  type: 'court' | 'law-firm' | 'library' | 'school' | 'police' | 'residential' | 'commercial'
  name?: string
  isInteractive?: boolean
  size?: 'small' | 'medium' | 'large'
}

const props = withDefaults(defineProps<Props>(), {
  isInteractive: false,
  size: 'medium'
})

const emit = defineEmits<{
  click: [type: string, name?: string]
}>()

const windows = computed(() => {
  const counts = {
    small: 4,
    medium: 6,
    large: 9
  }
  return Array.from({ length: counts[props.size] }, (_, i) => i)
})

const handleClick = () => {
  if (props.isInteractive) {
    emit('click', props.type, props.name)
  }
}
</script>

<style lang="scss" scoped>
.egg-building {
  position: relative;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  
  &:hover {
    transform: translateY(-4px);
    
    .building-body {
      box-shadow: var(--egg-shadow-xl);
    }
  }
  
  &.is-interactive {
    .building-body::after {
      content: '';
      position: absolute;
      top: -2px;
      left: -2px;
      right: -2px;
      bottom: -2px;
      background: var(--egg-gradient-rainbow);
      border-radius: inherit;
      z-index: -1;
      opacity: 0;
      animation: buildingGlow 2s ease-in-out infinite;
    }
  }
}

.building-body {
  position: relative;
  border-radius: var(--egg-radius-lg);
  box-shadow: var(--egg-shadow-lg);
  overflow: hidden;
  background: var(--egg-bg-card);
}

.building-roof {
  height: 30px;
  background: linear-gradient(135deg, #E84393 0%, #FD79A8 100%);
  position: relative;
  
  &::before {
    content: '';
    position: absolute;
    top: -15px;
    left: 50%;
    transform: translateX(-50%);
    width: 0;
    height: 0;
    border-left: 40px solid transparent;
    border-right: 40px solid transparent;
    border-bottom: 20px solid #E84393;
  }
  
  &::after {
    content: '';
    position: absolute;
    top: 5px;
    left: 50%;
    transform: translateX(-50%);
    width: 8px;
    height: 15px;
    background: #2D3436;
    border-radius: 2px;
  }
}

.building-main {
  padding: var(--egg-space-md);
  min-height: 80px;
  position: relative;
}

.building-windows {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--egg-space-sm);
  margin-bottom: var(--egg-space-md);
}

.window {
  width: 20px;
  height: 20px;
  background: #74B9FF;
  border-radius: var(--egg-radius-sm);
  border: 2px solid #0984E3;
  position: relative;
  transition: all 0.3s ease;
  
  &::before {
    content: '';
    position: absolute;
    top: 50%;
    left: 0;
    right: 0;
    height: 1px;
    background: #0984E3;
  }
  
  &::after {
    content: '';
    position: absolute;
    left: 50%;
    top: 0;
    bottom: 0;
    width: 1px;
    background: #0984E3;
  }
  
  &.lit {
    background: #FFE66D;
    border-color: #FDCB6E;
    box-shadow: 0 0 8px rgba(255, 230, 109, 0.6);
    
    &::before,
    &::after {
      background: #FDCB6E;
    }
  }
}

.building-door {
  width: 30px;
  height: 40px;
  background: #8B4513;
  border-radius: var(--egg-radius-sm) var(--egg-radius-sm) 0 0;
  margin: 0 auto;
  position: relative;
  border: 2px solid #654321;
  
  .door-handle {
    position: absolute;
    right: 4px;
    top: 50%;
    transform: translateY(-50%);
    width: 4px;
    height: 4px;
    background: #FFD700;
    border-radius: 50%;
  }
}

.building-sign {
  position: absolute;
  top: -10px;
  left: 50%;
  transform: translateX(-50%);
  background: var(--egg-bg-card);
  padding: var(--egg-space-xs) var(--egg-space-sm);
  border-radius: var(--egg-radius-sm);
  box-shadow: var(--egg-shadow-md);
  font-size: var(--egg-text-xs);
  font-weight: 600;
  color: var(--egg-text-primary);
  white-space: nowrap;
}

.building-shadow {
  position: absolute;
  bottom: -8px;
  left: 50%;
  transform: translateX(-50%);
  width: 80%;
  height: 12px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 50%;
  filter: blur(4px);
}

.interaction-indicator {
  position: absolute;
  top: -20px;
  right: -10px;
  width: 30px;
  height: 30px;
  background: var(--egg-gradient-primary);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  animation: eggBounce 1s ease infinite;
  
  .indicator-icon {
    font-size: 16px;
  }
}

// 不同建筑类型的样式
.building-court .building-roof {
  background: linear-gradient(135deg, #2D3436 0%, #636E72 100%);
  
  &::before {
    border-bottom-color: #2D3436;
  }
}

.building-law-firm .building-roof {
  background: linear-gradient(135deg, #6C5CE7 0%, #A29BFE 100%);
  
  &::before {
    border-bottom-color: #6C5CE7;
  }
}

.building-library .building-roof {
  background: linear-gradient(135deg, #00B894 0%, #55EFC4 100%);
  
  &::before {
    border-bottom-color: #00B894;
  }
}

.building-school .building-roof {
  background: linear-gradient(135deg, #FDCB6E 0%, #FFE66D 100%);
  
  &::before {
    border-bottom-color: #FDCB6E;
  }
}

.building-police .building-roof {
  background: linear-gradient(135deg, #0984E3 0%, #74B9FF 100%);
  
  &::before {
    border-bottom-color: #0984E3;
  }
}

@keyframes buildingGlow {
  0%, 100% { opacity: 0; }
  50% { opacity: 0.3; }
}

@keyframes eggBounce {
  0%, 20%, 53%, 80%, 100% {
    transform: translate3d(0, 0, 0);
  }
  40%, 43% {
    transform: translate3d(0, -8px, 0);
  }
  70% {
    transform: translate3d(0, -4px, 0);
  }
  90% {
    transform: translate3d(0, -2px, 0);
  }
}
</style>