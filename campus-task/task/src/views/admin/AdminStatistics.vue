﻿﻿﻿﻿﻿<template>
  <AdminLayout>
    <div class="statistics-container">
      <div class="statistics-header">
        <h2>数据统计</h2>
      </div>
      
      <div v-if="loading" class="loading">
        <div class="loading-spinner"></div>
        <p>加载中...</p>
      </div>
      
      <div v-else class="statistics-content">
        <div class="stats-cards">
          <div class="stat-card">
            <div class="stat-icon users-icon">👥</div>
            <div class="stat-info">
              <h3 class="stat-number">{{ stats.totalUsers }}</h3>
              <p class="stat-label">总用户数</p>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon tasks-icon">📋</div>
            <div class="stat-info">
              <h3 class="stat-number">{{ stats.totalTasks }}</h3>
              <p class="stat-label">总任务数</p>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon pending-icon">⏳</div>
            <div class="stat-info">
              <h3 class="stat-number">{{ stats.pendingTasks }}</h3>
              <p class="stat-label">待审核任务</p>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon completed-icon">✅</div>
            <div class="stat-info">
              <h3 class="stat-number">{{ stats.completedTasks }}</h3>
              <p class="stat-label">已完成任务</p>
            </div>
          </div>
        </div>
        
        <div class="charts-section">
          <div class="chart-card">
            <h3>任务类型分布</h3>
            <div class="bar-chart" v-if="taskTypeData.length > 0">
              <div class="bar-item" v-for="item in taskTypeData" :key="item.name">
                <div class="bar-label">{{ item.name }}</div>
                <div class="bar-track">
                  <div class="bar-fill" :style="{ width: item.percent + '%' }">
                    <span class="bar-value">{{ item.count }}</span>
                  </div>
                </div>
              </div>
            </div>
            <div class="chart-placeholder" v-else>
              <div class="chart-icon">📊</div>
              <p>暂无数据</p>
            </div>
          </div>
          <div class="chart-card">
            <h3>用户增长趋势</h3>
            <div class="line-chart" v-if="userGrowthData.length > 0">
              <svg viewBox="0 0 400 200" class="line-svg">
                <polyline
                  :points="growthPoints"
                  fill="none"
                  stroke="#B1744E"
                  stroke-width="2.5"
                  stroke-linecap="round"
                  stroke-linejoin="round"
                />
                <circle
                  v-for="(point, idx) in growthCircles"
                  :key="idx"
                  :cx="point.x"
                  :cy="point.y"
                  r="4"
                  fill="#B1744E"
                  stroke="#fff"
                  stroke-width="2"
                />
                <line x1="40" y1="170" x2="380" y2="170" stroke="#e8e2d9" stroke-width="1" />
                <line x1="40" y1="30" x2="40" y2="170" stroke="#e8e2d9" stroke-width="1" />
              </svg>
              <div class="line-labels">
                <span v-for="(item, idx) in userGrowthData" :key="idx">{{ item.label }}</span>
              </div>
            </div>
            <div class="chart-placeholder" v-else>
              <div class="chart-icon">📈</div>
              <p>暂无数据</p>
            </div>
          </div>
        </div>
        
        <!-- 真实·实时最近活动 -->
        <div class="recent-activity">
          <h3>最近活动</h3>
          <div class="activity-list">
            <div class="activity-item" v-for="item in realActivityList" :key="item.id">
              <div class="activity-icon">{{ item.icon }}</div>
              <div class="activity-content">
                <p class="activity-text">{{ item.text }}</p>
                <p class="activity-time">{{ item.time }}</p>
              </div>
            </div>

            <div v-if="realActivityList.length === 0" class="empty-tip">
              暂无活动
            </div>
          </div>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import AdminLayout from '../../components/AdminLayout.vue'
import api from '@/api'

const loading = ref(false)
const stats = ref({
  totalUsers: 0,
  totalTasks: 0,
  pendingTasks: 0,
  completedTasks: 0
})

const taskTypeData = ref([])

const userGrowthData = ref([])

const growthPoints = computed(() => {
  const data = userGrowthData.value
  if (data.length === 0) return ''
  const maxVal = Math.max(...data.map(d => d.count), 1)
  const padding = 40
  const chartW = 360
  const chartH = 140
  return data.map((d, i) => {
    const x = padding + (i / Math.max(data.length - 1, 1)) * chartW
    const y = 170 - (d.count / maxVal) * chartH
    return `${x},${y}`
  }).join(' ')
})

const growthCircles = computed(() => {
  const data = userGrowthData.value
  if (data.length === 0) return []
  const maxVal = Math.max(...data.map(d => d.count), 1)
  const padding = 40
  const chartW = 360
  const chartH = 140
  return data.map((d, i) => ({
    x: padding + (i / Math.max(data.length - 1, 1)) * chartW,
    y: 170 - (d.count / maxVal) * chartH
  }))
})

// 真实活动列表
const realActivityList = ref([])
const adminId = localStorage.getItem('userId')

// 获取真实消息
const getRealActivity = async () => {
  try {
    const res = await api.get('/message/list', {
      params: { userId: adminId }
    })
    if (res.data.code === 200) {
      realActivityList.value = res.data.data.map(item => {
        return {
          id: item.id,
          icon: '📋',
          text: item.content,
          time: item.createTime
        }
      })
    }
  } catch (err) {
    console.log(err)
  }
}

// 获取统计数据
const getStatistics = async () => {
  loading.value = true
  try {
    const token = localStorage.getItem('token')
    const res = await api.get('/user/admin/statistics', {
      headers: { Authorization: 'Bearer ' + token }
    })
    if (res.data.code === 200 && res.data.data) {
      const data = res.data.data
      stats.value = {
        totalUsers: Number(data.totalUsers) || 0,
        totalTasks: Number(data.totalTasks) || 0,
        pendingTasks: Number(data.pendingTasks) || 0,
        completedTasks: Number(data.completedTasks) || 0
      }
    }
  } catch (error) {
    console.error('获取统计数据失败', error)
  } finally {
    loading.value = false
  }
}

const moduleNames = {
  1: '快递代取', 2: '校园跑腿', 3: '校园小卖铺', 4: '校园外卖',
  6: '二手交易', 8: '积分商城', 9: '校园论坛', 10: '任务互助'
}

const getTaskTypeData = async () => {
  try {
    const token = localStorage.getItem('token')
    const res = await api.get('/task/list', {
      params: { page: 1, size: 500 },
      headers: { Authorization: 'Bearer ' + token }
    })
    if (res.data.code === 200) {
      const list = res.data.data.list || res.data.data || []
      const typeMap = {}
      list.forEach(t => {
        const name = moduleNames[t.serverModule] || '其他'
        typeMap[name] = (typeMap[name] || 0) + 1
      })
      const total = Object.values(typeMap).reduce((s, v) => s + v, 0) || 1
      taskTypeData.value = Object.entries(typeMap)
        .map(([name, count]) => ({ name, count, percent: Math.round((count / total) * 100) }))
        .sort((a, b) => b.count - a.count)
    }
  } catch (e) {
    console.error('获取任务类型数据失败', e)
  }
}

const getUserGrowthData = async () => {
  try {
    const token = localStorage.getItem('token')
    const res = await api.get('/user/admin/users/list', {
      headers: { Authorization: 'Bearer ' + token }
    })
    if (res.data.code === 200) {
      const list = res.data.data.list || []
      const now = new Date()
      const days = []
      for (let i = 6; i >= 0; i--) {
        const d = new Date(now)
        d.setDate(d.getDate() - i)
        const dateStr = d.toISOString().substring(0, 10)
        const count = list.filter(u => {
          if (!u.createTime) return false
          return String(u.createTime).substring(0, 10) === dateStr
        }).length
        days.push({
          label: `${d.getMonth() + 1}/${d.getDate()}`,
          count
        })
      }
      userGrowthData.value = days
    }
  } catch (e) {
    console.error('获取用户增长数据失败', e)
    userGrowthData.value = []
  }
}

onMounted(async () => {
  await getStatistics()
  getTaskTypeData()
  getUserGrowthData()
  getRealActivity()
})
</script>

<style scoped>
.statistics-container {
  background: var(--bg-white);
  border-radius: var(--radius-md);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.3);
  padding: 24px;
  border: 1px solid var(--border-light);
}

.statistics-header {
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--border-light);
}

.statistics-header h2 {
  font-size: 1.25rem;
  font-weight: 500;
  color: var(--text-primary);
  margin: 0;
}

.loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 4px solid var(--border-light);
  border-top: 4px solid var(--color-primary);
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 16px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.loading p {
  color: var(--text-tertiary);
  font-size: 0.875rem;
  margin: 0;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 32px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: var(--bg-card);
  border-radius: var(--radius-md);
  transition: all var(--transition-fast);
  border: 1px solid var(--border-light);
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(177,116,78,0.2);
  border-color: var(--color-primary-light);
}

.stat-icon {
  font-size: 32px;
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: var(--bg-warm);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
  border: 1px solid var(--border-light);
}

.users-icon {
  background: var(--color-primary-bg);
  color: #409eff;
  border-color: var(--color-primary-light);
}

.tasks-icon {
  background: rgba(123,168,143,0.12);
  color: #67c23a;
  border-color: var(--accent-green);
}

.pending-icon {
  background: rgba(196,164,108,0.12);
  color: #e6a23c;
  border-color: var(--accent-gold);
}

.completed-icon {
  background: var(--bg-card);
  color: var(--text-tertiary);
  border-color: #444;
}

.stat-info {
  flex: 1;
}

.stat-number {
  font-size: 24px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 4px 0;
}

.stat-label {
  font-size: 0.875rem;
  color: var(--text-tertiary);
  margin: 0;
}

.charts-section {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 24px;
  margin-bottom: 32px;
}

.chart-card {
  padding: 20px;
  border: 1px solid var(--border-light);
  border-radius: var(--radius-md);
  background: var(--bg-card);
}

.chart-card h3 {
  font-size: 1rem;
  font-weight: 500;
  color: var(--text-primary);
  margin: 0 0 16px 0;
}

.chart-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 200px;
  background: var(--bg-warm);
  border-radius: var(--radius-sm);
  border: 1px dashed var(--border-light);
}

.chart-icon {
  font-size: 48px;
  margin-bottom: 12px;
}

.chart-placeholder p {
  font-size: 0.875rem;
  color: var(--text-tertiary);
  margin: 0;
}

.recent-activity {
  background: var(--bg-card);
  border-radius: var(--radius-md);
  padding: 20px;
  border: 1px solid var(--border-light);
}

.recent-activity h3 {
  font-size: 1rem;
  font-weight: 500;
  color: var(--text-primary);
  margin: 0 0 16px 0;
}

.activity-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.activity-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px;
  background: var(--bg-warm);
  border-radius: var(--radius-sm);
  border: 1px solid var(--border-light);
  transition: all var(--transition-fast);
}

.activity-item:hover {
  border-color: var(--color-primary-light);
  box-shadow: 0 2px 8px rgba(177,116,78,0.2);
}

.activity-icon {
  font-size: 1.25rem;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--border-light);
  border-radius: 50%;
  flex-shrink: 0;
  border: 1px solid #555;
}

.activity-content {
  flex: 1;
}

.activity-text {
  font-size: 0.875rem;
  color: var(--text-primary);
  margin: 0 0 4px 0;
  line-height: 1.4;
}

.activity-time {
  font-size: 0.75rem;
  color: var(--text-tertiary);
  margin: 0;
}

.empty-tip {
  color: #909099;
  font-size: 0.875rem;
  text-align: center;
  padding: 10px 0;
}

/* Bar Chart */
.bar-chart {
  display: flex;
  flex-direction: column;
  gap: 14px;
  padding: 8px 0;
}

.bar-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.bar-label {
  width: 80px;
  font-size: 0.8125rem;
  color: var(--text-secondary);
  text-align: right;
  flex-shrink: 0;
}

.bar-track {
  flex: 1;
  height: 26px;
  background: var(--bg-warm);
  border-radius: 13px;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  background: linear-gradient(90deg, var(--color-primary), var(--color-primary-light));
  border-radius: 13px;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  padding-right: 10px;
  min-width: 40px;
  transition: width 0.8s ease;
}

.bar-value {
  font-size: 0.75rem;
  color: #FFF;
  font-weight: 600;
}

/* Line Chart */
.line-chart {
  padding: 8px 0;
}

.line-svg {
  width: 100%;
  height: auto;
  display: block;
}

.line-labels {
  display: flex;
  justify-content: space-between;
  padding: 8px 12px 0 36px;
}

.line-labels span {
  font-size: 0.6875rem;
  color: var(--text-tertiary);
}

@media (max-width: 768px) {
  .statistics-container {
    padding: 16px;
  }

  .stats-cards {
    grid-template-columns: 1fr;
  }

  .charts-section {
    grid-template-columns: 1fr;
  }

  .chart-card {
    padding: 16px;
  }

  .chart-placeholder {
    height: 150px;
  }

  .bar-label {
    width: 60px;
    font-size: 0.75rem;
  }
}
</style>