﻿﻿﻿﻿﻿<template>
  <div class="service-page">
    <NavBar />
    
    <div class="page-header">
      <div class="container">
        <button class="back-btn" @click="$router.back()">
          <span class="back-icon">←</span>
          返回
        </button>
        <h1 class="page-title">校园小卖铺</h1>
        <p class="page-subtitle">零食、饮料、日用品，送货上门</p>
      </div>
    </div>

    <div class="container">
      <div class="service-intro">
        <div class="intro-card">
          <div class="intro-icon">🛒</div>
          <h3>服务介绍</h3>
          <p>校园小卖铺提供各类零食、饮料、日用品等商品，线上点单，快速配送到宿舍，让你足不出户享受便捷购物体验。</p>
        </div>
        
        <div class="features-grid">
          <div class="feature-item">
            <div class="feature-icon">🚚</div>
            <h4>快速配送</h4>
            <p>30分钟内送达</p>
          </div>
          <div class="feature-item">
            <div class="feature-icon">💯</div>
            <h4>品质保证</h4>
            <p>正品保证，放心购买</p>
          </div>
          <div class="feature-item">
            <div class="feature-icon">💰</div>
            <h4>价格实惠</h4>
            <p>比超市更便宜</p>
          </div>
          <div class="feature-item">
            <div class="feature-icon">📱</div>
            <h4>便捷下单</h4>
            <p>手机一键下单</p>
          </div>
        </div>
      </div>

      <div class="products-section">
        <h3 class="section-title">热门商品</h3>
        <div v-if="productsLoading" class="loading-tip">加载商品数据中...</div>
        <div class="product-grid" v-else-if="products.length > 0">
          <div class="product-card" v-for="product in products" :key="product.id">
            <div class="product-image">{{ product.icon }}</div>
            <h4 class="product-name">{{ product.name }}</h4>
            <p class="product-desc">{{ product.desc }}</p>
            <div class="product-footer">
              <span class="product-price">¥ {{ product.price.toFixed(2) }}</span>
              <button class="product-btn" @click="buyProduct(product)">购买</button>
            </div>
          </div>
        </div>
        <div v-else class="loading-tip">暂无商品数据，请先发布小卖铺任务</div>
      </div>

      <div class="action-section">
        <button class="publish-btn" @click="showPublishModal = true">
          发布小卖铺任务
        </button>
      </div>

      <div class="task-list-section">
        <h3 class="section-title">最新小卖铺任务</h3>
        <div class="task-grid">
          <div class="task-card" v-for="task in tasks" :key="task.id" @click="toDetail(task.id)">
            <div class="task-header">
              <span class="task-tag">校园小卖铺</span>
              <span class="task-time">{{ formatTime(task.createTime) }}</span>
            </div>
            <h4 class="task-title">{{ task.title }}</h4>
            <p class="task-desc">{{ task.content }}</p>
            <div class="task-footer">
              <span class="task-price">¥ {{ task.money }}</span>
              <button class="task-btn" @click.stop="takeTask(task)">接单</button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 发布任务弹窗 -->
    <div class="modal-mask" v-if="showPublishModal" @click="showPublishModal = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>发布小卖铺任务</h3>
          <button class="close" @click="showPublishModal = false">×</button>
        </div>
        <form @submit.prevent="submitTask">
          <div class="modal-body">
            <div class="form-item">
              <label>任务标题</label>
              <input type="text" placeholder="请输入任务标题" v-model="taskForm.title" />
            </div>
            <div class="form-item">
              <label>任务描述</label>
              <textarea placeholder="详细描述任务要求" v-model="taskForm.content"></textarea>
            </div>
            <div class="form-item">
              <label>赏金 (元)</label>
              <input type="number" placeholder="请输入赏金金额" v-model="taskForm.money" />
            </div>
            <div class="form-item">
              <label>截止时间</label>
              <input type="datetime-local" v-model="endTimeTemp" />
            </div>
          </div>
          <div class="modal-footer">
            <button class="btn-cancel" type="button" @click="showPublishModal = false">取消</button>
            <button class="btn-submit" type="submit">确认发布</button>
          </div>
        </form>
      </div>
    </div>

    <FootBar />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import NavBar from '../../components/NavBar.vue'
import FootBar from '../../components/FootBar.vue'
import api from '@/api'

const router = useRouter()
const showPublishModal = ref(false)
const endTimeTemp = ref('')
const tasks = ref([])

const products = ref([])
const productsLoading = ref(false)

const fetchProducts = async () => {
  productsLoading.value = true
  try {
    const res = await api.get('/shop/product/list')
    if (res.data.code === 200 && res.data.data) {
      products.value = res.data.data
    }
  } catch (e) {
    console.error('获取商品数据失败', e)
  } finally {
    productsLoading.value = false
  }
}

const taskForm = ref({
  title: '',
  content: '',
  money: 0,
  endTime: '',
  serverModule: 3
})

const getTasks = async () => {
  try {
    const token = localStorage.getItem('token')
    const res = await api.get('/task/list', {
      params: { page: 1, size: 50, serverModule: 3 },
      headers: token ? { Authorization: token } : {}
    })
    if (res.data.code === 200) {
      tasks.value = res.data.data.list || res.data.data || []
    }
  } catch (err) {
    console.error('获取任务失败', err)
  }
}

const submitTask = async () => {
  if (!taskForm.value.title || !taskForm.value.content) {
    alert('请完善任务信息')
    return
  }
  if (!taskForm.value.money || taskForm.value.money <= 0) {
    alert('赏金必须大于0')
    return
  }
  if (!endTimeTemp.value) {
    alert('请选择结束时间')
    return
  }
  const token = localStorage.getItem('token')
  if (!token) { alert('请先登录'); router.push('/login'); return }

  taskForm.value.endTime = endTimeTemp.value.replace('T', ' ') + ':00'

  try {
    const res = await api.post('/task/add', taskForm.value, {
      headers: { Authorization: token }
    })
    if (res.data.code === 200) {
      alert('发布成功！已通知管理员审核')
      showPublishModal.value = false
      taskForm.value = { title: '', content: '', money: 0, endTime: '', serverModule: 3 }
      endTimeTemp.value = ''
      getTasks()
    } else {
      alert('失败：' + res.data.msg)
    }
  } catch (err) {
    console.error(err)
    alert('发布失败')
  }
}

const takeTask = async (task) => {
  const token = localStorage.getItem('token')
  if (!token) { alert('请先登录'); return }
  if (!confirm(`确认接单【${task.title}】？`)) return
  try {
    const res = await api.post('/task/takeTask', null, {
      headers: { Authorization: token },
      params: { taskId: task.id }
    })
    if (res.data.code === 200) { alert('接单成功！'); getTasks() }
    else { alert('接单失败：' + res.data.msg) }
  } catch (err) { alert('接单失败，请重试') }
}

const formatTime = (time) => {
  if (!time) return ''
  return time.replace('T', ' ').substring(0, 16)
}

const toDetail = (id) => { router.push(`/task/detail/${id}`) }

const buyProduct = (product) => {
  showPublishModal.value = true
  taskForm.value.title = `购买${product.name}`
  taskForm.value.content = `需要代购${product.name}（${product.desc}），价格¥${product.price.toFixed(2)}，请配送到宿舍。`
  taskForm.value.money = product.price + 5
}

onMounted(() => { getTasks(); fetchProducts() })
</script>

<style>
/* 全局变量（保证整个项目样式统一） */
:root {
  --bg-page: #f7f6f3;
  --bg-white: #fff;
  --bg-card: #fffefb;
  --bg-warm: #f9f7f4;
  --bg-muted: #f8f7f4;

  --text-primary: #2c2416;
  --text-secondary: #6d5d4b;
  --text-tertiary: #9c8c7a;

  --color-primary: #c98b5c;
  --color-primary-dark: #b87646;
  --color-primary-light: #e4b48e;
  --color-primary-bg: #f5ebe3;

  --border-light: #e8e2d9;
  --border-card: #f0e9e0;

  --shadow-xs: 0 1px 3px rgba(0,0,0,0.05);
  --shadow-sm: 0 2px 8px rgba(0,0,0,0.06);
  --shadow-card: 0 4px 12px rgba(0,0,0,0.06);
  --shadow-md: 0 8px 24px rgba(0,0,0,0.1);
  --shadow-lg: 0 10px 30px rgba(0,0,0,0.12);

  --radius-sm: 8px;
  --radius-md: 12px;
  --radius-lg: 16px;

  --space-md: 16px;
  --space-lg: 24px;
  --space-xl: 40px;

  --transition-fast: 0.2s ease;
  --transition-smooth: 0.3s ease;

  --font-display: 'PingFang SC','Microsoft YaHei',sans-serif;
}
* {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}
</style>

<style scoped>
.service-page {
  min-height: 100vh;
  background: var(--bg-page);
  padding-bottom: 80px;
}

.container {
  max-width: 1120px;
  margin: 0 auto;
  padding: 0 var(--space-lg);
}

/* ===== Page Header ===== */
.page-header {
  background: linear-gradient(135deg, #2C2416 0%, #4A3728 50%, var(--color-primary-dark) 100%);
  color: #FFF;
  padding: var(--space-xl) 0;
  margin-bottom: var(--space-lg);
  position: relative;
  overflow: hidden;
}

.page-header::before {
  content: '';
  position: absolute;
  top: -60px;
  right: -60px;
  width: 240px;
  height: 240px;
  border-radius: 50%;
  background: rgba(255,255,255,0.03);
}

.page-header .container {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  position: relative;
  z-index: 1;
}

.back-btn {
  position: absolute;
  left: var(--space-lg);
  top: 50%;
  transform: translateY(-50%);
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background: rgba(255,255,255,0.12);
  border: 1px solid rgba(255,255,255,0.2);
  border-radius: var(--radius-sm);
  color: #FFF;
  cursor: pointer;
  transition: all var(--transition-fast);
  font-size: 0.875rem;
}

.back-btn:hover {
  background: rgba(255,255,255,0.22);
}

.back-icon { font-size: 16px; }

.page-title {
  font-family: var(--font-display);
  font-size: 2.25rem;
  font-weight: 500;
  margin-bottom: 10px;
  letter-spacing: 0.04em;
}

.page-subtitle {
  font-size: 1rem;
  opacity: 0.75;
}

/* ===== Intro Section ===== */
.service-intro { margin-bottom: var(--space-lg); }

.intro-card {
  background: var(--bg-white);
  padding: var(--space-lg);
  border-radius: var(--radius-md);
  text-align: center;
  margin-bottom: var(--space-lg);
  box-shadow: var(--shadow-card);
  border: 1px solid var(--border-light);
}

.intro-icon {
  font-size: 56px;
  margin-bottom: 16px;
}

.intro-card h3 {
  font-family: var(--font-display);
  font-size: 1.375rem;
  font-weight: 500;
  margin-bottom: 10px;
  color: var(--text-primary);
}

.intro-card p {
  font-size: 0.9375rem;
  color: var(--text-secondary);
  line-height: 1.7;
  max-width: 640px;
  margin: 0 auto;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 16px;
}

.feature-item {
  background: var(--bg-white);
  padding: 24px;
  border-radius: var(--radius-md);
  text-align: center;
  box-shadow: var(--shadow-xs);
  border: 1px solid var(--border-light);
  transition: all var(--transition-smooth);
}

.feature-item:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-md);
  border-color: var(--color-primary-light);
}

.feature-icon {
  font-size: 40px;
  margin-bottom: 12px;
}

.feature-item h4 {
  font-family: var(--font-display);
  font-size: 1.0625rem;
  font-weight: 500;
  margin-bottom: 6px;
  color: var(--text-primary);
}

.feature-item p {
  font-size: 0.8125rem;
  color: var(--text-tertiary);
}

/* ===== Products ===== */
.products-section {
  margin-bottom: var(--space-xl);
}

.loading-tip {
  text-align: center;
  padding: 40px;
  color: var(--text-tertiary);
  font-size: 0.875rem;
}

.section-title {
  font-family: var(--font-display);
  font-size: 1.5rem;
  font-weight: 500;
  margin-bottom: var(--space-md);
  color: var(--text-primary);
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 20px;
}

.product-card {
  background: var(--bg-white);
  padding: 24px;
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-card);
  border: 1px solid var(--border-light);
  transition: all var(--transition-smooth);
  text-align: center;
}

.product-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-md);
  border-color: var(--color-primary-light);
}

.product-image {
  font-size: 60px;
  margin-bottom: 16px;
  line-height: 1;
}

.product-name {
  font-family: var(--font-display);
  font-size: 1.125rem;
  font-weight: 500;
  color: var(--text-primary);
  margin-bottom: 6px;
}

.product-desc {
  font-size: 0.875rem;
  color: var(--text-secondary);
  margin-bottom: 20px;
}

.product-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16px;
  border-top: 1px solid var(--border-light);
}

.product-price {
  font-family: var(--font-display);
  font-size: 1.25rem;
  font-weight: 600;
  color: var(--color-primary);
}

.product-btn {
  padding: 8px 16px;
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-dark) 100%);
  color: #fff;
  border: none;
  border-radius: var(--radius-sm);
  font-size: 0.8125rem;
  cursor: pointer;
  transition: all var(--transition-fast);
  font-weight: 500;
}

.product-btn:hover {
  box-shadow: 0 4px 12px rgba(177, 116, 78, 0.3);
}

/* ===== Action ===== */
.action-section {
  text-align: center;
  margin-bottom: var(--space-xl);
}

.publish-btn {
  padding: 14px 44px;
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-dark) 100%);
  color: #FFF;
  border: none;
  border-radius: var(--radius-sm);
  font-size: 1rem;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-smooth);
  box-shadow: 0 2px 8px rgba(177,116,78,0.25);
}

.publish-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(177,116,78,0.35);
}

/* ===== Task List ===== */
.task-list-section { margin-bottom: var(--space-xl); }

.task-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.task-card {
  background: var(--bg-white);
  padding: 22px;
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-card);
  border: 1px solid var(--border-light);
  transition: all var(--transition-smooth);
  cursor: pointer;
}

.task-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-md);
  border-color: var(--color-primary-light);
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.task-tag {
  padding: 4px 12px;
  background: var(--color-primary-bg);
  color: var(--color-primary);
  border-radius: 20px;
  font-size: 0.6875rem;
  font-weight: 500;
}

.task-time {
  font-size: 0.75rem;
  color: var(--text-tertiary);
}

.task-title {
  font-family: var(--font-display);
  font-size: 1rem;
  font-weight: 500;
  margin-bottom: 8px;
  color: var(--text-primary);
}

.task-desc {
  font-size: 0.875rem;
  color: var(--text-secondary);
  margin-bottom: 16px;
  line-height: 1.6;
}

.task-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 14px;
  border-top: 1px solid var(--border-light);
}

.task-price {
  font-family: var(--font-display);
  font-size: 1.25rem;
  font-weight: 600;
  color: var(--color-primary);
}

.task-btn {
  padding: 8px 20px;
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-dark) 100%);
  color: #FFF;
  border: none;
  border-radius: var(--radius-sm);
  font-size: 0.8125rem;
  cursor: pointer;
  transition: all var(--transition-fast);
  font-weight: 500;
}

.task-btn:hover {
  box-shadow: 0 4px 12px rgba(177,116,78,0.3);
}

/* ===== Modal ===== */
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
  max-width: 560px;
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

.close {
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

.close:hover {
  color: var(--text-primary);
  background: var(--bg-warm);
}

.modal-body { padding: 28px 24px; }

.form-item { margin-bottom: 18px; }

.form-item label {
  display: block;
  margin-bottom: 6px;
  font-size: 0.8125rem;
  color: var(--text-primary);
  font-weight: 500;
}

.form-item input,
.form-item select,
.form-item textarea {
  width: 100%;
  padding: 10px 14px;
  border: 1px solid var(--border-light);
  border-radius: var(--radius-sm);
  font-size: 0.875rem;
  transition: all var(--transition-fast);
  font-family: inherit;
  background: var(--bg-white);
}

.form-item input:focus,
.form-item select:focus,
.form-item textarea:focus {
  outline: none;
  border-color: var(--color-primary-light);
  box-shadow: 0 0 0 3px var(--color-primary-bg);
}

.form-item textarea {
  min-height: 80px;
  resize: vertical;
  line-height: 1.6;
}

.modal-footer {
  padding: 18px 24px;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  border-top: 1px solid var(--border-light);
  background: var(--bg-muted);
}

.btn-cancel {
  padding: 10px 20px;
  border: 1px solid var(--border-light);
  background: var(--bg-white);
  border-radius: var(--radius-sm);
  cursor: pointer;
  transition: all var(--transition-fast);
  font-size: 0.875rem;
  font-weight: 500;
  color: var(--text-secondary);
}

.btn-cancel:hover {
  background: var(--bg-warm);
  color: var(--text-primary);
}

.btn-submit {
  padding: 10px 24px;
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-dark) 100%);
  color: #FFF;
  border: none;
  border-radius: var(--radius-sm);
  cursor: pointer;
  transition: all var(--transition-smooth);
  font-size: 0.875rem;
  font-weight: 500;
  box-shadow: 0 2px 6px rgba(177,116,78,0.2);
}

.btn-submit:hover {
  box-shadow: 0 4px 12px rgba(177,116,78,0.3);
}

@keyframes scaleIn {
  from { opacity: 0; transform: scale(0.9); }
  to { opacity: 1; transform: scale(1); }
}

/* 移动端适配 */
@media (max-width: 768px) {
  .features-grid { grid-template-columns: 1fr; }
  .product-grid { grid-template-columns: repeat(2, 1fr); }
  .page-title { font-size: 1.75rem; }
  .back-btn { left: var(--space-md); }
}
</style>