<template>
  <div class="min-h-screen flex items-center justify-center bg-gradient-to-br from-primary-50 to-primary-100">
    <div class="card w-full max-w-md mx-4">
      <div class="text-center mb-8">
        <h1 class="text-3xl font-bold text-gray-900 mb-2">{{ $t('login.title') }}</h1>
        <p class="text-gray-600">{{ $t('login.subtitle') }}</p>
      </div>

      <form @submit.prevent="handleLogin" class="space-y-6">
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-2">
            {{ $t('login.username') }}
          </label>
          <input
            v-model="form.username"
            type="text"
            required
            class="input-field"
            :placeholder="$t('login.usernamePlaceholder')"
          />
        </div>

        <div>
          <label class="block text-sm font-medium text-gray-700 mb-2">
            {{ $t('login.password') }}
          </label>
          <input
            v-model="form.password"
            type="password"
            required
            class="input-field"
            :placeholder="$t('login.passwordPlaceholder')"
          />
        </div>

        <div v-if="authStore.error" class="text-red-600 text-sm text-center">
          {{ authStore.error }}
        </div>

        <button
          type="submit"
          class="btn-primary w-full flex justify-center items-center"
          :disabled="authStore.loading"
        >
          <span v-if="authStore.loading">{{ $t('login.loading') }}</span>
          <span v-else>{{ $t('login.submit') }}</span>
        </button>
      </form>

      <div class="mt-6 text-center text-sm text-gray-500">
        {{ $t('login.defaultCredentials') }}
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const form = reactive({
  username: '',
  password: '',
})

const handleLogin = async () => {
  const success = await authStore.login({
    username: form.username,
    password: form.password,
  })
  
  if (success) {
    router.push('/')
  }
}
</script>
