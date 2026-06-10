<template>
  <div class="service-page">
    <NavBar />

    <div class="page-header">
      <div class="container">
        <button class="back-btn" @click="$router.back()">
          <span class="back-icon">←</span> 返回
        </button>
        <h1 class="page-title">校园论坛</h1>
        <p class="page-subtitle">交流、提问、分享校园生活</p>
      </div>
    </div>

    <div class="container">
      <div class="action-section">
        <button class="publish-btn" @click="showPublishModal = true">发布新帖子</button>
      </div>

      <!-- 分类筛选 -->
      <div class="filter-bar">
        <span
          class="filter-tag"
          :class="{ active: activeCategory === '' }"
          @click="activeCategory = ''"
        >全部</span>
        <span
          class="filter-tag"
          v-for="cat in categories"
          :key="cat.id"
          :class="{ active: activeCategory === String(cat.id) }"
          @click="activeCategory = String(cat.id)"
        >{{ cat.name }}</span>
      </div>

      <div class="posts-section">
        <h3 class="section-title">最新帖子</h3>
        <div v-if="loading" class="loading-tip">加载中...</div>

        <div class="post-grid" v-else>
          <div v-if="filteredPosts.length === 0" class="empty-tip">
            暂无帖子，快来发布第一个帖子吧！
          </div>

          <div class="post-card" v-for="post in filteredPosts" :key="post.id" @click="openPostDetail(post)">
            <div class="post-header">
              <div class="post-author">
                <div class="avatar">👨‍🎓</div>
                <div class="author-info">
                  <h4 class="author-name">{{ post.nickname || '匿名' }}</h4>
                  <span class="post-time">{{ formatTime(post.createTime) }}</span>
                </div>
              </div>
              <span class="post-tag">{{ getTag(post.categoryId) }}</span>
            </div>
            <h4 class="post-title">{{ post.title }}</h4>
            <p class="post-content">{{ post.content }}</p>
            <div class="post-footer">
              <div class="post-stats">
                <button
                  class="stat-btn"
                  :class="{ liked: likedPostIds.has(post.id) }"
                  @click.stop="toggleLike(post)"
                >
                  👍 {{ post.likeCount || 0 }}
                </button>
                <span class="stat-btn">💬 {{ post.commentCount || 0 }}</span>
              </div>
              <button class="post-btn">查看详情</button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <FootBar />

    <!-- 发布帖子弹窗 -->
    <div class="modal-mask" v-if="showPublishModal" @click="showPublishModal = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>发布新帖子</h3>
          <button class="close" @click="showPublishModal = false">&times;</button>
        </div>
        <form @submit.prevent="submitPost">
          <div class="modal-body">
            <div class="form-item">
              <label>帖子标题</label>
              <input type="text" placeholder="请输入帖子标题" v-model="postForm.title" />
            </div>
            <div class="form-item">
              <label>帖子分类</label>
              <select v-model="postForm.categoryId">
                <option value="">请选择分类</option>
                <option v-for="cat in categories" :key="cat.id" :value="cat.id">{{ cat.name }}</option>
              </select>
            </div>
            <div class="form-item">
              <label>帖子内容</label>
              <textarea placeholder="请输入帖子内容" v-model="postForm.content"></textarea>
            </div>
          </div>
          <div class="modal-footer">
            <button class="btn-cancel" type="button" @click="showPublishModal = false">取消</button>
            <button class="btn-submit" type="submit">确认发布</button>
          </div>
        </form>
      </div>
    </div>

    <!-- 帖子详情 + 评论弹窗 -->
    <div class="modal-mask" v-if="showDetailModal" @click="showDetailModal = false">
      <div class="modal-content detail-modal" @click.stop>
        <div class="modal-header">
          <h3>{{ currentPost?.title || '帖子详情' }}</h3>
          <button class="close" @click="showDetailModal = false">&times;</button>
        </div>

        <!-- 帖子信息区 -->
        <div class="detail-post" v-if="currentPost">
          <div class="detail-meta">
            <span class="detail-author">👨‍🎓 {{ currentPost.nickname || '匿名' }}</span>
            <span class="post-tag">{{ getTag(currentPost.categoryId) }}</span>
            <span class="detail-time">{{ formatTime(currentPost.createTime) }}</span>
          </div>
          <div class="detail-content">{{ currentPost.content }}</div>
          <div class="detail-actions">
            <button
              class="stat-btn"
              :class="{ liked: likedPostIds.has(currentPost.id) }"
              @click="toggleLike(currentPost)"
            >👍 {{ currentPost.likeCount || 0 }}</button>
            <span class="stat-info">💬 {{ commentList.length }} 条评论</span>
          </div>
        </div>

        <!-- 评论区分隔线 -->
        <div class="comment-divider">
          <span>评论 ({{ commentList.length }})</span>
        </div>

        <!-- 评论列表（可滚动） -->
        <div class="comment-list">
          <div v-if="commentLoading" class="empty-comment">加载评论中...</div>
          <div v-else-if="commentList.length === 0" class="empty-comment">暂无评论，快来抢沙发吧！</div>

          <div class="comment-item" v-for="comment in commentList" :key="comment.id">
            <div class="comment-avatar">{{ (comment.nickname || '?')[0] }}</div>
            <div class="comment-main">
              <div class="comment-info">
                <span class="comment-name">{{ comment.nickname || '匿名' }}</span>
                <span class="comment-time">{{ formatTime(comment.createTime) }}</span>
              </div>
              <div class="comment-text">{{ comment.content }}</div>
            </div>
            <button
              v-if="comment.userId === loginUserId"
              class="comment-delete"
              @click="deleteComment(comment)"
              title="删除"
            >&times;</button>
          </div>
        </div>

        <!-- 评论输入框（固定在底部） -->
        <div class="publish-comment" v-if="currentPost">
          <div class="comment-input-row">
            <textarea
              ref="commentInputRef"
              v-model="commentContent"
              placeholder="写下你的评论...（Ctrl+Enter 发送）"
              class="comment-input"
              @keyup.ctrl.enter="submitComment"
              rows="2"
            ></textarea>
            <button
              class="comment-submit-btn"
              @click="submitComment"
              :disabled="!commentContent.trim() || submitting"
            >{{ submitting ? '发送中...' : '发送' }}</button>
          </div>
        </div>
      </div>
    </div>

    <!-- 轻提示 -->
    <transition name="toast-fade">
      <div v-if="toastVisible" class="toast-tip">{{ toastMsg }}</div>
    </transition>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, nextTick } from 'vue'
import NavBar from '../../components/NavBar.vue'
import FootBar from '../../components/FootBar.vue'
import api from '@/api'


const loginUserId = ref(Number(localStorage.getItem('userId')) || null)

const showPublishModal = ref(false)
const showDetailModal = ref(false)
const posts = ref([])
const currentPost = ref(null)
const commentList = ref([])
const commentContent = ref('')
const commentInputRef = ref(null)
const loading = ref(false)
const commentLoading = ref(false)
const submitting = ref(false)
const activeCategory = ref('')

const likedPostIds = ref(new Set())

// 轻提示
const toastMsg = ref('')
const toastVisible = ref(false)
let toastTimer = null
const showToast = (msg) => {
  toastMsg.value = msg
  toastVisible.value = true
  if (toastTimer) clearTimeout(toastTimer)
  toastTimer = setTimeout(() => {
    toastVisible.value = false
  }, 1500)
}

const categories = [
  { id: 1, name: '学习交流' },
  { id: 2, name: '生活分享' },
  { id: 3, name: '求助问答' },
  { id: 4, name: '活动通知' },
  { id: 5, name: '其他' }
]

const postForm = ref({ title: '', categoryId: '', content: '' })

const filteredPosts = computed(() => {
  if (!activeCategory.value) return posts.value
  return posts.value.filter(p => String(p.categoryId) === activeCategory.value)
})

onMounted(() => {
  getPostList()
  loadMyLikes()
})

const loadMyLikes = async () => {
  try {
    const res = await api.get('/forum/my-likes')
    if (res.data.code === 200 && res.data.data) {
      likedPostIds.value = new Set(res.data.data.map(Number))
    }
  } catch (e) { /* ignore */ }
}

const getPostList = async () => {
  loading.value = true
  try {
    const res = await api.get('/forum/list')
    posts.value = res.data.data || []
  } catch (err) {
    posts.value = []
  } finally {
    loading.value = false
  }
}

const submitPost = async () => {
  if (!postForm.value.title || !postForm.value.categoryId || !postForm.value.content) {
    alert('请填写完整信息'); return
  }
  try {
    const res = await api.post('/forum/publish', postForm.value)
    if (res.data.code === 200) {
      alert('发布成功！')
      showPublishModal.value = false
      postForm.value = { title: '', categoryId: '', content: '' }
      getPostList()
    } else {
      alert(res.data.msg || '发布失败')
    }
  } catch (err) {
    alert('发布失败：' + (err.response?.data?.msg || '网络错误'))
  }
}

const openPostDetail = async (post) => {
  currentPost.value = { ...post }
  showDetailModal.value = true
  await getCommentList(post.id)
  nextTick(() => {
    if (commentInputRef.value) commentInputRef.value.focus()
  })
}

const getCommentList = async (postId) => {
  commentLoading.value = true
  try {
    const res = await api.get(`/forum/comments/${postId}`)
    commentList.value = res.data.data || []
  } catch (err) {
    commentList.value = []
  } finally {
    commentLoading.value = false
  }
}

const submitComment = async () => {
  const text = commentContent.value.trim()
  if (!text || !currentPost.value || submitting.value) return
  submitting.value = true
  try {
    const res = await api.post('/forum/comment', {
      postId: currentPost.value.id,
      content: text
    })
    if (res.data.code === 200) {
      commentContent.value = ''
      await getCommentList(currentPost.value.id)
      currentPost.value.commentCount = (currentPost.value.commentCount || 0) + 1
      const p = posts.value.find(item => item.id === currentPost.value.id)
      if (p) p.commentCount = (p.commentCount || 0) + 1
    } else {
      alert(res.data.msg || '评论失败')
    }
  } catch (err) {
    alert('评论失败：' + (err.response?.data?.msg || '网络错误'))
  } finally {
    submitting.value = false
  }
}

const deleteComment = async (comment) => {
  if (!confirm('确定删除这条评论吗？')) return
  try {
    const res = await api.delete(`/forum/comment/${comment.id}`)
    if (res.data.code === 200) {
      commentList.value = commentList.value.filter(c => c.id !== comment.id)
      currentPost.value.commentCount = Math.max(0, (currentPost.value.commentCount || 0) - 1)
      const p = posts.value.find(item => item.id === currentPost.value.id)
      if (p) p.commentCount = Math.max(0, (p.commentCount || 0) - 1)
    } else {
      alert(res.data.msg || '删除失败')
    }
  } catch (err) {
    alert('删除失败：' + (err.response?.data?.msg || '网络错误'))
  }
}

const toggleLike = async (post) => {
  // 判断当前是否已点赞
  const wasLiked = likedPostIds.value.has(post.id)

  // 1. 立即更新UI（乐观更新，提升响应速度）
  if (wasLiked) {
    likedPostIds.value.delete(post.id)
    post.likeCount = Math.max(0, (post.likeCount || 1) - 1)
  } else {
    likedPostIds.value.add(post.id)
    post.likeCount = (post.likeCount || 0) + 1
  }
  likedPostIds.value = new Set(likedPostIds.value)

  // 2. 异步请求后端
  try {
    const res = await api.post(`/forum/like/${post.id}`, {})
    if (res.data.code === 200) {
      const msg = res.data.msg || ''
      // 提示用户操作成功
      if (msg.includes('点赞成功')) {
        showToast('👍 点赞成功')
      } else if (msg.includes('取消点赞')) {
        showToast('已取消点赞')
      }
    } else {
      // 请求失败，回滚UI
      if (wasLiked) {
        likedPostIds.value.add(post.id)
        post.likeCount = (post.likeCount || 0) + 1
      } else {
        likedPostIds.value.delete(post.id)
        post.likeCount = Math.max(0, (post.likeCount || 1) - 1)
      }
      likedPostIds.value = new Set(likedPostIds.value)
      alert('操作失败：' + (res.data.msg || '未知错误'))
    }
  } catch (err) {
    // 网络错误，回滚UI
    if (wasLiked) {
      likedPostIds.value.add(post.id)
      post.likeCount = (post.likeCount || 0) + 1
    } else {
      likedPostIds.value.delete(post.id)
      post.likeCount = Math.max(0, (post.likeCount || 1) - 1)
    }
    likedPostIds.value = new Set(likedPostIds.value)
    alert('操作失败：' + (err.response?.data?.msg || '网络错误'))
  }
}

const getTag = (cid) => {
  const cat = categories.find(c => c.id === Number(cid))
  return cat ? cat.name : '其他'
}

const formatTime = (time) => {
  if (!time) return ''
  return time.replace('T', ' ').substring(0, 16)
}
</script>

<style scoped>
.service-page { 
  min-height: 100vh; 
  background: var(--bg-page); 
  padding-bottom: var(--space-xl); 
}
.container { 
  max-width: 1000px; 
  margin: 0 auto; 
  padding: 0 var(--space-md); 
}

.page-header {
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--accent-gold) 50%, var(--color-primary-light) 100%);
  color: var(--text-white); 
  padding: var(--space-2xl) 0 var(--space-xl); 
  margin-bottom: var(--space-lg); 
  text-align: center; 
  position: relative;
  overflow: hidden;
  border-radius: 0 0 var(--radius-xl) var(--radius-xl);
}
.page-header::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -20%;
  width: 80%;
  height: 100%;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.18) 0%, transparent 60%);
}
.page-header::after {
  content: '';
  position: absolute;
  bottom: -30%;
  left: -10%;
  width: 60%;
  height: 80%;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.12) 0%, transparent 50%);
}
.back-btn {
  position: absolute; 
  left: var(--space-lg); 
  top: var(--space-xl); 
  display: flex; 
  align-items: center; 
  gap: 6px;
  padding: 9px 18px; 
  background: rgba(255,255,255,0.18);
  border: 1px solid rgba(255,255,255,0.25); 
  border-radius: var(--radius-full); 
  color: var(--text-white); 
  cursor: pointer; 
  font-size: 0.875rem;
  backdrop-filter: blur(12px);
  z-index: 1;
  transition: all var(--transition-smooth);
}
.back-btn:hover { 
  background: rgba(255,255,255,0.28); 
  transform: translateX(-4px);
}
.page-title { 
  font-size: 1.875rem; 
  margin: 0 0 10px; 
  font-weight: 600; 
  z-index: 1; 
  position: relative; 
  letter-spacing: 0.04em;
}
.page-subtitle { 
  font-size: 0.9375rem; 
  opacity: 0.9; 
  margin: 0; 
  z-index: 1; 
  position: relative; 
}

.action-section { text-align: center; margin-bottom: var(--space-md); }
.publish-btn {
  padding: 14px 44px; 
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-light) 100%);
  color: var(--text-white); 
  border: none; 
  border-radius: var(--radius-full); 
  font-size: 0.9375rem; 
  font-weight: 600;
  cursor: pointer; 
  box-shadow: 0 4px 18px rgba(255, 107, 53, 0.4); 
  transition: all var(--transition-smooth);
  letter-spacing: 0.06em;
  position: relative;
  overflow: hidden;
}
.publish-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.2), transparent);
  transition: left 0.5s ease;
}
.publish-btn:hover::before { left: 100%; }
.publish-btn:hover { 
  transform: translateY(-3px); 
  box-shadow: 0 8px 24px rgba(255, 107, 53, 0.5); 
}
.publish-btn:active { transform: translateY(-1px); }

/* 分类筛选 */
.filter-bar { 
  display: flex; 
  gap: 10px; 
  margin-bottom: var(--space-lg); 
  flex-wrap: wrap; 
  padding: var(--space-sm);
  background: var(--bg-card);
  backdrop-filter: blur(var(--glass-blur));
  border-radius: var(--radius-lg);
  border: 1px solid var(--border-card);
}
.filter-tag {
  padding: 9px 22px; 
  border-radius: var(--radius-full); 
  font-size: 0.8125rem; 
  cursor: pointer;
  background: var(--bg-white); 
  color: var(--text-secondary); 
  border: 1px solid var(--border-light); 
  transition: all var(--transition-smooth);
}
.filter-tag:hover { 
  color: var(--color-primary); 
  border-color: var(--color-primary-light); 
  background: var(--color-primary-bg);
  transform: translateY(-1px);
}
.filter-tag.active { 
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-light) 100%); 
  color: var(--text-white); 
  border-color: var(--color-primary); 
  box-shadow: 0 4px 14px rgba(255, 107, 53, 0.35);
}

.loading-tip { text-align: center; padding: 80px; color: var(--text-tertiary); }

.posts-section { margin-bottom: var(--space-2xl); }
.section-title { 
  font-size: 1.25rem; 
  margin: 0 0 var(--space-md); 
  color: var(--text-primary); 
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 8px;
}
.section-title::before {
  content: '';
  width: 3px;
  height: 1.25rem;
  background: linear-gradient(180deg, var(--color-primary), var(--accent-gold));
  border-radius: 2px;
}
.post-grid { display: flex; flex-direction: column; gap: var(--space-md); }

.empty-tip {
  text-align: center; 
  padding: 80px var(--space-md); 
  color: var(--text-tertiary); 
  font-size: 0.9375rem;
  background: var(--bg-card); 
  backdrop-filter: blur(var(--glass-blur));
  border-radius: var(--radius-lg);
  border: 1px solid var(--border-card);
}

.post-card {
  background: var(--bg-card); 
  backdrop-filter: blur(var(--glass-blur));
  border-radius: var(--radius-lg); 
  padding: var(--space-lg);
  box-shadow: var(--shadow-card); 
  border: 1px solid var(--border-card);
  cursor: pointer; 
  transition: all var(--transition-smooth);
  overflow: hidden;
  position: relative;
}
.post-card::before {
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
.post-card:hover { 
  box-shadow: var(--shadow-hover); 
  transform: translateY(-4px); 
  border-color: rgba(255, 107, 53, 0.15);
}
.post-card:hover::before { opacity: 1; }

.post-header { 
  display: flex; 
  justify-content: space-between; 
  align-items: center; 
  margin-bottom: var(--space-md); 
}
.post-author { display: flex; align-items: center; gap: var(--space-sm); }
.avatar {
  width: 40px; 
  height: 40px; 
  background: linear-gradient(135deg, var(--color-primary-bg), rgba(243, 156, 18, 0.1));
  border-radius: 50%;
  display: flex; 
  align-items: center; 
  justify-content: center; 
  font-size: 1rem;
  color: var(--color-primary);
  font-weight: 500;
}
.author-info h4 { font-size: 0.9375rem; margin: 0 0 2px; color: var(--text-primary); font-weight: 500; }
.post-time { font-size: 0.75rem; color: var(--text-tertiary); }
.post-tag { 
  font-size: 0.75rem; 
  padding: 5px 14px; 
  background: var(--color-primary-bg); 
  color: var(--color-primary); 
  border-radius: var(--radius-full); 
  border: 1px solid rgba(255, 107, 53, 0.15);
  font-weight: 500;
}
.post-title { 
  font-size: 1.125rem; 
  font-weight: 500; 
  margin: 0 0 var(--space-sm); 
  color: var(--text-primary); 
  line-height: 1.45; 
}
.post-content {
  font-size: 0.875rem; 
  color: var(--text-secondary); 
  line-height: 1.7; 
  margin: 0 0 var(--space-lg);
  display: -webkit-box; 
  -webkit-line-clamp: 3; 
  -webkit-box-orient: vertical; 
  overflow: hidden;
}
.post-footer { 
  display: flex; 
  justify-content: space-between; 
  align-items: center; 
  padding-top: var(--space-md); 
  border-top: 1px solid var(--border-card); 
}
.post-stats { display: flex; gap: var(--space-sm); }

.stat-btn {
  border: none; 
  background: var(--bg-white); 
  padding: 7px 16px; 
  border-radius: var(--radius-full);
  font-size: 0.8125rem; 
  color: var(--text-secondary); 
  cursor: pointer; 
  display: flex; 
  align-items: center; 
  gap: 5px; 
  transition: all var(--transition-smooth);
  border: 1px solid var(--border-light);
}
.stat-btn:hover { 
  background: var(--color-primary-bg); 
  color: var(--color-primary);
  border-color: rgba(255, 107, 53, 0.2);
}
.stat-btn.liked { 
  background: var(--color-primary-bg); 
  color: var(--color-primary); 
  box-shadow: 0 2px 8px rgba(255, 107, 53, 0.18);
  border-color: rgba(255, 107, 53, 0.2);
}

.post-btn { 
  padding: 9px 20px; 
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-light) 100%); 
  color: var(--text-white); 
  border: none; 
  border-radius: var(--radius-full); 
  font-size: 0.8125rem; 
  cursor: pointer; 
  box-shadow: 0 4px 14px rgba(255, 107, 53, 0.3); 
  transition: all var(--transition-smooth);
  font-weight: 500;
  letter-spacing: 0.06em;
}
.post-btn:hover { 
  transform: translateY(-2px); 
  box-shadow: 0 6px 20px rgba(255, 107, 53, 0.4); 
}

/* ===== 弹窗通用 ===== */
.modal-mask {
  position: fixed; 
  top: 0; 
  left: 0; 
  width: 100vw; 
  height: 100vh;
  background: rgba(0,0,0,0.45); 
  display: flex; 
  align-items: center; 
  justify-content: center;
  z-index: 999; 
  backdrop-filter: blur(4px);
}
.modal-content {
  width: 90%; 
  max-width: 680px; 
  background: var(--bg-white); 
  border-radius: var(--radius-xl);
  overflow: hidden; 
  box-shadow: 0 20px 60px rgba(0,0,0,0.2);
  max-height: 90vh; 
  display: flex; 
  flex-direction: column;
  animation: modalIn 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}
@keyframes modalIn {
  from { opacity: 0; transform: scale(0.95) translateY(10px); }
  to { opacity: 1; transform: scale(1) translateY(0); }
}
.detail-modal { max-width: 720px; }
.modal-header {
  padding: var(--space-md); 
  border-bottom: 1px solid var(--border-card);
  display: flex; 
  justify-content: space-between; 
  align-items: center; 
  flex-shrink: 0;
  background: var(--bg-card);
}
.modal-header h3 {
  font-size: 1rem; 
  margin: 0; 
  color: var(--text-primary); 
  flex: 1; 
  padding-right: var(--space-sm);
  white-space: nowrap; 
  overflow: hidden; 
  text-overflow: ellipsis;
  font-weight: 500;
}
.close {
  width: 34px; 
  height: 34px; 
  border-radius: 50%; 
  border: none;
  background: var(--bg-white); 
  font-size: 1rem; 
  color: var(--text-secondary); 
  cursor: pointer;
  display: flex; 
  align-items: center; 
  justify-content: center; 
  flex-shrink: 0;
  transition: all var(--transition-fast);
  border: 1px solid var(--border-light);
}
.close:hover { 
  background: var(--color-primary-bg); 
  color: var(--color-primary);
  border-color: rgba(255, 107, 53, 0.2);
}

/* ===== 发布表单弹窗 ===== */
.modal-body { 
  padding: var(--space-lg); 
  overflow-y: auto; 
  flex: 1; 
}
.form-item { margin-bottom: var(--space-lg); }
.form-item label { 
  display: block; 
  font-size: 0.875rem; 
  margin-bottom: var(--space-sm); 
  color: var(--text-primary); 
  font-weight: 500; 
}
.form-item input, .form-item select, .form-item textarea {
  width: 100%; 
  padding: var(--space-sm) var(--space-md); 
  border: 1px solid var(--border-light); 
  border-radius: var(--radius-md);
  font-size: 0.875rem; 
  box-sizing: border-box; 
  outline: none; 
  transition: all var(--transition-fast);
  background: var(--bg-white);
}
.form-item input:focus, .form-item select:focus, .form-item textarea:focus {
  border-color: var(--color-primary-light); 
  box-shadow: 0 0 0 3px var(--border-focus);
}
.form-item textarea { 
  min-height: 120px; 
  resize: vertical; 
  line-height: 1.6; 
}
.modal-footer { 
  padding: var(--space-md); 
  border-top: 1px solid var(--border-card); 
  display: flex; 
  justify-content: flex-end; 
  gap: var(--space-sm); 
  background: var(--bg-card); 
}
.btn-cancel { 
  padding: 10px 24px; 
  border: 1px solid var(--border-light); 
  background: var(--bg-white); 
  border-radius: var(--radius-md); 
  font-size: 0.875rem; 
  cursor: pointer; 
  color: var(--text-secondary);
  transition: all var(--transition-fast);
}
.btn-cancel:hover { 
  background: var(--color-primary-bg);
  border-color: rgba(255, 107, 53, 0.2);
  color: var(--color-primary);
}
.btn-submit { 
  padding: 10px 28px; 
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-light) 100%); 
  color: var(--text-white); 
  border: none; 
  border-radius: var(--radius-md); 
  font-size: 0.875rem; 
  cursor: pointer;
  font-weight: 500;
  letter-spacing: 0.06em;
  box-shadow: 0 4px 14px rgba(255, 107, 53, 0.3);
  transition: all var(--transition-smooth);
}
.btn-submit:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 107, 53, 0.4);
}

/* ===== 详情弹窗-帖子信息区（可折叠高度） ===== */
.detail-post {
  padding: var(--space-md); 
  border-bottom: 1px solid var(--border-card);
  flex-shrink: 0; 
  max-height: 220px; 
  overflow-y: auto;
}
.detail-meta { 
  display: flex; 
  align-items: center; 
  gap: var(--space-md); 
  margin-bottom: var(--space-sm); 
  flex-wrap: wrap; 
}
.detail-author { 
  font-size: 0.875rem; 
  color: var(--text-primary); 
  font-weight: 500; 
}
.detail-time { font-size: 0.75rem; color: var(--text-tertiary); }
.detail-content {
  font-size: 0.875rem; 
  color: var(--text-secondary); 
  line-height: 1.75; 
  white-space: pre-wrap; 
  margin-bottom: var(--space-sm);
}
.detail-actions {
  display: flex; 
  align-items: center; 
  gap: var(--space-md); 
  padding-top: var(--space-sm); 
  border-top: 1px solid var(--border-card);
}
.stat-info { font-size: 0.8125rem; color: var(--text-tertiary); }

/* ===== 评论分隔线 ===== */
.comment-divider {
  padding: var(--space-sm) var(--space-md); 
  font-size: 0.8125rem; 
  color: var(--text-tertiary); 
  flex-shrink: 0;
  text-align: center; 
  position: relative;
}
.comment-divider::before, .comment-divider::after {
  content: ''; 
  position: absolute; 
  top: 50%; 
  width: 28%; 
  height: 1px; 
  background: var(--border-card);
}
.comment-divider::before { left: var(--space-md); }
.comment-divider::after { right: var(--space-md); }

/* ===== 评论列表（可滚动区域） ===== */
.comment-list { flex: 1; overflow-y: auto; padding: 0 var(--space-md) var(--space-sm); min-height: 0; }

.empty-comment { 
  text-align: center; 
  padding: 60px 0; 
  color: var(--text-tertiary); 
  font-size: 0.875rem; 
}

.comment-item {
  display: flex; 
  gap: var(--space-sm); 
  padding: var(--space-md) 0; 
  border-bottom: 1px solid var(--border-card); 
  align-items: flex-start;
}
.comment-item:last-child { border-bottom: none; }

.comment-avatar {
  width: 36px; 
  height: 36px; 
  background: linear-gradient(135deg, var(--color-primary-bg), rgba(243, 156, 18, 0.1)); 
  color: var(--color-primary);
  border-radius: 50%; 
  display: flex; 
  align-items: center; 
  justify-content: center;
  font-size: 0.875rem; 
  font-weight: 500; 
  flex-shrink: 0;
}
.comment-main { flex: 1; min-width: 0; }
.comment-info { 
  display: flex; 
  justify-content: space-between; 
  margin-bottom: 4px; 
  align-items: center; 
}
.comment-name { font-size: 0.8125rem; font-weight: 500; color: var(--text-primary); }
.comment-time { font-size: 0.6875rem; color: var(--text-tertiary); }
.comment-text { font-size: 0.875rem; color: var(--text-secondary); line-height: 1.65; word-break: break-word; }
.comment-delete {
  background: none; 
  border: none; 
  color: var(--text-tertiary); 
  font-size: 1rem; 
  cursor: pointer;
  padding: 4px 8px; 
  border-radius: var(--radius-xs); 
  flex-shrink: 0; 
  transition: all var(--transition-fast); 
  line-height: 1.4;
}
.comment-delete:hover { 
  color: var(--accent-rose); 
  background: rgba(231, 76, 60, 0.08); 
}

/* ===== 评论输入框（固定底部） ===== */
.publish-comment {
  padding: var(--space-sm) var(--space-md) var(--space-md); 
  border-top: 1px solid var(--border-card); 
  flex-shrink: 0; 
  background: var(--bg-card);
}
.comment-input-row { display: flex; gap: var(--space-sm); align-items: flex-end; }
.comment-input {
  flex: 1; 
  padding: var(--space-sm) var(--space-md); 
  border: 1px solid var(--border-light); 
  border-radius: var(--radius-md);
  font-size: 0.875rem; 
  outline: none; 
  resize: none; 
  font-family: inherit; 
  line-height: 1.6;
  transition: all var(--transition-fast);
  background: var(--bg-white);
}
.comment-input:focus { 
  border-color: var(--color-primary); 
  box-shadow: 0 0 0 3px var(--border-focus); 
}
.comment-submit-btn {
  padding: 11px 24px; 
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-light) 100%); 
  color: var(--text-white); 
  border: none; 
  border-radius: var(--radius-md);
  font-size: 0.8125rem; 
  cursor: pointer; 
  white-space: nowrap; 
  transition: all var(--transition-smooth); 
  flex-shrink: 0;
  box-shadow: 0 4px 14px rgba(255, 107, 53, 0.3);
  font-weight: 500;
  letter-spacing: 0.06em;
}
.comment-submit-btn:hover { 
  background: linear-gradient(135deg, var(--color-primary-light), var(--accent-gold)); 
  transform: translateY(-2px); 
  box-shadow: 0 6px 20px rgba(255, 107, 53, 0.4); 
}
.comment-submit-btn:disabled { 
  background: var(--border-light); 
  cursor: not-allowed; 
  box-shadow: none; 
}

@media (max-width: 768px) {
  .page-title { font-size: 1.375rem; }
  .back-btn { 
    left: var(--space-md); 
    top: var(--space-lg); 
    padding: 7px 14px; 
    font-size: 0.8125rem; 
  }
  .modal-content { width: 95%; border-radius: var(--radius-lg); max-height: 95vh; }
  .detail-post { max-height: 180px; padding: var(--space-sm); }
  .comment-list { padding: 0 var(--space-sm); }
  .publish-comment { padding: var(--space-sm); }
  .filter-bar { gap: 8px; }
  .filter-tag { padding: 7px 16px; font-size: 0.75rem; }
}

/* ===== 轻提示 ===== */
.toast-tip {
  position: fixed;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  background: rgba(0, 0, 0, 0.8);
  color: var(--text-white);
  padding: 14px 28px;
  border-radius: var(--radius-full);
  font-size: 0.875rem;
  z-index: 9999;
  pointer-events: none;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.3);
}

.toast-fade-enter-active,
.toast-fade-leave-active {
  transition: opacity 0.3s, transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.toast-fade-enter-from,
.toast-fade-leave-to {
  opacity: 0;
  transform: translate(-50%, -50%) scale(0.9);
}
</style>