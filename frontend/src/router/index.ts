import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import Login from '@/pages/Login.vue'
import Main from '@/pages/Main.vue'
import Dashboard from '@/pages/Dashboard.vue'
import EndpointList from '@/pages/endpoints/EndpointList.vue'
import EndpointForm from '@/pages/endpoints/EndpointForm.vue'
import ToolConfig from '@/pages/tools/ToolConfig.vue'
import ToolCallLogs from '@/pages/logs/ToolCallLogs.vue'
import ApiKeyManagement from '@/pages/apikeys/ApiKeyManagement.vue'
import DataSourceList from '@/pages/datasources/DataSourceList.vue'
import SqlExecutor from '@/pages/datasources/SqlExecutor.vue'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: Login,
    meta: { public: true },
  },
  {
    path: '/',
    component: Main,
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        name: 'Dashboard',
        component: Dashboard,
      },
      {
        path: 'endpoints',
        name: 'EndpointList',
        component: EndpointList,
      },
      {
        path: 'endpoints/create',
        name: 'EndpointCreate',
        component: EndpointForm,
      },
      {
        path: 'endpoints/:id/edit',
        name: 'EndpointEdit',
        component: EndpointForm,
      },
      {
        path: 'tools',
        name: 'ToolConfig',
        component: ToolConfig,
      },
      {
        path: 'logs',
        name: 'ToolCallLogs',
        component: ToolCallLogs,
      },
      {
        path: 'api-keys',
        name: 'ApiKeyManagement',
        component: ApiKeyManagement,
      },
      {
        path: 'datasources',
        name: 'DataSourceList',
        component: DataSourceList,
      },
      {
        path: 'datasources/:id/sql',
        name: 'SqlExecutor',
        component: SqlExecutor,
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/',
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to, _from, next) => {
  const authStore = useAuthStore()

  if (to.meta.requiresAuth && !authStore.isAuthenticated) {
    next('/login')
  } else if (to.meta.public && authStore.isAuthenticated) {
    next('/')
  } else {
    next()
  }
})

export default router
