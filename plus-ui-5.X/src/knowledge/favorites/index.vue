<template>
  <div class="favorites-container">
    <div class="page-header">
      <div class="header-content">
        <div class="header-decoration"></div>
        <div class="header-main">
          <div class="title-row">
            <span class="title-icon">⭐</span>
            <h1>我的收藏</h1>
            <span class="title-count">共 {{ total }} 篇</span>
          </div>
          <p class="subtitle">收藏你喜欢的考研资料，随时查阅</p>
        </div>
        <div class="header-decoration-right"></div>
      </div>
    </div>

    <div class="filter-bar">
      <div class="search-box">
        <el-icon class="search-icon"><Search /></el-icon>
        <el-input
          v-model="searchKeyword"
          placeholder="搜索收藏资料..."
          clearable
          class="filter-input"
          @input="loadData"
        />
      </div>

      <el-select
        v-model="filterType"
        placeholder="全部分类"
        clearable
        class="filter-select"
        @change="loadData"
      >
        <el-option label="全部" value="" />
        <el-option label="PDF" value="PDF" />
        <el-option label="视频" value="视频" />
        <el-option label="链接" value="链接" />
        <el-option label="笔记" value="笔记" />
        <el-option label="图片" value="图片" />
      </el-select>

      <el-select
        v-model="filterSubject"
        placeholder="全部科目"
        clearable
        class="filter-select"
        @change="loadData"
      >
        <el-option label="全部" value="" />
        <el-option label="数学" value="数学" />
        <el-option label="英语" value="英语" />
        <el-option label="政治" value="政治" />
        <el-option label="专业课" value="专业课" />
      </el-select>
    </div>

    <div v-if="!loading && favoriteList.length === 0" class="empty-state">
      <div class="empty-icon">📭</div>
      <h3>暂无收藏资料</h3>
      <p>快去收藏一些考研资料吧！</p>
    </div>

    <div v-else class="favorite-list">
      <div
        v-for="item in favoriteList"
        :key="item.id"
        class="favorite-card"
        @click="goToDetail(item)"
      >
        <div class="card-header">
          <div class="card-icon" :class="getTypeIconClass(item.type)">
            {{ getTypeIcon(item.type) }}
          </div>
          <div class="card-title-wrap">
            <h3 class="card-title">{{ item.title }}</h3>
            <div class="card-meta">
              <el-tag :type="getTypeTagType(item.type)" size="small" class="type-tag">
                {{ item.type }}
              </el-tag>
              <el-tag :type="getSubjectTagType(item.subject)" size="small" class="subject-tag">
                {{ item.subject }}
              </el-tag>
            </div>
          </div>
          <button class="uncollect-btn" @click.stop="handleUncollect(item)">
            <el-icon><Delete /></el-icon>
          </button>
        </div>

        <div class="card-tags" v-if="item.tags && item.tags.length > 0">
          <el-tag
            v-for="tag in item.tags"
            :key="tag"
            size="small"
            type="info"
            class="tag-item"
          >
            {{ tag }}
          </el-tag>
        </div>

        <div class="card-footer">
          <span class="collect-time">收藏于 {{ formatDate(item.collectedAt || item.createdAt) }}</span>
          <span class="arrow-icon">→</span>
        </div>
      </div>
    </div>

    <div class="pagination-wrapper" v-if="total > pageSize">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        class="pagination"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>
  </div>
</template>

<script setup name="Favorites" lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Delete } from '@element-plus/icons-vue'

const router = useRouter()

const loading = ref(false)
const favoriteList = ref<any[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const searchKeyword = ref('')
const filterType = ref('')
const filterSubject = ref('')

const mockFavorites = [
  { id: 1, title: '考研英语高频词汇精讲', type: 'PDF', subject: '英语', tags: ['必背', '真题'], summary: '高频词汇汇总', linkUrl: 'https://example.com/1', readProgress: 80, isCollected: true, createdAt: '2026-07-10 10:00', collectedAt: '2026-07-10 10:00' },
  { id: 3, title: '政治冲刺背诵手册', type: 'PDF', subject: '政治', tags: ['二刷'], summary: '', linkUrl: 'https://example.com/3', readProgress: 100, isCollected: true, createdAt: '2026-07-05 08:30', collectedAt: '2026-07-05 08:30' },
  { id: 4, title: '高等数学公式大全', type: '笔记', subject: '数学', tags: ['必背'], summary: '考研数学核心公式', linkUrl: '', readProgress: 45, isCollected: true, createdAt: '2026-07-08 14:20', collectedAt: '2026-07-08 14:20' },
  { id: 5, title: '考研英语真题解析2025', type: 'PDF', subject: '英语', tags: ['真题', '解析'], summary: '历年真题详细解析', linkUrl: '', readProgress: 30, isCollected: true, createdAt: '2026-07-12 09:00', collectedAt: '2026-07-12 09:00' }
]

const loadData = async () => {
  loading.value = true
  try {
    await new Promise(resolve => setTimeout(resolve, 300))
    let list = [...mockFavorites]
    if (searchKeyword.value) {
      list = list.filter(item => item.title.includes(searchKeyword.value))
    }
    if (filterType.value) {
      list = list.filter(item => item.type === filterType.value)
    }
    if (filterSubject.value) {
      list = list.filter(item => item.subject === filterSubject.value)
    }
    favoriteList.value = list
    total.value = list.length
  } finally {
    loading.value = false
  }
}

const handleUncollect = (row: any) => {
  ElMessageBox.confirm(`确定取消收藏「${row.title}」吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await new Promise(resolve => setTimeout(resolve, 300))
      ElMessage.success('已取消收藏')
      loadData()
    } catch {
      ElMessage.error('操作失败')
    }
  }).catch(() => {})
}

const goToDetail = (row: any) => {
  ElMessage.info('跳转到资料详情：' + row.title)
}

const getTypeIcon = (type: string) => {
  const map: Record<string, string> = { '笔记': '📝', 'PDF': '📄', '视频': '🎬', '图片': '🖼️', '链接': '🔗' }
  return map[type] || '📄'
}

const getTypeIconClass = (type: string) => {
  const map: Record<string, string> = { '笔记': 'icon-green', 'PDF': 'icon-blue', '视频': 'icon-orange', '图片': 'icon-purple', '链接': 'icon-gray' }
  return map[type] || 'icon-gray'
}

const getTypeTagType = (type: string) => {
  const map: Record<string, string> = { '笔记': 'success', 'PDF': 'primary', '视频': 'warning', '图片': 'info', '链接': '' }
  return map[type] || ''
}

const getSubjectTagType = (subject: string) => {
  const map: Record<string, string> = { '数学': 'primary', '英语': 'success', '政治': 'danger', '专业课': 'warning' }
  return map[subject] || ''
}

const formatDate = (date: string) => {
  return date || '-'
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.favorites-container {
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

.favorite-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(360px, 1fr));
  gap: 20px;
}

.favorite-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.04);
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
  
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
    transform: translateY(-4px);
    box-shadow: 0 8px 32px rgba(102, 126, 234, 0.15);
    
    &::before {
      opacity: 1;
    }
  }
}

.card-header {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  margin-bottom: 16px;
}

.card-icon {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  flex-shrink: 0;
  
  &.icon-blue {
    background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
  }
  &.icon-green {
    background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  }
  &.icon-orange {
    background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
  }
  &.icon-purple {
    background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
  }
  &.icon-gray {
    background: linear-gradient(135deg, #64748b 0%, #475569 100%);
  }
}

.card-title-wrap {
  flex: 1;
  min-width: 0;
}

.card-title {
  margin: 0 0 8px 0;
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-meta {
  display: flex;
  gap: 8px;
}

.type-tag,
.subject-tag {
  border-radius: 6px;
}

.card-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 16px;
}

.tag-item {
  border-radius: 4px;
  background: #f1f5f9;
  border: none;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid #f1f5f9;
}

.collect-time {
  font-size: 12px;
  color: #94a3b8;
}

.arrow-icon {
  font-size: 14px;
  color: #cbd5e1;
  transition: all 0.3s ease;
}

.favorite-card:hover .arrow-icon {
  color: #667eea;
  transform: translateX(4px);
}

.uncollect-btn {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  border: none;
  background: #fef2f2;
  color: #ef4444;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  opacity: 0;
  
  &:hover {
    background: #ef4444;
    color: #fff;
  }
}

.favorite-card:hover .uncollect-btn {
  opacity: 1;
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
  .favorites-container {
    padding: 16px;
  }
  
  .header-content {
    padding: 24px 20px;
  }
  
  .header-main h1 {
    font-size: 24px;
  }
  
  .favorite-list {
    grid-template-columns: 1fr;
  }
  
  .filter-bar {
    flex-direction: column;
    align-items: stretch;
    
    .search-box {
      max-width: 100%;
    }
  }
}
</style>
