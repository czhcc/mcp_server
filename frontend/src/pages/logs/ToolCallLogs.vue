<template>
  <div>
    <div class="flex items-center justify-between mb-6">
      <h2 class="text-xl font-semibold text-gray-900">
        {{ $t('log.title') }}
      </h2>
    </div>

    <div class="card mb-4">
      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">{{ $t('log.endpoint') }}</label>
          <select v-model="filter.endpointId" class="input-field">
            <option :value="null">{{ $t('log.allEndpoints') }}</option>
            <option v-for="ep in endpointStore.endpoints" :key="ep.id" :value="ep.id">
              {{ ep.name }}
            </option>
          </select>
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">{{ $t('log.toolName') }}</label>
          <select
            v-model="filter.toolName"
            :disabled="filter.endpointId === null"
            class="input-field disabled:bg-gray-100 disabled:cursor-not-allowed"
          >
            <option value="">{{ $t('log.allTools') }}</option>
            <option v-for="tool in toolStore.tools" :key="tool.id" :value="tool.name">
              {{ tool.name }}
            </option>
          </select>
          <p v-if="filter.endpointId === null" class="text-xs text-gray-400 mt-1">
            {{ $t('log.selectEndpointFirst') }}
          </p>
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">{{ $t('log.status') }}</label>
          <select v-model="filter.success" class="input-field">
            <option :value="null">{{ $t('log.allStatus') }}</option>
            <option :value="true">{{ $t('log.status_success') }}</option>
            <option :value="false">{{ $t('log.status_failure') }}</option>
          </select>
        </div>
        <div class="flex items-end gap-2">
          <button @click="handleSearch" class="btn-primary text-sm flex-1">{{ $t('log.search') }}</button>
          <button @click="handleReset" class="btn-secondary text-sm flex-1">{{ $t('log.reset') }}</button>
        </div>
      </div>
      <div class="grid grid-cols-1 md:grid-cols-2 gap-4 mt-3">
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">{{ $t('log.startTime') }}</label>
          <input v-model="filter.startTime" type="datetime-local" class="input-field" />
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">{{ $t('log.endTime') }}</label>
          <input v-model="filter.endTime" type="datetime-local" class="input-field" />
        </div>
      </div>
    </div>

    <div class="card !p-0 overflow-hidden">
      <table class="w-full">
        <thead class="bg-gray-50 border-b border-gray-200">
          <tr>
            <th class="text-left px-6 py-3 text-xs font-semibold text-gray-600 uppercase tracking-wide">{{ $t('log.time') }}</th>
            <th class="text-left px-6 py-3 text-xs font-semibold text-gray-600 uppercase tracking-wide">{{ $t('log.endpoint') }}</th>
            <th class="text-left px-6 py-3 text-xs font-semibold text-gray-600 uppercase tracking-wide">{{ $t('log.toolName') }}</th>
            <th class="text-left px-6 py-3 text-xs font-semibold text-gray-600 uppercase tracking-wide">{{ $t('log.status') }}</th>
            <th class="text-left px-6 py-3 text-xs font-semibold text-gray-600 uppercase tracking-wide">{{ $t('log.duration') }}</th>
            <th class="text-right px-6 py-3 text-xs font-semibold text-gray-600 uppercase tracking-wide">{{ $t('tool.actions') }}</th>
          </tr>
        </thead>
        <tbody class="divide-y divide-gray-200">
          <tr v-if="loading">
            <td colspan="6" class="text-center py-8 text-gray-500">{{ $t('log.loading') }}</td>
          </tr>
          <tr v-else-if="logs.length === 0">
            <td colspan="6" class="text-center py-12 text-gray-500">{{ $t('log.empty') }}</td>
          </tr>
          <tr
            v-for="log in logs"
            :key="log.id"
            class="hover:bg-gray-50 transition-colors"
          >
            <td class="px-6 py-4 text-sm text-gray-600 whitespace-nowrap">{{ log.createdAt }}</td>
            <td class="px-6 py-4 text-sm text-gray-600">{{ log.endpointName || '-' }}</td>
            <td class="px-6 py-4 text-sm font-medium text-gray-900">{{ log.toolName }}</td>
            <td class="px-6 py-4">
              <span
                class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium"
                :class="log.success ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'"
              >
                {{ log.success ? $t('log.status_success') : $t('log.status_failure') }}
              </span>
            </td>
            <td class="px-6 py-4 text-sm text-gray-600">{{ log.durationMs != null ? log.durationMs + 'ms' : '-' }}</td>
            <td class="px-6 py-4 text-right">
              <button @click="openDetail(log)" class="text-purple-600 hover:text-purple-700 text-sm font-medium">
                {{ $t('log.viewDetail') }}
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div v-if="totalPages > 0" class="flex items-center justify-between mt-4">
      <p class="text-sm text-gray-600">共 {{ totalElements }} 条记录</p>
      <div class="flex items-center gap-2">
        <button
          @click="changePage(filter.page - 1)"
          :disabled="filter.page === 0"
          class="btn-secondary text-sm disabled:opacity-50 disabled:cursor-not-allowed"
        >
          上一页
        </button>
        <span class="text-sm text-gray-600">{{ filter.page + 1 }} / {{ totalPages }}</span>
        <button
          @click="changePage(filter.page + 1)"
          :disabled="filter.page >= totalPages - 1"
          class="btn-secondary text-sm disabled:opacity-50 disabled:cursor-not-allowed"
        >
          下一页
        </button>
      </div>
    </div>

    <div v-if="showDetailModal" class="fixed inset-0 z-50 flex items-center justify-center">
      <div class="fixed inset-0 bg-black/50" @click="showDetailModal = false"></div>
      <div class="relative bg-white rounded-lg shadow-xl max-w-3xl w-full mx-4 max-h-[90vh] flex flex-col">
        <div class="flex items-center justify-between px-6 py-4 border-b border-gray-200">
          <h3 class="text-lg font-semibold text-gray-900">{{ $t('log.detailTitle') }}</h3>
          <button @click="showDetailModal = false" class="text-gray-400 hover:text-gray-600">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path>
            </svg>
          </button>
        </div>
        <div class="px-6 py-4 overflow-auto flex-1">
          <div v-if="detailLog" class="space-y-4">
            <div class="grid grid-cols-2 gap-4">
              <div>
                <label class="block text-xs font-medium text-gray-500 mb-1">{{ $t('log.time') }}</label>
                <p class="text-sm text-gray-900">{{ detailLog.createdAt }}</p>
              </div>
              <div>
                <label class="block text-xs font-medium text-gray-500 mb-1">{{ $t('log.status') }}</label>
                <span
                  class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium"
                  :class="detailLog.success ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'"
                >
                  {{ detailLog.success ? $t('log.status_success') : $t('log.status_failure') }}
                </span>
              </div>
              <div>
                <label class="block text-xs font-medium text-gray-500 mb-1">{{ $t('log.endpointName') }}</label>
                <p class="text-sm text-gray-900">{{ detailLog.endpointName || '-' }}</p>
              </div>
              <div>
                <label class="block text-xs font-medium text-gray-500 mb-1">{{ $t('log.endpointPath') }}</label>
                <p class="text-sm text-gray-900">{{ detailLog.endpointPath || '-' }}</p>
              </div>
              <div>
                <label class="block text-xs font-medium text-gray-500 mb-1">{{ $t('log.toolName') }}</label>
                <p class="text-sm text-gray-900">{{ detailLog.toolName }}</p>
              </div>
              <div>
                <label class="block text-xs font-medium text-gray-500 mb-1">{{ $t('log.duration') }}</label>
                <p class="text-sm text-gray-900">{{ detailLog.durationMs != null ? detailLog.durationMs + 'ms' : '-' }}</p>
              </div>
            </div>

            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">{{ $t('log.arguments') }}</label>
              <pre class="p-3 bg-gray-50 rounded-lg text-sm overflow-auto max-h-48 font-mono">{{ formatJsonStr(detailLog.inputArguments) }}</pre>
            </div>

            <div v-if="detailLog.metaContent">
              <label class="block text-sm font-medium text-gray-700 mb-1">{{ $t('log.metaContent') }}</label>
              <pre class="p-3 bg-blue-50 rounded-lg text-sm overflow-auto max-h-48 font-mono">{{ formatJsonStr(detailLog.metaContent) }}</pre>
            </div>

            <div v-if="detailLog.errorMessage">
              <label class="block text-sm font-medium text-gray-700 mb-1">{{ $t('log.errorMessage') }}</label>
              <pre class="p-3 bg-red-50 rounded-lg text-sm overflow-auto max-h-48 font-mono text-red-700">{{ detailLog.errorMessage }}</pre>
            </div>

            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">{{ $t('log.result') }}</label>
              <div v-if="detailLog.resultCode || detailLog.resultMessage" class="space-y-2 mb-2">
                <div v-if="detailLog.resultCode" class="text-sm">
                  <span class="text-gray-500">Code:</span>
                  <span class="ml-2 font-mono text-gray-900">{{ detailLog.resultCode }}</span>
                </div>
                <div v-if="detailLog.resultMessage" class="text-sm">
                  <span class="text-gray-500">Message:</span>
                  <span class="ml-2 text-gray-900">{{ detailLog.resultMessage }}</span>
                </div>
              </div>
              <pre v-if="detailLog.resultData" class="p-3 bg-gray-50 rounded-lg text-sm overflow-auto max-h-48 font-mono">{{ formatJsonStr(detailLog.resultData) }}</pre>
            </div>
          </div>
        </div>
        <div class="px-6 py-3 border-t border-gray-200 flex justify-end">
          <button @click="showDetailModal = false" class="btn-secondary text-sm">{{ $t('tool.close') }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, watch, onMounted } from 'vue'
import { useEndpointStore } from '@/stores/endpoint'
import { useToolStore } from '@/stores/tool'
import request from '@/utils/request'
import type { ToolCallLog, PageResult, ApiResponse } from '@/types'

const endpointStore = useEndpointStore()
const toolStore = useToolStore()

const logs = ref<ToolCallLog[]>([])
const loading = ref(false)
const totalElements = ref(0)
const totalPages = ref(0)
const showDetailModal = ref(false)
const detailLog = ref<ToolCallLog | null>(null)

const filter = reactive({
  endpointId: null as number | null,
  toolName: '',
  success: null as boolean | null,
  startTime: '',
  endTime: '',
  page: 0,
  size: 20,
})

watch(() => filter.endpointId, (newId) => {
  filter.toolName = ''
  if (newId !== null) {
    toolStore.fetchByEndpoint(newId)
  }
})

onMounted(() => {
  endpointStore.fetchAll()
  fetchLogs()
})

const fetchLogs = async () => {
  loading.value = true
  try {
    const params: Record<string, string> = {
      page: String(filter.page),
      size: String(filter.size),
    }
    if (filter.endpointId !== null) params.endpointId = String(filter.endpointId)
    if (filter.toolName.trim()) params.toolName = filter.toolName.trim()
    if (filter.success !== null) params.success = String(filter.success)
    if (filter.startTime) params.startTime = toLocalDateTimeIso(filter.startTime)
    if (filter.endTime) params.endTime = toLocalDateTimeIso(filter.endTime)

    const response = await request.get<ApiResponse<PageResult<ToolCallLog>>>('/tool-call-logs', { params })
    if (response.data.code === 200) {
      logs.value = response.data.data.content
      totalElements.value = response.data.data.totalElements
      totalPages.value = response.data.data.totalPages
    }
  } catch {
    logs.value = []
  } finally {
    loading.value = false
  }
}

const toLocalDateTimeIso = (localValue: string): string => {
  const date = new Date(localValue)
  return date.toISOString()
}

const handleSearch = () => {
  filter.page = 0
  fetchLogs()
}

const handleReset = () => {
  filter.endpointId = null
  filter.toolName = ''
  filter.success = null
  filter.startTime = ''
  filter.endTime = ''
  filter.page = 0
  fetchLogs()
}

const changePage = (newPage: number) => {
  if (newPage < 0 || newPage >= totalPages.value) return
  filter.page = newPage
  fetchLogs()
}

const openDetail = (log: ToolCallLog) => {
  detailLog.value = log
  showDetailModal.value = true
}

const formatJsonStr = (str: string | undefined): string => {
  if (!str) return ''
  try {
    return JSON.stringify(JSON.parse(str), null, 2)
  } catch {
    return str
  }
}
</script>
