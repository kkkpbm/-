<template>
  <footer class="footer">
    <div class="container">
      <div class="footer-content">
        <div class="footer-section">
          <div class="footer-logo">
            <span class="logo-mark">C</span>
            <span class="logo-text">校园悬赏</span>
          </div>
          <p class="footer-desc">便捷、可信、高效，服务每一位校园使用者</p>
        </div>

        <div class="footer-section">
          <h4 class="section-title">快速导航</h4>
          <ul class="nav-list">
            <li><a href="/home">首页</a></li>
            <li><a href="/task-list">任务广场</a></li>
            <li><a href="/task-help">发布任务</a></li>
            <li><a href="/user-center">个人中心</a></li>
          </ul>
        </div>

        <div class="footer-section">
          <h4 class="section-title">帮助支持</h4>
          <ul class="nav-list">
            <li><a href="/help">帮助中心</a></li>
            <li><a href="/faq">常见问题</a></li>
            <li><a href="/contact">联系我们</a></li>
            <li><a href="/feedback">意见反馈</a></li>
          </ul>
        </div>

        <div class="footer-section">
          <h4 class="section-title">校园合作</h4>
          <ul class="nav-list">
            <li><a href="/cooperation">合作洽谈</a></li>
            <li><a href="/recruitment">加入我们</a></li>
            <li><a href="/campus">校园大使</a></li>
          </ul>
        </div>
      </div>

      <div class="footer-bottom">
        <div class="footer-links">
          <a href="/privacy">隐私政策</a>
          <span class="divider">·</span>
          <a href="/terms">用户协议</a>
          <span class="divider">·</span>
          <a href="/about">关于我们</a>
        </div>
        <p class="copyright">&copy; 2026 校园悬赏任务平台</p>
      </div>
    </div>
  </footer>
</template>

<script setup>
</script>

<style scoped>
.footer {
  background: rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(24px);
  padding: var(--space-xl) 0 var(--space-lg);
  margin-top: var(--space-2xl);
  border-top: 1px solid rgba(0, 0, 0, 0.05);
}

.footer-content {
  display: grid; 
  grid-template-columns: 2fr 1fr 1fr 1fr;
  gap: var(--space-lg); 
  margin-bottom: var(--space-xl);
}
.footer-section { 
  display: flex; 
  flex-direction: column; 
  gap: var(--space-md); 
}

.footer-logo { 
  display: flex; 
  align-items: center; 
  gap: 10px;
  cursor: pointer;
  transition: transform var(--transition-fast);
}
.footer-logo:hover { transform: scale(1.02); }

.logo-mark {
  width: 34px; 
  height: 34px;
  background: linear-gradient(135deg, var(--color-primary), var(--accent-gold));
  color: var(--text-white); 
  font-family: var(--font-display); 
  font-size: 0.9375rem; 
  font-weight: 600;
  display: flex; 
  align-items: center; 
  justify-content: center; 
  border-radius: var(--radius-xs);
  box-shadow: 0 4px 12px rgba(255, 107, 53, 0.25);
}

.logo-text { 
  font-family: var(--font-display); 
  font-size: 1.125rem; 
  font-weight: 500; 
  color: var(--text-primary); 
}

.footer-desc { 
  font-size: 0.875rem; 
  color: var(--text-tertiary); 
  line-height: 1.75; 
  max-width: 280px;
}

.section-title {
  font-size: 0.75rem; 
  font-weight: 600; 
  color: var(--text-primary);
  text-transform: uppercase; 
  letter-spacing: 0.12em; 
  margin-bottom: 0;
  position: relative;
}
.section-title::after {
  content: '';
  position: absolute;
  bottom: -6px;
  left: 0;
  width: 24px;
  height: 2px;
  background: linear-gradient(90deg, var(--color-primary), transparent);
  border-radius: 1px;
}

.nav-list { 
  list-style: none; 
  display: flex; 
  flex-direction: column; 
  gap: 10px; 
}
.nav-list li { font-size: 0.875rem; }
.nav-list a { 
  color: var(--text-secondary); 
  transition: all var(--transition-fast);
  padding: 4px 0;
}
.nav-list a:hover { 
  color: var(--color-primary); 
  padding-left: 6px;
}

.footer-bottom {
  padding-top: var(--space-lg); 
  border-top: 1px solid rgba(0, 0, 0, 0.05);
  display: flex; 
  justify-content: space-between; 
  align-items: center;
}

.footer-links { 
  display: flex; 
  align-items: center; 
  gap: 16px; 
  font-size: 0.8125rem; 
}
.footer-links a { 
  color: var(--text-tertiary); 
  transition: all var(--transition-fast);
  position: relative;
}
.footer-links a:hover { 
  color: var(--color-primary); 
}
.footer-links a::after {
  content: '';
  position: absolute;
  bottom: -4px;
  left: 0;
  width: 0;
  height: 2px;
  background: var(--color-primary);
  border-radius: 1px;
  transition: width var(--transition-fast);
}
.footer-links a:hover::after { width: 100%; }

.divider { color: var(--border-medium); font-size: 0.625rem; }
.copyright { 
  font-size: 0.8125rem; 
  color: var(--text-tertiary);
  display: flex;
  align-items: center;
  gap: 6px;
}
.copyright::before {
  content: '';
  width: 8px;
  height: 8px;
  background: linear-gradient(135deg, var(--color-primary), var(--accent-gold));
  border-radius: 50%;
}

@media (max-width: 768px) {
  .footer-content { grid-template-columns: repeat(2, 1fr); gap: var(--space-md); }
  .footer-section:first-child { grid-column: 1 / -1; }
  .footer-bottom { flex-direction: column; gap: 12px; text-align: center; }
  .footer-links { gap: 12px; }
}
@media (max-width: 480px) { 
  .footer-content { grid-template-columns: 1fr; } 
  .footer-desc { max-width: 100%; }
}
</style>
