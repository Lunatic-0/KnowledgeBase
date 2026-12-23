<template>
  <div class="login-container">
    <div class="login-bg"></div>
    <div class="login-wrapper">
      <div class="login-card">
        <div class="login-header">
          <div class="logo-icon">📚</div>
          <h1>{{ title }}</h1>
          <p class="subtitle">知识整理 · 高效备考</p>
        </div>
        
        <el-form :model="loginForm" ref="loginFormRef" :rules="loginRules" class="login-form">
          <el-form-item prop="email">
            <el-input
              v-model="loginForm.email"
              type="text"
              placeholder="请输入账号/邮箱"
              prefix-icon="Message"
              class="login-input"
              @keyup.enter="handleLogin"
            />
          </el-form-item>
          
          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码"
              prefix-icon="Lock"
              class="login-input"
              @keyup.enter="handleLogin"
              show-password
            />
          </el-form-item>
          
          <el-form-item>
            <div class="login-options">
              <el-checkbox v-model="loginForm.rememberMe">记住密码</el-checkbox>
            </div>
          </el-form-item>
          
          <el-form-item>
            <el-button
              type="primary"
              class="login-btn"
              :loading="loading"
              @click="handleLogin"
            >
              {{ loading ? '登录中...' : '登 录' }}
            </el-button>
          </el-form-item>
        </el-form>
        
        <div class="login-footer">
          <span>还没有账号？</span>
          <span class="register-link" @click="goRegister">立即注册</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElForm } from 'element-plus'
import { useUserStore } from '@/store/modules/user'
import { setToken } from '@/utils/auth'
import { ADMIN_BYPASS_ENABLED, ADMIN_BYPASS_USER } from '@/config/adminBypass'

const router = useRouter()
const userStore = useUserStore()
const loginFormRef = ref<InstanceType<typeof ElForm>>()
const loading = ref(false)

const title = import.meta.env.VITE_APP_TITLE || '考研知识库'

const loginForm = reactive({
  email: '',
  password: '',
  rememberMe: false
})

const loginRules = {
  email: [
    { required: true, message: '请输入账号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const handleLogin = () => {
  loginFormRef.value?.validate((valid) => {
    if (!valid) return
    
    loading.value = true
    
    if (loginForm.email === 'admin' && loginForm.password === 'admin123') {
      if (ADMIN_BYPASS_ENABLED) {
        setToken('admin_login_token')
        userStore.userId = ADMIN_BYPASS_USER.userId
        userStore.roles = ADMIN_BYPASS_USER.roles
        userStore.permissions = ADMIN_BYPASS_USER.permissions
        userStore.nickname = ADMIN_BYPASS_USER.nickname
        userStore.name = ADMIN_BYPASS_USER.userName
        ElMessage.success('管理员登录成功！')
        router.push('/admin/products').catch(() => {})
        loading.value = false
      } else {
        userStore.login({
          username: 'admin',
          password: '',
          clientId: 'client',
          grantType: 'password'
        }).then(() => {
          userStore.getInfo().then(() => {
            ElMessage.success('管理员登录成功！')
            router.push('/admin/products').catch(() => {})
            loading.value = false
          }).catch((err) => {
            ElMessage.error('获取用户信息失败：' + (err?.message || err || '请检查后端服务是否启动'))
            loading.value = false
          })
        }).catch((err) => {
          ElMessage.error('管理员登录失败：' + (err?.message || err || '请检查后端服务是否启动'))
          loading.value = false
        })
      }
    } else {
      userStore.login({
        username: loginForm.email,
        password: loginForm.password,
        clientId: 'client',
        grantType: 'password'
      }).then(() => {
        userStore.getInfo().then(() => {
          router.push({ path: '/' }).catch(() => {})
          ElMessage.success('登录成功！')
        }).catch((err) => {
          ElMessage.error('获取用户信息失败：' + (err?.message || err))
          loading.value = false
        })
      }).catch((err) => {
        ElMessage.error('登录失败：' + (err?.message || err || '请检查后端服务是否启动'))
        loading.value = false
      })
    }
  })
}

const goRegister = () => {
  router.push('/register')
}
</script>

<style scoped lang="scss">
.login-container {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  overflow: hidden;
}

.login-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%);
}

.login-wrapper {
  position: relative;
  z-index: 1;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.login-card {
  width: 100%;
  max-width: 420px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 24px;
  padding: 48px 40px;
  box-shadow: 0 24px 64px rgba(0, 0, 0, 0.15);
  backdrop-filter: blur(20px);
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
}

.logo-icon {
  font-size: 56px;
  margin-bottom: 16px;
}

.login-header h1 {
  margin: 0 0 8px 0;
  font-size: 28px;
  font-weight: 700;
  color: #1e293b;
}

.subtitle {
  font-size: 14px;
  color: #64748b;
  margin: 0;
}

.login-form {
  margin-bottom: 24px;
}

.login-input {
  border-radius: 12px;
  
  :deep(.el-input__wrapper) {
    border-radius: 12px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
    
    &:hover {
      box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
    }
    
    &.is-focus {
      box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.15);
    }
  }
}

.login-options {
  display: flex;
  justify-content: flex-start;
  align-items: center;
}

.login-btn {
  width: 100%;
  height: 48px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.3);
  
  &:hover:not(:disabled) {
    transform: translateY(-2px);
    box-shadow: 0 6px 24px rgba(102, 126, 234, 0.4);
  }
}

.login-footer {
  text-align: center;
  font-size: 14px;
  color: #64748b;
  
  .register-link {
    color: #667eea;
    cursor: pointer;
    font-weight: 500;
    margin-left: 4px;
    
    &:hover {
      color: #764ba2;
      text-decoration: underline;
    }
  }
}

@media (max-width: 480px) {
  .login-card {
    padding: 32px 24px;
  }
  
  .login-header h1 {
    font-size: 24px;
  }
}
</style>