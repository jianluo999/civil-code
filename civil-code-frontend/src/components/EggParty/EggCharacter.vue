<template>
  <div class="egg-character" :class="[`egg-${type}`, { 'is-active': isActive }]">
    <div class="egg-body">
      <div class="egg-face">
        <div class="egg-eyes">
          <div class="egg-eye left" :class="{ 'blink': isBlinking }"></div>
          <div class="egg-eye right" :class="{ 'blink': isBlinking }"></div>
        </div>
        <div class="egg-mouth" :class="moodClass"></div>
      </div>
      <div class="egg-accessories" v-if="accessories">
        <div v-for="accessory in accessories" :key="accessory" :class="`accessory-${accessory}`"></div>
      </div>
    </div>
    <div class="egg-shadow"></div>
    <div class="egg-name" v-if="name">{{ name }}</div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'

interface Props {
  type?: 'lawyer' | 'judge' | 'citizen' | 'student' | 'police'
  name?: string
  mood?: 'happy' | 'sad' | 'surprised' | 'angry' | 'neutral'
  isActive?: boolean
  accessories?: string[]
}

const props = withDefaults(defineProps<Props>(), {
  type: 'citizen',
  mood: 'happy',
  isActive: false,
  accessories: () => []
})

const isBlinking = ref(false)
let blinkInterval: NodeJS.Timeout | null = null

const moodClass = computed(() => `mood-${props.mood}`)

// 眨眼动画
const startBlinking = () => {
  blinkInterval = setInterval(() => {
    isBlinking.value = true
    setTimeout(() => {
      isBlinking.value = false
    }, 150)
  }, 3000 + Math.random() * 2000)
}

onMounted(() => {
  startBlinking()
})

onUnmounted(() => {
  if (blinkInterval) {
    clearInterval(blinkInterval)
  }
})
</script>

<style lang="scss" scoped>
.egg-character {
  position: relative;
  display: inline-block;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  
  &:hover {
    transform: translateY(-4px);
    
    .egg-body {
      animation: eggWobble 0.6s ease-in-out;
    }
  }
  
  &.is-active {
    .egg-body {
      animation: eggBounce 1s ease infinite;
    }
  }
}

.egg-body {
  width: 80px;
  height: 100px;
  background: linear-gradient(135deg, #FF6B9D 0%, #4ECDC4 100%);
  border-radius: 50% 50% 50% 50% / 60% 60% 40% 40%;
  position: relative;
  box-shadow: 
    0 8px 16px rgba(0, 0, 0, 0.1),
    inset 0 2px 4px rgba(255, 255, 255, 0.3);
  
  &::before {
    content: '';
    position: absolute;
    top: 10px;
    left: 15px;
    width: 20px;
    height: 15px;
    background: rgba(255, 255, 255, 0.4);
    border-radius: 50%;
    transform: rotate(-20deg);
  }
}

// 不同角色类型的颜色
.egg-lawyer .egg-body {
  background: linear-gradient(135deg, #6C5CE7 0%, #A29BFE 100%);
}

.egg-judge .egg-body {
  background: linear-gradient(135deg, #2D3436 0%, #636E72 100%);
}

.egg-student .egg-body {
  background: linear-gradient(135deg, #00B894 0%, #55EFC4 100%);
}

.egg-police .egg-body {
  background: linear-gradient(135deg, #0984E3 0%, #74B9FF 100%);
}

.egg-face {
  position: absolute;
  top: 25px;
  left: 50%;
  transform: translateX(-50%);
  width: 50px;
  height: 40px;
}

.egg-eyes {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.egg-eye {
  width: 12px;
  height: 12px;
  background: #2D3436;
  border-radius: 50%;
  position: relative;
  transition: all 0.15s ease;
  
  &::after {
    content: '';
    position: absolute;
    top: 2px;
    left: 2px;
    width: 4px;
    height: 4px;
    background: white;
    border-radius: 50%;
  }
  
  &.blink {
    height: 2px;
    border-radius: 2px;
  }
}

.egg-mouth {
  width: 20px;
  height: 10px;
  margin: 0 auto;
  border-radius: 0 0 20px 20px;
  transition: all 0.3s ease;
  
  &.mood-happy {
    background: #E84393;
    border-radius: 0 0 20px 20px;
  }
  
  &.mood-sad {
    background: #636E72;
    border-radius: 20px 20px 0 0;
    transform: rotate(180deg);
  }
  
  &.mood-surprised {
    background: #E84393;
    border-radius: 50%;
    width: 8px;
    height: 12px;
  }
  
  &.mood-angry {
    background: #E17055;
    border-radius: 0;
    transform: rotate(45deg);
    width: 16px;
    height: 3px;
  }
  
  &.mood-neutral {
    background: #636E72;
    border-radius: 2px;
    height: 3px;
  }
}

.egg-accessories {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
}

// 配饰样式
.accessory-hat {
  position: absolute;
  top: -15px;
  left: 50%;
  transform: translateX(-50%);
  width: 60px;
  height: 20px;
  background: #2D3436;
  border-radius: 30px 30px 0 0;
  
  &::after {
    content: '';
    position: absolute;
    top: 15px;
    left: -5px;
    width: 70px;
    height: 8px;
    background: #2D3436;
    border-radius: 50%;
  }
}

.accessory-glasses {
  position: absolute;
  top: 30px;
  left: 50%;
  transform: translateX(-50%);
  width: 40px;
  height: 15px;
  border: 2px solid #2D3436;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.3);
  
  &::before {
    content: '';
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    width: 8px;
    height: 2px;
    background: #2D3436;
  }
}

.accessory-tie {
  position: absolute;
  top: 60px;
  left: 50%;
  transform: translateX(-50%);
  width: 12px;
  height: 25px;
  background: #E84393;
  clip-path: polygon(0 0, 100% 0, 80% 100%, 20% 100%);
}

.egg-shadow {
  position: absolute;
  bottom: -10px;
  left: 50%;
  transform: translateX(-50%);
  width: 60px;
  height: 15px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 50%;
  filter: blur(4px);
}

.egg-name {
  position: absolute;
  bottom: -35px;
  left: 50%;
  transform: translateX(-50%);
  font-size: 12px;
  font-weight: 600;
  color: var(--egg-text-secondary);
  white-space: nowrap;
  background: var(--egg-bg-card);
  padding: 4px 8px;
  border-radius: 8px;
  box-shadow: var(--egg-shadow-sm);
}

@keyframes eggWobble {
  0% { transform: rotate(0deg); }
  15% { transform: rotate(-3deg); }
  30% { transform: rotate(2deg); }
  45% { transform: rotate(-2deg); }
  60% { transform: rotate(1deg); }
  75% { transform: rotate(-1deg); }
  100% { transform: rotate(0deg); }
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