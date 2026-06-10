<template>
  <div class="task-list-page">
    <NavBar />

    <div class="page-header">
      <div class="container">
        <p class="page-tag">Bounty Board</p>
        <h2 class="page-title">悬赏名单</h2>
        <p class="page-desc">校园悬赏令张贴板，揭榜接单，完成任务领取赏金</p>
      </div>
    </div>

    <section class="filter-section">
      <div class="container">
        <div class="filter-row">
          <div class="task-filters">
            <span :class="{ active: activeModuleId === 0 }" @click="selectModule(0)">全部</span>
            <span v-for="item in modules" :key="item.id" :class="{ active: activeModuleId === item.id }" @click="selectModule(item.id)">{{ item.title }}</span>
          </div>
        </div>

        <div class="filter-row">
          <span class="filter-label">排序</span>
          <span :class="{ active: sortBy === 'newest' }" @click="sortBy = 'newest'; getTaskList()">最新发布</span>
          <span :class="{ active: sortBy === 'highest' }" @click="sortBy = 'highest'; getTaskList()">悬赏最高</span>
          <span :class="{ active: sortBy === 'earliest' }" @click="sortBy = 'earliest'; getTaskList()">截止最早</span>
        </div>
      </div>
    </section>

    <section class="task-container">
      <div class="container">
        <div class="task-card-list">
          <div class="task-card" v-for="(task, idx) in sortedTaskList" :key="task.id" @click="toDetail(task.id)">
            <!-- 图钉 -->
            <div class="pin"></div>
            <!-- 悬赏金额大字 -->
            <div class="bounty-amount">
              <span class="bounty-label">悬 赏</span>
              <span class="bounty-value">&yen;{{ task.money.toFixed(2) }}</span>
            </div>
            <!-- 分类标签 -->
            <span class="category-tag">{{ getModuleName(task.serverModule) }}</span>
            <!-- 标题 -->
            <h3 class="task-title">{{ task.title }}</h3>
            <!-- 描述 -->
            <p class="task-desc">{{ task.content }}</p>
            <!-- 底部信息 -->
            <div class="card-footer">
              <span class="publisher" v-if="task.userName">发布者：{{ task.userName }}</span>
              <span class="time">{{ formatTime(task.createTime) }}</span>
            </div>
            <!-- 状态印章 -->
            <div class="status-stamp" :class="getStatusClass(task.status)">
              <span>{{ getStatusText(task.status) }}</span>
            </div>
            <!-- 操作按钮 -->
            <div class="btn-group" @click.stop>
              <button class="btn btn-fav" v-if="loginUserId" @click="collectTask(task)">{{ isCollected(task.id) ? '★ 已收藏' : '☆ 收藏' }}</button>
              <button class="btn btn-fav disabled" v-else>请登录</button>
              <button class="btn btn-take" v-if="loginUserId && String(task.status) === '0' && task.userId !== loginUserId" @click="receiveTask(task)">揭 榜</button>
              <button class="btn btn-take disabled" v-else-if="!loginUserId">请先登录</button>
              <button class="btn btn-take disabled" v-else>{{ getStatusText(task.status) }}</button>
            </div>
          </div>

          <div v-if="sortedTaskList.length === 0" class="empty-state">
            <p>悬赏栏暂无任务，快来张贴第一份悬赏令吧</p>
            <button class="btn primary" @click="toTaskHelp">发布悬赏</button>
          </div>
        </div>
      </div>
    </section>

    <FootBar />
  </div>
</template>

<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import api from '@/api'
import NavBar from '../components/NavBar.vue'
import FootBar from '../components/FootBar.vue'

const router = useRouter()
const route = useRoute()
const taskList = ref([])
const modules = ref([])
const activeModuleId = ref(0)
const loginUserId = ref(null)
const sortBy = ref('newest')
const keyword = ref('')

// 从 localStorage 读取收藏列表
const collectedTasks = ref(JSON.parse(localStorage.getItem('collectedTasks') || '[]'))

// 客户端排序
const sortedTaskList = computed(() => {
  const list = [...taskList.value]
  if (sortBy.value === 'newest') {
    list.sort((a, b) => new Date(b.createTime) - new Date(a.createTime))
  } else if (sortBy.value === 'highest') {
    list.sort((a, b) => (b.money || 0) - (a.money || 0))
  } else if (sortBy.value === 'earliest') {
    list.sort((a, b) => new Date(a.endTime || 0) - new Date(b.endTime || 0))
  }
  return list
})

const getLoginUser = async () => {
  try {
    const token = localStorage.getItem('token')
    if (!token) return
    const res = await api.get('/user/info', {
      headers: { Authorization: 'Bearer ' + token }
    })
    if (res.data.data) {
      loginUserId.value = res.data.data.id
    }
  } catch (e) {
    console.error('获取用户信息失败', e)
  }
}

const selectModule = (id) => {
  activeModuleId.value = id
  getTaskList()
}

const getTaskList = async () => {
  try {
    const token = localStorage.getItem('token')
    const params = { page: 1, size: 50 }
    if (activeModuleId.value > 0) {
      params.serverModule = activeModuleId.value
    }
    if (keyword.value) {
      params.keyword = keyword.value
    }

    const headers = token ? { Authorization: 'Bearer ' + token } : {}
    const res = await api.get('/task/list', {
      headers,
      params
    })

    const { code, data } = res.data
    if (code === 200) {
      const list = data.list || data || []
      taskList.value = list
    }
  } catch (err) {
    console.error('请求异常：', err)
  }
}

const toDetail = (taskId) => { router.push(`/task/detail/${taskId}`) }
const toTaskHelp = () => { router.push('/task-help') }

const collectTask = (task) => {
  if (!loginUserId.value) { alert('请先登录'); return }
  const idx = collectedTasks.value.indexOf(task.id)
  if (idx !== -1) {
    collectedTasks.value.splice(idx, 1)
    alert('已取消收藏')
  } else {
    collectedTasks.value.push(task.id)
    alert('收藏成功！')
  }
  localStorage.setItem('collectedTasks', JSON.stringify(collectedTasks.value))
}

const isCollected = (taskId) => collectedTasks.value.includes(taskId)

const receiveTask = async (task) => {
  if (!confirm(`确认接单【${task.title}】？`)) return
  try {
    const token = localStorage.getItem('token')
    const res = await api.post(
      '/task/takeTask',
      null,
      {
        headers: { Authorization: token },
        params: { taskId: task.id }
      }
    )
    if (res.data.code === 200) {
      alert('接单成功！')
      task.status = 1
    } else {
      alert('接单失败：' + res.data.msg)
    }
  } catch (err) {
    alert('接单失败，请重试')
  }
}

const getModules = async () => {
  try {
    const res = await api.get('/module/list')
    if (res.data.code === 200) { modules.value = res.data.data }
  } catch (err) { console.error('获取模块失败：', err) }
}

const STATUS_MAP = {
  '0': { text: '待接单', class: 'tag-pending' },
  '1': { text: '已接单', class: 'tag-processing' },
  '2': { text: '已完成', class: 'tag-completed' },
  '3': { text: '已取消', class: 'tag-canceled' }
}

const getStatusText = (status) => STATUS_MAP[String(status)]?.text || '未知状态'
const getStatusClass = (status) => STATUS_MAP[String(status)]?.class || 'tag-pending'
const getModuleName = (moduleId) => {
  if (!moduleId) return '通用任务'
  const mod = modules.value.find(m => m.id === moduleId)
  return mod ? mod.title : '通用任务'
}
const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  if (isNaN(date.getTime())) return String(time).substring(0, 16)
  return date.toLocaleString('zh-CN', { month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
}

onMounted(async () => {
  // 从路由参数读取搜索关键词
  if (route.query.keyword) {
    keyword.value = route.query.keyword
  }
  await getLoginUser()
  getTaskList()
  getModules()
})

// 监听排序变化时不需要重新请求，computed 自动处理
watch(sortBy, () => {})
</script>

<style scoped>
.task-list-page {
  width: 100%;
  min-height: 100vh;
  background: var(--bg-page);
  padding-bottom: var(--space-lg);
}

/* ===== Page Header ===== */
.page-header {
  padding: var(--space-2xl) 0 var(--space-xl);
  text-align: center;
  background: linear-gradient(180deg, rgba(255, 107, 53, 0.08) 0%, transparent 100%);
  border-radius: 0 0 var(--radius-xl) var(--radius-xl);
  margin-bottom: var(--space-md);
}

.page-tag {
  display: inline-block;
  font-size: 0.6875rem;
  font-weight: 600;
  color: var(--color-primary);
  text-transform: uppercase;
  letter-spacing: 0.18em;
  margin-bottom: var(--space-sm);
  padding: 6px 16px;
  background: var(--color-primary-bg);
  border-radius: var(--radius-full);
  border: 1px solid rgba(255, 107, 53, 0.15);
}

.page-title {
  font-family: var(--font-display);
  font-size: 2.5rem;
  font-weight: 500;
  color: var(--text-primary);
  margin: 0 0 10px 0;
  letter-spacing: 0.04em;
  background: linear-gradient(135deg, var(--text-primary) 0%, var(--color-primary-dark) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.page-desc {
  font-size: 1rem;
  color: var(--text-secondary);
  margin: 0;
  font-weight: 400;
}

/* ===== Filter Section ===== */
.filter-section {
  margin-bottom: var(--space-lg);
}

.filter-section .container {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
  background: var(--bg-card);
  backdrop-filter: blur(var(--glass-blur));
  border-radius: var(--radius-lg);
  padding: var(--space-md);
  border: 1px solid var(--border-card);
}

.filter-row {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.filter-label {
  font-size: 0.8125rem;
  color: var(--text-tertiary);
  font-weight: 500;
  margin-right: 4px;
}

.task-filters { display: flex; gap: 8px; flex-wrap: wrap; }

.task-filters span,
.filter-row span:not(.filter-label) {
  padding: 9px 20px;
  border-radius: var(--radius-full);
  font-size: 0.8125rem;
  cursor: pointer;
  background: var(--bg-white);
  color: var(--text-secondary);
  transition: all var(--transition-smooth);
  border: 1px solid var(--border-light);
}

.task-filters span:hover,
.filter-row span:not(.filter-label):hover {
  color: var(--color-primary);
  border-color: var(--color-primary-light);
  background: var(--color-primary-bg);
  transform: translateY(-1px);
}

.task-filters span.active,
.filter-row span.active {
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-light) 100%);
  color: var(--text-white);
  border-color: var(--color-primary);
  font-weight: 500;
  box-shadow: 0 4px 14px rgba(255, 107, 53, 0.3);
}

/* ===== Bounty Board ===== */
.task-container {
  padding: var(--space-md) 0 var(--space-xl);
}

.task-card-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 28px;
  padding: 12px;
}

/* ===== Bounty Notice Card ===== */
.task-card {
  position: relative;
  background: var(--bg-card);
  backdrop-filter: blur(var(--glass-blur));
  border: 1px solid var(--border-card);
  border-radius: var(--radius-lg);
  padding: 32px 26px 26px;
  cursor: pointer;
  transition: all var(--transition-smooth);
  box-shadow: var(--shadow-card);
  overflow: hidden;
}

.task-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: linear-gradient(90deg, var(--color-primary), var(--accent-gold), var(--color-primary));
  opacity: 0;
  transition: opacity var(--transition-fast);
}

.task-card:hover {
  transform: translateY(-8px);
  box-shadow: var(--shadow-hover);
  border-color: rgba(255, 107, 53, 0.2);
  z-index: 2;
}

.task-card:hover::before { opacity: 1; }

/* ===== 图钉 ===== */
.pin {
  position: absolute;
  top: -8px;
  left: 50%;
  transform: translateX(-50%);
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background: radial-gradient(circle at 40% 35%, #E07060, #8B2A1F);
  box-shadow: 0 2px 6px rgba(0,0,0,0.3), 0 0 0 3px rgba(180,100,80,0.15);
  z-index: 3;
  transition: transform var(--transition-smooth);
}
.task-card:hover .pin { transform: translateX(-50%) scale(1.1); }

/* ===== 悬赏金额大字 ===== */
.bounty-amount {
  text-align: center;
  margin-bottom: 20px;
  padding-bottom: 18px;
  border-bottom: 1px solid var(--border-card);
  position: relative;
}

.bounty-amount::after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 50%;
  transform: translateX(-50%);
  width: 40px;
  height: 4px;
  background: linear-gradient(90deg, transparent, var(--color-primary), transparent);
  border-radius: 2px;
}

.bounty-label {
  display: block;
  font-family: var(--font-display);
  font-size: 0.75rem;
  color: var(--color-primary);
  letter-spacing: 0.5em;
  margin-bottom: 4px;
}

.bounty-value {
  display: block;
  font-family: var(--font-display);
  font-size: 2.25rem;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1.1;
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--text-primary) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

/* ===== 分类标签 ===== */
.category-tag {
  display: inline-block;
  font-size: 0.625rem;
  font-weight: 600;
  color: var(--color-primary);
  text-transform: uppercase;
  letter-spacing: 0.12em;
  padding: 4px 12px;
  border: 1px solid rgba(255, 107, 53, 0.2);
  border-radius: var(--radius-full);
  margin-bottom: 14px;
  background: var(--color-primary-bg);
}

/* ===== 标题 ===== */
.task-title {
  font-family: var(--font-display);
  font-size: 1.25rem;
  font-weight: 500;
  color: var(--text-primary);
  margin: 0 0 12px 0;
  line-height: 1.45;
  padding-right: 65px;
}

/* ===== 描述 ===== */
.task-desc {
  font-size: 0.875rem;
  color: var(--text-secondary);
  line-height: 1.75;
  margin: 0 0 20px 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* ===== 底部信息 ===== */
.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 0.75rem;
  color: var(--text-tertiary);
  margin-bottom: 16px;
  padding-top: 14px;
  border-top: 1px solid var(--border-card);
}

/* ===== 状态印章 ===== */
.status-stamp {
  position: absolute;
  top: 58px;
  right: 20px;
  padding: 6px 12px;
  border: 2px solid;
  border-radius: var(--radius-xs);
  font-size: 0.6875rem;
  font-weight: 600;
  letter-spacing: 0.1em;
  transform: rotate(6deg);
  opacity: 0.8;
  pointer-events: none;
  line-height: 1;
}

.status-stamp.tag-pending { 
  color: var(--color-primary); 
  border-color: var(--color-primary); 
  background: rgba(255, 107, 53, 0.1);
}
.status-stamp.tag-processing { 
  color: var(--accent-gold); 
  border-color: var(--accent-gold); 
  background: rgba(243, 156, 18, 0.1);
}
.status-stamp.tag-completed { 
  color: var(--secondary); 
  border-color: var(--secondary); 
  background: rgba(39, 174, 96, 0.1);
}
.status-stamp.tag-canceled { 
  color: var(--accent-rose); 
  border-color: var(--accent-rose); 
  background: rgba(231, 76, 60, 0.1);
}

/* ===== 操作按钮 ===== */
.btn-group {
  display: flex;
  gap: 10px;
}

.btn {
  flex: 1;
  padding: 11px 0;
  border: none;
  border-radius: var(--radius-md);
  font-size: 0.8125rem;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-smooth);
  text-align: center;
  letter-spacing: 0.08em;
  position: relative;
  overflow: hidden;
}

.btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.2), transparent);
  transition: left 0.5s ease;
}

.btn:hover::before { left: 100%; }

.btn-fav {
  background: transparent;
  color: var(--color-primary);
  border: 1px solid var(--border-card);
}

.btn-fav:hover {
  background: var(--color-primary-bg);
  border-color: var(--color-primary-light);
  transform: translateY(-2px);
}

.btn-take {
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-light) 100%);
  color: var(--text-white);
  font-weight: 600;
  letter-spacing: 0.14em;
  box-shadow: 0 4px 14px rgba(255, 107, 53, 0.3);
}

.btn-take:hover {
  box-shadow: 0 6px 20px rgba(255, 107, 53, 0.4);
  transform: translateY(-2px);
}

.btn:active { transform: scale(0.98); }

.btn.disabled {
  opacity: 0.4;
  cursor: not-allowed;
  background: var(--border-light);
  color: var(--text-tertiary);
  border-color: var(--border-light);
  box-shadow: none;
}

.btn.disabled:hover {
  transform: none;
  box-shadow: none;
}

/* ===== Empty State ===== */
.empty-state {
  grid-column: 1 / -1;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 100px 0;
  gap: var(--space-lg);
  background: var(--bg-card);
  backdrop-filter: blur(var(--glass-blur));
  border: 1px solid var(--border-card);
  border-radius: var(--radius-lg);
}

.empty-state p {
  font-size: 1.0625rem;
  color: var(--text-tertiary);
}

.empty-state .empty-icon {
  width: 80px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-primary-bg);
  border-radius: 50%;
  font-size: 2.5rem;
}

/* ===== Responsive ===== */
@media (max-width: 768px) {
  .task-card-list { grid-template-columns: 1fr; gap: 20px; }
  .btn-group { flex-direction: column; }
  .bounty-value { font-size: 2rem; }
  .task-card { padding: 26px 20px 20px; }
}
</style>
