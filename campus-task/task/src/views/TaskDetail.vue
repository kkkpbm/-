<template>
  <div class="task-detail-page">
    <NavBar />

    <div class="container">
      <div v-if="loading" class="loading-container">
        <p>加载任务详情中...</p>
      </div>

      <div v-else-if="error" class="error-container">
        <h3>加载失败</h3>
        <p>{{ error }}</p>
        <button class="btn primary" @click="getTaskDetail">重新加载</button>
      </div>

      <div v-else class="task-content animate-fade-in">
        <div class="task-card">
          <div class="task-header">
            <h1 class="task-title">{{ task.title }}</h1>
            <div class="status-stamp" :class="getStatusClass(task.status)">{{ getStatusText(task.status) }}</div>
          </div>

          <!-- 悬赏金额 -->
          <div class="bounty-hero">
            <span class="bounty-hero-label">悬 赏 金 额</span>
            <span class="bounty-hero-value">&yen;{{ task.price.toFixed(2) }}</span>
          </div>

          <div class="task-info">
            <div class="info-grid">
              <div class="info-item">
                <span class="label">发布时间</span>
                <span class="value">{{ formatTime(task.createTime) }}</span>
              </div>
              <div class="info-item">
                <span class="label">截止时间</span>
                <span class="value">{{ formatTime(task.deadline) }}</span>
              </div>
              <div class="info-item">
                <span class="label">任务分类</span>
                <span class="value">{{ task.category }}</span>
              </div>
              <div class="info-item">
                <span class="label">发布者</span>
                <span class="value">{{ task.publisherName }}</span>
              </div>
              <div class="info-item" v-if="task.takerName">
                <span class="label">接单人</span>
                <span class="value">{{ task.takerName }}</span>
              </div>
            </div>
          </div>

          <div class="task-section">
            <h3 class="section-title">任务描述</h3>
            <p class="task-description">{{ task.description }}</p>
          </div>

          <div class="task-section" v-if="task.images && task.images.length">
            <h3 class="section-title">任务图片</h3>
            <div class="image-list">
              <img v-for="(img, index) in task.images" :key="index" :src="img" class="task-image" />
            </div>
          </div>
        </div>

        <div class="action-buttons">
          <button v-if="canTakeTask" class="btn primary" @click="takeTask">接单</button>
          <button v-if="String(task.status) === '1' && !isPublisher" class="btn success" @click="submitTask">提交完成</button>
          <button v-if="loginUserId" class="btn secondary" @click="collectTask">{{ isCollected ? '已收藏' : '收藏' }}</button>
          <button v-if="isPublisher && String(task.status) === '0'" class="btn danger" @click="cancelTask">取消任务</button>
          <button v-if="String(task.status) === '1' && !isPublisher" class="btn ghost" @click="toggleChat">联系对方</button>
        </div>

        <div class="progress-section" v-if="task.status !== undefined && String(task.status) !== '0' && String(task.status) !== '3'">
          <h3 class="section-title">任务进度</h3>
          <div class="progress-steps">
            <div class="step" :class="{ active: hasStatus('0'), completed: hasStatus('1') || hasStatus('2') }">
              <div class="step-num">1</div>
              <div class="step-text">任务发布</div>
            </div>
            <div class="step-line" :class="{ filled: hasStatus('1') || hasStatus('2') }"></div>
            <div class="step" :class="{ active: hasStatus('1'), completed: hasStatus('2') }">
              <div class="step-num">2</div>
              <div class="step-text">任务接单</div>
            </div>
            <div class="step-line" :class="{ filled: hasStatus('2') }"></div>
            <div class="step" :class="{ active: hasStatus('2') }">
              <div class="step-num">3</div>
              <div class="step-text">任务完成</div>
            </div>
          </div>
        </div>

        <div class="chat-section" v-if="showChat">
          <div class="chat-header">
            <h3>实时沟通</h3>
            <button class="close-btn" @click="toggleChat">&times;</button>
          </div>
          <div class="chat-box">
            <div class="msg-list" ref="msgListRef">
              <div class="msg-item" :class="{ me: item.fromUid === loginUserId }" v-for="(item, idx) in msgList" :key="idx">
                <div class="msg-avatar">{{ item.fromUid === loginUserId ? '我' : '对' }}</div>
                <div class="msg-content">
                  <div class="bubble">{{ item.content }}</div>
                  <div class="msg-time">{{ formatMessageTime(new Date()) }}</div>
                </div>
              </div>
              <div v-if="msgList.length === 0" class="empty-chat"><p>开始对话吧</p></div>
            </div>
            <div class="chat-input">
              <input v-model="content" @keyup.enter="send" placeholder="输入消息..." />
              <button @click="send" class="send-btn">发送</button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <FootBar />
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import api from '@/api'
import NavBar from '../components/NavBar.vue'
import FootBar from '../components/FootBar.vue'

const route = useRoute()
const router = useRouter()

const task = ref({
  id: null, title: '', price: 0, createTime: '', deadline: '', description: '',
  status: undefined, publisherName: '', category: '', takerName: '', acceptTime: '', userId: null
})

const loading = ref(true)
const error = ref('')
const isCollected = ref(false)
const canTakeTask = ref(false)
const isPublisher = ref(false)
const showChat = ref(false)
const msgList = ref([])
const content = ref('')
const loginUserId = ref(null)
const targetUserId = ref(null)
const msgListRef = ref(null)
let socket = null

const STATUS_MAP = {
  '0': { text: '待接单', class: 'tag-pending' },
  '1': { text: '已接单', class: 'tag-processing' },
  '2': { text: '已完成', class: 'tag-completed' },
  '3': { text: '已取消', class: 'tag-canceled' }
}

const getStatusText = (status) => { return STATUS_MAP[String(status)]?.text || '未知状态' }
const getStatusClass = (status) => { return STATUS_MAP[String(status)]?.class || 'tag-pending' }
const hasStatus = (status) => {
  const currentStatus = String(task.value.status)
  return currentStatus === status || (status === '0' && (currentStatus === '1' || currentStatus === '2')) || (status === '1' && currentStatus === '2')
}

const getTaskDetail = async () => {
  loading.value = true
  error.value = ''
  try {
    const taskId = route.params.id
    if (!taskId) { error.value = '任务ID不存在'; loading.value = false; return }
    const res = await api.get('/task/detail', {
      params: { id: taskId }
    })
    if (res.data.code === 200) {
      const data = res.data.data
      task.value = { ...data, id: data.id, price: data.money || 0, deadline: data.endTime, description: data.content, publisherName: data.userName || '匿名用户', category: data.type || '通用任务', userId: data.userId }
      isPublisher.value = data.userId === loginUserId.value
      canTakeTask.value = String(data.status) === '0' && !isPublisher.value
      targetUserId.value = data.userId
    } else { error.value = res.data.msg || '获取任务详情失败' }
  } catch (err) { error.value = '网络错误，请稍后重试' } finally { loading.value = false }
}

const cancelTask = async () => {
  if (!confirm('确定取消此任务吗？')) return
  try {
    const res = await api.post('/task/cancel', null, { params: { id: task.value.id } })
    if (res.data.code === 200) { task.value.status = 3; alert('取消成功') } else { alert(res.data.msg || '取消失败') }
  } catch (err) { alert('取消失败，请稍后重试') }
}

const takeTask = async () => {
  if (!confirm('确定要接此任务吗？')) return
  try {
    const res = await api.post('/task/takeTask', null, { params: { taskId: task.value.id } })
    if (res.data.code === 200) { alert('接单成功！'); task.value.status = 1; canTakeTask.value = false } else { alert(res.data.msg) }
  } catch (e) { alert('接单失败，请重试') }
}

const submitTask = async () => {
  if (!confirm('确定提交完成任务吗？')) return
  try {
    const res = await api.post('/task/submit', null, { params: { taskId: task.value.id } })
    if (res.data.code === 200) { alert('任务提交成功！'); task.value.status = 2 } else { alert(res.data.msg || '提交失败') }
  } catch (e) { alert('提交失败，请重试') }
}

const collectTask = async () => {
  if (!loginUserId.value) { alert('请先登录'); return }
  try {
    const url = isCollected.value ? '/task/uncollect' : '/task/collect'
    const res = await api.post(url, { taskId: task.value.id })
    if (res.data.code === 200) { isCollected.value = !isCollected.value; alert(isCollected.value ? '收藏成功' : '已取消收藏') } else { alert(res.data.msg || '操作失败') }
  } catch (err) { alert('收藏失败，请重试') }
}

const toggleChat = () => { showChat.value = !showChat.value }

const connect = () => {
  if (!loginUserId.value) return
  const token = localStorage.getItem('token')
  const wsUrl = `${import.meta.env.VITE_WS_URL}/ws/${loginUserId.value}?token=${token}`
  socket = new WebSocket(wsUrl)
  socket.onmessage = (event) => { const msg = JSON.parse(event.data); msgList.value.push(msg); scroll() }
  socket.onopen = () => { console.log("WebSocket connected") }
  socket.onclose = () => { console.log("WebSocket disconnected") }
}

const send = () => {
  if (!content.value.trim()) return
  if (!socket || socket.readyState !== WebSocket.OPEN) { alert("WebSocket 未连接！"); return }
  const msg = { fromUid: loginUserId.value, toUid: targetUserId.value, content: content.value }
  socket.send(JSON.stringify(msg))
  msgList.value.push({ ...msg })
  content.value = ''
  scroll()
}

const scroll = () => { nextTick(() => { if (msgListRef.value) { msgListRef.value.scrollTop = msgListRef.value.scrollHeight } }) }
const formatMessageTime = (date) => { return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }) }

const getLoginUser = async () => {
  try {
    const res = await api.get('/user/info')
    if (res.data.data) { loginUserId.value = res.data.data.id }
  } catch (e) { console.error('获取用户信息失败', e) }
}

const formatTime = (time) => {
  if (!time) return '--'
  const date = new Date(time)
  if (isNaN(date.getTime())) return time.substring(0, 16)
  return date.toLocaleString('zh-CN', { month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
}

onMounted(async () => { await getLoginUser(); connect(); getTaskDetail() })
onUnmounted(() => { if (socket) socket.close() })
</script>

<style scoped>
.task-detail-page {
  width: 100%;
  min-height: 100vh;
  background: var(--bg-page);
  padding: var(--space-lg) 0;
}

.loading-container,
.error-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 360px;
  background: var(--bg-card);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-md);
  padding: var(--space-xl);
  text-align: center;
}

.loading-container p,
.error-container p { color: var(--text-secondary); font-size: 0.9375rem; }
.error-container h3 { font-family: var(--font-display); font-size: 1.25rem; color: var(--text-primary); margin-bottom: 8px; }

.task-content { max-width: 800px; margin: 0 auto; }

/* 悬赏令详情 */
.task-card {
  background: var(--bg-card);
  border: 1px solid var(--border-card);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-card);
  padding: var(--space-xl);
  margin-bottom: var(--space-lg);
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: var(--space-md);
}

.task-title {
  font-family: var(--font-display);
  font-size: 1.75rem;
  font-weight: 500;
  color: var(--text-primary);
  margin: 0;
  flex: 1;
  line-height: 1.4;
  padding-right: 70px;
}

/* 状态印章 */
.status-stamp {
  padding: 6px 12px;
  border: 2px solid;
  border-radius: var(--radius-xs);
  font-size: 0.75rem;
  font-weight: 600;
  letter-spacing: 0.08em;
  transform: rotate(6deg);
  opacity: 0.78;
  line-height: 1;
  flex-shrink: 0;
}

.status-stamp.tag-pending { color: #D4956B; border-color: #D4956B; }
.status-stamp.tag-processing { color: #C4A46C; border-color: #C4A46C; }
.status-stamp.tag-completed { color: #7BA88F; border-color: #7BA88F; }
.status-stamp.tag-canceled { color: #C49595; border-color: #C49595; }

/* 悬赏金额大字 */
.bounty-hero {
  text-align: center;
  padding: 28px 0;
  margin-bottom: var(--space-lg);
  border-top: 1px double var(--border-card);
  border-bottom: 1px double var(--border-card);
}

.bounty-hero-label {
  display: block;
  font-family: var(--font-display);
  font-size: 0.8rem;
  color: var(--color-primary);
  letter-spacing: 0.5em;
  margin-bottom: 6px;
}

.bounty-hero-value {
  display: block;
  font-family: var(--font-display);
  font-size: 3rem;
  font-weight: 600;
  color: var(--text-primary);
  line-height: 1.1;
}

.task-info { margin-bottom: var(--space-lg); }

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 1px;
  background: var(--border-card);
  border: 1px solid var(--border-card);
  border-radius: var(--radius-xs);
  overflow: hidden;
}

.info-item {
  padding: 14px 16px;
  background: var(--bg-card);
}

.info-item .label { display: block; font-size: 0.65rem; color: var(--color-primary); text-transform: uppercase; letter-spacing: 0.08em; margin-bottom: 4px; }
.info-item .value { display: block; font-size: 0.9375rem; color: var(--text-primary); }

.task-section { margin-bottom: var(--space-lg); }

.section-title {
  font-family: var(--font-display);
  font-size: 1.125rem;
  font-weight: 500;
  color: var(--text-primary);
  margin-bottom: var(--space-sm);
  padding-bottom: 8px;
  border-bottom: 1px solid var(--border-light);
}

.task-description { font-size: 0.9375rem; line-height: 1.8; color: var(--text-secondary); margin: 0; white-space: pre-wrap; }

.image-list { display: flex; gap: var(--space-sm); flex-wrap: wrap; }
.task-image { width: 140px; height: 140px; object-fit: cover; border-radius: var(--radius-xs); border: 1px solid var(--border-card); }

.action-buttons { display: flex; gap: var(--space-sm); margin-bottom: var(--space-lg); flex-wrap: wrap; }
.action-buttons .btn { padding: 12px 28px; font-size: 0.9375rem; border-radius: var(--radius-sm); letter-spacing: 0.06em; }

.progress-section {
  background: var(--bg-card);
  border: 1px solid var(--border-card);
  border-radius: var(--radius-md);
  padding: var(--space-xl);
  margin-bottom: var(--space-lg);
}

.progress-steps { display: flex; align-items: center; justify-content: space-between; }
.step { display: flex; flex-direction: column; align-items: center; gap: 6px; z-index: 2; }
.step-num { width: 34px; height: 34px; border-radius: 50%; background: var(--bg-warm); color: var(--text-tertiary); display: flex; align-items: center; justify-content: center; font-size: 0.8125rem; font-weight: 500; transition: all var(--transition-smooth); }
.step.active .step-num { background: var(--color-primary); color: #FFF; }
.step.completed .step-num { background: var(--accent-green); color: #FFF; }
.step-text { font-size: 0.75rem; color: var(--text-tertiary); }
.step.active .step-text, .step.completed .step-text { color: var(--text-primary); font-weight: 500; }
.step-line { flex: 1; height: 2px; background: var(--border-light); margin: 0 12px; border-radius: 1px; }
.step-line.filled { background: var(--accent-green); }

.chat-section { background: var(--bg-card); border: 1px solid var(--border-card); border-radius: var(--radius-md); overflow: hidden; }
.chat-header { display: flex; justify-content: space-between; align-items: center; padding: 20px 24px; border-bottom: 1px solid var(--border-light); }
.chat-header h3 { font-family: var(--font-display); font-size: 1rem; margin: 0; color: var(--text-primary); }
.close-btn { background: none; border: none; font-size: 1.5rem; cursor: pointer; color: var(--text-tertiary); transition: color var(--transition-fast); }
.close-btn:hover { color: var(--text-primary); }
.chat-box { height: 380px; display: flex; flex-direction: column; }
.msg-list { flex: 1; background: var(--bg-page); padding: 24px; overflow-y: auto; display: flex; flex-direction: column; gap: var(--space-md); }
.empty-chat { flex: 1; display: flex; align-items: center; justify-content: center; color: var(--text-tertiary); }
.msg-item { display: flex; align-items: flex-end; gap: 10px; max-width: 75%; }
.msg-item.me { align-self: flex-end; flex-direction: row-reverse; }
.msg-avatar { width: 32px; height: 32px; border-radius: 50%; background: var(--bg-warm); color: var(--color-primary); display: flex; align-items: center; justify-content: center; font-size: 0.75rem; flex-shrink: 0; }
.msg-item.me .msg-avatar { background: var(--color-primary); color: #FFF; }
.bubble { max-width: 100%; padding: 10px 16px; border-radius: var(--radius-sm); background: var(--bg-white); border: 1px solid var(--border-light); font-size: 0.9375rem; line-height: 1.5; word-wrap: break-word; }
.msg-item.me .bubble { background: var(--color-primary); color: #FFF; border-color: var(--color-primary); }
.msg-time { font-size: 0.6875rem; color: var(--text-tertiary); margin-top: 4px; }
.chat-input { display: flex; gap: 12px; padding: 20px 24px; border-top: 1px solid var(--border-light); }
.chat-input input { flex: 1; padding: 10px 16px; border: 1px solid var(--border-light); border-radius: var(--radius-sm); font-size: 0.9375rem; outline: none; background: var(--bg-white); }
.chat-input input:focus { border-color: var(--color-primary-light); box-shadow: 0 0 0 3px var(--color-primary-bg); }
.send-btn { padding: 10px 20px; background: var(--color-primary); color: #FFF; border: none; border-radius: var(--radius-sm); cursor: pointer; font-size: 0.875rem; font-weight: 500; transition: all var(--transition-fast); }
.send-btn:hover { background: var(--color-primary-dark); }

@media (max-width: 768px) {
  .task-card { padding: var(--space-lg); }
  .task-title { font-size: 1.5rem; }
  .bounty-hero-value { font-size: 2.25rem; }
  .info-grid { grid-template-columns: 1fr; }
  .action-buttons { flex-direction: column; }
  .chat-box { height: 300px; }
}
</style>
