<template>
  <div class="register-page">
    <div class="register-container">
      <div class="register-left">
        <div class="campus-illustration">
          <div class="illustration-content">
            <div class="icon-student">👨‍🎓</div>
            <div class="icon-friends">👥</div>
            <div class="icon-success">🎉</div>
          </div>
          <h3>加入校园社区</h3>
          <p>开启你的校园互助之旅</p>
        </div>
      </div>
      <div class="register-right">
        <form class="register-form" @submit.prevent="submit">
          <div class="form-header">
            <h2>创建账号</h2>
            <p>成为校园任务平台的一员</p>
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
              placeholder="请输入学号或设置用户名"
              class="form-input"
              @input="clearError('username')"
            />
            <span class="field-error" v-if="errors.username">{{ errors.username }}</span>
          </div>

          <div class="form-item" :class="{ error: errors.nickname }">
            <label>昵称 <span class="optional">(可选)</span></label>
            <input
              v-model="form.nickname"
              type="text"
              placeholder="请输入你的昵称（默认使用用户名）"
              class="form-input"
              @input="clearError('nickname')"
            />
            <span class="field-error" v-if="errors.nickname">{{ errors.nickname }}</span>
          </div>

          <div class="form-item" :class="{ error: errors.password }">
            <label>密码</label>
            <input
              v-model="form.password"
              type="password"
              placeholder="6-20位，须含大小写字母和数字"
              class="form-input"
              @input="clearError('password')"
            />
            <div class="password-strength" v-if="form.password">
              <div class="strength-bar">
                <div class="strength-fill" :class="passwordStrength.level" :style="{ width: passwordStrength.width }"></div>
              </div>
              <span class="strength-text" :class="passwordStrength.level">{{ passwordStrength.text }}</span>
            </div>
            <span class="field-error" v-if="errors.password">{{ errors.password }}</span>
          </div>

          <div class="form-item" :class="{ error: errors.confirmPwd }">
            <label>确认密码</label>
            <input
              v-model="form.confirmPwd"
              type="password"
              placeholder="请再次输入密码"
              class="form-input"
              @input="clearError('confirmPwd')"
            />
            <span class="field-error" v-if="errors.confirmPwd">{{ errors.confirmPwd }}</span>
          </div>

          <div class="form-item" :class="{ error: errors.phone }">
            <label>手机号</label>
            <input
              v-model="form.phone"
              type="tel"
              placeholder="请输入手机号"
              class="form-input"
              @input="clearError('phone')"
            />
            <span class="field-error" v-if="errors.phone">{{ errors.phone }}</span>
          </div>

          <div class="form-item" :class="{ error: errors.email }">
            <label>QQ邮箱 <span class="required">*</span></label>
            <input
              v-model="form.email"
              type="email"
              placeholder="请输入QQ邮箱（如 123456789@qq.com）"
              class="form-input"
              @input="clearError('email')"
            />
            <span class="field-error" v-if="errors.email">{{ errors.email }}</span>
          </div>

          <div class="form-item" :class="{ error: errors.code }">
            <label>验证码 <span class="required">*</span></label>
            <div class="code-row">
              <input
                v-model="form.code"
                type="text"
                placeholder="请输入6位验证码"
                class="form-input code-input"
                maxlength="6"
                ref="codeInputRef"
                @input="clearError('code')"
              />
              <button
                class="send-code-btn"
                type="button"
                :disabled="countdown > 0 || codeSending"
                @click="sendCode"
              >
                <span v-if="codeSending">发送中...</span>
                <span v-else-if="countdown > 0">{{ countdown }}s后重发</span>
                <span v-else>获取验证码</span>
              </button>
            </div>
            <span class="field-error" v-if="errors.code">{{ errors.code }}</span>
          </div>

          <div class="form-item" :class="{ error: errors.agree }">
            <label class="checkbox-label">
              <input type="checkbox" v-model="form.agree" @change="clearError('agree')" />
              <span>我已阅读并同意<a href="#" class="terms-link" @click.prevent>用户协议</a>和<a href="#" class="terms-link" @click.prevent>隐私政策</a></span>
            </label>
            <span class="field-error" v-if="errors.agree">{{ errors.agree }}</span>
          </div>

          <button class="register-btn" type="submit" :disabled="loading">
            <span v-if="loading" class="btn-loading">注册中...</span>
            <span v-else>注册并加入</span>
          </button>

          <div class="form-footer">
            <span>已有账号？</span>
            <a href="/login" class="login-link">立即登录</a>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup name="Regis">
import { ref, reactive, computed, onBeforeUnmount, nextTick } from 'vue'
import api from '../api/index.js'
import { useRouter } from 'vue-router'

const router = useRouter()

const form = ref({
  username: '',
  email: '',
  code: '',
  nickname: '',
  password: '',
  confirmPwd: '',
  phone: '',
  agree: false
})

const errors = reactive({
  username: '',
  email: '',
  code: '',
  nickname: '',
  password: '',
  confirmPwd: '',
  phone: '',
  agree: ''
})

const message = ref({
  type: '',
  text: ''
})

const loading = ref(false)
const codeSending = ref(false)
const countdown = ref(0)
let countdownTimer = null
const codeInputRef = ref(null)

const passwordStrength = computed(() => {
  const pwd = form.value.password
  if (!pwd) return { level: '', text: '', width: '0%' }

  let score = 0
  if (pwd.length >= 6) score++
  if (pwd.length >= 8) score++
  if (pwd.length >= 12) score++
  if (/[a-z]/.test(pwd)) score++
  if (/[A-Z]/.test(pwd)) score++
  if (/[0-9]/.test(pwd)) score++
  if (/[^a-zA-Z0-9]/.test(pwd)) score++

  if (score <= 2) return { level: 'weak', text: '弱', width: '33%' }
  if (score <= 4) return { level: 'medium', text: '中等', width: '66%' }
  return { level: 'strong', text: '强', width: '100%' }
})

const clearError = (field) => {
  errors[field] = ''
  if (field !== 'agree') {
    message.value = { type: '', text: '' }
  }
}

const showMessage = (type, text) => {
  message.value = { type, text }
  if (type === 'error') {
    setTimeout(() => {
      if (message.value.text === text) {
        message.value = { type: '', text: '' }
      }
    }, 5000)
  }
}

const sendCode = async () => {
  const email = form.value.email.trim()
  if (!email) {
    errors.email = '请先输入邮箱'
    return
  }
  if (!/^[\w.-]+@[\w.-]+\.\w+$/.test(email)) {
    errors.email = '邮箱格式不正确'
    return
  }

  codeSending.value = true
  try {
    const res = await api.post('/user/send-code', { email })
    if (res.data.code === 200) {
      showMessage('success', '验证码已发送，请查收QQ邮箱')
      // 清空验证码输入框并聚焦
      form.value.code = ''
      nextTick(() => codeInputRef.value?.focus())
      // 60秒倒计时
      countdown.value = 60
      countdownTimer = setInterval(() => {
        countdown.value--
        if (countdown.value <= 0) {
          clearInterval(countdownTimer)
          countdownTimer = null
        }
      }, 1000)
    } else {
      showMessage('error', res.data.msg || '发送失败')
    }
  } catch (err) {
    showMessage('error', '发送失败，请稍后重试')
  } finally {
    codeSending.value = false
  }
}

const submit = async () => {
  errors.username = ''
  errors.email = ''
  errors.code = ''
  errors.nickname = ''
  errors.password = ''
  errors.confirmPwd = ''
  errors.phone = ''
  errors.agree = ''
  message.value = { type: '', text: '' }

  const username = form.value.username.trim()
  const email = form.value.email.trim()
  const code = form.value.code.trim()

  // 邮箱校验
  if (!email) {
    errors.email = '请输入QQ邮箱'
    return
  }
  if (!/^[\w.-]+@[\w.-]+\.\w+$/.test(email)) {
    errors.email = '邮箱格式不正确'
    return
  }

  // 验证码校验
  if (!code) {
    errors.code = '请输入验证码'
    return
  }
  if (!/^\d{6}$/.test(code)) {
    errors.code = '验证码为6位数字'
    return
  }

  if (!username) {
    errors.username = '请输入用户名'
    return
  }
  if (username.length < 3 || username.length > 20) {
    errors.username = '用户名长度必须在3-20个字符之间'
    return
  }
  if (!/^[a-zA-Z0-9_]+$/.test(username)) {
    errors.username = '用户名只能包含字母、数字和下划线'
    return
  }

  if (!form.value.password) {
    errors.password = '请输入密码'
    return
  }
  if (form.value.password.length < 6 || form.value.password.length > 20) {
    errors.password = '密码长度必须在6-20个字符之间'
    return
  }
  let hasUpper = false, hasLower = false, hasDigit = false
  for (const c of form.value.password) {
    if (c >= 'A' && c <= 'Z') hasUpper = true
    if (c >= 'a' && c <= 'z') hasLower = true
    if (c >= '0' && c <= '9') hasDigit = true
  }
  if (!hasUpper || !hasLower || !hasDigit) {
    errors.password = '密码必须包含大写字母、小写字母和数字'
    return
  }

  if (form.value.password !== form.value.confirmPwd) {
    errors.confirmPwd = '两次密码不一致'
    return
  }

  if (form.value.phone && !/^1[3-9]\d{9}$/.test(form.value.phone)) {
    errors.phone = '手机号格式不正确'
    return
  }

  if (!form.value.agree) {
    errors.agree = '请阅读并同意用户协议和隐私政策'
    return
  }

  loading.value = true

  try {
    const res = await api.post('/user/regis', {
      username: username,
      email: email,
      code: code,
      nickname: form.value.nickname.trim() || username,
      password: form.value.password,
      phone: form.value.phone || ''
    })

    if (res.data.code === 200) {
      showMessage('success', '注册成功！正在跳转登录页面...')
      setTimeout(() => {
        router.push('/login')
      }, 1500)
    } else {
      showMessage('error', res.data.msg || '注册失败，请稍后重试')
    }

  } catch (err) {
    console.error('注册失败', err)
    const msg = err.response?.data?.msg
    if (msg) {
      showMessage('error', msg)
    } else if (err.response?.status === 500) {
      showMessage('error', '服务器错误，请稍后重试')
    } else {
      showMessage('error', '网络异常，请检查网络连接')
    }
  } finally {
    loading.value = false
  }
}

// 组件卸载时清理定时器
onBeforeUnmount(() => {
  if (countdownTimer) {
    clearInterval(countdownTimer)
    countdownTimer = null
  }
})
</script>

<style scoped>
.register-page {
  width: 100%; min-height: 100vh; display: flex; align-items: center; justify-content: center;
  background: linear-gradient(135deg, #FAFAFA 0%, #F0F4F0 30%, rgba(39, 174, 96, 0.08) 70%, #FAFAFA 100%);
  position: relative; overflow: hidden;
}
.register-page::before {
  content: ''; position: absolute; bottom: -200px; left: -200px;
  width: 500px; height: 500px; border-radius: 50%;
  background: radial-gradient(circle, rgba(39, 174, 96, 0.06), transparent);
}

.register-container {
  display: flex; width: 920px; max-width: 94%;
  background: rgba(255, 255, 255, 0.7); backdrop-filter: blur(25px);
  border-radius: 28px; box-shadow: 0 12px 48px rgba(0,0,0,0.08);
  overflow: hidden; animation: fadeIn 0.5s ease;
  border: 1px solid rgba(255, 255, 255, 0.9);
}
@keyframes fadeIn { from { opacity: 0; transform: translateY(-20px); } to { opacity: 1; transform: translateY(0); } }

.register-left {
  flex: 1;
  background: linear-gradient(135deg, rgba(39, 174, 96, 0.25), rgba(255, 107, 53, 0.12), rgba(39, 174, 96, 0.18));
  display: flex; align-items: center; justify-content: center;
  padding: 48px 40px; position: relative; overflow: hidden;
}
.register-left::before {
  content: ''; position: absolute; bottom: -80px; left: -80px;
  width: 260px; height: 260px; border-radius: 50%;
  background: rgba(255,255,255,0.2);
}

.campus-illustration { text-align: center; position: relative; z-index: 1; }
.illustration-content { display: flex; justify-content: center; gap: 24px; margin-bottom: 28px; }
.icon-student, .icon-friends, .icon-success {
  font-size: 44px; animation: float 3s ease-in-out infinite;
  filter: drop-shadow(0 4px 8px rgba(0,0,0,0.08));
}
.icon-student { animation-delay: 0s; }
.icon-friends { animation-delay: 1s; }
.icon-success { animation-delay: 2s; }
@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

.campus-illustration h3 { font-family: var(--font-display); font-size: 1.625rem; font-weight: 400; margin-bottom: 12px; color: var(--text-primary); }
.campus-illustration p { font-size: 0.9375rem; color: var(--text-secondary); line-height: 1.6; }

.register-right { flex: 1; padding: 40px 44px; overflow-y: auto; max-height: 700px; }

.form-header { text-align: center; margin-bottom: 20px; }
.form-header h2 { font-family: var(--font-display); font-size: 1.75rem; font-weight: 300; color: var(--text-primary); margin-bottom: 6px; }
.form-header p { font-size: 0.875rem; color: var(--text-tertiary); }

.message-area {
  display: flex; align-items: center; gap: 10px;
  padding: 12px 16px; border-radius: 12px;
  margin-bottom: 18px; font-size: 0.875rem;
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

.form-item { margin-bottom: 14px; position: relative; }
.form-item.error .form-input {
  border-color: #E74C3C;
  box-shadow: 0 0 0 3px rgba(231, 76, 60, 0.1);
}
.form-item.error .form-input:focus {
  border-color: #E74C3C;
  box-shadow: 0 0 0 3px rgba(231, 76, 60, 0.15);
}

.form-item label { display: block; margin-bottom: 6px; font-size: 0.8125rem; font-weight: 500; color: var(--text-primary); }
.optional { font-weight: 400; color: var(--text-tertiary); font-size: 0.75rem; }

.form-input {
  width: 100%; height: 44px; padding: 0 16px;
  border: 1px solid var(--border-light); border-radius: 12px;
  font-size: 0.875rem; transition: all var(--transition-fast);
  outline: none; background: rgba(255,255,255,0.6);
}
.form-input:focus { border-color: var(--color-primary-light); box-shadow: 0 0 0 3px var(--color-primary-bg); }

/* 验证码行 */
.code-row {
  display: flex; gap: 10px;
}
.code-input {
  flex: 1;
}
.send-code-btn {
  width: 120px; height: 44px; flex-shrink: 0;
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light));
  color: #FFF; border: none; border-radius: 12px;
  font-size: 0.8125rem; font-weight: 500; cursor: pointer;
  transition: all var(--transition-fast);
  white-space: nowrap;
}
.send-code-btn:hover:not(:disabled) {
  background: linear-gradient(135deg, var(--color-primary-dark), var(--color-primary));
  box-shadow: 0 4px 12px rgba(255, 107, 53, 0.35);
}
.send-code-btn:disabled {
  opacity: 0.5; cursor: not-allowed;
}

.required { color: #E74C3C; }

.password-strength {
  display: flex; align-items: center; gap: 10px; margin-top: 8px;
}
.strength-bar {
  flex: 1; height: 4px; background: var(--border-light);
  border-radius: 2px; overflow: hidden;
}
.strength-fill {
  height: 100%; transition: all 0.3s ease; border-radius: 2px;
}
.strength-fill.weak { background: #E74C3C; }
.strength-fill.medium { background: #F39C12; }
.strength-fill.strong { background: var(--secondary); }
.strength-text { font-size: 0.75rem; }
.strength-text.weak { color: #E74C3C; }
.strength-text.medium { color: #F39C12; }
.strength-text.strong { color: var(--secondary); }

.field-error {
  display: block; font-size: 0.75rem; color: #E74C3C;
  margin-top: 6px; animation: shake 0.3s ease;
}
@keyframes shake {
  0%, 100% { transform: translateX(0); }
  25% { transform: translateX(-4px); }
  75% { transform: translateX(4px); }
}

.form-options { margin-bottom: 18px; font-size: 0.8125rem; color: var(--text-secondary); }

.checkbox-label { display: flex; align-items: flex-start; gap: 8px; cursor: pointer; line-height: 1.5; }
.checkbox-label input[type="checkbox"] { width: 16px; height: 16px; accent-color: var(--color-primary); margin-top: 2px; }
.terms-link { color: var(--color-primary); text-decoration: none; font-weight: 500; }
.terms-link:hover { color: var(--color-primary-dark); }

.register-btn {
  width: 100%; height: 50px;
  background: linear-gradient(135deg, var(--secondary), var(--secondary-light));
  color: #FFF; border: none; border-radius: 50px;
  font-size: 1rem; font-weight: 500; cursor: pointer;
  transition: all var(--transition-smooth); margin-bottom: 20px;
  box-shadow: 0 8px 24px rgba(39, 174, 96, 0.3); font-family: var(--font-body);
}
.register-btn:hover:not(:disabled) { transform: translateY(-2px); box-shadow: 0 12px 32px rgba(39, 174, 96, 0.4); }
.register-btn:disabled { opacity: 0.7; cursor: not-allowed; transform: none; }
.btn-loading { display: inline-flex; align-items: center; gap: 8px; }

.form-footer { text-align: center; font-size: 0.875rem; color: var(--text-secondary); }
.login-link { color: var(--color-primary); text-decoration: none; font-weight: 500; }
.login-link:hover { color: var(--color-primary-dark); }

@media (max-width: 768px) {
  .register-container { flex-direction: column; }
  .register-left { padding: 36px 24px; }
  .register-right { padding: 32px 24px; max-height: none; }
  .icon-student, .icon-friends, .icon-success { font-size: 36px; }
}
</style>
