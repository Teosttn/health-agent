import { createRouter, createWebHistory } from 'vue-router'

const isMobile = () => window.innerWidth < 768

const routes = [
  { path: '/login', component: () => import('../views/Login.vue'), meta: { public: true } },
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    children: [
      { path: '', component: () => import('../views/Home.vue') },
      { path: 'profile', component: () => import('../views/HealthProfile.vue') },
      { path: 'vitals', component: () => import('../views/VitalSigns.vue') },
      { path: 'knowledge', component: () => import('../views/Knowledge.vue') },
      { path: 'consultation', component: () => import('../views/Consultation.vue') }
    ]
  },
  {
    path: '/m',
    component: () => import('../views/MobileLayout.vue'),
    meta: { mobile: true },
    children: [
      { path: '', component: () => import('../views/MobileHome.vue') },
      { path: 'vitals', component: () => import('../views/MobileVitals.vue') },
      { path: 'consultation', component: () => import('../views/MobileConsultation.vue') },
      { path: 'profile', component: () => import('../views/MobileProfile.vue') },
    ]
  },
  { path: '/admin', component: () => import('../views/Admin.vue'), meta: { admin: true } }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const role = localStorage.getItem('role')
  if (to.meta.public) return next()
  if (!token) return next('/login')
  if (to.meta.admin && role !== 'admin') return next('/')
  // auto redirect to mobile on small screens
  if (isMobile() && !to.meta.mobile && to.path !== '/login' && !to.meta.admin) {
    const mobileMap = { '/': '/m', '/profile': '/m/profile', '/vitals': '/m/vitals', '/consultation': '/m/consultation' }
    const dest = mobileMap[to.path] || '/m'
    if (dest !== to.path) return next(dest)
  }
  next()
})

export default router
