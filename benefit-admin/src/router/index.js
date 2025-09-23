import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'

// 静态路由
const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { requireAuth: false }
  },
  {
    path: '/auth/admin/login',
    redirect: '/login'
  },
  {
    path: '/',
    component: () => import('@/components/Layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { requireAuth: true, title: '控制台' }
      }
    ]
  }
]

// 动态路由（项目、商品、分类管理）
const asyncRoutes = [
  {
    path: '/projects',
    component: () => import('@/components/Layout/index.vue'),
    redirect: '/projects/list',
    meta: { requireAuth: true, title: '福利项目管理' },
    children: [
      {
        path: 'list',
        name: 'ProjectList',
        component: () => import('@/views/project/list.vue'),
        meta: { requireAuth: true, title: '项目列表' }
      },
      {
        path: 'add',
        name: 'ProjectAdd',
        component: () => import('@/views/project/add.vue'),
        meta: { requireAuth: true, title: '新增项目' }
      },
      {
        path: 'edit/:id',
        name: 'ProjectEdit',
        component: () => import('@/views/project/edit.vue'),
        meta: { requireAuth: false, title: '编辑项目' }
      },
      {
        path: 'participants/:projectId',
        name: 'ProjectParticipants',
        component: () => import('@/views/project/participants.vue'),
        meta: { requireAuth: true, title: '参与员工' }
      }
    ]
  },
  {
    path: '/products',
    component: () => import('@/components/Layout/index.vue'),
    redirect: '/products/list',
    meta: { requireAuth: true, title: '商品管理' },
    children: [
      {
        path: 'list',
        name: 'ProductList',
        component: () => import('@/views/product/list.vue'),
        meta: { requireAuth: true, title: '商品列表' }
      },
      {
        path: 'add',
        name: 'ProductAdd',
        component: () => import('@/views/product/add.vue'),
        meta: { requireAuth: true, title: '新增商品' }
      },
      {
        path: 'edit/:id',
        name: 'ProductEdit',
        component: () => import('@/views/product/edit.vue'),
        meta: { requireAuth: true, title: '编辑商品' }
      }
    ]
  },
  {
    path: '/categories',
    component: () => import('@/components/Layout/index.vue'),
    redirect: '/categories/list',
    meta: { requireAuth: true, title: '分类管理' },
    children: [
      {
        path: 'list',
        name: 'CategoryList',
        component: () => import('@/views/category/list.vue'),
        meta: { requireAuth: true, title: '分类列表' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/404.vue'),
    meta: { requireAuth: false }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes: [...routes, ...asyncRoutes]
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  const token = userStore.token
  
  // 不需要登录的路由直接放行
  if (!to.meta.requireAuth) {
    next()
    return
  }
  
  // 需要登录但未登录的情况
  if (!token) {
    ElMessage.warning('请先登录')
    next('/login')
    return
  }
  
  // 已登录情况
  next()
})

export default router