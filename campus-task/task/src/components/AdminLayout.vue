<template>
  <div class="admin-layout">
    <div class="admin-header">
      <div class="header-left">
        <h1>校园任务管理系统</h1>
      </div>
      <div class="header-right">
        <div class="notification-wrapper" @click="toggleNotification">
          <div class="notification-icon">
            🔔
            <span v-if="unreadCount > 0" class="notification-badge">{{ unreadCount }}</span>
          </div>
        </div>
        <span class="admin-name">管理员</span>
        <button class="logout-btn" @click="logout">退出登录</button>
      </div>
    </div>
    <div class="admin-body">
      <div class="admin-sidebar">
        <ul class="sidebar-menu">
          <li class="menu-item" :class="{ active: currentRoute === '/admin-audit' }">
            <router-link to="/admin-audit">任务审核</router-link>
          </li>
          <li class="menu-item" :class="{ active: currentRoute === '/admin-users' }">
            <router-link to="/admin-users">用户管理</router-link>
          </li>
          <li class="menu-item" :class="{ active: currentRoute === '/admin-tasks' }">
            <router-link to="/admin-tasks">任务管理</router-link>
          </li>
          <li class="menu-item" :class="{ active: currentRoute === '/admin-points' }">
            <router-link to="/admin-points">积分商城</router-link>
          </li>
          <li class="menu-item" :class="{ active: currentRoute === '/admin-takeaway' }">
            <router-link to="/admin-takeaway">校园外卖</router-link>
          </li>
          <li class="menu-item" :class="{ active: currentRoute === '/admin-statistics' }">
            <router-link to="/admin-statistics">数据统计</router-link>
          </li>
          <li class="menu-item" :class="{ active: currentRoute === '/admin-notifications' }">
            <router-link to="/admin-notifications">消息中心</router-link>
          </li>
        </ul>
      </div>
      <div class="admin-content">
        <slot></slot>
      </div>
    </div>
    
    <!-- 通知弹窗 -->
    <div class="notification-popup" v-if="showNotification">
      <div class="notification-header">
        <h3>消息通知</h3>
        <button class="mark-all-read" @click="markAllRead">全部已读</button>
      </div>
      <div class="notification-list">
        <div v-if="notifications.length === 0" class="empty-notification">
          <p>暂无消息</p>
        </div>
        <div 
          v-for="notification in notifications" 
          :key="notification.id" 
          class="notification-item" 
          :class="{ unread: !notification.read }"
          @click="markAsRead(notification.id)"
        >
          <div class="notification-content">
            <p class="notification-title">{{ notification.title }}</p>
            <p class="notification-message">{{ notification.message }}</p>
            <p class="notification-time">{{ notification.time }}</p>
          </div>
          <div class="notification-status" v-if="!notification.read">
            <span class="unread-dot"></span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import api from '../api/index.js'

const router = useRouter()
const route = useRoute()

const currentRoute = computed(() => route.path)
const showNotification = ref(false)
const notifications = ref([])
const unreadCount = ref(0)
const loading = ref(false)

const logout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('userRole')
  router.push('/login')
}

const toggleNotification = () => {
  showNotification.value = !showNotification.value
  if (showNotification.value) {
    fetchMessages()
  }
}

const fetchMessages = async () => {
  loading.value = true
  try {
    const userId = localStorage.getItem('userId')
    console.log('开始获取消息列表，userId:', userId)
    const res = await api.get('/message/list', { params: { userId } })
    console.log('获取消息列表响应:', res)
    if (res.data && res.data.data) {
      console.log('消息列表数据:', res.data.data)
      notifications.value = res.data.data.map(msg => ({
        id: msg.id,
        title: msg.type === 1 ? '任务通知' : '系统通知',
        message: msg.content || '无内容',
        time: formatTime(msg.createTime || new Date()),
        read: msg.isRead === 1
      }))
      console.log('处理后的消息列表:', notifications.value)
    } else {
      console.log('没有消息数据')
      notifications.value = []
    }
  } catch (error) {
    console.error('获取消息列表失败', error)
    notifications.value = []
  } finally {
    loading.value = false
  }
}

const fetchUnreadCount = async () => {
  try {
    // 修复：从登录信息获取 userId，不是写死 1
    const userId = localStorage.getItem('userId')
    const res = await api.get('/message/unread', { params: { userId } })
    console.log('获取未读消息数量响应:', res)
    if (res.data && res.data.data !== undefined) {
      unreadCount.value = Number(res.data.data)
      console.log('未读消息数量:', unreadCount.value)
    }
  } catch (error) {
    console.error('获取未读消息数量失败', error)
  }
}

const markAsRead = async (id) => {
  try {
    await api.post('/message/read', null, { params: { id } })
    const notification = notifications.value.find(n => n.id === id)
    if (notification) {
      notification.read = true
    }
    fetchUnreadCount()
  } catch (error) {
    console.error('标记消息已读失败', error)
  }
}

const markAllRead = async () => {
  try {
    for (const notification of notifications.value) {
      if (!notification.read) {
        await api.post('/message/read', null, { params: { id: notification.id } })
        notification.read = true
      }
    }
    fetchUnreadCount()
  } catch (error) {
    console.error('标记全部已读失败', error)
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

// 模拟WebSocket连接（实际项目中应该使用真实的WebSocket）
let ws = null
let messageInterval = null

const connectWebSocket = () => {
  // 这里模拟WebSocket连接，实际项目中应该连接真实的WebSocket服务
  console.log('WebSocket connected')
  // 模拟每30秒检查一次新消息
  messageInterval = setInterval(() => {
    fetchUnreadCount()
    // 同时更新消息列表
    if (showNotification.value) {
      fetchMessages()
    }
  }, 30000)
}

const disconnectWebSocket = () => {
  if (ws) {
    ws.close()
    ws = null
  }
  if (messageInterval) {
    clearInterval(messageInterval)
    messageInterval = null
  }
}

onMounted(() => {
  fetchUnreadCount()
  connectWebSocket()
})

onUnmounted(() => {
  disconnectWebSocket()
})

// 监听路由变化，关闭通知弹窗
watch(() => route.path, () => {
  showNotification.value = false
})
</script>

<style scoped>
.admin-layout {
  display: flex; flex-direction: column; min-height: 100vh;
  background: var(--bg-page); font-family: var(--font-body); position: relative;
}

.admin-header {
  display: flex; justify-content: space-between; align-items: center;
  padding: 0 28px; height: 60px;
  background: rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
  color: var(--text-primary);
}

.header-left h1 {
  font-family: var(--font-display); font-size: 1.1rem; font-weight: 500;
  margin: 0; color: var(--text-primary); letter-spacing: 0.04em;
}

.header-right { display: flex; align-items: center; gap: 18px; }

.notification-wrapper {
  position: relative; cursor: pointer; padding: 6px;
  border-radius: 12px; transition: all var(--transition-fast); color: var(--text-secondary);
}
.notification-wrapper:hover { color: var(--color-primary); background: var(--color-primary-bg); }

.notification-icon { font-size: 18px; position: relative; display: flex; }

.notification-badge {
  position: absolute; top: -6px; right: -8px;
  background: var(--accent-rose); color: #FFF; border-radius: 50%;
  width: 16px; height: 16px; font-size: 0.625rem;
  display: flex; align-items: center; justify-content: center; font-weight: 600;
}

.admin-name { font-size: 0.875rem; color: var(--text-tertiary); }

.logout-btn {
  padding: 7px 16px; background: transparent; color: var(--text-secondary);
  border: 1px solid var(--border-light); border-radius: 12px;
  font-size: 0.8125rem; cursor: pointer; transition: all var(--transition-fast);
}
.logout-btn:hover { background: var(--bg-warm); color: var(--text-primary); border-color: var(--border-medium); }

.admin-body { display: flex; flex: 1; }

.admin-sidebar {
  width: 210px;
  background: rgba(255, 255, 255, 0.5);
  backdrop-filter: blur(15px);
  border-right: 1px solid rgba(0, 0, 0, 0.04);
}

.sidebar-menu { list-style: none; padding: 12px 0; margin: 0; }

.menu-item a {
  display: block; padding: 14px 24px; color: var(--text-secondary);
  text-decoration: none; transition: all var(--transition-fast);
  font-size: 0.875rem; font-weight: 400; border-radius: 0;
}
.menu-item a:hover { background: var(--color-primary-bg); color: var(--color-primary); }
.menu-item.active a {
  background: var(--color-primary-bg); color: var(--color-primary);
  font-weight: 500; border-right: 2px solid var(--color-primary);
}

.admin-content { flex: 1; padding: 28px; overflow-y: auto; background: transparent; }

/* 通知弹窗 */
.notification-popup {
  position: absolute; top: 72px; right: 28px; width: 340px;
  background: rgba(255, 255, 255, 0.95); backdrop-filter: blur(25px);
  border: 1px solid rgba(255, 255, 255, 0.9);
  border-radius: var(--radius-lg); box-shadow: var(--shadow-lg);
  z-index: 1000; max-height: 400px; overflow: hidden;
  display: flex; flex-direction: column;
}

.notification-header {
  display: flex; justify-content: space-between; align-items: center;
  padding: 16px; border-bottom: 1px solid var(--border-light);
}
.notification-header h3 { font-size: 0.9375rem; font-weight: 500; color: var(--text-primary); margin: 0; }

.mark-all-read {
  padding: 5px 14px; background: var(--color-primary); color: #FFF;
  border: none; border-radius: 50px; font-size: 0.75rem; cursor: pointer;
  transition: all var(--transition-fast);
}
.mark-all-read:hover { background: var(--color-primary-dark); }

.notification-list { flex: 1; overflow-y: auto; max-height: 340px; }

.empty-notification { padding: 40px 20px; text-align: center; color: var(--text-tertiary); font-size: 0.875rem; }

.notification-item {
  display: flex; align-items: flex-start; padding: 14px 16px;
  border-bottom: 1px solid var(--border-light); cursor: pointer;
  transition: background var(--transition-fast);
}
.notification-item:hover { background: var(--color-primary-bg); }
.notification-item.unread { background: var(--color-primary-bg); border-left: 3px solid var(--color-primary); }

.notification-content { flex: 1; margin-right: 12px; }
.notification-title { font-size: 0.875rem; font-weight: 500; color: var(--text-primary); margin: 0 0 4px; }
.notification-message { font-size: 0.8125rem; color: var(--text-secondary); margin: 0 0 6px; line-height: 1.4; }
.notification-time { font-size: 0.6875rem; color: var(--text-tertiary); margin: 0; }

.notification-status { display: flex; align-items: flex-start; padding-top: 4px; }
.unread-dot { width: 6px; height: 6px; border-radius: 50%; background: var(--color-primary); }

@media (max-width: 768px) {
  .admin-body { flex-direction: column; }
  .admin-sidebar { width: 100%; border-right: none; border-bottom: 1px solid var(--border-light); }
  .sidebar-menu { display: flex; overflow-x: auto; }
  .menu-item a { white-space: nowrap; }
  .admin-content { padding: 20px; }
  .notification-popup { width: calc(100% - 40px); right: 20px; }
}
</style>