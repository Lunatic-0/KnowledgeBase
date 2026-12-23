<template>
  <div class="success-container">
    <div class="success-card">
      <div class="success-icon-box">
        <div class="success-icon">
          <el-icon><Check /></el-icon>
        </div>
      </div>
      
      <h1 class="success-title">支付成功</h1>
      <p class="success-desc">恭喜你！资料已成功导入你的知识库</p>
      
      <div class="order-info">
        <div class="info-row">
          <span class="info-label">商品名称</span>
          <span class="info-value">{{ orderInfo?.title || '-' }}</span>
        </div>
        <div class="info-row">
          <span class="info-label">支付金额</span>
          <span class="info-value price">¥{{ orderInfo?.price || '0.00' }}</span>
        </div>
        <div class="info-row">
          <span class="info-label">支付方式</span>
          <span class="info-value">{{ paymentMethod === 'wechat' ? '微信支付' : '支付宝' }}</span>
        </div>
        <div class="info-row">
          <span class="info-label">支付时间</span>
          <span class="info-value">{{ currentTime }}</span>
        </div>
      </div>
      
      <div class="success-tip">
        <div class="tip-icon">📚</div>
        <div class="tip-content">
          <p>你可以在「我的资料」中查看已购买的资料</p>
          <p>继续学习，祝你考研成功！💪</p>
        </div>
      </div>
      
      <div class="success-actions">
        <el-button class="action-btn secondary" @click="goToMaterials">
          <el-icon><FolderOpened /></el-icon> 查看资料
        </el-button>
        <el-button class="action-btn primary" @click="goToShop">
          <el-icon><ShoppingBag /></el-icon> 继续购物
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup name="ShopSuccess" lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Check, FolderOpened, ShoppingBag } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const orderInfo = ref<any>(null)
const paymentMethod = ref('wechat')
const currentTime = ref('')

const mockProducts: Record<number, any> = {
  1: { id: 1, title: '考研英语高频词汇精讲（完整版）', type: 'PDF', subject: '英语', price: 29.9 },
  2: { id: 2, title: '高等数学思维导图大全', type: 'PDF', subject: '数学', price: 19.9 },
  3: { id: 3, title: '政治时政押题冲刺班', type: '视频', subject: '政治', price: 99.9 },
  4: { id: 4, title: '数据结构与算法笔记', type: '笔记', subject: '专业课', price: 39.9 },
  5: { id: 5, title: '考研英语作文万能模板', type: 'PDF', subject: '英语', price: 15.9 },
  6: { id: 6, title: '线性代数强化训练题集', type: 'PDF', subject: '数学', price: 25.9 },
  7: { id: 7, title: '政治冲刺背诵手册', type: 'PDF', subject: '政治', price: 24.9 },
  8: { id: 8, title: '专业课历年真题解析', type: 'PDF', subject: '专业课', price: 49.9 }
}

const loadData = () => {
  const id = Number(route.query.id)
  orderInfo.value = mockProducts[id] || mockProducts[1]
  paymentMethod.value = (route.query.paymentMethod as string) || 'wechat'
  
  const now = new Date()
  currentTime.value = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')} ${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}:${String(now.getSeconds()).padStart(2, '0')}`
}

const goToMaterials = () => {
  router.push('/materials')
}

const goToShop = () => {
  router.push('/shop')
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.success-container {
  min-height: calc(100vh - 60px);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  background: linear-gradient(180deg, #f8fafc 0%, #f1f5f9 100%);
}

.success-card {
  background: #fff;
  border-radius: 24px;
  padding: 48px;
  max-width: 480px;
  width: 100%;
  text-align: center;
  box-shadow: 0 8px 40px rgba(0, 0, 0, 0.08);
}

.success-icon-box {
  margin-bottom: 24px;
  
  .success-icon {
    width: 100px;
    height: 100px;
    border-radius: 50%;
    background: linear-gradient(135deg, #10b981 0%, #059669 100%);
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto;
    animation: successPulse 0.6s ease-out;
    
    :deep(.el-icon) {
      font-size: 48px;
      color: #fff;
    }
  }
}

.success-title {
  font-size: 28px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 8px 0;
}

.success-desc {
  font-size: 15px;
  color: #64748b;
  margin: 0 0 32px 0;
}

.order-info {
  background: #f8fafc;
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 24px;
  text-align: left;
  
  .info-row {
    display: flex;
    justify-content: space-between;
    padding: 10px 0;
    
    &:not(:last-child) {
      border-bottom: 1px dashed #e2e8f0;
    }
    
    .info-label {
      color: #94a3b8;
      font-size: 14px;
    }
    
    .info-value {
      color: #1e293b;
      font-size: 14px;
      font-weight: 500;
      
      &.price {
        color: #ef4444;
        font-weight: 600;
        font-size: 16px;
      }
    }
  }
}

.success-tip {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 16px;
  background: linear-gradient(135deg, #f0fdf4 0%, #dcfce7 100%);
  border-radius: 12px;
  margin-bottom: 32px;
  
  .tip-icon {
    font-size: 24px;
    flex-shrink: 0;
  }
  
  .tip-content {
    flex: 1;
    text-align: left;
    
    p {
      margin: 0 0 6px 0;
      font-size: 14px;
      color: #059669;
      
      &:last-child {
        margin-bottom: 0;
      }
    }
  }
}

.success-actions {
  display: flex;
  gap: 12px;
  
  .action-btn {
    flex: 1;
    height: 44px;
    border-radius: 12px;
    font-size: 14px;
    font-weight: 600;
    
    :deep(.el-button__text) {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 8px;
    }
    
    &.secondary {
      background: #f1f5f9;
      color: #64748b;
      border: none;
      
      &:hover {
        background: #e2e8f0;
      }
    }
    
    &.primary {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      border: none;
      color: #fff;
      
      &:hover {
        background: linear-gradient(135deg, #7c8eea 0%, #865ba2 100%);
        box-shadow: 0 4px 16px rgba(102, 126, 234, 0.3);
      }
    }
  }
}

@keyframes successPulse {
  0% {
    transform: scale(0);
    opacity: 0;
  }
  50% {
    transform: scale(1.2);
  }
  100% {
    transform: scale(1);
    opacity: 1;
  }
}

@media (max-width: 768px) {
  .success-card {
    padding: 32px 24px;
  }
  
  .success-title {
    font-size: 24px;
  }
  
  .success-icon-box .success-icon {
    width: 80px;
    height: 80px;
    
    :deep(.el-icon) {
      font-size: 40px;
    }
  }
  
  .success-actions {
    flex-direction: column;
  }
}
</style>