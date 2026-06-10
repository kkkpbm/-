﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿<template>
  <div class="service-page">
    <NavBar />

    <div class="page-header">
      <div class="container">
        <button class="back-btn" @click="$router.back()">
          <span class="back-icon">←</span>
          返回
        </button>
        <h1 class="page-title">二手交易</h1>
        <p class="page-subtitle">闲置物品买卖，安全便捷</p>
      </div>
    </div>

    <div class="container">
      <div class="service-intro">
        <div class="intro-card">
          <div class="intro-icon">♻️</div>
          <h3>服务介绍</h3>
          <p>校园二手交易平台，提供书籍、电器、生活用品等闲置物品买卖服务，安全可靠，价格实惠。</p>
        </div>

        <div class="features-grid">
          <div class="feature-item">
            <div class="feature-icon">🔒</div>
            <h4>安全交易</h4>
            <p>实名认证保障</p>
          </div>
          <div class="feature-item">
            <div class="feature-icon">💰</div>
            <h4>价格实惠</h4>
            <p>比新品便宜很多</p>
          </div>
          <div class="feature-item">
            <div class="feature-icon">📱</div>
            <h4>便捷沟通</h4>
            <p>在线即时沟通</p>
          </div>
          <div class="feature-item">
            <div class="feature-icon">🚚</div>
            <h4>灵活交易</h4>
            <p>支持多种交易方式</p>
          </div>
        </div>
      </div>

      <div class="category-filter">
        <div class="filter-scroll">
          <div
            class="filter-item"
            :class="{ active: selectedCategory === null }"
            @click="selectedCategory = null; loadItems()"
          >
            全部
          </div>
          <div
            v-for="cat in categories"
            :key="cat.id"
            class="filter-item"
            :class="{ active: selectedCategory === cat.id }"
            @click="selectedCategory = cat.id; loadItems()"
          >
            {{ cat.icon }} {{ cat.name }}
          </div>
        </div>
      </div>

      <div class="action-section">
        <div class="action-buttons">
          <button class="orders-btn" @click="$router.push('/secondhand/orders')">
            我的订单
          </button>
          <button class="publish-btn" @click="showPublishModal = true">
            发布闲置物品
          </button>
        </div>
      </div>

      <div class="items-section">
        <h3 class="section-title">最新闲置</h3>
        <div class="item-grid">
          <div class="item-card" v-for="item in items" :key="item.id" @click="toDetail(item.id)">
            <div class="item-image">📦</div>
            <h4 class="item-name">{{ item.title }}</h4>
            <p class="item-desc">{{ item.content }}</p>
            <div class="item-meta">
              <span class="item-category">{{ item.categoryName }}</span>
              <span class="item-seller">{{ item.userName }}</span>
            </div>
            <div class="item-footer">
              <div class="price-info">
                <span class="item-price">¥ {{ item.price }}</span>
                <span v-if="item.originalPrice" class="item-original-price">¥ {{ item.originalPrice }}</span>
              </div>
              <button class="item-btn" @click.stop="buyItem(item)">购买</button>
            </div>
          </div>
        </div>

        <div v-if="items.length === 0" class="empty-state">
          <p>暂无闲置物品</p>
        </div>
      </div>
    </div>

    <FootBar />

    <div class="modal-mask" v-if="showPublishModal" @click="showPublishModal = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>发布闲置物品</h3>
          <button class="close" @click="showPublishModal = false">×</button>
        </div>
        <form @submit.prevent="submitItem">
          <div class="modal-body">
            <div class="form-item">
              <label>商品标题</label>
              <input type="text" placeholder="请输入商品标题" v-model="itemForm.title" />
            </div>
            <div class="form-item">
              <label>商品分类</label>
              <select v-model="itemForm.categoryId" required>
                <option value="">请选择分类</option>
                <option v-for="cat in categories" :key="cat.id" :value="cat.id">
                  {{ cat.icon }} {{ cat.name }}
                </option>
              </select>
            </div>
            <div class="form-item">
              <label>商品描述</label>
              <textarea placeholder="详细描述商品信息" v-model="itemForm.content"></textarea>
            </div>
            <div class="form-item">
              <label>售价 (元)</label>
              <input type="number" placeholder="请输入售价" v-model="itemForm.price" />
            </div>
            <div class="form-item">
              <label>原价 (元)</label>
              <input type="number" placeholder="选填" v-model="itemForm.originalPrice" />
            </div>
          </div>
          <div class="modal-footer">
            <button class="btn-cancel" type="button" @click="showPublishModal = false">取消</button>
            <button class="btn-submit" type="submit">确认发布</button>
          </div>
        </form>
      </div>
    </div>

    <div class="modal-mask" v-if="showBuyModal" @click="showBuyModal = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>确认购买</h3>
          <button class="close" @click="showBuyModal = false">×</button>
        </div>
        <form @submit.prevent="confirmBuy">
          <div class="modal-body">
            <div class="buy-item-info">
              <h4>{{ buyItemData.title }}</h4>
              <p class="buy-price">¥ {{ buyItemData.price }}</p>
            </div>
            <div class="form-item">
              <label>交易地点</label>
              <input type="text" placeholder="请输入交易地点" v-model="buyForm.address" />
            </div>
            <div class="form-item">
              <label>备注</label>
              <textarea placeholder="选填，如有特殊要求请备注" v-model="buyForm.remark"></textarea>
            </div>
          </div>
          <div class="modal-footer">
            <button class="btn-cancel" type="button" @click="showBuyModal = false">取消</button>
            <button class="btn-submit" type="submit">确认购买</button>
          </div>
        </form>
      </div>
    </div>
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
const showBuyModal = ref(false)
const items = ref([])
const categories = ref([])
const selectedCategory = ref(null)

const buyItemData = ref({})
const buyForm = ref({
  address: '',
  remark: ''
})

const itemForm = ref({
  title: '',
  content: '',
  price: '',
  originalPrice: '',
  categoryId: ''
})

const loadCategories = async () => {
  try {
    const res = await api.get('/secondhand/categories')
    if (res.data.code === 200) {
      categories.value = res.data.data
    }
  } catch (err) {
    console.error('获取分类失败', err)
  }
}

const loadItems = async () => {
  try {
    let url = '/secondhand/items'
    if (selectedCategory.value !== null) {
      url = `/secondhand/items/category/${selectedCategory.value}`
    }
    const res = await api.get(url)
    if (res.data.code === 200) {
      items.value = res.data.data
    }
  } catch (err) {
    console.error('获取商品失败', err)
  }
}

const submitItem = async () => {
  if (!itemForm.value.title || !itemForm.value.content) {
    alert('请完善商品信息')
    return
  }
  if (!itemForm.value.price || parseFloat(itemForm.value.price) <= 0) {
    alert('售价必须大于0')
    return
  }
  if (!itemForm.value.categoryId) {
    alert('请选择分类')
    return
  }
  const token = localStorage.getItem('token')
  if (!token) { alert('请先登录'); router.push('/login'); return }

  try {
    const res = await api.post('/secondhand/item/publish', {
      title: itemForm.value.title,
      content: itemForm.value.content,
      price: parseFloat(itemForm.value.price),
      originalPrice: itemForm.value.originalPrice ? parseFloat(itemForm.value.originalPrice) : null,
      categoryId: parseInt(itemForm.value.categoryId)
    }, {
      headers: { Authorization: 'Bearer ' + token }
    })
    if (res.data.code === 200) {
      alert('发布成功！')
      showPublishModal.value = false
      itemForm.value = { title: '', content: '', price: '', originalPrice: '', categoryId: '' }
      loadItems()
    } else {
      alert('失败：' + res.data.msg)
    }
  } catch (err) {
    console.error(err)
    alert('发布失败')
  }
}

const buyItem = (item) => {
  buyItemData.value = item
  buyForm.value = { address: '', remark: '' }
  showBuyModal.value = true
}

const confirmBuy = async () => {
  if (!buyForm.value.address) {
    alert('请输入交易地点')
    return
  }
  const token = localStorage.getItem('token')
  if (!token) { alert('请先登录'); return }

  try {
    const res = await api.post('/secondhand/order/create', {
      itemId: buyItemData.value.id,
      address: buyForm.value.address,
      remark: buyForm.value.remark
    }, {
      headers: { Authorization: 'Bearer ' + token }
    })
    if (res.data.code === 200) {
      alert(`订单创建成功！订单号：${res.data.data}`)
      showBuyModal.value = false
      router.push('/secondhand/orders')
    } else {
      alert('购买失败：' + res.data.msg)
    }
  } catch (err) {
    console.error('购买失败', err)
    alert('购买失败，请重试')
  }
}

const toDetail = (id) => {
  router.push(`/secondhand/detail/${id}`)
}

onMounted(() => {
  loadCategories()
  loadItems()
})
</script>

<style>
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
* { box-sizing: border-box; margin: 0; padding: 0; }
@keyframes scaleIn { from { opacity: 0; transform: scale(0.9); } to { opacity: 1; transform: scale(1); } }
</style>

<style scoped>
.service-page { min-height: 100vh; background: var(--bg-page); padding-bottom: 80px; }
.container { max-width: 1120px; margin: 0 auto; padding: 0 var(--space-lg); }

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
.back-btn:hover { background: rgba(255,255,255,0.22); }
.back-icon { font-size: 16px; }
.page-title { font-family: var(--font-display); font-size: 2.25rem; font-weight: 500; margin-bottom: 10px; letter-spacing: 0.04em; }
.page-subtitle { font-size: 1rem; opacity: 0.75; }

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
.intro-icon { font-size: 56px; margin-bottom: 16px; }
.intro-card h3 { font-family: var(--font-display); font-size: 1.375rem; font-weight: 500; margin-bottom: 10px; color: var(--text-primary); }
.intro-card p { font-size: 0.9375rem; color: var(--text-secondary); line-height: 1.7; max-width: 640px; margin: 0 auto; }

.features-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(240px, 1fr)); gap: 16px; }
.feature-item {
  background: var(--bg-white);
  padding: 24px;
  border-radius: var(--radius-md);
  text-align: center;
  box-shadow: var(--shadow-xs);
  border: 1px solid var(--border-light);
  transition: all var(--transition-smooth);
}
.feature-item:hover { transform: translateY(-4px); box-shadow: var(--shadow-md); border-color: var(--color-primary-light); }
.feature-icon { font-size: 40px; margin-bottom: 12px; }
.feature-item h4 { font-family: var(--font-display); font-size: 1.0625rem; font-weight: 500; margin-bottom: 6px; color: var(--text-primary); }
.feature-item p { font-size: 0.8125rem; color: var(--text-tertiary); }

.category-filter { margin-bottom: var(--space-lg); background: var(--bg-white); padding: 16px 24px; border-radius: var(--radius-md); box-shadow: var(--shadow-xs); }
.filter-scroll { display: flex; gap: 12px; overflow-x: auto; scrollbar-width: none; }
.filter-scroll::-webkit-scrollbar { display: none; }
.filter-item {
  flex-shrink: 0;
  padding: 8px 20px;
  background: var(--bg-warm);
  border-radius: 50px;
  font-size: 0.875rem;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all var(--transition-fast);
  white-space: nowrap;
}
.filter-item:hover { background: var(--color-primary-bg); color: var(--color-primary); }
.filter-item.active { background: var(--color-primary); color: #FFF; }

.action-section { text-align: center; margin-bottom: var(--space-xl); }
.action-buttons { display: flex; gap: 16px; justify-content: center; }
.orders-btn {
  padding: 14px 32px;
  background: var(--bg-white);
  color: var(--color-primary);
  border: 2px solid var(--color-primary);
  border-radius: var(--radius-sm);
  font-size: 1rem;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-smooth);
}
.orders-btn:hover { background: var(--color-primary-bg); }
.publish-btn {
  padding: 14px 32px;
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
.publish-btn:hover { transform: translateY(-2px); box-shadow: 0 6px 20px rgba(177,116,78,0.35); }

.items-section { margin-bottom: var(--space-xl); }
.section-title { font-family: var(--font-display); font-size: 1.5rem; font-weight: 500; margin-bottom: var(--space-md); color: var(--text-primary); }
.item-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(260px, 1fr)); gap: 20px; }
.item-card {
  background: var(--bg-white);
  padding: 24px;
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-card);
  border: 1px solid var(--border-light);
  transition: all var(--transition-smooth);
  cursor: pointer;
}
.item-card:hover { transform: translateY(-4px); box-shadow: var(--shadow-md); border-color: var(--color-primary-light); }
.item-image { font-size: 60px; margin-bottom: 16px; line-height: 1; }
.item-name { font-family: var(--font-display); font-size: 1.125rem; font-weight: 500; color: var(--text-primary); margin-bottom: 6px; }
.item-desc { font-size: 0.875rem; color: var(--text-secondary); margin-bottom: 12px; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.item-meta { display: flex; justify-content: space-between; font-size: 0.75rem; color: var(--text-tertiary); margin-bottom: 16px; }
.item-footer { display: flex; justify-content: space-between; align-items: center; padding-top: 16px; border-top: 1px solid var(--border-light); }
.price-info { display: flex; align-items: baseline; gap: 8px; }
.item-price { font-family: var(--font-display); font-size: 1.25rem; font-weight: 600; color: var(--color-primary); }
.item-original-price { font-size: 0.875rem; color: var(--text-tertiary); text-decoration: line-through; }
.item-btn {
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
.item-btn:hover { box-shadow: 0 4px 12px rgba(177, 116, 78, 0.3); }
.empty-state { text-align: center; padding: 60px 0; color: var(--text-tertiary); }

.modal-mask {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background: rgba(44, 36, 22, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
  backdrop-filter: blur(4px);
}
.modal-content { width: 90%; max-width: 560px; background: var(--bg-white); border-radius: var(--radius-lg); overflow: hidden; box-shadow: var(--shadow-lg); animation: scaleIn 0.25s ease-out; }
.modal-header { padding: 22px 28px; border-bottom: 1px solid var(--border-light); display: flex; justify-content: space-between; align-items: center; }
.modal-header h3 { font-family: var(--font-display); font-size: 1.25rem; font-weight: 500; color: var(--text-primary); }
.close { background: none; border: none; font-size: 1.5rem; cursor: pointer; color: var(--text-tertiary); width: 32px; height: 32px; display: flex; align-items: center; justify-content: center; border-radius: var(--radius-sm); transition: all var(--transition-fast); }
.close:hover { color: var(--text-primary); background: var(--bg-warm); }
.modal-body { padding: 28px 24px; }
.buy-item-info { background: var(--bg-warm); padding: 16px; border-radius: var(--radius-md); margin-bottom: 20px; }
.buy-item-info h4 { font-size: 1.125rem; color: var(--text-primary); margin-bottom: 8px; }
.buy-price { font-size: 1.5rem; font-weight: 600; color: var(--color-primary); }
.form-item { margin-bottom: 18px; }
.form-item label { display: block; margin-bottom: 6px; font-size: 0.875rem; color: var(--text-primary); font-weight: 500; }
.form-item input, .form-item select, .form-item textarea { width: 100%; padding: 10px 14px; border: 1px solid var(--border-light); border-radius: var(--radius-sm); font-size: 0.875rem; transition: all var(--transition-fast); font-family: inherit; background: var(--bg-white); }
.form-item input:focus, .form-item select:focus, .form-item textarea:focus { outline: none; border-color: var(--color-primary-light); box-shadow: 0 0 0 3px var(--color-primary-bg); }
.form-item textarea { min-height: 80px; resize: vertical; line-height: 1.6; }
.modal-footer { padding: 18px 24px; display: flex; justify-content: flex-end; gap: 12px; border-top: 1px solid var(--border-light); background: var(--bg-muted); }
.btn-cancel { padding: 10px 20px; border: 1px solid var(--border-light); background: var(--bg-white); border-radius: var(--radius-sm); cursor: pointer; transition: all var(--transition-fast); font-size: 0.875rem; font-weight: 500; color: var(--text-secondary); }
.btn-cancel:hover { background: var(--bg-warm); color: var(--text-primary); }
.btn-submit { padding: 10px 24px; background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-dark) 100%); color: #FFF; border: none; border-radius: var(--radius-sm); cursor: pointer; transition: all var(--transition-smooth); font-size: 0.875rem; font-weight: 500; box-shadow: 0 2px 6px rgba(177, 116, 78, 0.2); }
.btn-submit:hover { box-shadow: 0 4px 12px rgba(177, 116, 78, 0.3); }

@media (max-width: 768px) {
  .features-grid { grid-template-columns: 1fr; }
  .item-grid { grid-template-columns: repeat(2, 1fr); }
  .page-title { font-size: 1.75rem; }
  .back-btn { left: var(--space-md); }
  .action-buttons { flex-direction: column; }
}
</style>