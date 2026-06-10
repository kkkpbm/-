<template>
  <header class="header">
    <div class="container">
      <div class="header-left">
        <div class="logo" @click="home">
          <span class="logo-mark">C</span>
          <span class="logo-text">校园悬赏</span>
        </div>
      </div>

      <nav class="nav">
        <a class="nav-item" :class="{ active: currentRoute === '/' || currentRoute === '/home' }" @click="home">首页</a>
        <a class="nav-item" :class="{ active: currentRoute === '/task-list' }" @click="tasklist">任务广场</a>
        <a class="nav-item" :class="{ active: currentRoute === '/task-help' }" @click="taskhelp">发布任务</a>
        <a class="nav-item" :class="{ active: currentRoute === '/my-publish' }" @click="mypublish">我的发布</a>
        <a class="nav-item" :class="{ active: currentRoute === '/user-center' }" @click="usercenter">个人中心</a>
      </nav>

      <div class="header-right">
        <div class="search-box">
          <input type="text" placeholder="搜索任务..." v-model="searchText" @keyup.enter="handleSearch" />
        </div>

        <div class="action-icons">
          <div class="icon-item" @click="toMessage" title="消息">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/><path d="M13.73 21a2 2 0 0 1-3.46 0"/></svg>
            <span class="badge" v-if="unreadCount > 0">{{ unreadCount }}</span>
          </div>
          <div class="icon-item avatar" @click="usercenter" title="个人中心">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>
          </div>
        </div>
      </div>
    </div>
  </header>
</template>

<script setup>
import { useRouter, useRoute } from 'vue-router'
import { computed, ref, onMounted } from 'vue'
import api from '@/api'

const router = useRouter()
const route = useRoute()

const searchText = ref('')

const currentRoute = computed(() => {
  return route.path
})

const unreadCount = ref(0)
const userId = localStorage.getItem('userId')

const getUnreadMsg = async () => {
  if (!userId) return
  try {
    const res = await api.get('/message/unread', {
      params: { userId: userId }
    })
    if (res.data.code === 200) {
      unreadCount.value = res.data.data || 0
    }
  } catch (e) {
    console.log('未获取到消息')
  }
}

const toMessage = () => {
  router.push('/user-notifications')
}

const handleSearch = () => {
  if (searchText.value.trim()) {
    router.push({ path: '/task-list', query: { keyword: searchText.value } })
  }
}

const home = () => { router.push('/home') }
const tasklist = () => { router.push('/task-list') }
const taskhelp = () => { router.push('/task-help') }
const mypublish = () => { router.push('/my-publish') }
const usercenter = () => { router.push('/user-center') }

onMounted(() => {
  getUnreadMsg()
  setInterval(getUnreadMsg, 30000)
})
</script>

<style scoped>
.header {
  width: 100%; 
  height: 64px;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
  position: sticky; 
  top: 0; 
  z-index: 999;
  transition: all var(--transition-smooth);
}
.header.scrolled {
  box-shadow: var(--shadow-sm);
}

.header .container { 
  height: 100%; 
  display: flex; 
  align-items: center; 
  justify-content: space-between; 
}
.header-left { display: flex; align-items: center; }

.logo { 
  display: flex; 
  align-items: center; 
  gap: 11px; 
  cursor: pointer;
  transition: transform var(--transition-fast);
}
.logo:hover { transform: scale(1.02); }

.logo-mark {
  width: 36px; 
  height: 36px;
  background: linear-gradient(135deg, var(--color-primary), var(--accent-gold));
  color: var(--text-white); 
  font-family: var(--font-display);
  font-size: 0.9375rem; 
  font-weight: 600;
  display: flex; 
  align-items: center; 
  justify-content: center;
  border-radius: var(--radius-sm); 
  box-shadow: 0 4px 12px rgba(255, 107, 53, 0.3);
  transition: all var(--transition-smooth);
}
.logo:hover .logo-mark {
  transform: scale(1.05);
  box-shadow: 0 6px 16px rgba(255, 107, 53, 0.4);
}

.logo-text {
  font-family: var(--font-display); 
  font-size: 1.25rem;
  font-weight: 500; 
  color: var(--text-primary); 
  letter-spacing: 0.04em;
}

.nav { display: flex; gap: 6px; }

.nav-item {
  position: relative; 
  font-size: 0.875rem; 
  color: var(--text-secondary);
  cursor: pointer; 
  padding: 9px 20px; 
  border-radius: var(--radius-full);
  transition: all var(--transition-smooth); 
  font-weight: 400;
}
.nav-item:hover { 
  color: var(--color-primary); 
  background: var(--color-primary-bg);
  transform: translateY(-1px);
}
.nav-item.active { 
  color: var(--text-white); 
  font-weight: 500; 
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light));
  box-shadow: 0 4px 14px rgba(255, 107, 53, 0.3);
}
.nav-item.active:hover {
  transform: translateY(-1px);
  box-shadow: 0 6px 20px rgba(255, 107, 53, 0.4);
}

.header-right { display: flex; align-items: center; gap: 16px; }

.search-box { position: relative; width: 220px; }
.search-box input {
  width: 100%; 
  padding: 10px 18px; 
  border: 1px solid var(--border-light);
  border-radius: var(--radius-full); 
  background: rgba(255, 255, 255, 0.6); 
  backdrop-filter: blur(10px);
  font-size: 0.8125rem; 
  transition: all var(--transition-fast); 
  outline: none;
}
.search-box input:focus {
  background: var(--bg-white); 
  border-color: var(--color-primary-light);
  box-shadow: 0 0 0 4px var(--border-focus);
}
.search-box input::placeholder {
  color: var(--text-placeholder);
}

.action-icons { display: flex; align-items: center; gap: 10px; }

.icon-item {
  position: relative; 
  width: 38px; 
  height: 38px;
  display: flex; 
  align-items: center; 
  justify-content: center;
  cursor: pointer; 
  border-radius: var(--radius-sm); 
  color: var(--text-secondary);
  transition: all var(--transition-smooth);
}
.icon-item:hover { 
  color: var(--color-primary); 
  background: var(--color-primary-bg);
  transform: translateY(-2px);
}
.icon-item.avatar {
  background: linear-gradient(135deg, var(--color-primary-bg), rgba(243, 156, 18, 0.1));
  color: var(--color-primary);
}

.icon-item .badge {
  position: absolute; 
  top: 2px; 
  right: 2px; 
  min-width: 18px; 
  height: 18px;
  padding: 0 6px; 
  background: linear-gradient(135deg, var(--accent-rose), #C0392B); 
  color: var(--text-white);
  font-size: 0.5625rem; 
  font-weight: 600; 
  border-radius: 9px;
  display: flex; 
  align-items: center; 
  justify-content: center;
  box-shadow: 0 2px 6px rgba(231, 76, 60, 0.4);
}

@media (max-width: 768px) {
  .header { height: 56px; }
  .nav { display: none; }
  .search-box { width: 140px; }
  .logo-text { font-size: 1.125rem; }
  .logo-mark { width: 32px; height: 32px; font-size: 0.875rem; }
}
</style>
