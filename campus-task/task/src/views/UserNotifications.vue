<template>
  <div class="user-notifications">
    <NavBar />
    
    <div class="page-header">
      <button class="back-btn" @click="$router.push('/user-center')">← 返回</button>
      <h1 class="page-title">消息中心</h1>
      <button class="mark-all-read-btn" @click="markAllRead">全部已读</button>
    </div>

    <div class="notifications-content">
      <div v-if="loading" class="loading">加载中...</div>

      <div v-else-if="notifications.length === 0" class="empty-state">
        <div class="empty-icon">🔔</div>
        <p>暂无消息</p>
      </div>

      <div v-else class="notifications-list">
        <div
          class="notification-card"
          :class="{ unread: !item.read }"
          v-for="item in notifications"
          :key="item.id"
        >
          <div class="notification-header">
            <h4 class="notification-title">{{ item.title }}</h4>
            <span class="notification-time">{{ item.time }}</span>
          </div>
          <div class="notification-body">
            <p class="notification-message">{{ item.message }}</p>
          </div>
          <div class="notification-footer">
            <button
              v-if="!item.read"
              class="mark-read-btn"
              @click="markAsRead(item.id)"
            >
              标记已读
            </button>
            <span v-else class="read-status">已读</span>
          </div>
        </div>
      </div>
    </div>
    
    <FootBar />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/api'
import NavBar from '@/components/NavBar.vue'
import FootBar from '@/components/FootBar.vue'

const loading = ref(false)
const notifications = ref([])
const userId = localStorage.getItem('userId')

const getMessageList = async () => {
  loading.value = true
  try {
    const res = await api.get('/message/list', {
      params: { userId }
    })
    if (res.data && res.data.data) {
      notifications.value = res.data.data.map(item => ({
        id: item.id,
        title: item.type === 1 ? '任务通知' : '系统通知',
        message: item.content || '无内容',
        time: formatTime(item.createTime || new Date()),
        read: item.isRead === 1
      }))
    } else {
      notifications.value = []
    }
  } catch (err) {
    console.error('获取消息列表失败', err)
    notifications.value = []
  } finally {
    loading.value = false
  }
}

const markAsRead = async (id) => {
  try {
    await api.post('/message/read', null, { params: { id } })
    const obj = notifications.value.find(n => n.id === id)
    if (obj) obj.read = true
  } catch (err) {
    console.error('标记已读失败', err)
  }
}

const markAllRead = async () => {
  try {
    for (const item of notifications.value) {
      if (!item.read) {
        await api.post('/message/read', null, { params: { id: item.id } })
        item.read = true
      }
    }
  } catch (err) {
    console.error('全部已读失败', err)
  }
}

const formatTime = (timeString) => {
  if (!timeString) return '未知时间'
  const now = new Date()
  const messageTime = new Date(timeString)
  const diff = now - messageTime
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)

  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 7) return `${days}天前`
  return messageTime.toLocaleDateString()
}

onMounted(() => {
  getMessageList()
})
</script>

<style scoped>
.user-notifications { width: 100%; min-height: 100vh; background: linear-gradient(135deg, #FAFAFA 0%, #F5F7F5 100%); padding-top: var(--space-sm); }

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--space-md) var(--space-lg);
  margin-bottom: var(--space-md);
}

.back-btn {
  background: transparent;
  border: 1px solid var(--border-light);
  font-size: 0.875rem;
  color: var(--text-secondary);
  cursor: pointer;
  padding: 8px 16px;
  border-radius: var(--radius-sm);
  transition: all var(--transition-fast);
}

.back-btn:hover {
  border-color: var(--color-primary-light);
  color: var(--color-primary);
}

.page-title {
  font-family: var(--font-display);
  font-size: 1.375rem;
  font-weight: 500;
  color: var(--text-primary);
  margin: 0;
}

.mark-all-read-btn {
  padding: 8px 20px;
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light));
  color: #FFF;
  border: none;
  border-radius: var(--radius-sm);
  font-size: 0.8125rem;
  cursor: pointer;
  transition: all var(--transition-fast);
  box-shadow: 0 4px 16px rgba(255, 107, 53, 0.3);
}

.mark-all-read-btn:hover { 
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 107, 53, 0.4); 
}

.notifications-content { padding: 0 var(--space-lg); max-width: 700px; margin: 0 auto; }

.loading { 
  text-align: center; 
  padding: 60px; 
  color: var(--text-tertiary); 
  background: rgba(255, 255, 255, 0.6);
  backdrop-filter: blur(10px);
  border-radius: var(--radius-lg);
  margin-bottom: var(--space-md);
}

.empty-state { 
  text-align: center; 
  padding: 80px; 
  color: var(--text-tertiary);
  background: rgba(255, 255, 255, 0.6);
  backdrop-filter: blur(10px);
  border-radius: var(--radius-lg);
  border: 1px solid rgba(255, 255, 255, 0.8);
}

.empty-icon { font-size: 3rem; opacity: 0.3; margin-bottom: var(--space-sm); }

.notifications-list { display: flex; flex-direction: column; gap: var(--space-md); }

.notification-card {
  background: rgba(255, 255, 255, 0.6);
  backdrop-filter: blur(10px);
  border-radius: var(--radius-lg);
  padding: var(--space-md);
  border: 1px solid rgba(255, 255, 255, 0.8);
  transition: all var(--transition-smooth);
  box-shadow: var(--shadow-xs);
}

.notification-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.notification-card.unread {
  border-left: 4px solid var(--color-primary);
  background: rgba(255, 107, 53, 0.06);
}

.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-sm);
}

.notification-title {
  font-size: 0.9375rem;
  font-weight: 500;
  color: var(--text-primary);
  margin: 0;
}

.notification-time {
  font-size: 0.75rem;
  color: var(--text-tertiary);
}

.notification-body { margin-bottom: var(--space-sm); }

.notification-message {
  font-size: 0.875rem;
  color: var(--text-secondary);
  line-height: 1.7;
  margin: 0;
}

.notification-footer { display: flex; justify-content: flex-end; }

.mark-read-btn {
  padding: 6px 16px;
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light));
  color: #FFF;
  border: none;
  border-radius: var(--radius-sm);
  font-size: 0.75rem;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.mark-read-btn:hover { 
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(255, 107, 53, 0.3); 
}

.read-status {
  font-size: 0.75rem;
  color: var(--status-completed);
}

@media (max-width: 768px) {
  .page-header { padding: var(--space-md); }
  .notifications-content { padding: 0 var(--space-md); }
  .notification-card { padding: var(--space-sm); }
}
</style>
