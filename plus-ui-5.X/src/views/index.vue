<template>
  <div class="dashboard-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-bg"></div>
      <div class="header-content">
        <div class="header-decoration">
          <span class="deco-icon">✨</span>
        </div>
        <div class="header-text">
          <h2>📚 我的考研知识库</h2>
          <span class="sub-title">每一次整理，都在靠近目标</span>
        </div>
        <div class="header-decoration-right">
          <span class="deco-icon">🌟</span>
        </div>
      </div>
    </div>

    <!-- ===== 第一行：统计卡片（4个） ===== -->
    <el-row :gutter="20" class="stat-row">
      <!-- 1. 考研倒计时 -->
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card countdown-card" @click="goToMaterials">
          <div class="stat-icon-wrap">
            <div class="stat-icon countdown-icon">
              <span class="icon-emoji">⏰</span>
            </div>
          </div>
          <div class="stat-info">
            <div class="stat-number">{{ countdownDays }}</div>
            <div class="stat-label">距离考研</div>
          </div>
          <div class="stat-shine"></div>
        </el-card>
      </el-col>

      <!-- 2. 连续打卡 -->
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card streak-card" @click="handleCheckIn">
          <div class="stat-icon-wrap">
            <div class="stat-icon streak-icon">
              <span class="icon-emoji">🔥</span>
            </div>
          </div>
          <div class="stat-info">
            <div class="stat-number">{{ streakDays }}</div>
            <div class="stat-label">连续打卡</div>
          </div>
          <div class="stat-shine"></div>
        </el-card>
      </el-col>

      <!-- 3. 资料总数 -->
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card materials-card" @click="goToMaterials">
          <div class="stat-icon-wrap">
            <div class="stat-icon materials-icon">
              <span class="icon-emoji">📚</span>
            </div>
          </div>
          <div class="stat-info">
            <div class="stat-number">{{ totalMaterials }}</div>
            <div class="stat-label">共整理资料</div>
          </div>
          <div class="stat-shine"></div>
        </el-card>
      </el-col>

      <!-- 4. 今日打卡状态（点击打卡） -->
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card checkin-card" @click="handleCheckIn">
          <div class="stat-icon-wrap">
            <div class="stat-icon checkin-icon" :class="{ 'checked': todayChecked }">
              <span class="icon-emoji">{{ todayChecked ? '✅' : '📝' }}</span>
            </div>
          </div>
          <div class="stat-info">
            <div class="stat-number">{{ todayChecked ? '已打卡' : '未打卡' }}</div>
            <div class="stat-label">{{ todayChecked ? '明天继续加油' : '点击打卡' }}</div>
          </div>
          <div class="stat-shine"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- ===== 第二行：打卡日历 + 最近使用 ===== -->
    <el-row :gutter="20" class="middle-row">
      <!-- 打卡日历 -->
      <el-col :xs="24" :md="16">
        <el-card class="calendar-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">📅 打卡日历</span>
              <div class="card-nav">
                <el-button size="small" class="nav-btn" @click="prevMonth">‹</el-button>
                <span class="month-label">{{ currentMonthLabel }}</span>
                <el-button size="small" class="nav-btn" @click="nextMonth">›</el-button>
              </div>
            </div>
          </template>
          <div class="calendar-grid">
            <div class="calendar-week">
              <span v-for="day in weekDays" :key="day" class="week-day">{{ day }}</span>
            </div>
            <div class="calendar-days">
              <div
                v-for="day in calendarDays"
                :key="day.date"
                class="calendar-day"
                :class="{
                  'other-month': !day.isCurrentMonth,
                  'checked': day.checked,
                  'today': day.isToday
                }"
              >
                {{ day.day }}
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 最近使用 -->
      <el-col :xs="24" :md="8">
        <el-card class="recent-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">📌 最近使用</span>
            </div>
          </template>
          <div v-if="recentMaterial" class="recent-content" @click="goToMaterialDetail(recentMaterial.id)">
            <div class="recent-icon-wrap">
              <span class="recent-icon">📄</span>
            </div>
            <div class="recent-info">
              <div class="recent-title">{{ recentMaterial.title }}</div>
              <div class="recent-meta">
                <el-tag size="small" :type="typeTagType(recentMaterial.type)" class="type-tag">
                  {{ recentMaterial.type }}
                </el-tag>
                <span class="recent-time">{{ recentMaterial.updatedAt }}</span>
              </div>
            </div>
            <div class="recent-arrow">
              <el-button type="primary" size="small" class="continue-btn">继续阅读 →</el-button>
            </div>
          </div>
          <div v-else class="recent-empty">
            <span class="empty-icon">📖</span>
            <span class="empty-text">暂无阅读记录</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- ===== 第三行：快捷入口（四个卡片按钮） ===== -->
    <el-row :gutter="20" class="quick-row">
      <el-col :xs="12" :sm="6" v-for="item in quickLinks" :key="item.path">
        <div class="quick-card" @click="goTo(item.path)">
          <div class="quick-icon-wrap">
            <div class="quick-icon" :style="{ background: item.bgGradient }">
              <span class="icon-emoji">{{ item.icon }}</span>
            </div>
          </div>
          <div class="quick-content">
            <div class="quick-label">{{ item.label }}</div>
            <div class="quick-desc">{{ item.desc }}</div>
          </div>
          <div class="quick-arrow">→</div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const router = useRouter()

// ========== 1. 考研倒计时（纯前端计算） ==========
const countdownDays = computed(() => {
  const now = new Date()
  const year = now.getFullYear()
  // 每年12月第3个周六
  const target = new Date(year, 11, 1)
  let saturdays = 0
  while (saturdays < 3) {
    if (target.getDay() === 6) saturdays++
    if (saturdays < 3) target.setDate(target.getDate() + 1)
  }
  const diff = target.getTime() - now.getTime()
  if (diff < 0) return '已结束'
  return Math.ceil(diff / (1000 * 60 * 60 * 24))
})

// ========== 2. 模拟数据（后续换成接口） ==========
const streakDays = ref(12)              // 连续打卡天数
const totalMaterials = ref(43)          // 资料总数
const todayChecked = ref(false)         // 今日是否已打卡
const recentMaterial = ref<any>({
  id: 1,
  title: '考研英语高频词汇精讲.pdf',
  type: 'PDF',
  updatedAt: '2026-07-14'
})

// ========== 3. 打卡日历 ==========
const weekDays = ['日', '一', '二', '三', '四', '五', '六']
const currentYear = ref(2026)
const currentMonth = ref(6) // 0-index: 6 = 7月

const currentMonthLabel = computed(() => {
  return `${currentYear.value}年${currentMonth.value + 1}月`
})

// 模拟打卡数据（实际从接口获取）
const checkedDates = ref<Set<string>>(new Set(['2026-07-01', '2026-07-03', '2026-07-06']))

const calendarDays = computed(() => {
  const firstDay = new Date(currentYear.value, currentMonth.value, 1).getDay()
  const daysInMonth = new Date(currentYear.value, currentMonth.value + 1, 0).getDate()
  const daysInPrevMonth = new Date(currentYear.value, currentMonth.value, 0).getDate()
  const today = new Date()
  const result = []

  // 上月补位
  const startOffset = firstDay === 0 ? 6 : firstDay - 1
  for (let i = startOffset - 1; i >= 0; i--) {
    const day = daysInPrevMonth - i
    result.push({
      day,
      date: `${currentYear.value}-${String(currentMonth.value).padStart(2, '0')}-${String(day).padStart(2, '0')}`,
      isCurrentMonth: false,
      checked: false,
      isToday: false
    })
  }

  // 当月
  for (let d = 1; d <= daysInMonth; d++) {
    const dateStr = `${currentYear.value}-${String(currentMonth.value + 1).padStart(2, '0')}-${String(d).padStart(2, '0')}`
    result.push({
      day: d,
      date: dateStr,
      isCurrentMonth: true,
      checked: checkedDates.value.has(dateStr),
      isToday: dateStr === `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`
    })
  }

  // 下月补位（凑满42格）
  while (result.length % 7 !== 0) {
    const nextDay = result.length - daysInMonth - startOffset + 1
    result.push({
      day: nextDay,
      date: `${currentYear.value}-${String(currentMonth.value + 2).padStart(2, '0')}-${String(nextDay).padStart(2, '0')}`,
      isCurrentMonth: false,
      checked: false,
      isToday: false
    })
  }
  return result
})

const prevMonth = () => {
  if (currentMonth.value === 0) {
    currentMonth.value = 11
    currentYear.value--
  } else {
    currentMonth.value--
  }
  // 重新加载打卡数据
}

const nextMonth = () => {
  if (currentMonth.value === 11) {
    currentMonth.value = 0
    currentYear.value++
  } else {
    currentMonth.value++
  }
  // 重新加载打卡数据
}

// ========== 4. 快捷入口 ==========
const quickLinks = [
  { icon: '📄', label: '资料列表', desc: '浏览全部资料', path: '/materials', bgGradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
  { icon: '⭐', label: '我的收藏', desc: '收藏的优质内容', path: '/favorites', bgGradient: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
  { icon: '🏪', label: '资料商城', desc: '发现更多资源', path: '/shop', bgGradient: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
  { icon: '📦', label: '我的订单', desc: '查看购买记录', path: '/orders', bgGradient: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' }
]

// ========== 5. 方法 ==========
const handleCheckIn = () => {
  // TODO: 调用打卡接口
  if (todayChecked.value) {
    ElMessage.info('今日已打卡，明天继续加油！')
    return
  }
  // 模拟打卡
  todayChecked.value = true
  streakDays.value++
  ElMessage.success('打卡成功！🔥')
}

const goTo = (path: string) => {
  router.push(path)
}

const goToMaterials = () => {
  router.push('/materials')
}

const goToMaterialDetail = (id: number) => {
  // TODO: 跳转到资料详情
  ElMessage.info('跳转到资料详情：' + id)
}

const typeTagType = (type: string) => {
  const map: Record<string, string> = {
    'PDF': 'primary',
    '笔记': 'success',
    '视频': 'warning',
    '图片': 'info',
    '链接': ''
  }
  return map[type] || ''
}

// ========== 6. 生命周期 ==========
onMounted(() => {
  // TODO: 加载今日打卡状态、连续天数、资料总数、最近使用、打卡日历数据
})
</script>

<style scoped lang="scss">
.dashboard-container {
  padding: 24px;
  max-width: 1440px;
  margin: 0 auto;
  position: relative;
}

.page-header {
  position: relative;
  margin-bottom: 32px;
  border-radius: 24px;
  overflow: hidden;
  padding: 40px 48px;
  
  .header-bg {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%);
    opacity: 0.95;
  }
  
  .header-content {
    position: relative;
    z-index: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 24px;
  }
  
  .header-decoration, .header-decoration-right {
    animation: float 3s ease-in-out infinite;
  }
  
  .header-decoration-right {
    animation-delay: 1.5s;
  }
  
  .deco-icon {
    font-size: 32px;
    filter: drop-shadow(0 4px 8px rgba(0,0,0,0.2));
  }
  
  .header-text {
    text-align: center;
  }
  
  h2 {
    margin: 0 0 8px 0;
    font-size: 32px;
    font-weight: 700;
    color: #fff;
    text-shadow: 0 2px 8px rgba(0,0,0,0.15);
    letter-spacing: 2px;
  }
  
  .sub-title {
    font-size: 16px;
    color: rgba(255,255,255,0.85);
    font-weight: 400;
  }
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-8px); }
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.05); }
}

@keyframes shine {
  0% { transform: translateX(-100%) rotate(45deg); }
  100% { transform: translateX(100%) rotate(45deg); }
}

/* 统计卡片 */
.stat-row {
  margin-bottom: 24px;
}

.stat-card {
  cursor: pointer;
  border-radius: 20px;
  border: none;
  overflow: hidden;
  position: relative;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 8px 24px rgba(0,0,0,0.08);
  
  &:hover {
    transform: translateY(-6px);
    box-shadow: 0 16px 40px rgba(0,0,0,0.15);
  }
  
  .el-card__body {
    display: flex;
    align-items: center;
    padding: 24px;
    position: relative;
    z-index: 1;
  }
  
  &.countdown-card {
    background: linear-gradient(135deg, #e0f7fa 0%, #b2ebf2 100%);
    .stat-number { color: #00838f; }
    .stat-label { color: #006064; }
  }
  
  &.streak-card {
    background: linear-gradient(135deg, #fff3e0 0%, #ffe0b2 100%);
    .stat-number { color: #e65100; }
    .stat-label { color: #bf360c; }
  }
  
  &.materials-card {
    background: linear-gradient(135deg, #e3f2fd 0%, #bbdefb 100%);
    .stat-number { color: #1565c0; }
    .stat-label { color: #0d47a1; }
  }
  
  &.checkin-card {
    background: linear-gradient(135deg, #fce4ec 0%, #f8bbd0 100%);
    .stat-number { color: #c2185b; }
    .stat-label { color: #880e4f; }
  }
}

.stat-icon-wrap {
  position: relative;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transition: all 0.3s;
  
  &.countdown-icon {
    background: linear-gradient(135deg, #4dd0e1 0%, #26c6da 100%);
    box-shadow: 0 4px 16px rgba(77, 208, 225, 0.4);
  }
  
  &.streak-icon {
    background: linear-gradient(135deg, #ffb74d 0%, #ffa726 100%);
    box-shadow: 0 4px 16px rgba(255, 183, 77, 0.4);
    animation: pulse 2s ease-in-out infinite;
  }
  
  &.materials-icon {
    background: linear-gradient(135deg, #64b5f6 0%, #42a5f5 100%);
    box-shadow: 0 4px 16px rgba(100, 181, 246, 0.4);
  }
  
  &.checkin-icon {
    background: linear-gradient(135deg, #f48fb1 0%, #f06292 100%);
    box-shadow: 0 4px 16px rgba(244, 143, 177, 0.4);
    
    &.checked {
      background: linear-gradient(135deg, #81c784 0%, #66bb6a 100%);
      box-shadow: 0 4px 16px rgba(129, 199, 132, 0.4);
    }
  }
}

.icon-emoji {
  font-size: 28px;
}

.stat-info {
  margin-left: 20px;
  flex: 1;
}

.stat-number {
  font-size: 32px;
  font-weight: 800;
  line-height: 1.2;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  font-weight: 500;
  opacity: 0.85;
}

.stat-shine {
  position: absolute;
  top: 0;
  left: 0;
  width: 50%;
  height: 100%;
  background: linear-gradient(90deg, rgba(255,255,255,0.1) 0%, transparent 100%);
  animation: shine 3s infinite;
}

/* 打卡日历 */
.middle-row {
  margin-bottom: 24px;
}

.calendar-card, .recent-card {
  border-radius: 20px;
  border: none;
  box-shadow: 0 8px 24px rgba(0,0,0,0.06);
  transition: all 0.3s;
  
  &:hover {
    box-shadow: 0 12px 32px rgba(0,0,0,0.1);
  }
  
  .el-card__header {
    padding: 20px 24px;
    border-bottom: none;
    background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
    border-radius: 20px 20px 0 0;
  }
  
  .el-card__body {
    padding: 24px;
  }
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
}

.card-nav {
  display: flex;
  align-items: center;
  gap: 8px;
}

.nav-btn {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  font-weight: 300;
  background: rgba(148, 163, 184, 0.1);
  border: 1px solid rgba(148, 163, 184, 0.2);
  color: #64748b;
  transition: all 0.2s;
  
  &:hover {
    background: rgba(59, 130, 246, 0.1);
    border-color: rgba(59, 130, 246, 0.3);
    color: #3b82f6;
    transform: scale(1.1);
  }
}

.month-label {
  font-size: 16px;
  font-weight: 600;
  color: #334155;
  min-width: 100px;
  text-align: center;
}

.calendar-grid {
  .calendar-week {
    display: grid;
    grid-template-columns: repeat(7, 1fr);
    text-align: center;
    padding-bottom: 12px;
    border-bottom: 1px solid rgba(148, 163, 184, 0.2);
    margin-bottom: 12px;
    
    .week-day {
      font-size: 13px;
      color: #64748b;
      padding: 8px 0;
      font-weight: 600;
      text-transform: uppercase;
      letter-spacing: 1px;
    }
  }
  
  .calendar-days {
    display: grid;
    grid-template-columns: repeat(7, 1fr);
    text-align: center;
    gap: 8px;
  }
}

.calendar-day {
  padding: 10px 0;
  font-size: 14px;
  font-weight: 500;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.25s;
  position: relative;
  
  &:hover:not(.other-month) {
    background: rgba(59, 130, 246, 0.1);
    transform: scale(1.05);
  }
  
  &.checked {
    background: linear-gradient(135deg, #22c55e 0%, #16a34a 100%);
    color: #fff;
    box-shadow: 0 4px 12px rgba(34, 197, 94, 0.3);
    
    &:hover {
      background: linear-gradient(135deg, #16a34a 0%, #15803d 100%);
    }
  }
  
  &.today {
    border: 2px solid #3b82f6;
    color: #3b82f6;
    font-weight: 700;
    
    &.checked {
      border-color: #22c55e;
      color: #fff;
    }
  }
  
  &.other-month {
    color: #cbd5e1;
    cursor: default;
    
    &:hover {
      background: transparent;
      transform: none;
    }
  }
}

/* 最近使用 */
.recent-content {
  cursor: pointer;
  padding: 16px;
  border-radius: 16px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  transition: all 0.3s;
  
  &:hover {
    background: linear-gradient(135deg, #f1f5f9 0%, #e2e8f0 100%);
    transform: translateY(-2px);
  }
}

.recent-icon-wrap {
  display: inline-flex;
  margin-bottom: 12px;
}

.recent-icon {
  font-size: 28px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.recent-info {
  margin-bottom: 16px;
}

.recent-title {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  line-height: 1.5;
}

.recent-meta {
  display: flex;
  align-items: center;
  gap: 12px;
}

.type-tag {
  font-weight: 500;
  border-radius: 8px;
}

.recent-time {
  font-size: 13px;
  color: #94a3b8;
}

.recent-arrow {
  text-align: right;
}

.continue-btn {
  border-radius: 10px;
  font-weight: 500;
  padding: 6px 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
  
  &:hover {
    transform: translateY(-1px);
    box-shadow: 0 6px 16px rgba(102, 126, 234, 0.4);
  }
}

.recent-empty {
  text-align: center;
  padding: 40px 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}

.empty-icon {
  font-size: 48px;
  opacity: 0.5;
}

.empty-text {
  font-size: 14px;
  color: #94a3b8;
}

/* 快捷入口 */
.quick-row {
  margin-top: 8px;
}

.quick-card {
  background: #fff;
  border-radius: 20px;
  padding: 28px 20px;
  cursor: pointer;
  box-shadow: 0 8px 24px rgba(0,0,0,0.06);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
  
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 4px;
    background: linear-gradient(90deg, rgba(102, 126, 234, 0.3), rgba(118, 75, 162, 0.3));
    opacity: 0;
    transition: opacity 0.3s;
  }
  
  &:hover {
    transform: translateY(-8px);
    box-shadow: 0 16px 40px rgba(0,0,0,0.12);
    
    &::before {
      opacity: 1;
    }
  }
}

.quick-icon-wrap {
  text-align: center;
  margin-bottom: 16px;
}

.quick-icon {
  width: 64px;
  height: 64px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto;
  box-shadow: 0 8px 24px rgba(0,0,0,0.15);
  transition: all 0.3s;
  
  .icon-emoji {
    font-size: 32px;
  }
}

.quick-card:hover .quick-icon {
  transform: scale(1.1);
  box-shadow: 0 12px 32px rgba(0,0,0,0.2);
}

.quick-content {
  text-align: center;
}

.quick-label {
  font-size: 17px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 6px;
}

.quick-desc {
  font-size: 13px;
  color: #94a3b8;
}

.quick-arrow {
  text-align: center;
  margin-top: 12px;
  font-size: 16px;
  color: #cbd5e1;
  transition: all 0.3s;
}

.quick-card:hover .quick-arrow {
  color: #667eea;
  transform: translateX(4px);
}

/* 响应式调整 */
@media (max-width: 768px) {
  .dashboard-container {
    padding: 16px;
  }
  
  .page-header {
    padding: 28px 20px;
    
    h2 {
      font-size: 24px;
    }
    
    .sub-title {
      font-size: 14px;
    }
    
    .deco-icon {
      font-size: 24px;
    }
  }
  
  .stat-card .el-card__body {
    padding: 18px;
  }
  
  .stat-icon {
    width: 48px;
    height: 48px;
  }
  
  .icon-emoji {
    font-size: 24px;
  }
  
  .stat-number {
    font-size: 26px;
  }
  
  .quick-card {
    padding: 20px 16px;
  }
  
  .quick-icon {
    width: 56px;
    height: 56px;
  }
  
  .calendar-card, .recent-card {
    .el-card__body {
      padding: 16px;
    }
  }
  
  .calendar-day {
    padding: 8px 0;
    font-size: 13px;
  }
}
</style>