<template>
  <div class="my-collection-page">
    <NavBar />
    <div class="container">
      <div class="page-header">
        <button class="back-btn" @click="goBack">
          <span class="back-icon">←</span>
          返回
        </button>
        <h2 class="page-title">我的收藏</h2>
      </div>
      
      <!-- 筛选和排序 -->
      <div class="filter-bar">
        <div class="filter-item">
          <label>任务分类：</label>
          <select v-model="filter.category" class="filter-select">
            <option value="">全部</option>
            <option value="学习">学习</option>
            <option value="生活服务">生活服务</option>
            <option value="技术">技术</option>
            <option value="其他">其他</option>
          </select>
        </div>
        <div class="filter-item">
          <label>任务状态：</label>
          <select v-model="filter.status" class="filter-select">
            <option value="">全部</option>
            <option value="0">待接单</option>
            <option value="1">已接单</option>
            <option value="2">已完成</option>
            <option value="3">已取消</option>
          </select>
        </div>
        <div class="filter-item">
          <label>排序方式：</label>
          <select v-model="filter.sort" class="filter-select">
            <option value="time">最新发布</option>
            <option value="price">价格从高到低</option>
            <option value="price-asc">价格从低到高</option>
          </select>
        </div>
      </div>
      
      <!-- 加载状态 -->
      <div v-if="loading" class="loading-state">
        <div class="loading-spinner"></div>
        <p>加载中...</p>
      </div>
      
      <!-- 收藏任务列表 -->
      <div v-else class="task-list">
        <div 
          v-for="task in filteredTasks" 
          :key="task.id" 
          class="task-card"
          @click="goToTaskDetail(task.id)"
        >
          <div class="task-header">
            <h3 class="task-title">{{ task.title }}</h3>
            <div class="task-status" :class="getStatusClass(task.status)">{{ getStatusText(task.status) }}</div>
          </div>
          
          <p class="task-description">{{ truncateDescription(task.description) }}</p>
          
          <div class="task-footer">
            <div class="task-price">¥{{ task.price }}</div>
            <div class="task-info">
              <span class="task-time">{{ formatTime(task.createTime) }}</span>
              <span class="task-publisher">{{ task.publisherName }}</span>
            </div>
          </div>
          
          <div class="task-tags">
            <span class="tag category">{{ getModuleName(task.category) }}</span>
          </div>
          
          <!-- 操作按钮 -->
          <div class="task-actions">
            <button 
              class="btn primary" 
              @click.stop="takeTask(task)"
              :disabled="task.status !== '0'"
            >
              {{ task.status === '0' ? '一键接单' : getStatusText(task.status) }}
            </button>
            <button class="btn secondary" @click.stop="removeCollection(task.id)">
              取消收藏
            </button>
          </div>
        </div>
      </div>
      
      <!-- 空状态 -->
      <div v-if="!loading && filteredTasks.length === 0" class="empty-state">
        <div class="empty-icon">📁</div>
        <p class="empty-text">暂无收藏的任务</p>
        <button class="btn primary" @click="goToHome">去浏览任务</button>
      </div>
      
      <!-- 分页 -->
      <div class="pagination" v-if="!loading && filteredTasks.length > 0">
        <button 
          class="page-btn" 
          :disabled="currentPage === 1" 
          @click="currentPage--"
        >
          上一页
        </button>
        <span class="page-info">
          第 {{ currentPage }} 页，共 {{ totalPages }} 页
        </span>
        <button 
          class="page-btn" 
          :disabled="currentPage === totalPages" 
          @click="currentPage++"
        >
          下一页
        </button>
      </div>
    </div>
    <FootBar />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from '@/api'
import NavBar from '@/components/NavBar.vue'
import FootBar from '@/components/FootBar.vue'

const router = useRouter()

const collectionTasks = ref([])
const loading = ref(true)

const filter = ref({ category: '', status: '', sort: 'time' })
const currentPage = ref(1)
const pageSize = 6

// 从后端加载收藏任务列表
const loadCollectedTasks = async () => {
  loading.value = true
  try {
    const token = localStorage.getItem('token')
    if (!token) {
      collectionTasks.value = []
      loading.value = false
      return
    }

    // 先获取收藏的任务ID列表
    const res = await api.get('/task/collections', {
      headers: { Authorization: 'Bearer ' + token }
    })

    if (res.data.code === 200) {
      const collectedIds = res.data.data || []
      if (!collectedIds || collectedIds.length === 0) {
        collectionTasks.value = []
        loading.value = false
        return
      }

      // 批量获取任务详情
      const tasks = []
      for (const taskId of collectedIds) {
        try {
          const taskRes = await api.get('/task/detail', {
            params: { id: taskId },
            headers: { Authorization: 'Bearer ' + token }
          })
          if (taskRes.data.code === 200) {
            const t = taskRes.data.data
            tasks.push({
              id: t.id,
              title: t.title,
              description: t.content || '',
              price: t.money || 0,
              createTime: t.createTime || '',
              status: String(t.status),
              publisherName: t.nickname || '匿名用户',
              category: t.serverModule || '通用'
            })
          }
        } catch (e) {
          console.error('加载收藏任务失败', taskId, e)
        }
      }
      collectionTasks.value = tasks
    } else {
      collectionTasks.value = []
    }
  } catch (error) {
    console.error('获取收藏列表失败', error)
    collectionTasks.value = []
  }
  loading.value = false
}

// 过滤和排序
const filteredTasks = computed(() => {
  let tasks = [...collectionTasks.value]

  if (filter.value.category) {
    tasks = tasks.filter(t => t.category === filter.value.category)
  }
  if (filter.value.status) {
    tasks = tasks.filter(t => t.status === filter.value.status)
  }

  switch (filter.value.sort) {
    case 'price':
      tasks.sort((a, b) => b.price - a.price)
      break
    case 'price-asc':
      tasks.sort((a, b) => a.price - b.price)
      break
    default:
      tasks.sort((a, b) => new Date(b.createTime || 0) - new Date(a.createTime || 0))
      break
  }

  const start = (currentPage.value - 1) * pageSize
  return tasks.slice(start, start + pageSize)
})

const totalPages = computed(() => {
  let tasks = [...collectionTasks.value]
  if (filter.value.category) tasks = tasks.filter(t => t.category === filter.value.category)
  if (filter.value.status) tasks = tasks.filter(t => t.status === filter.value.status)
  return Math.max(1, Math.ceil(tasks.length / pageSize))
})

const formatTime = (time) => {
  if (!time) return ''
  const d = new Date(time)
  if (isNaN(d.getTime())) return String(time).substring(0, 16)
  return d.toLocaleString('zh-CN', { month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
}

const getStatusText = (status) => {
  const m = { '0': '待接单', '1': '已接单', '2': '已完成', '3': '已取消' }
  return m[String(status)] || '未知状态'
}

const getStatusClass = (status) => {
  const m = { '0': 'pending', '1': 'accepted', '2': 'finished', '3': 'cancelled' }
  return m[String(status)] || 'pending'
}

const getModuleName = (moduleId) => {
  if (!moduleId) return '通用任务'
  if (typeof moduleId === 'string') return moduleId
  return '通用任务'
}

const truncateDescription = (desc) => {
  if (!desc) return ''
  return desc.length <= 60 ? desc : desc.substring(0, 60) + '...'
}

const goToTaskDetail = (id) => router.push(`/task/detail/${id}`)
const goToHome = () => router.push('/home')
const goBack = () => router.back()

const takeTask = async (task) => {
  if (task.status !== '0') {
    alert('该任务当前状态无法接单')
    return
  }
  if (!confirm('确定要接这个任务吗？')) return
  try {
    const token = localStorage.getItem('token')
    const res = await api.post('/task/takeTask', null, {
      headers: { Authorization: 'Bearer ' + token },
      params: { taskId: task.id }
    })
    if (res.data.code === 200) {
      alert('接单成功！')
      loadCollectedTasks()
    } else {
      alert(res.data.msg || '接单失败')
    }
  } catch (e) {
    alert('接单失败，请先登录')
  }
}

const removeCollection = async (taskId) => {
  if (!confirm('确定要取消收藏吗？')) return
  try {
    const token = localStorage.getItem('token')
    const res = await api.post('/task/uncollect', 
      { taskId },
      { headers: { Authorization: 'Bearer ' + token } }
    )
    if (res.data.code === 200) {
      collectionTasks.value = collectionTasks.value.filter(t => t.id !== taskId)
      alert('已取消收藏')
    } else {
      alert(res.data.msg || '取消收藏失败')
    }
  } catch (e) {
    alert('取消收藏失败')
  }
}

onMounted(() => {
  loadCollectedTasks()
})
</script>

<style scoped>
.my-collection-page {
  width: 100%;
  min-height: 100vh;
  background: var(--bg-page);
  padding: var(--space-lg) 0;
}

.page-header {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  margin-bottom: var(--space-lg);
}

.back-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background: var(--bg-white);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-sm);
  font-size: 0.875rem;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.back-btn:hover {
  border-color: var(--color-primary-light);
  color: var(--color-primary);
}

.page-title {
  font-family: var(--font-display);
  font-size: 1.5rem;
  font-weight: 500;
  color: var(--text-primary);
  margin: 0;
}

.filter-bar {
  display: flex;
  gap: var(--space-md);
  margin-bottom: var(--space-lg);
  padding: var(--space-md);
  background: var(--bg-white);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-xs);
  flex-wrap: wrap;
  border: 1px solid var(--border-light);
}

.filter-item { display: flex; align-items: center; gap: 8px; }

.filter-item label {
  font-size: 0.8125rem;
  color: var(--text-primary);
  font-weight: 500;
  white-space: nowrap;
}

.filter-select {
  padding: 6px 12px;
  border: 1px solid var(--border-light);
  border-radius: var(--radius-xs);
  font-size: 0.875rem;
  outline: none;
  background: var(--bg-white);
  transition: all var(--transition-fast);
}

.filter-select:focus { border-color: var(--color-primary-light); }

.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 60px 20px;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 3px solid var(--border-light);
  border-top-color: var(--color-primary);
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 16px;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.task-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: var(--space-md);
  margin-bottom: var(--space-lg);
}

.task-card {
  background: var(--bg-white);
  padding: var(--space-md);
  cursor: pointer;
  transition: all var(--transition-smooth);
  border-radius: var(--radius-lg);
  border: 1px solid var(--border-light);
  box-shadow: var(--shadow-xs);
}

.task-card:hover { 
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
 }

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: var(--space-sm);
}

.task-title {
  font-family: var(--font-display);
  font-size: 1.0625rem;
  font-weight: 500;
  color: var(--text-primary);
  margin: 0;
  flex: 1;
  line-height: 1.4;
}

.task-status {
  padding: 3px 12px;
  border-radius: var(--radius-full);
  font-size: 0.6875rem;
  font-weight: 500;
  white-space: nowrap;
  letter-spacing: 0.04em;
}

.task-status.pending { background: rgba(255,107,53,0.1); color: var(--status-pending); }
.task-status.accepted { background: rgba(243,156,18,0.1); color: var(--status-processing); }
.task-status.completed { background: rgba(243,156,18,0.1); color: var(--status-processing); }
.task-status.finished { background: rgba(39,174,96,0.1); color: var(--status-completed); }
.task-status.cancelled { background: rgba(149,165,166,0.1); color: var(--status-canceled); }

.task-description {
  font-size: 0.875rem;
  line-height: 1.7;
  color: var(--text-tertiary);
  margin: 0 0 var(--space-md) 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.task-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-sm);
}

.task-price {
  font-family: var(--font-display);
  font-size: 1.125rem;
  font-weight: 600;
  color: var(--color-primary);
}

.task-info {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
}

.task-time, .task-publisher { font-size: 0.75rem; color: var(--text-tertiary); }

.task-tags { display: flex; gap: 8px; margin-bottom: var(--space-md); flex-wrap: wrap; }

.tag {
  padding: 3px 12px;
  border-radius: var(--radius-full);
  font-size: 0.6875rem;
  background: var(--color-primary-bg);
  color: var(--color-primary);
}

.task-actions { display: flex; gap: 10px; }

.task-actions .btn {
  flex: 1;
  padding: 10px 0;
  border: none;
  border-radius: var(--radius-sm);
  font-size: 0.8125rem;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-fast);
  text-align: center;
}

.task-actions .btn.primary {
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light));
  color: #FFF;
  box-shadow: 0 4px 16px rgba(255, 107, 53, 0.3);
}

.task-actions .btn.primary:hover:not(:disabled) { 
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 107, 53, 0.4); 
}

.task-actions .btn.primary:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  background: var(--border-light);
  box-shadow: none;
}

.task-actions .btn.secondary {
  background: var(--bg-muted);
  color: var(--text-secondary);
  border: 1px solid var(--border-light);
}

.task-actions .btn.secondary:hover { 
  background: var(--bg-warm);
  border-color: var(--color-primary-light);
  color: var(--color-primary);
 }

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 60px 20px;
  background: var(--bg-white);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-xs);
  text-align: center;
  border: 1px solid var(--border-light);
}

.empty-icon { font-size: 3rem; opacity: 0.3; margin-bottom: var(--space-sm); }

.empty-text {
  font-size: 0.9375rem;
  color: var(--text-tertiary);
  margin-bottom: var(--space-md);
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: var(--space-md);
  margin-top: var(--space-lg);
}

.page-btn {
  padding: 8px 20px;
  border: 1px solid var(--border-light);
  border-radius: var(--radius-sm);
  background: var(--bg-white);
  font-size: 0.875rem;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.page-btn:hover:not(:disabled) { 
  border-color: var(--color-primary-light); 
  color: var(--color-primary);
  background: var(--bg-warm);
}
.page-btn:disabled { opacity: 0.35; cursor: not-allowed; }

.page-info { font-size: 0.875rem; color: var(--text-secondary); }

@media (max-width: 768px) {
  .filter-bar { flex-direction: column; }
  .task-list { grid-template-columns: 1fr; }
  .task-actions { flex-direction: column; }
}
</style>
