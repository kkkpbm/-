<template>
  <div class="detail-page">
    <NavBar />
    
    <div class="detail-container">
      <div class="detail-card">
        <div class="detail-header">
          <button class="back-btn" @click="$router.back()">
            <span>←</span> 返回
          </button>
        </div>
        
        <div class="detail-main">
          <div class="item-image-box">
            <div class="item-icon">📦</div>
            <div class="image-placeholder">
              <span class="placeholder-text">商品图片</span>
            </div>
          </div>
          
          <div class="item-info">
            <h1 class="item-title">{{ item.title }}</h1>
            <div class="price-section">
              <span class="current-price">¥ {{ item.price }}</span>
              <span v-if="item.originalPrice" class="original-price">¥ {{ item.originalPrice }}</span>
            </div>
            
            <div class="info-row">
              <span class="label">分类</span>
              <span class="value">{{ item.categoryName }}</span>
            </div>
            
            <div class="info-row">
              <span class="label">卖家</span>
              <span class="value">{{ item.userName }}</span>
            </div>
            
            <div class="info-row">
              <span class="label">浏览量</span>
              <span class="value">{{ item.viewCount }}</span>
            </div>
            
            <div class="info-row">
              <span class="label">收藏数</span>
              <span class="value">{{ item.collectCount }}</span>
            </div>
            
            <div class="info-row">
              <span class="label">发布时间</span>
              <span class="value">{{ formatDate(item.createTime) }}</span>
            </div>
            
            <div class="divider"></div>
            
            <div class="description-section">
              <h3>商品描述</h3>
              <p class="description-text">{{ item.content }}</p>
            </div>
          </div>
        </div>
        
        <div class="detail-footer">
          <button class="action-btn secondary" @click="contactSeller">联系卖家</button>
          <button v-if="item.status === 0" class="action-btn primary" @click="buyItem">立即购买</button>
          <span v-else class="status-tag sold">已售出</span>
        </div>
      </div>
    </div>

    <!-- 购买确认弹窗 -->
    <div class="modal-mask" v-if="showBuyModal" @click="showBuyModal = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>确认购买</h3>
          <button class="close" @click="showBuyModal = false">×</button>
        </div>
        <form @submit.prevent="confirmBuy">
          <div class="modal-body">
            <div class="buy-item-info">
              <h4>{{ item.title }}</h4>
              <p class="buy-price">¥ {{ item.price }}</p>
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

    <FootBar />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import NavBar from '../../components/NavBar.vue'
import FootBar from '../../components/FootBar.vue'
import api from '@/api'

const route = useRoute()
const router = useRouter()
const item = ref({})
const showBuyModal = ref(false)

const buyForm = ref({
  address: '',
  remark: ''
})

const loadItem = async () => {
  const id = route.params.id
  try {
    const res = await api.get(`/secondhand/item/${id}`)
    if (res.data.code === 200) {
      item.value = res.data.data
    } else {
      alert('获取商品详情失败')
    }
  } catch (err) {
    console.error('获取商品失败', err)
    alert('获取商品失败')
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

const buyItem = () => {
  buyForm.value = { address: '', remark: '' }
  showBuyModal.value = true
}

const confirmBuy = async () => {
  if (!buyForm.value.address) {
    alert('请输入交易地点')
    return
  }
  const token = localStorage.getItem('token')
  if (!token) { alert('请先登录'); router.push('/login'); return }

  try {
    const res = await api.post('/secondhand/order/create', {
      itemId: item.value.id,
      address: buyForm.value.address,
      remark: buyForm.value.remark
    }, {
      headers: { Authorization: 'Bearer ' + token }
    })
    if (res.data.code === 200) {
      alert(`订单创建成功！订单号：${res.data.data}`)
      showBuyModal.value = false
      router.push('/second-hand')
    } else {
      alert('购买失败：' + res.data.msg)
    }
  } catch (err) {
    console.error('购买失败', err)
    alert('购买失败，请重试')
  }
}

const contactSeller = () => {
  alert('联系卖家功能开发中，敬请期待！')
}

onMounted(() => {
  loadItem()
})
</script>

<style scoped>
.detail-page { min-height: 100vh; background: #f7f6f3; padding-bottom: 100px; }

.detail-container { max-width: 800px; margin: 0 auto; padding: 24px; }

.detail-card {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.08);
  overflow: hidden;
}

.detail-header {
  padding: 20px 24px;
  border-bottom: 1px solid #f0e9e0;
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  background: #f9f7f4;
  border: none;
  border-radius: 8px;
  font-size: 0.9rem;
  color: #6d5d4b;
  cursor: pointer;
  transition: all 0.2s;
}

.back-btn:hover {
  background: #f0e9e0;
  color: #2c2416;
}

.detail-main {
  padding: 24px;
}

.item-image-box {
  text-align: center;
  margin-bottom: 24px;
}

.item-icon {
  font-size: 80px;
  margin-bottom: 16px;
}

.image-placeholder {
  width: 100%;
  height: 300px;
  background: #f9f7f4;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.placeholder-text {
  color: #9c8c7a;
  font-size: 1rem;
}

.item-info {
  padding: 0 8px;
}

.item-title {
  font-size: 1.5rem;
  font-weight: 500;
  color: #2c2416;
  margin-bottom: 16px;
  line-height: 1.4;
}

.price-section {
  display: flex;
  align-items: baseline;
  gap: 12px;
  margin-bottom: 20px;
}

.current-price {
  font-size: 2rem;
  font-weight: 600;
  color: #c98b5c;
}

.original-price {
  font-size: 1rem;
  color: #9c8c7a;
  text-decoration: line-through;
}

.info-row {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px solid #f8f7f4;
}

.info-row:last-of-type {
  border-bottom: none;
}

.label {
  color: #9c8c7a;
  font-size: 0.9rem;
}

.value {
  color: #2c2416;
  font-size: 0.9rem;
  font-weight: 500;
}

.divider {
  height: 12px;
  background: #f7f6f3;
  margin: 20px -8px;
}

.description-section {
  padding-top: 20px;
}

.description-section h3 {
  font-size: 1.125rem;
  font-weight: 500;
  color: #2c2416;
  margin-bottom: 12px;
}

.description-text {
  color: #6d5d4b;
  font-size: 0.9375rem;
  line-height: 1.8;
  white-space: pre-wrap;
}

.detail-footer {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 16px 24px;
  background: #fff;
  border-top: 1px solid #f0e9e0;
  display: flex;
  gap: 16px;
  box-shadow: 0 -2px 10px rgba(0,0,0,0.05);
  z-index: 100;
}

.action-btn {
  flex: 1;
  padding: 14px;
  border-radius: 10px;
  font-size: 1rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  border: none;
}

.action-btn.secondary {
  background: #f9f7f4;
  color: #6d5d4b;
}

.action-btn.secondary:hover {
  background: #f0e9e0;
}

.action-btn.primary {
  background: linear-gradient(135deg, #c98b5c 0%, #b87646 100%);
  color: #fff;
  box-shadow: 0 2px 8px rgba(201,139,92,0.3);
}

.action-btn.primary:hover {
  box-shadow: 0 4px 12px rgba(201,139,92,0.4);
}

.status-tag {
  flex: 1;
  padding: 14px;
  border-radius: 10px;
  font-size: 1rem;
  font-weight: 500;
  text-align: center;
  background: #f8f7f4;
  color: #9c8c7a;
}

.status-tag.sold {
  background: #e8e2d9;
}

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
}

.modal-content {
  width: 90%;
  max-width: 480px;
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
}

.modal-header {
  padding: 20px 24px;
  border-bottom: 1px solid #f0e9e0;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-header h3 {
  font-size: 1.125rem;
  font-weight: 500;
  color: #2c2416;
}

.close {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: none;
  border: none;
  font-size: 1.5rem;
  color: #9c8c7a;
  cursor: pointer;
  border-radius: 8px;
  transition: all 0.2s;
}

.close:hover {
  background: #f9f7f4;
  color: #2c2416;
}

.modal-body {
  padding: 24px;
}

.buy-item-info {
  background: #f9f7f4;
  padding: 16px;
  border-radius: 12px;
  margin-bottom: 20px;
}

.buy-item-info h4 {
  font-size: 1rem;
  color: #2c2416;
  margin-bottom: 8px;
}

.buy-price {
  font-size: 1.5rem;
  font-weight: 600;
  color: #c98b5c;
}

.form-item {
  margin-bottom: 18px;
}

.form-item label {
  display: block;
  margin-bottom: 6px;
  font-size: 0.875rem;
  color: #2c2416;
  font-weight: 500;
}

.form-item input,
.form-item textarea {
  width: 100%;
  padding: 10px 14px;
  border: 1px solid #e8e2d9;
  border-radius: 8px;
  font-size: 0.875rem;
  transition: all 0.2s;
}

.form-item input:focus,
.form-item textarea:focus {
  outline: none;
  border-color: #e4b48e;
  box-shadow: 0 0 0 3px #f5ebe3;
}

.form-item textarea {
  min-height: 80px;
  resize: vertical;
}

.modal-footer {
  padding: 16px 24px;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  border-top: 1px solid #f0e9e0;
  background: #f8f7f4;
}

.btn-cancel {
  padding: 10px 20px;
  background: #fff;
  border: 1px solid #e8e2d9;
  border-radius: 8px;
  font-size: 0.875rem;
  color: #6d5d4b;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-cancel:hover {
  background: #f9f7f4;
}

.btn-submit {
  padding: 10px 24px;
  background: linear-gradient(135deg, #c98b5c 0%, #b87646 100%);
  border: none;
  border-radius: 8px;
  font-size: 0.875rem;
  color: #fff;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-submit:hover {
  box-shadow: 0 4px 12px rgba(201,139,92,0.3);
}

@media (max-width: 640px) {
  .detail-container { padding: 16px; }
  .detail-main { padding: 16px; }
  .price-section { margin-bottom: 16px; }
  .current-price { font-size: 1.75rem; }
}
</style>
