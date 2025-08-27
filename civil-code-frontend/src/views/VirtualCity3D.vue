<template>
  <div class="virtual-city-3d">
    <!-- 3D场景容器 -->
    <div ref="threeContainer" class="three-container">
      <div class="scene-placeholder">
        <div class="loading-text">🏛️ 3D虚拟法律城市</div>
        <div class="loading-subtitle">Three.js场景加载中...</div>
        <div class="loading-spinner"></div>
        <div class="control-hints">
          <p>🎮 控制提示：</p>
          <p>WASD - 移动角色</p>
          <p>E - 交互</p>
          <p>鼠标 - 查看周围</p>
        </div>
      </div>
    </div>
    
    <!-- UI覆盖层 -->
    <div class="ui-overlay">
      <!-- 顶部信息栏 -->
      <div class="top-bar">
        <div class="location-info">
          <el-icon><Location /></el-icon>
          <span>{{ currentLocation }}</span>
        </div>
        
        <div class="status-info">
          <div class="time">{{ currentTime }}</div>
          <div class="weather">☀️ 晴朗</div>
        </div>
        
        <div class="controls">
          <el-button @click="showMapDialog = true" circle>
            <el-icon><MapLocation /></el-icon>
          </el-button>
          <el-button @click="showSettingsDialog = true" circle>
            <el-icon><Setting /></el-icon>
          </el-button>
        </div>
      </div>

      <!-- 左侧面板切换按钮 -->
      <div class="left-panel-toggle" @click="toggleLeftPanel">
        <el-icon v-if="!showLeftPanel"><ArrowRight /></el-icon>
        <el-icon v-else><ArrowLeft /></el-icon>
      </div>

      <!-- 左侧面板 -->
      <div class="left-panel" :class="{ 'panel-hidden': !showLeftPanel }">
        <div class="panel-header">
          <h3>任务面板</h3>
          <el-button @click="toggleLeftPanel" text>
            <el-icon><ArrowLeft /></el-icon>
          </el-button>
        </div>
        
        <div class="panel-content" v-show="showLeftPanel">
          <div class="current-task" v-if="currentTask">
            <h4>当前任务</h4>
            <div class="task-card">
              <div class="task-title">{{ currentTask.title }}</div>
              <div class="task-description">{{ currentTask.description }}</div>
              <div class="task-progress">
                <el-progress :percentage="currentTask.progress" />
              </div>
            </div>
          </div>
          
          <div class="objectives">
            <h4>目标列表</h4>
            <div class="objective-item" v-for="objective in objectives" :key="objective.id">
              <el-checkbox v-model="objective.completed">
                {{ objective.text }}
              </el-checkbox>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧面板切换按钮 -->
      <div class="right-panel-toggle" @click="toggleRightPanel">
        <el-icon v-if="!showRightPanel"><ArrowLeft /></el-icon>
        <el-icon v-else><ArrowRight /></el-icon>
      </div>

      <!-- 右侧面板 -->
      <div class="right-panel" :class="{ 'panel-hidden': !showRightPanel }">
        <div class="panel-header">
          <h3>法律知识</h3>
          <el-button @click="toggleRightPanel" text>
            <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
        
        <div class="panel-content" v-show="showRightPanel">
          <div class="knowledge-card" v-if="currentKnowledge">
            <div class="knowledge-title">{{ currentKnowledge.title }}</div>
            <div class="knowledge-content">{{ currentKnowledge.content }}</div>
            <div class="knowledge-article">
              <strong>相关条文：</strong>{{ currentKnowledge.article }}
            </div>
          </div>
        </div>
      </div>

      <!-- 底部控制栏 -->
      <div class="bottom-bar">
        <div class="movement-hint">
          <div class="hint-item">
            <kbd>W</kbd><kbd>A</kbd><kbd>S</kbd><kbd>D</kbd>
            <span>移动</span>
          </div>
          <div class="hint-item">
            <kbd>E</kbd>
            <span>交互</span>
          </div>
          <div class="hint-item">
            <kbd>ESC</kbd>
            <span>菜单</span>
          </div>
        </div>
        
        <div class="action-buttons">
          <el-button type="primary" @click="handleQuickAction">快速行动</el-button>
          <el-button @click="showInventory = !showInventory">背包</el-button>
        </div>
      </div>

      <!-- 交互提示 -->
      <div class="interaction-hint" v-if="showInteractionHint">
        <div class="hint-content">
          <el-icon><InfoFilled /></el-icon>
          <span>按 E 与 {{ interactionTarget }} 交互</span>
        </div>
      </div>

      <!-- 对话框 -->
      <div class="dialogue-box" v-if="showDialogue">
        <div class="dialogue-content">
          <div class="speaker">{{ currentDialogue.speaker }}</div>
          <div class="text">{{ currentDialogue.text }}</div>
          <div class="dialogue-actions">
            <el-button @click="nextDialogue">继续</el-button>
            <el-button @click="closeDialogue" type="info">结束对话</el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 地图弹窗 -->
    <el-dialog v-model="showMapDialog" title="虚拟城市地图" width="60%">
      <div class="map-container">
        <div class="map-placeholder">
          <p>🗺️ 城市地图</p>
          <p>当前位置：{{ currentLocation }}</p>
        </div>
      </div>
    </el-dialog>

    <!-- 设置弹窗 -->
    <el-dialog v-model="showSettingsDialog" title="设置" width="40%">
      <div class="settings-container">
        <div class="setting-item">
          <label>音效音量</label>
          <el-slider v-model="settings.soundVolume" />
        </div>
        <div class="setting-item">
          <label>音乐音量</label>
          <el-slider v-model="settings.musicVolume" />
        </div>
        <div class="setting-item">
          <label>画质设置</label>
          <el-select v-model="settings.quality">
            <el-option label="低" value="low" />
            <el-option label="中" value="medium" />
            <el-option label="高" value="high" />
          </el-select>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { 
  Location, 
  Setting, 
  MapLocation, 
  ArrowLeft, 
  ArrowRight, 
  InfoFilled 
} from '@element-plus/icons-vue'

// 响应式数据
const threeContainer = ref<HTMLElement>()
const currentTime = ref(new Date().toLocaleTimeString())
const currentLocation = ref('法律广场')

// 面板状态
const showLeftPanel = ref(false)
const showRightPanel = ref(false)
const showMapDialog = ref(false)
const showSettingsDialog = ref(false)
const showInventory = ref(false)
const showInteractionHint = ref(false)
const showDialogue = ref(false)

// 交互状态
const interactionTarget = ref('')
const playerPosition = reactive({ x: 400, y: 300 })

// 任务数据
const currentTask = ref({
  title: '探索法律城市',
  description: '熟悉虚拟法律城市的各个区域，了解基本的法律概念',
  progress: 25
})

const objectives = ref([
  { id: 1, text: '参观法院大楼', completed: false },
  { id: 2, text: '访问律师事务所', completed: false },
  { id: 3, text: '了解民法典基础', completed: true },
  { id: 4, text: '完成第一个案例', completed: false }
])

// 法律知识数据
const currentKnowledge = ref({
  title: '民法典总则',
  content: '民法典是新中国第一部以法典命名的法律，被称为"社会生活的百科全书"。',
  article: '第一条 为了保护民事主体的合法权益，调整民事关系，维护社会和经济秩序，适应中国特色社会主义发展要求，弘扬社会主义核心价值观，根据宪法，制定本法。'
})

// 对话数据
const currentDialogue = ref({
  speaker: '法官',
  text: '欢迎来到虚拟法律城市！这里你可以学习到丰富的法律知识。'
})

// 设置数据
const settings = reactive({
  soundVolume: 50,
  musicVolume: 30,
  quality: 'medium'
})

// 时间更新定时器
let timeInterval: NodeJS.Timeout | null = null

// 方法
const toggleLeftPanel = () => {
  showLeftPanel.value = !showLeftPanel.value
}

const toggleRightPanel = () => {
  showRightPanel.value = !showRightPanel.value
}

const handleQuickAction = () => {
  // 快速行动逻辑
  console.log('执行快速行动')
}

const nextDialogue = () => {
  // 下一段对话逻辑
  showDialogue.value = false
}

const closeDialogue = () => {
  showDialogue.value = false
}

const initThreeJS = () => {
  // Three.js 初始化逻辑
  console.log('初始化 Three.js 场景')
  // 这里将来会添加真正的 Three.js 代码
}

// 键盘控制
const handleKeyDown = (event: KeyboardEvent) => {
  switch (event.key.toLowerCase()) {
    case 'w':
      // 向前移动
      playerPosition.y = Math.max(0, playerPosition.y - 10)
      currentLocation.value = '向北移动中...'
      break
    case 's':
      // 向后移动
      playerPosition.y = Math.min(600, playerPosition.y + 10)
      currentLocation.value = '向南移动中...'
      break
    case 'a':
      // 向左移动
      playerPosition.x = Math.max(0, playerPosition.x - 10)
      currentLocation.value = '向西移动中...'
      break
    case 'd':
      // 向右移动
      playerPosition.x = Math.min(800, playerPosition.x + 10)
      currentLocation.value = '向东移动中...'
      break
    case 'e':
      // 交互
      if (showInteractionHint.value) {
        showDialogue.value = true
        showInteractionHint.value = false
      }
      break
  }
  
  // 重置位置描述
  setTimeout(() => {
    currentLocation.value = '法律广场'
  }, 1000)
}

// 生命周期
onMounted(() => {
  initThreeJS()
  
  // 添加键盘事件监听
  window.addEventListener('keydown', handleKeyDown)
  
  // 更新时间
  timeInterval = setInterval(() => {
    currentTime.value = new Date().toLocaleTimeString()
  }, 1000)
  
  // 模拟一些交互
  setTimeout(() => {
    showRightPanel.value = true
  }, 2000)
  
  setTimeout(() => {
    showInteractionHint.value = true
    interactionTarget.value = '法院大楼'
  }, 5000)
})

onUnmounted(() => {
  if (timeInterval) {
    clearInterval(timeInterval)
  }
  // 移除键盘事件监听
  window.removeEventListener('keydown', handleKeyDown)
})
</script>

<style lang="scss" scoped>
.virtual-city-3d {
  position: relative;
  width: 100vw;
  height: 100vh;
  overflow: hidden;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.three-container {
  width: 100%;
  height: 100%;
  position: relative;
}

.scene-placeholder {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
  color: white;
  z-index: 1;
  
  .loading-text {
    font-size: 2.5rem;
    font-weight: bold;
    margin-bottom: 1rem;
    text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.5);
  }
  
  .loading-subtitle {
    font-size: 1.2rem;
    margin-bottom: 2rem;
    opacity: 0.8;
  }
  
  .loading-spinner {
    width: 50px;
    height: 50px;
    border: 4px solid rgba(255, 255, 255, 0.3);
    border-top: 4px solid white;
    border-radius: 50%;
    animation: spin 1s linear infinite;
    margin: 0 auto 2rem;
  }
  
  .control-hints {
    background: rgba(0, 0, 0, 0.7);
    padding: 1.5rem;
    border-radius: 10px;
    backdrop-filter: blur(10px);
    
    p {
      margin: 0.5rem 0;
      font-size: 1rem;
    }
  }
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.ui-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 10;
  
  > * {
    pointer-events: auto;
  }
}

.top-bar {
  position: absolute;
  top: 20px;
  left: 20px;
  right: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: rgba(0, 0, 0, 0.7);
  padding: 15px 20px;
  border-radius: 10px;
  backdrop-filter: blur(10px);
  color: white;
  
  .location-info {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 1.1rem;
    font-weight: 500;
  }
  
  .status-info {
    display: flex;
    gap: 20px;
    
    .time, .weather {
      font-size: 0.9rem;
    }
  }
  
  .controls {
    display: flex;
    gap: 10px;
  }
}

.left-panel-toggle, .right-panel-toggle {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  background: rgba(0, 0, 0, 0.7);
  color: white;
  padding: 15px 8px;
  border-radius: 0 10px 10px 0;
  cursor: pointer;
  transition: all 0.3s ease;
  backdrop-filter: blur(10px);
  
  &:hover {
    background: rgba(0, 0, 0, 0.9);
  }
}

.left-panel-toggle {
  left: 0;
}

.right-panel-toggle {
  right: 0;
  border-radius: 10px 0 0 10px;
}

.left-panel, .right-panel {
  position: absolute;
  top: 100px;
  width: 300px;
  max-height: calc(100vh - 200px);
  background: rgba(0, 0, 0, 0.8);
  color: white;
  border-radius: 10px;
  backdrop-filter: blur(10px);
  transition: transform 0.3s ease;
  overflow-y: auto;
  
  &.panel-hidden {
    transform: translateX(-100%);
  }
  
  .panel-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 20px;
    border-bottom: 1px solid rgba(255, 255, 255, 0.2);
    
    h3 {
      margin: 0;
      font-size: 1.2rem;
    }
  }
  
  .panel-content {
    padding: 20px;
  }
}

.left-panel {
  left: 20px;
}

.right-panel {
  right: 20px;
  
  &.panel-hidden {
    transform: translateX(100%);
  }
}

.task-card, .knowledge-card {
  background: rgba(255, 255, 255, 0.1);
  padding: 15px;
  border-radius: 8px;
  margin-bottom: 15px;
  
  .task-title, .knowledge-title {
    font-weight: bold;
    margin-bottom: 8px;
    color: #64b5f6;
  }
  
  .task-description, .knowledge-content {
    margin-bottom: 10px;
    line-height: 1.5;
  }
  
  .knowledge-article {
    font-size: 0.9rem;
    opacity: 0.8;
    line-height: 1.4;
  }
}

.objective-item {
  margin-bottom: 10px;
}

.bottom-bar {
  position: absolute;
  bottom: 20px;
  left: 20px;
  right: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: rgba(0, 0, 0, 0.7);
  padding: 15px 20px;
  border-radius: 10px;
  backdrop-filter: blur(10px);
  color: white;
  
  .movement-hint {
    display: flex;
    gap: 20px;
    
    .hint-item {
      display: flex;
      align-items: center;
      gap: 8px;
      
      kbd {
        background: rgba(255, 255, 255, 0.2);
        padding: 4px 8px;
        border-radius: 4px;
        font-size: 0.8rem;
        min-width: 24px;
        text-align: center;
      }
      
      span {
        font-size: 0.9rem;
      }
    }
  }
  
  .action-buttons {
    display: flex;
    gap: 10px;
  }
}

.interaction-hint {
  position: absolute;
  top: 40%;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(0, 0, 0, 0.8);
  color: white;
  padding: 15px 20px;
  border-radius: 10px;
  backdrop-filter: blur(10px);
  animation: pulse 2s infinite;
  
  .hint-content {
    display: flex;
    align-items: center;
    gap: 10px;
    font-size: 1.1rem;
  }
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.7; }
}

.dialogue-box {
  position: absolute;
  bottom: 120px;
  left: 50%;
  transform: translateX(-50%);
  width: 80%;
  max-width: 600px;
  background: rgba(0, 0, 0, 0.9);
  color: white;
  border-radius: 10px;
  backdrop-filter: blur(10px);
  
  .dialogue-content {
    padding: 20px;
    
    .speaker {
      font-weight: bold;
      color: #64b5f6;
      margin-bottom: 10px;
    }
    
    .text {
      line-height: 1.6;
      margin-bottom: 15px;
    }
    
    .dialogue-actions {
      display: flex;
      gap: 10px;
      justify-content: flex-end;
    }
  }
}

.map-container, .settings-container {
  padding: 20px;
  
  .map-placeholder {
    text-align: center;
    padding: 40px;
    background: #f5f5f5;
    border-radius: 8px;
    
    p {
      margin: 10px 0;
      font-size: 1.1rem;
    }
  }
  
  .setting-item {
    margin-bottom: 20px;
    
    label {
      display: block;
      margin-bottom: 8px;
      font-weight: 500;
    }
  }
}

// 响应式设计
@media (max-width: 768px) {
  .left-panel, .right-panel {
    width: 280px;
  }
  
  .top-bar {
    flex-direction: column;
    gap: 10px;
    
    .status-info {
      order: -1;
    }
  }
  
  .bottom-bar {
    flex-direction: column;
    gap: 15px;
    
    .movement-hint {
      justify-content: center;
    }
  }
}
</style>