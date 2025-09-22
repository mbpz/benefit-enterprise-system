<template>
  <div class="app">
    <!-- 路由出口 -->
    <router-view />
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useUserStore } from './store/user'
import { initWechatConfig } from './utils/wechat'

// 初始化微信配置
onMounted(async () => {
  const userStore = useUserStore()
  if (userStore.token) {
    try {
      // 初始化微信JS-SDK（用于支付、获取手机号等功能）
      await initWechatConfig(window.location.href)
    } catch (error) {
      console.error('微信SDK初始化失败', error)
    }
  }
})
</script>

<style scoped>
.app {
  min-height: 100vh;
  background-color: #f5f7fa;
}
</style>