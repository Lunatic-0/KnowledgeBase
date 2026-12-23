<template>
  <div class="users-container">
    <div class="page-header">
      <div class="header-left">
        <h2 class="page-title">用户管理</h2>
        <p class="page-desc">管理平台注册用户，查看用户信息和资料收藏情况</p>
      </div>
    </div>

    <div class="stats-cards">
      <div class="stat-card">
        <div class="stat-icon total">👥</div>
        <div class="stat-content">
          <div class="stat-value">{{ users.length }}</div>
          <div class="stat-label">总用户数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon active">✅</div>
        <div class="stat-content">
          <div class="stat-value">{{ activeCount }}</div>
          <div class="stat-label">活跃用户</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon purchases">🛒</div>
        <div class="stat-content">
          <div class="stat-value">{{ purchaseCount }}</div>
          <div class="stat-label">已购用户</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon avg">📊</div>
        <div class="stat-content">
          <div class="stat-value">{{ avgPurchases }}</div>
          <div class="stat-label">人均购买</div>
        </div>
      </div>
    </div>

    <div class="search-section">
      <div class="search-box">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索用户名"
          clearable
          class="search-input"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
      </div>
      <div class="filter-box">
        <el-select v-model="statusFilter" placeholder="用户状态" clearable>
          <el-option label="全部" value="" />
          <el-option label="活跃" value="active" />
          <el-option label="普通" value="normal" />
        </el-select>
      </div>
    </div>

    <div class="users-table-wrapper">
      <el-table :data="filteredUsers" class="users-table" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="用户信息" min-width="180">
          <template #default="{ row }">
            <div class="user-info">
              <div class="user-avatar">{{ row.avatar }}</div>
              <div class="user-detail">
                <div class="user-name">{{ row.username }}</div>
                <div class="user-status">
                  <el-tag size="small" :type="row.status === 'active' ? 'success' : 'info'">
                    {{ row.status === 'active' ? '活跃' : '普通' }}
                  </el-tag>
                </div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="180" />
        <el-table-column label="注册时间" width="160">
          <template #default="{ row }">
            <span>{{ row.registerTime }}</span>
          </template>
        </el-table-column>
        <el-table-column label="购买数量" width="100">
          <template #default="{ row }">
            <span class="purchase-count">{{ row.purchaseCount }} 件</span>
          </template>
        </el-table-column>
        <el-table-column label="收藏数量" width="100">
          <template #default="{ row }">
            <span class="favorite-count">{{ row.favoriteCount }} 个</span>
          </template>
        </el-table-column>
        <el-table-column label="最近登录" width="160">
          <template #default="{ row }">
            <span>{{ row.lastLoginTime }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button size="small" @click="viewDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="10"
          :total="filteredUsers.length"
          layout="total, prev, pager, next"
          class="pagination"
        />
      </div>
    </div>

    <el-dialog
      v-model="detailDialogVisible"
      title="用户详情"
      width="500px"
      class="detail-dialog"
      :close-on-click-modal="false"
    >
      <div v-if="selectedUser" class="detail-content">
        <div class="detail-header">
          <div class="detail-avatar">{{ selectedUser.avatar }}</div>
          <div class="detail-info">
            <div class="detail-name">{{ selectedUser.username }}</div>
            <div class="detail-tags">
              <el-tag :type="selectedUser.status === 'active' ? 'success' : 'info'">
                {{ selectedUser.status === 'active' ? '活跃用户' : '普通用户' }}
              </el-tag>
            </div>
          </div>
        </div>
        
        <div class="detail-section">
          <h4 class="section-title">📧 基本信息</h4>
          <div class="section-content">
            <div class="info-row">
              <span class="info-label">邮箱</span>
              <span class="info-value">{{ selectedUser.email }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">注册时间</span>
              <span class="info-value">{{ selectedUser.registerTime }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">最近登录</span>
              <span class="info-value">{{ selectedUser.lastLoginTime }}</span>
            </div>
          </div>
        </div>
        
        <div class="detail-section">
          <h4 class="section-title">📊 用户数据</h4>
          <div class="section-content">
            <div class="info-row">
              <span class="info-label">购买数量</span>
              <span class="info-value"><strong>{{ selectedUser.purchaseCount }}</strong> 件</span>
            </div>
            <div class="info-row">
              <span class="info-label">收藏数量</span>
              <span class="info-value"><strong>{{ selectedUser.favoriteCount }}</strong> 个</span>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'

const users = ref<any[]>([])
const searchKeyword = ref('')
const statusFilter = ref('')
const currentPage = ref(1)
const detailDialogVisible = ref(false)
const selectedUser = ref<any>(null)

const mockUsers = [
  { id: 1, username: '张三', email: 'zhangsan@example.com', avatar: '👨‍🎓', status: 'active', registerTime: '2026-01-15 10:30:00', lastLoginTime: '2026-07-16 09:45:00', purchaseCount: 8, favoriteCount: 12 },
  { id: 2, username: '李四', email: 'lisi@example.com', avatar: '👩‍🎓', status: 'active', registerTime: '2026-02-20 14:20:00', lastLoginTime: '2026-07-15 16:30:00', purchaseCount: 5, favoriteCount: 8 },
  { id: 3, username: '王五', email: 'wangwu@example.com', avatar: '👨‍💼', status: 'normal', registerTime: '2026-03-10 09:15:00', lastLoginTime: '2026-07-10 11:20:00', purchaseCount: 3, favoriteCount: 5 },
  { id: 4, username: '赵六', email: 'zhaoliu@example.com', avatar: '👩‍💼', status: 'active', registerTime: '2026-04-05 15:40:00', lastLoginTime: '2026-07-16 10:00:00', purchaseCount: 12, favoriteCount: 15 },
  { id: 5, username: '钱七', email: 'qianqi@example.com', avatar: '👨‍🎒', status: 'normal', registerTime: '2026-05-18 11:00:00', lastLoginTime: '2026-07-08 14:30:00', purchaseCount: 2, favoriteCount: 3 },
  { id: 6, username: '孙八', email: 'sunba@example.com', avatar: '👩‍🎒', status: 'active', registerTime: '2026-06-01 08:30:00', lastLoginTime: '2026-07-16 08:15:00', purchaseCount: 7, favoriteCount: 10 },
  { id: 7, username: '周九', email: 'zhoujiu@example.com', avatar: '👨‍💻', status: 'normal', registerTime: '2026-06-15 16:20:00', lastLoginTime: '2026-07-12 13:45:00', purchaseCount: 4, favoriteCount: 6 },
  { id: 8, username: '吴十', email: 'wushi@example.com', avatar: '👩‍💻', status: 'active', registerTime: '2026-07-01 10:00:00', lastLoginTime: '2026-07-16 11:30:00', purchaseCount: 6, favoriteCount: 9 },
  { id: 9, username: '郑十一', email: 'zheng11@example.com', avatar: '🧑‍🎓', status: 'normal', registerTime: '2026-07-10 14:00:00', lastLoginTime: '2026-07-14 10:20:00', purchaseCount: 1, favoriteCount: 2 },
  { id: 10, username: '王小明', email: 'wangxm@example.com', avatar: '👨‍🎓', status: 'active', registerTime: '2026-07-15 09:30:00', lastLoginTime: '2026-07-16 12:00:00', purchaseCount: 0, favoriteCount: 4 },
  { id: 11, username: '李小红', email: 'lixh@example.com', avatar: '👩‍🎓', status: 'normal', registerTime: '2026-07-15 15:20:00', lastLoginTime: '2026-07-15 15:30:00', purchaseCount: 0, favoriteCount: 1 },
  { id: 12, username: '张小华', email: 'zhangxh@example.com', avatar: '👨‍🎒', status: 'active', registerTime: '2026-07-16 08:00:00', lastLoginTime: '2026-07-16 08:10:00', purchaseCount: 3, favoriteCount: 5 }
]

const loadData = () => {
  users.value = mockUsers
}

const filteredUsers = computed(() => {
  return users.value.filter(user => {
    const matchKeyword = !searchKeyword.value || user.username.toLowerCase().includes(searchKeyword.value.toLowerCase())
    const matchStatus = !statusFilter.value || user.status === statusFilter.value
    return matchKeyword && matchStatus
  })
})

const activeCount = computed(() => {
  return users.value.filter(u => u.status === 'active').length
})

const purchaseCount = computed(() => {
  return users.value.filter(u => u.purchaseCount > 0).length
})

const avgPurchases = computed(() => {
  const total = users.value.reduce((sum, u) => sum + u.purchaseCount, 0)
  return (total / users.value.length).toFixed(1)
})

const viewDetail = (row: any) => {
  selectedUser.value = row
  detailDialogVisible.value = true
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.users-container {
  padding: 0;
}

.page-header {
  margin-bottom: 24px;
  
  .page-title {
    font-size: 24px;
    font-weight: 700;
    color: #1e293b;
    margin: 0 0 8px 0;
  }
  
  .page-desc {
    font-size: 14px;
    color: #64748b;
    margin: 0;
  }
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
  
  @media (max-width: 768px) {
    grid-template-columns: repeat(2, 1fr);
  }
  
  @media (max-width: 480px) {
    grid-template-columns: 1fr;
  }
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
    &.active {
      background: linear-gradient(135deg, #dcfce7 0%, #bbf7d0 100%);
    }
    &.purchases {
      background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
    }
    &.avg {
      background: linear-gradient(135deg, #e9d5ff 0%, #d8b4fe 100%);
    }
  }
  
  .stat-content {
    .stat-value {
      font-size: 24px;
      font-weight: 700;
      color: #1e293b;
    }
    
    .stat-label {
      font-size: 13px;
      color: #64748b;
    }
  }
}

.search-section {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
  flex-wrap: wrap;
  
  .search-box {
    flex: 1;
    min-width: 200px;
    
    .search-input {
      width: 100%;
    }
  }
  
  .filter-box {
    :deep(.el-select) {
      min-width: 150px;
    }
  }
}

.users-table-wrapper {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.users-table {
  :deep(.el-table__header) {
    th {
      background: #f8fafc;
      font-weight: 600;
      color: #475569;
    }
  }
  
  :deep(.el-table__body) {
    tr:hover {
      background: #f8fafc;
    }
  }
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  
  .user-avatar {
    width: 44px;
    height: 44px;
    border-radius: 50%;
    background: linear-gradient(135deg, #e2e8f0 0%, #cbd5e1 100%);
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 22px;
  }
  
  .user-detail {
    .user-name {
      font-size: 14px;
      font-weight: 600;
      color: #1e293b;
      margin-bottom: 4px;
    }
    
    .user-status {
      display: flex;
      gap: 4px;
    }
  }
}

.purchase-count {
  color: #f97316;
  font-weight: 600;
}

.favorite-count {
  color: #8b5cf6;
  font-weight: 600;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.detail-dialog {
  :deep(.el-dialog__body) {
    padding: 20px;
  }
}

.detail-content {
  .detail-header {
    display: flex;
    align-items: center;
    gap: 16px;
    padding-bottom: 20px;
    border-bottom: 1px solid #f1f5f9;
    margin-bottom: 20px;
    
    .detail-avatar {
      width: 64px;
      height: 64px;
      border-radius: 50%;
      background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 32px;
    }
    
    .detail-info {
      .detail-name {
        font-size: 18px;
        font-weight: 600;
        color: #1e293b;
        margin-bottom: 8px;
      }
      
      .detail-tags {
        display: flex;
        gap: 8px;
      }
    }
  }
  
  .detail-section {
    margin-bottom: 20px;
    
    .section-title {
      font-size: 14px;
      font-weight: 600;
      color: #1e293b;
      margin-bottom: 12px;
    }
    
    .section-content {
      .info-row {
        display: flex;
        justify-content: space-between;
        padding: 8px 0;
        
        &:not(:last-child) {
          border-bottom: 1px dashed #e2e8f0;
        }
        
        .info-label {
          color: #64748b;
          font-size: 14px;
        }
        
        .info-value {
          color: #1e293b;
          font-size: 14px;
          font-weight: 500;
        }
      }
    }
  }
}
</style>