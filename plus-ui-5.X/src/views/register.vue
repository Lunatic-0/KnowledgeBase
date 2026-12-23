<template>
  <div class="register-container">
    <div class="register-bg"></div>
    <div class="register-wrapper">
      <div class="register-card">
        <div class="register-header">
          <div class="logo-icon">📚</div>
          <h1>{{ title }}</h1>
          <p class="subtitle">知识整理 · 高效备考</p>
        </div>
        
        <el-form :model="registerForm" ref="registerFormRef" :rules="registerRules" class="register-form">
          <el-form-item prop="username">
            <el-input
              v-model="registerForm.username"
              type="text"
              placeholder="请输入用户名"
              prefix-icon="User"
              class="register-input"
              @keyup.enter="handleRegister"
            />
          </el-form-item>
          
          <el-form-item prop="email">
            <el-input
              v-model="registerForm.email"
              type="text"
              placeholder="请输入邮箱"
              prefix-icon="Message"
              class="register-input"
              @keyup.enter="handleRegister"
            />
          </el-form-item>
          
          <el-form-item prop="password">
            <el-input
              v-model="registerForm.password"
              type="password"
              placeholder="请输入密码"
              prefix-icon="Lock"
              class="register-input"
              @keyup.enter="handleRegister"
              show-password
            />
          </el-form-item>
          
          <el-form-item prop="confirmPassword">
            <el-input
              v-model="registerForm.confirmPassword"
              type="password"
              placeholder="请再次输入密码"
              prefix-icon="Lock"
              class="register-input"
              @keyup.enter="handleRegister"
              show-password
            />
          </el-form-item>
          
          <el-form-item>
            <el-button
              type="primary"
              class="register-btn"
              :loading="loading"
              @click="handleRegister"
            >
              {{ loading ? '注册中...' : '注 册' }}
            </el-button>
          </el-form-item>
        </el-form>
        
        <div class="register-footer">
          <span>已有账号？</span>
          <span class="login-link" @click="goLogin">立即登录</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox, ElForm } from 'element-plus'
import { register } from '@/api/login'

const router = useRouter()
const registerFormRef = ref<InstanceType<typeof ElForm>>()
const loading = ref(false)

const title = import.meta.env.VITE_APP_TITLE || '考研知识库'

const registerForm = reactive({
  username: '',
  email: '',
  password: '',
  confirmPassword: ''
})

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度为2-20个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (rule: any, value: string, callback: any) => {
        if (value !== registerForm.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const handleRegister = () => {
  registerFormRef.value?.validate((valid) => {
    if (!valid) return
    
    loading.value = true
    register({
      username: registerForm.username,
      email: registerForm.email,
      password: registerForm.password
    }).then(() => {
      ElMessageBox.alert(
        `<span style="color: #22c55e;">注册成功！请登录</span>`,
        '系统提示',
        {
          dangerouslyUseHTMLString: true,
          type: 'success'
        }
      ).then(() => {
        router.push('/login')
      }).catch(() => {})
    }).catch(() => {
      loading.value = false
      ElMessage.error('注册失败，请重试')
    })
  })
}

const goLogin = () => {
  router.push('/login')
}
</script>

<style scoped lang="scss">
.register-container {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  overflow: hidden;
}

.register-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%);
}

.register-wrapper {
  position: relative;
  z-index: 1;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.register-card {
  width: 100%;
  max-width: 420px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 24px;
  padding: 48px 40px;
  box-shadow: 0 24px 64px rgba(0, 0, 0, 0.15);
  backdrop-filter: blur(20px);
}

.register-header {
  text-align: center;
  margin-bottom: 40px;
}

.logo-icon {
  font-size: 56px;
  margin-bottom: 16px;
}

.register-header h1 {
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

.register-form {
  margin-bottom: 24px;
}

.register-input {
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

.register-btn {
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

.register-footer {
  text-align: center;
  font-size: 14px;
  color: #64748b;
  
  .login-link {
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
  .register-card {
    padding: 32px 24px;
  }
  
  .register-header h1 {
    font-size: 24px;
  }
}
</style>
