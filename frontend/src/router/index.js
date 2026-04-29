import { createRouter, createWebHistory } from 'vue-router'
import Layout from '../views/Layout.vue'

const routes = [
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/Dashboard.vue'),
        meta: { title: '首页', icon: 'HomeFilled' }
      },
      {
        path: 'category',
        name: 'Category',
        component: () => import('../views/category/Index.vue'),
        meta: { title: '药品分类', icon: 'Grid' }
      },
      {
        path: 'drug',
        name: 'Drug',
        component: () => import('../views/drug/Index.vue'),
        meta: { title: '药品管理', icon: 'MedicineBox' }
      },
      {
        path: 'inbound',
        name: 'Inbound',
        component: () => import('../views/inbound/Index.vue'),
        meta: { title: '药品入库', icon: 'Download' }
      },
      {
        path: 'outbound',
        name: 'Outbound',
        component: () => import('../views/outbound/Index.vue'),
        meta: { title: '药品出库', icon: 'Upload' }
      },
      {
        path: 'delivery',
        name: 'Delivery',
        component: () => import('../views/delivery/Index.vue'),
        meta: { title: '药品配送', icon: 'Van' }
      },
      {
        path: 'inventory',
        name: 'Inventory',
        component: () => import('../views/inventory/Index.vue'),
        meta: { title: '库存查询', icon: 'FolderOpened' }
      },
      {
        path: 'supplier',
        name: 'Supplier',
        component: () => import('../views/supplier/Index.vue'),
        meta: { title: '供应商管理', icon: 'OfficeBuilding' }
      },
      {
        path: 'warehouse',
        name: 'Warehouse',
        component: () => import('../views/warehouse/Index.vue'),
        meta: { title: '仓库管理', icon: 'OfficeBuilding' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 医院药品管理系统` : '医院药品管理系统'
  next()
})

export default router
