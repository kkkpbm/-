<template>
  <div class="service-page">
    <NavBar />

    <div class="page-header">
      <div class="container">
        <button class="back-btn" @click="$router.back()">
          <span class="back-icon">←</span>
          返回
        </button>
        <h1 class="page-title">积分商城</h1>
        <p class="page-subtitle">完成任务赚积分，兑换心仪礼品</p>
      </div>
    </div>

    <div class="container">
      <div class="points-info">
        <div class="points-card">
          <div class="points-badge">
            <span class="points-icon">🎁</span>
          </div>
          <div class="points-content">
            <h3>我的积分</h3>
            <div class="points-display">
              <span class="points-number">{{ userPoints }}</span>
              <span class="points-unit">积分</span>
            </div>
            <p class="points-desc">完成任务赚取积分，兑换心仪礼品</p>
          </div>
          <div class="points-actions">
            <button class="sign-btn" :class="{ signed: signedToday }" @click="handleSign">
              <span v-if="signedToday">✓ 已签到</span>
              <span v-else>📅 签到</span>
              <span v-if="continuousDays > 0" class="sign-days">连续{{ continuousDays }}天</span>
            </button>
            <button class="points-history-btn" @click="openScoreLog">
              <span>📊</span> 积分记录
            </button>
            <button class="orders-btn" @click="openOrders">
              <span>📋</span> 兑换记录
            </button>
          </div>
        </div>
      </div>

      <div class="earn-section">
        <h3 class="section-title">
          <span class="icon">💎</span> 赚取积分
        </h3>
        <div class="earn-grid">
          <div class="earn-card" @click="goTo('/home')">
            <div class="earn-icon">📋</div>
            <h4>完成任务</h4>
            <p>每完成一个任务获得10积分</p>
            <span class="earn-value">+10积分</span>
          </div>
          <div class="earn-card" @click="goTo('/task/publish')">
            <div class="earn-icon">📝</div>
            <h4>发布任务</h4>
            <p>成功发布任务获得5积分</p>
            <span class="earn-value">+5积分</span>
          </div>
          <div class="earn-card">
            <div class="earn-icon">⭐</div>
            <h4>评价任务</h4>
            <p>对完成的任务评价获得3积分</p>
            <span class="earn-value">+3积分</span>
          </div>
          <div class="earn-card" @click="handleSign">
            <div class="earn-icon">🎯</div>
            <h4>连续签到</h4>
            <p>每日签到获得1-5积分</p>
            <span class="earn-value">+1~5积分</span>
          </div>
        </div>
      </div>

      <div class="products-section">
        <h3 class="section-title">
          <span class="icon">🎁</span> 积分商品
        </h3>
        <div class="products-grid" v-if="products.length > 0">
          <div
            v-for="product in products"
            :key="product.id"
            class="product-card"
            :class="{ 'disabled': userPoints < product.price }"
          >
            <div class="product-image">
              <span class="product-icon">{{ product.icon }}</span>
            </div>
            <h4 class="product-name">{{ product.name }}</h4>
            <p class="product-desc">{{ product.description }}</p>
            <div class="product-footer">
              <span class="product-price">
                <span class="price-icon">⭐</span>
                {{ product.price }}
              </span>
              <button
                class="exchange-btn"
                @click="exchangeProduct(product)"
                :disabled="userPoints < product.price"
              >
                {{ userPoints >= product.price ? '兑换' : '积分不足' }}
              </button>
            </div>
          </div>
        </div>
        <div v-else class="empty-products">
          <p>暂无积分商品</p>
        </div>
      </div>

      <div class="task-list-section">
        <h3 class="section-title">
          <span class="icon">🔥</span> 最新积分任务
        </h3>
        <div class="task-grid" v-if="tasks.length > 0">
          <div class="task-card" v-for="task in tasks" :key="task.id" @click="toDetail(task.id)">
            <div class="task-header">
              <span class="task-tag">积分任务</span>
              <span class="task-time">{{ formatTime(task.createTime) }}</span>
            </div>
            <h4 class="task-title">{{ task.title }}</h4>
            <p class="task-desc">{{ truncate(task.content) }}</p>
            <div class="task-footer">
              <span class="task-price">¥ {{ task.money }}</span>
              <button class="task-btn" @click.stop="takeTask(task)">接单</button>
            </div>
          </div>
        </div>
        <div v-else class="empty-tasks">
          <p>暂无积分任务</p>
        </div>
      </div>
    </div>

    <div class="modal-mask" v-if="showScoreLog" @click="showScoreLog = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>积分记录</h3>
          <button class="close" @click="showScoreLog = false">×</button>
        </div>
        <div class="modal-body">
          <div v-if="scoreLogs.length === 0" class="empty-tip">暂无积分记录</div>
          <div v-for="log in scoreLogs" :key="log.id" class="score-item">
            <div class="score-icon" :class="log.type === 0 ? 'income' : 'expense'">
              {{ log.type === 0 ? '+' : '-' }}
            </div>
            <div class="score-info">
              <span class="score-remark">{{ log.remark || '积分变动' }}</span>
              <span class="score-time">{{ formatLogTime(log.createTime) }}</span>
            </div>
            <span class="score-value" :class="log.type === 0 ? 'plus' : 'minus'">
              {{ log.type === 0 ? '+' : '' }}{{ log.score }}
            </span>
          </div>
        </div>
      </div>
    </div>

    <div class="modal-mask" v-if="showOrders" @click="showOrders = false">
      <div class="modal-content modal-lg" @click.stop>
        <div class="modal-header">
          <h3>兑换记录</h3>
          <button class="close" @click="showOrders = false">×</button>
        </div>
        <div class="modal-body">
          <div v-if="orders.length === 0" class="empty-tip">暂无兑换记录</div>
          <div v-for="order in orders" :key="order.id" class="order-item">
            <div class="order-icon">🎁</div>
            <div class="order-info">
              <span class="order-name">{{ order.goodsName }}</span>
              <span class="order-no">订单号：{{ order.orderNo }}</span>
              <span class="order-time">{{ formatLogTime(order.createTime) }}</span>
            </div>
            <div class="order-status">
              <span :class="'status-' + order.status">
                {{ getOrderStatus(order.status) }}
              </span>
              <span class="order-cost">-{{ order.scoreCost }}积分</span>
              <button
                v-if="order.status === 0"
                class="cancel-btn"
                @click="cancelOrder(order)"
              >
                取消订单
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="modal-mask" v-if="showPublishModal" @click="showPublishModal = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>发布积分任务</h3>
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
const showScoreLog = ref(false)
const showOrders = ref(false)

const openScoreLog = async () => {
  showScoreLog.value = true
  await loadScoreLogs()
}

const openOrders = async () => {
  showOrders.value = true
  await loadOrders()
}

const endTimeTemp = ref('')
const tasks = ref([])
const userPoints = ref(0)
const scoreLogs = ref([])
const orders = ref([])
const products = ref([])
const signedToday = ref(false)
const continuousDays = ref(0)

const taskForm = ref({
  title: '',
  content: '',
  money: 0,
  endTime: '',
  serverModule: 8
})

const goTo = (path) => router.push(path)

const loadUserScore = async () => {
  try {
    const token = localStorage.getItem('token')
    if (!token) {
      userPoints.value = 0
      return
    }
    const res = await api.get('/score/my', {
      headers: { Authorization: 'Bearer ' + token }
    })
    if (res.data.code === 200) {
      userPoints.value = res.data.data.score || 0
    }
  } catch (e) {
    console.error('获取积分失败', e)
    userPoints.value = 0
  }
}

const loadSignStatus = async () => {
  try {
    const token = localStorage.getItem('token')
    if (!token) return
    const res = await api.get('/score/sign/status', {
      headers: { Authorization: 'Bearer ' + token }
    })
    if (res.data.code === 200) {
      signedToday.value = res.data.data.signedToday
      continuousDays.value = res.data.data.continuousDays
    }
  } catch (e) {
    console.error('获取签到状态失败', e)
  }
}

const handleSign = async () => {
  if (signedToday.value) {
    alert('今日已签到，明天再来吧！')
    return
  }
  try {
    const token = localStorage.getItem('token')
    if (!token) { alert('请先登录'); return }
    const res = await api.post('/score/sign', {}, {
      headers: { Authorization: 'Bearer ' + token }
    })
    if (res.data.code === 200) {
      const data = res.data.data
      alert(`签到成功！连续签到${data.continuousDays}天，获得${data.rewardScore}积分`)
      signedToday.value = true
      continuousDays.value = data.continuousDays
      loadUserScore()
    } else {
      alert(res.data.msg || '签到失败')
    }
  } catch (e) {
    console.error('签到失败', e)
    alert('签到失败，请重试')
  }
}

const loadProducts = async () => {
  try {
    const res = await api.get('/score/goods/list')
    if (res.data.code === 200) {
      products.value = res.data.data || []
    }
  } catch (e) {
    console.error('获取商品失败', e)
  }
}

const loadScoreLogs = async () => {
  try {
    const token = localStorage.getItem('token')
    const userId = localStorage.getItem('userId')
    if (!token || !userId) {
      scoreLogs.value = []
      return
    }
    const res = await api.get('/score/log', {
      params: { userId },
      headers: { Authorization: 'Bearer ' + token }
    })
    if (res.data.code === 200) {
      scoreLogs.value = res.data.data || []
    }
  } catch (e) {
    console.error('获取积分记录失败', e)
  }
}

const loadOrders = async () => {
  try {
    const token = localStorage.getItem('token')
    if (!token) {
      orders.value = []
      return
    }
    const res = await api.get('/score/orders', {
      headers: { Authorization: 'Bearer ' + token }
    })
    if (res.data.code === 200) {
      orders.value = res.data.data || []
    }
  } catch (e) {
    console.error('获取兑换记录失败', e)
  }
}

const getTasks = async () => {
  try {
    const token = localStorage.getItem('token')
    const res = await api.get('/task/list', {
      params: { page: 1, size: 50, serverModule: 8 },
      headers: token ? { Authorization: 'Bearer ' + token } : {}
    })
    if (res.data.code === 200) {
      tasks.value = res.data.data.list || res.data.data || []
    }
  } catch (err) {
    console.error('获取任务失败', err)
  }
}

const exchangeProduct = async (product) => {
  if (userPoints.value < product.price) {
    alert('积分不足，无法兑换')
    return
  }
  if (!confirm(`确认用${product.price}积分兑换「${product.name}」吗？`)) return

  try {
    const token = localStorage.getItem('token')
    const res = await api.post('/score/exchange', {
      goodsId: product.id
    }, {
      headers: { Authorization: 'Bearer ' + token }
    })
    if (res.data.code === 200) {
      alert(`兑换成功！订单号：${res.data.data.orderNo}\n请联系管理员领取奖品`)
      userPoints.value = res.data.data.newScore
    } else {
      alert('兑换失败：' + res.data.msg)
    }
  } catch (e) {
    alert('兑换失败，请重试')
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
      headers: { Authorization: 'Bearer ' + token }
    })
    if (res.data.code === 200) {
      alert('发布成功！已通知管理员审核')
      showPublishModal.value = false
      taskForm.value = { title: '', content: '', money: 0, endTime: '', serverModule: 8 }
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
      headers: { Authorization: 'Bearer ' + token },
      params: { taskId: task.id }
    })
    if (res.data.code === 200) { alert('接单成功！'); getTasks() }
    else { alert('接单失败：' + res.data.msg) }
  } catch (err) { alert('接单失败，请重试') }
}

const formatTime = (time) => {
  if (!time) return ''
  const d = new Date(time)
  if (isNaN(d.getTime())) return String(time).substring(0, 16)
  return d.toLocaleString('zh-CN', { month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
}

const formatLogTime = (time) => {
  if (!time) return ''
  const d = new Date(time)
  if (isNaN(d.getTime())) return String(time).substring(0, 16)
  return d.toLocaleString('zh-CN')
}

const truncate = (text) => {
  if (!text) return ''
  return text.length > 50 ? text.substring(0, 50) + '...' : text
}

const getOrderStatus = (status) => {
  const map = { 0: '待领取', 1: '已完成', 2: '已取消' }
  return map[status] || '未知'
}

const cancelOrder = async (order) => {
  if (!confirm(`确认取消订单「${order.goodsName}」吗？取消后积分将退还`)) return
  
  try {
    const token = localStorage.getItem('token')
    const res = await api.post(`/score/order/${order.id}/cancel`, {}, {
      headers: { Authorization: 'Bearer ' + token }
    })
    if (res.data.code === 200) {
      alert('订单已取消，积分已退还')
      await loadOrders()
      await loadUserScore()
    } else {
      alert('取消失败：' + res.data.msg)
    }
  } catch (e) {
    console.error('取消订单失败', e)
    alert('取消失败，请重试')
  }
}

const toDetail = (id) => { router.push(`/task/detail/${id}`) }

onMounted(() => {
  getTasks()
  loadUserScore()
  loadSignStatus()
  loadProducts()
})
</script>

<style scoped>
.service-page { min-height: 100vh; background: #f7f6f3; }
.container { max-width: 1120px; margin: 0 auto; padding: 0 24px; }

.page-header {
  background: linear-gradient(135deg, #2C2416 0%, #4A3728 50%, #b87646 100%);
  color: #FFF;
  padding: 40px 0;
  margin-bottom: 24px;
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
  left: 24px;
  top: 40px;
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background: rgba(255,255,255,0.12);
  border: 1px solid rgba(255,255,255,0.2);
  border-radius: 8px;
  color: #FFF;
  cursor: pointer;
  font-size: 0.875rem;
}
.back-btn:hover { background: rgba(255,255,255,0.22); }
.back-icon { font-size: 16px; }
.page-title { font-size: 2.25rem; font-weight: 500; margin-bottom: 10px; }
.page-subtitle { font-size: 1rem; opacity: 0.75; }

.points-info { margin-bottom: 24px; }
.points-card {
  background: #fff;
  padding: 24px;
  border-radius: 16px;
  position: relative;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0,0,0,0.06);
  border: 1px solid #e8e2d9;
}
.points-badge {
  position: absolute;
  top: -30px;
  right: -30px;
  width: 120px;
  height: 120px;
  background: linear-gradient(135deg, #f5ebe3 0%, transparent 70%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}
.points-icon { font-size: 48px; }
.points-content { position: relative; z-index: 1; }
.points-content h3 { font-size: 0.875rem; color: #9c8c7a; margin-bottom: 8px; font-weight: 500; }
.points-display { display: flex; align-items: baseline; gap: 8px; }
.points-number { font-size: 2.75rem; font-weight: 600; color: #c98b5c; }
.points-unit { font-size: 1rem; color: #6d5d4b; }
.points-desc { font-size: 0.875rem; color: #9c8c7a; margin-top: 6px; }

.points-actions {
  position: absolute;
  top: 24px;
  right: 24px;
  display: flex;
  gap: 8px;
  z-index: 100;
}
.points-actions button {
  position: relative;
  z-index: 101;
}
.sign-btn {
  padding: 8px 16px;
  background: linear-gradient(135deg, #c98b5c 0%, #b87646 100%);
  color: #FFF;
  border: none;
  border-radius: 8px;
  font-size: 0.8125rem;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 6px;
  pointer-events: auto;
  user-select: none;
  -webkit-user-select: none;
}
.sign-btn.signed { 
  background: #e8e2d9; 
  color: #6d5d4b; 
  cursor: default; 
  pointer-events: none;
}
.sign-days { font-size: 0.75rem; opacity: 0.9; }
.points-history-btn, .orders-btn {
  padding: 8px 16px;
  background: #f9f7f4;
  border: 1px solid #e4b48e;
  border-radius: 8px;
  font-size: 0.8125rem;
  color: #c98b5c;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 6px;
  pointer-events: auto;
  user-select: none;
  -webkit-user-select: none;
}
.points-history-btn:hover, .orders-btn:hover { background: #c98b5c; color: #FFF; }

.earn-section { margin-bottom: 24px; }
.section-title { display: flex; align-items: center; gap: 8px; font-size: 1.375rem; font-weight: 500; margin-bottom: 16px; color: #2c2416; }
.section-title .icon { font-size: 1.25rem; }
.earn-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(240px, 1fr)); gap: 16px; }
.earn-card {
  background: #fff;
  padding: 24px;
  border-radius: 12px;
  text-align: center;
  cursor: pointer;
  border: 1px solid #e8e2d9;
}
.earn-card:hover { transform: translateY(-4px); box-shadow: 0 8px 24px rgba(0,0,0,0.1); border-color: #e4b48e; }
.earn-icon { font-size: 40px; margin-bottom: 12px; }
.earn-card h4 { font-size: 1rem; font-weight: 500; margin-bottom: 6px; color: #2c2416; }
.earn-card p { font-size: 0.75rem; color: #9c8c7a; margin-bottom: 12px; line-height: 1.6; }
.earn-value { display: inline-block; padding: 6px 16px; background: rgba(39, 174, 96, 0.1); color: #27ae60; border-radius: 20px; font-size: 0.75rem; font-weight: 600; }

.products-section { margin-bottom: 24px; }
.products-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(260px, 1fr)); gap: 20px; }
.product-card {
  background: #fff;
  padding: 24px;
  border-radius: 16px;
  text-align: center;
  border: 1px solid #e8e2d9;
  box-shadow: 0 1px 3px rgba(0,0,0,0.05);
}
.product-card:hover:not(.disabled) { transform: translateY(-4px); box-shadow: 0 8px 24px rgba(0,0,0,0.1); border-color: #e4b48e; }
.product-card.disabled { opacity: 0.6; }
.product-image { width: 80px; height: 80px; margin: 0 auto 16px; background: #f9f7f4; border-radius: 50%; display: flex; align-items: center; justify-content: center; }
.product-icon { font-size: 40px; }
.product-name { font-size: 1rem; font-weight: 500; margin-bottom: 8px; color: #2c2416; }
.product-desc { font-size: 0.8125rem; color: #9c8c7a; margin-bottom: 16px; line-height: 1.6; }
.product-footer { display: flex; justify-content: space-between; align-items: center; }
.product-price { display: flex; align-items: center; gap: 4px; font-size: 1.125rem; font-weight: 600; color: #c98b5c; }
.price-icon { font-size: 1rem; }
.exchange-btn {
  padding: 8px 20px;
  background: linear-gradient(135deg, #c98b5c 0%, #b87646 100%);
  color: #FFF;
  border: none;
  border-radius: 8px;
  font-size: 0.8125rem;
  font-weight: 500;
  cursor: pointer;
}
.exchange-btn:hover:not(:disabled) { box-shadow: 0 4px 12px rgba(255, 107, 53, 0.3); }
.exchange-btn:disabled { background: #e8e2d9; cursor: not-allowed; }

.empty-products, .empty-tasks { text-align: center; padding: 40px 0; color: #9c8c7a; }

.task-list-section { margin-bottom: 40px; }
.task-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(300px, 1fr)); gap: 20px; }
.task-card {
  background: #fff;
  padding: 22px;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.06);
  border: 1px solid #e8e2d9;
  cursor: pointer;
}
.task-card:hover { transform: translateY(-4px); box-shadow: 0 8px 24px rgba(0,0,0,0.1); border-color: #e4b48e; }
.task-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.task-tag { padding: 4px 12px; background: #f5ebe3; color: #c98b5c; border-radius: 20px; font-size: 0.6875rem; font-weight: 500; }
.task-time { font-size: 0.75rem; color: #9c8c7a; }
.task-title { font-size: 1rem; font-weight: 500; margin-bottom: 8px; color: #2c2416; }
.task-desc { font-size: 0.875rem; color: #6d5d4b; margin-bottom: 16px; line-height: 1.6; }
.task-footer { display: flex; justify-content: space-between; align-items: center; }
.task-price { font-size: 1rem; font-weight: 600; color: #c98b5c; }
.task-btn { padding: 6px 16px; background: linear-gradient(135deg, #c98b5c 0%, #b87646 100%); color: #FFF; border: none; border-radius: 8px; font-size: 0.8125rem; cursor: pointer; }

.modal-mask { position: fixed; top: 0; left: 0; width: 100vw; height: 100vh; background: rgba(44, 36, 22, 0.4); display: flex; align-items: center; justify-content: center; z-index: 9999; }
.modal-content { width: 90%; max-width: 560px; background: #fff; border-radius: 16px; overflow: hidden; box-shadow: 0 10px 30px rgba(0,0,0,0.12); }
.modal-lg { max-width: 720px; }
.modal-header { padding: 22px 28px; border-bottom: 1px solid #e8e2d9; display: flex; justify-content: space-between; align-items: center; }
.modal-header h3 { font-size: 1.25rem; font-weight: 500; color: #2c2416; }
.close { background: none; border: none; font-size: 1.5rem; cursor: pointer; color: #9c8c7a; width: 32px; height: 32px; display: flex; align-items: center; justify-content: center; border-radius: 8px; }
.close:hover { color: #2c2416; background: #f9f7f4; }
.modal-body { padding: 28px 24px; max-height: 60vh; overflow-y: auto; }
.modal-footer { padding: 18px 24px; display: flex; justify-content: flex-end; gap: 12px; border-top: 1px solid #e8e2d9; background: #f8f7f4; }

.empty-tip { text-align: center; padding: 40px 0; color: #9c8c7a; }

.score-item { display: flex; align-items: center; gap: 16px; padding: 16px 0; border-bottom: 1px solid #f0e9e0; }
.score-icon { width: 40px; height: 40px; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 1.25rem; font-weight: 600; }
.score-icon.income { background: rgba(39, 174, 96, 0.1); color: #27ae60; }
.score-icon.expense { background: rgba(231, 76, 60, 0.1); color: #e74c3c; }
.score-info { flex: 1; }
.score-remark { display: block; font-size: 0.9375rem; color: #2c2416; margin-bottom: 4px; }
.score-time { font-size: 0.75rem; color: #9c8c7a; }
.score-value { font-size: 1.125rem; font-weight: 600; }
.score-value.plus { color: #27ae60; }
.score-value.minus { color: #e74c3c; }

.order-item { display: flex; align-items: center; gap: 16px; padding: 16px 0; border-bottom: 1px solid #f0e9e0; }
.order-icon { font-size: 32px; }
.order-info { flex: 1; }
.order-name { display: block; font-size: 0.9375rem; color: #2c2416; margin-bottom: 4px; font-weight: 500; }
.order-no { display: block; font-size: 0.75rem; color: #9c8c7a; margin-bottom: 2px; }
.order-time { font-size: 0.75rem; color: #9c8c7a; }
.order-status { text-align: right; }
.order-status span { display: block; }
.status-0 { color: #ff9800; font-weight: 500; }
.status-1 { color: #4caf50; font-weight: 500; }
.status-2 { color: #9e9e9e; }
.order-cost { font-size: 0.875rem; color: #e74c3c; margin-top: 4px; }
.cancel-btn {
  margin-top: 8px;
  padding: 4px 12px;
  background: #fff;
  border: 1px solid #e74c3c;
  color: #e74c3c;
  border-radius: 6px;
  font-size: 0.75rem;
  cursor: pointer;
}
.cancel-btn:hover {
  background: #e74c3c;
  color: #fff;
}

.form-item { margin-bottom: 18px; }
.form-item label { display: block; margin-bottom: 6px; font-size: 0.875rem; color: #2c2416; font-weight: 500; }
.form-item input, .form-item textarea { width: 100%; padding: 10px 14px; border: 1px solid #e8e2d9; border-radius: 8px; font-size: 0.875rem; background: #fff; }
.form-item input:focus, .form-item textarea:focus { outline: none; border-color: #e4b48e; box-shadow: 0 0 0 3px #f5ebe3; }
.form-item textarea { min-height: 80px; resize: vertical; line-height: 1.6; }

.btn-cancel { padding: 10px 20px; border: 1px solid #e8e2d9; background: #fff; border-radius: 8px; cursor: pointer; font-size: 0.875rem; font-weight: 500; color: #6d5d4b; }
.btn-cancel:hover { background: #f9f7f4; color: #2c2416; }
.btn-submit { padding: 10px 24px; background: linear-gradient(135deg, #c98b5c 0%, #b87646 100%); color: #FFF; border: none; border-radius: 8px; cursor: pointer; font-size: 0.875rem; font-weight: 500; }
.btn-submit:hover { box-shadow: 0 4px 12px rgba(177, 116, 78, 0.3); }

@media (max-width: 768px) {
  .earn-grid { grid-template-columns: 1fr; }
  .products-grid { grid-template-columns: repeat(2, 1fr); }
  .task-grid { grid-template-columns: 1fr; }
  .page-title { font-size: 1.75rem; }
  .points-actions { position: static; margin-top: 16px; justify-content: center; flex-wrap: wrap; }
}
</style>