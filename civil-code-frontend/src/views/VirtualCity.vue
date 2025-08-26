<template>
  <div class="virtual-city">
    <!-- 城市背景层 -->
    <div class="city-background">
      <div class="sky-gradient"></div>
      <div class="clouds-layer">
        <div v-for="cloud in clouds" :key="cloud.id" class="cloud" :style="cloud.style"></div>
      </div>
      <div class="mountains-layer"></div>
    </div>
    
    <!-- 城市主体 -->
    <div class="city-main">
      <!-- 城市全景 -->
      <div class="city-panorama" ref="cityPanorama">
        <!-- 城市区域 -->
        <div class="city-districts">
          <div 
            v-for="district in cityDistricts" 
            :key="district.id"
            @click="enterDistrict(district)"
            @mouseenter="showDistrictInfo(district)"
            @mouseleave="hideDistrictInfo"
            class="district"
            :class="[`district-${district.type}`, { 
              active: activeDistrict?.id === district.id,
              available: district.available,
              locked: !district.available
            }]"
            :style="district.style"
          >
            <!-- 区域建筑 -->
            <div class="district-buildings">
              <div 
                v-for="building in district.buildings" 
                :key="building.id"
                class="building"
                :class="`building-${building.type}`"
                :style="building.style"
              >
                <div class="building-icon">{{ building.icon }}</div>
                <div class="building-glow" v-if="building.hasScenario"></div>
              </div>
            </div>
            
            <!-- 区域标签 -->
            <div class="district-label">
              <div class="label-icon">{{ district.icon }}</div>
              <div class="label-text">{{ district.name }}</div>
              <div v-if="district.scenarioCount > 0" class="scenario-count">
                {{ district.scenarioCount }}个场景
              </div>
            </div>
            
            <!-- 解锁提示 -->
            <div v-if="!district.available" class="lock-overlay">
              <div class="lock-icon">🔒</div>
              <div class="unlock-condition">{{ district.unlockCondition }}</div>
            </div>
          </div>
        </div>
        
        <!-- 用户角色 -->
        <div class="user-avatar" :style="userAvatarStyle">
          <div class="avatar-character">
            <div class="character-body">👤</div>
            <div class="character-shadow"></div>
          </div>
          <div class="avatar-name">{{ currentUser.name }}</div>
        </div>
        
        <!-- 场景提示气泡 -->
        <transition name="bubble-fade">
          <div v-if="activeScenario" class="scenario-bubble" :style="scenarioBubbleStyle">
            <div class="bubble-content">
              <div class="bubble-title">{{ activeScenario.title }}</div>
              <div class="bubble-description">{{ activeScenario.description }}</div>
              <div class="bubble-actions">
                <button @click="startScenario(activeScenario)" class="start-btn">
                  开始体验
                </button>
                <button @click="dismissScenario" class="dismiss-btn">
                  稍后再说
                </button>
              </div>
            </div>
            <div class="bubble-arrow"></div>
          </div>
        </transition>
      </div>
    </div>
    
    <!-- 用户状态栏 -->
    <div class="user-status-bar">
      <div class="status-left">
        <div class="user-info">
          <div class="user-avatar-small">
            <img :src="currentUser.avatar" :alt="currentUser.name" />
          </div>
          <div class="user-details">
            <div class="user-name">{{ currentUser.name }}</div>
            <div class="user-level">{{ currentUser.level }}级法律学习者</div>
          </div>
        </div>
        
        <div class="progress-info">
          <div class="progress-item">
            <div class="progress-label">学习进度</div>
            <div class="progress-bar">
              <div class="progress-fill" :style="{ width: `${currentUser.learningProgress}%` }"></div>
            </div>
            <div class="progress-text">{{ currentUser.learningProgress }}%</div>
          </div>
          
          <div class="progress-item">
            <div class="progress-label">法律素养</div>
            <div class="progress-bar">
              <div class="progress-fill legal-literacy" :style="{ width: `${currentUser.legalLiteracy}%` }"></div>
            </div>
            <div class="progress-text">{{ currentUser.legalLiteracy }}%</div>
          </div>
        </div>
      </div>
      
      <div class="status-right">
        <div class="achievements">
          <div class="achievement-item" v-for="achievement in recentAchievements" :key="achievement.id">
            <div class="achievement-icon">{{ achievement.icon }}</div>
            <div class="achievement-name">{{ achievement.name }}</div>
          </div>
        </div>
        
        <div class="quick-stats">
          <div class="stat-item">
            <div class="stat-icon">📚</div>
            <div class="stat-value">{{ currentUser.casesStudied }}</div>
            <div class="stat-label">案例学习</div>
          </div>
          <div class="stat-item">
            <div class="stat-icon">⚖️</div>
            <div class="stat-value">{{ currentUser.scenariosCompleted }}</div>
            <div class="stat-label">场景完成</div>
          </div>
          <div class="stat-item">
            <div class="stat-icon">🏆</div>
            <div class="stat-value">{{ currentUser.achievements }}</div>
            <div class="stat-label">获得成就</div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 快捷功能面板 -->
    <div class="quick-actions-panel">
      <div class="panel-header">
        <h3>快捷功能</h3>
        <button @click="toggleQuickPanel" class="toggle-btn">
          {{ showQuickPanel ? '收起' : '展开' }}
        </button>
      </div>
      
      <transition name="panel-slide">
        <div v-if="showQuickPanel" class="panel-content">
          <div class="action-grid">
            <router-link to="/cases" class="action-item">
              <div class="action-icon">📚</div>
              <div class="action-label">案例库</div>
              <div class="action-desc">学习真实案例</div>
            </router-link>
            
            <router-link to="/learning" class="action-item">
              <div class="action-icon">🎓</div>
              <div class="action-label">学习中心</div>
              <div class="action-desc">系统化学习</div>
            </router-link>
            
            <router-link to="/community" class="action-item">
              <div class="action-icon">👥</div>
              <div class="action-label">法律社区</div>
              <div class="action-desc">交流分享</div>
            </router-link>
            
            <router-link to="/legal-aesthetics" class="action-item">
              <div class="action-icon">🎨</div>
              <div class="action-label">法律美学</div>
              <div class="action-desc">艺术体验</div>
            </router-link>
          </div>
        </div>
      </transition>
    </div>
    
    <!-- 区域信息面板 -->
    <transition name="info-slide">
      <div v-if="districtInfo" class="district-info-panel">
        <div class="info-header">
          <div class="info-icon">{{ districtInfo.icon }}</div>
          <div class="info-title">{{ districtInfo.name }}</div>
        </div>
        
        <div class="info-content">
          <div class="info-description">{{ districtInfo.description }}</div>
          
          <div class="info-stats">
            <div class="stat">
              <span class="stat-label">可用场景:</span>
              <span class="stat-value">{{ districtInfo.scenarioCount }}</span>
            </div>
            <div class="stat">
              <span class="stat-label">完成度:</span>
              <span class="stat-value">{{ districtInfo.completionRate }}%</span>
            </div>
            <div class="stat">
              <span class="stat-label">难度等级:</span>
              <span class="stat-value">{{ districtInfo.difficulty }}</span>
            </div>
          </div>
          
          <div class="info-scenarios">
            <h4>热门场景</h4>
            <div class="scenario-list">
              <div 
                v-for="scenario in districtInfo.popularScenarios" 
                :key="scenario.id"
                class="scenario-item"
              >
                <div class="scenario-icon">{{ scenario.icon }}</div>
                <div class="scenario-name">{{ scenario.name }}</div>
                <div class="scenario-difficulty">{{ scenario.difficulty }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </transition>
    
    <!-- 天气和时间显示 -->
    <div class="weather-time-display">
      <div class="time-info">
        <div class="current-time">{{ currentTime }}</div>
        <div class="current-date">{{ currentDate }}</div>
      </div>
      
      <div class="weather-info">
        <div class="weather-icon">{{ weather.icon }}</div>
        <div class="weather-desc">{{ weather.description }}</div>
      </div>
    </div>
    
    <!-- 背景音乐控制 -->
    <div class="music-control">
      <button @click="toggleMusic" class="music-btn" :class="{ playing: isMusicPlaying }">
        {{ isMusicPlaying ? '🔊' : '🔇' }}
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted, computed } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

// 响应式数据
const cityPanorama = ref<HTMLElement>()
const activeDistrict = ref(null)
const activeScenario = ref(null)
const districtInfo = ref(null)
const showQuickPanel = ref(true)
const isMusicPlaying = ref(false)
const currentTime = ref('')
const currentDate = ref('')

// 用户数据
const currentUser = reactive({
  name: '法律学习者',
  avatar: '/images/avatar-default.png',
  level: 5,
  learningProgress: 68,
  legalLiteracy: 72,
  casesStudied: 45,
  scenariosCompleted: 23,
  achievements: 12
})

// 最近成就
const recentAchievements = ref([
  { id: 1, icon: '🏆', name: '案例达人' },
  { id: 2, icon: '⚖️', name: '正义使者' },
  { id: 3, icon: '📚', name: '勤奋学者' }
])

// 天气信息
const weather = reactive({
  icon: '☀️',
  description: '晴朗'
})

// 云朵动画
const clouds = ref([
  { id: 1, style: { left: '10%', top: '20%', animationDelay: '0s' } },
  { id: 2, style: { left: '60%', top: '15%', animationDelay: '5s' } },
  { id: 3, style: { left: '85%', top: '25%', animationDelay: '10s' } }
])

// 城市区域数据
const cityDistricts = ref([
  {
    id: 1,
    name: '住宅区',
    type: 'residential',
    icon: '🏠',
    description: '体验日常生活中的法律场景，学习物权、邻里关系等知识',
    available: true,
    scenarioCount: 12,
    completionRate: 75,
    difficulty: '初级',
    unlockCondition: '',
    style: {
      left: '15%',
      top: '45%',
      width: '200px',
      height: '150px'
    },
    buildings: [
      { id: 1, type: 'house', icon: '🏘️', hasScenario: true, style: { left: '20%', top: '30%' } },
      { id: 2, type: 'apartment', icon: '🏢', hasScenario: true, style: { left: '60%', top: '20%' } },
      { id: 3, type: 'park', icon: '🌳', hasScenario: false, style: { left: '40%', top: '60%' } }
    ],
    popularScenarios: [
      { id: 1, name: '停车位纠纷', icon: '🚗', difficulty: '中级' },
      { id: 2, name: '噪音投诉', icon: '🔊', difficulty: '初级' },
      { id: 3, name: '物业费争议', icon: '💰', difficulty: '中级' }
    ]
  },
  {
    id: 2,
    name: '商业区',
    type: 'commercial',
    icon: '🏪',
    description: '学习商业交易、消费者权益保护等商业法律知识',
    available: true,
    scenarioCount: 18,
    completionRate: 45,
    difficulty: '中级',
    unlockCondition: '',
    style: {
      left: '45%',
      top: '35%',
      width: '220px',
      height: '180px'
    },
    buildings: [
      { id: 1, type: 'mall', icon: '🏬', hasScenario: true, style: { left: '30%', top: '25%' } },
      { id: 2, type: 'bank', icon: '🏦', hasScenario: true, style: { left: '10%', top: '50%' } },
      { id: 3, type: 'restaurant', icon: '🍽️', hasScenario: true, style: { left: '70%', top: '40%' } }
    ],
    popularScenarios: [
      { id: 1, name: '网购纠纷', icon: '📦', difficulty: '初级' },
      { id: 2, name: '合同违约', icon: '📋', difficulty: '高级' },
      { id: 3, name: '食品安全', icon: '🍎', difficulty: '中级' }
    ]
  },
  {
    id: 3,
    name: '法院区',
    type: 'judicial',
    icon: '⚖️',
    description: '体验完整的诉讼流程，学习程序法和实体法知识',
    available: false,
    scenarioCount: 8,
    completionRate: 0,
    difficulty: '高级',
    unlockCondition: '完成10个基础场景后解锁',
    style: {
      left: '75%',
      top: '25%',
      width: '180px',
      height: '200px'
    },
    buildings: [
      { id: 1, type: 'courthouse', icon: '🏛️', hasScenario: true, style: { left: '40%', top: '30%' } },
      { id: 2, type: 'law-office', icon: '⚖️', hasScenario: true, style: { left: '20%', top: '60%' } }
    ],
    popularScenarios: [
      { id: 1, name: '民事诉讼', icon: '📜', difficulty: '高级' },
      { id: 2, name: '调解程序', icon: '🤝', difficulty: '中级' },
      { id: 3, name: '执行程序', icon: '🔨', difficulty: '高级' }
    ]
  },
  {
    id: 4,
    name: '学校区',
    type: 'educational',
    icon: '🎓',
    description: '学习教育相关的法律知识，了解学生权益保护',
    available: true,
    scenarioCount: 6,
    completionRate: 90,
    difficulty: '初级',
    unlockCondition: '',
    style: {
      left: '20%',
      top: '15%',
      width: '160px',
      height: '120px'
    },
    buildings: [
      { id: 1, type: 'school', icon: '🏫', hasScenario: true, style: { left: '50%', top: '40%' } },
      { id: 2, type: 'library', icon: '📚', hasScenario: false, style: { left: '20%', top: '60%' } }
    ],
    popularScenarios: [
      { id: 1, name: '校园霸凌', icon: '🚫', difficulty: '中级' },
      { id: 2, name: '教育合同', icon: '📝', difficulty: '初级' }
    ]
  }
])

// 计算属性
const userAvatarStyle = computed(() => ({
  left: '50%',
  top: '70%',
  transform: 'translate(-50%, -50%)'
}))

const scenarioBubbleStyle = computed(() => {
  if (!activeScenario.value) return {}
  return {
    left: '55%',
    top: '60%',
    transform: 'translate(-50%, -100%)'
  }
})

// 方法
const enterDistrict = (district: any) => {
  if (!district.available) {
    // 显示解锁提示
    return
  }
  
  activeDistrict.value = district
  
  // 模拟触发场景
  setTimeout(() => {
    if (district.buildings.some((b: any) => b.hasScenario)) {
      activeScenario.value = {
        id: Date.now(),
        title: `${district.name}场景体验`,
        description: `在${district.name}中体验真实的法律场景，学习相关法律知识`
      }
    }
  }, 500)
}

const showDistrictInfo = (district: any) => {
  districtInfo.value = district
}

const hideDistrictInfo = () => {
  districtInfo.value = null
}

const startScenario = (scenario: any) => {
  console.log('开始场景:', scenario)
  // 这里可以跳转到场景页面或打开场景模态框
  router.push('/scenarios')
}

const dismissScenario = () => {
  activeScenario.value = null
}

const toggleQuickPanel = () => {
  showQuickPanel.value = !showQuickPanel.value
}

const toggleMusic = () => {
  isMusicPlaying.value = !isMusicPlaying.value
  // 这里可以控制背景音乐的播放/暂停
}

const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleTimeString('zh-CN', { 
    hour: '2-digit', 
    minute: '2-digit' 
  })
  currentDate.value = now.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'long'
  })
}

// 生命周期
onMounted(() => {
  updateTime()
  const timeInterval = setInterval(updateTime, 1000)
  
  onUnmounted(() => {
    clearInterval(timeInterval)
  })
})
</script>

<style scoped lang="scss">
.virtual-city {
  width: 100vw;
  height: 100vh;
  position: relative;
  overflow: hidden;
  background: linear-gradient(to bottom, #87CEEB 0%, #98FB98 100%);
}

// 城市背景
.city-background {
  position: absolute;
  width: 100%;
  height: 100%;
  z-index: 1;
  
  .sky-gradient {
    position: absolute;
    width: 100%;
    height: 60%;
    background: linear-gradient(to bottom, 
      #87CEEB 0%, 
      #B0E0E6 50%, 
      #F0F8FF 100%);
  }
  
  .clouds-layer {
    position: absolute;
    width: 100%;
    height: 100%;
    
    .cloud {
      position: absolute;
      width: 80px;
      height: 40px;
      background: white;
      border-radius: 40px;
      opacity: 0.8;
      animation: cloud-drift 20s linear infinite;
      
      &::before,
      &::after {
        content: '';
        position: absolute;
        background: white;
        border-radius: 50%;
      }
      
      &::before {
        width: 50px;
        height: 50px;
        top: -25px;
        left: 10px;
      }
      
      &::after {
        width: 60px;
        height: 40px;
        top: -15px;
        right: 10px;
      }
    }
  }
  
  .mountains-layer {
    position: absolute;
    bottom: 0;
    width: 100%;
    height: 200px;
    background: linear-gradient(to top, #228B22, #32CD32);
    clip-path: polygon(0 100%, 20% 60%, 40% 80%, 60% 40%, 80% 70%, 100% 50%, 100% 100%);
  }
}

// 城市主体
.city-main {
  position: relative;
  width: 100%;
  height: 100%;
  z-index: 2;
}

.city-panorama {
  position: relative;
  width: 100%;
  height: 100%;
}

// 城市区域
.city-districts {
  position: relative;
  width: 100%;
  height: 100%;
}

.district {
  position: absolute;
  cursor: pointer;
  transition: all 0.3s ease;
  border-radius: 12px;
  
  &:hover {
    transform: scale(1.05);
    z-index: 10;
  }
  
  &.active {
    transform: scale(1.1);
    box-shadow: 0 0 30px rgba(30, 58, 138, 0.5);
  }
  
  &.locked {
    opacity: 0.6;
    cursor: not-allowed;
    filter: grayscale(50%);
  }
  
  &.district-residential {
    background: linear-gradient(135deg, rgba(255, 182, 193, 0.3), rgba(255, 218, 185, 0.3));
    border: 2px solid #FFB6C1;
  }
  
  &.district-commercial {
    background: linear-gradient(135deg, rgba(173, 216, 230, 0.3), rgba(176, 224, 230, 0.3));
    border: 2px solid #ADD8E6;
  }
  
  &.district-judicial {
    background: linear-gradient(135deg, rgba(221, 160, 221, 0.3), rgba(238, 130, 238, 0.3));
    border: 2px solid #DDA0DD;
  }
  
  &.district-educational {
    background: linear-gradient(135deg, rgba(144, 238, 144, 0.3), rgba(152, 251, 152, 0.3));
    border: 2px solid #90EE90;
  }
}

.district-buildings {
  position: relative;
  width: 100%;
  height: 100%;
  
  .building {
    position: absolute;
    font-size: 2rem;
    transition: all 0.3s ease;
    
    &:hover {
      transform: scale(1.2);
    }
    
    .building-icon {
      position: relative;
      z-index: 2;
    }
    
    .building-glow {
      position: absolute;
      top: 50%;
      left: 50%;
      transform: translate(-50%, -50%);
      width: 40px;
      height: 40px;
      background: radial-gradient(circle, rgba(255, 215, 0, 0.6), transparent);
      border-radius: 50%;
      animation: glow-pulse 2s ease-in-out infinite;
      z-index: 1;
    }
  }
}

.district-label {
  position: absolute;
  bottom: -40px;
  left: 50%;
  transform: translateX(-50%);
  text-align: center;
  background: rgba(255, 255, 255, 0.9);
  padding: 8px 12px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  
  .label-icon {
    font-size: 1.2rem;
    margin-bottom: 4px;
  }
  
  .label-text {
    font-weight: 600;
    color: #1e3a8a;
    margin-bottom: 2px;
  }
  
  .scenario-count {
    font-size: 0.8rem;
    color: #6b7280;
  }
}

.lock-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  color: white;
  
  .lock-icon {
    font-size: 2rem;
    margin-bottom: 8px;
  }
  
  .unlock-condition {
    font-size: 0.9rem;
    text-align: center;
    padding: 0 8px;
  }
}

// 用户角色
.user-avatar {
  position: absolute;
  z-index: 5;
  
  .avatar-character {
    position: relative;
    
    .character-body {
      font-size: 3rem;
      animation: character-bounce 2s ease-in-out infinite;
    }
    
    .character-shadow {
      position: absolute;
      bottom: -10px;
      left: 50%;
      transform: translateX(-50%);
      width: 30px;
      height: 10px;
      background: rgba(0, 0, 0, 0.2);
      border-radius: 50%;
      animation: shadow-pulse 2s ease-in-out infinite;
    }
  }
  
  .avatar-name {
    position: absolute;
    top: -30px;
    left: 50%;
    transform: translateX(-50%);
    background: rgba(255, 255, 255, 0.9);
    padding: 4px 8px;
    border-radius: 4px;
    font-size: 0.8rem;
    font-weight: 600;
    color: #1e3a8a;
    white-space: nowrap;
  }
}

// 场景提示气泡
.scenario-bubble {
  position: absolute;
  background: white;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
  max-width: 300px;
  z-index: 20;
  
  .bubble-content {
    .bubble-title {
      font-size: 1.1rem;
      font-weight: 600;
      color: #1e3a8a;
      margin-bottom: 8px;
    }
    
    .bubble-description {
      color: #4b5563;
      margin-bottom: 12px;
      line-height: 1.4;
    }
    
    .bubble-actions {
      display: flex;
      gap: 8px;
      
      .start-btn {
        flex: 1;
        padding: 8px 16px;
        background: #1e3a8a;
        color: white;
        border: none;
        border-radius: 6px;
        cursor: pointer;
        transition: all 0.3s ease;
        
        &:hover {
          background: #3b82f6;
        }
      }
      
      .dismiss-btn {
        flex: 1;
        padding: 8px 16px;
        background: #f3f4f6;
        color: #374151;
        border: 1px solid #d1d5db;
        border-radius: 6px;
        cursor: pointer;
        transition: all 0.3s ease;
        
        &:hover {
          background: #e5e7eb;
        }
      }
    }
  }
  
  .bubble-arrow {
    position: absolute;
    bottom: -8px;
    left: 50%;
    transform: translateX(-50%);
    width: 0;
    height: 0;
    border-left: 8px solid transparent;
    border-right: 8px solid transparent;
    border-top: 8px solid white;
  }
}

// 用户状态栏
.user-status-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-top: 1px solid #e2e8f0;
  padding: 16px 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  z-index: 100;
  
  .status-left {
    display: flex;
    align-items: center;
    gap: 24px;
    
    .user-info {
      display: flex;
      align-items: center;
      gap: 12px;
      
      .user-avatar-small {
        width: 48px;
        height: 48px;
        border-radius: 50%;
        overflow: hidden;
        border: 2px solid #1e3a8a;
        
        img {
          width: 100%;
          height: 100%;
          object-fit: cover;
        }
      }
      
      .user-details {
        .user-name {
          font-weight: 600;
          color: #1e3a8a;
        }
        
        .user-level {
          font-size: 0.9rem;
          color: #6b7280;
        }
      }
    }
    
    .progress-info {
      display: flex;
      gap: 20px;
      
      .progress-item {
        display: flex;
        align-items: center;
        gap: 8px;
        
        .progress-label {
          font-size: 0.9rem;
          color: #374151;
          min-width: 60px;
        }
        
        .progress-bar {
          width: 100px;
          height: 8px;
          background: #e5e7eb;
          border-radius: 4px;
          overflow: hidden;
          
          .progress-fill {
            height: 100%;
            background: #1e3a8a;
            transition: width 0.5s ease;
            
            &.legal-literacy {
              background: #10b981;
            }
          }
        }
        
        .progress-text {
          font-size: 0.9rem;
          font-weight: 600;
          color: #1e3a8a;
          min-width: 35px;
        }
      }
    }
  }
  
  .status-right {
    display: flex;
    align-items: center;
    gap: 24px;
    
    .achievements {
      display: flex;
      gap: 8px;
      
      .achievement-item {
        display: flex;
        align-items: center;
        gap: 4px;
        background: #f0f9ff;
        padding: 4px 8px;
        border-radius: 6px;
        border: 1px solid #bfdbfe;
        
        .achievement-icon {
          font-size: 1rem;
        }
        
        .achievement-name {
          font-size: 0.8rem;
          color: #1e40af;
        }
      }
    }
    
    .quick-stats {
      display: flex;
      gap: 16px;
      
      .stat-item {
        text-align: center;
        
        .stat-icon {
          font-size: 1.2rem;
          margin-bottom: 2px;
        }
        
        .stat-value {
          font-weight: 700;
          color: #1e3a8a;
          font-size: 1.1rem;
        }
        
        .stat-label {
          font-size: 0.8rem;
          color: #6b7280;
        }
      }
    }
  }
}

// 快捷功能面板
.quick-actions-panel {
  position: fixed;
  top: 20px;
  right: 20px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
  z-index: 50;
  min-width: 200px;
  
  .panel-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px 16px;
    border-bottom: 1px solid #e2e8f0;
    
    h3 {
      margin: 0;
      font-size: 1rem;
      color: #1e3a8a;
    }
    
    .toggle-btn {
      background: none;
      border: none;
      color: #6b7280;
      cursor: pointer;
      font-size: 0.9rem;
    }
  }
  
  .panel-content {
    padding: 16px;
    
    .action-grid {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: 12px;
      
      .action-item {
        display: flex;
        flex-direction: column;
        align-items: center;
        padding: 12px;
        background: #f8fafc;
        border-radius: 8px;
        text-decoration: none;
        transition: all 0.3s ease;
        
        &:hover {
          background: #f0f9ff;
          transform: translateY(-2px);
        }
        
        .action-icon {
          font-size: 1.5rem;
          margin-bottom: 4px;
        }
        
        .action-label {
          font-weight: 600;
          color: #1e3a8a;
          font-size: 0.9rem;
          margin-bottom: 2px;
        }
        
        .action-desc {
          font-size: 0.8rem;
          color: #6b7280;
          text-align: center;
        }
      }
    }
  }
}

// 区域信息面板
.district-info-panel {
  position: fixed;
  top: 50%;
  left: 20px;
  transform: translateY(-50%);
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
  padding: 20px;
  max-width: 300px;
  z-index: 30;
  
  .info-header {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 16px;
    
    .info-icon {
      font-size: 2rem;
    }
    
    .info-title {
      font-size: 1.3rem;
      font-weight: 600;
      color: #1e3a8a;
    }
  }
  
  .info-content {
    .info-description {
      color: #4b5563;
      line-height: 1.5;
      margin-bottom: 16px;
    }
    
    .info-stats {
      display: flex;
      flex-direction: column;
      gap: 8px;
      margin-bottom: 16px;
      
      .stat {
        display: flex;
        justify-content: space-between;
        
        .stat-label {
          color: #6b7280;
        }
        
        .stat-value {
          font-weight: 600;
          color: #1e3a8a;
        }
      }
    }
    
    .info-scenarios {
      h4 {
        margin: 0 0 8px 0;
        color: #1e3a8a;
        font-size: 1rem;
      }
      
      .scenario-list {
        display: flex;
        flex-direction: column;
        gap: 6px;
        
        .scenario-item {
          display: flex;
          align-items: center;
          gap: 8px;
          padding: 6px;
          background: #f8fafc;
          border-radius: 6px;
          
          .scenario-icon {
            font-size: 1rem;
          }
          
          .scenario-name {
            flex: 1;
            font-size: 0.9rem;
            color: #374151;
          }
          
          .scenario-difficulty {
            font-size: 0.8rem;
            color: #6b7280;
          }
        }
      }
    }
  }
}

// 天气时间显示
.weather-time-display {
  position: fixed;
  top: 20px;
  left: 20px;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  padding: 12px 16px;
  display: flex;
  align-items: center;
  gap: 16px;
  z-index: 40;
  
  .time-info {
    text-align: center;
    
    .current-time {
      font-size: 1.2rem;
      font-weight: 700;
      color: #1e3a8a;
    }
    
    .current-date {
      font-size: 0.8rem;
      color: #6b7280;
    }
  }
  
  .weather-info {
    display: flex;
    align-items: center;
    gap: 6px;
    
    .weather-icon {
      font-size: 1.5rem;
    }
    
    .weather-desc {
      font-size: 0.9rem;
      color: #374151;
    }
  }
}

// 音乐控制
.music-control {
  position: fixed;
  bottom: 120px;
  right: 20px;
  z-index: 50;
  
  .music-btn {
    width: 48px;
    height: 48px;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.9);
    border: 2px solid #e2e8f0;
    cursor: pointer;
    font-size: 1.2rem;
    transition: all 0.3s ease;
    
    &:hover {
      background: white;
      transform: scale(1.1);
    }
    
    &.playing {
      background: #1e3a8a;
      color: white;
      border-color: #1e3a8a;
    }
  }
}

// 动画定义
@keyframes cloud-drift {
  0% { transform: translateX(-100px); }
  100% { transform: translateX(calc(100vw + 100px)); }
}

@keyframes glow-pulse {
  0%, 100% { opacity: 0.6; transform: translate(-50%, -50%) scale(1); }
  50% { opacity: 1; transform: translate(-50%, -50%) scale(1.2); }
}

@keyframes character-bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

@keyframes shadow-pulse {
  0%, 100% { transform: translateX(-50%) scale(1); opacity: 0.2; }
  50% { transform: translateX(-50%) scale(0.8); opacity: 0.4; }
}

// 过渡动画
.bubble-fade-enter-active,
.bubble-fade-leave-active {
  transition: all 0.3s ease;
}

.bubble-fade-enter-from,
.bubble-fade-leave-to {
  opacity: 0;
  transform: translate(-50%, -100%) scale(0.9);
}

.panel-slide-enter-active,
.panel-slide-leave-active {
  transition: all 0.3s ease;
}

.panel-slide-enter-from,
.panel-slide-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

.info-slide-enter-active,
.info-slide-leave-active {
  transition: all 0.3s ease;
}

.info-slide-enter-from,
.info-slide-leave-to {
  opacity: 0;
  transform: translateY(-50%) translateX(-20px);
}

// 响应式设计
@media (max-width: 768px) {
  .user-status-bar {
    flex-direction: column;
    gap: 12px;
    padding: 12px 16px;
    
    .status-left {
      flex-direction: column;
      gap: 12px;
      width: 100%;
      
      .progress-info {
        width: 100%;
        justify-content: space-around;
      }
    }
    
    .status-right {
      width: 100%;
      justify-content: space-around;
      
      .achievements {
        flex-wrap: wrap;
      }
    }
  }
  
  .quick-actions-panel {
    top: 10px;
    right: 10px;
    left: 10px;
    
    .panel-content .action-grid {
      grid-template-columns: repeat(4, 1fr);
    }
  }
  
  .district-info-panel {
    left: 10px;
    right: 10px;
    max-width: none;
  }
  
  .weather-time-display {
    top: 10px;
    left: 10px;
    padding: 8px 12px;
    
    .time-info .current-time {
      font-size: 1rem;
    }
  }
}
</style>