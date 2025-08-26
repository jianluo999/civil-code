<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { 
  Location, 
  Clock, 
  Sunny, 
  ArrowRight, 
  ArrowLeft, 
  Map, 
  Briefcase, 
  Setting, 
  Mouse 
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

// DOM引用
const threeContainer = ref<HTMLElement>()

// UI状态
const showLeftPanel = ref(true)
const showRightPanel = ref(true)
const showInteractionHint = ref(false)
const showDialogue = ref(false)
const showMapDialog = ref(false)
const showSettingsDialog = ref(false)

// 游戏状态
const currentLocation = ref('法律广场')
const currentTime = ref('09:30')
const interactionTarget = ref('')
const playerPosition = ref({ x: 400, y: 300 })

// 任务数据
const currentTasks = ref([
  {
    id: 1,
    icon: '⚖️',
    title: '参观法院',
    description: '前往市中心法院，了解诉讼流程',
    progress: 60
  },
  {
    id: 2,
    icon: '📋',
    title: '签署合同',
    description: '在律师事务所签署租房合同',
    progress: 30
  },
  {
    id: 3,
    icon: '🏛️',
    title: '公证文件',
    description: '到公证处办理学历公证',
    progress: 0
  }
])

// 法律知识
const currentKnowledge = ref({
  title: '合同的成立要件',
  content: '合同的成立需要当事人意思表示一致，包括要约和承诺两个阶段。',
  article: '《民法典》第四百六十九条'
})

// 对话数据
const currentDialogue = ref({
  name: '法官张三',
  text: '欢迎来到法院！您是来了解诉讼流程的吗？',
  options: [
    { id: 1, text: '是的，我想了解民事诉讼', type: 'primary' },
    { id: 2, text: '我想了解刑事诉讼', type: 'success' },
    { id: 3, text: '我只是随便看看', type: 'default' }
  ]
})

// 设置数据
const settings = ref({
  quality: 'high',
  fov: 75,
  mouseSensitivity: 1.0,
  soundVolume: 50,
  backgroundMusic: true,
  showFPS: false
})

// 3D场景相关变量
let scene: any
let camera: any
let renderer: any
let controls: any
let animationId: number

// 移动相关变量
const moveForward = ref(false)
const moveBackward = ref(false)
const moveLeft = ref(false)
const moveRight = ref(false)

// 初始化3D场景（简化版本，避免Three.js依赖问题）
const initThreeJS = async () => {
  if (!threeContainer.value) return

  // 创建一个简单的Canvas 2D场景作为演示
  const canvas = document.createElement('canvas')
  canvas.width = threeContainer.value.clientWidth
  canvas.height = threeContainer.value.clientHeight
  canvas.style.width = '100%'
  canvas.style.height = '100%'
  threeContainer.value.appendChild(canvas)

  const ctx = canvas.getContext('2d')!
  
  // 绘制简单的3D效果场景
  const drawScene = () => {
    ctx.clearRect(0, 0, canvas.width, canvas.height)
    
    // 绘制天空
    const gradient = ctx.createLinearGradient(0, 0, 0, canvas.height)
    gradient.addColorStop(0, '#87CEEB')
    gradient.addColorStop(1, '#98FB98')
    ctx.fillStyle = gradient
    ctx.fillRect(0, 0, canvas.width, canvas.height)
    
    // 绘制地面
    ctx.fillStyle = '#90EE90'
    ctx.fillRect(0, canvas.height * 0.7, canvas.width, canvas.height * 0.3)
    
    // 绘制建筑物（简单的矩形表示）
    const buildings = [
      { x: 100, y: 200, width: 80, height: 200, color: '#8b5cf6', name: '法院' },
      { x: 250, y: 250, width: 60, height: 150, color: '#3b82f6', name: '律师所' },
      { x: 400, y: 220, width: 70, height: 180, color: '#10b981', name: '公证处' },
      { x: 550, y: 180, width: 90, height: 220, color: '#f59e0b', name: '银行' }
    ]
    
    buildings.forEach(building => {
      // 建筑主体
      ctx.fillStyle = building.color
      ctx.fillRect(building.x, canvas.height * 0.7 - building.height, building.width, building.height)
      
      // 建筑顶部（3D效果）
      ctx.fillStyle = lightenColor(building.color, 20)
      ctx.beginPath()
      ctx.moveTo(building.x, canvas.height * 0.7 - building.height)
      ctx.lineTo(building.x + 20, canvas.height * 0.7 - building.height - 20)
      ctx.lineTo(building.x + building.width + 20, canvas.height * 0.7 - building.height - 20)
      ctx.lineTo(building.x + building.width, canvas.height * 0.7 - building.height)
      ctx.closePath()
      ctx.fill()
      
      // 建筑侧面
      ctx.fillStyle = darkenColor(building.color, 20)
      ctx.beginPath()
      ctx.moveTo(building.x + building.width, canvas.height * 0.7 - building.height)
      ctx.lineTo(building.x + building.width + 20, canvas.height * 0.7 - building.height - 20)
      ctx.lineTo(building.x + building.width + 20, canvas.height * 0.7 - 20)
      ctx.lineTo(building.x + building.width, canvas.height * 0.7)
      ctx.closePath()
      ctx.fill()
      
      // 标签
      ctx.fillStyle = '#000'
      ctx.font = '16px Arial'
      ctx.textAlign = 'center'
      ctx.fillText(building.name, building.x + building.width / 2, canvas.height * 0.7 + 20)
    })
    
    // 绘制道路
    ctx.fillStyle = '#333'
    ctx.fillRect(0, canvas.height * 0.65, canvas.width, 40)
    
    // 绘制道路标线
    ctx.strokeStyle = '#fff'
    ctx.lineWidth = 2
    ctx.setLineDash([20, 10])
    ctx.beginPath()
    ctx.moveTo(0, canvas.height * 0.67)
    ctx.lineTo(canvas.width, canvas.height * 0.67)
    ctx.stroke()
    ctx.setLineDash([])
  }
  
  drawScene()
  
  // 添加点击事件
  canvas.addEventListener('click', (event) => {
    const rect = canvas.getBoundingClientRect()
    const x = event.clientX - rect.left
    const y = event.clientY - rect.top
    
    // 检测点击的建筑物
    if (y > canvas.height * 0.4 && y < canvas.height * 0.7) {
      if (x > 100 && x < 180) {
        handleBuildingClick('法院')
      } else if (x > 250 && x < 310) {
        handleBuildingClick('律师所')
      } else if (x > 400 && x < 470) {
        handleBuildingClick('公证处')
      } else if (x > 550 && x < 640) {
        handleBuildingClick('银行')
      }
    }
  })
}

// 颜色处理函数
const lightenColor = (color: string, percent: number) => {
  const num = parseInt(color.replace('#', ''), 16)
  const amt = Math.round(2.55 * percent)
  const R = (num >> 16) + amt
  const G = (num >> 8 & 0x00FF) + amt
  const B = (num & 0x0000FF) + amt
  return '#' + (0x1000000 + (R < 255 ? R < 1 ? 0 : R : 255) * 0x10000 +
    (G < 255 ? G < 1 ? 0 : G : 255) * 0x100 +
    (B < 255 ? B < 1 ? 0 : B : 255)).toString(16).slice(1)
}

const darkenColor = (color: string, percent: number) => {
  const num = parseInt(color.replace('#', ''), 16)
  const amt = Math.round(2.55 * percent)
  const R = (num >> 16) - amt
  const G = (num >> 8 & 0x00FF) - amt
  const B = (num & 0x0000FF) - amt
  return '#' + (0x1000000 + (R > 255 ? 255 : R < 0 ? 0 : R) * 0x10000 +
    (G > 255 ? 255 : G < 0 ? 0 : G) * 0x100 +
    (B > 255 ? 255 : B < 0 ? 0 : B)).toString(16).slice(1)
}

// 处理建筑物点击
const handleBuildingClick = (buildingName: string) => {
  currentLocation.value = buildingName
  interactionTarget.value = buildingName
  showInteractionHint.value = true
  
  setTimeout(() => {
    showInteractionHint.value = false
    showDialogue.value = true
    
    // 根据不同建筑显示不同对话
    switch (buildingName) {
      case '法院':
        currentDialogue.value = {
          name: '法官',
          text: '欢迎来到法院！这里处理各类民事、刑事案件。您想了解什么？',
          options: [
            { id: 1, text: '了解民事诉讼流程', type: 'primary' },
            { id: 2, text: '了解刑事诉讼流程', type: 'warning' },
            { id: 3, text: '参观法庭', type: 'success' }
          ]
        }
        currentKnowledge.value = {
          title: '民事诉讼基本原则',
          content: '民事诉讼应当遵循诚实信用原则，当事人有权在法律规定的范围内处分自己的民事权利和诉讼权利。',
          article: '《民事诉讼法》第十三条'
        }
        break
      case '律师所':
        currentDialogue.value = {
          name: '律师',
          text: '您好！我们提供专业的法律咨询服务。请问您需要什么帮助？',
          options: [
            { id: 1, text: '咨询合同问题', type: 'primary' },
            { id: 2, text: '咨询侵权问题', type: 'warning' },
            { id: 3, text: '委托代理', type: 'success' }
          ]
        }
        currentKnowledge.value = {
          title: '律师执业原则',
          content: '律师应当维护当事人合法权益，维护法律正确实施，维护社会公平和正义。',
          article: '《律师法》第二条'
        }
        break
      case '公证处':
        currentDialogue.value = {
          name: '公证员',
          text: '欢迎来到公证处！我们为您提供各类公证服务。',
          options: [
            { id: 1, text: '办理学历公证', type: 'primary' },
            { id: 2, text: '办理合同公证', type: 'warning' },
            { id: 3, text: '办理遗嘱公证', type: 'success' }
          ]
        }
        currentKnowledge.value = {
          title: '公证的法律效力',
          content: '经过公证的民事法律行为、有法律意义的事实和文书，应当作为认定事实的根据。',
          article: '《民事诉讼法》第六十九条'
        }
        break
      case '银行':
        currentDialogue.value = {
          name: '银行职员',
          text: '欢迎光临！我们提供各种金融服务。',
          options: [
            { id: 1, text: '开设账户', type: 'primary' },
            { id: 2, text: '申请贷款', type: 'warning' },
            { id: 3, text: '理财咨询', type: 'success' }
          ]
        }
        currentKnowledge.value = {
          title: '银行合同的特点',
          content: '银行合同是银行与客户之间建立、变更、终止民事权利义务关系的协议。',
          article: '《民法典》第六百七十条'
        }
        break
    }
  }, 1000)
}

// 选择对话选项
const selectDialogueOption = (option: any) => {
  ElMessage.success(`您选择了：${option.text}`)
  showDialogue.value = false
  
  // 根据选择更新任务进度
  currentTasks.value.forEach(task => {
    if (task.title.includes(interactionTarget.value)) {
      task.progress = Math.min(100, task.progress + 20)
    }
  })
}

// UI操作函数
const openMap = () => {
  showMapDialog.value = true
}

const openInventory = () => {
  ElMessage.info('背包功能开发中...')
}

const openSettings = () => {
  showSettingsDialog.value = true
}

// 设置更新函数
const updateQuality = () => {
  ElMessage.success(`图形质量已设置为：${settings.value.quality}`)
}

const updateFOV = () => {
  ElMessage.success(`视野角度已设置为：${settings.value.fov}°`)
}

// 键盘事件处理
const onKeyDown = (event: KeyboardEvent) => {
  switch (event.code) {
    case 'KeyW': moveForward.value = true; break
    case 'KeyS': moveBackward.value = true; break
    case 'KeyA': moveLeft.value = true; break
    case 'KeyD': moveRight.value = true; break
    case 'KeyE': 
      if (showInteractionHint.value) {
        showDialogue.value = true
      }
      break
    case 'KeyM':
      openMap()
      break
    case 'Escape':
      showDialogue.value = false
      showMapDialog.value = false
      showSettingsDialog.value = false
      break
  }
}

const onKeyUp = (event: KeyboardEvent) => {
  switch (event.code) {
    case 'KeyW': moveForward.value = false; break
    case 'KeyS': moveBackward.value = false; break
    case 'KeyA': moveLeft.value = false; break
    case 'KeyD': moveRight.value = false; break
  }
}

// 时间更新
const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleTimeString('zh-CN', { 
    hour: '2-digit', 
    minute: '2-digit' 
  })
}

// 生命周期
onMounted(async () => {
  await nextTick()
  await initThreeJS()
  
  // 添加键盘事件监听
  document.addEventListener('keydown', onKeyDown)
  document.addEventListener('keyup', onKeyUp)
  
  // 更新时间
  updateTime()
  setInterval(updateTime, 1000)
  
  ElMessage.success('欢迎来到虚拟法律城市！点击建筑物进行互动')
})

onUnmounted(() => {
  document.removeEventListener('keydown', onKeyDown)
  document.removeEventListener('keyup', onKeyUp)
  
  if (animationId) {
    cancelAnimationFrame(animationId)
  }
})
</script>