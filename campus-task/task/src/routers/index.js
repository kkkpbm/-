import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/regis', component: () => import('../views/Regis.vue') },
  { path: '/login', component: () => import('../views/Login.vue') },
  { path: '/forgot-password', component: () => import('../views/ForgotPassword.vue') },
  { path: '/home', component: () => import('../views/Home.vue') },
  { path: '/', redirect: '/welcome' },
  { path: '/welcome', component: () => import('../views/Welcome.vue') },

  { path: '/task-list', component: () => import('../views/TaskList.vue') },
  { path: '/task/detail/:id', component: () => import('../views/TaskDetail.vue') },

  { path: '/my-publish', component: () => import('../views/MyPublish.vue') },
  { path: '/my-collection', component: () => import('../views/MyCollection.vue') },
  {
    path: '/user-center',
    component: () => import('../views/UserCenter.vue')
  },
  {
    path: '/user-notifications',
    component: () => import('../views/UserNotifications.vue')
  },

  { path: '/express-pickup', component: () => import('../views/Modulelists/ExpressPickup.vue') },
  { path: '/campus-run', component: () => import('../views/Modulelists/CampusRun.vue') },
  { path: '/campus-shop', component: () => import('../views/Modulelists/CampusShop.vue') },
  { path: '/campus-takeaway', component: () => import('../views/Modulelists/CampusTakeaway.vue') },
  { path: '/second-hand', component: () => import('../views/Modulelists/SecondHand.vue') },
  { path: '/secondhand/detail/:id', component: () => import('../views/Modulelists/SecondHandDetail.vue') },
  { path: '/secondhand/orders', component: () => import('../views/Modulelists/SecondHandOrders.vue') },
  { path: '/points-shop', component: () => import('../views/Modulelists/PointsShop.vue') },
  { path: '/takeaway/orders', component: () => import('../views/Modulelists/TakeawayOrders.vue') },
  { path: '/campus-forum', component: () => import('../views/Modulelists/CampusForum.vue') },
  { path: '/task-help', component: () => import('../views/Modulelists/TaskHelp.vue') },

  // 管理员审核页面
  {
    path: '/admin-audit',
    component: () => import('../views/admin/AdminAudit.vue'),
    meta: { requiresAdmin: true }
  },
  // 管理员用户管理页面
  {
    path: '/admin-users',
    component: () => import('../views/admin/AdminUsers.vue'),
    meta: { requiresAdmin: true }
  },
  // 管理员任务管理页面
  {
    path: '/admin-tasks',
    component: () => import('../views/admin/AdminTasks.vue'),
    meta: { requiresAdmin: true }
  },
  // 管理员数据统计页面
  {
    path: '/admin-statistics',
    component: () => import('../views/admin/AdminStatistics.vue'),
    meta: { requiresAdmin: true }
  },
  // 管理员消息中心页面
  {
    path: '/admin-notifications',
    component: () => import('../views/admin/AdminNotifications.vue'),
    meta: { requiresAdmin: true }
  },
  // 管理员积分商城管理页面
  {
    path: '/admin-points',
    component: () => import('../views/admin/AdminPoints.vue'),
    meta: { requiresAdmin: true }
  },
  // 管理员外卖管理页面
  {
    path: '/admin-takeaway',
    component: () => import('../views/admin/AdminTakeaway.vue'),
    meta: { requiresAdmin: true }
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes
})


// 路由守卫：管理员权限拦截

router.beforeEach((to, from, next) => {
  // 如果要去的是管理员页面
  if (to.meta.requiresAdmin) {
    // 拿到角色
    const role = localStorage.getItem('userRole')

    // 只有 role == 1 才放行
    if (role == 1) {
      next()
    } else {
      alert('无管理员权限！')
      next('/home') // 退回首页
    }
  } else {
    next() // 其他页面正常放行
  }
})

export default router