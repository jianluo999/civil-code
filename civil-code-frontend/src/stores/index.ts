import { createPinia } from 'pinia'

// 创建Pinia实例
const pinia = createPinia()

export default pinia

// 导出所有store
export { useUserStore } from './user'
export { useScenarioStore } from './scenario'
export { useCaseStore } from './case'
export { useLearningStore } from './learning'
export { useAppStore } from './app'