import { createApp } from 'vue'
import { createPinia } from 'pinia'
import router from './router'
import App from './App.vue'

// 移动端适配
import 'amfe-flexible'

// Vant样式
import 'vant/lib/index.css'

// 自定义样式 - 如法律美学般优雅
import '@/styles/index.scss'

// 移动端调试工具
import VConsole from 'vconsole'
if (import.meta.env.DEV) {
  new VConsole()
}

// 创建应用实例 - 如移动法律助手般智能
const app = createApp(App)

// 状态管理 - 如法律秩序般井然有序
const pinia = createPinia()
app.use(pinia)

// 路由管理 - 如法律程序般规范有序
app.use(router)

// 全局错误处理 - 如法律救济般及时有效
app.config.errorHandler = (err: Error, instance, info) => {
  console.error('Vue错误:', err, info)
  // 移动端错误上报
  if (import.meta.env.PROD) {
    // 这里可以添加移动端错误上报逻辑
  }
}

// 挂载应用 - 如法律生效般庄严启动
app.mount('#app')

console.log(`
📱 民法典生活游戏移动端启动成功 📱

🎯 触手可及，法律随行
💫 滑动之间，智慧传承  
🌟 指尖轻触，正义闪耀
✨ 移动学法，便民利民

版本: 1.0.0
环境: ${import.meta.env.MODE}
设备: 移动端优化
`)