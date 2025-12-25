import { createRouter, createWebHistory } from 'vue-router'
import Layout from '../layout/Layout.vue'

const routes = [
  {
    path: '/login',
    component: () => import('../views/Login.vue'),
    hidden: true
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/Dashboard.vue'),
        meta: { title: '仪表盘', icon: 'dashboard' }
      },
      {
        path: 'buildings',
        name: 'Buildings',
        component: () => import('../views/BuildingList.vue'),
        meta: { title: '建筑管理', icon: 'building' }
      },
      {
        path: 'devices',
        name: 'Devices',
        component: () => import('../views/DeviceList.vue'),
        meta: { title: '设备管理', icon: 'device' }
      },
      {
        path: 'alarms',
        name: 'Alarms',
        component: () => import('../views/AlarmList.vue'),
        meta: { title: '告警记录', icon: 'alarm' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path === '/login') {
    next()
  } else {
    if (!token) {
      next('/login')
    } else {
      next()
    }
  }
})

export default router
