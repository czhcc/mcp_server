<template>
  <div>
    <div class="flex items-center gap-4 mb-6">
      <button
        @click="router.back()"
        class="text-gray-500 hover:text-gray-700 flex items-center gap-1 text-sm"
      >
        <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7"></path>
        </svg>
        {{ $t('endpoint.back') }}
      </button>
      <h2 class="text-xl font-semibold text-gray-900">
        {{ isEdit ? $t('endpoint.edit_title') : $t('endpoint.create_title') }}
      </h2>
    </div>

    <div v-if="error" class="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg mb-4 text-sm">
      {{ error }}
    </div>

    <form @submit.prevent="handleSubmit" class="card max-w-2xl space-y-6">
      <div>
        <label class="block text-sm font-medium text-gray-700 mb-2">
          {{ $t('endpoint.name') }} <span class="text-red-500">*</span>
        </label>
        <input v-model="form.name" type="text" required class="input-field" :placeholder="$t('endpoint.name_placeholder')" />
      </div>

      <div>
        <label class="block text-sm font-medium text-gray-700 mb-2">
          {{ $t('endpoint.path') }} <span class="text-red-500">*</span>
        </label>
        <input
          v-model="form.path"
          type="text"
          required
          pattern="^/[a-zA-Z0-9/_-]+$"
          class="input-field font-mono"
          placeholder="/search"
        />
        <p class="text-xs text-gray-500 mt-1">{{ $t('endpoint.path_hint') }}</p>
      </div>

      <div>
        <label class="block text-sm font-medium text-gray-700 mb-2">
          {{ $t('endpoint.description') }}
        </label>
        <textarea
          v-model="form.description"
          rows="3"
          class="input-field"
          :placeholder="$t('endpoint.description_placeholder')"
        ></textarea>
      </div>

      <div class="flex gap-3 pt-2">
        <button type="submit" class="btn-primary" :disabled="saving">
          {{ saving ? $t('endpoint.saving') : $t('endpoint.save') }}
        </button>
        <button type="button" @click="router.back()" class="btn-secondary">
          {{ $t('endpoint.cancel') }}
        </button>
      </div>
    </form>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useEndpointStore } from '@/stores/endpoint'
import type { EndpointRequest } from '@/types'

const route = useRoute()
const router = useRouter()
const endpointStore = useEndpointStore()

const isEdit = computed(() => !!route.params.id)
const saving = ref(false)
const error = ref<string>('')

const form = reactive<EndpointRequest>({
  name: '',
  path: '',
  description: '',
})

const handleSubmit = async () => {
  saving.value = true
  error.value = ''

  const data: EndpointRequest = {
    name: form.name,
    path: form.path,
    description: form.description || undefined,
  }

  let success: boolean
  if (isEdit.value) {
    success = await endpointStore.update(Number(route.params.id), data)
  } else {
    success = await endpointStore.create(data)
  }

  saving.value = false

  if (success) {
    router.push('/endpoints')
  } else {
    error.value = endpointStore.error || '操作失败'
  }
}

onMounted(async () => {
  if (isEdit.value) {
    await endpointStore.fetchAll()
    const ep = endpointStore.getById(Number(route.params.id))
    if (ep) {
      form.name = ep.name
      form.path = ep.path
      form.description = ep.description || ''
    }
  }
})
</script>
