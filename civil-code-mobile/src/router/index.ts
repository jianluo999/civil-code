import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

// 移动端路由配置 - 如法律程序般规范有序
const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home/index.vue'),
    meta: {
      title: '民法典生活游戏',
      keepAlive: true,
      showTabbar: true
    }
  },
  {
    path: '/city',
    name: 'VirtualCity',
    component: () => import('@/views/VirtualCity/index.vue'),
    meta: {
      title: '虚拟城市',
      keepAlive: true,
      showTabbar: true
    }
  },
  {
    path: '/scenario',
    name: 'Scenario',
    component: () => import('@/views/Scenario/index.vue'),
    meta: {
      title: '生活场景',
      keepAlive: false,
      showTabbar: true
    }
  },
  {
    path: '/scenario/:id',
    name: 'ScenarioDetail',
    component: () => import('@/views/Scenario/Detail.vue'),
    meta: {
      title: '场景详情',
      keepAlive: false,
      showTabbar: false
    }
  },
  {
    path: '/cases',
    name: 'Cases',
    component: () => import('@/views/Cases/index.vue'),
    meta: {
      title: '案例库',
      keepAlive: true,
      showTabbar: true
    }
  },
  {
    path: '/cases/:id',
    name: 'CaseDetail',
    component: () => import('@/views/Cases/Detail.vue'),
    meta: {
      title: '案例详情',
      keepAlive: false,
      showTabbar: false
    }
  },
  {
    path: '/learning',
    name: 'Learning',
    component: () => import('@/views/Learning/index.vue'),
    meta: {
      title: '学习中心',
      keepAlive: true,
      showTabbar: true
    }
  },
  {
    path: '/community',
    name: 'Community',
    component: () => import('@/views/Community/index.vue'),
    meta: {
      title: '法律社区',
      keepAlive: true,
      showTabbar: true
    }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/Profile/index.vue'),
    meta: {
      title: '个人中心',
      keepAlive: true,
      showTabbar: true
    }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Auth/Login.vue'),
    meta: {
      title: '登录',
      keepAlive: false,
      showTabbar: false,
      requiresAuth: false
    }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Auth/Register.vue'),
    meta: {
      title: '注册',
      keepAlive: false,
      showTabbar: false,
      requiresAuth: false
    }
  },
  {
    path: '/legal-aid',
    name: 'LegalAid',
    component: () => import('@/views/LegalAid/index.vue'),
    meta: {
      title: '法律援助',
      keepAlive: false,
      showTabbar: false
    }
  },
  {
    path: '/settings',
    name: 'Settings',
    component: () => import('@/views/Settings/index.vue'),
    meta: {
      title: '设置',
      keepAlive: false,
      showTabbar: false
    }
  },
  {
    path: '/about',
    name: 'About',
    component: () => import('@/views/About/index.vue'),
    meta: {
      title: '关于我们',
      keepAlive: false,
      showTabbar: false
    }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/Error/404.vue'),
    meta: {
      title: '页面不存在',
      keepAlive: false,
      showTabbar: false
    }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    // 移动端滚动行为优化
    if (savedPosition) {
      return savedPosition
    } else {
      return { top: 0 }
    }
  }
})

// 路由守卫 - 如法律程序般严格
router.beforeEach((to, from, next) => {
  // 设置页面标题
  if (to.meta?.title) {
    document.title = `${to.meta.title} - 民法典生活游戏`
  }
  
  // 权限检查
  const requiresAuth = to.meta?.requiresAuth !== false
  const isAuthenticated = checkAuthStatus()
  
  if (requiresAuth && !isAuthenticated) {
    // 需要登录但未登录，跳转到登录页
    next({
      name: 'Login',
      query: { redirect: to.fullPath }
    })
  } else if (!requiresAuth && isAuthenticated && (to.name === 'Login' || to.name === 'Register')) {
    // 已登录用户访问登录/注册页，跳转到首页
    next({ name: 'Home' })
  } else {
    next()
  }
})

// 检查认证状态
function checkAuthStatus(): boolean {
  // 这里应该检查实际的认证状态
  const token = localStorage.getItem('civil-code-token')
  return !!token
}

// 路由后置守卫
router.afterEach((to, from) => {
  // 页面切换动画完成后的处理
  console.log(`路由切换: ${from.name} -> ${to.name}`)
})

export default router