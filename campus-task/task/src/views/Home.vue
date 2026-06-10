<template>
  <div class="home-page">
    <NavBar />

    <!-- 横幅 -->
    <div class="banner">
      <div class="container">
        <h1>校园服务中心</h1>
        <p>便捷校园生活，连接你我他</p>
        <button class="publish-btn" @click="showModal = true">
          发布需求
        </button>
      </div>
    </div>

    <!-- 核心服务模块 -->
    <section class="service-modules">
      <div class="container">
        <h3 class="section-title">核心服务</h3>
        <div class="modules-grid">
          <div
            class="module-card"
            v-for="module in modules"
            :key="module.id"
            @click="toModuleTask(module.id)"
          >
            <div class="module-icon">{{ module.icon }}</div>
            <h4 class="module-title">{{ module.title }}</h4>
            <p class="module-desc">{{ module.description }}</p>
            <button class="module-btn" @click.stop="toModuleTask(module.id)">
              立即查看
            </button>
          </div>
        </div>
      </div>
    </section>

    <!-- 最新任务 -->
    <section class="task-list">
      <div class="container">
        <div class="title-box">
          <h3>最新任务</h3>
          <span class="more" @click="toAllTask">查看全部 ></span>
        </div>

        <div class="task-card-list">
          <div
            class="task-card"
            v-for="task in tasks"
            :key="task.id"
            @click="toDetail(task.id)"
          >
            <div class="tag" :class="'status-' + task.status">{{ getStatusText(task.status) }}</div>
            <div class="task-type">{{ getModuleName(task.serverModule) }}</div>
            <h4 class="task-title">{{ task.title }}</h4>
            <p class="task-desc">{{ task.content }}</p>
            <div class="task-bottom">
              <span class="price">¥ {{ task.money.toFixed(2) }}</span>
              <span class="time">{{ task.createTime }}</span>
            </div>
          </div>

          <div v-if="tasks.length === 0" class="empty-tip">
            暂无任务，快来发布第一个任务吧~
          </div>
        </div>
      </div>
    </section>

    <FootBar />

    <!-- 发布任务弹窗 -->
    <div class="modal-mask" v-if="showModal" @click="showModal = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>发布任务</h3>
          <button class="close" @click="showModal = false">×</button>
        </div>

        <form @submit.prevent="addTask">
          <div class="modal-body">
            <div class="form-item">
              <label>任务标题</label>
              <input
                type="text"
                placeholder="请输入任务标题"
                v-model="addTaskForm.title"
              />
            </div>

            <div class="form-item">
              <label>服务类型</label>
              <select v-model="addTaskForm.serverModule" required>
                <option value="">请选择服务类型</option>
                <option
                  v-for="item in modules"
                  :key="item.id"
                  :value="item.id"
                >
                  {{ item.title }}
                </option>
              </select>
            </div>

            <div class="form-item">
              <label>任务描述</label>
              <textarea
                placeholder="详细描述你的需求"
                v-model="addTaskForm.content"
              ></textarea>
            </div>

            <div class="form-item">
              <label>悬赏金额</label>
              <input
                type="number"
                placeholder="请输入金额"
                v-model="addTaskForm.money"
              />
            </div>

            <div class="form-item">
              <label>结束时间</label>
              <input type="datetime-local" v-model="endTimeTemp" />
            </div>
          </div>

          <div class="modal-footer">
            <button class="btn-cancel" @click="showModal = false" type="button">
              取消
            </button>
            <button class="btn-submit" type="submit">确认发布</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import NavBar from '../components/NavBar.vue'
import FootBar from '../components/FootBar.vue'
import api from '@/api'

const router = useRouter()

// 弹窗控制
const showModal = ref(false)
const endTimeTemp = ref('')

// 数据列表
const tasks = ref([])
const modules = ref([])

// 获取服务模块
const getModules = async () => {
  try {
    const res = await api.get('/module/list')
    if (res.data.code === 200) {
     
      modules.value = res.data.data.filter(m => m.id !== 5 && m.id !== 7)
    }
  } catch (err) {
    console.error('获取模块失败', err)
  }
}

// 跳转到对应模块页面
const toModuleTask = (id) => {
  const routeMap = {
    1: '/express-pickup',
    2: '/campus-run',
    3: '/campus-shop',
    4: '/campus-takeaway',
    6: '/second-hand',
    8: '/points-shop',
    9: '/campus-forum',
    10: '/task-help'
  }
  router.push(routeMap[id] || '/task-list')
}

// 发布任务表单
const addTaskForm = ref({
  title: '',
  content: '',
  money: 0,
  endTime: '',
  serverModule: ''
})

/// 发布任务（带防抖）
const addTask = async () => {

  if (window.addTaskLock) {
    alert('操作频繁，请稍后再试')
    return
  }
  // =================================================================

  if (!addTaskForm.value.title || !addTaskForm.value.content) {
    alert('请完善任务信息')
    return
  }
  if (!addTaskForm.value.money || addTaskForm.value.money <= 0) {
    alert('赏金必须大于0')
    return
  }
  if (!endTimeTemp.value) {
    alert('请选择结束时间')
    return
  }
  if (!addTaskForm.value.serverModule) {
    alert('请选择服务类型')
    return
  }

  // 格式化时间（补上秒数，确保后端能解析）
  const formatted = endTimeTemp.value.replace('T', ' ') + ':00'
  addTaskForm.value.endTime = formatted

  try {
    // 上锁
    window.addTaskLock = true

    const res = await api.post(
      '/task/add',
      addTaskForm.value
    )
    if (res.data.code === 200) {
      alert('发布成功！已通知管理员～')
      showModal.value = false
      // 清空表单
      addTaskForm.value = {
        title: '',
        content: '',
        money: 0,
        endTime: '',
        serverModule: ''
      }
      endTimeTemp.value = ''
      // 刷新任务列表
      getNewtasks()
    } else {
      alert('失败：' + res.data.msg)
    }
  } catch (err) {
    console.error(err)
    alert('发布失败')
  } finally {
    //  1秒后解锁
    setTimeout(() => {
      window.addTaskLock = false
    }, 1000)
  }
}

// 获取首页最新任务
const getNewtasks = async () => {
  try {
    const res = await api.get('/task/homeList')
    if (res.data.code === 200) {
      tasks.value = res.data.data
    }
  } catch (err) {
    console.error('获取任务失败：', err)
  }
}

// 状态文字映射
const getStatusText = (status) => {
  const map = { 0: '待接单', 1: '已接单', 2: '已完成', 3: '已取消' }
  return map[status] || '未知'
}

// 根据模块ID获取名称
const getModuleName = (moduleId) => {
  if (!moduleId) return '通用任务'
  const mod = modules.value.find((m) => m.id === moduleId)
  return mod ? mod.title : '通用任务'
}

// 跳转到全部任务
const toAllTask = () => {
  router.push('/task-list')
}

// 跳转到任务详情
const toDetail = (id) => {
  router.push(`/task/detail/${id}`)
}

// 页面加载时获取数据
onMounted(() => {
  getNewtasks()
  getModules()
})
</script>

<style>
/* Home页面样式 - 使用全局样式变量 */
.container {
  width: 100%;
  max-width: 1100px;
  margin: 0 auto;
  padding: 0 20px;
}
</style>

<style scoped>
.home-page { width: 100%; min-height: 100vh; background: var(--bg-page); padding-bottom: 80px; }

/* 横幅 */
.banner {
  background: linear-gradient(135deg, rgba(255, 107, 53, 0.18), rgba(243, 156, 18, 0.08), rgba(255, 107, 53, 0.15));
  color: var(--text-primary); padding: 90px 0; text-align: center;
  border-radius: 0 0 40px 40px; box-shadow: var(--shadow-sm); position: relative; overflow: hidden;
}
.banner::before {
  content: ''; position: absolute; top: -120px; right: -80px;
  width: 350px; height: 350px; border-radius: 50%;
  background: radial-gradient(circle, rgba(255, 107, 53, 0.18), transparent);
  animation: float 6s ease-in-out infinite;
}
.banner::after {
  content: ''; position: absolute; bottom: -80px; left: -60px;
  width: 280px; height: 280px; border-radius: 50%;
  background: radial-gradient(circle, rgba(243, 156, 18, 0.12), transparent);
  animation: float 8s ease-in-out infinite reverse;
}
.banner .container { position: relative; z-index: 1; }
.banner h1 { 
  font-size: 2.75rem; 
  margin-bottom: 16px; 
  font-weight: 300; 
  letter-spacing: 0.04em; 
  animation: fadeInUp 0.6s ease-out;
}
.banner h1 strong { 
  font-weight: 600; 
  color: var(--color-primary); 
  background: linear-gradient(135deg, var(--color-primary), var(--accent-gold));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}
.banner p { 
  font-size: 1.0625rem; 
  color: var(--text-secondary); 
  opacity: 1; 
  margin-bottom: 32px; 
  animation: fadeInUp 0.6s ease-out 0.1s both;
}

.publish-btn {
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light));
  color: var(--text-white); 
  border: none; 
  padding: 15px 40px; 
  border-radius: 50px;
  font-size: 1rem; 
  font-weight: 500; 
  cursor: pointer; 
  transition: all var(--transition-smooth);
  box-shadow: var(--shadow-primary); 
  font-family: var(--font-body);
  animation: fadeInUp 0.6s ease-out 0.2s both;
  position: relative;
  overflow: hidden;
}
.publish-btn::before {
  content: ''; position: absolute; top: 0; left: -100%;
  width: 100%; height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.2), transparent);
  transition: left 0.6s ease;
}
.publish-btn:hover { 
  transform: translateY(-3px); 
  box-shadow: 0 14px 40px rgba(255, 107, 53, 0.45); 
}
.publish-btn:hover::before { left: 100%; }

/* 服务模块 */
.service-modules { padding: 70px 0; }
.section-title { 
  font-size: 1.75rem; 
  text-align: center; 
  margin-bottom: 45px; 
  color: var(--text-primary); 
  font-weight: 300; 
  letter-spacing: 0.02em;
  position: relative;
}
.section-title::after {
  content: ''; position: absolute; bottom: -12px; left: 50%; transform: translateX(-50%);
  width: 50px; height: 3px; background: linear-gradient(90deg, transparent, var(--color-primary), transparent);
  border-radius: 2px;
}

.modules-grid { 
  display: grid; 
  grid-template-columns: repeat(auto-fill, minmax(170px, 1fr)); 
  gap: 24px; 
}

.module-card {
  background: var(--bg-card); 
  backdrop-filter: blur(var(--glass-blur));
  border-radius: var(--radius-lg); 
  padding: 30px 20px; 
  text-align: center;
  border: 1px solid rgba(255,255,255,0.8); 
  cursor: pointer;
  transition: all var(--transition-smooth); 
  box-shadow: var(--shadow-card);
  position: relative;
  overflow: hidden;
}
.module-card::before {
  content: ''; position: absolute; top: 0; left: 0; right: 0;
  height: 3px; background: linear-gradient(90deg, var(--color-primary), var(--accent-gold), var(--color-primary));
  opacity: 0; transition: opacity var(--transition-fast);
}
.module-card:hover { 
  transform: translateY(-8px); 
  box-shadow: var(--shadow-hover); 
  border-color: rgba(255, 107, 53, 0.3);
}
.module-card:hover::before { opacity: 1; }

.module-icon { 
  font-size: 2.25rem; 
  margin-bottom: 16px; 
  transition: transform var(--transition-smooth);
}
.module-card:hover .module-icon { transform: scale(1.1); }
.module-title { font-size: 0.9375rem; margin-bottom: 8px; color: var(--text-primary); font-weight: 500; }
.module-desc { font-size: 0.75rem; color: var(--text-tertiary); margin-bottom: 20px; line-height: 1.5; }

.module-btn {
  background: var(--color-primary-bg); 
  color: var(--color-primary);
  border: 1px solid rgba(255, 107, 53, 0.25); 
  padding: 8px 22px;
  border-radius: var(--radius-full); 
  font-size: 0.75rem; 
  cursor: pointer; 
  transition: all var(--transition-fast);
  font-weight: 500;
}
.module-btn:hover { 
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light)); 
  color: var(--text-white);
  border-color: transparent;
  box-shadow: 0 4px 16px rgba(255, 107, 53, 0.3);
}

/* 任务列表 */
.task-list { padding: 30px 0 60px; }
.title-box { display: flex; justify-content: space-between; align-items: center; margin-bottom: 32px; }
.title-box h3 { 
  font-size: 1.5rem; 
  color: var(--text-primary); 
  font-weight: 300; 
  letter-spacing: 0.02em;
}
.more { 
  color: var(--color-primary); 
  font-size: 0.875rem; 
  cursor: pointer; 
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 4px;
  transition: all var(--transition-fast);
}
.more:hover { gap: 8px; }

.task-card-list { 
  display: grid; 
  grid-template-columns: repeat(auto-fill, minmax(290px, 1fr)); 
  gap: 24px; 
}

.task-card {
  background: var(--bg-card); 
  backdrop-filter: blur(var(--glass-blur));
  border-radius: var(--radius-lg); 
  padding: 26px; 
  border: 1px solid rgba(255,255,255,0.8);
  cursor: pointer; 
  transition: all var(--transition-smooth); 
  position: relative; 
  box-shadow: var(--shadow-card);
  overflow: hidden;
}
.task-card::before {
  content: ''; position: absolute; top: 0; left: 0; right: 0;
  height: 3px; background: linear-gradient(90deg, transparent, var(--color-primary), transparent);
  opacity: 0; transition: opacity var(--transition-fast);
}
.task-card:hover { 
  transform: translateY(-6px); 
  box-shadow: var(--shadow-hover); 
  border-color: rgba(255, 107, 53, 0.2);
}
.task-card:hover::before { opacity: 1; }

.tag { 
  position: absolute; 
  top: 18px; 
  right: 20px; 
  font-size: 0.6875rem; 
  padding: 5px 12px; 
  border-radius: var(--radius-full);
  font-weight: 500;
}
.status-0 { 
  background: rgba(255, 107, 53, 0.12); 
  color: var(--color-primary-dark); 
  border: 1px solid rgba(255, 107, 53, 0.15);
}
.status-1 { 
  background: rgba(243, 156, 18, 0.12); 
  color: #D68910; 
  border: 1px solid rgba(243, 156, 18, 0.15);
}
.status-2 { 
  background: rgba(39, 174, 96, 0.12); 
  color: var(--secondary-dark); 
  border: 1px solid rgba(39, 174, 96, 0.15);
}
.status-3 { 
  background: rgba(149, 165, 166, 0.12); 
  color: #7F8C8D; 
  border: 1px solid rgba(149, 165, 166, 0.15);
}

.task-type { 
  font-size: 0.6875rem; 
  color: var(--color-primary); 
  margin-bottom: 10px; 
  font-weight: 500; 
  text-transform: uppercase; 
  letter-spacing: 0.06em;
}
.task-title { 
  font-size: 1.0625rem; 
  margin-bottom: 10px; 
  color: var(--text-primary); 
  font-weight: 500;
  line-height: 1.4;
}
.task-desc {
  font-size: 0.8125rem; 
  color: var(--text-secondary); 
  margin-bottom: 18px; 
  line-height: 1.6;
  display: -webkit-box; 
  -webkit-line-clamp: 2; 
  -webkit-box-orient: vertical; 
  overflow: hidden;
}
.task-bottom { 
  display: flex; 
  justify-content: space-between; 
  align-items: center;
  font-size: 0.75rem; 
  color: var(--text-tertiary); 
  padding-top: 14px;
  border-top: 1px solid var(--border-light);
}
.price { 
  color: var(--color-primary); 
  font-weight: 600; 
  font-size: 1.125rem;
  display: flex;
  align-items: baseline;
  gap: 2px;
}
.price::before { content: '¥'; font-size: 0.875rem; }

.empty-tip { 
  grid-column: 1/-1; 
  text-align: center; 
  padding: 80px 0; 
  color: var(--text-tertiary); 
  font-size: 0.9375rem;
  background: var(--bg-card);
  border-radius: var(--radius-lg);
}

/* 弹窗 */
.modal-mask {
  position: fixed; top: 0; left: 0; width: 100vw; height: 100vh;
  background: rgba(0, 0, 0, 0.3); display: flex; align-items: center; justify-content: center;
  z-index: 9999; backdrop-filter: blur(6px);
}
.modal-content {
  width: 90%; max-width: 500px;
  background: rgba(255, 255, 255, 0.95); backdrop-filter: blur(25px);
  border-radius: 24px; overflow: hidden;
  box-shadow: 0 12px 48px rgba(0,0,0,0.08);
  border: 1px solid rgba(255,255,255,0.9);
  animation: modalIn 0.3s ease;
}
@keyframes modalIn { from { opacity: 0; transform: scale(0.95); } to { opacity: 1; transform: scale(1); } }

.modal-header { padding: 22px 28px; border-bottom: 1px solid rgba(0,0,0,0.05); display: flex; justify-content: space-between; align-items: center; }
.modal-header h3 { font-size: 18px; color: var(--text-primary); font-weight: 500; margin: 0; }
.close { background: none; border: none; font-size: 22px; color: var(--text-tertiary); cursor: pointer; width: 32px; height: 32px; border-radius: 50%; display: flex; align-items: center; justify-content: center; }
.close:hover { background: var(--bg-warm); }

.modal-body { padding: 24px; }
.form-item { margin-bottom: 18px; }
.form-item label { display: block; font-size: 14px; margin-bottom: 6px; color: var(--text-primary); font-weight: 500; }
.form-item input, .form-item textarea, .form-item select {
  width: 100%; padding: 12px 16px; border: 1px solid rgba(0,0,0,0.08);
  border-radius: 12px; font-size: 14px; outline: none; transition: 0.2s;
  background: rgba(255,255,255,0.6);
}
.form-item input:focus, .form-item textarea:focus, .form-item select:focus {
  border-color: var(--color-primary-light); box-shadow: 0 0 0 3px var(--color-primary-bg);
}

.modal-footer { padding: 18px 24px; border-top: 1px solid rgba(0,0,0,0.05); display: flex; justify-content: flex-end; gap: 12px; background: rgba(248,246,243,0.5); }
.btn-cancel { padding: 10px 22px; border: 1px solid rgba(0,0,0,0.08); background: var(--bg-white); border-radius: 50px; cursor: pointer; font-size: 14px; color: var(--text-secondary); }
.btn-submit { padding: 10px 24px; background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light)); color: #FFF; border: none; border-radius: 50px; cursor: pointer; font-size: 14px; font-weight: 500; box-shadow: 0 4px 16px rgba(126,184,218,0.25); }
.btn-submit:hover { box-shadow: 0 6px 20px rgba(126,184,218,0.35); }

@media (max-width: 768px) {
  .modules-grid { grid-template-columns: repeat(2, 1fr); }
  .task-card-list { grid-template-columns: 1fr; }
  .banner { padding: 60px 0; }
  .banner h1 { font-size: 30px; }
}
</style>
