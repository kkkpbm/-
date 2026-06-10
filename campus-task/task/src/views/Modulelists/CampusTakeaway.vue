<template>
  <div class="service-page">
    <NavBar />
    
    <div class="page-header">
      <div class="container">
        <button class="back-btn" @click="$router.back()">
          <span class="back-icon">←</span>
          返回
        </button>
        <h1 class="page-title">校园外卖</h1>
        <p class="page-subtitle">食堂、商家外卖，快速配送</p>
      </div>
    </div>

    <div class="container">
      <div class="service-intro">
        <div class="intro-card">
          <div class="intro-icon">🍔</div>
          <h3>服务介绍</h3>
          <p>校园外卖提供校内食堂和周边商家的外卖服务，足不出户享受美食，快速配送到宿舍。</p>
        </div>
        
        <div class="features-grid">
          <div class="feature-item">
            <div class="feature-icon">🍜</div>
            <h4>食堂外卖</h4>
            <p>校内食堂美味</p>
          </div>
          <div class="feature-item">
            <div class="feature-icon">🏪</div>
            <h4>商家外卖</h4>
            <p>周边商家精选</p>
          </div>
          <div class="feature-item">
            <div class="feature-icon">⏰</div>
            <h4>准时送达</h4>
            <p>30分钟内送达</p>
          </div>
          <div class="feature-item">
            <div class="feature-icon">🎁</div>
            <h4>优惠活动</h4>
            <p>经常有优惠</p>
          </div>
        </div>
      </div>

      <div class="restaurants-section">
        <h3 class="section-title">热门商家</h3>
        <div v-if="restaurantsLoading" class="loading-tip">加载商家数据中...</div>
        <div class="restaurant-grid" v-else-if="restaurants.length > 0">
          <div 
            class="restaurant-card" 
            v-for="restaurant in restaurants" 
            :key="restaurant.id" 
            :class="{ active: selectedRestaurant?.id === restaurant.id }"
            @click="selectRestaurant(restaurant)"
          >
            <div class="restaurant-image">{{ restaurant.icon }}</div>
            <h4 class="restaurant-name">{{ restaurant.name }}</h4>
            <p class="restaurant-desc">{{ restaurant.desc }}</p>
            <div class="restaurant-footer">
              <span class="restaurant-rating">{{ restaurant.rating }} 分</span>
            </div>
          </div>
        </div>
        <div v-else class="loading-tip">暂无商家数据</div>
      </div>

      <div v-if="selectedRestaurant" class="menu-section">
        <div class="menu-header">
          <h3 class="section-title">{{ selectedRestaurant.name }} - 菜单</h3>
          <button class="clear-cart-btn" @click="clearCart">清空购物车</button>
        </div>
        <div v-if="productsLoading" class="loading-tip">加载菜单中...</div>
        <div class="products-grid" v-else-if="products.length > 0">
          <div class="product-card" v-for="product in products" :key="product.id">
            <div class="product-image">{{ product.icon }}</div>
            <div class="product-info">
              <h4 class="product-name">{{ product.name }}</h4>
              <p class="product-desc">{{ product.desc }}</p>
              <div class="product-price">¥ {{ product.price }}</div>
            </div>
            <div class="product-actions">
              <button class="quantity-btn minus" @click="decreaseQuantity(product)">-</button>
              <span class="quantity">{{ getQuantity(product.id) }}</span>
              <button class="quantity-btn plus" @click="increaseQuantity(product)">+</button>
            </div>
          </div>
        </div>
        <div v-else class="loading-tip">暂无商品</div>
      </div>

      <div class="action-section">
        <button class="my-orders-btn" @click="goToOrders">
          📋 我的订单
        </button>
      </div>
    </div>

    <!-- 底部结算栏 -->
    <div v-if="cartItems.length > 0" class="bottom-bar">
      <div class="cart-summary">
        <span class="cart-count">🛒 {{ cartItems.length }} 件</span>
        <span class="cart-total">合计：¥ {{ totalPrice }}</span>
      </div>
      <button class="checkout-btn" @click="showCheckoutModal = true">去结算</button>
    </div>

    <!-- 结算弹窗 -->
    <div class="modal-mask" v-if="showCheckoutModal" @click="showCheckoutModal = false">
      <div class="modal-content checkout-modal" @click.stop>
        <div class="modal-header">
          <h3>确认订单</h3>
          <button class="close" @click="showCheckoutModal = false">×</button>
        </div>
        <div class="modal-body">
          <div class="checkout-section">
            <h4>配送信息</h4>
            <div class="form-item">
              <label>配送地址</label>
              <input type="text" placeholder="请输入宿舍地址" v-model="checkoutForm.address" />
            </div>
            <div class="form-item">
              <label>联系电话</label>
              <input type="text" placeholder="请输入联系电话" v-model="checkoutForm.phone" />
            </div>
            <div class="form-item">
              <label>备注</label>
              <textarea placeholder="如有特殊要求请备注" v-model="checkoutForm.remark"></textarea>
            </div>
          </div>

          <div class="checkout-section">
            <h4>订单商品</h4>
            <div class="cart-list">
              <div class="cart-item" v-for="item in cartItems" :key="item.id">
                <span class="cart-item-name">{{ item.name }}</span>
                <span class="cart-item-price">¥ {{ item.price }} x {{ item.quantity }}</span>
              </div>
            </div>
            <div class="total-row">
              <span>订单总额</span>
              <span class="total-amount">¥ {{ totalPrice }}</span>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn-cancel" type="button" @click="showCheckoutModal = false">取消</button>
          <button class="btn-submit" type="submit" @click="submitOrder">确认下单</button>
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
const restaurants = ref([])
const restaurantsLoading = ref(false)
const selectedRestaurant = ref(null)
const products = ref([])
const productsLoading = ref(false)
const cart = ref({})
const showCheckoutModal = ref(false)

const checkoutForm = ref({
  address: '',
  phone: '',
  remark: ''
})

const fetchRestaurants = async () => {
  restaurantsLoading.value = true
  try {
    const res = await api.get('/takeaway/restaurant/list')
    if (res.data.code === 200 && res.data.data) {
      restaurants.value = res.data.data
    }
  } catch (e) {
    console.error('获取餐厅数据失败', e)
  } finally {
    restaurantsLoading.value = false
  }
}

const selectRestaurant = async (restaurant) => {
  selectedRestaurant.value = restaurant
  productsLoading.value = true
  try {
    const res = await api.get(`/takeaway/restaurant/${restaurant.id}/products`)
    if (res.data.code === 200 && res.data.data) {
      products.value = res.data.data
    }
  } catch (e) {
    console.error('获取商品数据失败', e)
  } finally {
    productsLoading.value = false
  }
}

const getQuantity = (productId) => {
  return cart.value[productId] || 0
}

const increaseQuantity = (product) => {
  if (!cart.value[product.id]) {
    cart.value[product.id] = 0
  }
  cart.value[product.id]++
}

const decreaseQuantity = (product) => {
  if (cart.value[product.id] && cart.value[product.id] > 0) {
    cart.value[product.id]--
    if (cart.value[product.id] === 0) {
      delete cart.value[product.id]
    }
  }
}

const clearCart = () => {
  cart.value = {}
}

const cartItems = computed(() => {
  const items = []
  for (const id in cart.value) {
    const quantity = cart.value[id]
    const product = products.value.find(p => p.id == id)
    if (product && quantity > 0) {
      items.push({
        ...product,
        quantity
      })
    }
  }
  return items
})

const totalPrice = computed(() => {
  let total = 0
  for (const item of cartItems.value) {
    total += parseFloat(item.price) * item.quantity
  }
  return total.toFixed(2)
})

const submitOrder = async () => {
  if (!checkoutForm.value.address.trim()) {
    alert('请输入配送地址')
    return
  }
  if (!checkoutForm.value.phone.trim()) {
    alert('请输入联系电话')
    return
  }
  if (cartItems.value.length === 0) {
    alert('购物车为空')
    return
  }

  const token = localStorage.getItem('token')
  if (!token) {
    alert('请先登录')
    router.push('/login')
    return
  }

  const items = cartItems.value.map(item => ({
    productId: item.id,
    quantity: item.quantity
  }))

  try {
    const res = await api.post(
      '/takeaway/order',
      {
        restaurantId: selectedRestaurant.value.id,
        address: checkoutForm.value.address,
        phone: checkoutForm.value.phone,
        remark: checkoutForm.value.remark,
        items
      },
      { headers: { Authorization: 'Bearer ' + token } }
    )
    if (res.data.code === 200) {
      alert('下单成功！订单号：' + res.data.data.orderNo)
      showCheckoutModal.value = false
      clearCart()
      checkoutForm.value = { address: '', phone: '', remark: '' }
    } else {
      alert('下单失败：' + res.data.msg)
    }
  } catch (e) {
    console.error('下单失败', e)
    alert('下单失败，请重试')
  }
}

const goToOrders = () => {
  router.push('/takeaway/orders')
}

onMounted(() => {
  fetchRestaurants()
})
</script>

<style>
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
  padding-bottom: var(--space-2xl);
}

.container {
  max-width: 1120px;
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

.page-header::after {
  content: '';
  position: absolute;
  bottom: -40px;
  left: -40px;
  width: 180px;
  height: 180px;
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
  font-size: 2.5rem;
  font-weight: 500;
  margin-bottom: 12px;
  letter-spacing: 0.04em;
}

.page-subtitle {
  font-size: 1rem;
  opacity: 0.85;
}

.service-intro { margin-bottom: var(--space-lg); }

.intro-card {
  background: var(--bg-card);
  backdrop-filter: blur(var(--glass-blur));
  padding: var(--space-xl);
  border-radius: var(--radius-lg);
  text-align: center;
  margin-bottom: var(--space-lg);
  box-shadow: var(--shadow-card);
  border: 1px solid var(--border-card);
}

.intro-icon {
  font-size: 3.5rem;
  margin-bottom: var(--space-md);
  background: linear-gradient(135deg, var(--color-primary-bg), rgba(243, 156, 18, 0.1));
  width: 100px;
  height: 100px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  margin-left: auto;
  margin-right: auto;
}

.intro-card h3 {
  font-family: var(--font-display);
  font-size: 1.5rem;
  font-weight: 500;
  margin-bottom: var(--space-sm);
  color: var(--text-primary);
}

.intro-card p {
  font-size: 0.9375rem;
  color: var(--text-secondary);
  line-height: 1.75;
  max-width: 640px;
  margin: 0 auto;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: var(--space-md);
}

.feature-item {
  background: var(--bg-card);
  backdrop-filter: blur(var(--glass-blur));
  padding: var(--space-lg);
  border-radius: var(--radius-lg);
  text-align: center;
  box-shadow: var(--shadow-card);
  border: 1px solid var(--border-card);
  transition: all var(--transition-smooth);
}

.feature-item:hover {
  transform: translateY(-6px);
  box-shadow: var(--shadow-hover);
  border-color: rgba(255, 107, 53, 0.2);
}

.feature-icon {
  font-size: 2.5rem;
  margin-bottom: var(--space-sm);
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

.restaurants-section {
  margin-bottom: var(--space-xl);
}

.loading-tip {
  text-align: center;
  padding: 60px;
  color: var(--text-tertiary);
  font-size: 0.9375rem;
}

.section-title {
  font-family: var(--font-display);
  font-size: 1.5rem;
  font-weight: 500;
  margin-bottom: var(--space-md);
  color: var(--text-primary);
  display: flex;
  align-items: center;
  gap: 10px;
}
.section-title::before {
  content: '';
  width: 3px;
  height: 1.5rem;
  background: linear-gradient(180deg, var(--color-primary), var(--accent-gold));
  border-radius: 2px;
}

.restaurant-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: var(--space-md);
}

.restaurant-card {
  background: var(--bg-card);
  backdrop-filter: blur(var(--glass-blur));
  padding: var(--space-lg);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
  border: 2px solid transparent;
  transition: all var(--transition-smooth);
  text-align: center;
  cursor: pointer;
  position: relative;
  overflow: hidden;
}
.restaurant-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: linear-gradient(90deg, var(--color-primary), var(--accent-gold), var(--color-primary));
  opacity: 0;
  transition: opacity var(--transition-fast);
}

.restaurant-card:hover {
  transform: translateY(-6px);
  box-shadow: var(--shadow-hover);
}
.restaurant-card:hover::before { opacity: 1; }

.restaurant-card.active {
  border-color: var(--color-primary);
  background: var(--color-primary-bg);
}
.restaurant-card.active::before { opacity: 1; }

.restaurant-image {
  font-size: 3.5rem;
  margin-bottom: var(--space-md);
  line-height: 1;
}

.restaurant-name {
  font-family: var(--font-display);
  font-size: 1.125rem;
  font-weight: 500;
  color: var(--text-primary);
  margin-bottom: 6px;
}

.restaurant-desc {
  font-size: 0.875rem;
  color: var(--text-secondary);
  margin-bottom: var(--space-lg);
}

.restaurant-footer {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 4px;
  padding-top: var(--space-md);
  border-top: 1px solid var(--border-card);
}

.restaurant-rating {
  font-size: 0.9375rem;
  font-weight: 600;
  color: var(--accent-gold);
}

.menu-section {
  margin-bottom: var(--space-xl);
}

.menu-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-md);
}

.clear-cart-btn {
  padding: 9px 20px;
  background: var(--bg-white);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-full);
  color: var(--text-secondary);
  cursor: pointer;
  font-size: 0.8125rem;
  transition: all var(--transition-smooth);
}

.clear-cart-btn:hover {
  background: rgba(231, 76, 60, 0.08);
  color: var(--accent-rose);
  border-color: rgba(231, 76, 60, 0.2);
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: var(--space-md);
}

.product-card {
  background: var(--bg-card);
  backdrop-filter: blur(var(--glass-blur));
  padding: var(--space-lg);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
  border: 1px solid var(--border-card);
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
  transition: all var(--transition-smooth);
}
.product-card:hover {
  box-shadow: var(--shadow-hover);
}

.product-image {
  font-size: 3rem;
  text-align: center;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.product-info {
  flex: 1;
}

.product-name {
  font-family: var(--font-display);
  font-size: 1rem;
  font-weight: 500;
  color: var(--text-primary);
  margin-bottom: 4px;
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
}

.product-actions {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: var(--space-md);
  padding-top: var(--space-md);
  border-top: 1px solid var(--border-card);
}

.quantity-btn {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: 1px solid var(--border-light);
  background: var(--bg-white);
  font-size: 1rem;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all var(--transition-smooth);
}

.quantity-btn:hover {
  background: var(--color-primary-bg);
  border-color: var(--color-primary);
  color: var(--color-primary);
  transform: scale(1.1);
}

.quantity-btn.minus {
  color: var(--accent-rose);
}

.quantity-btn.plus {
  color: var(--secondary);
}

.quantity-btn:active { transform: scale(0.95); }

.quantity {
  min-width: 36px;
  text-align: center;
  font-size: 0.9375rem;
  font-weight: 500;
  color: var(--text-primary);
}

.action-section {
  text-align: center;
  margin-bottom: var(--space-xl);
}

.my-orders-btn {
  padding: 14px 44px;
  background: var(--bg-card);
  backdrop-filter: blur(var(--glass-blur));
  border: 1px solid var(--color-primary);
  color: var(--color-primary);
  border-radius: var(--radius-full);
  font-size: 1rem;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-smooth);
  box-shadow: var(--shadow-card);
}

.my-orders-btn:hover {
  background: var(--color-primary-bg);
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.bottom-bar {
  position: fixed;
  bottom: 60px;
  left: 0;
  right: 0;
  background: var(--bg-card);
  backdrop-filter: blur(var(--glass-blur));
  padding: var(--space-md) var(--space-lg);
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 -8px 32px rgba(0,0,0,0.08);
  z-index: 100;
  border-top: 1px solid var(--border-card);
}

.cart-summary {
  display: flex;
  align-items: center;
  gap: var(--space-md);
}

.cart-count {
  font-size: 0.875rem;
  color: var(--text-secondary);
}

.cart-total {
  font-family: var(--font-display);
  font-size: 1.25rem;
  font-weight: 600;
  color: var(--color-primary);
}

.checkout-btn {
  padding: 14px 36px;
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-dark) 100%);
  color: var(--text-white);
  border: none;
  border-radius: var(--radius-full);
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all var(--transition-smooth);
  box-shadow: var(--shadow-primary);
}

.checkout-btn:hover {
  box-shadow: var(--shadow-hover);
  transform: translateY(-2px);
}

.checkout-btn:active { transform: translateY(0); }

.modal-mask {
  position: fixed;
  top: 0; left: 0;
  width: 100vw; height: 100vh;
  background: rgba(30, 27, 23, 0.6);
  display: flex;
  align-items: flex-end;
  justify-content: center;
  z-index: 9999;
  backdrop-filter: blur(8px);
}

.modal-content {
  width: 100%;
  max-width: 560px;
  max-height: 85vh;
  background: var(--bg-card);
  border-radius: var(--radius-xl) var(--radius-xl) 0 0;
  overflow: hidden;
  box-shadow: var(--shadow-modal);
  animation: slideUp 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.checkout-modal {
  max-height: 85vh;
}

@keyframes slideUp {
  from { opacity: 0; transform: translateY(100%); }
  to { opacity: 1; transform: translateY(0); }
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
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.close {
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

.close:hover {
  color: var(--text-primary);
  background: var(--bg-muted);
}

.modal-body {
  padding: var(--space-lg);
  max-height: 60vh;
  overflow-y: auto;
}

.checkout-section {
  margin-bottom: var(--space-lg);
}

.checkout-section h4 {
  font-size: 0.9375rem;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: var(--space-md);
  display: flex;
  align-items: center;
  gap: 8px;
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
.form-item textarea {
  width: 100%;
  padding: 12px 16px;
  border: 1px solid var(--border-card);
  border-radius: var(--radius-md);
  font-size: 0.9375rem;
  transition: all var(--transition-smooth);
  font-family: inherit;
  background: var(--bg-white);
}

.form-item input:focus,
.form-item textarea:focus {
  outline: none;
  border-color: var(--color-primary);
  box-shadow: 0 0 0 3px var(--color-primary-bg);
}

.form-item textarea {
  min-height: 80px;
  resize: vertical;
  line-height: 1.6;
}

.cart-list {
  background: var(--bg-muted);
  border-radius: var(--radius-lg);
  padding: var(--space-md);
}

.cart-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--space-sm) 0;
  border-bottom: 1px dashed var(--border-card);
}

.cart-item:last-child {
  border-bottom: none;
}

.cart-item-name {
  font-size: 0.9375rem;
  color: var(--text-primary);
}

.cart-item-price {
  font-size: 0.9375rem;
  color: var(--color-primary);
  font-weight: 600;
}

.total-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--space-md) 0;
  margin-top: var(--space-sm);
  border-top: 1px solid var(--border-card);
}

.total-row span:first-child {
  font-size: 0.9375rem;
  color: var(--text-secondary);
  font-weight: 500;
}

.total-amount {
  font-family: var(--font-display);
  font-size: 1.375rem;
  font-weight: 600;
  color: var(--color-primary);
}

.modal-footer {
  padding: var(--space-lg);
  display: flex;
  justify-content: flex-end;
  gap: var(--space-md);
  border-top: 1px solid var(--border-card);
  background: var(--bg-muted);
}

.btn-cancel {
  padding: 12px 24px;
  border: 1px solid var(--border-card);
  background: var(--bg-white);
  border-radius: var(--radius-full);
  cursor: pointer;
  transition: all var(--transition-smooth);
  font-size: 0.9375rem;
  font-weight: 500;
  color: var(--text-secondary);
}

.btn-cancel:hover {
  background: var(--bg-muted);
  color: var(--text-primary);
  border-color: var(--border-light);
}

.btn-submit {
  padding: 12px 32px;
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-dark) 100%);
  color: var(--text-white);
  border: none;
  border-radius: var(--radius-full);
  cursor: pointer;
  transition: all var(--transition-smooth);
  font-size: 0.9375rem;
  font-weight: 600;
  box-shadow: var(--shadow-primary);
}

.btn-submit:hover {
  box-shadow: var(--shadow-hover);
  transform: translateY(-2px);
}

@media (max-width: 768px) {
  .features-grid { grid-template-columns: 1fr; }
  .restaurant-grid { grid-template-columns: repeat(2, 1fr); }
  .products-grid { grid-template-columns: 1fr; }
  .page-title { font-size: 1.75rem; }
  .back-btn { left: var(--space-md); }
}
</style>