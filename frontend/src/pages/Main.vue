<template>
  <div class="min-h-screen bg-gray-50 flex">
    <!-- 侧边栏 -->
    <aside
      class="bg-white border-r border-gray-200 transition-all duration-200 flex flex-col z-20"
      :class="collapsed ? 'w-16' : 'w-60'"
    >
      <!-- 菜单区域 -->
      <nav class="flex-1 py-4 px-2">
        <div v-if="!collapsed" class="px-3 py-2 mb-2">
          <p class="text-xs font-medium text-gray-400 uppercase tracking-wide">
            {{ $t('main.menu') }}
          </p>
        </div>

        <router-link
          v-for="item in menuItems"
          :key="item.path"
          :to="item.path"
          class="flex items-center gap-3 h-10 px-3 rounded-md transition-colors duration-150 mb-1"
          :class="isActive(item.path)
            ? 'bg-primary-600 text-white'
            : 'text-gray-600 hover:bg-gray-100'"
        >
          <span class="w-5 h-5 flex-shrink-0" v-html="item.icon"></span>
          <span v-if="!collapsed" class="text-sm">{{ $t(item.label) }}</span>
        </router-link>
      </nav>

      <!-- 折叠按钮 -->
      <div class="border-t border-gray-200 p-2">
        <button
          @click="toggleSidebar"
          class="flex items-center justify-center w-full h-9 rounded-md text-gray-500 hover:bg-gray-100 transition-colors"
        >
          <svg class="w-5 h-5 transition-transform duration-200" :class="collapsed ? 'rotate-180' : ''" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 19l-7-7 7-7m8 14l-7-7 7-7"></path>
          </svg>
        </button>
      </div>
    </aside>

    <!-- 右侧区域 -->
    <div class="flex-1 flex flex-col min-w-0">
      <!-- 顶部导航栏 -->
      <header class="bg-white border-b border-gray-200 h-14 flex items-center justify-between px-6 sticky top-0 z-30">
        <h1 class="text-lg font-semibold text-gray-900">
          {{ $t('main.title') }}
        </h1>
        <div class="flex items-center gap-3">
          <button
            @click="toggleLocale"
            class="text-sm text-gray-600 hover:text-gray-900 px-3 py-2 rounded-md hover:bg-gray-100 transition-colors"
          >
            {{ currentLocale === 'zh' ? 'EN' : '中文' }}
          </button>
          <span class="text-sm text-gray-600">{{ authStore.username }}</span>
          <button @click="handleLogout" class="btn-secondary text-sm">
            {{ $t('main.logout') }}
          </button>
        </div>
      </header>

      <!-- 主内容区 -->
      <main class="flex-1 p-6 overflow-auto">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const route = useRoute()
const i18n = useI18n()
const authStore = useAuthStore()

const collapsed = ref(false)

const menuItems = [
  {
    path: '/',
    label: 'main.dashboard',
    icon: '<svg fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6"></path></svg>',
  },
  {
    path: '/endpoints',
    label: 'main.endpoints',
    icon: '<svg fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 10V3L4 14h7v7l9-11h-7z"></path></svg>',
  },
  {
    path: '/tools',
    label: 'main.tools',
    icon: '<svg fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11.42 15.17L17.25 21A2.652 2.652 0 0021 17.25l-5.877-5.877M11.42 15.17l2.496-3.03c.317-.384.74-.626 1.208-.766M11.42 15.17l-4.655 5.653a2.548 2.548 0 11-3.586-3.586l6.837-5.63m5.108-.233c.55-.164 1.163-.188 1.743-.14a4.5 4.5 0 004.486-6.336l-3.276 3.277a3.004 3.004 0 01-2.25-2.25l3.276-3.276a4.5 4.5 0 00-6.336 4.486c.091 1.076-.071 2.264-.904 2.95l-.102.085m-1.745 1.437L5.909 7.5H4.5L2.25 3.75l1.5-1.5L7.5 4.5v1.409l4.26 4.26m-1.745 1.437l1.745-1.437m6.615 8.206L15.75 15.75M4.867 19.125h.008v.008h-.008v-.008z"></path></svg>',
  },
  {
    path: '/logs',
    label: 'main.logs',
    icon: '<svg fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 17v-2m3 2v-4m3 4v-6m2 10H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"></path></svg>',
  },
  {
    path: '/api-keys',
    label: 'main.apiKeys',
    icon: '<svg fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 7a2 2 0 012 2m4 0a6 6 0 01-7.743 5.743L11 17H9v2H7v2H4a1 1 0 01-1-1v-2.586a1 1 0 01.293-.707l5.964-5.964A6 6 0 1121 9z"></path></svg>',
  },
  {
    path: '/datasources',
    label: 'main.datasources',
    icon: '<svg fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 7v10c0 2.21 3.582 4 8 4s8-1.79 8-4V7M4 7c0 2.21 3.582 4 8 4s8-1.79 8-4M4 7c0-2.21 3.582-4 8-4s8 1.79 8 4m0 5c0 2.21-3.582 4-8 4s-8-1.79-8-4"></path></svg>',
  },
]

const currentLocale = computed(() => i18n.locale.value)

const isActive = (path: string) => {
  if (path === '/') return route.path === '/'
  return route.path.startsWith(path)
}

const toggleSidebar = () => {
  collapsed.value = !collapsed.value
  localStorage.setItem('app:sidebar-collapsed', String(collapsed.value))
}

const toggleLocale = () => {
  const newLocale = i18n.locale.value === 'zh' ? 'en' : 'zh'
  i18n.locale.value = newLocale
  localStorage.setItem('locale', newLocale)
}

const handleLogout = () => {
  authStore.logout()
  router.push('/login')
}

onMounted(() => {
  const saved = localStorage.getItem('app:sidebar-collapsed')
  if (saved) collapsed.value = saved === 'true'
})
</script>
