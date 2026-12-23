<template>
  <div class="admin-layout">
    <aside class="sidebar">
      <div class="sidebar-header">
        <div class="logo-icon">⚙️</div>
        <div class="logo-text">
          <span class="logo-title">考研知识库</span>
          <span class="logo-subtitle">管理后台</span>
        </div>
      </div>
      
      <nav class="sidebar-menu">
        <div
          v-for="menu in menuList"
          :key="menu.path"
          class="menu-item"
          :class="{ active: activeMenu === menu.path }"
          @click="handleMenuClick(menu.path)"
        >
          <el-icon class="menu-icon">{{ menu.icon }}</el-icon>
          <span class="menu-text">{{ menu.title }}</span>
        </div>
      </nav>
      
      <div class="sidebar-footer">
        <el-button link class="logout-btn" @click="handleLogout">
          <el-icon><SwitchButton /></el-icon>
          <span>退出登录</span>
        </el-button>
      </div>
    </aside>
    
    <main class="main-content">
      <header class="top-header">
        <div class="header-left">
          <span class="page-title">{{ currentPageTitle }}</span>
        </div>
        <div class="header-right">
          <div class="user-info">
            <el-icon class="user-icon"><User /></el-icon>
            <span>管理员</span>
          </div>
        </div>
      </header>
      
      <div class="content-wrapper">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ShoppingCart, List, User, SwitchButton } from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()
const route = useRoute()

const activeMenu = ref('/admin/products')

const menuList = [
  { path: '/admin/products', title: '商品管理', icon: ShoppingCart },
  { path: '/admin/orders', title: '订单管理', icon: List },
  { path: '/admin/users', title: '用户管理', icon: User }
]

const currentPageTitle = computed(() => {
  const menu = menuList.find(item => item.path === activeMenu.value)
  return menu ? menu.title : ''
})

const handleMenuClick = (path: string) => {
  activeMenu.value = path
  router.push(path)
}

const handleLogout = async () => {
  try {
    await request({ url: '/logout', method: 'post' });
  } catch (error) {
    console.error('Logout failed:', error);
  }
  localStorage.removeItem('token');
  localStorage.removeItem('userEmail');
  localStorage.removeItem('userInfo');
  ElMessage.success('已退出登录');
  router.push('/login');
};

const checkLogin = () => {
  const token = localStorage.getItem('token');
  if (!token) {
    router.push('/login');
  }
};

onMounted(() => {
  checkLogin()
  activeMenu.value = route.path
})

onUnmounted(() => {})
</script>

<style lang="scss" scoped>
.admin-layout {
  display: flex;
  min-height: 100vh;
  background: #f8fafc;
}

.sidebar {
  width: 220px;
  background: linear-gradient(180deg, #1e293b 0%, #0f172a 100%);
  color: #fff;
  display: flex;
  flex-direction: column;
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  z-index: 100;
}

.sidebar-header {
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 12px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  
  .logo-icon {
    font-size: 32px;
  }
  
  .logo-text {
    display: flex;
    flex-direction: column;
    
    .logo-title {
      font-size: 16px;
      font-weight: 700;
    }
    
    .logo-subtitle {
      font-size: 11px;
      opacity: 0.6;
    }
  }
}

.sidebar-menu {
  flex: 1;
  padding: 16px 8px;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 16px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
  margin-bottom: 4px;
  
  .menu-icon {
    font-size: 18px;
    width: 24px;
  }
  
  .menu-text {
    font-size: 14px;
    font-weight: 500;
  }
  
  &:hover {
    background: rgba(255, 255, 255, 0.1);
  }
  
  &.active {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    
    .menu-icon {
      color: #fff;
    }
    
    .menu-text {
      color: #fff;
    }
  }
}

.sidebar-footer {
  padding: 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.logout-btn {
  width: 100%;
  justify-content: flex-start;
  color: rgba(255, 255, 255, 0.7);
  font-size: 14px;
  
  :deep(.el-button__text) {
    display: flex;
    align-items: center;
    gap: 10px;
  }
  
  &:hover {
    color: #fff;
    background: rgba(255, 255, 255, 0.1);
  }
}

.main-content {
  flex: 1;
  margin-left: 220px;
  display: flex;
  flex-direction: column;
}

.top-header {
  background: #fff;
  padding: 0 24px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.header-left {
  .page-title {
    font-size: 18px;
    font-weight: 600;
    color: #1e293b;
  }
}

.header-right {
  .user-info {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 8px 16px;
    background: #f1f5f9;
    border-radius: 20px;
    font-size: 14px;
    color: #334155;
    
    .user-icon {
      font-size: 16px;
    }
  }
}

.content-wrapper {
  flex: 1;
  padding: 24px;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

@media (max-width: 768px) {
  .sidebar {
    width: 60px;
    
    .logo-text {
      display: none;
    }
    
    .menu-text {
      display: none;
    }
    
    .sidebar-header {
      justify-content: center;
    }
    
    .menu-item {
      justify-content: center;
    }
    
    .logout-btn {
      justify-content: center;
      padding: 12px 0;
      
      span {
        display: none;
      }
    }
  }
  
  .main-content {
    margin-left: 60px;
  }
  
  .top-header {
    padding: 0 16px;
  }
  
  .content-wrapper {
    padding: 16px;
  }
}
</style>