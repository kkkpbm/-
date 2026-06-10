<template>
  <div class="user-center-page">
    <NavBar/>

    <section class="user-card">
      <div class="container">
        <div class="avatar-section">
          <div class="avatar-wrapper">
            <div class="avatar-inner" :class="{ 'is-uploading': uploading }">
              <img v-if="avatar" :src="avatar" class="avatar-img" alt="头像" />
              <div v-else class="avatar-img default-avatar">
                <span>{{ (nickname || '同').charAt(0) }}</span>
              </div>
              <div v-if="uploading" class="upload-overlay">
                <span class="upload-spinner"></span>
                <span v-if="uploadProgress > 0" class="upload-percent">{{ uploadProgress }}%</span>
              </div>
            </div>
            <label class="avatar-upload-btn" :class="{ disabled: uploading }">
              <input type="file" ref="fileInputRef" accept="image/jpeg,image/png,image/gif" @change="handleAvatarUpload" :disabled="uploading" />
              <span class="upload-icon">📷</span>
            </label>
          </div>
          <span class="avatar-change" @click="showEditModal = true">编辑资料</span>
        </div>
        <div class="info">
          <h3>{{ nickname }}</h3>
          <div class="info-list">
            <p>用户 ID：{{ userId || '---' }}</p>
            <p>积分：{{ score }}</p>
            <p>校园信誉：优秀</p>
          </div>
        </div>
      </div>
    </section>

    <section class="menu">
      <div class="container">
        <div class="menu-item" @click="router.push('/my-publish')">
          <span>我的订单</span>
          <span class="arrow">&rarr;</span>
        </div>
        <div class="menu-item" @click="goToCollection">
          <span>我的收藏</span>
          <span class="arrow">&rarr;</span>
        </div>
        <div class="menu-item" @click="goToNotifications">
          <span>消息中心</span>
          <span class="arrow">&rarr;</span>
        </div>
        <div class="menu-item" @click="showEditModal = true">
          <span>编辑资料</span>
          <span class="arrow">&rarr;</span>
        </div>
        <div class="menu-item" @click="showScoreLog = true">
          <span>积分记录</span>
          <span class="arrow">&rarr;</span>
        </div>
        <div class="menu-item" @click="showAbout = true">
          <span>关于平台</span>
          <span class="arrow">&rarr;</span>
        </div>
        <div class="menu-item logout" @click="handleLogout">
          <span>退出登录</span>
        </div>
      </div>
    </section>

    <FootBar/>

    <!-- 编辑资料弹窗 -->
    <div class="modal-mask" v-if="showEditModal" @click="showEditModal = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>编辑资料</h3>
          <button class="close-btn" @click="showEditModal = false">&times;</button>
        </div>
        <form @submit.prevent="handleUpdateProfile">
          <div class="modal-body">
            <div class="form-group modal-avatar-group">
              <label>头像</label>
              <div class="modal-avatar-wrapper">
                <img v-if="avatar" :src="avatar" class="modal-avatar-img" alt="头像" />
                <div v-else class="modal-avatar-img modal-default-avatar">
                  <span>{{ (nickname || '同').charAt(0) }}</span>
                </div>
                <div v-if="uploading" class="upload-overlay">
                  <span class="upload-spinner"></span>
                </div>
                <label class="modal-avatar-upload-btn" :class="{ disabled: uploading }">
                  <input type="file" ref="modalFileInputRef" accept="image/jpeg,image/png,image/gif" @change="handleModalAvatarUpload" :disabled="uploading" />
                  <span class="upload-icon">📷</span>
                </label>
              </div>
            </div>
            <div class="form-group">
              <label>昵称</label>
              <input v-model="editForm.nickname" placeholder="你的昵称" type="text" />
            </div>
            <div class="form-group">
              <label>手机号</label>
              <input v-model="editForm.phone" placeholder="手机号" type="tel" />
            </div>
            <div class="form-group">
              <label>新密码（不修改则留空）</label>
              <input v-model="editForm.password" placeholder="留空则不修改" type="password" />
            </div>
          </div>
          <div class="modal-footer">
            <button class="btn secondary" type="button" @click="showEditModal = false">取消</button>
            <button class="btn primary" type="submit" :disabled="submitting">保存</button>
          </div>
        </form>
      </div>
    </div>

    <!-- 积分记录弹窗 -->
    <div class="modal-mask" v-if="showScoreLog" @click="showScoreLog = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>积分记录</h3>
          <button class="close-btn" @click="showScoreLog = false">&times;</button>
        </div>
        <div class="modal-body score-log-body">
          <div v-if="scoreLogs.length === 0" class="empty-tip">暂无积分记录</div>
          <div v-for="log in scoreLogs" :key="log.id" class="score-item">
            <div class="score-info">
              <span class="score-remark">{{ log.remark || '积分变动' }}</span>
              <span class="score-time">{{ formatDateTime(log.createTime) }}</span>
            </div>
            <span class="score-value" :class="log.type === 0 ? 'plus' : 'minus'">
              {{ log.type === 0 ? '+' : '' }}{{ log.score }}
            </span>
          </div>
        </div>
      </div>
    </div>

    <!-- 关于平台弹窗 -->
    <div class="modal-mask" v-if="showAbout" @click="showAbout = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>关于校园悬赏</h3>
          <button class="close-btn" @click="showAbout = false">&times;</button>
        </div>
        <div class="modal-body" style="text-align: center; padding: 32px;">
          <p style="font-size: 48px; margin-bottom: 16px;">🎓</p>
          <h4 style="margin-bottom: 8px;">校园悬赏任务平台 v1.0</h4>
          <p style="color: var(--text-tertiary); line-height: 1.8;">
            连接校园需求，传递互助精神<br/>
            让每一份付出都有回报
          </p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import FootBar from '../components/FootBar.vue'
import NavBar from '../components/NavBar.vue'
import api from '../api'

const router = useRouter()

const nickname = ref('同学')
const userId = ref(null)
const score = ref(0)
const avatar = ref('')
const uploading = ref(false)
const uploadProgress = ref(0)
const showEditModal = ref(false)
const showScoreLog = ref(false)
const showAbout = ref(false)
const submitting = ref(false)
const scoreLogs = ref([])

const fileInputRef = ref(null)
const modalFileInputRef = ref(null)

const editForm = ref({
  nickname: '',
  phone: '',
  password: ''
})

const goToCollection = () => router.push('/my-collection')
const goToNotifications = () => router.push('/user-notifications')

const logout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('userRole')
  localStorage.removeItem('userId')
  router.push('/login')
}

const handleLogout = () => {
  logout()
}

const userinfo = async () => {
  try {
    const res = await api.get('/user/info')
    if (res.data.code === 200) {
      const data = res.data.data
      nickname.value = data.nickname || '同学'
      userId.value = data.id !== undefined ? Number(data.id) : null
      score.value = data.score || 0
      if (data.avatar) {
        avatar.value = data.avatar.startsWith('http') ? data.avatar : (import.meta.env.VITE_API_BASE_URL || '') + data.avatar
      } else {
        avatar.value = ''
      }
      editForm.value.nickname = nickname.value
      editForm.value.phone = data.phone || ''
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
}

const handleUpdateProfile = async () => {
  const data = {}
  if (editForm.value.nickname) data.nickname = editForm.value.nickname
  if (editForm.value.phone) data.phone = editForm.value.phone
  if (editForm.value.password) data.password = editForm.value.password

  if (Object.keys(data).length === 0) {
    alert('请填写要修改的信息')
    return
  }

  submitting.value = true
  try {
    const res = await api.post('/user/update', data)
    if (res.data.code === 200) {
      alert('资料更新成功')
      showEditModal.value = false
      editForm.value.password = ''
      await userinfo()
    } else {
      alert(res.data.msg || '更新失败')
    }
  } catch (error) {
    console.error('更新资料失败:', error)
    alert('更新失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}

const uploadAvatar = async (file) => {
  uploading.value = true
  uploadProgress.value = 0

  try {
    const formData = new FormData()
    formData.append('file', file)

    const res = await api.post('/user/upload/avatar', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })

    if (res.data.code === 200) {
      const path = res.data.data
      avatar.value = path.startsWith('http') ? path : (import.meta.env.VITE_API_BASE_URL || '') + path
      alert('头像上传成功')
    } else {
      alert(res.data.msg || '上传失败')
    }
  } catch (error) {
    console.error('上传头像失败:', error)
    alert('上传失败，请稍后重试')
  } finally {
    uploading.value = false
    uploadProgress.value = 0
  }
}

const handleAvatarUpload = (event) => {
  const file = event.target.files[0]
  if (file) {
    uploadAvatar(file).then(() => {
      if (fileInputRef.value) fileInputRef.value.value = ''
    })
  }
}

const handleModalAvatarUpload = (event) => {
  const file = event.target.files[0]
  if (file) {
    uploadAvatar(file).then(() => {
      if (modalFileInputRef.value) modalFileInputRef.value.value = ''
    })
  }
}

const loadScoreLogs = async () => {
  if (!userId.value) return
  try {
    const res = await api.get('/score/log', { params: { userId: userId.value } })
    if (res.data.code === 200) {
      scoreLogs.value = res.data.data || []
    }
  } catch (error) {
    console.error('获取积分记录失败', error)
  }
}

const formatDateTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  if (isNaN(date.getTime())) return String(time).substring(0, 16)
  
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  
  return `${month}-${day} ${hours}:${minutes}`
}

watch(showScoreLog, (newVal) => {
  if (newVal) {
    loadScoreLogs()
  }
})

onMounted(() => {
  userinfo()
})
</script>

<style scoped>
.user-center-page {
  width: 100%;
  min-height: 100vh;
  background: var(--bg-page);
}

.container { width: 92%; max-width: 720px; margin: 0 auto; }

.user-card { padding: var(--space-xl) 0; }

.user-card .container {
  display: flex;
  align-items: center;
  gap: 32px;
  background: var(--bg-white);
  border-radius: var(--radius-lg);
  padding: 40px;
  box-shadow: var(--shadow-card);
  border: 1px solid var(--border-light);
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}

.avatar-wrapper {
  position: relative;
}

.avatar-inner {
  position: relative;
  border-radius: 50%;
}

.avatar-img {
  width: 90px;
  height: 90px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid var(--bg-white);
  box-shadow: 0 4px 12px rgba(255, 107, 53, 0.15);
}

.avatar-img.default-avatar {
  background: linear-gradient(135deg, var(--bg-warm) 0%, var(--color-primary-bg) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.5rem;
  color: var(--color-primary);
  font-weight: 600;
}

.avatar-upload-btn {
  position: absolute;
  bottom: 0;
  right: 0;
  width: 28px;
  height: 28px;
  background: var(--color-primary);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all var(--transition-fast);
  box-shadow: 0 2px 8px rgba(255, 107, 53, 0.3);
  border: 2px solid var(--bg-white);
}

.avatar-upload-btn:hover {
  transform: scale(1.1);
  background: var(--color-primary-dark);
}

.avatar-upload-btn input {
  display: none;
}

.avatar-upload-btn.disabled {
  pointer-events: none;
  opacity: 0.5;
}

.upload-icon {
  font-size: 0.75rem;
}

.upload-overlay {
  position: absolute;
  inset: 0;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.45);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  z-index: 2;
}

.upload-spinner {
  width: 22px;
  height: 22px;
  border: 2px solid rgba(255, 255, 255, 0.35);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.7s linear infinite;
}

.upload-percent {
  color: #fff;
  font-size: 0.625rem;
  font-weight: 600;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.modal-avatar-group {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 24px;
}

.modal-avatar-wrapper {
  position: relative;
  width: 80px;
  height: 80px;
  border-radius: 50%;
  margin-top: 8px;
}

.modal-avatar-img {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid var(--bg-white);
  box-shadow: 0 4px 12px rgba(255, 107, 53, 0.15);
}

.modal-default-avatar {
  background: linear-gradient(135deg, var(--bg-warm) 0%, var(--color-primary-bg) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.5rem;
  color: var(--color-primary);
  font-weight: 600;
}

.modal-avatar-upload-btn {
  position: absolute;
  bottom: -2px;
  right: -2px;
  width: 28px;
  height: 28px;
  background: var(--color-primary);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all var(--transition-fast);
  box-shadow: 0 2px 8px rgba(255, 107, 53, 0.3);
  border: 2px solid var(--bg-white);
}

.modal-avatar-upload-btn:hover {
  transform: scale(1.1);
  background: var(--color-primary-dark);
}

.modal-avatar-upload-btn input {
  display: none;
}

.modal-avatar-upload-btn.disabled {
  pointer-events: none;
  opacity: 0.5;
}

.avatar-change {
  font-size: 0.8125rem;
  color: var(--color-primary);
  cursor: pointer;
  transition: color var(--transition-fast);
}

.avatar-change:hover { color: var(--color-primary-dark); }

.info h3 {
  font-family: var(--font-display);
  font-size: 1.5rem;
  font-weight: 500;
  color: var(--text-primary);
  margin-bottom: 12px;
}

.info-list p {
  font-size: 0.9375rem;
  color: var(--text-secondary);
  margin: 6px 0;
}

.menu { padding: var(--space-md) 0 var(--space-xl); }

.menu-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 18px 24px;
  background: var(--bg-white);
  margin-bottom: 8px;
  border-radius: var(--radius-sm);
  cursor: pointer;
  transition: all var(--transition-fast);
  box-shadow: var(--shadow-xs);
  border: 1px solid var(--border-light);
}

.menu-item:hover {
  background: var(--bg-warm);
  border-color: var(--color-primary-light);
}

.menu-item span:first-child {
  font-size: 0.9375rem;
  color: var(--text-primary);
}

.arrow { color: var(--text-tertiary); font-size: 0.875rem; }

.menu-item.logout {
  justify-content: center;
  color: var(--accent-rose);
  background: rgba(231, 76, 60, 0.06);
  border-color: transparent;
  margin-top: 16px;
}

.menu-item.logout:hover {
  background: rgba(231, 76, 60, 0.12);
  color: #C0392B;
}

.modal-mask {
  position: fixed;
  top: 0; left: 0;
  width: 100vw; height: 100vh;
  background: rgba(44,36,22,0.35);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
  backdrop-filter: blur(4px);
}

.modal-content {
  width: 90%;
  max-width: 480px;
  background: var(--bg-white);
  border-radius: var(--radius-lg);
  overflow: hidden;
  box-shadow: var(--shadow-lg);
  animation: scaleIn 0.25s ease-out;
}

.modal-header {
  padding: 22px 28px;
  border-bottom: 1px solid var(--border-light);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-header h3 {
  font-family: var(--font-display);
  font-size: 1.125rem;
  font-weight: 500;
  color: var(--text-primary);
  margin: 0;
}

.close-btn {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: var(--text-tertiary);
  width: 32px; height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-sm);
  transition: all var(--transition-fast);
}

.close-btn:hover {
  color: var(--text-primary);
  background: var(--bg-warm);
}

.modal-body { padding: 28px; }

.form-group { margin-bottom: 18px; }

.form-group label {
  display: block;
  margin-bottom: 6px;
  font-size: 0.8125rem;
  font-weight: 500;
  color: var(--text-primary);
}

.form-group input {
  width: 100%;
  padding: 10px 14px;
  border: 1px solid var(--border-light);
  border-radius: var(--radius-sm);
  font-size: 0.9375rem;
  transition: all var(--transition-fast);
}

.form-group input:focus {
  border-color: var(--color-primary-light);
  box-shadow: 0 0 0 3px var(--color-primary-bg);
  outline: none;
}

.modal-footer {
  padding: 18px 28px;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  border-top: 1px solid var(--border-light);
  background: var(--bg-muted);
}

.score-log-body { max-height: 360px; overflow-y: auto; }

.empty-tip {
  text-align: center;
  padding: 40px;
  color: var(--text-tertiary);
  font-size: 0.875rem;
}

.score-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 0;
  border-bottom: 1px solid var(--border-light);
}

.score-info { display: flex; flex-direction: column; gap: 4px; }

.score-remark { font-size: 0.875rem; color: var(--text-primary); }

.score-time { font-size: 0.75rem; color: var(--text-tertiary); }

.score-value { font-weight: 600; font-size: 1rem; }

.score-value.plus { color: var(--secondary); }
.score-value.minus { color: #E74C3C; }

@keyframes scaleIn {
  from { opacity: 0; transform: scale(0.95); }
  to { opacity: 1; transform: scale(1); }
}

@media (max-width: 768px) {
  .user-card .container {
    flex-direction: column;
    text-align: center;
    gap: 20px;
  }
}
</style>
