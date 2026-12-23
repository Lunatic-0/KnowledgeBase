<template>
  <div class="order-detail-container">
    <div class="page-header">
      <div class="header-left">
        <el-button link @click="goBack">
          <el-icon><ArrowLeft /></el-icon> 返回订单列表
        </el-button>
      </div>
      <div class="header-right">
        <el-tag :type="getStatusTagType(orderDetail?.status)" size="large">
          {{ getStatusText(orderDetail?.status) }}
        </el-tag>
      </div>
    </div>

    <div v-if="orderDetail" class="detail-content">
      <div class="info-card">
        <div class="card-header">
          <h3 class="card-title">📋 订单信息</h3>
        </div>
        <div class="card-body">
          <div class="info-row">
            <span class="info-label">订单编号</span>
            <span class="info-value order-no">{{ orderDetail.orderNo }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">下单时间</span>
            <span class="info-value">{{ orderDetail.createTime }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">支付方式</span>
            <span class="info-value">
              <el-tag size="small" type="primary">支付宝</el-tag>
            </span>
          </div>
          <div class="info-row">
            <span class="info-label">发货时间</span>
            <span class="info-value">{{ orderDetail.shipTime || '未发货' }}</span>
          </div>
        </div>
      </div>

      <div class="info-card">
        <div class="card-header">
          <h3 class="card-title">👤 用户信息</h3>
        </div>
        <div class="card-body">
          <div class="info-row">
            <span class="info-label">用户名</span>
            <span class="info-value">{{ orderDetail.username }}</span>
          </div>
        </div>
      </div>

      <div class="info-card">
        <div class="card-header">
          <h3 class="card-title">📦 商品信息</h3>
        </div>
        <div class="card-body">
          <div class="product-info">
            <div class="product-icon" :class="getTypeIconClass(orderDetail.product.type)">
              {{ getTypeIcon(orderDetail.product.type) }}
            </div>
            <div class="product-detail">
              <div class="product-title">{{ orderDetail.product.title }}</div>
              <div class="product-tags">
                <el-tag size="small" :type="getTypeTagType(orderDetail.product.type)">{{ orderDetail.product.type }}</el-tag>
                <el-tag size="small" :type="getSubjectTagType(orderDetail.product.subject)">{{ orderDetail.product.subject }}</el-tag>
              </div>
            </div>
            <div class="product-price">
              <span class="price-symbol">¥</span>
              <span class="price-value">{{ orderDetail.price }}</span>
            </div>
          </div>
        </div>
      </div>

      <div class="info-card">
        <div class="card-header">
          <h3 class="card-title">💰 金额信息</h3>
        </div>
        <div class="card-body">
          <div class="info-row">
            <span class="info-label">商品金额</span>
            <span class="info-value">¥{{ orderDetail.price }}</span>
          </div>
          <div class="info-row total">
            <span class="info-label">实付金额</span>
            <span class="info-value">
              <span class="total-symbol">¥</span>
              <span class="total-value">{{ orderDetail.price }}</span>
            </span>
          </div>
        </div>
      </div>

      <div class="action-card">
        <div class="card-body">
          <el-alert v-if="orderDetail.status === 'shipped'" type="success" :closable="false" show-icon>
            订单已完成，资料已自动添加到用户的资料列表中
          </el-alert>
          <el-alert v-if="orderDetail.status === 'pending'" type="warning" :closable="false" show-icon>
            订单待支付，请等待
          </el-alert>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const orderDetail = ref<any>(null)

const mockOrders: Record<number, any> = {
  1: { id: 1, orderNo: 'ORD202607160001', username: '张三', price: 29.9, paymentMethod: 'alipay', status: 'shipped', createTime: '2026-07-16 10:30:00', shipTime: '2026-07-16 10:30:05', product: { title: '考研英语高频词汇精讲（完整版）', type: 'PDF', subject: '英语' } },
  2: { id: 2, orderNo: 'ORD202607160002', username: '李四', price: 19.9, paymentMethod: 'alipay', status: 'shipped', createTime: '2026-07-16 11:20:00', shipTime: '2026-07-16 11:20:05', product: { title: '高等数学思维导图大全', type: 'PDF', subject: '数学' } },
  3: { id: 3, orderNo: 'ORD202607160003', username: '王五', price: 99.9, paymentMethod: 'alipay', status: 'shipped', createTime: '2026-07-16 14:45:00', shipTime: '2026-07-16 14:45:05', product: { title: '政治时政押题冲刺班', type: '视频', subject: '政治' } },
  4: { id: 4, orderNo: 'ORD202607160004', username: '赵六', price: 39.9, paymentMethod: 'alipay', status: 'pending', createTime: '2026-07-16 16:00:00', shipTime: '', product: { title: '数据结构与算法笔记', type: '笔记', subject: '专业课' } },
  5: { id: 5, orderNo: 'ORD202607150001', username: '钱七', price: 15.9, paymentMethod: 'alipay', status: 'shipped', createTime: '2026-07-15 09:15:00', shipTime: '2026-07-15 09:15:05', product: { title: '考研英语作文万能模板', type: 'PDF', subject: '英语' } },
  6: { id: 6, orderNo: 'ORD202607150002', username: '孙八', price: 25.9, paymentMethod: 'alipay', status: 'pending', createTime: '2026-07-15 15:30:00', shipTime: '', product: { title: '线性代数强化训练题集', type: 'PDF', subject: '数学' } },
  7: { id: 7, orderNo: 'ORD202607150003', username: '周九', price: 24.9, paymentMethod: 'alipay', status: 'shipped', createTime: '2026-07-15 18:00:00', shipTime: '2026-07-15 18:00:05', product: { title: '政治冲刺背诵手册', type: 'PDF', subject: '政治' } },
  8: { id: 8, orderNo: 'ORD202607140001', username: '吴十', price: 49.9, paymentMethod: 'alipay', status: 'shipped', createTime: '2026-07-14 10:00:00', shipTime: '2026-07-14 10:00:05', product: { title: '专业课历年真题解析', type: 'PDF', subject: '专业课' } }
}

const loadData = () => {
  const id = Number(route.params.id)
  orderDetail.value = mockOrders[id] || mockOrders[1]
}

const goBack = () => {
  router.push('/admin/orders')
}



const getStatusText = (status: string) => {
  const map: Record<string, string> = { 'pending': '待支付', 'paid': '已支付', 'shipped': '已发货' }
  return map[status] || status
}

const getStatusTagType = (status: string) => {
  const map: Record<string, string> = { 'pending': 'warning', 'paid': 'primary', 'shipped': 'success' }
  return map[status] || ''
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

const getSubjectTagType = (subject: string) => {
  const map: Record<string, string> = { '数学': 'primary', '英语': 'success', '政治': 'danger', '专业课': 'warning' }
  return map[subject] || ''
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.order-detail-container {
  padding: 24px;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.page-header {
  width: 100%;
  max-width: 600px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.detail-content {
  width: 100%;
  max-width: 600px;
}

.info-card {
  background: #fff;
  border-radius: 12px;
  margin-bottom: 16px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  
  .card-header {
    padding: 16px 20px;
    border-bottom: 1px solid #f1f5f9;
    
    .card-title {
      margin: 0;
      font-size: 16px;
      font-weight: 600;
      color: #1e293b;
    }
  }
  
  .card-body {
    padding: 16px 20px;
  }
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  
  &:not(:last-child) {
    border-bottom: 1px dashed #e2e8f0;
  }
  
  &.total {
    padding-top: 16px;
    margin-top: 8px;
    border-top: 1px solid #e2e8f0;
    border-bottom: none;
    
    .info-label {
      font-size: 16px;
      font-weight: 600;
      color: #1e293b;
    }
    
    .total-symbol {
      font-size: 18px;
      font-weight: 700;
      color: #ef4444;
    }
    
    .total-value {
      font-size: 28px;
      font-weight: 700;
      color: #ef4444;
      background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
    }
  }
  
  .info-label {
    color: #64748b;
    font-size: 14px;
  }
  
  .info-value {
    color: #1e293b;
    font-size: 14px;
    font-weight: 500;
    
    &.order-no {
      font-family: monospace;
      color: #64748b;
    }
  }
}

.product-info {
  display: flex;
  align-items: center;
  gap: 16px;
  
  .product-icon {
    width: 56px;
    height: 56px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 28px;
    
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
  
  .product-detail {
    flex: 1;
    
    .product-title {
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
      font-size: 18px;
      font-weight: 700;
      color: #ef4444;
    }
    
    .price-value {
      font-size: 28px;
      font-weight: 700;
      color: #ef4444;
      background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
    }
  }
}

.action-card {
  background: #fff;
  border-radius: 12px;
  margin-bottom: 16px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  
  .card-body {
    padding: 20px;
    display: flex;
    gap: 12px;
    align-items: center;
    flex-wrap: wrap;
  }
  
  :deep(.el-alert) {
    flex: 1;
    min-width: 200px;
    border-radius: 8px;
  }
}

@media (max-width: 768px) {
  .action-card .card-body {
    flex-direction: column;
    align-items: stretch;
    
    :deep(.el-alert) {
      min-width: auto;
    }
  }
}
</style>