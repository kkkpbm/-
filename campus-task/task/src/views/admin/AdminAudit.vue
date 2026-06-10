﻿﻿﻿﻿﻿<template>
  <AdminLayout>
    <div class="audit-container">
      <div class="audit-header">
        <h2>待审核任务</h2>
        <button class="refresh-btn" @click="getList">
          <span class="refresh-icon">↻</span> 刷新
        </button>
      </div>
      
      <div v-if="loading" class="loading">
        <div class="loading-spinner"></div>
        <p>加载中...</p>
      </div>
      
      <div v-else-if="waitList.length === 0" class="empty-state">
        <div class="empty-icon">📋</div>
        <h3>暂无待审核任务</h3>
        <p>所有任务均已审核</p>
      </div>
      
      <div v-else class="task-list">
        <div class="task-card" v-for="task in waitList" :key="task.id">
          <div class="task-header">
            <h4 class="task-title">{{ task.title }}</h4>
            <span class="task-id">任务ID: {{ task.id }}</span>
          </div>
          <div class="task-content">
            <p>{{ task.content }}</p>
          </div>
          <div class="task-info">
            <div class="info-item">
              <span class="info-label">金额：</span>
              <span class="info-value">¥{{ task.money.toFixed(2) }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">发布时间：</span>
              <span class="info-value">{{ task.createTime || '未知' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">发布用户：</span>
              <span class="info-value">{{ task.userId || '未知' }}</span>
            </div>
          </div>
          <div class="task-actions">
            <button class="pass-btn" @click="pass(task.id)">
              <span class="btn-icon">✓</span> 通过
            </button>
            <button class="reject-btn" @click="reject(task.id)">
              <span class="btn-icon">✗</span> 驳回
            </button>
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

const waitList = ref([])
const loading = ref(false)

onMounted(() => {
  getList()
})

const getList = async () => {
  loading.value = true
  try {
    const res = await api.get('/task/waitAudit')
    waitList.value = res.data.data || []
  } catch (error) {
    console.error('获取待审核任务失败', error)
    alert('获取待审核任务失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const pass = async (id) => {
  try {
    await api.post('/task/audit', null, {
      params: { taskId: id, auditStatus: 1 }
    })
    alert('审核通过成功')
    getList()
  } catch (error) {
    console.error('审核通过失败', error)
    alert('审核通过失败，请稍后重试')
  }
}

const reject = async (id) => {
  try {
    await api.post('/task/audit', null, {
      params: { taskId: id, auditStatus: 2 }
    })
    alert('审核驳回成功')
    getList()
  } catch (error) {
    console.error('审核驳回失败', error)
    alert('审核驳回失败，请稍后重试')
  }
}
</script>

<style scoped>
.audit-container {
  background: var(--bg-white);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-card);
  padding: 28px;
  border: 1px solid var(--border-light);
}

.audit-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--border-light);
}

.audit-header h2 {
  font-family: var(--font-display);
  font-size: 1.25rem;
  font-weight: 500;
  color: var(--text-primary);
  margin: 0;
}

.refresh-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 18px;
  background: var(--color-primary);
  color: #FFF;
  border: none;
  border-radius: var(--radius-sm);
  font-size: 0.8125rem;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.refresh-btn:hover { background: var(--color-primary-dark); }

.refresh-icon { font-size: 15px; }

.loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
}

.loading-spinner {
  width: 36px;
  height: 36px;
  border: 3px solid var(--border-light);
  border-top: 3px solid var(--color-primary);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
  margin-bottom: 16px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.loading p { color: var(--text-tertiary); font-size: 0.875rem; margin: 0; }

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 0;
  text-align: center;
}

.empty-icon { font-size: 56px; margin-bottom: 16px; opacity: 0.6; }

.empty-state h3 {
  font-family: var(--font-display);
  font-size: 1.125rem;
  font-weight: 500;
  color: var(--text-primary);
  margin: 0 0 8px 0;
}

.empty-state p { font-size: 0.875rem; color: var(--text-tertiary); margin: 0; }

.task-list { display: grid; gap: 16px; }

.task-card {
  border: 1px solid var(--border-light);
  border-radius: var(--radius-md);
  padding: 22px;
  transition: all var(--transition-smooth);
  background: var(--bg-white);
}

.task-card:hover {
  border-color: var(--color-primary-light);
  box-shadow: var(--shadow-sm);
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
}

.task-title {
  font-family: var(--font-display);
  font-size: 1rem;
  font-weight: 500;
  color: var(--text-primary);
  margin: 0;
  flex: 1;
}

.task-id {
  font-size: 0.75rem;
  color: var(--text-tertiary);
  background: var(--bg-warm);
  padding: 3px 10px;
  border-radius: 12px;
}

.task-content { margin-bottom: 16px; }

.task-content p {
  font-size: 0.875rem;
  color: var(--text-secondary);
  line-height: 1.6;
  margin: 0;
}

.task-info {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 1px;
  margin-bottom: 20px;
  background: var(--border-light);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-xs);
  overflow: hidden;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 12px 14px;
  background: var(--bg-card);
}

.info-label {
  font-size: 0.6875rem;
  color: var(--text-tertiary);
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.04em;
}

.info-value {
  font-size: 0.875rem;
  color: var(--text-primary);
  font-weight: 500;
}

.task-actions { display: flex; gap: 10px; justify-content: flex-end; }

.pass-btn, .reject-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 22px;
  border: none;
  border-radius: var(--radius-sm);
  font-size: 0.8125rem;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-smooth);
}

.pass-btn {
  background: var(--accent-green);
  color: #FFF;
}

.pass-btn:hover {
  background: #68997C;
  box-shadow: 0 2px 8px rgba(123,168,143,0.3);
}

.reject-btn {
  background: var(--accent-rose);
  color: #FFF;
}

.reject-btn:hover {
  background: #B08080;
  box-shadow: 0 2px 8px rgba(196,149,149,0.3);
}

.btn-icon { font-size: 14px; }

@media (max-width: 768px) {
  .audit-container { padding: 18px; }
  .task-info { grid-template-columns: 1fr; }
  .task-actions { flex-direction: column; }
  .pass-btn, .reject-btn { justify-content: center; }
}
</style>