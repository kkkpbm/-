﻿﻿﻿﻿﻿<template>
  <AdminLayout>
    <div class="tasks-container">
      <div class="tasks-header">
        <h2>任务管理</h2>
        <div class="header-actions">
          <input 
            type="text" 
            v-model="searchKeyword" 
            placeholder="搜索任务标题" 
            class="search-input"
            @input="handleSearch"
          />
          <select v-model="statusFilter" class="filter-select" @change="handleFilter">
            <option value="all">全部状态</option>
            <option value="0">待审核</option>
            <option value="1">已通过</option>
            <option value="2">已驳回</option>
          </select>
        </div>
      </div>
      
      <div v-if="loading" class="loading">
        <div class="loading-spinner"></div>
        <p>加载中...</p>
      </div>
      
      <div v-else-if="tasks.length === 0" class="empty-state">
        <div class="empty-icon">📋</div>
        <h3>暂无任务数据</h3>
        <p>系统中还没有任务</p>
      </div>
      
      <div v-else class="tasks-table-container">
        <table class="tasks-table">
          <thead>
            <tr>
              <th>任务ID</th>
              <th>标题</th>
              <th>金额</th>
              <th>发布用户</th>
              <th>状态</th>
              <th>发布时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="task in tasks" :key="task.id">
              <td>{{ task.id }}</td>
              <td class="task-title">{{ task.title }}</td>
              <td>¥{{ task.money.toFixed(2) }}</td>
              <td>{{ task.userId || '未知' }}</td>
              <td>
                <span class="status-tag" :class="getStatusClass(task.status)">
                  {{ getStatusText(task.status) }}
                </span>
              </td>
              <td>{{ task.createTime || '未知' }}</td>
              <td>
                <button class="action-btn view-btn" @click="viewTask(task)">
                  查看
                </button>
                <button class="action-btn delete-btn" @click="deleteTask(task.id)">
                  删除
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import AdminLayout from '../../components/AdminLayout.vue'
import api from '../../api/index.js'

const tasks = ref([])
const loading = ref(false)
const searchKeyword = ref('')
const statusFilter = ref('all')

onMounted(() => {
  getTasks()
})

const allTasks = ref([])

const getTasks = async () => {
  loading.value = true
  try {
    const res = await api.get('/task/list', { params: { page: 1, size: 100 } })
    const data = res.data.data
    allTasks.value = data.list || data || []
    applyFilters()
  } catch (error) {
    console.error('获取任务列表失败', error)
  } finally {
    loading.value = false
  }
}

const applyFilters = () => {
  let list = [...allTasks.value]
  if (searchKeyword.value) {
    const kw = searchKeyword.value.toLowerCase()
    list = list.filter(t => t.title && t.title.toLowerCase().includes(kw))
  }
  if (statusFilter.value !== 'all') {
    list = list.filter(t => String(t.auditStatus) === statusFilter.value)
  }
  tasks.value = list
}

const getStatusClass = (status) => {
  switch (status) {
    case 0: return 'pending'
    case 1: return 'approved'
    case 2: return 'rejected'
    default: return ''
  }
}

const getStatusText = (status) => {
  switch (status) {
    case 0: return '待审核'
    case 1: return '已通过'
    case 2: return '已驳回'
    default: return '未知'
  }
}

const handleSearch = () => { applyFilters() }
const handleFilter = () => { applyFilters() }

const viewTask = (task) => {
  window.open(`/task/detail/${task.id}`, '_blank')
}

const deleteTask = async (taskId) => {
  if (confirm('确定要删除这个任务吗？')) {
    try {
      const token = localStorage.getItem('token')
      await api.delete(`/task/${taskId}`, {
        headers: { Authorization: 'Bearer ' + token }
      })
      alert('任务删除成功')
      getTasks()
    } catch (error) {
      console.error('删除任务失败', error)
      alert('删除任务失败，请稍后重试')
    }
  }
}
</script>

<style scoped>
.tasks-container {
  background: var(--bg-white);
  border-radius: var(--radius-md);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.3);
  padding: 24px;
  border: 1px solid var(--border-light);
}

.tasks-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--border-light);
}

.tasks-header h2 {
  font-size: 1.25rem;
  font-weight: 500;
  color: var(--text-primary);
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.search-input {
  padding: 8px 16px;
  border: 1px solid var(--border-light);
  border-radius: var(--radius-xs);
  font-size: 0.875rem;
  width: 200px;
  transition: all var(--transition-fast);
  background: var(--bg-card);
  color: var(--text-primary);
}

.search-input:focus {
  outline: none;
  border-color: var(--color-primary-light);
  box-shadow: 0 0 0 2px rgba(177,116,78,0.2);
}

.filter-select {
  padding: 8px 16px;
  border: 1px solid var(--border-light);
  border-radius: var(--radius-xs);
  font-size: 0.875rem;
  background: var(--bg-card);
  color: var(--text-primary);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.filter-select:focus {
  outline: none;
  border-color: var(--color-primary-light);
  box-shadow: 0 0 0 2px rgba(177,116,78,0.2);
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

.tasks-table-container {
  overflow-x: auto;
}

.tasks-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.875rem;
}

.tasks-table th,
.tasks-table td {
  padding: 12px 16px;
  text-align: left;
  border-bottom: 1px solid var(--border-light);
  color: var(--text-primary);
}

.tasks-table th {
  background: var(--bg-card);
  font-weight: 500;
  color: var(--text-primary);
}

.tasks-table tr:hover {
  background: var(--bg-card);
}

.task-title {
  max-width: 300px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  color: var(--text-primary);
}

.status-tag {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 0.75rem;
  font-weight: 500;
  border: 1px solid;
}

.status-tag.pending {
  background: var(--color-primary-bg);
  color: #409eff;
  border-color: var(--color-primary-light);
}

.status-tag.approved {
  background: rgba(123,168,143,0.12);
  color: #67c23a;
  border-color: var(--accent-green);
}

.status-tag.rejected {
  background: rgba(196,149,149,0.12);
  color: #f56c6c;
  border-color: var(--accent-rose);
}

.action-btn {
  padding: 4px 12px;
  border: none;
  border-radius: var(--radius-xs);
  font-size: 0.75rem;
  cursor: pointer;
  transition: all var(--transition-fast);
  margin-right: 8px;
}

.view-btn {
  background: var(--color-primary);
  color: #FFF;
}

.view-btn:hover {
  background: var(--color-primary-light);
  box-shadow: 0 2px 8px rgba(177,116,78,0.25);
}

.delete-btn {
  background: var(--accent-rose);
  color: #FFF;
}

.delete-btn:hover {
  background: #B08080;
  box-shadow: 0 2px 8px rgba(196,149,149,0.25);
}

@media (max-width: 768px) {
  .tasks-container {
    padding: 16px;
  }
  
  .tasks-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .header-actions {
    width: 100%;
    flex-direction: column;
  }
  
  .search-input,
  .filter-select {
    width: 100%;
  }
  
  .tasks-table {
    font-size: 0.75rem;
  }
  
  .tasks-table th,
  .tasks-table td {
    padding: 8px 12px;
  }
  
  .task-title {
    max-width: 150px;
  }
}
</style>