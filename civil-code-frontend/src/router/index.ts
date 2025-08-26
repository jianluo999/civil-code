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