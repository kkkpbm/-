<template>
  <div class="orders-page">
    <NavBar />
    
    <div class="page-header">
      <div class="container">
        <button class="back-btn" @click="$router.back()">
          <span class="back-icon">←</span>
          返回
        </button>
        <h1 class="page-title">我的外卖订单</h1>
      </div>
    </div>

    <div class="container">
      <div class="filter-bar">
        <button 
          v-for="filter in filters" 
          :key="filter.value"
          :class="['filter-btn', { active: currentFilter === filter.value }]"
          @click="currentFilter = filter.value"
        >
          {{ filter.label }}
        </button>
      </div>

      <div v-if="loading" class="loading">
        <div class="loading-spinner"></div>
        <p>加载中...</p>
      </div>

      <div v-else-if="ordersList.length === 0" class="empty-state">
        <div class="empty-icon">🍔</div>
        <p>暂无外卖订单</p>
        <button class="go-shopping-btn" @click="goShopping">去点餐</button>
      </div>

      <div v-else class="orders-list">
        <div v-for="order in filteredOrders" :key="order.id" class="order-card">
          <div class="order-header">
            <span class="order-no">订单号：{{ order.orderNo }}</span>
            <span :class="'status-' + order.status">{{ getOrderStatus(order.status) }}</span>
          </div>
          
          <div class="order-body">
            <div class="restaurant-info">
              <span class="restaurant-icon">🏪</span>
              <span class="restaurant-name">{{ order.restaurantName }}</span>
            </div>
            <div class="order-products">
              <span class="products-label">📦 订单商品：</span>
              <span class="products-list">{{ order.productNames }}</span>
            </div>
            <div class="order-price">
              <span class="price-label">💰 订单金额：</span>
              <span class="price-value">¥ {{ order.totalPrice }}</span>
            </div>
            <div class="order-address">
              <span class="address-label">📍 配送地址：</span>
              <span class="address-value">{{ order.address }}</span>
            </div>
            <div class="order-phone">
              <span class="phone-label">📞 联系电话：</span>
              <span class="phone-value">{{ order.phone }}</span>
            </div>
            <div v-if="order.remark" class="order-remark">
              <span class="remark-label">备注：</span>
              <span class="remark-value">{{ order.remark }}</span>
            </div>
            <div v-if="order.adminRemark" class="order-admin-remark">
              <span class="admin-remark-label">商家备注：</span>
              <span class="admin-remark-value">{{ order.adminRemark }}</span>
            </div>
            <div class="order-time">
              <span class="time-label">下单时间：</span>
              <span class="time-value">{{ formatTime(order.createTime) }}</span>
            </div>
          </div>

          <div class="order-timeline">
            <h4>订单进度</h4>
            <div class="timeline-items">
              <div 
                v-for="(step, index) in orderSteps" 
                :key="index"
                :class="['timeline-item', { active: order.status >= index, completed: order.status > index }]"
              >
                <div class="timeline-dot">
                  <span v-if="order.status > index">✓</span>
                  <span v-else>{{ index + 1 }}</span>
                </div>
                <div class="timeline-content">
                  <span class="timeline-title">{{ step.title }}</span>
                  <span v-if="order.status > index" class="timeline-time">{{ getStepTime(index, order) }}</span>
                </div>
              </div>
            </div>
          </div>

          <div class="order-actions">
            <button 
              v-if="order.status === 3" 
              class="action-btn confirm-btn"
              @click="confirmReceipt(order)"
            >
              ✅ 确认收货
            </button>
            <button 
              v-if="order.status === 0" 
              class="action-btn cancel-btn"
              @click="cancelOrder(order)"
            >
              ✗ 取消订单
            </button>
          </div>
        </div>
      </div>
    </div>

    <FootBar />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import NavBar from '../../components/NavBar.vue'
import FootBar from '../../components/FootBar.vue'
import api from '@/api'

const router = useRouter()
const loading = ref(false)
const ordersList = ref([])
const currentFilter = ref(null)

const filters = [
  { label: '全部', value: null },
  { label: '待接单', value: 0 },
  { label: '已接单', value: 1 },
  { label: '配送中', value: 2 },
  { label: '已送达', value: 3 },
  { label: '已取消', value: 4 }
]

const orderSteps = [
  { title: '下单成功', key: 'create' },
  { title: '商家接单', key: 'accept' },
  { title: '配送中', key: 'delivery' },
  { title: '已送达', key: 'delivered' }
]

onMounted(() => {
  loadOrders()
})

const loadOrders = async () => {
  loading.value = true
  const token = localStorage.getItem('token')
  if (!token) {
    alert('请先登录')
    router.push('/login')
    loading.value = false
    return
  }
  try {
    const res = await api.get('/takeaway/order/my', {
      headers: { Authorization: 'Bearer ' + token }
    })
    if (res.data.code === 200) {
      ordersList.value = res.data.data
    }
  } catch (e) {
    console.error('获取订单失败', e)
  } finally {
    loading.value = false
  }
}

const filteredOrders = computed(() => {
  if (currentFilter.value === null) {
    return ordersList.value
  }
  return ordersList.value.filter(order => order.status === currentFilter.value)
})

const getOrderStatus = (status) => {
  const map = {
    0: '待接单',
    1: '已接单',
    2: '配送中',
    3: '已送达',
    4: '已取消'
  }
  return map[status] || '未知'
}

const formatTime = (time) => {
  if (!time) return ''
  const d = new Date(time)
  return d.toLocaleString('zh-CN')
}

const getStepTime = (index, order) => {
  if (index === 0) return formatTime(order.createTime)
  if (index === 3 && order.status >= 3) return formatTime(order.updateTime)
  return ''
}

const confirmReceipt = (order) => {
  if (!confirm(`确定已收到订单「${order.orderNo}」的商品吗？`)) return
  alert('已确认收货，订单完成！')
  loadOrders()
}

const cancelOrder = (order) => {
  if (!confirm(`确定要取消订单「${order.orderNo}」吗？`)) return
  alert('订单已取消')
  loadOrders()
}

const goShopping = () => {
  router.push('/campus-takeaway')
}
</script>

<style scoped>
.orders-page {
  min-height: 100vh;
  background: var(--bg-page);
  padding-bottom: 80px;
}

.container {
  max-width: 900px;
  margin: 0 auto;
  padding: 0 var(--space-lg);
}

.page-header {
  background: linear-gradient(135deg, var(--text-primary) 0%, #4A3728 50%, var(--color-primary-dark) 100%);
  color: var(--text-white);
  padding: var(--space-2xl) 0 var(--space-xl);
  margin-bottom: var(--space-lg);
  position: relative;
  overflow: hidden;
  border-radius: 0 0 var(--radius-xl) var(--radius-xl);
}

.page-header::before {
  content: '';
  position: absolute;
  top: -60px;
  right: -60px;
  width: 240px;
  height: 240px;
  border-radius: 50%;
  background: rgba(255,255,255,0.05);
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
  padding: 9px 18px;
  background: rgba(255,255,255,0.15);
  border: 1px solid rgba(255,255,255,0.25);
  border-radius: var(--radius-full);
  color: var(--text-white);
  cursor: pointer;
  transition: all var(--transition-smooth);
  font-size: 0.875rem;
  backdrop-filter: blur(10px);
}

.back-btn:hover {
  background: rgba(255,255,255,0.25);
  transform: translateY(-50%) translateX(-4px);
}

.back-icon { font-size: 0.9375rem; }

.page-title {
  font-family: var(--font-display);
  font-size: 2rem;
  font-weight: 500;
  margin-bottom: var(--space-sm);
  letter-spacing: 0.04em;
}

.filter-bar {
  display: flex;
  gap: var(--space-sm);
  margin-bottom: var(--space-lg);
  overflow-x: auto;
  padding-bottom: var(--space-sm);
}

.filter-btn {
  padding: 9px 20px;
  background: var(--bg-card);
  border: 1px solid var(--border-card);
  border-radius: var(--radius-full);
  font-size: 0.875rem;
  cursor: pointer;
  transition: all var(--transition-smooth);
  white-space: nowrap;
}

.filter-btn:hover {
  border-color: var(--color-primary);
  color: var(--color-primary);
}

.filter-btn.active {
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-dark) 100%);
  color: var(--text-white);
  border-color: var(--color-primary);
  box-shadow: var(--shadow-primary);
}

.loading {
  text-align: center;
  padding: 80px 0;
  color: var(--text-tertiary);
}

.loading-spinner {
  width: 48px;
  height: 48px;
  border: 4px solid var(--border-card);
  border-top-color: var(--color-primary);
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto var(--space-md);
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.empty-state {
  text-align: center;
  padding: 80px 0;
}

.empty-icon {
  font-size: 5rem;
  margin-bottom: var(--space-md);
}

.empty-state p {
  color: var(--text-tertiary);
  margin-bottom: var(--space-lg);
}

.go-shopping-btn {
  padding: 14px 36px;
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-dark) 100%);
  color: var(--text-white);
  border: none;
  border-radius: var(--radius-full);
  font-size: 0.9375rem;
  font-weight: 600;
  cursor: pointer;
  transition: all var(--transition-smooth);
  box-shadow: var(--shadow-primary);
}

.go-shopping-btn:hover {
  box-shadow: var(--shadow-hover);
  transform: translateY(-2px);
}

.orders-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-lg);
}

.order-card {
  background: var(--bg-card);
  backdrop-filter: blur(var(--glass-blur));
  border-radius: var(--radius-lg);
  padding: var(--space-lg);
  box-shadow: var(--shadow-card);
  border: 1px solid var(--border-card);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-md);
  padding-bottom: var(--space-md);
  border-bottom: 1px solid var(--border-card);
}

.order-no {
  font-size: 0.875rem;
  color: var(--text-tertiary);
}

.status-0 { color: var(--accent-orange); font-weight: 600; }
.status-1 { color: var(--accent-blue); font-weight: 600; }
.status-2 { color: var(--accent-gold); font-weight: 600; }
.status-3 { color: var(--secondary); font-weight: 600; }
.status-4 { color: var(--text-tertiary); }

.order-body {
  margin-bottom: var(--space-md);
}

.restaurant-info {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  margin-bottom: var(--space-sm);
}

.restaurant-icon {
  font-size: 1.375rem;
}

.restaurant-name {
  font-family: var(--font-display);
  font-size: 1.125rem;
  font-weight: 600;
  color: var(--text-primary);
}

.order-products,
.order-price,
.order-address,
.order-phone,
.order-remark,
.order-admin-remark,
.order-time {
  font-size: 0.875rem;
  margin-bottom: var(--space-xs);
  line-height: 1.6;
}

.products-label,
.price-label,
.address-label,
.phone-label,
.remark-label,
.admin-remark-label,
.time-label {
  color: var(--text-tertiary);
}

.products-list,
.price-value,
.address-value,
.phone-value,
.remark-value,
.admin-remark-value,
.time-value {
  color: var(--text-secondary);
}

.price-value {
  font-family: var(--font-display);
  font-size: 1.125rem;
  font-weight: 600;
  color: var(--color-primary);
}

.order-timeline {
  background: var(--bg-muted);
  border-radius: var(--radius-lg);
  padding: var(--space-lg);
  margin-bottom: var(--space-md);
}

.order-timeline h4 {
  font-size: 0.9375rem;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: var(--space-md);
}

.timeline-items {
  display: flex;
  justify-content: space-between;
}

.timeline-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex: 1;
  position: relative;
}

.timeline-item:not(:last-child)::after {
  content: '';
  position: absolute;
  top: 18px;
  left: 50%;
  width: calc(100% - 18px);
  height: 3px;
  background: var(--border-card);
  z-index: 0;
}

.timeline-item.active:not(:last-child)::after {
  background: linear-gradient(90deg, var(--color-primary), var(--accent-gold));
}

.timeline-dot {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: var(--bg-white);
  border: 2px solid var(--border-card);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.75rem;
  font-weight: 600;
  color: var(--text-tertiary);
  z-index: 1;
  transition: all var(--transition-smooth);
}

.timeline-item.active .timeline-dot {
  border-color: var(--color-primary);
  color: var(--color-primary);
  transform: scale(1.1);
}

.timeline-item.completed .timeline-dot {
  background: linear-gradient(135deg, var(--color-primary), var(--accent-gold));
  color: var(--text-white);
  border-color: var(--color-primary);
}

.timeline-content {
  margin-top: var(--space-sm);
  text-align: center;
}

.timeline-title {
  display: block;
  font-size: 0.75rem;
  color: var(--text-secondary);
  margin-bottom: 4px;
}

.timeline-time {
  display: block;
  font-size: 0.6875rem;
  color: var(--text-tertiary);
}

.order-actions {
  display: flex;
  gap: var(--space-md);
}

.action-btn {
  flex: 1;
  padding: 14px;
  border-radius: var(--radius-full);
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  border: none;
  transition: all var(--transition-fast);
}

.confirm-btn {
  background: linear-gradient(135deg, var(--secondary) 0%, #388e3c 100%);
  color: var(--text-white);
  box-shadow: 0 2px 8px rgba(76, 175, 80, 0.25);
}

.confirm-btn:hover {
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.35);
  transform: translateY(-2px);
}

.cancel-btn {
  background: rgba(231, 76, 60, 0.08);
  color: var(--accent-rose);
  border: 1px solid rgba(231, 76, 60, 0.2);
}

.cancel-btn:hover {
  background: var(--accent-rose);
  color: var(--text-white);
  border-color: var(--accent-rose);
}

@media (max-width: 768px) {
  .timeline-items {
    flex-direction: column;
    gap: 16px;
  }
  
  .timeline-item:not(:last-child)::after {
    display: none;
  }
  
  .timeline-item {
    flex-direction: row;
    gap: 12px;
    align-items: center;
  }
  
  .timeline-content {
    margin-top: 0;
    text-align: left;
  }
  
  .page-title {
    font-size: 1.75rem;
  }
  
  .back-btn {
    left: var(--space-md);
  }
}
</style>