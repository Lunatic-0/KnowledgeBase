<template>
  <div class="materials-container">
    <div class="page-header">
      <div class="header-content">
        <div class="header-decoration"></div>
        <div class="header-main">
          <div class="title-row">
            <span class="title-icon">📄</span>
            <h1>我的资料</h1>
            <span class="title-count">共 {{ total }} 篇</span>
          </div>
          <p class="subtitle">管理你的考研学习资料，高效备考</p>
        </div>
        <div class="header-action">
          <el-button type="primary" class="add-btn" @click="openCreateDialog">
            <el-icon><Plus /></el-icon> 新增资料
          </el-button>
        </div>
        <div class="header-decoration-right"></div>
      </div>
    </div>

    <div class="filter-bar">
      <div class="search-box">
        <el-icon class="search-icon"><Search /></el-icon>
        <el-input
          v-model="searchKeyword"
          placeholder="搜索资料标题..."
          clearable
          class="filter-input"
          @input="handleSearch"
        />
      </div>

      <el-select
        v-model="filterSubject"
        placeholder="全部科目"
        clearable
        multiple
        collapse-tags
        class="filter-select"
        @change="handleFilterChange"
      >
        <el-option label="数学" value="数学" />
        <el-option label="英语" value="英语" />
        <el-option label="政治" value="政治" />
        <el-option label="专业课" value="专业课" />
      </el-select>

      <el-select
        v-model="filterType"
        placeholder="全部类型"
        clearable
        multiple
        collapse-tags
        class="filter-select"
        @change="handleFilterChange"
      >
        <el-option label="笔记" value="笔记" />
        <el-option label="PDF" value="PDF" />
        <el-option label="视频" value="视频" />
        <el-option label="图片" value="图片" />
        <el-option label="链接" value="链接" />
      </el-select>

      <el-select
        v-model="filterTags"
        placeholder="全部标签"
        clearable
        multiple
        collapse-tags
        class="filter-select"
        @change="handleFilterChange"
      >
        <el-option
          v-for="tag in tagList"
          :key="tag.id"
          :label="tag.name"
          :value="tag.name"
        />
      </el-select>

      <el-select
        v-model="sortBy"
        placeholder="排序方式"
        class="filter-select sort-select"
        @change="handleFilterChange"
      >
        <el-option label="最新添加" value="createdAt_desc" />
        <el-option label="最早添加" value="createdAt_asc" />
        <el-option label="阅读进度" value="progress_desc" />
        <el-option label="最近阅读" value="lastReadAt_desc" />
      </el-select>
    </div>

    <div v-if="!loading && materialList.length === 0" class="empty-state">
      <div class="empty-icon">📁</div>
      <h3>暂无资料</h3>
      <p>点击右上角按钮添加你的第一份资料吧！</p>
    </div>

    <div v-else class="material-list">
      <div
        v-for="item in materialList"
        :key="item.id"
        class="material-card"
        @click="openDetailDialog(item)"
      >
        <div class="card-top">
          <div class="card-icon" :class="getTypeIconClass(item.type)">
            {{ getTypeIcon(item.type) }}
          </div>
          <div class="card-title-wrap">
            <div class="title-row-card">
              <h3 class="card-title">{{ item.title }}</h3>
              <el-tag v-if="item.isPinned" size="small" type="warning" class="pin-tag">置顶</el-tag>
            </div>
            <div class="card-meta">
              <el-tag :type="getTypeTagType(item.type)" size="small" class="type-tag">
                {{ item.type }}
              </el-tag>
              <el-tag :type="getSubjectTagType(item.subject)" size="small" class="subject-tag">
                {{ item.subject }}
              </el-tag>
            </div>
          </div>
          <div class="card-actions">
            <button
              class="collect-btn"
              :class="{ collected: item.isCollected }"
              @click.stop="toggleCollect(item)"
            >
              <el-icon><Star :style="{ fill: item.isCollected ? '#f59a23' : 'none' }" /></el-icon>
            </button>
          </div>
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

        <div class="progress-section" v-if="item.readProgress !== undefined">
          <div class="progress-header">
            <span class="progress-label">阅读进度</span>
            <span class="progress-value">{{ item.readProgress }}%</span>
          </div>
          <el-progress
            :percentage="item.readProgress || 0"
            :stroke-width="8"
            :show-text="false"
            class="progress-bar"
          />
        </div>

        <div class="card-footer">
          <span class="create-time">创建于 {{ formatDate(item.createdAt) }}</span>
          <div class="action-buttons">
            <button class="action-btn edit-btn" @click.stop="openEditDialog(item)">
              <el-icon><Edit /></el-icon> 编辑
            </button>
            <button class="action-btn delete-btn" @click.stop="handleDelete(item)">
              <el-icon><Delete /></el-icon> 删除
            </button>
          </div>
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

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="560px"
      destroy-on-close
      class="custom-dialog"
      @closed="resetForm"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="80px"
        class="form-content"
      >
        <el-form-item label="标题" prop="title">
          <el-input v-model="formData.title" placeholder="请输入资料标题" class="form-input" />
        </el-form-item>

        <el-form-item label="类型" prop="type">
          <el-select v-model="formData.type" placeholder="请选择类型" style="width: 100%" class="form-select">
            <el-option label="笔记" value="笔记" />
            <el-option label="PDF" value="PDF" />
            <el-option label="视频" value="视频" />
            <el-option label="图片" value="图片" />
            <el-option label="链接" value="链接" />
          </el-select>
        </el-form-item>

        <el-form-item label="科目" prop="subject">
          <el-select v-model="formData.subject" placeholder="请选择科目" style="width: 100%" class="form-select">
            <el-option label="数学" value="数学" />
            <el-option label="英语" value="英语" />
            <el-option label="政治" value="政治" />
            <el-option label="专业课" value="专业课" />
          </el-select>
        </el-form-item>

        <el-form-item label="标签">
          <div style="display: flex; gap: 12px; align-items: flex-start">
            <el-select
              v-model="formData.tags"
              multiple
              filterable
              allow-create
              default-first-option
              placeholder="选择或创建标签"
              style="flex: 1"
              class="form-select"
              :reserve-keyword="false"
              @change="handleTagChange"
            >
              <el-option
                v-for="tag in tagList"
                :key="tag.id"
                :label="tag.name"
                :value="tag.name"
              />
            </el-select>
            <el-button type="danger" text size="small" @click="openTagManagement">
              管理
            </el-button>
          </div>
          <div style="font-size: 12px; color: #94a3b8; margin-top: 4px">
            已选 {{ formData.tags.length }} 个标签
          </div>
        </el-form-item>

        <el-form-item label="内容摘要" prop="summary">
          <el-input
            v-model="formData.summary"
            type="textarea"
            :rows="3"
            placeholder="请输入内容摘要（可选）"
            class="form-input"
          />
        </el-form-item>

        <el-form-item label="资料链接" prop="linkUrl">
          <el-input v-model="formData.linkUrl" placeholder="请输入资料链接URL（可选）" class="form-input" />
        </el-form-item>

        <el-form-item label="文件上传" prop="file">
          <el-upload
            :auto-upload="false"
            :limit="1"
            :on-change="handleFileChange"
            :on-remove="handleFileRemove"
            class="upload-component"
          >
            <el-button type="primary" plain class="upload-btn">选择文件</el-button>
            <template #tip>
              <div style="font-size: 12px; color: #94a3b8">支持 PDF、图片、视频格式</div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button class="dialog-btn cancel-btn" @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" class="dialog-btn confirm-btn" :loading="submitLoading" @click="handleSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="tagDialogVisible" title="标签管理" width="480px" class="custom-dialog">
      <div class="tag-management">
        <div class="tag-add-section">
          <el-input
            v-model="newTagName"
            placeholder="输入新标签名称"
            class="tag-input"
            @keyup.enter="handleCreateTag"
          />
          <el-button type="primary" class="tag-add-btn" @click="handleCreateTag">
            创建标签
          </el-button>
        </div>
        <div class="tag-list-section">
          <h4>标签列表</h4>
          <div v-if="tagList.length === 0" class="empty-tags">暂无标签</div>
          <div v-else class="tag-items">
            <div
              v-for="tag in tagList"
              :key="tag.id"
              class="tag-item-wrap"
            >
              <el-tag type="info" class="tag-item">{{ tag.name }}</el-tag>
              <el-button
                type="danger"
                text
                size="small"
                @click="handleDeleteTag(tag)"
              >
                删除
              </el-button>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button class="dialog-btn cancel-btn" @click="tagDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="资料详情" width="520px" class="custom-dialog">
      <div v-if="detailData" class="detail-content">
        <div class="detail-row">
          <span class="detail-label">标题</span>
          <span class="detail-value">{{ detailData.title }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">类型</span>
          <el-tag :type="getTypeTagType(detailData.type)" size="small">{{ detailData.type }}</el-tag>
        </div>
        <div class="detail-row">
          <span class="detail-label">科目</span>
          <el-tag :type="getSubjectTagType(detailData.subject)" size="small">{{ detailData.subject }}</el-tag>
        </div>
        <div class="detail-row">
          <span class="detail-label">标签</span>
          <span v-if="detailData.tags && detailData.tags.length > 0">
            <el-tag v-for="tag in detailData.tags" :key="tag" size="small" type="info" class="detail-tag">
              {{ tag }}
            </el-tag>
          </span>
          <span v-else style="color: #94a3b8">无</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">摘要</span>
          <span class="detail-value">{{ detailData.summary || '无' }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">链接</span>
          <span v-if="detailData.linkUrl">
            <el-link :href="detailData.linkUrl" target="_blank" type="primary">{{ detailData.linkUrl }}</el-link>
          </span>
          <span v-else style="color: #94a3b8">无</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">阅读进度</span>
          <div class="detail-progress">
            <el-progress :percentage="detailData.readProgress || 0" :stroke-width="6" style="width: 180px" />
          </div>
        </div>
        <div class="detail-row">
          <span class="detail-label">收藏状态</span>
          <span>{{ detailData.isCollected ? '⭐ 已收藏' : '☆ 未收藏' }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">创建时间</span>
          <span>{{ formatDate(detailData.createdAt) }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">更新时间</span>
          <span>{{ formatDate(detailData.updatedAt) }}</span>
        </div>
      </div>

      <template #footer>
        <el-button class="dialog-btn cancel-btn" @click="detailVisible = false">关闭</el-button>
        <el-button type="primary" class="dialog-btn confirm-btn" @click="editFromDetail">编辑</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Materials" lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Star, Edit, Delete } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { getUserEmail } from '@/utils/auth'

const loading = ref(false)
const submitLoading = ref(false)
const materialList = ref<any[]>([])
const tagList = ref<any[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const searchKeyword = ref('')
const filterSubject = ref<string[]>([])
const filterType = ref<string[]>([])
const filterTags = ref<string[]>([])
const sortBy = ref('createdAt_desc')

const dialogVisible = ref(false)
const dialogTitle = ref('新增资料')
const isEdit = ref(false)
const editId = ref<number | null>(null)
const formRef = ref<any>()

const formData = reactive({
  title: '',
  type: '',
  subject: '',
  tags: [] as string[],
  summary: '',
  linkUrl: '',
  file: null as File | null
})

const formRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  subject: [{ required: true, message: '请选择科目', trigger: 'change' }]
}

const detailVisible = ref(false)
const detailData = ref<any>(null)

const tagDialogVisible = ref(false)
const newTagName = ref('')

const loadData = async () => {
  loading.value = true
  try {
    const userId = getUserEmail()
    const [tagRes, materialsRes] = await Promise.all([
      request({ url: '/api/tag/list', method: 'get' }),
      request({ 
        url: '/materials', 
        method: 'get',
        params: { userId }
      })
    ])
    tagList.value = tagRes.data || []
    materialList.value = materialsRes.data || []
    total.value = materialsRes.data?.length || 0
  } catch (error) {
    console.error('加载数据失败:', error)
    materialList.value = []
    tagList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const openTagManagement = () => {
  tagDialogVisible.value = true
}

const handleCreateTag = async () => {
  if (!newTagName.value.trim()) {
    ElMessage.warning('请输入标签名称')
    return
  }
  try {
    await request({
      url: '/api/tag/create',
      method: 'post',
      data: { name: newTagName.value.trim() }
    })
    ElMessage.success('标签创建成功')
    newTagName.value = ''
    loadData()
  } catch (error) {
    console.error('创建标签失败:', error)
  }
}

const handleDeleteTag = async (tag: any) => {
  ElMessageBox.confirm(`确定要删除标签「${tag.name}」吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await request({
        url: `/api/tag/delete/${tag.id}`,
        method: 'delete'
      })
      ElMessage.success('标签删除成功')
      loadData()
    } catch {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

const handleTagChange = () => {}

const handleSearch = () => {
  pageNum.value = 1
  loadData()
}

const handleFilterChange = () => {
  pageNum.value = 1
  loadData()
}

const openCreateDialog = () => {
  isEdit.value = false
  editId.value = null
  dialogTitle.value = '新增资料'
  resetForm()
  dialogVisible.value = true
}

const openEditDialog = (row: any) => {
  isEdit.value = true
  editId.value = row.id
  dialogTitle.value = '编辑资料'
  Object.assign(formData, {
    title: row.title,
    type: row.type,
    subject: row.subject,
    tags: row.tags || [],
    summary: row.summary || '',
    linkUrl: row.linkUrl || '',
    file: null
  })
  dialogVisible.value = true
}

const resetForm = () => {
  formData.title = ''
  formData.type = ''
  formData.subject = ''
  formData.tags = []
  formData.summary = ''
  formData.linkUrl = ''
  formData.file = null
  formRef.value?.clearValidate()
}

const handleFileChange = (file: any) => {
  formData.file = file.raw
}

const handleFileRemove = () => {
  formData.file = null
}

const handleSubmit = async () => {
  await formRef.value?.validate()
  submitLoading.value = true
  try {
    const userId = getUserEmail()
    const formDataWithUserId = { ...formData, userId }
    if (isEdit.value && editId.value) {
      await request({
        url: `/materials/${editId.value}`,
        method: 'put',
        data: formDataWithUserId
      })
      ElMessage.success('更新成功')
    } else {
      await request({
        url: '/materials',
        method: 'post',
        data: formDataWithUserId
      })
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitLoading.value = false
  }
}

const openDetailDialog = (row: any) => {
  detailData.value = row
  detailVisible.value = true
}

const editFromDetail = () => {
  detailVisible.value = false
  openEditDialog(detailData.value)
}

const toggleCollect = async (row: any) => {
  try {
    row.isCollected = !row.isCollected
    ElMessage.success(row.isCollected ? '已收藏' : '已取消收藏')
  } catch {
    ElMessage.error('操作失败')
  }
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定要删除「${row.title}」吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const operator = getUserEmail()
      await request({
        url: `/materials/${row.id}`,
        method: 'delete',
        params: { operator }
      })
      ElMessage.success('删除成功')
      loadData()
    } catch {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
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
.materials-container {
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

.header-action {
  position: relative;
  z-index: 1;
}

.add-btn {
  border-radius: 12px;
  font-weight: 600;
  padding: 10px 24px;
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: #fff;
  
  &:hover {
    background: rgba(255, 255, 255, 0.3);
    transform: translateY(-2px);
  }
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

.material-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
  gap: 20px;
}

.material-card {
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

.card-top {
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

.title-row-card {
  display: flex;
  align-items: center;
  gap: 8px;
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

.pin-tag {
  border-radius: 4px;
}

.card-meta {
  display: flex;
  gap: 8px;
}

.type-tag,
.subject-tag {
  border-radius: 6px;
}

.card-actions {
  display: flex;
  gap: 8px;
}

.collect-btn {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  border: 2px solid #e2e8f0;
  background: #fff;
  color: #94a3b8;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  
  &:hover {
    border-color: #f59a23;
    color: #f59a23;
  }
  
  &.collected {
    border-color: #f59a23;
    color: #f59a23;
    background: #fffbeb;
  }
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

.progress-section {
  margin-bottom: 16px;
}

.progress-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.progress-label {
  font-size: 13px;
  color: #64748b;
}

.progress-value {
  font-size: 14px;
  font-weight: 600;
  color: #667eea;
}

.progress-bar {
  :deep(.el-progress-bar__outer) {
    border-radius: 8px;
    background: #f1f5f9;
  }
  
  :deep(.el-progress-bar__inner) {
    border-radius: 8px;
    background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  }
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid #f1f5f9;
}

.create-time {
  font-size: 12px;
  color: #94a3b8;
}

.action-buttons {
  display: flex;
  gap: 8px;
}

.action-btn {
  padding: 6px 12px;
  border-radius: 8px;
  border: none;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 4px;
  
  &.edit-btn {
    background: #eff6ff;
    color: #3b82f6;
    
    &:hover {
      background: #dbeafe;
    }
  }
  
  &.delete-btn {
    background: #fef2f2;
    color: #ef4444;
    
    &:hover {
      background: #fee2e2;
    }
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

.custom-dialog {
  :deep(.el-dialog) {
    border-radius: 20px;
    overflow: hidden;
  }
  
  :deep(.el-dialog__header) {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    padding: 24px;
    
    .el-dialog__title {
      color: #fff;
      font-size: 18px;
      font-weight: 600;
    }
    
    .el-dialog__close {
      color: rgba(255, 255, 255, 0.8);
      
      &:hover {
        color: #fff;
      }
    }
  }
  
  :deep(.el-dialog__body) {
    padding: 24px;
  }
  
  :deep(.el-dialog__footer) {
    padding: 16px 24px 24px;
    border-top: 1px solid #f1f5f9;
  }
}

.form-content {
  .form-input {
    :deep(.el-input__wrapper) {
      border-radius: 10px;
    }
  }
  
  .form-select {
    :deep(.el-select__wrapper) {
      border-radius: 10px;
    }
  }
}

.upload-component {
  :deep(.el-upload) {
    .upload-btn {
      border-radius: 10px;
    }
  }
}

.tag-management {
  .tag-add-section {
    display: flex;
    gap: 12px;
    margin-bottom: 24px;
    
    .tag-input {
      flex: 1;
      
      :deep(.el-input__wrapper) {
        border-radius: 10px;
      }
    }
    
    .tag-add-btn {
      border-radius: 10px;
    }
  }
  
  .tag-list-section {
    h4 {
      margin: 0 0 16px 0;
      font-size: 14px;
      font-weight: 600;
      color: #1e293b;
    }
    
    .empty-tags {
      text-align: center;
      color: #94a3b8;
      padding: 20px;
    }
    
    .tag-items {
      display: flex;
      flex-wrap: wrap;
      gap: 12px;
      
      .tag-item-wrap {
        display: flex;
        align-items: center;
        gap: 8px;
        
        .tag-item {
          border-radius: 6px;
        }
      }
    }
  }
}

.dialog-btn {
  border-radius: 10px;
  padding: 10px 24px;
  
  &.cancel-btn {
    border: 1px solid #e2e8f0;
    color: #64748b;
  }
  
  &.confirm-btn {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border: none;
  }
}

.detail-content {
  .detail-row {
    display: flex;
    padding: 12px 0;
    border-bottom: 1px solid #f1f5f9;
    
    &:last-child {
      border-bottom: none;
    }
    
    .detail-label {
      width: 80px;
      flex-shrink: 0;
      color: #94a3b8;
      font-size: 14px;
    }
    
    .detail-value {
      word-break: break-all;
      color: #1e293b;
      font-size: 14px;
    }
    
    .detail-tag {
      margin-right: 6px;
      border-radius: 4px;
    }
    
    .detail-progress {
      flex: 1;
    }
  }
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-5px); }
}

@media (max-width: 768px) {
  .materials-container {
    padding: 16px;
  }
  
  .header-content {
    padding: 24px 20px;
    flex-direction: column;
    gap: 20px;
    text-align: center;
  }
  
  .header-main h1 {
    font-size: 24px;
  }
  
  .material-list {
    grid-template-columns: 1fr;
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
