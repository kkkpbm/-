﻿﻿﻿﻿﻿<template>
  <AdminLayout>
    <div class="notifications-container">
      <div class="notifications-header">
        <h2>消息中心</h2>
        <button class="mark-all-read-btn" @click="markAllRead">
          <span class="btn-icon">✓</span> 全部已读
        </button>
      </div>
      
      <div v-if="loading" class="loading">
        <div class="loading-spinner"></div>
        <p>加载中...</p>
      </div>
      
      <div v-else-if="notifications.length === 0" class="empty-state">
        <div class="empty-icon">🔔</div>
        <h3>暂无消息</h3>
        <p>您还没有收到任何消息</p>
      </div>
      
      <div v-else class="notifications-list">
        <div 
          v-for="notification in notifications" 
          :key="notification.id" 
          class="notification-card" 
          :class="{ unread: !notification.read }"
        >
          <div class="notification-header">
            <h4 class="notification-title">{{ notification.title }}</h4>
            <span class="notification-time">{{ notification.time }}</span>
          </div>
          <div class="notification-body">
            <p class="notification-message">{{ notification.message }}</p>
          </div>
          <div class="notification-footer">
            <button 
              class="mark-read-btn" 
              v-if="!notification.read" 
              @click="markAsRead(notification.id)"
            >
              标记已读
            </button>
            <span class="read-status" v-else>
              已读
            </span>
          </div>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import AdminLayout from '../../components/AdminLayout.vue'
import api from '../../api/index.js'

const loading = ref(false)
const notifications = ref([])

// 获取当前登录的管理员 ID
const adminId = localStorage.getItem('userId')

// 从后端获取消息列表（数据库 + Redis）
const getMessageList = async () => {
  loading.value = true
  try {
    console.log('开始获取消息列表，adminId:', adminId)
    const res = await api.get('/message/list', {
      params: { userId: adminId }
    })
    console.log('获取消息列表响应:', res)
    if (res.data && res.data.data) {
      console.log('消息列表数据:', res.data.data)
      // 转成前端需要的格式
      notifications.value = res.data.data.map(item => ({
        id: item.id,
        title: item.type === 1 ? '任务通知' : '系统通知',
        message: item.content || '无内容',
        time: formatTime(item.createTime || new Date()),
        read: item.isRead === 1
      }))
      console.log('处理后的消息列表:', notifications.value)
    } else {
      console.log('没有消息数据')
      notifications.value = []
    }
  } catch (err) {
    console.error('获取消息列表失败', err)
    notifications.value = []
  } finally {
    loading.value = false
  }
}

// 标记单条已读
const markAsRead = async (id) => {
  try {
    await api.post('/message/read', null, {
      params: { id }
    })
    const obj = notifications.value.find(n => n.id === id)
    if (obj) obj.read = true
  } catch (err) {
    console.error('标记消息已读失败', err)
  }
}

// 全部已读
const markAllRead = async () => {
  try {
    for (const item of notifications.value) {
      if (!item.read) {
        await api.post('/message/read', null, {
          params: { id: item.id }
        })
        item.read = true
      }
    }
  } catch (err) {
    console.error('标记全部已读失败', err)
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
.notifications-container {
  background: var(--bg-white);
  border-radius: var(--radius-md);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.3);
  padding: 24px;
  border: 1px solid var(--border-light);
}

.notifications-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--border-light);
}

.notifications-header h2 {
  font-size: 1.25rem;
  font-weight: 500;
  color: var(--text-primary);
  margin: 0;
}

.mark-all-read-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  background: var(--color-primary);
  color: #FFF;
  border: none;
  border-radius: var(--radius-xs);
  font-size: 0.875rem;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.mark-all-read-btn:hover {
  background: var(--color-primary-light);
  box-shadow: 0 2px 8px rgba(177,116,78,0.25);
}

.btn-icon {
  font-size: 0.875rem;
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

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 0;
  text-align: center;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.empty-state h3 {
  font-size: 1.125rem;
  font-weight: 500;
  color: var(--text-primary);
  margin: 0 0 8px 0;
}

.empty-state p {
  font-size: 0.875rem;
  color: var(--text-tertiary);
  margin: 0;
}

.notifications-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.notification-card {
  border: 1px solid var(--border-light);
  border-radius: var(--radius-md);
  padding: 20px;
  background: var(--bg-card);
  transition: all var(--transition-fast);
}

.notification-card:hover {
  border-color: var(--color-primary-light);
  box-shadow: 0 4px 12px rgba(177,116,78,0.2);
}

.notification-card.unread {
  background: var(--color-primary-bg);
  border-left: 4px solid #409eff;
}

.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
}

.notification-title {
  font-size: 1rem;
  font-weight: 500;
  color: var(--text-primary);
  margin: 0;
  flex: 1;
}

.notification-time {
  font-size: 0.75rem;
  color: var(--text-tertiary);
  background: var(--bg-warm);
  padding: 2px 8px;
  border-radius: var(--radius-xs);
}

.notification-body {
  margin-bottom: 16px;
}

.notification-message {
  font-size: 0.875rem;
  color: var(--text-secondary);
  line-height: 1.5;
  margin: 0;
}

.notification-footer {
  display: flex;
  justify-content: flex-end;
  align-items: center;
}

.mark-read-btn {
  padding: 4px 12px;
  background: var(--color-primary);
  color: #FFF;
  border: none;
  border-radius: var(--radius-xs);
  font-size: 0.75rem;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.mark-read-btn:hover {
  background: var(--color-primary-light);
}

.read-status {
  font-size: 0.75rem;
  color: #67c23a;
  background: rgba(123,168,143,0.12);
  padding: 4px 12px;
  border-radius: var(--radius-xs);
  border: 1px solid #67c23a;
}

@media (max-width: 768px) {
  .notifications-container {
    padding: 16px;
  }
  
  .notifications-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .mark-all-read-btn {
    align-self: flex-end;
  }
}
</style>