<template>
  <AdminLayout>
    <div class="points-container">
      <div class="tabs">
        <div
          class="tab-item"
          :class="{ active: activeTab === 'goods' }"
          @click="activeTab = 'goods'"
        >
          商品管理
        </div>
        <div
          class="tab-item"
          :class="{ active: activeTab === 'orders' }"
          @click="activeTab = 'orders'"
        >
          兑换订单
        </div>
      </div>

      <div v-if="activeTab === 'goods'" class="goods-section">
        <div class="section-header">
          <h3>积分商品管理</h3>
          <button class="add-btn" @click="showAddModal = true">
            <span>+</span> 添加商品
          </button>
        </div>

        <div v-if="loading" class="loading">
          <div class="loading-spinner"></div>
          <p>加载中...</p>
        </div>

        <div v-else-if="goodsList.length === 0" class="empty-state">
          <div class="empty-icon">🎁</div>
          <h3>暂无积分商品</h3>
          <p>点击上方按钮添加商品</p>
        </div>

        <div v-else class="goods-grid">
          <div class="goods-card" v-for="goods in goodsList" :key="goods.id">
            <div class="goods-icon">{{ goods.icon || '🎁' }}</div>
            <div class="goods-info">
              <h4>{{ goods.name }}</h4>
              <p class="goods-desc">{{ goods.description || '暂无描述' }}</p>
              <div class="goods-meta">
                <span class="price">💰 {{ goods.price }} 积分</span>
                <span class="stock">库存: {{ goods.stock === -1 ? '不限' : goods.stock }}</span>
              </div>
              <div class="goods-status">
                <span :class="goods.status === 1 ? 'status-on' : 'status-off'">
                  {{ goods.status === 1 ? '已上架' : '已下架' }}
                </span>
              </div>
            </div>
            <div class="goods-actions">
              <button class="edit-btn" @click="editGoods(goods)">编辑</button>
              <button
                class="status-btn"
                :class="goods.status === 1 ? 'off' : 'on'"
                @click="toggleStatus(goods)"
              >
                {{ goods.status === 1 ? '下架' : '上架' }}
              </button>
              <button class="delete-btn" @click="deleteGoods(goods)">删除</button>
            </div>
          </div>
        </div>
      </div>

      <div v-if="activeTab === 'orders'" class="orders-section">
        <div class="section-header">
          <h3>兑换订单管理</h3>
          <div class="filter-bar">
            <select v-model="orderStatus" @change="loadOrders">
              <option :value="null">全部订单</option>
              <option :value="0">待领取</option>
              <option :value="1">已完成</option>
              <option :value="2">已取消</option>
            </select>
          </div>
        </div>

        <div v-if="loadingOrders" class="loading">
          <div class="loading-spinner"></div>
          <p>加载中...</p>
        </div>

        <div v-else-if="ordersList.length === 0" class="empty-state">
          <div class="empty-icon">📋</div>
          <h3>暂无订单</h3>
        </div>

        <div v-else class="orders-list">
          <div class="order-card" v-for="order in ordersList" :key="order.id">
            <div class="order-header">
              <span class="order-no">{{ order.orderNo }}</span>
              <span :class="'status-' + order.status">
                {{ getOrderStatus(order.status) }}
              </span>
            </div>
            <div class="order-body">
              <div class="order-goods">
                <span class="goods-name">🎁 {{ order.goodsName }}</span>
                <span class="goods-cost">-{{ order.scoreCost }} 积分</span>
              </div>
              <div class="order-user">
                <span>用户: {{ order.userName || order.userId }}</span>
              </div>
              <div class="order-time">
                <span>兑换时间: {{ formatTime(order.createTime) }}</span>
              </div>
              <div v-if="order.adminRemark" class="order-remark">
                <span>备注: {{ order.adminRemark }}</span>
              </div>
            </div>
            <div v-if="order.status === 0" class="order-actions">
              <button class="finish-btn" @click="finishOrder(order)">
                <span>✓</span> 完成兑换
              </button>
              <button class="reject-btn" @click="rejectOrder(order)">
                <span>✗</span> 拒绝
              </button>
            </div>
          </div>
        </div>
      </div>

      <div class="modal-mask" v-if="showAddModal || showEditModal" @click="closeModal">
        <div class="modal-content" @click.stop>
          <div class="modal-header">
            <h3>{{ showEditModal ? '编辑商品' : '添加商品' }}</h3>
            <button class="close-btn" @click="closeModal">×</button>
          </div>
          <div class="modal-body">
            <div class="form-item">
              <label>商品名称 *</label>
              <input type="text" v-model="goodsForm.name" placeholder="请输入商品名称" />
            </div>
            <div class="form-item">
              <label>商品描述</label>
              <textarea v-model="goodsForm.description" placeholder="请输入商品描述"></textarea>
            </div>
            <div class="form-item">
              <label>所需积分 *</label>
              <input type="number" v-model="goodsForm.price" placeholder="请输入积分" min="1" />
            </div>
            <div class="form-item">
              <label>商品图标</label>
              <input type="text" v-model="goodsForm.icon" placeholder="如：🎁、🧋、☕" />
            </div>
            <div class="form-item">
              <label>库存</label>
              <input type="number" v-model="goodsForm.stock" placeholder="-1表示不限" />
              <span class="form-tip">-1 表示不限库存</span>
            </div>
            <div class="form-item">
              <label>状态</label>
              <select v-model="goodsForm.status">
                <option :value="1">上架</option>
                <option :value="0">下架</option>
              </select>
            </div>
          </div>
          <div class="modal-footer">
            <button class="cancel-btn" @click="closeModal">取消</button>
            <button class="submit-btn" @click="submitGoods">
              {{ showEditModal ? '保存' : '添加' }}
            </button>
          </div>
        </div>
      </div>

      <!-- 订单操作模态框 -->
      <div class="modal-mask" v-if="showOrderModal" @click="closeOrderModal">
        <div class="modal-content order-modal" @click.stop>
          <div class="modal-header">
            <h3>{{ actionType === 'finish' ? '完成兑换' : '拒绝订单' }}</h3>
            <button class="close-btn" @click="closeOrderModal">×</button>
          </div>
          <div v-if="selectedOrder" class="modal-body">
            <div class="order-summary">
              <div class="summary-row">
                <span class="summary-label">订单号</span>
                <span class="summary-value">{{ selectedOrder.orderNo }}</span>
              </div>
              <div class="summary-row">
                <span class="summary-label">兑换商品</span>
                <span class="summary-value">{{ selectedOrder.goodsName }}</span>
              </div>
              <div class="summary-row">
                <span class="summary-label">消耗积分</span>
                <span class="summary-value">-{{ selectedOrder.scoreCost }} 积分</span>
              </div>
              <div class="summary-row">
                <span class="summary-label">用户信息</span>
                <span class="summary-value">{{ selectedOrder.userName || selectedOrder.userId }}</span>
              </div>
              <div class="summary-row">
                <span class="summary-label">兑换时间</span>
                <span class="summary-value">{{ formatTime(selectedOrder.createTime) }}</span>
              </div>
            </div>
            <div class="form-item">
              <label>{{ actionType === 'finish' ? '处理备注（可选）' : '拒绝原因（必填）' }}</label>
              <textarea v-model="orderRemark" placeholder="{{ actionType === 'finish' ? '请输入处理备注' : '请输入拒绝原因' }}"></textarea>
            </div>
          </div>
          <div class="modal-footer">
            <button class="cancel-btn" @click="closeOrderModal">取消</button>
            <button class="submit-btn" @click="submitOrderAction">
              {{ actionType === 'finish' ? '确认完成' : '确认拒绝' }}
            </button>
          </div>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import AdminLayout from '../../components/AdminLayout.vue'
import api from '@/api'

const activeTab = ref('goods')
const loading = ref(false)
const loadingOrders = ref(false)
const goodsList = ref([])
const ordersList = ref([])
const orderStatus = ref(null)
const showAddModal = ref(false)
const showEditModal = ref(false)
const showOrderModal = ref(false)
const selectedOrder = ref(null)
const actionType = ref('') // 'finish' or 'reject'
const orderRemark = ref('')

const goodsForm = ref({
  id: null,
  name: '',
  description: '',
  price: 10,
  icon: '🎁',
  stock: -1,
  status: 1
})

const token = localStorage.getItem('token')

onMounted(() => {
  loadGoods()
  loadOrders()
})

const loadGoods = async () => {
  loading.value = true
  try {
    const res = await api.get('/score/admin/goods/list', {
      headers: { Authorization: 'Bearer ' + token }
    })
    if (res.data.code === 200) {
      goodsList.value = res.data.data || []
    }
  } catch (e) {
    console.error('获取商品失败', e)
    alert('获取商品失败')
  } finally {
    loading.value = false
  }
}

const loadOrders = async () => {
  loadingOrders.value = true
  try {
    let url = '/score/admin/orders'
    if (orderStatus.value !== null) {
      url += `?status=${orderStatus.value}`
    }
    const res = await api.get(url, {
      headers: { Authorization: 'Bearer ' + token }
    })
    if (res.data.code === 200) {
      ordersList.value = res.data.data || []
    }
  } catch (e) {
    console.error('获取订单失败', e)
    alert('获取订单失败')
  } finally {
    loadingOrders.value = false
  }
}

const editGoods = (goods) => {
  goodsForm.value = { ...goods }
  showEditModal.value = true
}

const closeModal = () => {
  showAddModal.value = false
  showEditModal.value = false
  goodsForm.value = {
    id: null,
    name: '',
    description: '',
    price: 10,
    icon: '🎁',
    stock: -1,
    status: 1
  }
}

const submitGoods = async () => {
  if (!goodsForm.value.name || !goodsForm.value.price) {
    alert('请填写商品名称和积分')
    return
  }

  try {
    const url = showEditModal.value
      ? '/score/admin/goods/update'
      : '/score/admin/goods/add'

    const res = await api.post(url, goodsForm.value, {
      headers: { Authorization: 'Bearer ' + token }
    })

    if (res.data.code === 200) {
      alert(showEditModal.value ? '更新成功' : '添加成功')
      closeModal()
      loadGoods()
    } else {
      alert('操作失败：' + res.data.msg)
    }
  } catch (e) {
    console.error('操作失败', e)
    alert('操作失败')
  }
}

const toggleStatus = async (goods) => {
  const newStatus = goods.status === 1 ? 0 : 1
  const action = newStatus === 1 ? '上架' : '下架'

  if (!confirm(`确认${action}商品「${goods.name}」吗？`)) return

  try {
    const res = await api.post(
      `/score/admin/goods/${goods.id}/status`,
      { status: newStatus },
      { headers: { Authorization: 'Bearer ' + token } }
    )

    if (res.data.code === 200) {
      alert(`${action}成功`)
      loadGoods()
    } else {
      alert('操作失败：' + res.data.msg)
    }
  } catch (e) {
    console.error('操作失败', e)
    alert('操作失败')
  }
}

const deleteGoods = async (goods) => {
  if (!confirm(`确认删除商品「${goods.name}」吗？此操作不可恢复！`)) return

  try {
    const res = await api.delete(
      `/score/admin/goods/${goods.id}`,
      { headers: { Authorization: 'Bearer ' + token } }
    )

    if (res.data.code === 200) {
      alert('删除成功')
      loadGoods()
    } else {
      alert('删除失败：' + res.data.msg)
    }
  } catch (e) {
    console.error('删除失败', e)
    alert('删除失败')
  }
}

const finishOrder = (order) => {
  selectedOrder.value = order
  actionType.value = 'finish'
  orderRemark.value = ''
  showOrderModal.value = true
}

const rejectOrder = (order) => {
  selectedOrder.value = order
  actionType.value = 'reject'
  orderRemark.value = ''
  showOrderModal.value = true
}

const closeOrderModal = () => {
  showOrderModal.value = false
  selectedOrder.value = null
  actionType.value = ''
  orderRemark.value = ''
}

const submitOrderAction = async () => {
  if (!selectedOrder.value) return
  
  if (actionType.value === 'reject' && !orderRemark.value.trim()) {
    alert('请输入拒绝原因')
    return
  }

  try {
    const url = actionType.value === 'finish'
      ? `/score/admin/order/${selectedOrder.value.id}/finish`
      : `/score/admin/order/${selectedOrder.value.id}/reject`

    const res = await api.post(
      url,
      { adminRemark: orderRemark.value || null },
      { headers: { Authorization: 'Bearer ' + token } }
    )

    if (res.data.code === 200) {
      alert(actionType.value === 'finish' ? '订单已完成' : '订单已拒绝，积分已退还')
      closeOrderModal()
      loadOrders()
    } else {
      alert('操作失败：' + res.data.msg)
    }
  } catch (e) {
    console.error('操作失败', e)
    alert('操作失败')
  }
}



const getOrderStatus = (status) => {
  const map = { 0: '待领取', 1: '已完成', 2: '已取消' }
  return map[status] || '未知'
}

const formatTime = (time) => {
  if (!time) return ''
  const d = new Date(time)
  return d.toLocaleString('zh-CN')
}
</script>

<style scoped>
.points-container {
  padding: 24px;
  background: #f7f6f3;
  min-height: calc(100vh - 60px);
}

.tabs {
  display: flex;
  gap: 0;
  margin-bottom: 24px;
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.tab-item {
  flex: 1;
  padding: 16px;
  text-align: center;
  cursor: pointer;
  font-weight: 500;
  color: #6d5d4b;
  border-bottom: 3px solid transparent;
  transition: all 0.3s;
}

.tab-item:hover {
  background: #f9f7f4;
}

.tab-item.active {
  color: #c98b5c;
  border-bottom-color: #c98b5c;
  background: #fff;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-header h3 {
  font-size: 1.25rem;
  color: #2c2416;
  font-weight: 500;
}

.add-btn {
  padding: 10px 20px;
  background: linear-gradient(135deg, #c98b5c 0%, #b87646 100%);
  color: #fff;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 6px;
}

.add-btn:hover {
  box-shadow: 0 4px 12px rgba(201, 139, 92, 0.3);
}

.loading {
  text-align: center;
  padding: 60px 0;
  color: #9c8c7a;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 3px solid #e8e2d9;
  border-top-color: #c98b5c;
  border-radius: 50%;
  margin: 0 auto 16px;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.empty-state {
  text-align: center;
  padding: 60px 0;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.empty-state h3 {
  font-size: 1.25rem;
  color: #2c2416;
  margin-bottom: 8px;
}

.empty-state p {
  color: #9c8c7a;
}

.goods-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
}

.goods-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  border: 1px solid #e8e2d9;
}

.goods-icon {
  font-size: 48px;
  text-align: center;
  margin-bottom: 12px;
}

.goods-info h4 {
  font-size: 1rem;
  color: #2c2416;
  margin-bottom: 8px;
}

.goods-desc {
  font-size: 0.875rem;
  color: #9c8c7a;
  margin-bottom: 12px;
  line-height: 1.6;
}

.goods-meta {
  display: flex;
  gap: 16px;
  margin-bottom: 8px;
  font-size: 0.875rem;
}

.price {
  color: #c98b5c;
  font-weight: 600;
}

.stock {
  color: #6d5d4b;
}

.goods-status {
  margin-bottom: 12px;
}

.status-on {
  color: #4caf50;
  font-weight: 500;
}

.status-off {
  color: #9e9e9e;
}

.goods-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.edit-btn,
.status-btn,
.delete-btn {
  flex: 1;
  min-width: 60px;
  padding: 8px;
  border-radius: 6px;
  font-size: 0.8125rem;
  cursor: pointer;
  border: 1px solid #e8e2d9;
  background: #fff;
  color: #6d5d4b;
}

.edit-btn:hover {
  background: #f9f7f4;
  border-color: #c98b5c;
  color: #c98b5c;
}

.status-btn.on {
  border-color: #4caf50;
  color: #4caf50;
}

.status-btn.on:hover {
  background: #4caf50;
  color: #fff;
}

.status-btn.off {
  border-color: #ff9800;
  color: #ff9800;
}

.status-btn.off:hover {
  background: #ff9800;
  color: #fff;
}

.delete-btn {
  border-color: #e74c3c;
  color: #e74c3c;
}

.delete-btn:hover {
  background: #e74c3c;
  color: #fff;
}

.filter-bar select {
  padding: 8px 16px;
  border: 1px solid #e8e2d9;
  border-radius: 8px;
  background: #fff;
  color: #2c2416;
  cursor: pointer;
}

.orders-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.order-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  border: 1px solid #e8e2d9;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0e9e0;
}

.order-no {
  font-size: 0.875rem;
  color: #9c8c7a;
}

.status-0 { color: #ff9800; font-weight: 500; }
.status-1 { color: #4caf50; font-weight: 500; }
.status-2 { color: #9e9e9e; }

.order-body {
  margin-bottom: 12px;
}

.order-goods {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.goods-name {
  font-size: 1rem;
  color: #2c2416;
  font-weight: 500;
}

.goods-cost {
  color: #e74c3c;
  font-weight: 600;
}

.order-user,
.order-time,
.order-remark {
  font-size: 0.875rem;
  color: #9c8c7a;
  margin-bottom: 4px;
}

.order-actions {
  display: flex;
  gap: 12px;
  padding-top: 12px;
  border-top: 1px solid #f0e9e0;
}

.finish-btn,
.reject-btn {
  flex: 1;
  padding: 10px;
  border-radius: 8px;
  font-size: 0.875rem;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
}

.finish-btn {
  background: #4caf50;
  color: #fff;
  border: none;
}

.finish-btn:hover {
  background: #45a049;
}

.reject-btn {
  background: #fff;
  color: #e74c3c;
  border: 1px solid #e74c3c;
}

.reject-btn:hover {
  background: #e74c3c;
  color: #fff;
}

.modal-mask {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background: rgba(44, 36, 22, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
}

.modal-content {
  width: 90%;
  max-width: 500px;
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 10px 30px rgba(0,0,0,0.2);
}

.modal-header {
  padding: 20px 24px;
  border-bottom: 1px solid #e8e2d9;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-header h3 {
  font-size: 1.125rem;
  color: #2c2416;
  font-weight: 500;
}

.close-btn {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: #9c8c7a;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
}

.close-btn:hover {
  background: #f9f7f4;
  color: #2c2416;
}

.modal-body {
  padding: 24px;
  max-height: 60vh;
  overflow-y: auto;
}

.form-item {
  margin-bottom: 16px;
}

.form-item label {
  display: block;
  margin-bottom: 6px;
  font-size: 0.875rem;
  color: #2c2416;
  font-weight: 500;
}

.form-item input,
.form-item textarea,
.form-item select {
  width: 100%;
  padding: 10px 14px;
  border: 1px solid #e8e2d9;
  border-radius: 8px;
  font-size: 0.875rem;
  background: #fff;
}

.form-item textarea {
  min-height: 80px;
  resize: vertical;
}

.order-modal {
  max-width: 550px;
}

.order-summary {
  background: #f9f7f4;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 20px;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px solid #e8e2d9;
}

.summary-row:last-child {
  border-bottom: none;
}

.summary-label {
  font-size: 0.875rem;
  color: #9c8c7a;
}

.summary-value {
  font-size: 0.875rem;
  color: #2c2416;
  font-weight: 500;
}

.form-tip {
  display: block;
  font-size: 0.75rem;
  color: #9c8c7a;
  margin-top: 4px;
}

.modal-footer {
  padding: 16px 24px;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  border-top: 1px solid #e8e2d9;
  background: #f9f7f4;
}

.cancel-btn,
.submit-btn {
  padding: 10px 24px;
  border-radius: 8px;
  font-size: 0.875rem;
  cursor: pointer;
  font-weight: 500;
}

.cancel-btn {
  background: #fff;
  border: 1px solid #e8e2d9;
  color: #6d5d4b;
}

.cancel-btn:hover {
  background: #f9f7f4;
}

.submit-btn {
  background: linear-gradient(135deg, #c98b5c 0%, #b87646 100%);
  color: #fff;
  border: none;
}

.submit-btn:hover {
  box-shadow: 0 4px 12px rgba(201, 139, 92, 0.3);
}
</style>
