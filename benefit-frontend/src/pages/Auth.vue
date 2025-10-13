<template>
  <div class="auth-page">
    <div class="auth-container">
      <div class="logo">
        <img src="https://via.placeholder.com/100x100?text=Logo" alt="企业福利平台" />
      </div>
      <h1 class="title">企业福利平台</h1>
      <p class="desc">欢迎使用企业专属福利兑换平台</p>
      
      <van-loading v-if="isLoading" class="loading" />
      
      <div v-else class="auth-btn" @click="handleAuth">
        <van-button type="primary" size="large" round block :disabled="isDisabled">
          <van-icon name="wechat" class="icon" />
          微信快捷登录
        </van-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getQueryParam } from '@/utils/helper'
import { initWechatConfig, getWechatUserInfo } from '@/utils/wechat'
import { getWechatAuthUrl, loginByCode } from '@/api/auth'

const isLoading = ref(false)
const isDisabled = ref(false)
const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

onMounted(async () => {
  // 检查是否有code参数（微信回调）
  const code = getQueryParam('code')
  if (code) {
    // 有code，进行登录
    await handleLogin(code)
  } else {
    // 没有code，初始化微信配置
    await initWechatConfig()
  }
})

// 微信授权登录
const handleAuth = async () => {
  isDisabled.value = true
  try {
    // 获取授权URL
    const res = await getWechatAuthUrl({
      redirectUri: window.location.href,
      state: 'auth'
    })
    
    // 跳转到微信授权页面
    window.location.href = res.data.authUrl
  } catch (error) {
    console.error('获取授权URL失败', error)
    isDisabled.value = false
    showToast('授权失败，请重试')
  }
}

// 处理登录
const handleLogin = async (code) => {
  isLoading.value = true
  try {
    // 使用code登录
    const res = await loginByCode({ code })
    userStore.setToken(res.data.token)
    userStore.setUserInfo(res.data.userInfo)
    
    // 检查是否有手机号
    if (!res.data.userInfo.phone) {
      // 需要绑定手机号
      router.push('/bind-phone')
    } else {
      // 跳转到首页
      router.push('/')
    }
  } catch (error) {
    console.error('登录失败', error)
    isLoading.value = false
    isDisabled.value = false
    showToast('登录失败，请重试')
  }
}
</script>

<style scoped lang="scss">
.auth-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4eaf5 100%);
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
}

.auth-container {
  width: 100%;
  max-width: 400px;
  text-align: center;
}

.logo {
  margin-bottom: 30px;
  img {
    width: 120px;
    height: 120px;
    border-radius: 50%;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  }
}

.title {
  font-size: 28px;
  font-weight: 600;
  color: #333;
  margin-bottom: 10px;
}

.desc {
  font-size: 16px;
  color: #666;
  margin-bottom: 40px;
}

.auth-btn {
  margin-top: 20px;
  .icon {
    margin-right: 8px;
  }
}

.loading {
  position: fixed;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
}
</style>