<template>
  <div class="orders-page">
    <NavBar />

    <div class="page-header">
      <div class="container">
        <button class="back-btn" @click="$router.back()">
          <span class="back-icon">←</span>
          返回
        </button>
        <h1 class="page-title">我的订单</h1>
      </div>
    </div>

    <div class="container">
      <div class="tabs">
        <div
          class="tab-item"
          :class="{ active: activeTab === 'buyer' }"
          @click="activeTab = 'buyer'; loadOrders()"
        >
          我买到的
        </div>
        <div
          class="tab-item"
          :class="{ active: activeTab === 'seller' }"
          @click="activeTab = 'seller'; loadOrders()"
        >
          我卖出的
        </div>
      </div>

      <div class="orders-list" v-if="orders.length > 0">
        <div class="order-card" v-for="order in orders" :key="order.id">
          <div class="order-header">
            <span class="order-no">订单号：{{ order.orderNo }}</span>
            <span class="order-status" :class="'status-' + order.status">
              {{ getStatusText(order.status) }}
            </span>
          </div>

          <div class="order-body">
            <div class="item-info">
              <div class="item-icon">📦</div>
              <div class="item-detail">
                <h4>{{ order.itemTitle }}</h4>
                <p class="item-price">¥ {{ order.price }}</p>
              </div>
            </div>

            <div class="order-meta">
              <div class="meta-item">
                <span class="label">{{ activeTab === 'buyer' ? '卖家' : '买家' }}：</span>
                <span class="value">{{ activeTab === 'buyer' ? order.sellerName : order.buyerName }}</span>
              </div>
              <div class="meta-item">
                <span class="label">交易地点：</span>
                <span class="value">{{ order.address }}</span>
              </div>
              <div class="meta-item" v-if="order.remark">
                <span class="label">备注：</span>
                <span class="value">{{ order.remark }}</span>
              </div>
              <div class="meta-item">
                <span class="label">下单时间：</span>
                <span class="value">{{ formatTime(order.createTime) }}</span>
              </div>
              <div class="meta-item" v-if="order.payTime">
                <span class="label">付款时间：</span>
                <span class="value">{{ formatTime(order.payTime) }}</span>
              </div>
              <div class="meta-item" v-if="order.shipTime">
                <span class="label">发货时间：</span>
                <span class="value">{{ formatTime(order.shipTime) }}</span>
              </div>
              <div class="meta-item" v-if="order.finishTime">
                <span class="label">完成时间：</span>
                <span class="value">{{ formatTime(order.finishTime) }}</span>
              </div>
            </div>
          </div>

          <div class="order-footer">
            <div class="action-buttons">
              <template v-if="activeTab === 'buyer'">
                <button
                  v-if="order.status === 0"
                  class="btn btn-primary"
                  @click="handlePay(order)"
                >
                  立即付款
                </button>
                <button
                  v-if="order.status === 2"
                  class="btn btn-success"
                  @click="handleFinish(order)"
                >
                  确认收货
                </button>
                <button
                  v-if="order.status === 0"
                  class="btn btn-outline"
                  @click="handleCancel(order)"
                >
                  取消订单
                </button>
              </template>

              <template v-if="activeTab === 'seller'">
                <template v-if="order.status === 1">
                  <span class="status-tip">买家已付款，等待发货</span>
                  <button
                    class="btn btn-primary"
                    @click="handleShip(order)"
                  >
                    发货
                  </button>
                </template>
                <template v-if="order.status >= 2 && order.status < 4">
                  <span class="status-tip">等待买家确认收货</span>
                </template>
              </template>
            </div>
          </div>

          <div class="status-timeline" v-if="order.status > 0">
            <div class="timeline-item" :class="{ completed: order.status >= 1 }">
              <div class="timeline-dot"></div>
              <div class="timeline-content">
                <span class="timeline-title">已付款</span>
                <span class="timeline-time" v-if="order.payTime">{{ formatTime(order.payTime) }}</span>
              </div>
            </div>
            <div class="timeline-item" :class="{ completed: order.status >= 2 }">
              <div class="timeline-dot"></div>
              <div class="timeline-content">
                <span class="timeline-title">已发货</span>
                <span class="timeline-time" v-if="order.shipTime">{{ formatTime(order.shipTime) }}</span>
              </div>
            </div>
            <div class="timeline-item" :class="{ completed: order.status >= 3 }">
              <div class="timeline-dot"></div>
              <div class="timeline-content">
                <span class="timeline-title">已完成</span>
                <span class="timeline-time" v-if="order.finishTime">{{ formatTime(order.finishTime) }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div v-else class="empty-state">
        <div class="empty-icon">📋</div>
        <p>暂无订单</p>
        <button class="btn btn-primary" @click="$router.push('/secondhand')">
          去逛逛
        </button>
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
const activeTab = ref('buyer')
const orders = ref([])

const getStatusText = (status) => {
  const statusMap = {
    0: '待付款',
    1: '已付款待发货',
    2: '已发货待确认',
    3: '交易完成',
    4: '已取消'
  }
  return statusMap[status] || '未知状态'
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const loadOrders = async () => {
  const token = localStorage.getItem('token')
  if (!token) {
    alert('请先登录')
    router.push('/login')
    return
  }

  try {
    const url = activeTab.value === 'buyer'
      ? '/secondhand/orders/buyer'
      : '/secondhand/orders/seller'

    const res = await api.get(url, {
      headers: { Authorization: 'Bearer ' + token }
    })

    if (res.data.code === 200) {
      orders.value = res.data.data
    } else {
      console.error('获取订单失败:', res.data.msg)
    }
  } catch (err) {
    console.error('获取订单失败', err)
  }
}

const handlePay = async (order) => {
  if (!confirm('确认付款？')) return

  const token = localStorage.getItem('token')
  try {
    const res = await api.post(
      `/secondhand/order/${order.id}/pay`,
      {},
      { headers: { Authorization: 'Bearer ' + token } }
    )
    if (res.data.code === 200) {
      alert('付款成功！')
      loadOrders()
    } else {
      alert('付款失败：' + res.data.msg)
    }
  } catch (err) {
    console.error('付款失败', err)
    alert('付款失败，请重试')
  }
}

const handleShip = async (order) => {
  if (!confirm('确认发货？')) return

  const token = localStorage.getItem('token')
  try {
    const res = await api.post(
      `/secondhand/order/${order.id}/ship`,
      {},
      { headers: { Authorization: 'Bearer ' + token } }
    )
    if (res.data.code === 200) {
      alert('发货成功！')
      loadOrders()
    } else {
      alert('发货失败：' + res.data.msg)
    }
  } catch (err) {
    console.error('发货失败', err)
    alert('发货失败，请重试')
  }
}

const handleFinish = async (order) => {
  if (!confirm('确认收货？')) return

  const token = localStorage.getItem('token')
  try {
    const res = await api.post(
      `/secondhand/order/${order.id}/finish`,
      {},
      { headers: { Authorization: 'Bearer ' + token } }
    )
    if (res.data.code === 200) {
      alert('交易完成！')
      loadOrders()
    } else {
      alert('确认失败：' + res.data.msg)
    }
  } catch (err) {
    console.error('确认失败', err)
    alert('确认失败，请重试')
  }
}

const handleCancel = async (order) => {
  if (!confirm('确认取消订单？')) return

  const token = localStorage.getItem('token')
  try {
    const res = await api.post(
      `/secondhand/order/${order.id}/cancel`,
      {},
      { headers: { Authorization: 'Bearer ' + token } }
    )
    if (res.data.code === 200) {
      alert('订单已取消')
      loadOrders()
    } else {
      alert('取消失败：' + res.data.msg)
    }
  } catch (err) {
    console.error('取消失败', err)
    alert('取消失败，请重试')
  }
}

onMounted(() => {
  loadOrders()
})
</script>

<style>
:root {
  --bg-page: #f7f6f3;
  --bg-white: #fff;
  --bg-warm: #f9f7f4;
  --bg-muted: #f8f7f4;
  --text-primary: #2c2416;
  --text-secondary: #6d5d4b;
  --text-tertiary: #9c8c7a;
  --color-primary: #c98b5c;
  --color-primary-dark: #b87646;
  --color-primary-light: #e4b48e;
  --color-primary-bg: #f5ebe3;
  --color-success: #4caf50;
  --color-warning: #ff9800;
  --border-light: #e8e2d9;
  --shadow-card: 0 4px 12px rgba(0,0,0,0.06);
  --radius-sm: 8px;
  --radius-md: 12px;
  --radius-lg: 16px;
  --space-md: 16px;
  --space-lg: 24px;
  --space-xl: 40px;
  --transition-fast: 0.2s ease;
  --font-display: 'PingFang SC','Microsoft YaHei',sans-serif;
}
* { box-sizing: border-box; margin: 0; padding: 0; }
</style>

<style scoped>
.orders-page { min-height: 100vh; background: var(--bg-page); padding-bottom: 80px; }
.container { max-width: 960px; margin: 0 auto; padding: 0 var(--space-lg); }

.page-header {
  background: linear-gradient(135deg, #2C2416 0%, #4A3728 50%, var(--color-primary-dark) 100%);
  color: #FFF;
  padding: var(--space-xl) 0;
  margin-bottom: var(--space-lg);
  position: relative;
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
.back-btn:hover { background: rgba(255,255,255,0.22); }
.back-icon { font-size: 16px; }
.page-title { text-align: center; font-family: var(--font-display); font-size: 2rem; font-weight: 500; }

.tabs {
  display: flex;
  background: var(--bg-white);
  border-radius: var(--radius-md);
  padding: 4px;
  margin-bottom: var(--space-lg);
  box-shadow: var(--shadow-card);
}
.tab-item {
  flex: 1;
  text-align: center;
  padding: 12px;
  cursor: pointer;
  border-radius: var(--radius-sm);
  font-size: 0.9375rem;
  color: var(--text-secondary);
  transition: all var(--transition-fast);
}
.tab-item:hover { color: var(--color-primary); }
.tab-item.active {
  background: var(--color-primary);
  color: #FFF;
}

.orders-list { display: flex; flex-direction: column; gap: 16px; }

.order-card {
  background: var(--bg-white);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-card);
  overflow: hidden;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-light);
  background: var(--bg-warm);
}
.order-no { font-size: 0.8125rem; color: var(--text-tertiary); }
.order-status {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 0.75rem;
  font-weight: 500;
}
.status-0 { background: #fff3e0; color: #ff9800; }
.status-1 { background: #e3f2fd; color: #2196f3; }
.status-2 { background: #e8f5e9; color: #4caf50; }
.status-3 { background: #f5f5f5; color: #9e9e9e; }
.status-4 { background: #fce4ec; color: #e91e63; }

.order-body { padding: 20px; }

.item-info {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px dashed var(--border-light);
}
.item-icon { font-size: 48px; }
.item-detail h4 { font-size: 1.0625rem; color: var(--text-primary); margin-bottom: 6px; }
.item-price { font-size: 1.25rem; font-weight: 600; color: var(--color-primary); }

.order-meta { display: flex; flex-direction: column; gap: 8px; }
.meta-item { display: flex; font-size: 0.875rem; }
.meta-item .label { color: var(--text-tertiary); min-width: 80px; }
.meta-item .value { color: var(--text-secondary); }

.order-footer {
  padding: 16px 20px;
  border-top: 1px solid var(--border-light);
  background: var(--bg-muted);
}
.action-buttons { display: flex; justify-content: flex-end; align-items: center; gap: 12px; }
.status-tip { font-size: 0.875rem; color: var(--text-tertiary); }

.btn {
  padding: 8px 20px;
  border-radius: var(--radius-sm);
  font-size: 0.875rem;
  cursor: pointer;
  transition: all var(--transition-fast);
  border: none;
  font-weight: 500;
}
.btn-primary {
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-dark) 100%);
  color: #FFF;
  box-shadow: 0 2px 6px rgba(177, 116, 78, 0.2);
}
.btn-primary:hover { box-shadow: 0 4px 12px rgba(177, 116, 78, 0.3); }
.btn-success {
  background: linear-gradient(135deg, #4caf50 0%, #388e3c 100%);
  color: #FFF;
}
.btn-success:hover { box-shadow: 0 4px 12px rgba(76, 175, 80, 0.3); }
.btn-outline {
  background: var(--bg-white);
  border: 1px solid var(--border-light);
  color: var(--text-secondary);
}
.btn-outline:hover { background: var(--bg-warm); }

.status-timeline {
  display: flex;
  justify-content: space-around;
  padding: 16px 20px;
  background: var(--bg-warm);
  border-top: 1px solid var(--border-light);
}
.timeline-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  position: relative;
  flex: 1;
}
.timeline-item:not(:last-child)::after {
  content: '';
  position: absolute;
  top: 8px;
  left: 50%;
  width: 100%;
  height: 2px;
  background: var(--border-light);
}
.timeline-item.completed:not(:last-child)::after { background: var(--color-primary); }
.timeline-dot {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background: var(--border-light);
  border: 2px solid var(--bg-warm);
  z-index: 1;
}
.timeline-item.completed .timeline-dot { background: var(--color-primary); }
.timeline-content { text-align: center; }
.timeline-title { font-size: 0.75rem; color: var(--text-tertiary); display: block; }
.timeline-item.completed .timeline-title { color: var(--text-primary); }
.timeline-time { font-size: 0.625rem; color: var(--text-tertiary); }

.empty-state {
  text-align: center;
  padding: 80px 0;
}
.empty-icon { font-size: 64px; margin-bottom: 20px; }
.empty-state p { color: var(--text-tertiary); margin-bottom: 24px; font-size: 1rem; }

@media (max-width: 768px) {
  .page-title { font-size: 1.5rem; }
  .order-header { flex-direction: column; align-items: flex-start; gap: 8px; }
  .status-timeline { flex-direction: column; gap: 12px; }
  .timeline-item:not(:last-child)::after { display: none; }
  .action-buttons { flex-direction: column; }
  .action-buttons .btn { width: 100%; }
}
</style>