<template>
  <div class="checkout-container" v-loading="loading">
    <div class="page-header">
      <div class="header-content">
        <div class="header-decoration"></div>
        <div class="header-main">
          <div class="title-row">
            <el-button link class="back-btn" @click="goBack">
              <el-icon><ArrowLeft /></el-icon>
            </el-button>
            <span class="title-icon">💳</span>
            <h1>确认订单</h1>
          </div>
          <p class="subtitle">选择支付方式，完成购买</p>
        </div>
        <div class="header-decoration-right"></div>
      </div>
    </div>

    <div v-if="orderInfo" class="checkout-main">
      <div class="order-card">
        <div class="card-header">
          <h3 class="card-title">商品信息</h3>
        </div>
        <div class="order-product">
          <div class="product-image" :class="getTypeIconClass(orderInfo.type)">
            <span>{{ getTypeIcon(orderInfo.type) }}</span>
          </div>
          <div class="product-info">
            <span class="product-title">{{ orderInfo.title }}</span>
            <div class="product-tags">
              <el-tag :type="getTypeTagType(orderInfo.type)" size="small">{{ orderInfo.type }}</el-tag>
            </div>
          </div>
          <div class="product-price">
            <span class="price-symbol">¥</span>
            <span class="price-value">{{ orderInfo.price }}</span>
          </div>
        </div>
      </div>

      <div class="payment-card">
        <div class="card-header">
          <h3 class="card-title">支付方式</h3>
        </div>
        <div class="payment-options">
          <div
            class="payment-item active"
          >
            <div class="payment-icon-box alipay">💙</div>
            <div class="payment-text">
              <span class="payment-name">支付宝</span>
              <span class="payment-desc">支持花呗、余额宝</span>
            </div>
            <div class="payment-check">
              <el-icon><Check /></el-icon>
            </div>
          </div>
        </div>
      </div>

      <div class="summary-card">
        <div class="summary-row">
          <span>商品金额</span>
          <span class="summary-price">¥{{ orderInfo.price }}</span>
        </div>
        <div class="summary-row">
          <span>运费</span>
          <span class="summary-free">免运费</span>
        </div>
        <div class="summary-row total">
          <span>实付金额</span>
          <div class="total-price">
            <span class="total-symbol">¥</span>
            <span class="total-value">{{ orderInfo.price }}</span>
          </div>
        </div>
      </div>

      <el-button
        type="primary"
        size="large"
        class="submit-btn"
        :loading="submitting"
        @click="submitOrder"
      >
        <el-icon><CreditCard /></el-icon> 立即支付 ¥{{ orderInfo.price }}
      </el-button>

      <div class="checkout-tip">
        <el-alert type="info" :closable="false">
          购买成功后，资料将自动导入你的知识库
        </el-alert>
      </div>
    </div>
  </div>
</template>

<script setup name="Checkout" lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Check, CreditCard } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const orderInfo = ref<any>(null)
const paymentMethod = ref('alipay')
const submitting = ref(false)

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

const loadData = async () => {
  const id = Number(route.query.id)
  if (!id) {
    ElMessage.error('订单信息缺失')
    router.push('/shop')
    return
  }

  loading.value = true
  try {
    await new Promise(resolve => setTimeout(resolve, 200))
    orderInfo.value = mockProducts[id] || mockProducts[1]
  } catch {
    ElMessage.error('加载订单信息失败')
    router.push('/shop')
  } finally {
    loading.value = false
  }
}

const submitOrder = async () => {
  if (!paymentMethod.value) {
    ElMessage.warning('请选择支付方式')
    return
  }

  submitting.value = true
  try {
    await new Promise(resolve => setTimeout(resolve, 1500))
    router.push(`/shop/success?id=${orderInfo.value.id}&paymentMethod=${paymentMethod.value}`)
  } finally {
    submitting.value = false
  }
}

const goBack = () => {
  router.push('/shop')
}

const getTypeIcon = (type: string) => {
  const map: Record<string, string> = { '笔记': '📝', 'PDF': '📄', '视频': '🎬' }
  return map[type] || '📄'
}

const getTypeIconClass = (type: string) => {
  const map: Record<string, string> = { '笔记': 'icon-green', 'PDF': 'icon-blue', '视频': 'icon-orange' }
  return map[type] || 'icon-blue'
}

const getTypeTagType = (type: string) => {
  const map: Record<string, string> = { '笔记': 'success', 'PDF': 'primary', '视频': 'warning' }
  return map[type] || ''
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.checkout-container {
  padding: 24px;
  min-height: calc(100vh - 60px);
  background: linear-gradient(180deg, #f8fafc 0%, #f1f5f9 100%);
}

.page-header {
  margin-bottom: 32px;
}

.header-content {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 20px;
  padding: 24px 40px;
  display: flex;
  align-items: center;
  position: relative;
  overflow: hidden;
  box-shadow: 0 8px 32px rgba(102, 126, 234, 0.3);
}

.header-decoration,
.header-decoration-right {
  position: absolute;
  width: 120px;
  height: 120px;
  border-radius: 50%;
  opacity: 0.2;
}

.header-decoration {
  left: -40px;
  top: -40px;
  background: #fff;
}

.header-decoration-right {
  right: -40px;
  bottom: -40px;
  background: #f093fb;
}

.header-main {
  flex: 1;
  position: relative;
  z-index: 1;
}

.title-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.back-btn {
  color: rgba(255, 255, 255, 0.9);
  font-size: 18px;
  padding: 0;
  
  :deep(.el-button__text) {
    display: flex;
    align-items: center;
  }
}

.title-icon {
  font-size: 24px;
  animation: float 3s ease-in-out infinite;
}

.header-main h1 {
  margin: 0;
  font-size: 24px;
  font-weight: 700;
  color: #fff;
}

.subtitle {
  margin: 0;
  color: rgba(255, 255, 255, 0.8);
  font-size: 14px;
}

.checkout-main {
  max-width: 520px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.order-card,
.payment-card,
.summary-card {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  overflow: hidden;
}

.card-header {
  padding: 20px 24px;
  border-bottom: 1px solid #f1f5f9;
  
  .card-title {
    margin: 0;
    font-size: 16px;
    font-weight: 600;
    color: #334155;
  }
}

.order-product {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 24px;
}

.product-image {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  background: #f8fafc;
  
  &.icon-blue {
    background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
  }
  &.icon-green {
    background: linear-gradient(135deg, #dcfce7 0%, #bbf7d0 100%);
  }
  &.icon-orange {
    background: linear-gradient(135deg, #fff7ed 0%, #ffedd5 100%);
  }
}

.product-info {
  flex: 1;
  
  .product-title {
    display: block;
    font-size: 15px;
    font-weight: 600;
    color: #1e293b;
    margin-bottom: 8px;
  }
  
  .product-tags {
    display: flex;
    gap: 8px;
  }
}

.product-price {
  display: flex;
  align-items: baseline;
  
  .price-symbol {
    font-size: 16px;
    font-weight: 700;
    color: #ef4444;
  }
  
  .price-value {
    font-size: 24px;
    font-weight: 700;
    color: #ef4444;
    background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
  }
}

.payment-options {
  padding: 16px 24px;
}

.payment-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
  margin-bottom: 12px;
  border: 2px solid transparent;
  
  &:last-child {
    margin-bottom: 0;
  }
  
  &:hover {
    background: #f8fafc;
  }
  
  &.active {
    border-color: #667eea;
    background: rgba(102, 126, 234, 0.05);
  }
}

.payment-icon-box {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  
  &.wechat {
    background: linear-gradient(135deg, #dcfce7 0%, #bbf7d0 100%);
  }
  
  &.alipay {
    background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
  }
}

.payment-text {
  flex: 1;
  
  .payment-name {
    display: block;
    font-size: 16px;
    font-weight: 600;
    color: #1e293b;
  }
  
  .payment-desc {
    display: block;
    font-size: 13px;
    color: #94a3b8;
    margin-top: 2px;
  }
}

.payment-check {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
}

.summary-card {
  padding: 20px 24px;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  color: #64748b;
  font-size: 14px;
  
  &:not(:last-child) {
    border-bottom: 1px dashed #f1f5f9;
  }
  
  &.total {
    padding-top: 16px;
    font-size: 16px;
    font-weight: 600;
    color: #1e293b;
  }
}

.summary-price {
  color: #1e293b;
  font-weight: 500;
}

.summary-free {
  color: #10b981;
}

.total-price {
  display: flex;
  align-items: baseline;
  
  .total-symbol {
    font-size: 18px;
    font-weight: 700;
    color: #ef4444;
  }
  
  .total-value {
    font-size: 32px;
    font-weight: 700;
    color: #ef4444;
    background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
  }
}

.submit-btn {
  height: 52px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  
  :deep(.el-button__text) {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
  }
  
  &:hover {
    background: linear-gradient(135deg, #7c8eea 0%, #865ba2 100%);
    box-shadow: 0 4px 20px rgba(102, 126, 234, 0.3);
  }
}

.checkout-tip {
  margin-top: 8px;
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-5px); }
}

@media (max-width: 768px) {
  .checkout-container {
    padding: 16px;
  }
  
  .header-content {
    padding: 20px 24px;
  }
  
  .order-product {
    padding: 16px;
    gap: 12px;
  }
  
  .product-image {
    width: 56px;
    height: 56px;
    font-size: 24px;
  }
  
  .total-price .total-value {
    font-size: 28px;
  }
}
</style>