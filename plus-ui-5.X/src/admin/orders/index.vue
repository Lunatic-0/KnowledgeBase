<template>
  <div class="orders-container">
    <div class="page-header">
      <div class="header-left">
        <h2>订单管理</h2>
        <p>查看订单汇总，管理订单状态</p>
      </div>
    </div>

    <div class="stats-row">
      <div class="stat-card">
        <div class="stat-icon total">📋</div>
        <div class="stat-info">
          <span class="stat-value">{{ orderList.length }}</span>
          <span class="stat-label">全部订单</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon pending">⏳</div>
        <div class="stat-info">
          <span class="stat-value">{{ pendingCount }}</span>
          <span class="stat-label">待支付</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon paid">✅</div>
        <div class="stat-info">
          <span class="stat-value">{{ paidCount }}</span>
          <span class="stat-label">已支付</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon shipped">📦</div>
        <div class="stat-info">
          <span class="stat-value">{{ shippedCount }}</span>
          <span class="stat-label">已发货</span>
        </div>
      </div>
    </div>

    <div class="filter-bar">
      <div class="search-box">
        <el-icon class="search-icon"><Search /></el-icon>
        <el-input
          v-model="searchKeyword"
          placeholder="搜索订单号或商品名称..."
          clearable
          class="filter-input"
          @input="loadData"
        />
      </div>

      <el-select
        v-model="filterStatus"
        placeholder="状态筛选"
        class="filter-select"
        @change="loadData"
      >
        <el-option label="全部状态" value="" />
        <el-option label="待支付" value="pending" />
        <el-option label="已支付" value="paid" />
        <el-option label="已发货" value="shipped" />
      </el-select>


    </div>

    <el-table :data="filteredOrders" class="orders-table" border>
      <el-table-column prop="orderNo" label="订单号" min-width="160">
        <template #default="{ row }">
          <span class="order-no">{{ row.orderNo }}</span>
        </template>
      </el-table-column>
      <el-table-column label="商品信息" min-width="200">
        <template #default="{ row }">
          <div class="order-product">
            <div class="product-icon" :class="getTypeIconClass(row.product.type)">
              {{ getTypeIcon(row.product.type) }}
            </div>
            <div class="product-detail">
              <div class="product-title">{{ row.product.title }}</div>
              <div class="product-meta">
                <el-tag size="small" :type="getTypeTagType(row.product.type)">{{ row.product.type }}</el-tag>
              </div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="username" label="购买用户" width="120" />
      <el-table-column prop="price" label="订单金额" width="100">
        <template #default="{ row }">
          <span class="price">¥{{ row.price }}</span>
        </template>
      </el-table-column>

      <el-table-column label="订单状态" width="120">
        <template #default="{ row }">
          <el-tag :type="getStatusTagType(row.status)" size="small">
            {{ getStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="下单时间" width="160" />
      <el-table-column label="操作" width="80">
        <template #default="{ row }">
          <el-button size="small" @click="goToDetail(row.id)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrapper" v-if="filteredOrders.length > pageSize">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="filteredOrders.length"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'

const router = useRouter()

const searchKeyword = ref('')
const filterStatus = ref('')
const pageNum = ref(1)
const pageSize = ref(10)

const mockOrders = [
  { id: 1, orderNo: 'ORD202607160001', username: '张三', price: 29.9, paymentMethod: 'alipay', status: 'shipped', createTime: '2026-07-16 10:30:00', shipTime: '2026-07-16 10:30:05', product: { title: '考研英语高频词汇精讲（完整版）', type: 'PDF', subject: '英语' } },
  { id: 2, orderNo: 'ORD202607160002', username: '李四', price: 19.9, paymentMethod: 'alipay', status: 'shipped', createTime: '2026-07-16 11:20:00', shipTime: '2026-07-16 11:20:05', product: { title: '高等数学思维导图大全', type: 'PDF', subject: '数学' } },
  { id: 3, orderNo: 'ORD202607160003', username: '王五', price: 99.9, paymentMethod: 'alipay', status: 'shipped', createTime: '2026-07-16 14:45:00', shipTime: '2026-07-16 14:45:05', product: { title: '政治时政押题冲刺班', type: '视频', subject: '政治' } },
  { id: 4, orderNo: 'ORD202607160004', username: '赵六', price: 39.9, paymentMethod: 'alipay', status: 'pending', createTime: '2026-07-16 16:00:00', shipTime: '', product: { title: '数据结构与算法笔记', type: '笔记', subject: '专业课' } },
  { id: 5, orderNo: 'ORD202607150001', username: '钱七', price: 15.9, paymentMethod: 'alipay', status: 'shipped', createTime: '2026-07-15 09:15:00', shipTime: '2026-07-15 09:15:05', product: { title: '考研英语作文万能模板', type: 'PDF', subject: '英语' } },
  { id: 6, orderNo: 'ORD202607150002', username: '孙八', price: 25.9, paymentMethod: 'alipay', status: 'pending', createTime: '2026-07-15 15:30:00', shipTime: '', product: { title: '线性代数强化训练题集', type: 'PDF', subject: '数学' } },
  { id: 7, orderNo: 'ORD202607150003', username: '周九', price: 24.9, paymentMethod: 'alipay', status: 'shipped', createTime: '2026-07-15 18:00:00', shipTime: '2026-07-15 18:00:05', product: { title: '政治冲刺背诵手册', type: 'PDF', subject: '政治' } },
  { id: 8, orderNo: 'ORD202607140001', username: '吴十', price: 49.9, paymentMethod: 'alipay', status: 'shipped', createTime: '2026-07-14 10:00:00', shipTime: '2026-07-14 10:00:05', product: { title: '专业课历年真题解析', type: 'PDF', subject: '专业课' } }
]

const orderList = ref([...mockOrders])

const filteredOrders = computed(() => {
  let list = [...orderList.value]
  if (searchKeyword.value) {
    list = list.filter(item => 
      item.orderNo.includes(searchKeyword.value) || 
      item.product.title.includes(searchKeyword.value)
    )
  }
  if (filterStatus.value) {
    list = list.filter(item => item.status === filterStatus.value)
  }
  return list
})

const pendingCount = computed(() => orderList.value.filter(item => item.status === 'pending').length)
const paidCount = computed(() => orderList.value.filter(item => item.status === 'paid').length)
const shippedCount = computed(() => orderList.value.filter(item => item.status === 'shipped').length)

const loadData = () => {
  pageNum.value = 1
}

const goToDetail = (id: number) => {
  router.push(`/admin/orders/detail/${id}`)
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
</script>

<style lang="scss" scoped>
.orders-container {
  padding: 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  
  .header-left {
    h2 {
      margin: 0 0 4px 0;
      font-size: 24px;
      font-weight: 700;
      color: #1e293b;
    }
    
    p {
      margin: 0;
      font-size: 14px;
      color: #94a3b8;
    }
  }
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  
  .stat-icon {
    width: 48px;
    height: 48px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 24px;
    
    &.total {
      background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
    }
    
    &.pending {
      background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
    }
    
    &.paid {
      background: linear-gradient(135deg, #dcfce7 0%, #bbf7d0 100%);
    }
    
    &.shipped {
      background: linear-gradient(135deg, #cffafe 0%, #a5f3fc 100%);
    }
  }
  
  .stat-info {
    display: flex;
    flex-direction: column;
    
    .stat-value {
      font-size: 24px;
      font-weight: 700;
      color: #1e293b;
    }
    
    .stat-label {
      font-size: 13px;
      color: #94a3b8;
    }
  }
}

.filter-bar {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
  align-items: center;
}

.search-box {
  position: relative;
  flex: 1;
  max-width: 300px;
  
  .search-icon {
    position: absolute;
    left: 12px;
    top: 50%;
    transform: translateY(-50%);
    color: #94a3b8;
  }
}

.filter-input {
  padding-left: 36px;
  
  :deep(.el-input__wrapper) {
    border-radius: 8px;
  }
}

.filter-select {
  width: 160px;
  
  :deep(.el-select__wrapper) {
    border-radius: 8px;
  }
}

.orders-table {
  background: #fff;
  border-radius: 12px;
  
  :deep(.el-table__header-wrapper) {
    th {
      background: #f8fafc;
      color: #64748b;
      font-weight: 600;
    }
  }
  
  :deep(.el-table__body-wrapper) {
    tr:hover {
      background: #f8fafc;
    }
  }
}

.order-no {
  font-size: 13px;
  color: #64748b;
  font-family: monospace;
}

.order-product {
  display: flex;
  gap: 12px;
  align-items: flex-start;
  
  .product-icon {
    width: 40px;
    height: 40px;
    border-radius: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 20px;
    flex-shrink: 0;
    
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
      font-size: 14px;
      font-weight: 600;
      color: #1e293b;
      margin-bottom: 6px;
    }
    
    .product-meta {
      display: flex;
      gap: 6px;
    }
  }
}

.price {
  font-size: 16px;
  font-weight: 700;
  color: #ef4444;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

@media (max-width: 768px) {
  .stats-row {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .filter-bar {
    flex-direction: column;
    align-items: stretch;
    
    .search-box {
      max-width: 100%;
    }
  }
  
  .orders-table {
    :deep(.el-table) {
      font-size: 12px;
    }
  }
}
</style>