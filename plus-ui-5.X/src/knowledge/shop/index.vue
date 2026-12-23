<template>
  <div class="shop-container">
    <div class="page-header">
      <div class="header-content">
        <div class="header-decoration"></div>
        <div class="header-main">
          <div class="title-row">
            <span class="title-icon">🏪</span>
            <h1>资料商城</h1>
            <span class="title-count">共 {{ total }} 件商品</span>
          </div>
          <p class="subtitle">精选考研资料，助你一战成硕</p>
        </div>
        <div class="header-decoration-right"></div>
      </div>
    </div>

    <div class="filter-bar">
      <div class="search-box">
        <el-icon class="search-icon"><Search /></el-icon>
        <el-input
          v-model="searchKeyword"
          placeholder="搜索资料..."
          clearable
          class="filter-input"
          @input="loadData"
        />
      </div>

      <el-select
        v-model="filterSubject"
        placeholder="全部科目"
        clearable
        class="filter-select"
        @change="loadData"
      >
        <el-option label="全部科目" value="" />
        <el-option label="数学" value="数学" />
        <el-option label="英语" value="英语" />
        <el-option label="政治" value="政治" />
        <el-option label="专业课" value="专业课" />
      </el-select>

      <el-select
        v-model="filterType"
        placeholder="全部类型"
        clearable
        class="filter-select"
        @change="loadData"
      >
        <el-option label="全部类型" value="" />
        <el-option label="PDF" value="PDF" />
        <el-option label="视频" value="视频" />
        <el-option label="笔记" value="笔记" />
      </el-select>

      <el-select
        v-model="sortBy"
        placeholder="排序方式"
        class="filter-select sort-select"
        @change="loadData"
      >
        <el-option label="综合排序" value="default" />
        <el-option label="价格低到高" value="price_asc" />
        <el-option label="价格高到低" value="price_desc" />
        <el-option label="销量最高" value="sales_desc" />
        <el-option label="最新上架" value="newest" />
      </el-select>
    </div>

    <div v-if="!loading && productList.length === 0" class="empty-state">
      <div class="empty-icon">🛒</div>
      <h3>暂无商品</h3>
      <p>商城正在筹备中，敬请期待！</p>
    </div>

    <div v-else class="product-grid">
      <div
        v-for="item in productList"
        :key="item.id"
        class="product-card"
        @click="goToDetail(item.id)"
      >
        <div class="card-top">
          <div class="product-image">
            <div class="image-content" :class="getTypeIconClass(item.type)">
              <span class="file-icon">{{ getTypeIcon(item.type) }}</span>
            </div>
            <div v-if="item.isHot" class="badge hot">🔥 热门</div>
            <div v-if="item.isNew" class="badge new">✨ 新品</div>
          </div>
        </div>

        <div class="card-body">
          <div class="product-title">{{ item.title }}</div>
          <div class="product-meta">
            <el-tag :type="getTypeTagType(item.type)" size="small" class="type-tag">
              {{ item.type }}
            </el-tag>
            <el-tag :type="getSubjectTagType(item.subject)" size="small" class="subject-tag">
              {{ item.subject }}
            </el-tag>
          </div>
          <div class="product-footer">
            <div class="price-section">
              <span class="product-price">¥{{ item.price }}</span>
            </div>
            <div class="sales-section">
              <span class="product-sales">已售 {{ item.salesCount }}</span>
            </div>
          </div>
          <button class="buy-btn" @click.stop="goToCheckout(item.id)">
            <el-icon><ShoppingCart /></el-icon> 购买
          </button>
        </div>
      </div>
    </div>

    <div class="pagination-wrapper" v-if="total > pageSize">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[12, 24, 48]"
        layout="total, sizes, prev, pager, next"
        class="pagination"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>
  </div>
</template>

<script setup name="Shop" lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, ShoppingCart } from '@element-plus/icons-vue'

const router = useRouter()

const loading = ref(false)
const productList = ref<any[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(12)

const searchKeyword = ref('')
const filterSubject = ref('')
const filterType = ref('')
const sortBy = ref('default')

const mockProducts = [
  { id: 1, title: '考研英语高频词汇精讲（完整版）', type: 'PDF', subject: '英语', price: 29.9, salesCount: 156, isHot: true, isNew: false, coverUrl: '' },
  { id: 2, title: '高等数学思维导图大全', type: 'PDF', subject: '数学', price: 19.9, salesCount: 89, isHot: false, isNew: true, coverUrl: '' },
  { id: 3, title: '政治时政押题冲刺班', type: '视频', subject: '政治', price: 99.9, salesCount: 234, isHot: true, isNew: false, coverUrl: '' },
  { id: 4, title: '数据结构与算法笔记', type: '笔记', subject: '专业课', price: 39.9, salesCount: 45, isHot: false, isNew: false, coverUrl: '' },
  { id: 5, title: '考研英语作文万能模板', type: 'PDF', subject: '英语', price: 15.9, salesCount: 312, isHot: true, isNew: false, coverUrl: '' },
  { id: 6, title: '线性代数强化训练题集', type: 'PDF', subject: '数学', price: 25.9, salesCount: 67, isHot: false, isNew: true, coverUrl: '' },
  { id: 7, title: '政治冲刺背诵手册', type: 'PDF', subject: '政治', price: 24.9, salesCount: 189, isHot: false, isNew: false, coverUrl: '' },
  { id: 8, title: '专业课历年真题解析', type: 'PDF', subject: '专业课', price: 49.9, salesCount: 56, isHot: false, isNew: true, coverUrl: '' }
]

const loadData = async () => {
  loading.value = true
  try {
    await new Promise(resolve => setTimeout(resolve, 300))
    let list = [...mockProducts]
    if (searchKeyword.value) {
      list = list.filter(item => item.title.includes(searchKeyword.value))
    }
    if (filterSubject.value) {
      list = list.filter(item => item.subject === filterSubject.value)
    }
    if (filterType.value) {
      list = list.filter(item => item.type === filterType.value)
    }
    if (sortBy.value === 'price_asc') list.sort((a, b) => a.price - b.price)
    if (sortBy.value === 'price_desc') list.sort((a, b) => b.price - a.price)
    if (sortBy.value === 'sales_desc') list.sort((a, b) => b.salesCount - a.salesCount)
    productList.value = list
    total.value = list.length
  } finally {
    loading.value = false
  }
}

const goToDetail = (id: number) => {
  router.push(`/shop/detail/${id}`)
}

const goToCheckout = (id: number) => {
  router.push(`/shop/checkout?id=${id}`)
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
.shop-container {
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
  padding: 32px 40px;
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

.title-icon {
  font-size: 28px;
  animation: float 3s ease-in-out infinite;
}

.header-main h1 {
  margin: 0;
  font-size: 28px;
  font-weight: 700;
  color: #fff;
  letter-spacing: 1px;
}

.title-count {
  background: rgba(255, 255, 255, 0.2);
  color: #fff;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 500;
}

.subtitle {
  margin: 0;
  color: rgba(255, 255, 255, 0.8);
  font-size: 14px;
}

.filter-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  margin-bottom: 28px;
  align-items: center;
}

.search-box {
  position: relative;
  flex: 1;
  max-width: 300px;
}

.search-icon {
  position: absolute;
  left: 16px;
  top: 50%;
  transform: translateY(-50%);
  color: #94a3b8;
  font-size: 16px;
  z-index: 1;
}

.filter-input {
  border-radius: 12px;
  padding-left: 44px;
  
  :deep(.el-input__wrapper) {
    border-radius: 12px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
    border: none;
    
    &:hover {
      box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
    }
    
    &.is-focus {
      box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.15);
    }
  }
}

.filter-select {
  border-radius: 12px;
  
  :deep(.el-select__wrapper) {
    border-radius: 12px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
    border: none;
    
    &:hover {
      box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
    }
    
    &.is-focus {
      box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.15);
    }
  }
}

.sort-select {
  margin-left: auto;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  background: #fff;
  border-radius: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.04);
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.empty-state h3 {
  margin: 0 0 8px 0;
  font-size: 18px;
  color: #1e293b;
}

.empty-state p {
  margin: 0;
  color: #94a3b8;
  font-size: 14px;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.product-card {
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 4px;
    background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
    opacity: 0;
    transition: opacity 0.3s ease;
  }
  
  &:hover {
    transform: translateY(-6px);
    box-shadow: 0 12px 40px rgba(102, 126, 234, 0.15);
    
    &::before {
      opacity: 1;
    }
    
    .buy-btn {
      opacity: 1;
      transform: translateY(0);
    }
  }
}

.card-top {
  position: relative;
}

.product-image {
  position: relative;
  height: 180px;
  overflow: hidden;
}

.image-content {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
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

.file-icon {
  font-size: 56px;
}

.badge {
  position: absolute;
  top: 12px;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  color: #fff;
  
  &.hot {
    right: 12px;
    background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  }
  
  &.new {
    left: 12px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  }
}

.card-body {
  padding: 20px;
  position: relative;
}

.product-title {
  font-size: 15px;
  font-weight: 600;
  color: #1e293b;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  margin-bottom: 12px;
  line-height: 1.4;
}

.product-meta {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.type-tag,
.subject-tag {
  border-radius: 6px;
}

.product-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.price-section {
  .product-price {
    font-size: 22px;
    font-weight: 700;
    color: #ef4444;
    background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
  }
}

.sales-section {
  .product-sales {
    font-size: 13px;
    color: #94a3b8;
  }
}

.buy-btn {
  position: absolute;
  bottom: 20px;
  right: 20px;
  padding: 8px 16px;
  border-radius: 20px;
  border: none;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 6px;
  transition: all 0.3s ease;
  opacity: 0;
  transform: translateY(10px);
  
  &:hover {
    transform: scale(1.05);
    box-shadow: 0 4px 16px rgba(102, 126, 234, 0.3);
  }
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}

.pagination {
  :deep(.el-pagination) {
    display: flex;
    align-items: center;
    gap: 8px;
  }
  
  :deep(.el-pager li) {
    border-radius: 8px;
    margin: 0 2px;
    
    &:hover {
      background: rgba(102, 126, 234, 0.1);
      color: #667eea;
    }
    
    &.active {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: #fff;
    }
  }
  
  :deep(.el-pagination__sizes) {
    .el-input__wrapper {
      border-radius: 8px;
    }
  }
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-5px); }
}

@media (max-width: 768px) {
  .shop-container {
    padding: 16px;
  }
  
  .header-content {
    padding: 24px 20px;
  }
  
  .header-main h1 {
    font-size: 24px;
  }
  
  .product-grid {
    grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
    gap: 16px;
  }
  
  .filter-bar {
    flex-direction: column;
    align-items: stretch;
    
    .search-box {
      max-width: 100%;
    }
    
    .sort-select {
      margin-left: 0;
    }
  }
}
</style>
