import { createRouter, createWebHistory } from 'vue-router'
import Login from '../pages/Login.vue'
import Layout from '../components/Layout.vue'
import OpenCard from '../pages/OpenCard.vue'
import CancelCard from '../pages/CancelCard.vue'
import ChangePackage from '../pages/ChangePackage.vue'
import BroadbandApply from '../pages/BroadbandApply.vue'
import PackageReport from '../pages/PackageReport.vue'
import SalesReport from '../pages/SalesReport.vue'
import FinanceReport from '../pages/FinanceReport.vue'
import EmployeeManagement from '../pages/EmployeeManagement.vue'
import PackageManagement from '../pages/PackageManagement.vue'
import NumberPoolManagement from '../pages/NumberPoolManagement.vue'

import Dashboard from '../pages/Dashboard.vue'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: '/dashboard',
        name: 'Dashboard',
        component: Dashboard
      },
      {
        path: '/open-card',
        name: 'OpenCard',
        component: OpenCard
      },
      {
        path: '/cancel-card',
        name: 'CancelCard',
        component: CancelCard
      },
      {
        path: '/change-package',
        name: 'ChangePackage',
        component: ChangePackage
      },
      {
        path: '/broadband-apply',
        name: 'BroadbandApply',
        component: BroadbandApply
      },
      {
        path: '/package-report',
        name: 'PackageReport',
        component: PackageReport
      },
      {
        path: '/sales-report',
        name: 'SalesReport',
        component: SalesReport
      },
      {
        path: '/finance-report',
        name: 'FinanceReport',
        component: FinanceReport
      },
      {
        path: '/employee-management',
        name: 'EmployeeManagement',
        component: EmployeeManagement
      },
      {
        path: '/package-management',
        name: 'PackageManagement',
        component: PackageManagement
      },
      {
        path: '/number-pool-management',
        name: 'NumberPoolManagement',
        component: NumberPoolManagement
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
    if (token) {
      next('/')
    } else {
      next()
    }
  } else {
    if (token) {
      next()
    } else {
      next('/login')
    }
  }
})

export default router
