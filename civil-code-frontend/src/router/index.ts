import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

// 路由配置 - 如法律条文般清晰明确
const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: {
      title: '民法典生活游戏',
      description: '在生活中学习法律，在游戏中感悟正义'
    }
  },
  {
    path: '/project-home',
    name: 'ProjectHome',
    beforeEnter() {
      // 直接跳转到项目主页
      window.open('/index.html', '_blank')
      return false
    },
    component: () => import('@/views/Home.vue'),
    meta: {
      title: '项目主页',
      description: '民法典学习项目总览'
    }
  },
  {
    path: '/standalone',
    name: 'Standalone',
    beforeEnter() {
      // 直接跳转到单机学习系统
      window.open('/civil-code-standalone/index.html', '_blank')
      return false
    },
    component: () => import('@/views/Home.vue'),
    meta: {
      title: '民法典单机学习系统',
      description: '完全封闭的民法典学习系统'
    }
  },
  {
    path: '/service-dashboard',
    name: 'ServiceDashboard',
    component: () => import('@/views/ServiceDashboard.vue'),
    meta: {
      title: '微服务管理中心',
      description: '六大核心微服务，构建完整的法律学习生态系统'
    }
  },
  {
    path: '/legal-aesthetics',
    name: 'LegalAesthetics',
    component: () => import('@/views/LegalAestheticsDemo.vue'),
    meta: {
      title: '法律美学展示',
      description: '体验法律与艺术的完美融合'
    }
  },
  {
    path: '/virtual-city',
    name: 'VirtualCity',
    component: () => import('@/views/VirtualCity.vue'),
    meta: {
      title: '虚拟法律城市',
      description: '在虚拟城市中体验真实的法律生活'
    }
  },
  {
    path: '/scenarios',
    name: 'Scenarios',
    component: () => import('@/views/Scenarios.vue'),
    meta: {
      title: '法律场景',
      description: '通过生活场景学习民法典知识'
    }
  },
  {
    path: '/cases',
    name: 'Cases',
    component: () => import('@/views/Cases.vue'),
    meta: {
      title: '案例库',
      description: '真实案例，生动诠释法律条文'
    }
  },
  {
    path: '/learning',
    name: 'Learning',
    component: () => import('@/views/Learning.vue'),
    meta: {
      title: '学习中心',
      description: '系统化学习民法典知识'
    }
  },
  {
    path: '/community',
    name: 'Community',
    component: () => import('@/views/Community.vue'),
    meta: {
      title: '法律社区',
      description: '与他人分享法律学习心得'
    }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/Profile.vue'),
    meta: {
      title: '个人中心',
      description: '管理个人信息和学习进度'
    }
  },
  {
    path: '/about',
    name: 'About',
    component: () => import('@/views/About.vue'),
    meta: {
      title: '关于我们',
      description: '了解民法典生活游戏的理念与愿景'
    }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: {
      title: '用户登录',
      description: '登录民法典生活游戏'
    }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: {
      title: '用户注册',
      description: '注册民法典生活游戏账号'
    }
  },
  {
    path: '/api-test',
    name: 'ApiTest',
    component: () => import('@/views/ApiTest.vue'),
    meta: {
      title: 'API测试',
      description: '前后端API集成测试'
    }
  },
  {
    path: '/judgment-analysis',
    name: 'JudgmentAnalysis',
    component: () => import('@/views/JudgmentAnalysis.vue'),
    meta: {
      title: '裁判文书智能分析',
      description: '运用AI技术深度解析裁判文书，提取法律智慧'
    }
  },
  {
    path: '/litigation-simulation',
    name: 'LitigationSimulation',
    component: () => import('@/views/LitigationSimulation.vue'),
    meta: {
      title: '诉讼流程模拟',
      description: '完整体验从起诉到执行的诉讼全流程，学习程序正义'
    }
  },
  {
    path: '/civil-code-browser',
    name: 'CivilCodeBrowser',
    component: () => import('@/views/CivilCodeBrowser.vue'),
    meta: {
      title: '民法典法条浏览器',
      description: '浏览和搜索完整的民法典法条，深入学习法律条文'
    }
  },
  // 新增的微服务页面路由
  {
    path: '/user-management',
    name: 'UserManagement',
    component: () => import('@/views/UserManagement.vue'),
    meta: {
      title: '用户服务管理',
      description: '管理用户账户和诉讼模拟体验'
    }
  },
  {
    path: '/scenario-experience',
    name: 'ScenarioExperience',
    component: () => import('@/views/ScenarioExperience.vue'),
    meta: {
      title: '场景服务体验',
      description: '通过虚拟生活场景学习民法典知识'
    }
  },
  {
    path: '/case-library',
    name: 'CaseLibrary',
    component: () => import('@/views/CaseLibrary.vue'),
    meta: {
      title: '案例服务库',
      description: '浏览真实法律案例，深入学习民法典应用'
    }
  },
  {
    path: '/learning-tracker',
    name: 'LearningTracker',
    component: () => import('@/views/LearningTracker.vue'),
    meta: {
      title: '学习服务跟踪',
      description: '跟踪您的民法典学习进度和成果'
    }
  },
  {
    path: '/legal-service',
    name: 'LegalService',
    component: () => import('@/views/LegalService.vue'),
    meta: {
      title: '法律服务模拟',
      description: '体验完整的诉讼流程，学习法律程序知识'
    }
  },
  // 新增的微服务管理页面
  {
    path: '/gateway-management',
    name: 'GatewayManagement',
    component: () => import('@/views/GatewayManagement.vue'),
    meta: {
      title: '网关服务管理',
      description: 'API网关状态监控与路由管理'
    }
  },
  {
    path: '/community-service',
    name: 'CommunityService',
    component: () => import('@/views/CommunityService.vue'),
    meta: {
      title: '社区服务管理',
      description: '法律学习社区的互助交流平台'
    }
  },
  // 虚拟城市服务
  {
    path: '/virtual-city-management',
    name: 'VirtualCityManagement',
    component: () => import('@/views/VirtualCity.vue'),
    meta: {
      title: '虚拟城市服务',
      description: '法律虚拟城市的创建与管理'
    }
  },
  // 3D虚拟城市展示
  {
    path: '/virtual-city-3d',
    name: 'VirtualCity3D',
    component: () => import('@/views/VirtualCity3D.vue'),
    meta: {
      title: '3D虚拟法律城市',
      description: '沉浸式3D虚拟城市法律体验'
    }
  },
  // 404页面 - 如法律空白般需要填补
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFound.vue'),
    meta: {
      title: '页面未找到',
      description: '您访问的页面不存在'
    }
  }
]

// 创建路由实例 - 如法律体系般结构完整
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
  // 滚动行为 - 如翻阅法典般流畅自然
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition
    } else {
      return { top: 0 }
    }
  }
})

// 路由守卫 - 如法律程序般严谨规范
router.beforeEach((to, from, next) => {
  // 设置页面标题
  if (to.meta?.title) {
    document.title = `${to.meta.title} - 民法典生活游戏`
  }
  
  // 设置页面描述
  if (to.meta?.description) {
    const metaDescription = document.querySelector('meta[name="description"]')
    if (metaDescription) {
      metaDescription.setAttribute('content', to.meta.description as string)
    }
  }
  
  // 路由变化时的美学效果
  document.body.classList.add('route-transitioning')
  setTimeout(() => {
    document.body.classList.remove('route-transitioning')
  }, 300)
  
  next()
})

// 路由错误处理 - 如法律救济般及时响应
router.onError((error) => {
  console.error('路由错误:', error)
  // 这里可以添加错误上报逻辑
})

export default router