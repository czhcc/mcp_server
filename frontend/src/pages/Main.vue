<template>
  <div class="min-h-screen bg-gray-50">
    <!-- 顶部导航栏 -->
    <header class="bg-white shadow-sm border-b border-gray-200">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="flex justify-between items-center h-16">
          <div class="flex items-center">
            <h1 class="text-xl font-semibold text-gray-900">
              {{ $t('main.title') }}
            </h1>
          </div>
          <div class="flex items-center space-x-4">
            <!-- 语言切换 -->
            <button
              @click="toggleLocale"
              class="text-sm text-gray-600 hover:text-gray-900 px-3 py-2 rounded-md hover:bg-gray-100"
            >
              {{ currentLocale === 'zh' ? 'EN' : '中文' }}
            </button>
            
            <!-- 用户信息和登出 -->
            <div class="flex items-center space-x-3">
              <span class="text-sm text-gray-600">
                {{ authStore.username }}
              </span>
              <button
                @click="handleLogout"
                class="btn-secondary text-sm"
              >
                {{ $t('main.logout') }}
              </button>
            </div>
          </div>
        </div>
      </div>
    </header>

    <!-- 主内容区 -->
    <main class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <div class="card">
        <div class="text-center py-12">
          <h2 class="text-2xl font-semibold text-gray-900 mb-4">
            {{ $t('main.welcome') }}
          </h2>
          <p class="text-gray-600 mb-8">
            {{ $t('main.description') }}
          </p>
          <div class="inline-flex items-center px-4 py-2 bg-primary-50 text-primary-700 rounded-lg">
            <svg class="w-5 h-5 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path>
            </svg>
            {{ $t('main.emptyState') }}
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const i18n = useI18n()
const authStore = useAuthStore()

const currentLocale = computed(() => i18n.locale.value)

const toggleLocale = () => {
  const newLocale = i18n.locale.value === 'zh' ? 'en' : 'zh'
  i18n.locale.value = newLocale
  localStorage.setItem('locale', newLocale)
}

const handleLogout = () => {
  authStore.logout()
  router.push('/login')
}
</script>
