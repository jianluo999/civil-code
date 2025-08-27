  <template>
  <div class="virtual-city-3d">
    <div ref="threeContainer" class="three-container"></div>
    
    <div class="ui-overlay">
      <div class="top-bar">
        <div class="location-info">
          <span>🌌 {{ currentLocation }}</span>
        </div>
        <div class="status-info">
          <div class="time">{{ currentTime }}</div>
          <div class="weather">宇宙深空</div>
        </div>
      </div>

      <div class="bottom-bar">
        <div class="movement-hint">
          <div class="hint-item">
            <kbd>鼠标拖拽</kbd><span>旋转视角</span>
          </div>
          <div class="hint-item">
            <kbd>滚轮</kbd><span>缩放</span>
          </div>
        </div>
      </div>

      <div class="info-panel">
        <h3>宇宙中的民法典城市</h3>
        <p>🏛️ 下方：现代化的法律建筑群</p>
        <p>🌞 中层：完整的太阳系</p>
        <p>🌌 上方：璀璨的银河系</p>
        <p>探索法律智慧与宇宙奥秘的完美融合</p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import * as THREE from 'three'
import { OrbitControls } from 'three/examples/jsm/controls/OrbitControls.js'

const threeContainer = ref<HTMLElement>()
const currentTime = ref(new Date().toLocaleTimeString())
const currentLocation = ref('宇宙中的法律城市')

let scene: THREE.Scene
let camera: THREE.PerspectiveCamera
let renderer: THREE.WebGLRenderer
let controls: OrbitControls
let animationId: number
let clock: THREE.Clock

// 宇宙元素
let solarSystem: THREE.Group
let galaxy: THREE.Group
let stars: THREE.Points
let forbiddenCity: THREE.Group

// 第一人称控制
let moveForward = false
let moveBackward = false
let moveLeft = false
let moveRight = false
let velocity = new THREE.Vector3()
let direction = new THREE.Vector3()
let raycaster = new THREE.Raycaster()
let nearestBuilding: THREE.Object3D | null = null

let timeInterval: NodeJS.Timeout | null = null

// 创建星空背景
const createStarField = () => {
  const starGeometry = new THREE.BufferGeometry()
  const starCount = 15000
  const positions = new Float32Array(starCount * 3)
  
  for (let i = 0; i < starCount * 3; i++) {
    positions[i] = (Math.random() - 0.5) * 3000
  }
  
  starGeometry.setAttribute('position', new THREE.BufferAttribute(positions, 3))
  
  const starMaterial = new THREE.PointsMaterial({
    color: 0xFFFFFF,
    size: 2,
    sizeAttenuation: false
  })
  
  stars = new THREE.Points(starGeometry, starMaterial)
  scene.add(stars)
}

// 创建银河系
const createGalaxy = () => {
  galaxy = new THREE.Group()
  
  const galaxyGeometry = new THREE.BufferGeometry()
  const galaxyCount = 25000
  const positions = new Float32Array(galaxyCount * 3)
  const colors = new Float32Array(galaxyCount * 3)
  
  for (let i = 0; i < galaxyCount; i++) {
    const i3 = i * 3
    const radius = Math.random() * 800 + 200
    const spinAngle = radius * 0.008
    const branchAngle = (i % 6) * (Math.PI * 2) / 6
    
    const randomX = Math.pow(Math.random(), 3) * (Math.random() < 0.5 ? 1 : -1) * 15
    const randomY = Math.pow(Math.random(), 3) * (Math.random() < 0.5 ? 1 : -1) * 15
    const randomZ = Math.pow(Math.random(), 3) * (Math.random() < 0.5 ? 1 : -1) * 15
    
    positions[i3] = Math.cos(branchAngle + spinAngle) * radius + randomX
    positions[i3 + 1] = randomY * 0.3
    positions[i3 + 2] = Math.sin(branchAngle + spinAngle) * radius + randomZ
    
    const mixedColor = new THREE.Color()
    mixedColor.setHSL(0.5 + Math.random() * 0.5, 0.9, 0.7)
    
    colors[i3] = mixedColor.r
    colors[i3 + 1] = mixedColor.g
    colors[i3 + 2] = mixedColor.b
  }
  
  galaxyGeometry.setAttribute('position', new THREE.BufferAttribute(positions, 3))
  galaxyGeometry.setAttribute('color', new THREE.BufferAttribute(colors, 3))
  
  const galaxyMaterial = new THREE.PointsMaterial({
    size: 4,
    sizeAttenuation: false,
    depthWrite: false,
    blending: THREE.AdditiveBlending,
    vertexColors: true
  })
  
  const galaxyPoints = new THREE.Points(galaxyGeometry, galaxyMaterial)
  galaxy.add(galaxyPoints)
  galaxy.position.y = 400
  scene.add(galaxy)
}

// 创建太阳系
const createSolarSystem = () => {
  solarSystem = new THREE.Group()
  
  // 太阳
  const sunGeometry = new THREE.SphereGeometry(12, 32, 32)
  const sunMaterial = new THREE.MeshBasicMaterial({ 
    color: 0xFFFF00,
    emissive: 0xFFAA00
  })
  const sun = new THREE.Mesh(sunGeometry, sunMaterial)
  solarSystem.add(sun)
  
  // 行星数据
  const planets = [
    { name: '水星', size: 1.5, distance: 25, color: 0x8C7853 },
    { name: '金星', size: 2, distance: 35, color: 0xFFC649 },
    { name: '地球', size: 2.5, distance: 45, color: 0x6B93D6 },
    { name: '火星', size: 2, distance: 55, color: 0xCD5C5C },
    { name: '木星', size: 6, distance: 75, color: 0xD8CA9D },
    { name: '土星', size: 5, distance: 95, color: 0xFAD5A5 },
    { name: '天王星', size: 3.5, distance: 115, color: 0x4FD0E7 },
    { name: '海王星', size: 3, distance: 135, color: 0x4B70DD }
  ]
  
  planets.forEach((planetData, index) => {
    const planetGeometry = new THREE.SphereGeometry(planetData.size, 16, 16)
    const planetMaterial = new THREE.MeshLambertMaterial({ color: planetData.color })
    const planet = new THREE.Mesh(planetGeometry, planetMaterial)
    
    const angle = (index / planets.length) * Math.PI * 2
    planet.position.x = Math.cos(angle) * planetData.distance
    planet.position.z = Math.sin(angle) * planetData.distance
    
    solarSystem.add(planet)
    
    // 轨道线
    const orbitGeometry = new THREE.RingGeometry(planetData.distance - 0.2, planetData.distance + 0.2, 64)
    const orbitMaterial = new THREE.MeshBasicMaterial({ 
      color: 0x666666, 
      side: THREE.DoubleSide,
      transparent: true,
      opacity: 0.4
    })
    const orbit = new THREE.Mesh(orbitGeometry, orbitMaterial)
    orbit.rotation.x = -Math.PI / 2
    solarSystem.add(orbit)
  })
  
  solarSystem.position.y = 150
  scene.add(solarSystem)
}

// 创建法律城市
const createLegalCity = () => {
  forbiddenCity = new THREE.Group()
  
  // 法律建筑群
  const legalBuildings = [
    { name: '法院大楼', x: 0, z: 0, width: 20, height: 25, depth: 15, color: 0x8B4513 },
    { name: '律师事务所', x: -30, z: 20, width: 15, height: 18, depth: 12, color: 0x4169E1 },
    { name: '公证处', x: 30, z: -20, width: 12, height: 15, depth: 10, color: 0x32CD32 },
    { name: '法律图书馆', x: -30, z: -30, width: 18, height: 20, depth: 16, color: 0x800080 },
    { name: '检察院', x: 30, z: 30, width: 16, height: 22, depth: 14, color: 0x006400 },
    { name: '司法局', x: 0, z: -40, width: 14, height: 16, depth: 12, color: 0xFF6347 },
    { name: '法学院', x: -50, z: 0, width: 22, height: 18, depth: 18, color: 0x4682B4 }
  ]
  
  legalBuildings.forEach(building => {
    const buildingMesh = createModernBuilding(building.width, building.height, building.depth, building.color)
    buildingMesh.position.set(building.x, building.height / 2, building.z)
    forbiddenCity.add(buildingMesh)
  })
  
  // 创建道路网络
  createRoadNetwork()
  
  scene.add(forbiddenCity)
}

// 创建现代建筑
const createModernBuilding = (width: number, height: number, depth: number, color: number) => {
  const group = new THREE.Group()
  
  // 主体建筑
  const mainGeometry = new THREE.BoxGeometry(width, height, depth)
  const mainMaterial = new THREE.MeshLambertMaterial({ color })
  const main = new THREE.Mesh(mainGeometry, mainMaterial)
  main.castShadow = true
  main.receiveShadow = true
  group.add(main)

  // 现代化平顶
  const roofGeometry = new THREE.BoxGeometry(width + 1, 1, depth + 1)
  const roofMaterial = new THREE.MeshLambertMaterial({ color: 0x666666 })
  const roof = new THREE.Mesh(roofGeometry, roofMaterial)
  roof.position.y = height / 2 + 0.5
  roof.castShadow = true
  group.add(roof)

  // 玻璃窗户
  const windowGeometry = new THREE.PlaneGeometry(1.5, 2)
  const windowMaterial = new THREE.MeshLambertMaterial({ 
    color: 0x87CEEB,
    transparent: true,
    opacity: 0.7
  })
  
  // 前面窗户
  const windowCount = Math.floor(width / 3)
  for (let i = 0; i < windowCount; i++) {
    for (let j = 1; j < Math.floor(height / 4); j++) {
      const window = new THREE.Mesh(windowGeometry, windowMaterial)
      window.position.set(
        (i - windowCount / 2 + 0.5) * 3,
        j * 4 - height / 2 + 2,
        depth / 2 + 0.01
      )
      group.add(window)
    }
  }

  // 入口门
  const doorGeometry = new THREE.PlaneGeometry(2, 3)
  const doorMaterial = new THREE.MeshLambertMaterial({ color: 0x8B4513 })
  const door = new THREE.Mesh(doorGeometry, doorMaterial)
  door.position.set(0, -height / 2 + 1.5, depth / 2 + 0.02)
  group.add(door)

  return group
}

// 创建道路网络
const createRoadNetwork = () => {
  const roadMaterial = new THREE.MeshLambertMaterial({ color: 0x333333 })
  
  // 主干道 - 东西向
  const mainRoadGeometry = new THREE.PlaneGeometry(120, 6)
  const mainRoad = new THREE.Mesh(mainRoadGeometry, roadMaterial)
  mainRoad.rotation.x = -Math.PI / 2
  mainRoad.position.y = 0.01
  forbiddenCity.add(mainRoad)

  // 主干道 - 南北向
  const crossRoadGeometry = new THREE.PlaneGeometry(6, 120)
  const crossRoad = new THREE.Mesh(crossRoadGeometry, roadMaterial)
  crossRoad.rotation.x = -Math.PI / 2
  crossRoad.position.y = 0.01
  forbiddenCity.add(crossRoad)

  // 道路标线
  const lineMaterial = new THREE.MeshLambertMaterial({ color: 0xFFFFFF })
  
  // 东西向标线
  for (let i = -50; i <= 50; i += 15) {
    const lineGeometry = new THREE.PlaneGeometry(6, 0.3)
    const line = new THREE.Mesh(lineGeometry, lineMaterial)
    line.rotation.x = -Math.PI / 2
    line.position.set(i, 0.02, 0)
    forbiddenCity.add(line)
  }

  // 南北向标线
  for (let i = -50; i <= 50; i += 15) {
    const lineGeometry = new THREE.PlaneGeometry(0.3, 6)
    const line = new THREE.Mesh(lineGeometry, lineMaterial)
    line.rotation.x = -Math.PI / 2
    line.position.set(0, 0.02, i)
    forbiddenCity.add(line)
  }

  // 路灯
  const lampPosts = [
    { x: 15, z: 15 }, { x: -15, z: 15 }, { x: 15, z: -15 }, { x: -15, z: -15 },
    { x: 45, z: 0 }, { x: -45, z: 0 }, { x: 0, z: 45 }, { x: 0, z: -45 }
  ]
  
  lampPosts.forEach(pos => {
    const poleGeometry = new THREE.CylinderGeometry(0.2, 0.2, 8)
    const poleMaterial = new THREE.MeshLambertMaterial({ color: 0x444444 })
    const pole = new THREE.Mesh(poleGeometry, poleMaterial)
    pole.position.set(pos.x, 4, pos.z)
    forbiddenCity.add(pole)
    
    const lightGeometry = new THREE.SphereGeometry(0.5)
    const lightMaterial = new THREE.MeshBasicMaterial({ 
      color: 0xFFFFAA,
      emissive: 0xFFFFAA,
      emissiveIntensity: 0.3
    })
    const light = new THREE.Mesh(lightGeometry, lightMaterial)
    light.position.set(pos.x, 7.5, pos.z)
    forbiddenCity.add(light)
  })
}

const initThreeJS = () => {
  if (!threeContainer.value) return

  clock = new THREE.Clock()
  scene = new THREE.Scene()
  scene.background = new THREE.Color(0x000011)
  scene.fog = new THREE.Fog(0x000011, 200, 1000)

  camera = new THREE.PerspectiveCamera(
    60,
    threeContainer.value.clientWidth / threeContainer.value.clientHeight,
    0.1,
    2000
  )
  camera.position.set(0, 100, 200)

  renderer = new THREE.WebGLRenderer({ 
    antialias: true,
    powerPreference: "high-performance"
  })
  renderer.setSize(threeContainer.value.clientWidth, threeContainer.value.clientHeight)
  renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2))
  renderer.shadowMap.enabled = true
  renderer.shadowMap.type = THREE.PCFSoftShadowMap
  
  threeContainer.value.appendChild(renderer.domElement)

  controls = new OrbitControls(camera, renderer.domElement)
  controls.enableDamping = true
  controls.dampingFactor = 0.05
  controls.minDistance = 20
  controls.maxDistance = 800
  controls.maxPolarAngle = Math.PI / 2.1

  // 环境光
  const ambientLight = new THREE.AmbientLight(0x404040, 0.6)
  scene.add(ambientLight)

  // 主光源
  const directionalLight = new THREE.DirectionalLight(0xffffff, 1)
  directionalLight.position.set(100, 100, 100)
  directionalLight.castShadow = true
  directionalLight.shadow.mapSize.width = 2048
  directionalLight.shadow.mapSize.height = 2048
  directionalLight.shadow.camera.near = 0.1
  directionalLight.shadow.camera.far = 500
  directionalLight.shadow.camera.left = -100
  directionalLight.shadow.camera.right = 100
  directionalLight.shadow.camera.top = 100
  directionalLight.shadow.camera.bottom = -100
  scene.add(directionalLight)

  // 地面
  const groundGeometry = new THREE.PlaneGeometry(300, 300)
  const groundMaterial = new THREE.MeshLambertMaterial({ 
    color: 0x2F4F4F,
    transparent: true,
    opacity: 0.7
  })
  const ground = new THREE.Mesh(groundGeometry, groundMaterial)
  ground.rotation.x = -Math.PI / 2
  ground.receiveShadow = true
  scene.add(ground)

  // 创建宏伟场景
  createStarField()
  createGalaxy()
  createSolarSystem()
  createLegalCity()

  animate()
  window.addEventListener('resize', onWindowResize)
}

const animate = () => {
  animationId = requestAnimationFrame(animate)
  
  // 银河系缓慢旋转
  if (galaxy) {
    galaxy.rotation.y += 0.0008
  }
  
  // 太阳系旋转
  if (solarSystem) {
    solarSystem.rotation.y += 0.003
  }
  
  // 星空闪烁
  if (stars) {
    stars.rotation.y += 0.0001
  }
  
  if (controls) {
    controls.update()
  }
  
  renderer.render(scene, camera)
}

const onWindowResize = () => {
  if (!threeContainer.value) return
  
  camera.aspect = threeContainer.value.clientWidth / threeContainer.value.clientHeight
  camera.updateProjectionMatrix()
  renderer.setSize(threeContainer.value.clientWidth, threeContainer.value.clientHeight)
}

onMounted(() => {
  initThreeJS()
  
  timeInterval = setInterval(() => {
    currentTime.value = new Date().toLocaleTimeString()
  }, 1000)
})

onUnmounted(() => {
  if (timeInterval) {
    clearInterval(timeInterval)
  }
  
  window.removeEventListener('resize', onWindowResize)
  
  if (animationId) {
    cancelAnimationFrame(animationId)
  }
  
  if (controls) {
    controls.dispose()
  }
  
  if (renderer) {
    renderer.dispose()
  }
})
</script>

<style lang="scss" scoped>
.virtual-city-3d {
  position: relative;
  width: 100vw;
  height: 100vh;
  overflow: hidden;
  background: radial-gradient(ellipse at center, #001122 0%, #000011 100%);
}

.three-container {
  width: 100%;
  height: 100%;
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
  background: rgba(0, 0, 0, 0.8);
  padding: 15px 25px;
  border-radius: 15px;
  backdrop-filter: blur(15px);
  color: white;
  border: 1px solid rgba(255, 255, 255, 0.2);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
  
  .location-info {
    font-size: 1.2rem;
    font-weight: 600;
    color: #64b5f6;
  }
  
  .status-info {
    display: flex;
    gap: 25px;
    
    .time, .weather {
      font-size: 1rem;
      opacity: 0.9;
    }
  }
}

.bottom-bar {
  position: absolute;
  bottom: 20px;
  left: 20px;
  right: 20px;
  display: flex;
  justify-content: center;
  background: rgba(0, 0, 0, 0.8);
  padding: 15px 25px;
  border-radius: 15px;
  backdrop-filter: blur(15px);
  color: white;
  border: 1px solid rgba(255, 255, 255, 0.2);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
  
  .movement-hint {
    display: flex;
    gap: 30px;
    
    .hint-item {
      display: flex;
      align-items: center;
      gap: 10px;
      
      kbd {
        background: rgba(255, 255, 255, 0.2);
        padding: 6px 12px;
        border-radius: 6px;
        font-size: 0.9rem;
        border: 1px solid rgba(255, 255, 255, 0.3);
      }
      
      span {
        font-size: 1rem;
        opacity: 0.9;
      }
    }
  }
}

.info-panel {
  position: absolute;
  top: 120px;
  right: 20px;
  width: 300px;
  background: rgba(0, 0, 0, 0.85);
  padding: 20px;
  border-radius: 15px;
  backdrop-filter: blur(15px);
  color: white;
  border: 1px solid rgba(255, 255, 255, 0.2);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
  
  h3 {
    margin: 0 0 15px 0;
    font-size: 1.3rem;
    color: #64b5f6;
    text-align: center;
  }
  
  p {
    margin: 8px 0;
    font-size: 0.95rem;
    line-height: 1.4;
    opacity: 0.9;
    
    &:last-child {
      margin-top: 15px;
      font-style: italic;
      color: #81c784;
      text-align: center;
    }
  }
}

@media (max-width: 768px) {
  .top-bar {
    flex-direction: column;
    gap: 10px;
    padding: 12px 20px;
  }
  
  .info-panel {
    width: 250px;
    padding: 15px;
    
    h3 {
      font-size: 1.1rem;
    }
    
    p {
      font-size: 0.85rem;
    }
  }
  
  .bottom-bar {
    .movement-hint {
      gap: 20px;
      
      .hint-item {
        gap: 8px;
        
        kbd {
          padding: 4px 8px;
          font-size: 0.8rem;
        }
        
        span {
          font-size: 0.9rem;
        }
      }
    }
  }
}
</style>