<template>
  <div class="welcome-page">
    <div class="bg-decoration">
      <div class="decoration-circle circle-1"></div>
      <div class="decoration-circle circle-2"></div>
      <div class="decoration-circle circle-3"></div>
      <div class="decoration-circle circle-4"></div>
    </div>

    <header class="welcome-header">
      <div class="container">
        <div class="header-content">
          <div class="logo">
            <span class="logo-icon">📋</span>
            <span class="logo-text">校园悬赏</span>
          </div>
          <nav class="header-nav">
            <a href="#features" class="nav-link">核心服务</a>
            <a href="#modules" class="nav-link">功能模块</a>
            <a href="#" class="nav-link">关于我们</a>
            <a href="/regis" class="nav-link nav-register">注册</a>
            <a href="/login" class="nav-link nav-login">登录</a>
          </nav>
        </div>
      </div>
    </header>

    <main class="welcome-main">
      <section class="hero-section">
        <div class="container">
          <div class="hero-content">
            <p class="hero-label">校园生活服务平台</p>
            <h1 class="hero-title">连接校园需求<br/>传递互助精神</h1>
            <p class="hero-subtitle">
              便捷的校园任务发布与接取平台，<br/>
              涵盖快递代取、跑腿代办、校园购物等多种服务，<br/>
              让校园生活更轻松，让互助精神传递更远。
            </p>
            <div class="hero-actions">
              <a href="/regis" class="btn btn-accent btn-large">
                立即注册
              </a>
              <a href="/login" class="btn btn-primary btn-large">
                立即登录
              </a>
              <a href="#features" class="btn btn-ghost btn-large">
                了解更多
              </a>
            </div>
            <div class="hero-badge">
              <span class="badge-item">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>
                </svg>
                安全可靠
              </span>
              <span class="badge-item">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="12" cy="12" r="10"/>
                  <polyline points="12 6 12 12 16 14"/>
                </svg>
                实时响应
              </span>
              <span class="badge-item">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
                  <circle cx="9" cy="7" r="4"/>
                  <path d="M23 21v-2a4 4 0 0 0-3-3.87"/>
                  <path d="M16 3.13a4 4 0 0 1 0 7.75"/>
                </svg>
                互助社区
              </span>
            </div>
          </div>
        </div>
      </section>

      <section id="features" class="features-section">
        <div class="container">
          <div class="section-header">
            <p class="section-label">平台特色</p>
            <h2 class="section-title">为什么选择我们</h2>
          </div>

          <div class="features-grid">
            <div class="feature-card" v-for="(feature, index) in features" :key="index">
              <div class="feature-icon">{{ feature.icon }}</div>
              <h3 class="feature-title">{{ feature.title }}</h3>
              <p class="feature-desc">{{ feature.desc }}</p>
            </div>
          </div>
        </div>
      </section>

      <section id="modules" class="modules-section">
        <div class="container">
          <div class="section-header">
            <p class="section-label">服务模块</p>
            <h2 class="section-title">丰富的校园生活服务</h2>
          </div>

          <div class="modules-grid">
            <div class="module-card" v-for="(module, index) in modules" :key="index" @click="navigateTo(module.path)">
              <div class="module-icon">{{ module.icon }}</div>
              <div class="module-content">
                <h4>{{ module.title }}</h4>
                <p>{{ module.desc }}</p>
              </div>
              <div class="module-arrow">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="9 18 15 12 9 6"/>
                </svg>
              </div>
            </div>
          </div>
        </div>
      </section>

      <section class="stats-section">
        <div class="container">
          <div class="stats-card">
            <div class="stats-decoration">
              <div class="deco-circle"></div>
              <div class="deco-circle"></div>
            </div>
            <div class="stats-content">
              <h2>已帮助数千名同学解决校园需求</h2>
              <p>我们致力于构建一个温暖、互助的校园社区，让每一份需求都能得到回应</p>
              <div class="stats-grid">
                <div class="stat-item">
                  <span class="stat-number">5000+</span>
                  <span class="stat-label">成功完成任务</span>
                </div>
                <div class="stat-item">
                  <span class="stat-number">2000+</span>
                  <span class="stat-label">注册用户</span>
                </div>
                <div class="stat-item">
                  <span class="stat-number">9</span>
                  <span class="stat-label">服务模块</span>
                </div>
                <div class="stat-item">
                  <span class="stat-number">98%</span>
                  <span class="stat-label">好评率</span>
                </div>
              </div>
              <div style="display:flex;gap:12px;justify-content:center;flex-wrap:wrap">
                <a href="/regis" class="btn btn-accent btn-large">立即注册</a>
                <a href="/login" class="btn btn-primary btn-large">登录</a>
              </div>
            </div>
          </div>
        </div>
      </section>

      <section class="workflow-section">
        <div class="container">
          <div class="section-header">
            <p class="section-label">使用流程</p>
            <h2 class="section-title">轻松三步，开启互助之旅</h2>
          </div>

          <div class="workflow-grid">
            <div class="workflow-card" v-for="(step, index) in workflow" :key="index">
              <div class="workflow-number">{{ index + 1 }}</div>
              <div class="workflow-icon">{{ step.icon }}</div>
              <h3>{{ step.title }}</h3>
              <p>{{ step.desc }}</p>
            </div>
          </div>
        </div>
      </section>

      <section class="cta-section">
        <div class="container">
          <div class="cta-content">
            <h2>准备好开启你的校园互助之旅了吗？</h2>
            <p>无论你是需要帮助的同学，还是愿意帮助他人的志愿者，这里都是你的最佳选择。</p>
            <div class="cta-actions">
              <a href="/login" class="btn btn-primary btn-large">登录 / 注册</a>
              <a href="/home" class="btn btn-ghost btn-large">随便看看</a>
            </div>
            <p class="cta-note">完全免费使用，保护你的每一份隐私</p>
          </div>
        </div>
      </section>
    </main>

    <footer class="welcome-footer">
      <div class="container">
        <div class="footer-content">
          <div class="footer-brand">
            <div class="logo">
              <span class="logo-icon">📋</span>
              <span class="logo-text">校园悬赏</span>
            </div>
            <p>连接校园需求，传递互助精神<br/>让校园生活更便捷</p>
          </div>
          <div class="footer-links">
            <div class="link-group">
              <h4>快速链接</h4>
              <a href="/home">首页</a>
              <a href="/task-list">任务广场</a>
              <a href="/task-help">发布任务</a>
              <a href="/user-center">个人中心</a>
            </div>
            <div class="link-group">
              <h4>服务分类</h4>
              <a href="/express-pickup">快递代取</a>
              <a href="/campus-run">校园跑腿</a>
              <a href="/second-hand">二手交易</a>
              <a href="/points-shop">积分商城</a>
            </div>
            <div class="link-group">
              <h4>帮助与支持</h4>
              <a href="#">使用帮助</a>
              <a href="#">意见反馈</a>
              <a href="#">隐私政策</a>
              <a href="#">关于我们</a>
            </div>
          </div>
        </div>
        <div class="footer-bottom">
          <p>&copy; 2026 校园任务悬赏平台 · 让校园生活更美好</p>
          <div class="security-badge">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
              <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
            </svg>
            <span>安全连接 · 数据加密保护</span>
          </div>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const features = [
  {
    icon: '🔒',
    title: '安全可靠',
    desc: '严格的实名认证和信用评价体系，保障每一次交易安全，让你可以放心发布和接取任务。'
  },
  {
    icon: '⚡',
    title: '实时响应',
    desc: '快速的任务匹配和推送机制，确保你的需求能够在第一时间得到响应和解决。'
  },
  {
    icon: '🤝',
    title: '互助互惠',
    desc: '通过任务悬赏和接取，你帮我，我帮他，构建温暖的校园互助社区，让帮助流动起来。'
  },
  {
    icon: '💰',
    title: '实惠便捷',
    desc: '灵活的赏金设置和多种支付方式，让服务价格透明合理，满足不同层次的需求。'
  },
  {
    icon: '📱',
    title: '操作简单',
    desc: '简洁直观的界面设计，三步即可完成任务发布或接取，轻松上手无压力。'
  },
  {
    icon: '🎯',
    title: '精准匹配',
    desc: '智能的任务分类和标签系统，帮助你快速找到感兴趣的任务，提升匹配效率。'
  }
]

const modules = [
  {
    icon: '📦',
    title: '快递代取',
    desc: '校园快递代取服务',
    path: '/express-pickup'
  },
  {
    icon: '🏃',
    title: '校园跑腿',
    desc: '各类跑腿代办服务',
    path: '/campus-run'
  },
  {
    icon: '🛒',
    title: '校园购物',
    desc: '代买代送服务',
    path: '/campus-shop'
  },
  {
    icon: '🍔',
    title: '外卖代取',
    desc: '食堂外卖代取服务',
    path: '/campus-takeaway'
  },
  {
    icon: '🔄',
    title: '二手交易',
    desc: '闲置物品买卖交换',
    path: '/second-hand'
  },
  {
    icon: '🎁',
    title: '积分商城',
    desc: '积分兑换好物',
    path: '/points-shop'
  },
  {
    icon: '💬',
    title: '校园论坛',
    desc: '校园资讯交流',
    path: '/campus-forum'
  },
  {
    icon: '🙋',
    title: '任务求助',
    desc: '各种紧急求助',
    path: '/task-help'
  }
]

const workflow = [
  {
    icon: '📝',
    title: '发布任务',
    desc: '填写任务信息，设置赏金金额，选择服务类型'
  },
  {
    icon: '🔍',
    title: '等待接单',
    desc: '任务发布后，等待接单人，或选择合适的志愿者'
  },
  {
    icon: '✅',
    title: '完成互助',
    desc: '任务完成后确认验收，互相评价完成交易'
  }
]

const navigateTo = (path) => {
  router.push(path)
}
</script>

<style scoped>
.welcome-page {
  width: 100%;
  min-height: 100vh;
  background: var(--bg-page);
  position: relative;
  overflow-x: hidden;
  animation: pageFadeIn 1s ease-out;
}

@keyframes pageFadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.bg-decoration {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 0;
}

.decoration-circle {
  position: absolute;
  border-radius: 50%;
}

.circle-1 {
  width: 600px;
  height: 600px;
  top: -250px;
  right: -200px;
  background: radial-gradient(circle, rgba(255, 107, 53, 0.1), transparent 70%);
  animation: floatCircle1 12s ease-in-out infinite;
}

.circle-2 {
  width: 400px;
  height: 400px;
  bottom: 30%;
  left: -150px;
  background: radial-gradient(circle, rgba(39, 174, 96, 0.08), transparent 70%);
  animation: floatCircle2 15s ease-in-out infinite;
}

.circle-3 {
  width: 300px;
  height: 300px;
  top: 50%;
  right: -100px;
  background: radial-gradient(circle, rgba(139, 184, 160, 0.08), transparent 70%);
  animation: floatCircle3 10s ease-in-out infinite;
}

.circle-4 {
  width: 200px;
  height: 200px;
  bottom: 15%;
  right: 25%;
  background: radial-gradient(circle, rgba(255, 107, 53, 0.06), transparent 70%);
  animation: floatCircle4 18s ease-in-out infinite;
}

@keyframes floatCircle1 {
  0%, 100% { transform: translate(0, 0) scale(1); }
  33% { transform: translate(-20px, -30px) scale(1.05); }
  66% { transform: translate(10px, 20px) scale(0.98); }
}

@keyframes floatCircle2 {
  0%, 100% { transform: translate(0, 0) scale(1); }
  33% { transform: translate(30px, 20px) scale(1.08); }
  66% { transform: translate(-10px, -15px) scale(0.95); }
}

@keyframes floatCircle3 {
  0%, 100% { transform: translate(0, 0) scale(1); }
  50% { transform: translate(-25px, 35px) scale(1.03); }
}

@keyframes floatCircle4 {
  0%, 100% { transform: translate(0, 0) rotate(0deg); }
  50% { transform: translate(15px, -20px) rotate(5deg); }
}

.welcome-header {
  position: relative;
  z-index: 10;
  padding: 20px 0;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  transition: transform var(--transition-smooth);
}

.logo:hover {
  transform: scale(1.02);
}

.logo-icon {
  font-size: 1.5rem;
  animation: bounce 2s ease-in-out infinite;
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-5px); }
}

.logo-text {
  font-size: 1.25rem;
  font-weight: 500;
  color: var(--text-primary);
  letter-spacing: 0.04em;
}

.header-nav {
  display: flex;
  align-items: center;
  gap: 8px;
}

.nav-link {
  font-size: 0.9375rem;
  color: var(--text-secondary);
  text-decoration: none;
  padding: 8px 16px;
  border-radius: var(--radius-full);
  transition: all var(--transition-fast);
  position: relative;
  overflow: hidden;
}

.nav-link::before {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  width: 0;
  height: 2px;
  background: var(--color-primary);
  transition: all var(--transition-smooth);
  transform: translateX(-50%);
}

.nav-link:hover::before {
  width: 50%;
}

.nav-link:hover {
  color: var(--text-primary);
  background: rgba(0, 0, 0, 0.04);
  transform: translateY(-2px);
}

.nav-login {
  background: var(--color-primary-bg);
  color: var(--color-primary);
  font-weight: 500;
}

.nav-login:hover {
  background: var(--color-primary);
  color: #fff;
  transform: translateY(-2px) scale(1.02);
  box-shadow: 0 8px 24px rgba(255, 107, 53, 0.35);
}

.nav-register {
  background: var(--secondary);
  color: #fff;
  font-weight: 500;
}

.nav-register:hover {
  background: var(--secondary-dark);
  color: #fff;
  transform: translateY(-2px) scale(1.02);
  box-shadow: 0 8px 24px rgba(39, 174, 96, 0.35);
}

.welcome-main {
  position: relative;
  z-index: 10;
}

.hero-section {
  padding: 100px 0 120px;
  text-align: center;
}

.hero-content {
  max-width: 720px;
  margin: 0 auto;
}

.hero-label {
  display: inline-block;
  font-size: 0.75rem;
  font-weight: 600;
  color: var(--color-primary);
  text-transform: uppercase;
  letter-spacing: 0.15em;
  margin-bottom: 20px;
  padding: 6px 16px;
  background: var(--color-primary-bg);
  border-radius: var(--radius-full);
  animation: slideInUp 0.8s ease-out 0.2s both;
}

.hero-title {
  font-size: 3rem;
  font-weight: 300;
  color: var(--text-primary);
  line-height: 1.3;
  margin-bottom: 24px;
  letter-spacing: 0.02em;
  animation: slideInUp 0.8s ease-out 0.4s both;
}

.hero-subtitle {
  font-size: 1.0625rem;
  color: var(--text-secondary);
  line-height: 1.9;
  margin-bottom: 40px;
  animation: slideInUp 0.8s ease-out 0.6s both;
}

@keyframes slideInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.hero-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-bottom: 40px;
  animation: slideInUp 0.8s ease-out 0.8s both;
}

.btn-large {
  padding: 14px 36px;
  font-size: 1rem;
  position: relative;
  overflow: hidden;
}

.btn-primary {
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light));
  color: #fff;
  border: none;
  border-radius: var(--radius-full);
  font-weight: 500;
  transition: all var(--transition-smooth);
}

.btn-primary:hover {
  transform: translateY(-3px) scale(1.02);
  box-shadow: 0 12px 32px rgba(255, 107, 53, 0.4);
}

.btn-primary::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  transition: left 0.5s ease;
}

.btn-primary:hover::before {
  left: 100%;
}

.btn-ghost {
  background: transparent;
  color: var(--text-secondary);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-full);
  transition: all var(--transition-smooth);
}

.btn-ghost:hover {
  background: rgba(255, 255, 255, 0.8);
  border-color: var(--color-primary-light);
  color: var(--text-primary);
  transform: translateY(-3px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
}

.btn-accent {
  background: linear-gradient(135deg, var(--secondary), var(--secondary-light));
  color: #fff;
  border: none;
  border-radius: var(--radius-full);
  transition: all var(--transition-smooth);
  box-shadow: 0 8px 24px rgba(39, 174, 96, 0.3);
}

.btn-accent:hover {
  transform: translateY(-3px);
  box-shadow: 0 12px 32px rgba(39, 174, 96, 0.5);
}

.hero-badge {
  display: flex;
  justify-content: center;
  gap: 40px;
  animation: slideInUp 0.8s ease-out 1s both;
}

.badge-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 0.875rem;
  color: var(--text-secondary);
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.6);
  border-radius: var(--radius-full);
  transition: all var(--transition-fast);
}

.badge-item:hover {
  background: rgba(255, 255, 255, 0.9);
  transform: translateY(-2px);
  box-shadow: var(--shadow-sm);
}

.badge-item svg {
  width: 18px;
  height: 18px;
  color: var(--color-primary);
  transition: transform var(--transition-fast);
}

.badge-item:hover svg {
  transform: scale(1.1);
}

.features-section {
  padding: 80px 0;
}

.section-header {
  text-align: center;
  margin-bottom: 48px;
}

.section-label {
  display: inline-block;
  font-size: 0.75rem;
  font-weight: 600;
  color: var(--secondary);
  text-transform: uppercase;
  letter-spacing: 0.15em;
  margin-bottom: 12px;
  padding: 4px 14px;
  background: var(--secondary-bg);
  border-radius: var(--radius-full);
}

.section-title {
  font-size: 2rem;
  font-weight: 300;
  color: var(--text-primary);
  margin: 0;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

.feature-card {
  background: var(--glass-bg);
  backdrop-filter: blur(var(--glass-blur));
  -webkit-backdrop-filter: blur(var(--glass-blur));
  border-radius: var(--radius-xl);
  padding: 32px 28px;
  border: 1px solid var(--glass-border);
  box-shadow: var(--shadow-sm);
  transition: all var(--transition-smooth);
  text-align: center;
  position: relative;
  overflow: hidden;
}

.feature-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
  background: linear-gradient(90deg, var(--color-primary), var(--color-primary-light));
  transform: scaleX(0);
  transition: transform var(--transition-smooth);
}

.feature-card:hover::before {
  transform: scaleX(1);
}

.feature-card:hover {
  transform: translateY(-8px) scale(1.02);
  box-shadow: var(--shadow-lg);
  border-color: rgba(255, 107, 53, 0.3);
}

.feature-icon {
  font-size: 2.5rem;
  margin-bottom: 20px;
  transition: transform var(--transition-smooth);
}

.feature-card:hover .feature-icon {
  transform: scale(1.15);
}

.feature-title {
  font-size: 1.125rem;
  font-weight: 500;
  color: var(--text-primary);
  margin-bottom: 12px;
}

.feature-desc {
  font-size: 0.875rem;
  color: var(--text-secondary);
  line-height: 1.7;
  margin: 0;
}

.modules-section {
  padding: 80px 0;
}

.modules-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.module-card {
  background: var(--glass-bg);
  backdrop-filter: blur(var(--glass-blur));
  -webkit-backdrop-filter: blur(var(--glass-blur));
  border-radius: var(--radius-lg);
  padding: 24px;
  border: 1px solid var(--glass-border);
  box-shadow: var(--shadow-sm);
  transition: all var(--transition-smooth);
  display: flex;
  align-items: center;
  gap: 16px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
}

.module-card::after {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: 0;
  height: 0;
  background: radial-gradient(circle, rgba(39, 174, 96, 0.12), transparent);
  transform: translate(-50%, -50%);
  transition: width 0.5s ease, height 0.5s ease;
}

.module-card:hover::after {
  width: 300%;
  height: 300%;
}

.module-card:hover {
  transform: translateY(-6px) scale(1.02);
  box-shadow: var(--shadow-md);
  border-color: var(--color-primary-light);
}

.module-icon {
  font-size: 1.75rem;
  flex-shrink: 0;
  transition: transform var(--transition-smooth);
}

.module-card:hover .module-icon {
  transform: scale(1.2);
}

.module-content {
  flex: 1;
  min-width: 0;
}

.module-content h4 {
  font-size: 0.9375rem;
  font-weight: 500;
  color: var(--text-primary);
  margin-bottom: 4px;
}

.module-content p {
  font-size: 0.75rem;
  color: var(--text-tertiary);
  margin: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.module-arrow {
  flex-shrink: 0;
  color: var(--text-tertiary);
  transition: all var(--transition-fast);
}

.module-card:hover .module-arrow {
  color: var(--color-primary);
  transform: translateX(4px);
}

.module-arrow svg {
  width: 18px;
  height: 18px;
}

.stats-section {
  padding: 80px 0;
}

.stats-card {
  background: linear-gradient(135deg, rgba(255, 107, 53, 0.08), rgba(39, 174, 96, 0.04));
  border-radius: var(--radius-2xl);
  padding: 60px;
  position: relative;
  overflow: hidden;
  border: 1px solid var(--glass-border);
  transition: all var(--transition-smooth);
}

.stats-card:hover {
  transform: scale(1.02);
  box-shadow: var(--shadow-lg);
}

.stats-decoration {
  position: absolute;
  top: 0;
  right: 0;
  width: 300px;
  height: 300px;
  pointer-events: none;
}

.stats-decoration .deco-circle {
  position: absolute;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(255, 107, 53, 0.12), transparent 70%);
}

.stats-decoration .deco-circle:first-child {
  width: 200px;
  height: 200px;
  top: -50px;
  right: -50px;
}

.stats-decoration .deco-circle:last-child {
  width: 150px;
  height: 150px;
  bottom: -30px;
  right: 100px;
}

.stats-content {
  position: relative;
  z-index: 1;
  text-align: center;
  max-width: 640px;
  margin: 0 auto;
}

.stats-content h2 {
  font-size: 1.75rem;
  font-weight: 400;
  color: var(--text-primary);
  margin-bottom: 12px;
}

.stats-content > p {
  font-size: 0.9375rem;
  color: var(--text-secondary);
  line-height: 1.7;
  margin-bottom: 40px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
  margin-bottom: 40px;
}

.stat-item {
  text-align: center;
}

.stat-number {
  display: block;
  font-size: 2rem;
  font-weight: 600;
  color: var(--color-primary);
  margin-bottom: 4px;
}

.stat-label {
  font-size: 0.8125rem;
  color: var(--text-tertiary);
}

.workflow-section {
  padding: 80px 0;
}

.workflow-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 40px;
  position: relative;
}

.workflow-grid::before {
  content: '';
  position: absolute;
  top: 50px;
  left: 15%;
  right: 15%;
  height: 2px;
  background: linear-gradient(90deg, var(--color-primary-bg), var(--color-primary), var(--color-primary-bg));
  z-index: 0;
}

.workflow-card {
  background: var(--glass-bg);
  backdrop-filter: blur(var(--glass-blur));
  -webkit-backdrop-filter: blur(var(--glass-blur));
  border-radius: var(--radius-xl);
  padding: 36px 28px;
  border: 1px solid var(--glass-border);
  box-shadow: var(--shadow-sm);
  text-align: center;
  position: relative;
  z-index: 1;
  transition: all var(--transition-smooth);
}

.workflow-card:hover {
  transform: translateY(-6px);
  box-shadow: var(--shadow-lg);
}

.workflow-number {
  position: absolute;
  top: -15px;
  left: 50%;
  transform: translateX(-50%);
  width: 30px;
  height: 30px;
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light));
  color: #fff;
  font-size: 0.875rem;
  font-weight: 600;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(255, 107, 53, 0.3);
}

.workflow-icon {
  font-size: 2.5rem;
  margin-bottom: 16px;
}

.workflow-card h3 {
  font-size: 1.125rem;
  font-weight: 500;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.workflow-card p {
  font-size: 0.875rem;
  color: var(--text-secondary);
  line-height: 1.6;
  margin: 0;
}

.cta-section {
  padding: 100px 0;
}

.cta-content {
  text-align: center;
  max-width: 600px;
  margin: 0 auto;
}

.cta-content h2 {
  font-size: 2rem;
  font-weight: 300;
  color: var(--text-primary);
  margin-bottom: 16px;
}

.cta-content > p {
  font-size: 1rem;
  color: var(--text-secondary);
  line-height: 1.7;
  margin-bottom: 32px;
}

.cta-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-bottom: 16px;
}

.cta-note {
  font-size: 0.8125rem;
  color: var(--text-tertiary);
  margin: 0;
}

.welcome-footer {
  background: var(--glass-bg);
  backdrop-filter: blur(var(--glass-blur));
  -webkit-backdrop-filter: blur(var(--glass-blur));
  border-top: 1px solid var(--glass-border);
  padding: 60px 0 30px;
}

.footer-content {
  display: grid;
  grid-template-columns: 1.5fr 2fr;
  gap: 60px;
  margin-bottom: 40px;
}

.footer-brand .logo {
  margin-bottom: 16px;
}

.footer-brand p {
  font-size: 0.875rem;
  color: var(--text-secondary);
  line-height: 1.7;
  margin: 0;
}

.footer-links {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 40px;
}

.link-group h4 {
  font-size: 0.75rem;
  font-weight: 600;
  color: var(--text-primary);
  text-transform: uppercase;
  letter-spacing: 0.1em;
  margin-bottom: 16px;
}

.link-group a {
  display: block;
  font-size: 0.875rem;
  color: var(--text-secondary);
  text-decoration: none;
  margin-bottom: 10px;
  transition: color var(--transition-fast);
}

.link-group a:hover {
  color: var(--color-primary);
}

.footer-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 24px;
  border-top: 1px solid var(--border-light);
}

.footer-bottom > p {
  font-size: 0.8125rem;
  color: var(--text-tertiary);
  margin: 0;
}

.footer-bottom .security-badge {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 0.75rem;
  color: var(--text-tertiary);
}

.footer-bottom .security-badge svg {
  width: 14px;
  height: 14px;
}

@media (max-width: 1024px) {
  .features-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .modules-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 20px;
  }

  .workflow-grid {
    grid-template-columns: 1fr;
    gap: 60px;
  }

  .workflow-grid::before {
    display: none;
  }

  .footer-content {
    grid-template-columns: 1fr;
    gap: 40px;
  }
}

@media (max-width: 768px) {
  .hero-title {
    font-size: 2.25rem;
  }

  .hero-subtitle br {
    display: none;
  }

  .hero-actions {
    flex-direction: column;
    align-items: center;
  }

  .hero-badge {
    flex-direction: column;
    gap: 12px;
  }

  .stats-card {
    padding: 40px 24px;
  }

  .footer-bottom {
    flex-direction: column;
    gap: 16px;
    text-align: center;
  }
}

@media (max-width: 480px) {
  .header-nav {
    gap: 4px;
  }

  .nav-link {
    padding: 6px 10px;
    font-size: 0.8125rem;
  }

  .hero-section {
    padding: 60px 0 80px;
  }

  .hero-title {
    font-size: 1.75rem;
  }

  .section-title {
    font-size: 1.5rem;
  }

  .modules-grid {
    grid-template-columns: 1fr;
  }

  .features-grid {
    grid-template-columns: 1fr;
  }
}
</style>
