import { createRouter, createWebHistory } from 'vue-router'

// 导入页面组件
import Products from '../pages/Products.vue'
import Cart from '../pages/Cart.vue'
import Order from '../pages/Order.vue'
import Address from '../pages/Address.vue'
import AddressEdit from '../pages/AddressEdit.vue'
import Auth from '../pages/Auth.vue'

const routes = [
  {
    path: '/',
    redirect: '/products'
  },
  {
    path: '/products',
    name: 'Products',
    component: Products,
    meta: { title: '商品列表' }
  },
  {
    path: '/cart',
    name: 'Cart',
    component: Cart,
    meta: { title: '购物车', requireAuth: true }
  },
  {
    path: '/order',
    name: 'Order',
    component: Order,
    meta: { title: '订单', requireAuth: true }
  },
  {
    path: '/address',
    name: 'Address',
    component: Address,
    meta: { title: '地址管理', requireAuth: true }
  },
  {
    path: '/address/edit',
    name: 'AddressEdit',
    component: AddressEdit,
    meta: { title: '编辑地址', requireAuth: true }
  },
  {
    path: '/auth',
    name: 'Auth',
    component: Auth,
    meta: { title: '登录' }
  }
]

export default routes
