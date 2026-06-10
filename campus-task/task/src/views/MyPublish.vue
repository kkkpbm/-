<template>
  <div class="my-publish-page">
    <NavBar />

    <!-- 头部 -->
    <div class="page-header">
      <div class="container">
        <p class="title">我的发布</p>
        <button class="publish-btn" @click="goPublish">+ 发布新任务</button>
      </div>
    </div>

    <!-- 状态筛选 -->
    <div class="status-tabs">
      <div class="tab" :class="{ active: currentStatus === null }" @click="selectStatus(null)">全部</div>
      <div class="tab" :class="{ active: currentStatus === 0 }" @click="selectStatus(0)">待接单</div>
      <div class="tab" :class="{ active: currentStatus === 1 }" @click="selectStatus(1)">已接单</div>
      <div class="tab" :class="{ active: currentStatus === 2 }" @click="selectStatus(2)">已完成</div>
      <div class="tab" :class="{ active: currentStatus === 3 }" @click="selectStatus(3)">已取消</div>
    </div>

    <!-- 我的任务列表 -->
    <section class="task-container">
      <div class="container">
        <div v-if="loading" class="loading">加载中...</div>

        <div class="task-card-list" v-else>
          <div v-for="task in tasks" :key="task.id" class="task-card" @click="toDetail(task.id)">
            <div class="tag" :class="`status-${task.status}`">{{ getStatusText(task.status) }}</div>
            <h4 class="task-title">{{ task.title }}</h4>
            <p class="task-desc">{{ task.content }}</p>
            <div class="task-bottom">
              <span class="price">¥ {{ task.money.toFixed(2) }}</span>
              <span class="time">{{ formatTime(task.createTime) }}</span>
            </div>
            <div class="task-actions" v-if="task.status === 0" @click.stop>
              <button class="cancel-btn" @click="cancelTask(task.id)">取消任务</button>
            </div>
          </div>

          <div v-if="tasks.length === 0" class="empty">暂无发布的任务</div>
        </div>
      </div>
    </section>

    <FootBar />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import NavBar from '../components/NavBar.vue'
import FootBar from '../components/FootBar.vue'
import api from '@/api'

const router = useRouter()
const tasks = ref([])
const loading = ref(false)
const currentStatus = ref(null)

// 加载我的发布
const loadMyPublish = async () => {
  loading.value = true
  try {
    const token = localStorage.getItem('token')
    if (!token) {
      alert('请先登录')
      router.push('/login')
      return
    }

    const res = await api({
      url: '/task/my-publish',
      method: 'get',
      params: { status: currentStatus.value },
      headers: {
        Authorization: 'Bearer ' + token
      }
    })

    if (res.data.code === 200) {
      tasks.value = res.data.data
    }
  } catch (err) {
    console.error('加载失败', err)
  } finally {
    loading.value = false
  }
}

// 状态筛选
const selectStatus = (status) => {
  currentStatus.value = status
  loadMyPublish()
}

// 状态文字（与后端 TaskStatus 枚举严格一致）
const getStatusText = (status) => {
  const map = { 0: '待接单', 1: '已接单', 2: '已完成', 3: '已取消' }
  return map[status] || '未知状态'
}

const cancelTask = async (taskId) => {
  if (!confirm('确定要取消这个任务吗？取消后无法恢复。')) return
  try {
    const token = localStorage.getItem('token')
    const res = await api.post('/task/cancel', null, {
      params: { id: taskId },
      headers: { Authorization: 'Bearer ' + token }
    })
    if (res.data.code === 200) {
      alert('任务已取消')
      loadMyPublish()
    } else {
      alert(res.data.msg || '取消失败')
    }
  } catch (err) {
    alert('取消失败，请重试')
  }
}

const formatTime = (time) => {
  if (!time) return ''
  return time.replace('T', ' ').substring(0, 16)
}

const goPublish = () => { router.push('/task-help') }
const toDetail = (id) => { router.push(`/task/detail/${id}`) }

onMounted(() => { loadMyPublish() })
</script>

<style scoped>
.my-publish-page {
  width: 100%;
  min-height: 100vh;
  background: linear-gradient(135deg, #FAFAFA 0%, #F5F7F5 100%);
  padding-bottom: 80px;
}

.container {
  width: 92%;
  max-width: 1100px;
  margin: 0 auto;
}

.page-header {
  padding: var(--space-lg) 0 var(--space-md);
  display: flex;
  align-items: center;
}

.page-header .container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.title {
  font-family: var(--font-display);
  font-size: 1.75rem;
  font-weight: 500;
  color: var(--text-primary);
  letter-spacing: 0.04em;
}

.publish-btn {
  padding: 9px 22px;
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-dark) 100%);
  color: #fff;
  border: none;
  border-radius: var(--radius-sm);
  cursor: pointer;
  font-size: 0.875rem;
  font-weight: 500;
  transition: all var(--transition-smooth);
  letter-spacing: 0.04em;
  box-shadow: 0 2px 8px rgba(177, 116, 78, 0.2);
}

.publish-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(177, 116, 78, 0.3);
}

.status-tabs {
  background: var(--bg-white);
  padding: 10px 16px;
  display: flex;
  gap: 8px;
  overflow-x: auto;
  margin-bottom: var(--space-md);
  border-radius: var(--radius-sm);
  border: 1px solid var(--border-light);
  box-shadow: var(--shadow-xs);
}

.tab {
  padding: 7px 18px;
  border-radius: 20px;
  font-size: 0.8125rem;
  font-weight: 500;
  background: var(--bg-warm);
  cursor: pointer;
  white-space: nowrap;
  transition: all var(--transition-fast);
  color: var(--text-secondary);
  border: 1px solid transparent;
}

.tab:hover {
  color: var(--color-primary);
  border-color: var(--color-primary-light);
}

.tab.active {
  background: var(--color-primary);
  color: #fff;
}

.loading {
  text-align: center;
  padding: 40px;
  color: var(--text-secondary);
}

.empty {
  text-align: center;
  padding: 80px 20px;
  color: var(--text-tertiary);
  grid-column: 1 / -1;
  background: var(--bg-card);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-md);
}

.task-container {
  padding: var(--space-md) 0;
}

.task-card-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
}

.task-card {
  background: var(--bg-card);
  border-radius: var(--radius-md);
  padding: 24px;
  position: relative;
  box-shadow: var(--shadow-card);
  border: 1px solid var(--border-light);
  transition: all var(--transition-smooth);
  cursor: pointer;
}

.task-card:hover {
  box-shadow: var(--shadow-md);
  border-color: var(--color-primary-light);
}

.task-card .tag {
  position: absolute;
  top: 16px;
  right: 16px;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 0.75rem;
  font-weight: 500;
}

.status-0 { background: rgba(212, 149, 107, 0.12); color: var(--status-pending); }
.status-1 { background: rgba(196, 164, 108, 0.12); color: var(--status-processing); }
.status-2 { background: rgba(123, 168, 143, 0.12); color: var(--status-completed); }
.status-3 { background: rgba(196, 149, 149, 0.12); color: var(--status-canceled); }

.task-title {
  font-family: var(--font-display);
  font-size: 1.0625rem;
  font-weight: 500;
  color: var(--text-primary);
  margin: 0 80px 10px 0;
  line-height: 1.4;
}

.task-desc {
  font-size: 0.875rem;
  color: var(--text-secondary);
  line-height: 1.6;
  margin-bottom: 16px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.task-bottom {
  display: flex;
  justify-content: space-between;
  font-size: 0.8125rem;
  padding-top: 12px;
  border-top: 1px solid var(--border-light);
}

.price {
  font-family: var(--font-display);
  font-size: 1.125rem;
  font-weight: 600;
  color: var(--color-primary);
}

.time {
  color: var(--text-tertiary);
}

.task-actions {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid var(--border-light);
}

.cancel-btn {
  padding: 6px 16px;
  background: transparent;
  color: var(--accent-rose, #c49595);
  border: 1px solid var(--accent-rose, #c49595);
  border-radius: var(--radius-sm);
  font-size: 0.75rem;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.cancel-btn:hover {
  background: rgba(196, 149, 149, 0.12);
}

@media (max-width: 768px) {
  .task-card-list {
    grid-template-columns: 1fr;
  }
}
</style>