import { createApp } from 'vue'
import { createPinia } from 'pinia'
import { createRouter, createWebHistory } from 'vue-router'
import { 
  Toast, 
  Dialog, 
  Loading, 
  AddressList, 
  AddressEdit,
  Button,
  Card,
  Tag,
  Col,
  Row,
  Empty,
  NavBar,
  Tabbar,
  TabbarItem,
  Tabs,
  Tab,
  Search,
  Swipe,
  SwipeItem,
  Grid,
  GridItem,
  Image as VanImage,
  Stepper,
  Checkbox,
  CheckboxGroup,
  Radio,
  RadioGroup,
  Field,
  Cell,
  CellGroup,
  Form,
  SubmitBar,
  ActionSheet,
  Popup,
  Overlay,
  Sticky,
  List,
  PullRefresh,
  Divider,
  Badge,
  Icon,
  NoticeBar,
  Skeleton,
  SkeletonImage,
  SkeletonAvatar,
  SkeletonParagraph
} from 'vant'
import 'vant/lib/index.css'

// 导入根组件和路由配置
import App from './App.vue'
import routes from './router'
import { setupAxios } from './utils/axios'

// 创建应用实例
const app = createApp(App)
const pinia = createPinia()
const router = createRouter({
  history: createWebHistory(),
  routes
})

// 配置Axios拦截器
setupAxios()

// 注册全局组件
app.use(pinia)
app.use(router)
app.use(Toast)
app.use(Dialog)
app.use(Loading)
app.use(AddressList)
app.use(AddressEdit)
app.use(Button)
app.use(Card)
app.use(Tag)
app.use(Col)
app.use(Row)
app.use(Empty)
app.use(NavBar)
app.use(Tabbar)
app.use(TabbarItem)
app.use(Tabs)
app.use(Tab)
app.use(Search)
app.use(Swipe)
app.use(SwipeItem)
app.use(Grid)
app.use(GridItem)
app.use(VanImage)
app.use(Stepper)
app.use(Checkbox)
app.use(CheckboxGroup)
app.use(Radio)
app.use(RadioGroup)
app.use(Field)
app.use(Cell)
app.use(CellGroup)
app.use(Form)
app.use(SubmitBar)
app.use(ActionSheet)
app.use(Popup)
app.use(Overlay)
app.use(Sticky)
app.use(List)
app.use(PullRefresh)
app.use(Divider)
app.use(Badge)
app.use(Icon)
app.use(NoticeBar)
app.use(Skeleton)
app.use(SkeletonImage)
app.use(SkeletonAvatar)
app.use(SkeletonParagraph)

// 路由守卫：验证登录状态
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  // 判断是否需要登录
  if (to.meta.requireAuth && !token) {
    Dialog.alert({
      message: '请先登录',
      confirmText: '去登录'
    }).then(() => {
      next('/auth')
    })
    return
  }
  next()
})

// 挂载应用
app.mount('#app')
console.log('🎉 企业福利商城启动成功！')