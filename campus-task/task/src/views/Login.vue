<template>
  <div class="login-page">
    <div class="login-container">
      <div class="login-left">
        <div class="campus-illustration">
          <div class="illustration-content">
            <div class="icon-book">📚</div>
            <div class="icon-graduation">🎓</div>
            <div class="icon-task">✓</div>
          </div>
          <h3>校园任务悬赏平台</h3>
          <p>连接校园需求，传递互助精神</p>
        </div>
      </div>
      <div class="login-right">
        <form class="login-form" @submit.prevent="submit">
          <div class="form-header">
            <h2>欢迎回来</h2>
            <p>登录后发布或接取任务</p>
          </div>

          <div class="message-area" :class="message.type" v-if="message.text">
            <span class="message-icon">{{ message.type === 'success' ? '✓' : '✕' }}</span>
            <span class="message-text">{{ message.text }}</span>
          </div>

          <div class="form-item" :class="{ error: errors.username }">
            <label>学号/用户名</label>
            <input
              v-model="form.username"
              type="text"
              placeholder="请输入学号或用户名"
              class="form-input"
              @input="clearError('username')"
            />
            <span class="field-error" v-if="errors.username">{{ errors.username }}</span>
          </div>

          <div class="form-item" :class="{ error: errors.password }">
            <div class="label-row">
              <label>密码</label>
              <a href="/forgot-password" class="forgot-password">忘记密码？</a>
            </div>
            <input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              class="form-input"
              @input="clearError('password')"
            />
            <span class="field-error" v-if="errors.password">{{ errors.password }}</span>
          </div>

          <div class="form-options">
            <label class="checkbox-label">
              <input type="checkbox" v-model="form.remember" />
              <span>记住我</span>
            </label>
          </div>

          <button class="login-btn" type="submit" :disabled="loading">
            <span v-if="loading" class="btn-loading">登录中...</span>
            <span v-else>登录校园平台</span>
          </button>

          <div class="form-footer">
            <span>还没有账号？</span>
            <a href="/regis" class="register-link">立即注册</a>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup name="Login">
import { ref, reactive, onMounted } from 'vue'
import api from '../api/index.js'
import { useRouter } from 'vue-router'

const router = useRouter()

// 页面加载时读取记住的用户名
const savedUser = localStorage.getItem('rememberedUser')
const form = ref({
  username: savedUser || '',
  password: '',
  remember: !!savedUser
})

const errors = reactive({
  username: '',
  password: ''
})

const message = ref({
  type: '',
  text: ''
})

const loading = ref(false)

const clearError = (field) => {
  errors[field] = ''
  message.value = { type: '', text: '' }
}

const showMessage = (type, text) => {
  message.value = { type, text }
  if (type === 'error') {
    setTimeout(() => {
      if (message.value.text === text) {
        message.value = { type: '', text: '' }
      }
    }, 4000)
  }
}

const submit = async () => {
  errors.username = ''
  errors.password = ''
  message.value = { type: '', text: '' }

  if (!form.value.username.trim()) {
    errors.username = '请输入用户名'
    return
  }
  if (!form.value.password) {
    errors.password = '请输入密码'
    return
  }

  loading.value = true

  try {
    const res = await api.post('/user/login', form.value)

    if (res.data.code === 200 && res.data.data && res.data.data.token) {
      localStorage.setItem('token', res.data.data.token)
      const role = res.data.data.user.role
      localStorage.setItem('userRole', role)
      localStorage.setItem('userId', res.data.data.user.id)

      // 记住密码：保存用户名到本地
      if (form.value.remember) {
        localStorage.setItem('rememberedUser', form.value.username)
      } else {
        localStorage.removeItem('rememberedUser')
      }

      showMessage('success', '登录成功！正在跳转...')

      setTimeout(() => {
        if (role === 1) {
          router.push('/admin-audit')
        } else {
          router.push('/home')
        }
      }, 800)
    } else {
      showMessage('error', res.data.msg || '登录失败，请检查账号密码')
    }

  } catch (err) {
    console.error('登录失败', err)
    const msg = err.response?.data?.msg
    if (msg) {
      showMessage('error', msg)
    } else if (err.response?.status === 401) {
      showMessage('error', '用户名或密码错误')
    } else if (err.response?.status === 500) {
      showMessage('error', '服务器错误，请稍后重试')
    } else {
      showMessage('error', '网络异常，请检查网络连接')
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  width: 100%; min-height: 100vh; display: flex; align-items: center; justify-content: center;
  background: linear-gradient(135deg, #FAFAFA 0%, #F0F4F0 30%, rgba(255, 107, 53, 0.08) 70%, #FAFAFA 100%);
  position: relative; overflow: hidden;
}
.login-page::before {
  content: ''; position: absolute; top: -200px; right: -200px;
  width: 500px; height: 500px; border-radius: 50%;
  background: radial-gradient(circle, rgba(255, 107, 53, 0.08), transparent);
}
.login-page::after {
  content: ''; position: absolute; bottom: -150px; left: -150px;
  width: 400px; height: 400px; border-radius: 50%;
  background: radial-gradient(circle, rgba(39, 174, 96, 0.06), transparent);
}

.login-container {
  display: flex; width: 920px; max-width: 94%;
  background: rgba(255, 255, 255, 0.7); backdrop-filter: blur(25px);
  border-radius: 28px; box-shadow: 0 12px 48px rgba(0,0,0,0.08);
  overflow: hidden; animation: fadeIn 0.5s ease;
  border: 1px solid rgba(255, 255, 255, 0.9);
}
@keyframes fadeIn { from { opacity: 0; transform: translateY(-20px); } to { opacity: 1; transform: translateY(0); } }

.login-left {
  flex: 1;
  background: linear-gradient(135deg, rgba(255, 107, 53, 0.25), rgba(39, 174, 96, 0.12), rgba(255, 107, 53, 0.15));
  color: var(--text-primary); display: flex; align-items: center; justify-content: center;
  padding: 48px 40px; position: relative; overflow: hidden;
}
.login-left::before {
  content: ''; position: absolute; top: -100px; right: -100px;
  width: 300px; height: 300px; border-radius: 50%;
  background: rgba(255,255,255,0.2);
}

.campus-illustration { text-align: center; position: relative; z-index: 1; }
.illustration-content { display: flex; justify-content: center; gap: 24px; margin-bottom: 28px; }
.icon-book, .icon-graduation, .icon-task {
  font-size: 44px; animation: float 3s ease-in-out infinite;
  filter: drop-shadow(0 4px 8px rgba(0,0,0,0.08));
}
.icon-book { animation-delay: 0s; }
.icon-graduation { animation-delay: 1s; }
.icon-task { animation-delay: 2s; }
@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

.campus-illustration h3 { font-family: var(--font-display); font-size: 1.625rem; font-weight: 400; margin-bottom: 12px; color: var(--text-primary); }
.campus-illustration p { font-size: 0.9375rem; color: var(--text-secondary); line-height: 1.6; }

.login-right { flex: 1; padding: 48px 44px; }

.form-header { text-align: center; margin-bottom: 28px; }
.form-header h2 { font-family: var(--font-display); font-size: 1.75rem; font-weight: 300; color: var(--text-primary); margin-bottom: 6px; }
.form-header p { font-size: 0.875rem; color: var(--text-tertiary); }

.message-area {
  display: flex; align-items: center; gap: 10px;
  padding: 12px 16px; border-radius: 12px;
  margin-bottom: 20px; font-size: 0.875rem;
  animation: slideIn 0.3s ease;
}
@keyframes slideIn { from { opacity: 0; transform: translateY(-10px); } to { opacity: 1; transform: translateY(0); } }
.message-area.success {
  background: rgba(39, 174, 96, 0.12);
  color: var(--secondary);
  border: 1px solid rgba(39, 174, 96, 0.3);
}
.message-area.error {
  background: rgba(231, 76, 60, 0.1);
  color: #E74C3C;
  border: 1px solid rgba(231, 76, 60, 0.25);
}
.message-icon { font-weight: 600; }
.message-text { flex: 1; }

.form-item { margin-bottom: 20px; position: relative; }
.form-item.error .form-input {
  border-color: #E74C3C;
  box-shadow: 0 0 0 3px rgba(231, 76, 60, 0.1);
}
.form-item.error .form-input:focus {
  border-color: #E74C3C;
  box-shadow: 0 0 0 3px rgba(231, 76, 60, 0.15);
}

.label-row { display: flex; justify-content: space-between; align-items: center; margin-bottom: 6px; }
.form-item label { display: block; margin-bottom: 6px; font-size: 0.8125rem; font-weight: 500; color: var(--text-primary); }
.forgot-password { font-size: 0.8125rem; color: var(--color-primary); text-decoration: none; }
.forgot-password:hover { color: var(--color-primary-dark); }

.form-input {
  width: 100%; height: 48px; padding: 0 16px;
  border: 1px solid var(--border-light); border-radius: 12px;
  font-size: 0.9375rem; transition: all var(--transition-fast);
  outline: none; background: rgba(255,255,255,0.6);
}
.form-input:focus { border-color: var(--color-primary-light); box-shadow: 0 0 0 3px var(--color-primary-bg); }

.field-error {
  display: block; font-size: 0.75rem; color: #E74C3C;
  margin-top: 6px; animation: shake 0.3s ease;
}
@keyframes shake {
  0%, 100% { transform: translateX(0); }
  25% { transform: translateX(-4px); }
  75% { transform: translateX(4px); }
}

.form-options { margin-bottom: 24px; }

.checkbox-label { display: flex; align-items: center; gap: 8px; font-size: 0.875rem; color: var(--text-secondary); cursor: pointer; }
.checkbox-label input[type="checkbox"] { width: 16px; height: 16px; accent-color: var(--color-primary); }

.login-btn {
  width: 100%; height: 50px;
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light));
  color: #FFF; border: none; border-radius: 50px;
  font-size: 1rem; font-weight: 500; cursor: pointer;
  transition: all var(--transition-smooth); margin-bottom: 20px;
  box-shadow: 0 8px 24px rgba(255, 107, 53, 0.3); font-family: var(--font-body);
}
.login-btn:hover:not(:disabled) { transform: translateY(-2px); box-shadow: 0 12px 32px rgba(255, 107, 53, 0.4); }
.login-btn:disabled { opacity: 0.7; cursor: not-allowed; transform: none; }
.btn-loading { display: inline-flex; align-items: center; gap: 8px; }

.form-footer { text-align: center; font-size: 0.875rem; color: var(--text-secondary); }
.register-link { color: var(--color-primary); text-decoration: none; font-weight: 500; }
.register-link:hover { color: var(--color-primary-dark); }

@media (max-width: 768px) {
  .login-container { flex-direction: column; }
  .login-left { padding: 40px 28px; }
  .login-right { padding: 36px 28px; }
  .icon-book, .icon-graduation, .icon-task { font-size: 36px; }
}
</style>
