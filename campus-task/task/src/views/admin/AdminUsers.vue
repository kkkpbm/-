<template>
  <AdminLayout>
    <div class="users-container">
      <div class="users-header">
        <h2>用户管理</h2>
        <div class="header-actions">
          <input
            type="text"
            v-model="searchKeyword"
            placeholder="搜索用户名或昵称"
            class="search-input"
            @input="handleSearch"
          />
        </div>
      </div>

      <div v-if="loading" class="loading">
        <div class="loading-spinner"></div>
        <p>加载中...</p>
      </div>

      <div v-else-if="users.length === 0" class="empty-state">
        <div class="empty-icon">👥</div>
        <h3>暂无用户数据</h3>
        <p>系统中还没有用户</p>
      </div>

      <div v-else class="users-table-container">
        <table class="users-table">
          <thead>
            <tr>
              <th>用户ID</th>
              <th>用户名</th>
              <th>用户昵称</th>
              <th>角色</th>
              <th>注册时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="user in users" :key="user.id">
              <td>{{ user.id }}</td>
              <td>{{ user.username }}</td>
              <td>{{ user.nickname }}</td>
              <td>
                <span class="role-tag" :class="user.role === 1 ? 'admin' : 'user'">
                  {{ user.role === 1 ? '管理员' : '普通用户' }}
                </span>
              </td>
              <td>{{ user.createTime || '未知' }}</td>
              <td>
                <button class="action-btn edit-btn" @click="editUser(user)">编辑</button>
                <button class="action-btn delete-btn" @click="deleteUser(user.id)">删除</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- 编辑用户弹窗 -->
      <div class="modal-mask" v-if="showEditModal" @click="showEditModal = false">
        <div class="modal-content" @click.stop>
          <div class="modal-header">
            <h3>编辑用户</h3>
            <button class="close" @click="showEditModal = false">&times;</button>
          </div>
          <div class="modal-body">
            <div class="form-item">
              <label>昵称</label>
              <input v-model="editForm.nickname" type="text" />
            </div>
            <div class="form-item">
              <label>手机号</label>
              <input v-model="editForm.phone" type="tel" />
            </div>
          </div>
          <div class="modal-footer">
            <button class="btn-cancel" @click="showEditModal = false">取消</button>
            <button class="btn-submit" @click="saveEditUser">保存</button>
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

const users = ref([])
const allUsers = ref([])
const loading = ref(false)
const searchKeyword = ref('')
const showEditModal = ref(false)
const editForm = ref({ id: null, nickname: '', phone: '' })

onMounted(() => {
  getUsers()
})

const getUsers = async () => {
  loading.value = true
  try {
    const token = localStorage.getItem('token')
    const res = await api.get('/user/admin/users/list', {
      headers: { Authorization: 'Bearer ' + token }
    })
    allUsers.value = res.data.data.list || []
    applySearch()
  } catch (error) {
    console.error('获取用户列表失败', error)
    alert('获取用户失败：' + (error.response?.data?.msg || '权限不足或token过期'))
  } finally {
    loading.value = false
  }
}

const applySearch = () => {
  if (searchKeyword.value) {
    const kw = searchKeyword.value.toLowerCase()
    users.value = allUsers.value.filter(u =>
      (u.username && u.username.toLowerCase().includes(kw)) ||
      (u.nickname && u.nickname.toLowerCase().includes(kw))
    )
  } else {
    users.value = [...allUsers.value]
  }
}

const handleSearch = () => { applySearch() }

const editUser = (user) => {
  editForm.value = {
    id: user.id,
    nickname: user.nickname || '',
    phone: user.phone || ''
  }
  showEditModal.value = true
}

const saveEditUser = async () => {
  try {
    const token = localStorage.getItem('token')
    const body = { nickname: editForm.value.nickname }
    if (editForm.value.phone) body.phone = editForm.value.phone
    await api.post('/user/update', body, {
      headers: { Authorization: 'Bearer ' + token }
    })
    alert('用户信息更新成功')
    showEditModal.value = false
    getUsers()
  } catch (error) {
    alert('更新失败')
  }
}

const deleteUser = async (userId) => {
  if (confirm('确定要删除这个用户吗？')) {
    try {
      const token = localStorage.getItem('token')
      await api.delete(`/user/${userId}`, {
        headers: { Authorization: 'Bearer ' + token }
      })
      alert('用户删除成功')
      getUsers()
    } catch (error) {
      console.error('删除用户失败', error)
      alert('删除用户失败，请稍后重试')
    }
  }
}
</script>

<style scoped>
.users-container {
  background: var(--bg-white);
  border-radius: var(--radius-md);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.3);
  padding: 24px;
  border: 1px solid var(--border-light);
}

.users-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--border-light);
}

.users-header h2 {
  font-size: 1.25rem;
  font-weight: 500;
  color: var(--text-primary);
  margin: 0;
}

.header-actions { display: flex; gap: 12px; }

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

.loading { display: flex; flex-direction: column; align-items: center; justify-content: center; padding: 60px 0; }

.loading-spinner {
  width: 40px; height: 40px;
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

.loading p { color: var(--text-tertiary); font-size: 0.875rem; margin: 0; }

.empty-state { display: flex; flex-direction: column; align-items: center; justify-content: center; padding: 80px 0; text-align: center; }

.empty-icon { font-size: 64px; margin-bottom: 16px; }

.empty-state h3 { font-size: 1.125rem; font-weight: 500; color: var(--text-primary); margin: 0 0 8px 0; }

.empty-state p { font-size: 0.875rem; color: var(--text-tertiary); margin: 0; }

.users-table-container { overflow-x: auto; }

.users-table { width: 100%; border-collapse: collapse; font-size: 0.875rem; }

.users-table th, .users-table td { padding: 12px 16px; text-align: left; border-bottom: 1px solid var(--border-light); color: var(--text-primary); }

.users-table th { background: var(--bg-card); font-weight: 500; color: var(--text-primary); }

.users-table tr:hover { background: var(--bg-card); }

.role-tag { padding: 4px 12px; border-radius: 20px; font-size: 0.75rem; font-weight: 500; }

.role-tag.admin { background: var(--color-primary-bg); color: #409eff; border: 1px solid #409eff; }

.role-tag.user { background: rgba(123,168,143,0.12); color: #67c23a; border: 1px solid #67c23a; }

.action-btn { padding: 4px 12px; border: none; border-radius: var(--radius-xs); font-size: 0.75rem; cursor: pointer; transition: all var(--transition-fast); margin-right: 8px; }

.edit-btn { background: var(--color-primary); color: #FFF; }

.edit-btn:hover { background: var(--color-primary-light); box-shadow: 0 2px 8px rgba(177,116,78,0.25); }

.delete-btn { background: var(--accent-rose); color: #FFF; }

.delete-btn:hover { background: #B08080; box-shadow: 0 2px 8px rgba(196,149,149,0.25); }

.modal-mask {
  position: fixed; top: 0; left: 0; width: 100vw; height: 100vh;
  background: rgba(44,36,22,0.35);
  display: flex; align-items: center; justify-content: center;
  z-index: 9999;
  backdrop-filter: blur(4px);
}

.modal-content {
  width: 90%; max-width: 480px;
  background: var(--bg-white);
  border-radius: var(--radius-lg);
  overflow: hidden;
  box-shadow: var(--shadow-lg);
}

.modal-header { padding: 22px 28px; border-bottom: 1px solid var(--border-light); display: flex; justify-content: space-between; align-items: center; }

.modal-header h3 { font-size: 1.125rem; font-weight: 500; color: var(--text-primary); margin: 0; }

.close { background: none; border: none; font-size: 1.5rem; cursor: pointer; color: var(--text-tertiary); }

.modal-body { padding: 28px; }

.form-item { margin-bottom: 18px; }

.form-item label { display: block; margin-bottom: 6px; font-size: 0.8125rem; font-weight: 500; color: var(--text-primary); }

.form-item input { width: 100%; padding: 10px 14px; border: 1px solid var(--border-light); border-radius: var(--radius-sm); font-size: 0.875rem; }

.form-item input:focus { border-color: var(--color-primary-light); outline: none; }

.modal-footer { padding: 18px 28px; display: flex; justify-content: flex-end; gap: 10px; border-top: 1px solid var(--border-light); }

.btn-cancel { padding: 10px 20px; border: 1px solid var(--border-light); background: var(--bg-white); border-radius: var(--radius-sm); cursor: pointer; }

.btn-submit { padding: 10px 24px; background: var(--color-primary); color: #FFF; border: none; border-radius: var(--radius-sm); cursor: pointer; }

@media (max-width: 768px) {
  .users-container { padding: 16px; }
  .users-header { flex-direction: column; align-items: flex-start; gap: 12px; }
  .header-actions { width: 100%; }
  .search-input { width: 100%; }
  .users-table { font-size: 0.75rem; }
  .users-table th, .users-table td { padding: 8px 12px; }
}
</style>
