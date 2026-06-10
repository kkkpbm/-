<template>
  <div class="forgot-page">
    <div class="forgot-container">
      <div class="forgot-card">
        <div class="back-link">
          <a href="/login">&larr; 返回登录</a>
        </div>
        <div class="card-header">
          <h2>找回密码</h2>
          <p>通过注册邮箱重置你的密码</p>
        </div>

        <!-- 消息提示 -->
        <div class="message-area" :class="message.type" v-if="message.text">
          <span class="message-icon">{{ message.type === 'success' ? '✓' : '✕' }}</span>
          <span class="message-text">{{ message.text }}</span>
        </div>

        <!-- 步骤1：输入邮箱 -->
        <div v-if="step === 1" class="form-area">
          <div class="form-item" :class="{ error: errors.email }">
            <label>注册邮箱</label>
            <input v-model="form.email" type="email" placeholder="请输入注册时使用的QQ邮箱" class="form-input" @input="clearError('email')" />
            <span class="field-error" v-if="errors.email">{{ errors.email }}</span>
          </div>
          <button class="submit-btn" @click="sendResetCode" :disabled="sendingCode">
            <span v-if="sendingCode">发送中...</span>
            <span v-else>发送验证码</span>
          </button>
        </div>

        <!-- 步骤2：输入验证码和新密码 -->
        <div v-else class="form-area">
          <div class="form-item" :class="{ error: errors.email }">
            <label>注册邮箱</label>
            <div class="email-display">{{ form.email }}</div>
          </div>

          <div class="form-item" :class="{ error: errors.code }">
            <label>验证码</label>
            <div class="code-row">
              <input v-model="form.code" type="text" placeholder="6位验证码" class="form-input code-input" maxlength="6" ref="codeInputRef" @input="clearError('code')" />
              <button class="resend-btn" type="button" :disabled="countdown > 0" @click="sendResetCode">
                <span v-if="countdown > 0">{{ countdown }}s</span>
                <span v-else>重新发送</span>
              </button>
            </div>
            <span class="field-error" v-if="errors.code">{{ errors.code }}</span>
          </div>

          <div class="form-item" :class="{ error: errors.password }">
            <label>新密码</label>
            <input v-model="form.password" type="password" placeholder="6-20位，须含大小写字母和数字" class="form-input" @input="clearError('password')" />
            <span class="field-error" v-if="errors.password">{{ errors.password }}</span>
          </div>

          <div class="form-item" :class="{ error: errors.confirmPwd }">
            <label>确认新密码</label>
            <input v-model="form.confirmPwd" type="password" placeholder="再次输入新密码" class="form-input" @input="clearError('confirmPwd')" />
            <span class="field-error" v-if="errors.confirmPwd">{{ errors.confirmPwd }}</span>
          </div>

          <button class="submit-btn" @click="resetPassword" :disabled="loading">
            <span v-if="loading">重置中...</span>
            <span v-else>重置密码</span>
          </button>
        </div>

        <div class="form-footer">
          <span>想起密码了？</span>
          <a href="/login" class="login-link">立即登录</a>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onBeforeUnmount, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import api from '../api/index.js'

const router = useRouter()
const step = ref(1)

const form = ref({
  email: '',
  code: '',
  password: '',
  confirmPwd: ''
})

const errors = reactive({
  email: '',
  code: '',
  password: '',
  confirmPwd: ''
})

const message = ref({ type: '', text: '' })
const sendingCode = ref(false)
const loading = ref(false)
const countdown = ref(0)
let countdownTimer = null
const codeInputRef = ref(null)

const clearError = (field) => { errors[field] = ''; message.value = { type: '', text: '' } }

const showMessage = (type, text) => {
  message.value = { type, text }
  if (type === 'error') setTimeout(() => { if (message.value.text === text) message.value = { type: '', text: '' } }, 4000)
}

const startCountdown = () => {
  countdown.value = 60
  countdownTimer = setInterval(() => { countdown.value--; if (countdown.value <= 0) { clearInterval(countdownTimer); countdownTimer = null } }, 1000)
}

const sendResetCode = async () => {
  const email = form.value.email.trim()
  if (!email) { errors.email = '请输入邮箱'; return }
  if (!/^[\w.-]+@[\w.-]+\.\w+$/.test(email)) { errors.email = '邮箱格式不正确'; return }

  sendingCode.value = true
  try {
    const res = await api.post('/user/forgot-password', { email })
    if (res.data.code === 200) {
      showMessage('success', '验证码已发送，请查收邮箱')
      startCountdown()
      if (step.value === 1) {
        step.value = 2
        nextTick(() => codeInputRef.value?.focus())
      }
    } else {
      showMessage('error', res.data.msg || '发送失败')
    }
  } catch (err) {
    showMessage('error', '发送失败，请稍后重试')
  } finally {
    sendingCode.value = false
  }
}

const resetPassword = async () => {
  errors.code = ''; errors.password = ''; errors.confirmPwd = ''

  const code = form.value.code.trim()
  const password = form.value.password
  const confirmPwd = form.value.confirmPwd

  if (!code) { errors.code = '请输入验证码'; return }
  if (!/^\d{6}$/.test(code)) { errors.code = '验证码为6位数字'; return }
  if (!password) { errors.password = '请输入新密码'; return }
  if (password.length < 6 || password.length > 20) { errors.password = '密码长度6-20位'; return }

  let hasUpper = false, hasLower = false, hasDigit = false
  for (const c of password) { if (c >= 'A' && c <= 'Z') hasUpper = true; if (c >= 'a' && c <= 'z') hasLower = true; if (c >= '0' && c <= '9') hasDigit = true }
  if (!hasUpper || !hasLower || !hasDigit) { errors.password = '密码须含大小写字母和数字'; return }

  if (password !== confirmPwd) { errors.confirmPwd = '两次密码不一致'; return }

  loading.value = true
  try {
    const res = await api.post('/user/reset-password', {
      email: form.value.email.trim(),
      code: code,
      newPassword: password
    })
    if (res.data.code === 200) {
      showMessage('success', '密码重置成功！正在跳转登录...')
      setTimeout(() => router.push('/login'), 1500)
    } else {
      showMessage('error', res.data.msg || '重置失败')
    }
  } catch (err) {
    showMessage('error', '网络异常，请稍后重试')
  } finally {
    loading.value = false
  }
}

onBeforeUnmount(() => { if (countdownTimer) { clearInterval(countdownTimer); countdownTimer = null } })
</script>

<style scoped>
.forgot-page {
  width: 100%; min-height: 100vh; display: flex; align-items: center; justify-content: center;
  background: linear-gradient(135deg, #FAFAFA 0%, #F0F4F0 30%, rgba(255, 107, 53, 0.06) 70%, #FAFAFA 100%);
}
.forgot-container { width: 100%; max-width: 420px; padding: 20px; }
.forgot-card {
  background: rgba(255,255,255,0.85); backdrop-filter: blur(20px);
  border-radius: 24px; padding: 36px 32px;
  box-shadow: 0 8px 40px rgba(0,0,0,0.06);
  border: 1px solid rgba(255,255,255,0.9);
  animation: fadeIn 0.4s ease;
}
@keyframes fadeIn { from { opacity: 0; transform: translateY(-12px); } to { opacity: 1; transform: translateY(0); } }
.back-link { margin-bottom: 20px; }
.back-link a { color: var(--text-tertiary); text-decoration: none; font-size: 0.875rem; transition: color 0.2s; }
.back-link a:hover { color: var(--color-primary); }
.card-header { text-align: center; margin-bottom: 24px; }
.card-header h2 { font-size: 1.5rem; font-weight: 400; color: var(--text-primary); margin-bottom: 6px; }
.card-header p { font-size: 0.875rem; color: var(--text-tertiary); }

.message-area {
  display: flex; align-items: center; gap: 8px;
  padding: 10px 14px; border-radius: 10px; margin-bottom: 16px; font-size: 0.8125rem;
}
.message-area.success { background: rgba(39,174,96,0.1); color: var(--secondary); border: 1px solid rgba(39,174,96,0.25); }
.message-area.error { background: rgba(231,76,60,0.08); color: #E74C3C; border: 1px solid rgba(231,76,60,0.2); }

.form-area { margin-bottom: 8px; }
.form-item { margin-bottom: 16px; }
.form-item label { display: block; margin-bottom: 6px; font-size: 0.8125rem; font-weight: 500; color: var(--text-primary); }
.form-input {
  width: 100%; height: 44px; padding: 0 14px;
  border: 1px solid var(--border-light); border-radius: 12px;
  font-size: 0.875rem; outline: none; background: rgba(255,255,255,0.6);
  transition: border-color 0.2s, box-shadow 0.2s;
}
.form-input:focus { border-color: var(--color-primary-light); box-shadow: 0 0 0 3px var(--color-primary-bg); }

.email-display {
  padding: 10px 14px; background: rgba(0,0,0,0.03); border-radius: 10px;
  font-size: 0.875rem; color: var(--text-secondary); word-break: break-all;
}

.code-row { display: flex; gap: 10px; }
.code-input { flex: 1; }
.resend-btn {
  width: 90px; height: 44px; flex-shrink: 0;
  background: var(--bg-warm); color: var(--color-primary);
  border: 1px solid rgba(255,107,53,0.2); border-radius: 12px;
  font-size: 0.75rem; cursor: pointer; transition: all 0.2s;
}
.resend-btn:hover:not(:disabled) { background: rgba(255,107,53,0.12); }
.resend-btn:disabled { opacity: 0.5; cursor: not-allowed; }

.field-error { display: block; font-size: 0.75rem; color: #E74C3C; margin-top: 5px; }

.submit-btn {
  width: 100%; height: 48px;
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light));
  color: #FFF; border: none; border-radius: 50px;
  font-size: 0.9375rem; font-weight: 500; cursor: pointer;
  transition: all 0.3s; margin-top: 4px;
  box-shadow: 0 6px 20px rgba(255,107,53,0.3);
}
.submit-btn:hover:not(:disabled) { transform: translateY(-2px); box-shadow: 0 10px 28px rgba(255,107,53,0.4); }
.submit-btn:disabled { opacity: 0.6; cursor: not-allowed; }

.form-footer { text-align: center; margin-top: 20px; font-size: 0.875rem; color: var(--text-secondary); }
.login-link { color: var(--color-primary); text-decoration: none; font-weight: 500; }
.login-link:hover { color: var(--color-primary-dark); }
</style>
