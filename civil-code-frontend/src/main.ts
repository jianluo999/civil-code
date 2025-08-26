import { createApp } from 'vue'
import router from './router'
import App from './App.vue'

// 状态管理 - 如法律秩序般井然有序
import pinia, { useAppStore, useUserStore } from '@/stores'

// 样式导入 - 如法律美学般优雅
import 'element-plus/dist/index.css'
import '@/styles/index.scss'

// 创建应用实例 - 如法律主体般独立完整
const app = createApp(App)

// 注册状态管理
app.use(pinia)

// 路由管理 - 如法律程序般规范有序
app.use(router)

// 全局错误处理 - 如法律救济般及时有效
app.config.errorHandler = (err: unknown, instance, info) => {
  console.error('Vue错误:', err, info)
  // 这里可以添加错误上报逻辑
}

// 挂载应用 - 如法律生效般庄严启动
app.mount('#app')

// 初始化应用状态 - 如法律制度般有序建立
const appStore = useAppStore()
const userStore = useUserStore()

// 初始化应用配置
appStore.initializeAppState()

// 初始化用户认证状态
userStore.initializeAuth()

console.log(`
⚖️ 民法典生活游戏前端启动成功 ⚖️

🎨 界面如诗，体验如画
💫 交互如舞，动效如歌  
🌟 设计如光，照亮法理
✨ 代码如诗，优雅永恒

版本: 1.0.0
环境: ${(import.meta as any).env?.MODE || 'development'}
`)