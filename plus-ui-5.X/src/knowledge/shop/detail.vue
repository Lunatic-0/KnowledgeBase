<template>
  <div class="detail-container" v-loading="loading">
    <div class="page-header">
      <div class="header-content">
        <div class="header-decoration"></div>
        <div class="header-main">
          <div class="title-row">
            <el-button link class="back-btn" @click="goBack">
              <el-icon><ArrowLeft /></el-icon>
            </el-button>
            <span class="title-icon">📖</span>
            <h1>商品详情</h1>
          </div>
          <p class="subtitle">查看资料详情，立即购买</p>
        </div>
        <div class="header-decoration-right"></div>
      </div>
    </div>

    <div v-if="product" class="detail-main">
      <div class="detail-left">
        <div class="product-image-card">
          <div class="image-wrapper" :class="getTypeIconClass(product.type)">
            <span class="file-icon">{{ getTypeIcon(product.type) }}</span>
          </div>
          <div v-if="product.isHot" class="badge hot">🔥 热门</div>
          <div v-if="product.isNew" class="badge new">✨ 新品</div>
        </div>
      </div>

      <div class="detail-right">
        <div class="info-card">
          <h1 class="detail-title">{{ product.title }}</h1>
          
          <div class="detail-meta">
            <el-tag :type="getTypeTagType(product.type)" class="type-tag">
              {{ product.type }}
            </el-tag>
            <el-tag :type="getSubjectTagType(product.subject)" class="subject-tag">
              {{ product.subject }}
            </el-tag>
            <span class="meta-sales">已售 {{ product.salesCount }}</span>
          </div>

          <div class="detail-price">
            <span class="price-symbol">¥</span>
            <span class="price-value">{{ product.price }}</span>
          </div>

          <div class="detail-desc">
            <h4>商品简介</h4>
            <p>{{ product.description || '暂无简介' }}</p>
          </div>

          <div v-if="product.trialUrl" class="detail-trial">
            <el-button type="primary" plain @click="openTrial">
              <el-icon><View /></el-icon> 试读/预览
            </el-button>
          </div>

          <div class="detail-actions">
            <el-button
              type="primary"
              size="large"
              class="buy-btn"
              @click="goToCheckout"
            >
              <el-icon><ShoppingCart /></el-icon> 立即购买 ¥{{ product.price }}
            </el-button>
          </div>
        </div>

        <div class="detail-tip-card">
          <el-alert type="info" :closable="false">
            购买成功后，资料将自动导入你的知识库
          </el-alert>
        </div>
      </div>
    </div>

    <el-dialog
      v-model="trialDialogVisible"
      title="试读预览"
      width="720px"
      class="trial-dialog"
      :close-on-click-modal="false"
    >
      <div class="trial-content">
        <div class="trial-header">
          <div class="trial-icon">📖</div>
          <div class="trial-title">{{ product?.title }}</div>
        </div>
        <div class="trial-body">
          <div class="trial-section">
            <h4 class="section-title">📋 资料简介</h4>
            <p>{{ product?.description || '暂无简介' }}</p>
          </div>
          <div class="trial-section">
            <h4 class="section-title">📝 试读内容</h4>
            <div class="trial-preview">
              <div class="preview-header">
                <span class="preview-icon">📄</span>
                <span>第一章 核心词汇概览</span>
              </div>
              <div class="preview-content">
                <p>考研英语词汇是英语学习的基础，掌握高频词汇对于阅读理解、完形填空、翻译和写作都至关重要。</p>
                <p>本资料精选考研英语大纲要求的核心词汇，按照字母顺序排列，每个单词配有音标、词性、中文释义和例句。</p>
                <p>通过例句学习词汇的用法，能够更好地理解词汇在语境中的含义，提高运用能力。</p>
                <div class="preview-highlight">
                  <p><strong>💡 学习技巧：</strong>建议每天背诵50-100个单词，结合例句进行记忆，效果更佳。</p>
                </div>
              </div>
            </div>
          </div>
          <div class="trial-section">
            <h4 class="section-title">📌 资料亮点</h4>
            <ul class="feature-list">
              <li>✨ 涵盖考研英语大纲全部高频词汇</li>
              <li>📚 配有丰富例句，加深理解</li>
              <li>🧠 记忆技巧分享，高效记忆</li>
              <li>📈 难度分级，循序渐进</li>
            </ul>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="trialDialogVisible = false">关闭预览</el-button>
        <el-button type="primary" @click="goToCheckout">立即购买 ¥{{ product?.price }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="ShopDetail" lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, View, ShoppingCart } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const product = ref<any>(null)

const mockProduct = {
  id: 1,
  title: '考研英语高频词汇精讲（完整版）',
  type: 'PDF',
  subject: '英语',
  price: 29.9,
  salesCount: 156,
  description: '涵盖考研英语大纲全部高频词汇，配有例句和记忆技巧，帮助你在最短时间内掌握核心词汇。',
  trialUrl: '/trial/english-vocab.pdf',
  coverUrl: '',
  isHot: true,
  isNew: false
}

const loadData = async () => {
  const id = Number(route.params.id)
  if (!id) {
    ElMessage.error('商品不存在')
    router.push('/shop')
    return
  }

  loading.value = true
  try {
    await new Promise(resolve => setTimeout(resolve, 300))
    product.value = { ...mockProduct, id }
  } finally {
    loading.value = false
  }
}

const goToCheckout = () => {
  router.push(`/shop/checkout?id=${product.value.id}`)
}

const trialDialogVisible = ref(false)

const openTrial = () => {
  trialDialogVisible.value = true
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

const getSubjectTagType = (subject: string) => {
  const map: Record<string, string> = { '数学': 'primary', '英语': 'success', '政治': 'danger', '专业课': 'warning' }
  return map[subject] || ''
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.detail-container {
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

.detail-main {
  display: flex;
  gap: 32px;
  max-width: 1200px;
  margin: 0 auto;
}

.detail-left {
  flex: 0 0 400px;
}

.product-image-card {
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  position: relative;
}

.image-wrapper {
  width: 100%;
  height: 350px;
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
  font-size: 80px;
}

.badge {
  position: absolute;
  top: 16px;
  padding: 6px 14px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  color: #fff;
  
  &.hot {
    right: 16px;
    background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  }
  
  &.new {
    left: 16px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  }
}

.detail-right {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.info-card {
  background: #fff;
  border-radius: 16px;
  padding: 32px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
}

.detail-title {
  font-size: 24px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 16px 0;
  line-height: 1.4;
}

.detail-meta {
  display: flex;
  gap: 10px;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
  
  .meta-sales {
    font-size: 13px;
    color: #94a3b8;
  }
}

.type-tag,
.subject-tag {
  border-radius: 8px;
}

.detail-price {
  padding: 20px;
  background: linear-gradient(135deg, #fef2f2 0%, #fee2e2 100%);
  border-radius: 12px;
  margin-bottom: 20px;
  display: flex;
  align-items: baseline;
  
  .price-symbol {
    font-size: 20px;
    font-weight: 700;
    color: #ef4444;
  }
  
  .price-value {
    font-size: 40px;
    font-weight: 700;
    color: #ef4444;
    background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
  }
}

.detail-desc {
  margin-bottom: 20px;
  
  h4 {
    margin: 0 0 12px 0;
    font-size: 15px;
    font-weight: 600;
    color: #334155;
  }
  
  p {
    margin: 0;
    color: #64748b;
    line-height: 1.8;
    font-size: 14px;
  }
}

.detail-trial {
  margin-bottom: 20px;
}

.detail-actions {
  padding-top: 20px;
  border-top: 1px solid #f1f5f9;
}

.buy-btn {
  width: 100%;
  height: 48px;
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

.detail-tip-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
}

.trial-dialog {
  :deep(.el-dialog__header) {
    border-bottom: 1px solid #f1f5f9;
    padding: 20px 24px;
  }
  
  :deep(.el-dialog__title) {
    font-size: 18px;
    font-weight: 600;
    color: #1e293b;
  }
  
  :deep(.el-dialog__body) {
    padding: 24px;
  }
  
  :deep(.el-dialog__footer) {
    border-top: 1px solid #f1f5f9;
    padding: 16px 24px;
  }
  
  :deep(.el-button--primary) {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border: none;
    border-radius: 8px;
  }
}

.trial-content {
  .trial-header {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 16px;
    background: linear-gradient(135deg, #f0f5ff 0%, #f5f0ff 100%);
    border-radius: 12px;
    margin-bottom: 20px;
    
    .trial-icon {
      font-size: 32px;
    }
    
    .trial-title {
      font-size: 16px;
      font-weight: 600;
      color: #1e293b;
    }
  }
  
  .trial-body {
    .trial-section {
      margin-bottom: 20px;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .section-title {
        font-size: 15px;
        font-weight: 600;
        color: #334155;
        margin: 0 0 12px 0;
      }
      
      p {
        margin: 0;
        color: #64748b;
        line-height: 1.8;
        font-size: 14px;
      }
    }
    
    .trial-preview {
      background: #f8fafc;
      border-radius: 12px;
      padding: 16px;
      
      .preview-header {
        display: flex;
        align-items: center;
        gap: 8px;
        padding-bottom: 12px;
        border-bottom: 1px dashed #cbd5e1;
        margin-bottom: 12px;
        
        .preview-icon {
          font-size: 18px;
        }
        
        span:last-child {
          font-size: 14px;
          font-weight: 600;
          color: #334155;
        }
      }
      
      .preview-content {
        p {
          margin: 0 0 8px 0;
          
          &:last-child {
            margin-bottom: 0;
          }
        }
        
        .preview-highlight {
          margin-top: 12px;
          padding: 12px;
          background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
          border-radius: 8px;
          border-left: 4px solid #f59e0b;
          
          p {
            margin: 0;
            color: #92400e;
            font-size: 13px;
          }
        }
      }
    }
    
    .feature-list {
      margin: 0;
      padding-left: 20px;
      list-style: none;
      
      li {
        position: relative;
        padding: 6px 0;
        color: #64748b;
        font-size: 14px;
      }
    }
  }
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-5px); }
}

@media (max-width: 768px) {
  .detail-container {
    padding: 16px;
  }
  
  .header-content {
    padding: 20px 24px;
  }
  
  .detail-main {
    flex-direction: column;
    gap: 20px;
  }
  
  .detail-left {
    flex: none;
    width: 100%;
  }
  
  .image-wrapper {
    height: 280px;
  }
  
  .detail-title {
    font-size: 20px;
  }
  
  .detail-price {
    padding: 16px;
    
    .price-value {
      font-size: 32px;
    }
  }
  
  .info-card {
    padding: 24px;
  }
}
</style>