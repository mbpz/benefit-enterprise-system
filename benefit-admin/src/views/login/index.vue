<template>
  <div class="login-container">
    <div class="login-card">
      <div class="login-logo">
        <img src="https://via.placeholder.com/100x100?text=Logo" alt="企业福利系统" />
        <h2>企业福利管理系统</h2>
      </div>
      <el-form 
        ref="loginFormRef" 
        :model="loginForm" 
        :rules="loginRules" 
        label-width="80px"
        class="login-form"
      >
        <el-form-item label="用户名" prop="username">
          <el-input 
            v-model="loginForm.username" 
            placeholder="请输入用户名" 
            prefix-icon="el-icon-user"
            autocomplete="off"
          />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input 
            v-model="loginForm.password" 
            type="password" 
            placeholder="请输入密码" 
            prefix-icon="el-icon-lock"
            show-password
          />
        </el-form-item>
        <el-form-item>
          <el-button 
            type="primary" 
            class="login-btn" 
            @click="handleLogin"
            :loading="isLoading"
          >
            登录
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import axios from '@/utils/axios'
import CryptoUtil from '@/utils/crypto'

// 表单状态
const loginFormRef = ref(null)
const isLoading = ref(false)
const router = useRouter()
const userStore = useUserStore()

// 登录表单数据
const loginForm = reactive({
  username: 'admin', // 默认用户名
  password: 'admin123' // 默认密码（首次登录后请修改）
})

// 表单验证规则
const loginRules = reactive({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于 6 个字符', trigger: 'blur' }
  ]
})

// 处理登录
const handleLogin = async () => {
  if (!loginFormRef.value) return
  
  // 表单验证
  await loginFormRef.value.validate()
  
  isLoading.value = true
  try {
    // 加密密码
    const encryptedPassword = CryptoUtil.encryptPassword(loginForm.password)
    console.log('原始密码已加密')
    
    // 调用登录API
    const res = await axios.post('/api/auth/admin/login', {
      username: loginForm.username,
      password: encryptedPassword,
      encrypted: true // 标识密码已加密
    })
    
    // 保存token和用户信息
    userStore.setToken(res.data.token)
    userStore.setUserInfo(res.data.user)
    
    ElMessage.success('登录成功！')
    router.push('/dashboard')
  } catch (error) {
    console.error('登录失败:', error)
    ElMessage.error('登录失败：' + (error.message || '用户名或密码错误'))
  } finally {
    isLoading.value = false
  }
}
</script>

<style scoped lang="scss">
.login-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4eaf5 100%);
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
}

.login-card {
  width: 400px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  padding: 30px;
}

.login-logo {
  text-align: center;
  margin-bottom: 20px;
  
  img {
    width: 80px;
    height: 80px;
    border-radius: 50%;
    margin-bottom: 10px;
  }
  
  h2 {
    color: #1989fa;
    margin: 0;
  }
}

.login-form {
  .login-btn {
    width: 100%;
  }
}
</style>