<template>
  <div class="virtual-city-3d">
    <!-- 3D场景容器 -->
    <!-- 3D场景容器 -->
    <div ref="threeContainer" class="three-container"></div>
    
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
            <kbd>鼠标</kbd>
            <span>视角</span>
          </div>
          <div class="hint-item">
            <kbd>滚轮</kbd>
            <span>缩放</span>
          </div>
          <div class="hint-item">
            <kbd>E</kbd>
            <span>交互</span>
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
import * as THREE from 'three'
import { OrbitControls } from 'three/examples/jsm/controls/OrbitControls.js'

// 响应式数据
// 响应式数据
const threeContainer = ref<HTMLElement>()
const currentTime = ref(new Date().toLocaleTimeString())
const currentLocation = ref('法律广场')

// Three.js 相关变量
let scene: THREE.Scene
let camera: THREE.PerspectiveCamera
let renderer: THREE.WebGLRenderer
let controls: OrbitControls
let animationId: number
let buildings: THREE.Group[] = []
let player: THREE.Object3D
let clock: THREE.Clock

// 性能优化变量
const raycaster = new THREE.Raycaster()
const mouse = new THREE.Vector2()
let frameCount = 0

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
  if (!threeContainer.value) return

  // 初始化时钟
  clock = new THREE.Clock()

  // 创建场景
  scene = new THREE.Scene()
  scene.background = new THREE.Color(0x87CEEB) // 天空蓝色
  scene.fog = new THREE.Fog(0x87CEEB, 50, 200) // 添加雾效提升性能

  // 创建相机
  camera = new THREE.PerspectiveCamera(
    60, // 减小FOV提升性能
    threeContainer.value.clientWidth / threeContainer.value.clientHeight,
    0.1,
    500 // 减小渲染距离
  )
  camera.position.set(0, 15, 25)

  // 创建渲染器
  renderer = new THREE.WebGLRenderer({ 
    antialias: false, // 关闭抗锯齿提升性能
    powerPreference: "high-performance"
  })
  renderer.setSize(threeContainer.value.clientWidth, threeContainer.value.clientHeight)
  renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2)) // 限制像素比
  renderer.shadowMap.enabled = true
  renderer.shadowMap.type = THREE.BasicShadowMap // 使用基础阴影提升性能
  
  // 清空容器并添加渲染器
  threeContainer.value.innerHTML = ''
  threeContainer.value.appendChild(renderer.domElement)

  // 创建轨道控制器
  controls = new OrbitControls(camera, renderer.domElement)
  controls.enableDamping = true
  controls.dampingFactor = 0.05
  controls.screenSpacePanning = false
  controls.minDistance = 5
  controls.maxDistance = 100
  controls.maxPolarAngle = Math.PI / 2.2 // 限制垂直角度

  // 添加光源（简化光照）
  const ambientLight = new THREE.AmbientLight(0x404040, 0.8)
  scene.add(ambientLight)

  const directionalLight = new THREE.DirectionalLight(0xffffff, 0.6)
  directionalLight.position.set(30, 30, 30)
  directionalLight.castShadow = true
  directionalLight.shadow.mapSize.width = 1024 // 降低阴影分辨率
  directionalLight.shadow.mapSize.height = 1024
  directionalLight.shadow.camera.near = 0.1
  directionalLight.shadow.camera.far = 100
  directionalLight.shadow.camera.left = -50
  directionalLight.shadow.camera.right = 50
  directionalLight.shadow.camera.top = 50
  directionalLight.shadow.camera.bottom = -50
  scene.add(directionalLight)

  // 创建地面
  const groundGeometry = new THREE.PlaneGeometry(100, 100, 10, 10) // 减少分段数
  const groundMaterial = new THREE.MeshLambertMaterial({ color: 0x90EE90 })
  const ground = new THREE.Mesh(groundGeometry, groundMaterial)
  ground.rotation.x = -Math.PI / 2
  ground.receiveShadow = true
  scene.add(ground)

  // 创建道路
  createRoads()

  // 创建建筑物
  createBuildings()

  // 创建玩家角色
  createPlayer()

  // 开始渲染循环
  animateWithMovement()

  // 处理窗口大小变化
  window.addEventListener('resize', onWindowResize)
}

const createRoads = () => {
  const roadMaterial = new THREE.MeshLambertMaterial({ color: 0x333333 })
  
  // 主干道 - 东西向
  const mainRoadGeometry = new THREE.PlaneGeometry(80, 4)
  const mainRoad = new THREE.Mesh(mainRoadGeometry, roadMaterial)
  mainRoad.rotation.x = -Math.PI / 2
  mainRoad.position.y = 0.01
  scene.add(mainRoad)

  // 主干道 - 南北向
  const crossRoadGeometry = new THREE.PlaneGeometry(4, 80)
  const crossRoad = new THREE.Mesh(crossRoadGeometry, roadMaterial)
  crossRoad.rotation.x = -Math.PI / 2
  crossRoad.position.y = 0.01
  scene.add(crossRoad)

  // 添加道路标线
  const lineMaterial = new THREE.MeshLambertMaterial({ color: 0xFFFFFF })
  
  // 东西向标线
  for (let i = -35; i <= 35; i += 10) {
    const lineGeometry = new THREE.PlaneGeometry(4, 0.2)
    const line = new THREE.Mesh(lineGeometry, lineMaterial)
    line.rotation.x = -Math.PI / 2
    line.position.set(i, 0.02, 0)
    scene.add(line)
  }

  // 南北向标线
  for (let i = -35; i <= 35; i += 10) {
    const lineGeometry = new THREE.PlaneGeometry(0.2, 4)
    const line = new THREE.Mesh(lineGeometry, lineMaterial)
    line.rotation.x = -Math.PI / 2
    line.position.set(0, 0.02, i)
    scene.add(line)
  }
}

const createBuildings = () => {
  const buildingPositions = [
    // 法院大楼 - 中心位置
    { x: 10, z: 10, width: 8, height: 12, depth: 6, color: 0x8B4513, name: '法院大楼' },
    // 律师事务所
    { x: -15, z: 10, width: 6, height: 8, depth: 4, color: 0x4169E1, name: '律师事务所' },
    // 公证处
    { x: 10, z: -15, width: 5, height: 6, depth: 4, color: 0x32CD32, name: '公证处' },
    // 法律图书馆
    { x: -15, z: -15, width: 10, height: 10, depth: 8, color: 0x800080, name: '法律图书馆' },
    // 居民楼群（减少数量）
    { x: 25, z: 15, width: 4, height: 15, depth: 4, color: 0xDC143C, name: '居民楼A' },
    { x: 30, z: 15, width: 4, height: 12, depth: 4, color: 0xDC143C, name: '居民楼B' },
    // 商业区
    { x: -25, z: 20, width: 6, height: 8, depth: 6, color: 0xFF6347, name: '商场' },
  ]

  buildingPositions.forEach((pos, index) => {
    const building = createBuilding(pos.width, pos.height, pos.depth, pos.color, pos.name)
    building.position.set(pos.x, pos.height / 2, pos.z)
    scene.add(building)
    buildings.push(building)
  })
}

const createBuilding = (width: number, height: number, depth: number, color: number, name: string) => {
  const group = new THREE.Group()
  
  // 主建筑体
  const geometry = new THREE.BoxGeometry(width, height, depth)
  const material = new THREE.MeshLambertMaterial({ color })
  const building = new THREE.Mesh(geometry, material)
  building.castShadow = true
  building.receiveShadow = true
  group.add(building)

  // 简化屋顶（减少几何复杂度）
  const roofGeometry = new THREE.BoxGeometry(width + 1, 1, depth + 1)
  const roofMaterial = new THREE.MeshLambertMaterial({ color: 0x8B4513 })
  const roof = new THREE.Mesh(roofGeometry, roofMaterial)
  roof.position.y = height / 2 + 0.5
  roof.castShadow = true
  group.add(roof)

  // 简化窗户（减少数量）
  const windowGeometry = new THREE.PlaneGeometry(1, 1.5)
  const windowMaterial = new THREE.MeshLambertMaterial({ color: 0x87CEEB })
  
  // 只添加前面的几个窗户
  const windowCount = Math.min(3, Math.floor(width / 2))
  for (let i = 0; i < windowCount; i++) {
    const window = new THREE.Mesh(windowGeometry, windowMaterial)
    window.position.set(
      (i - windowCount / 2 + 0.5) * 2,
      height / 4,
      depth / 2 + 0.01
    )
    group.add(window)
  }

  // 存储建筑信息
  group.userData = { name, type: 'building' }
  
  return group
}

const createPlayer = () => {
  // 创建简单的玩家角色（一个胶囊体）
  const playerGroup = new THREE.Group()
  
  // 身体
  const bodyGeometry = new THREE.CapsuleGeometry(0.5, 1.5, 4, 8)
  const bodyMaterial = new THREE.MeshLambertMaterial({ color: 0x0066CC })
  const body = new THREE.Mesh(bodyGeometry, bodyMaterial)
  body.castShadow = true
  playerGroup.add(body)

  // 头部
  const headGeometry = new THREE.SphereGeometry(0.3, 8, 6)
  const headMaterial = new THREE.MeshLambertMaterial({ color: 0xFFDBB3 })
  const head = new THREE.Mesh(headGeometry, headMaterial)
  head.position.y = 1.2
  head.castShadow = true
  playerGroup.add(head)

  playerGroup.position.set(0, 1, 0)
  scene.add(playerGroup)
  
  player = playerGroup
  
  // 设置相机跟随玩家
  updateCameraPosition()
}

const updateCameraPosition = () => {
  if (player && controls) {
    // 设置轨道控制器的目标为玩家位置
    controls.target.copy(player.position)
    controls.update()
  }
}

const animate = () => {
  animationId = requestAnimationFrame(animate)
  
  // 限制帧率到30fps提升性能
  frameCount++
  if (frameCount % 2 !== 0) {
    return
  }
  
  const delta = clock.getDelta()
  
  // 更新控制器
  if (controls) {
    controls.update()
  }
  
  // 更新相机位置
  updateCameraPosition()
  
  // 渲染场景
  renderer.render(scene, camera)
}

const onWindowResize = () => {
  if (!threeContainer.value) return
  
  camera.aspect = threeContainer.value.clientWidth / threeContainer.value.clientHeight
  camera.updateProjectionMatrix()
  renderer.setSize(threeContainer.value.clientWidth, threeContainer.value.clientHeight)
}

// 键盘控制
const keys = {
  w: false,
  a: false,
  s: false,
  d: false
}

const handleKeyDown = (event: KeyboardEvent) => {
  const key = event.key.toLowerCase()
  if (key in keys) {
    keys[key as keyof typeof keys] = true
  }
  
  if (key === 'e') {
    checkInteraction()
  }
}

const handleKeyUp = (event: KeyboardEvent) => {
  const key = event.key.toLowerCase()
  if (key in keys) {
    keys[key as keyof typeof keys] = false
  }
}

const updatePlayerMovement = () => {
  if (!player || !camera) return
  
  const moveSpeed = 0.3
  let moved = false
  
  // 获取相机的方向向量
  const direction = new THREE.Vector3()
  camera.getWorldDirection(direction)
  direction.y = 0 // 忽略Y轴，保持水平移动
  direction.normalize()
  
  // 计算右方向向量
  const right = new THREE.Vector3()
  right.crossVectors(direction, new THREE.Vector3(0, 1, 0))
  right.normalize()
  
  // 根据相机方向计算移动
  const movement = new THREE.Vector3()
  
  if (keys.w) {
    // 向前移动（相机朝向）
    movement.add(direction.clone().multiplyScalar(moveSpeed))
    moved = true
  }
  if (keys.s) {
    // 向后移动（相机反向）
    movement.add(direction.clone().multiplyScalar(-moveSpeed))
    moved = true
  }
  if (keys.a) {
    // 向左移动（相机左侧）
    movement.add(right.clone().multiplyScalar(-moveSpeed))
    moved = true
  }
  if (keys.d) {
    // 向右移动（相机右侧）
    movement.add(right.clone().multiplyScalar(moveSpeed))
    moved = true
  }
  
  if (moved) {
    // 应用移动
    player.position.add(movement)
    
    // 限制移动范围
    player.position.x = Math.max(-40, Math.min(40, player.position.x))
    player.position.z = Math.max(-40, Math.min(40, player.position.z))
    
    // 更新玩家位置信息
    updatePlayerLocation()
  }
}

// 在animate函数中调用移动更新
const animateWithMovement = () => {
  animationId = requestAnimationFrame(animateWithMovement)
  
  // 限制帧率到30fps提升性能
  frameCount++
  if (frameCount % 2 !== 0) {
    return
  }
  
  const delta = clock.getDelta()
  
  // 更新玩家移动
  updatePlayerMovement()
  
  // 更新控制器
  if (controls) {
    controls.update()
  }
  
  // 更新相机位置
  updateCameraPosition()
  
  // 渲染场景
  renderer.render(scene, camera)
}

const updatePlayerLocation = () => {
  if (!player) return
  
  const pos = player.position
  
  // 根据玩家位置确定当前区域
  if (Math.abs(pos.x) < 5 && Math.abs(pos.z) < 5) {
    currentLocation.value = '法律广场中心'
  } else if (pos.x > 5 && pos.z > 5) {
    currentLocation.value = '法院大楼附近'
  } else if (pos.x < -10 && pos.z > 5) {
    currentLocation.value = '律师事务所附近'
  } else if (pos.x > 5 && pos.z < -10) {
    currentLocation.value = '公证处附近'
  } else if (pos.x < -10 && pos.z < -10) {
    currentLocation.value = '法律图书馆附近'
  } else if (pos.x > 20) {
    currentLocation.value = '居民区'
  } else if (pos.x < -20) {
    currentLocation.value = '商业区'
  } else {
    currentLocation.value = '法律广场'
  }
}

const checkInteraction = () => {
  if (!player) return
  
  const playerPos = player.position
  let nearestBuilding: THREE.Group | null = null
  let minDistance = Infinity
  
  // 检查附近的建筑物
  buildings.forEach((building: THREE.Group) => {
    const distance = playerPos.distanceTo(building.position)
    if (distance < 8 && distance < minDistance) {
      minDistance = distance
      nearestBuilding = building
    }
  })
  
  if (nearestBuilding && (nearestBuilding as THREE.Group).userData) {
    const buildingName = ((nearestBuilding as THREE.Group).userData as { name: string }).name
    interactionTarget.value = buildingName
    
    // 根据建筑物类型设置不同的对话
    switch (buildingName) {
      case '法院大楼':
        currentDialogue.value = {
          speaker: '法官',
          text: '欢迎来到法院大楼！这里是司法公正的象征，您可以了解到民事诉讼的相关知识。'
        }
        break
      case '律师事务所':
        currentDialogue.value = {
          speaker: '律师',
          text: '您好！我是执业律师，可以为您提供法律咨询服务。民法典是我们工作的重要依据。'
        }
        break
      case '法律图书馆':
        currentDialogue.value = {
          speaker: '图书管理员',
          text: '这里收藏了丰富的法律文献，包括民法典的详细解读和案例分析。'
        }
        break
      default:
        currentDialogue.value = {
          speaker: '居民',
          text: `欢迎来到${buildingName}！在这里您可以了解相关的法律知识。`
        }
    }
    
    showDialogue.value = true
    showInteractionHint.value = false
  } else {
    // 没有附近的建筑物时显示交互提示
    if (!showInteractionHint.value) {
      showInteractionHint.value = true
      interactionTarget.value = '周围环境'
    }
  }
}

// 生命周期
onMounted(() => {
  initThreeJS()
  
  // 添加键盘事件监听
  window.addEventListener('keydown', handleKeyDown)
  window.addEventListener('keyup', handleKeyUp)
  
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
  window.removeEventListener('keyup', handleKeyUp)
  window.removeEventListener('resize', onWindowResize)
  
  // 清理Three.js资源
  if (animationId) {
    cancelAnimationFrame(animationId)
  }
  
  if (controls) {
    controls.dispose()
  }
  
  if (renderer) {
    renderer.dispose()
  }
  
  if (scene) {
    // 清理场景中的所有对象
    while (scene.children.length > 0) {
      const child = scene.children[0]
      scene.remove(child)
      
      // 清理几何体和材质
      if (child instanceof THREE.Mesh) {
        if (child.geometry) child.geometry.dispose()
        if (child.material) {
          if (Array.isArray(child.material)) {
            child.material.forEach(material => material.dispose())
          } else {
            child.material.dispose()
          }
        }
      }
    }
  }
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
/* 响应式设计 */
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