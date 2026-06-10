7<template>
  <AdminLayout>
    <div class="takeaway-container">
      <div class="tabs">
        <button 
          :class="['tab-btn', { active: activeTab === 'products' }]"
          @click="activeTab = 'products'"
        >
          商品管理
        </button>
        <button 
          :class="['tab-btn', { active: activeTab === 'orders' }]"
          @click="activeTab = 'orders'"
        >
          订单管理
        </button>
      </div>

      <!-- 商品管理 -->
      <div v-if="activeTab === 'products'" class="products-section">
        <div class="section-header">
          <h3>🍔 商品管理</h3>
          <button class="add-btn" @click="showAddProductModal">+ 添加商品</button>
        </div>

        <div class="filter-bar">
          <select v-model="productRestaurantFilter">
            <option :value="null">全部商家</option>
            <option v-for="r in restaurants" :key="r.id" :value="r.id">{{ r.name }}</option>
          </select>
        </div>

        <div v-if="loadingProducts" class="loading">
          <div class="loading-spinner"></div>
          <p>加载中...</p>
        </div>

        <div v-else-if="filteredProducts.length === 0" class="empty-state">
          <p>暂无商品</p>
        </div>

        <div v-else class="products-grid">
          <div v-for="product in filteredProducts" :key="product.id" class="product-card">
            <div class="product-icon">{{ product.icon }}</div>
            <div class="product-info">
              <h4 class="product-name">{{ product.name }}</h4>
              <p class="product-desc">{{ product.desc }}</p>
              <div class="product-price">¥ {{ product.price }}</div>
              <div class="product-restaurant">{{ getRestaurantName(product.restaurantId) }}</div>
            </div>
            <div class="product-status">
              <span :class="['status-badge', product.status === 1 ? 'active' : 'inactive']">
                {{ product.status === 1 ? '上架中' : '已下架' }}
              </span>
            </div>
            <div class="product-actions">
              <button class="edit-btn" @click="editProduct(product)">编辑</button>
              <button 
                :class="['toggle-btn', product.status === 1 ? 'down' : 'up']"
                @click="toggleProductStatus(product)"
              >
                {{ product.status === 1 ? '下架' : '上架' }}
              </button>
              <button class="delete-btn" @click="deleteProduct(product)">删除</button>
            </div>
          </div>
        </div>
      </div>

      <!-- 订单管理 -->
      <div v-if="activeTab === 'orders'" class="orders-section">
        <div class="section-header">
          <h3>📋 订单管理</h3>
        </div>

        <div class="filter-bar">
          <select v-model="orderStatus">
            <option :value="null">全部订单</option>
            <option :value="0">待接单</option>
            <option :value="1">已接单</option>
            <option :value="2">配送中</option>
            <option :value="3">已送达</option>
            <option :value="4">已取消</option>
          </select>
        </div>

        <div v-if="loadingOrders" class="loading">
          <div class="loading-spinner"></div>
          <p>加载中...</p>
        </div>

        <div v-else-if="ordersList.length === 0" class="empty-state">
          <p>暂无订单</p>
        </div>

        <div v-else class="orders-list">
          <div v-for="order in filteredOrders" :key="order.id" class="order-card">
            <div class="order-header">
              <span class="order-no">订单号：{{ order.orderNo }}</span>
              <span :class="'status-' + order.status">{{ getOrderStatus(order.status) }}</span>
            </div>
            <div class="order-body">
              <div class="order-info">
                <span class="restaurant-name">🏪 {{ order.restaurantName }}</span>
              </div>
              <div class="order-products">
                <span>📦 {{ order.productNames }}</span>
              </div>
              <div class="order-price">
                <span>💰 订单金额：{{ order.totalPrice }}</span>
              </div>
              <div class="order-user">
                <span>👤 用户：{{ order.userName }}</span>
              </div>
              <div class="order-address">
                <span>📍 配送地址：{{ order.address }}</span>
              </div>
              <div class="order-phone">
                <span>📞 联系电话：{{ order.phone }}</span>
              </div>
              <div v-if="order.remark" class="order-remark">
                <span>备注：{{ order.remark }}</span>
              </div>
              <div v-if="order.adminRemark" class="order-admin-remark">
                <span>处理备注：{{ order.adminRemark }}</span>
              </div>
              <div class="order-time">
                <span>下单时间：{{ formatTime(order.createTime) }}</span>
              </div>
            </div>
            <div class="order-actions">
              <button 
                v-if="order.status === 0" 
                class="action-btn accept-btn" 
                @click="updateStatus(order, 1)"
              >
                ✓ 接单
              </button>
              <button 
                v-if="order.status === 1" 
                class="action-btn delivery-btn" 
                @click="updateStatus(order, 2)"
              >
                🚗 开始配送
              </button>
              <button 
                v-if="order.status === 2" 
                class="action-btn complete-btn" 
                @click="updateStatus(order, 3)"
              >
                ✅ 确认送达
              </button>
              <button 
                v-if="order.status < 3" 
                class="action-btn cancel-btn" 
                @click="showCancelModal(order)"
              >
                ✗ 取消订单
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- 添加/编辑商品弹窗 -->
      <div class="modal-mask" v-if="showProductModal" @click="closeProductModal">
        <div class="modal-content" @click.stop>
          <div class="modal-header">
            <h3>{{ editingProduct ? '编辑商品' : '添加商品' }}</h3>
            <button class="close-btn" @click="closeProductModal">×</button>
          </div>
          <div class="modal-body">
            <div class="form-item">
              <label>商品名称</label>
              <input type="text" v-model="productForm.name" placeholder="请输入商品名称" />
            </div>
            <div class="form-item">
              <label>商品描述</label>
              <textarea v-model="productForm.description" placeholder="请输入商品描述"></textarea>
            </div>
            <div class="form-item">
              <label>价格（元）</label>
              <input type="number" v-model="productForm.price" placeholder="请输入价格" step="0.01" />
            </div>
            <div class="form-item">
              <label>图标</label>
              <input type="text" v-model="productForm.icon" placeholder="请输入emoji图标" />
            </div>
            <div class="form-item">
              <label>所属商家</label>
              <select v-model="productForm.restaurantId">
                <option :value="null">请选择商家</option>
                <option v-for="r in restaurants" :key="r.id" :value="r.id">{{ r.name }}</option>
              </select>
            </div>
          </div>
          <div class="modal-footer">
            <button class="cancel-btn" @click="closeProductModal">取消</button>
            <button class="submit-btn" @click="submitProduct">确认</button>
          </div>
        </div>
      </div>

      <!-- 取消订单弹窗 -->
      <div class="modal-mask" v-if="showModal" @click="closeModal">
        <div class="modal-content" @click.stop>
          <div class="modal-header">
            <h3>取消订单</h3>
            <button class="close-btn" @click="closeModal">×</button>
          </div>
          <div class="modal-body">
            <p>确定要取消订单 <strong>{{ cancelOrder?.orderNo }}</strong> 吗？</p>
            <div class="form-item">
              <label>取消原因（必填）</label>
              <textarea v-model="cancelReason" placeholder="请输入取消原因"></textarea>
            </div>
          </div>
          <div class="modal-footer">
            <button class="cancel-btn" @click="closeModal">取消</button>
            <button class="submit-btn" @click="confirmCancel">确认取消</button>
          </div>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import AdminLayout from '../../components/AdminLayout.vue'
import api from '@/api'

const activeTab = ref('products')
const token = localStorage.getItem('token')

const restaurants = ref([])
const products = ref([])
const ordersList = ref([])
const loadingProducts = ref(false)
const loadingOrders = ref(false)
const productRestaurantFilter = ref(null)
const orderStatus = ref(null)
const showModal = ref(false)
const cancelOrder = ref(null)
const cancelReason = ref('')
const showProductModal = ref(false)
const editingProduct = ref(null)

const productForm = ref({
  name: '',
  description: '',
  price: 0,
  icon: '🍔',
  restaurantId: null
})

onMounted(() => {
  loadRestaurants()
  loadProducts()
  loadOrders()
})

const loadRestaurants = async () => {
  try {
    const res = await api.get('/takeaway/restaurant/list')
    if (res.data.code === 200) {
      restaurants.value = res.data.data
    }
  } catch (e) {
    console.error('获取商家失败', e)
  }
}

const loadProducts = async () => {
  loadingProducts.value = true
  try {
    const res = await api.get('/takeaway/admin/products', {
      headers: { Authorization: 'Bearer ' + token }
    })
    if (res.data.code === 200) {
      products.value = res.data.data
    }
  } catch (e) {
    console.error('获取商品失败', e)
  } finally {
    loadingProducts.value = false
  }
}

const loadOrders = async () => {
  loadingOrders.value = true
  try {
    const res = await api.get('/takeaway/admin/orders', {
      headers: { Authorization: 'Bearer ' + token }
    })
    if (res.data.code === 200) {
      ordersList.value = res.data.data
    }
  } catch (e) {
    console.error('获取订单失败', e)
  } finally {
    loadingOrders.value = false
  }
}

const filteredProducts = computed(() => {
  if (productRestaurantFilter.value === null) {
    return products.value
  }
  return products.value.filter(p => p.restaurantId === productRestaurantFilter.value)
})

const filteredOrders = computed(() => {
  if (orderStatus.value === null) {
    return ordersList.value
  }
  return ordersList.value.filter(order => order.status === orderStatus.value)
})

const getRestaurantName = (restaurantId) => {
  const r = restaurants.value.find(r => r.id === restaurantId)
  return r ? r.name : '未分配商家'
}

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

const showAddProductModal = () => {
  editingProduct.value = null
  productForm.value = {
    name: '',
    description: '',
    price: 0,
    icon: '🍔',
    restaurantId: null
  }
  showProductModal.value = true
}

const editProduct = (product) => {
  editingProduct.value = product
  productForm.value = {
    name: product.name,
    description: product.desc,
    price: product.price,
    icon: product.icon,
    restaurantId: product.restaurantId
  }
  showProductModal.value = true
}

const closeProductModal = () => {
  showProductModal.value = false
  editingProduct.value = null
}

const submitProduct = async () => {
  if (!productForm.value.name.trim()) {
    alert('请输入商品名称')
    return
  }
  if (!productForm.value.price || productForm.value.price <= 0) {
    alert('请输入正确的价格')
    return
  }
  if (!productForm.value.restaurantId) {
    alert('请选择所属商家')
    return
  }

  try {
    const url = editingProduct.value
      ? `/takeaway/admin/product/${editingProduct.value.id}`
      : '/takeaway/admin/product'
    
    const res = await api.post(url, productForm.value, {
      headers: { Authorization: 'Bearer ' + token }
    })

    if (res.data.code === 200) {
      alert(editingProduct.value ? '编辑成功' : '添加成功')
      closeProductModal()
      loadProducts()
    } else {
      alert('操作失败：' + res.data.msg)
    }
  } catch (e) {
    console.error('操作失败', e)
    alert('操作失败')
  }
}

const toggleProductStatus = async (product) => {
  const newStatus = product.status === 1 ? 0 : 1
  const action = newStatus === 1 ? '上架' : '下架'
  
  if (!confirm(`确定要${action}商品「${product.name}」吗？`)) return

  try {
    const res = await api.post(
      `/takeaway/admin/product/${product.id}/status`,
      { status: newStatus },
      { headers: { Authorization: 'Bearer ' + token } }
    )
    if (res.data.code === 200) {
      alert(`${action}成功`)
      loadProducts()
    } else {
      alert('操作失败：' + res.data.msg)
    }
  } catch (e) {
    console.error('操作失败', e)
    alert('操作失败')
  }
}

const deleteProduct = async (product) => {
  if (!confirm(`确定要删除商品「${product.name}」吗？此操作不可恢复！`)) return

  try {
    const res = await api.delete(
      `/takeaway/admin/product/${product.id}`,
      { headers: { Authorization: 'Bearer ' + token } }
    )
    if (res.data.code === 200) {
      alert('删除成功')
      loadProducts()
    } else {
      alert('删除失败：' + res.data.msg)
    }
  } catch (e) {
    console.error('删除失败', e)
    alert('删除失败')
  }
}

const updateStatus = async (order, newStatus) => {
  try {
    const res = await api.post(
      `/takeaway/admin/order/${order.id}/status`,
      { status: newStatus },
      { headers: { Authorization: 'Bearer ' + token } }
    )
    if (res.data.code === 200) {
      alert('操作成功')
      loadOrders()
    } else {
      alert('操作失败：' + res.data.msg)
    }
  } catch (e) {
    console.error('操作失败', e)
    alert('操作失败')
  }
}

const showCancelModal = (order) => {
  cancelOrder.value = order
  cancelReason.value = ''
  showModal.value = true
}

const closeModal = () => {
  showModal.value = false
  cancelOrder.value = null
  cancelReason.value = ''
}

const confirmCancel = async () => {
  if (!cancelReason.value.trim()) {
    alert('请输入取消原因')
    return
  }
  try {
    const res = await api.post(
      `/takeaway/admin/order/${cancelOrder.value.id}/status`,
      { status: 4, adminRemark: cancelReason.value },
      { headers: { Authorization: 'Bearer ' + token } }
    )
    if (res.data.code === 200) {
      alert('订单已取消')
      closeModal()
      loadOrders()
    } else {
      alert('操作失败：' + res.data.msg)
    }
  } catch (e) {
    console.error('操作失败', e)
    alert('操作失败')
  }
}
</script>

<style scoped>
.takeaway-container {
  padding: var(--space-lg);
  background: var(--bg-page);
  min-height: calc(100vh - 60px);
}

.tabs {
  display: flex;
  gap: var(--space-sm);
  margin-bottom: var(--space-lg);
}

.tab-btn {
  padding: 12px 28px;
  background: var(--bg-card);
  border: 1px solid var(--border-card);
  border-radius: var(--radius-full);
  font-size: 0.9375rem;
  cursor: pointer;
  transition: all var(--transition-smooth);
  color: var(--text-secondary);
}

.tab-btn:hover {
  border-color: var(--color-primary);
  color: var(--color-primary);
}

.tab-btn.active {
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-dark) 100%);
  color: var(--text-white);
  border-color: var(--color-primary);
  box-shadow: var(--shadow-primary);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-md);
}

.section-header h3 {
  font-family: var(--font-display);
  font-size: 1.375rem;
  color: var(--text-primary);
  font-weight: 600;
  margin: 0;
}

.add-btn {
  padding: 12px 24px;
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-dark) 100%);
  color: var(--text-white);
  border: none;
  border-radius: var(--radius-full);
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-smooth);
  box-shadow: var(--shadow-primary);
}

.add-btn:hover {
  box-shadow: var(--shadow-hover);
  transform: translateY(-2px);
}

.filter-bar {
  margin-bottom: var(--space-md);
}

.filter-bar select {
  padding: 10px 20px;
  border: 1px solid var(--border-card);
  border-radius: var(--radius-md);
  background: var(--bg-card);
  color: var(--text-primary);
  cursor: pointer;
  font-size: 0.875rem;
  transition: all var(--transition-smooth);
}
.filter-bar select:focus {
  outline: none;
  border-color: var(--color-primary);
  box-shadow: 0 0 0 3px var(--color-primary-bg);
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
  color: var(--text-tertiary);
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: var(--space-md);
}

.product-card {
  background: var(--bg-card);
  backdrop-filter: blur(var(--glass-blur));
  border-radius: var(--radius-lg);
  padding: var(--space-lg);
  box-shadow: var(--shadow-card);
  border: 1px solid var(--border-card);
  transition: all var(--transition-smooth);
}
.product-card:hover {
  box-shadow: var(--shadow-hover);
}

.product-icon {
  font-size: 3rem;
  text-align: center;
  margin-bottom: var(--space-sm);
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.product-info {
  margin-bottom: var(--space-sm);
}

.product-name {
  font-family: var(--font-display);
  font-size: 1.0625rem;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 6px;
}

.product-desc {
  font-size: 0.8125rem;
  color: var(--text-secondary);
  margin-bottom: var(--space-sm);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.product-price {
  font-family: var(--font-display);
  font-size: 1.375rem;
  font-weight: 600;
  color: var(--color-primary);
  margin-bottom: 4px;
}

.product-restaurant {
  font-size: 0.75rem;
  color: var(--text-tertiary);
}

.product-status {
  margin-bottom: var(--space-sm);
  text-align: center;
}

.status-badge {
  padding: 5px 14px;
  border-radius: var(--radius-full);
  font-size: 0.75rem;
  font-weight: 500;
}

.status-badge.active {
  background: rgba(76, 175, 80, 0.1);
  color: var(--secondary);
}

.status-badge.inactive {
  background: rgba(233, 30, 99, 0.1);
  color: var(--accent-rose);
}

.product-actions {
  display: flex;
  gap: var(--space-sm);
  padding-top: var(--space-md);
  border-top: 1px solid var(--border-card);
}

.product-actions button {
  flex: 1;
  padding: 10px;
  border-radius: var(--radius-md);
  font-size: 0.8125rem;
  font-weight: 500;
  cursor: pointer;
  border: none;
  transition: all var(--transition-smooth);
}

.edit-btn {
  background: rgba(33, 150, 243, 0.08);
  color: var(--accent-blue);
}

.edit-btn:hover {
  background: var(--accent-blue);
  color: var(--text-white);
}

.toggle-btn.up {
  background: rgba(76, 175, 80, 0.08);
  color: var(--secondary);
}

.toggle-btn.up:hover {
  background: var(--secondary);
  color: var(--text-white);
}

.toggle-btn.down {
  background: rgba(233, 30, 99, 0.08);
  color: var(--accent-rose);
}

.toggle-btn.down:hover {
  background: var(--accent-rose);
  color: var(--text-white);
}

.delete-btn {
  background: rgba(231, 76, 60, 0.08);
  color: var(--accent-rose);
}

.delete-btn:hover {
  background: var(--accent-rose);
  color: var(--text-white);
}

.orders-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-md);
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

.order-info,
.order-products,
.order-price,
.order-user,
.order-address,
.order-phone,
.order-remark,
.order-admin-remark,
.order-time {
  font-size: 0.875rem;
  color: var(--text-secondary);
  margin-bottom: var(--space-xs);
  line-height: 1.6;
}

.restaurant-name {
  font-weight: 600;
  color: var(--text-primary);
}

.order-price {
  color: var(--color-primary);
  font-weight: 600;
  font-size: 0.9375rem;
}

.order-actions {
  display: flex;
  gap: var(--space-sm);
  padding-top: var(--space-md);
  border-top: 1px solid var(--border-card);
}

.action-btn {
  flex: 1;
  padding: 12px;
  border-radius: var(--radius-md);
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all var(--transition-smooth);
}

.accept-btn {
  background: linear-gradient(135deg, var(--accent-blue), #1976d2);
  color: var(--text-white);
}

.accept-btn:hover {
  box-shadow: 0 4px 12px rgba(33, 150, 243, 0.3);
  transform: translateY(-2px);
}

.delivery-btn {
  background: linear-gradient(135deg, var(--accent-gold), #ffb300);
  color: var(--text-primary);
}

.delivery-btn:hover {
  box-shadow: 0 4px 12px rgba(255, 193, 7, 0.3);
  transform: translateY(-2px);
}

.complete-btn {
  background: linear-gradient(135deg, var(--secondary), #388e3c);
  color: var(--text-white);
}

.complete-btn:hover {
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.3);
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

.modal-mask {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background: rgba(30, 27, 23, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
  backdrop-filter: blur(8px);
}

.modal-content {
  width: 90%;
  max-width: 520px;
  background: var(--bg-card);
  border-radius: var(--radius-xl);
  overflow: hidden;
  box-shadow: var(--shadow-modal);
  animation: fadeInScale 0.25s ease-out;
}

@keyframes fadeInScale {
  from { opacity: 0; transform: scale(0.9); }
  to { opacity: 1; transform: scale(1); }
}

.modal-header {
  padding: var(--space-lg);
  border-bottom: 1px solid var(--border-card);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-header h3 {
  font-family: var(--font-display);
  font-size: 1.125rem;
  color: var(--text-primary);
  font-weight: 600;
  margin: 0;
}

.close-btn {
  background: none;
  border: none;
  font-size: 1.25rem;
  cursor: pointer;
  color: var(--text-tertiary);
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-full);
  transition: all var(--transition-smooth);
}
.close-btn:hover {
  color: var(--text-primary);
  background: var(--bg-muted);
}

.modal-body {
  padding: var(--space-lg);
}

.modal-body p {
  color: var(--text-secondary);
  margin-bottom: var(--space-md);
}

.form-item {
  margin-bottom: var(--space-md);
}

.form-item label {
  display: block;
  margin-bottom: 6px;
  font-size: 0.875rem;
  color: var(--text-primary);
  font-weight: 500;
}

.form-item input,
.form-item select,
.form-item textarea {
  width: 100%;
  padding: 12px 16px;
  border: 1px solid var(--border-card);
  border-radius: var(--radius-md);
  font-size: 0.9375rem;
  transition: all var(--transition-smooth);
  font-family: inherit;
}
.form-item input:focus,
.form-item select:focus,
.form-item textarea:focus {
  outline: none;
  border-color: var(--color-primary);
  box-shadow: 0 0 0 3px var(--color-primary-bg);
}

.form-item textarea {
  min-height: 100px;
  resize: vertical;
  line-height: 1.6;
}

.modal-footer {
  padding: var(--space-lg);
  border-top: 1px solid var(--border-card);
  display: flex;
  justify-content: flex-end;
  gap: var(--space-md);
  background: var(--bg-muted);
}

.modal-footer .cancel-btn {
  padding: 12px 24px;
  background: var(--bg-card);
  color: var(--text-secondary);
  border: 1px solid var(--border-card);
  border-radius: var(--radius-md);
  cursor: pointer;
  font-size: 0.875rem;
  font-weight: 500;
  transition: all var(--transition-smooth);
}
.modal-footer .cancel-btn:hover {
  background: var(--bg-muted);
  color: var(--text-primary);
}

.modal-footer .submit-btn {
  padding: 12px 28px;
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-dark) 100%);
  color: var(--text-white);
  border: none;
  border-radius: var(--radius-md);
  cursor: pointer;
  font-size: 0.875rem;
  font-weight: 500;
  transition: all var(--transition-smooth);
  box-shadow: var(--shadow-primary);
}

.modal-footer .submit-btn:hover {
  box-shadow: var(--shadow-hover);
  transform: translateY(-2px);
}
</style>