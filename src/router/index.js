import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
const routes = [
  {
    path: '/',
    redirect: '/shop'
  },
  {
    path: '/shop',
    name: 'home',
    component: () => import('@/views/ShopView.vue')
  },
  {
    path: '/old',
    name: 'old',
    component: () => import('@/views/OldView.vue')
  },
  {
    path: '/mission',
    name: 'mission',
    component: () => import('@/views/MissionView.vue')
  },
  {
    path: '/order',
    name: 'order',
    component: () => import('@/views/OrderView.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/address',
    name: 'address',
    component: () => import('@/views/AddressSettings.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/account',
    name: 'account',
    component: () => import('@/views/AccountSettings.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/business-register',
    name: 'business-register',
    component: () => import('@/views/BusinessRegister.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/search-results',
    name: 'search-results',
    component: () => import('@/views/SearchResults.vue'),
  },
  {
    path: '/pay',
    name: 'PayOrder',
    component: () => import('@/views/PayOrder.vue')
  },
  {
    path: '/pay/success',
    name: 'PaySuccess',
    component: () => import('@/views/PaySuccess.vue')
  },
]

const router = createRouter({
  history: createWebHistory(process.env.BASE_URL),
  routes
})

//全局前置守卫
router.beforeEach((to, from, next) => {
  // 检查该路由是否需要登录权限
  if (to.matched.some(record => record.meta.requiresAuth)) {
    // 检查用户是否已登录
    const token = localStorage.getItem('token')
    if (!token) {
      ElMessage.warning('请先登录')
      next({ path: '/shop' })
    } else {
      next()
    }
  } else {
    next()
  }
})

export default router