<template>
  <div>
    <div class="flex items-center justify-between mb-6">
      <h2 class="text-xl font-semibold text-gray-900">{{ $t('apiKey.title') }}</h2>
      <button @click="openCreateModal" class="btn-primary text-sm">
        + {{ $t('apiKey.create') }}
      </button>
    </div>

    <Transition name="fade">
      <div v-if="copyTip" class="fixed top-16 right-6 z-50 bg-gray-900 text-white text-sm px-4 py-2 rounded-lg shadow-lg">
        {{ copyTip }}
      </div>
    </Transition>

    <div v-if="errorMsg" class="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg mb-4 text-sm">
      {{ errorMsg }}
    </div>

    <div class="card !p-0 overflow-hidden">
      <table class="w-full">
        <thead class="bg-gray-50 border-b border-gray-200">
          <tr>
            <th class="text-left px-6 py-3 text-xs font-semibold text-gray-600 uppercase tracking-wide">{{ $t('apiKey.name') }}</th>
            <th class="text-left px-6 py-3 text-xs font-semibold text-gray-600 uppercase tracking-wide">{{ $t('apiKey.keyValue') }}</th>
            <th class="text-left px-6 py-3 text-xs font-semibold text-gray-600 uppercase tracking-wide">{{ $t('apiKey.status') }}</th>
            <th class="text-left px-6 py-3 text-xs font-semibold text-gray-600 uppercase tracking-wide">{{ $t('apiKey.endpoints') }}</th>
            <th class="text-left px-6 py-3 text-xs font-semibold text-gray-600 uppercase tracking-wide">{{ $t('apiKey.expiresAt') }}</th>
            <th class="text-right px-6 py-3 text-xs font-semibold text-gray-600 uppercase tracking-wide">{{ $t('apiKey.actions') }}</th>
          </tr>
        </thead>
        <tbody class="divide-y divide-gray-200">
          <tr v-if="loading">
            <td colspan="6" class="text-center py-8 text-gray-500">{{ $t('apiKey.loading') }}</td>
          </tr>
          <tr v-else-if="apiKeys.length === 0">
            <td colspan="6" class="text-center py-12 text-gray-500">{{ $t('apiKey.empty') }}</td>
          </tr>
          <tr v-for="key in apiKeys" :key="key.id" class="hover:bg-gray-50 transition-colors">
            <td class="px-6 py-4">
              <p class="text-sm font-medium text-gray-900">{{ key.name }}</p>
              <p v-if="key.description" class="text-xs text-gray-500 mt-0.5">{{ key.description }}</p>
            </td>
            <td class="px-6 py-4">
              <div class="flex items-center gap-2">
                <code class="text-xs text-gray-600 font-mono bg-gray-100 px-2 py-1 rounded">{{ maskKey(key.apiKey) }}</code>
                <button @click="copyKey(key.apiKey)" class="text-gray-400 hover:text-primary-600" :title="$t('apiKey.copySuccess')">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 16H6a2 2 0 01-2-2V6a2 2 0 012-2h8a2 2 0 012 2v2m-6 12h8a2 2 0 002-2v-8a2 2 0 00-2-2h-8a2 2 0 00-2 2v8a2 2 0 002 2z"></path>
                  </svg>
                </button>
              </div>
            </td>
            <td class="px-6 py-4">
              <span
                class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium"
                :class="keyStatusClass(key)"
              >
                {{ keyStatusText(key) }}
              </span>
            </td>
            <td class="px-6 py-4 text-sm text-gray-600">
              <span v-if="key.endpoints.length === 0" class="text-gray-400">{{ $t('apiKey.noEndpoints') }}</span>
              <div v-else class="flex flex-wrap gap-1">
                <span
                  v-for="ep in key.endpoints"
                  :key="ep.id"
                  class="inline-flex items-center px-2 py-0.5 rounded text-xs bg-blue-50 text-blue-700"
                >
                  {{ ep.name }}
                </span>
              </div>
            </td>
            <td class="px-6 py-4 text-sm text-gray-600 whitespace-nowrap">
              <span v-if="!key.expiresAt" class="text-gray-400">{{ $t('apiKey.noExpiry') }}</span>
              <span v-else>{{ key.expiresAt }}</span>
            </td>
            <td class="px-6 py-4 text-right space-x-2 whitespace-nowrap">
              <button @click="toggleEnabled(key)" class="text-sm font-medium" :class="key.enabled ? 'text-amber-600 hover:text-amber-700' : 'text-green-600 hover:text-green-700'">
                {{ key.enabled ? $t('apiKey.status_disabled') : $t('apiKey.status_active') }}
              </button>
              <button @click="openEditModal(key)" class="text-primary-600 hover:text-primary-700 text-sm font-medium">
                {{ $t('apiKey.edit') }}
              </button>
              <button @click="handleDelete(key)" class="text-red-600 hover:text-red-700 text-sm font-medium">
                {{ $t('apiKey.delete') }}
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 创建/编辑弹窗 -->
    <div v-if="showFormModal" class="fixed inset-0 z-50 flex items-center justify-center">
      <div class="fixed inset-0 bg-black/50" @click="showFormModal = false"></div>
      <div class="relative bg-white rounded-lg shadow-xl max-w-lg w-full mx-4 max-h-[90vh] flex flex-col">
        <div class="flex items-center justify-between px-6 py-4 border-b border-gray-200">
          <h3 class="text-lg font-semibold text-gray-900">
            {{ isEdit ? $t('apiKey.edit') : $t('apiKey.create') }}
          </h3>
          <button @click="showFormModal = false" class="text-gray-400 hover:text-gray-600">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path>
            </svg>
          </button>
        </div>
        <div class="px-6 py-4 overflow-auto flex-1">
          <div class="space-y-4">
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">{{ $t('apiKey.name') }} <span class="text-red-500">*</span></label>
              <input v-model="formData.name" type="text" class="input-field" :placeholder="$t('apiKey.namePlaceholder')" />
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">{{ $t('apiKey.description') }}</label>
              <textarea v-model="formData.description" rows="2" class="input-field" :placeholder="$t('apiKey.descriptionPlaceholder')"></textarea>
            </div>
            <div v-if="isEdit">
              <label class="block text-sm font-medium text-gray-700 mb-1">{{ $t('apiKey.expiresAt') }}</label>
              <input v-model="formData.expiresAt" type="datetime-local" class="input-field" />
              <p class="text-xs text-gray-400 mt-1">{{ $t('apiKey.noExpiry') }}</p>
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-2">{{ $t('apiKey.selectEndpoints') }}</label>
              <div v-if="endpointStore.endpoints.length === 0" class="text-sm text-gray-400 py-2">
                {{ $t('log.empty') }}
              </div>
              <div v-else class="space-y-2 max-h-48 overflow-auto border border-gray-200 rounded-lg p-3">
                <label
                  v-for="ep in endpointStore.endpoints"
                  :key="ep.id"
                  class="flex items-center gap-3 cursor-pointer hover:bg-gray-50 p-1 rounded"
                >
                  <input
                    type="checkbox"
                    :value="ep.id"
                    :checked="formData.endpointIds.includes(ep.id)"
                    @change="toggleEndpoint(ep.id)"
                    class="rounded text-primary-600"
                  />
                  <div class="flex-1">
                    <span class="text-sm font-medium text-gray-900">{{ ep.name }}</span>
                    <span class="ml-2 text-xs text-gray-400">/mcp{{ ep.path }}</span>
                  </div>
                </label>
              </div>
            </div>
          </div>
        </div>
        <div class="px-6 py-3 border-t border-gray-200 flex justify-end gap-3">
          <button @click="showFormModal = false" class="btn-secondary text-sm">{{ $t('apiKey.cancel') }}</button>
          <button @click="handleSave" :disabled="saving || !formData.name.trim()" class="btn-primary text-sm disabled:opacity-50">
            {{ saving ? $t('apiKey.loading') : $t('apiKey.save') }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { useEndpointStore } from '@/stores/endpoint'
import request from '@/utils/request'
import type { ApiKey, ApiKeyCreateRequest, ApiKeyUpdateRequest, ApiResponse } from '@/types'

const { t } = useI18n()
const endpointStore = useEndpointStore()

const apiKeys = ref<ApiKey[]>([])
const loading = ref(false)
const saving = ref(false)
const errorMsg = ref('')
const showFormModal = ref(false)
const isEdit = ref(false)
const editingId = ref<number | null>(null)
const copyTip = ref('')

const formData = reactive({
  name: '',
  description: '',
  expiresAt: '',
  endpointIds: [] as number[],
})

onMounted(() => {
  endpointStore.fetchAll()
  fetchApiKeys()
})

const fetchApiKeys = async () => {
  loading.value = true
  errorMsg.value = ''
  try {
    const response = await request.get<ApiResponse<ApiKey[]>>('/api-keys')
    if (response.data.code === 200) {
      apiKeys.value = response.data.data
    }
  } catch (err: unknown) {
    const axiosErr = err as { response?: { data?: { message?: string } } }
    errorMsg.value = axiosErr.response?.data?.message || '加载失败'
  } finally {
    loading.value = false
  }
}

const openCreateModal = () => {
  isEdit.value = false
  editingId.value = null
  formData.name = ''
  formData.description = ''
  formData.expiresAt = ''
  formData.endpointIds = []
  showFormModal.value = true
}

const openEditModal = (key: ApiKey) => {
  isEdit.value = true
  editingId.value = key.id
  formData.name = key.name
  formData.description = key.description || ''
  formData.expiresAt = key.expiresAt ? key.expiresAt.substring(0, 16) : ''
  formData.endpointIds = key.endpoints.map(e => e.id)
  showFormModal.value = true
}

const toggleEndpoint = (epId: number) => {
  const idx = formData.endpointIds.indexOf(epId)
  if (idx >= 0) {
    formData.endpointIds.splice(idx, 1)
  } else {
    formData.endpointIds.push(epId)
  }
}

const handleSave = async () => {
  if (!formData.name.trim()) return
  saving.value = true
  errorMsg.value = ''
  try {
    if (isEdit.value && editingId.value) {
      const payload: ApiKeyUpdateRequest = {
        name: formData.name,
        description: formData.description || undefined,
        enabled: undefined,
        expiresAt: formData.expiresAt ? new Date(formData.expiresAt).toISOString() : null,
      }
      const response = await request.put<ApiResponse<ApiKey>>(`/api-keys/${editingId.value}`, payload)
      if (response.data.code !== 200) {
        errorMsg.value = response.data.message
        return
      }
      await request.put<ApiResponse<ApiKey>>(`/api-keys/${editingId.value}/endpoints`, {
        endpointIds: formData.endpointIds,
      })
    } else {
      const payload: ApiKeyCreateRequest = {
        name: formData.name,
        description: formData.description || undefined,
        endpointIds: formData.endpointIds,
      }
      const response = await request.post<ApiResponse<ApiKey>>('/api-keys', payload)
      if (response.data.code !== 200) {
        errorMsg.value = response.data.message
        return
      }
    }
    showFormModal.value = false
    await fetchApiKeys()
  } catch (err: unknown) {
    const axiosErr = err as { response?: { data?: { message?: string } } }
    errorMsg.value = axiosErr.response?.data?.message || '保存失败'
  } finally {
    saving.value = false
  }
}

const toggleEnabled = async (key: ApiKey) => {
  errorMsg.value = ''
  try {
    await request.put<ApiResponse<ApiKey>>(`/api-keys/${key.id}`, { enabled: !key.enabled })
    await fetchApiKeys()
  } catch (err: unknown) {
    const axiosErr = err as { response?: { data?: { message?: string } } }
    errorMsg.value = axiosErr.response?.data?.message || '操作失败'
  }
}

const handleDelete = async (key: ApiKey) => {
  if (!confirm(t('apiKey.deleteConfirm', { name: key.name }))) return
  errorMsg.value = ''
  try {
    await request.delete<ApiResponse<void>>(`/api-keys/${key.id}`)
    await fetchApiKeys()
  } catch (err: unknown) {
    const axiosErr = err as { response?: { data?: { message?: string } } }
    errorMsg.value = axiosErr.response?.data?.message || '删除失败'
  }
}

const maskKey = (key: string): string => {
  if (key.length <= 12) return key
  return key.substring(0, 8) + '••••••••' + key.substring(key.length - 4)
}

const copyKey = async (key: string) => {
  try {
    if (navigator.clipboard && window.isSecureContext) {
      await navigator.clipboard.writeText(key)
    } else {
      const textarea = document.createElement('textarea')
      textarea.value = key
      textarea.style.position = 'fixed'
      textarea.style.left = '-9999px'
      document.body.appendChild(textarea)
      textarea.select()
      document.execCommand('copy')
      document.body.removeChild(textarea)
    }
    copyTip.value = t('apiKey.copySuccess')
  } catch {
    copyTip.value = t('apiKey.copyFail')
  }
  setTimeout(() => { copyTip.value = '' }, 2000)
}

const isExpired = (key: ApiKey): boolean => {
  if (!key.expiresAt) return false
  return new Date(key.expiresAt) < new Date()
}

const keyStatusClass = (key: ApiKey): string => {
  if (isExpired(key)) return 'bg-red-100 text-red-700'
  if (key.enabled) return 'bg-green-100 text-green-700'
  return 'bg-gray-100 text-gray-700'
}

const keyStatusText = (key: ApiKey): string => {
  if (isExpired(key)) return t('apiKey.status_expired')
  if (key.enabled) return t('apiKey.status_active')
  return t('apiKey.status_disabled')
}
</script>
