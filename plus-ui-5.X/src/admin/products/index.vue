<template>
  <div class="products-container">
    <div class="page-header">
      <div class="header-left">
        <h2>商品管理</h2>
        <p>管理商城商品，支持上架、下架、编辑等操作</p>
      </div>
      <div class="header-right">
        <el-button type="primary" class="add-btn" @click="openAddDialog">
          <el-icon><Plus /></el-icon> 新增商品
        </el-button>
      </div>
    </div>

    <div class="stats-row">
      <div class="stat-card">
        <div class="stat-icon total">📦</div>
        <div class="stat-info">
          <span class="stat-value">{{ productList.length }}</span>
          <span class="stat-label">全部商品</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon online">✅</div>
        <div class="stat-info">
          <span class="stat-value">{{ onlineCount }}</span>
          <span class="stat-label">已上架</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon offline">❌</div>
        <div class="stat-info">
          <span class="stat-value">{{ offlineCount }}</span>
          <span class="stat-label">已下架</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon hot">🔥</div>
        <div class="stat-info">
          <span class="stat-value">{{ hotCount }}</span>
          <span class="stat-label">热门商品</span>
        </div>
      </div>
    </div>

    <div class="filter-bar">
      <div class="search-box">
        <el-icon class="search-icon"><Search /></el-icon>
        <el-input
          v-model="searchKeyword"
          placeholder="搜索商品名称..."
          clearable
          class="filter-input"
          @input="loadData"
        />
      </div>

      <el-select
        v-model="filterCategory"
        placeholder="全部分类"
        clearable
        class="filter-select"
        @change="loadData"
      >
        <el-option label="全部分类" value="" />
        <el-option label="PDF" value="PDF" />
        <el-option label="视频" value="视频" />
        <el-option label="笔记" value="笔记" />
      </el-select>

      <el-select
        v-model="filterStatus"
        placeholder="状态筛选"
        class="filter-select"
        @change="loadData"
      >
        <el-option label="全部状态" value="" />
        <el-option label="已上架" value="online" />
        <el-option label="已下架" value="offline" />
      </el-select>
    </div>

    <el-table :data="filteredProducts" class="products-table" border>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="商品信息" min-width="200">
        <template #default="{ row }">
          <div class="product-info">
            <div class="product-icon" :class="getTypeIconClass(row.type)">
              {{ getTypeIcon(row.type) }}
            </div>
            <div class="product-detail">
              <div class="product-title">{{ row.title }}</div>
              <div class="product-tags">
                <el-tag size="small" :type="getTypeTagType(row.type)">{{ row.type }}</el-tag>
                <el-tag size="small" :type="getSubjectTagType(row.subject)">{{ row.subject }}</el-tag>
                <el-tag v-if="row.isHot" size="small" type="danger">🔥 热门</el-tag>
                <el-tag v-if="row.hasTrial" size="small" type="success">📖 试读</el-tag>
              </div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="price" label="价格" width="100">
        <template #default="{ row }">
          <span class="price">¥{{ row.price }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="salesCount" label="销量" width="80" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'online' ? 'success' : 'danger'" size="small">
            {{ row.status === 'online' ? '已上架' : '已下架' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button size="small" @click="openEditDialog(row)">编辑</el-button>
          <el-button
            v-if="row.status === 'online'"
            size="small"
            type="danger"
            @click="handleOffline(row)"
          >
            下架
          </el-button>
          <el-button
            v-else
            size="small"
            type="success"
            @click="handleOnline(row)"
          >
            上架
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrapper" v-if="filteredProducts.length > pageSize">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="filteredProducts.length"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑商品' : '新增商品'"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form :model="form" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="商品名称" prop="title">
          <el-input v-model="form.title" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="商品类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择类型">
            <el-option label="PDF" value="PDF" />
            <el-option label="视频" value="视频" />
            <el-option label="笔记" value="笔记" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属科目" prop="subject">
          <el-select v-model="form.subject" placeholder="请选择科目">
            <el-option label="数学" value="数学" />
            <el-option label="英语" value="英语" />
            <el-option label="政治" value="政治" />
            <el-option label="专业课" value="专业课" />
          </el-select>
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="form.price" :min="0" :step="0.1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="商品描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入商品描述" />
        </el-form-item>
        <el-form-item>
          <el-checkbox v-model="form.isHot">🔥 热门商品</el-checkbox>
          <el-checkbox v-model="form.hasTrial">📖 允许试读</el-checkbox>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          {{ isEdit ? '保存修改' : '上架商品' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, reactive } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'

const searchKeyword = ref('')
const filterCategory = ref('')
const filterStatus = ref('')
const pageNum = ref(1)
const pageSize = ref(10)

const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref<FormInstance>()

const form = reactive({
  id: 0,
  title: '',
  type: '',
  subject: '',
  price: 0,
  salesCount: 0,
  description: '',
  isHot: false,
  hasTrial: false,
  status: 'online'
})

const formRules: FormRules = {
  title: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择商品类型', trigger: 'change' }],
  subject: [{ required: true, message: '请选择所属科目', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }]
}

const mockProducts = [
  { id: 1, title: '考研英语高频词汇精讲（完整版）', type: 'PDF', subject: '英语', price: 29.9, salesCount: 156, status: 'online', isHot: true, hasTrial: true },
  { id: 2, title: '高等数学思维导图大全', type: 'PDF', subject: '数学', price: 19.9, salesCount: 89, status: 'online', isHot: false, hasTrial: true },
  { id: 3, title: '政治时政押题冲刺班', type: '视频', subject: '政治', price: 99.9, salesCount: 234, status: 'online', isHot: true, hasTrial: false },
  { id: 4, title: '数据结构与算法笔记', type: '笔记', subject: '专业课', price: 39.9, salesCount: 45, status: 'offline', isHot: false, hasTrial: false },
  { id: 5, title: '考研英语作文万能模板', type: 'PDF', subject: '英语', price: 15.9, salesCount: 312, status: 'online', isHot: true, hasTrial: true },
  { id: 6, title: '线性代数强化训练题集', type: 'PDF', subject: '数学', price: 25.9, salesCount: 67, status: 'online', isHot: false, hasTrial: true },
  { id: 7, title: '政治冲刺背诵手册', type: 'PDF', subject: '政治', price: 24.9, salesCount: 189, status: 'online', isHot: false, hasTrial: false },
  { id: 8, title: '专业课历年真题解析', type: 'PDF', subject: '专业课', price: 49.9, salesCount: 56, status: 'offline', isHot: false, hasTrial: true }
]

const productList = ref([...mockProducts])

const filteredProducts = computed(() => {
  let list = [...productList.value]
  if (searchKeyword.value) {
    list = list.filter(item => item.title.includes(searchKeyword.value))
  }
  if (filterCategory.value) {
    list = list.filter(item => item.type === filterCategory.value)
  }
  if (filterStatus.value) {
    list = list.filter(item => item.status === filterStatus.value)
  }
  return list
})

const onlineCount = computed(() => productList.value.filter(item => item.status === 'online').length)
const offlineCount = computed(() => productList.value.filter(item => item.status === 'offline').length)
const hotCount = computed(() => productList.value.filter(item => item.isHot).length)

const loadData = () => {
  pageNum.value = 1
}

const openAddDialog = () => {
  isEdit.value = false
  Object.assign(form, {
    id: 0,
    title: '',
    type: '',
    subject: '',
    price: 0,
    description: '',
    isHot: false,
    hasTrial: false,
    status: 'online'
  })
  dialogVisible.value = true
}

const openEditDialog = (row: any) => {
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    submitting.value = true
    try {
      await new Promise(resolve => setTimeout(resolve, 500))
      
      if (isEdit.value) {
        const index = productList.value.findIndex(item => item.id === form.id)
        if (index > -1) {
          productList.value[index] = { ...form }
        }
        ElMessage.success('修改成功')
      } else {
        const newId = Math.max(...productList.value.map(item => item.id)) + 1
        productList.value.unshift({ ...form, id: newId, salesCount: 0 })
        ElMessage.success('上架成功')
      }
      
      dialogVisible.value = false
    } finally {
      submitting.value = false
    }
  })
}

const handleOnline = (row: any) => {
  ElMessageBox.confirm('确定要上架该商品吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).then(async () => {
    const index = productList.value.findIndex(item => item.id === row.id)
    if (index > -1) {
      productList.value[index].status = 'online'
      ElMessage.success('上架成功')
    }
  }).catch(() => {})
}

const handleOffline = (row: any) => {
  ElMessageBox.confirm('确定要下架该商品吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).then(async () => {
    const index = productList.value.findIndex(item => item.id === row.id)
    if (index > -1) {
      productList.value[index].status = 'offline'
      ElMessage.success('下架成功')
    }
  }).catch(() => {})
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
</script>

<style lang="scss" scoped>
.products-container {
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
  
  .add-btn {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border: none;
    border-radius: 8px;
    
    :deep(.el-button__text) {
      display: flex;
      align-items: center;
      gap: 6px;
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
    
    &.online {
      background: linear-gradient(135deg, #dcfce7 0%, #bbf7d0 100%);
    }
    
    &.offline {
      background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
    }
    
    &.hot {
      background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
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

.products-table {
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

.product-info {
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
    
    .product-tags {
      display: flex;
      gap: 6px;
      flex-wrap: wrap;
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
  
  .products-table {
    :deep(.el-table) {
      font-size: 12px;
    }
  }
}
</style>