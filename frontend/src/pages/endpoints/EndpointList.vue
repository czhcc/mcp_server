<template>
  <div>
    <!-- 工具栏 -->
    <div class="flex items-center justify-between mb-6">
      <h2 class="text-xl font-semibold text-gray-900">
        {{ $t('endpoint.title') }}
      </h2>
      <button @click="router.push('/endpoints/create')" class="btn-primary text-sm">
        {{ $t('endpoint.create') }}
      </button>
    </div>

    <!-- 错误提示 -->
    <div v-if="endpointStore.error" class="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg mb-4 text-sm">
      {{ endpointStore.error }}
    </div>

    <!-- 表格 -->
    <div class="card !p-0 overflow-hidden">
      <table class="w-full">
        <thead class="bg-gray-50 border-b border-gray-200">
          <tr>
            <th class="text-left px-6 py-3 text-xs font-semibold text-gray-600 uppercase tracking-wide">
              {{ $t('endpoint.name') }}
            </th>
            <th class="text-left px-6 py-3 text-xs font-semibold text-gray-600 uppercase tracking-wide">
              {{ $t('endpoint.mcpPath') }}
            </th>
            <th class="text-left px-6 py-3 text-xs font-semibold text-gray-600 uppercase tracking-wide">
              {{ $t('endpoint.description') }}
            </th>
            <th class="text-left px-6 py-3 text-xs font-semibold text-gray-600 uppercase tracking-wide">
              {{ $t('endpoint.status') }}
            </th>
            <th class="text-right px-6 py-3 text-xs font-semibold text-gray-600 uppercase tracking-wide">
              {{ $t('endpoint.actions') }}
            </th>
          </tr>
        </thead>
        <tbody class="divide-y divide-gray-200">
          <tr v-if="endpointStore.loading">
            <td colspan="5" class="text-center py-8 text-gray-500">{{ $t('endpoint.loading') }}</td>
          </tr>
          <tr v-else-if="endpointStore.endpoints.length === 0">
            <td colspan="5" class="text-center py-12 text-gray-500">{{ $t('endpoint.empty') }}</td>
          </tr>
          <tr
            v-for="ep in endpointStore.endpoints"
            :key="ep.id"
            class="hover:bg-gray-50 transition-colors"
          >
            <td class="px-6 py-4 text-sm font-medium text-gray-900">{{ ep.name }}</td>
            <td class="px-6 py-4">
              <span class="text-sm text-gray-600 font-mono">/mcp{{ ep.path }}</span>
            </td>
            <td class="px-6 py-4 text-sm text-gray-600">{{ ep.description || '-' }}</td>
            <td class="px-6 py-4">
              <span
                class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium"
                :class="statusClass(ep.status)"
              >
                {{ $t(`endpoint.status_${ep.status.toLowerCase()}`) }}
              </span>
            </td>
            <td class="px-6 py-4 text-right space-x-2">
              <button
                v-if="ep.status !== 'PUBLISHED'"
                @click="handlePublish(ep.id)"
                class="text-primary-600 hover:text-primary-700 text-sm font-medium"
              >
                {{ $t('endpoint.publish') }}
              </button>
              <button
                v-if="ep.status === 'PUBLISHED'"
                @click="handleStop(ep.id)"
                class="text-amber-600 hover:text-amber-700 text-sm font-medium"
              >
                {{ $t('endpoint.stop') }}
              </button>
              <button
                v-if="ep.status === 'PUBLISHED'"
                @click="handleTest(ep.id)"
                class="text-blue-600 hover:text-blue-700 text-sm font-medium"
              >
                {{ $t('endpoint.test') }}
              </button>
              <button
                @click="router.push(`/endpoints/${ep.id}/edit`)"
                class="text-gray-600 hover:text-gray-900 text-sm font-medium"
              >
                {{ $t('endpoint.edit') }}
              </button>
              <button
                @click="handleDelete(ep.id)"
                class="text-red-600 hover:text-red-700 text-sm font-medium"
              >
                {{ $t('endpoint.delete') }}
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 测试弹窗 -->
    <div v-if="showTestModal" class="fixed inset-0 z-50 flex items-center justify-center">
      <div class="fixed inset-0 bg-black/50" @click="showTestModal = false"></div>
      <div class="relative bg-white rounded-lg shadow-xl max-w-2xl w-full mx-4 max-h-[80vh] flex flex-col">
        <!-- 弹窗头部 -->
        <div class="flex items-center justify-between px-6 py-4 border-b border-gray-200">
          <h3 class="text-lg font-semibold text-gray-900">{{ $t('endpoint.testResult') }}</h3>
          <button @click="showTestModal = false" class="text-gray-400 hover:text-gray-600">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path>
            </svg>
          </button>
        </div>

        <!-- 弹窗内容 -->
        <div class="px-6 py-4 overflow-auto flex-1">
          <!-- 加载中 -->
          <div v-if="testLoading" class="text-center py-8 text-gray-500">
            {{ $t('endpoint.testing') }}
          </div>

          <!-- 失败 -->
          <div v-else-if="testResult && !testResult.success" class="text-center py-8">
            <div class="text-red-500 mb-2">
              <svg class="w-12 h-12 mx-auto" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path>
              </svg>
            </div>
            <p class="text-sm text-gray-600 mb-1">{{ $t('endpoint.testFailed') }}</p>
            <p class="text-xs text-gray-500 font-mono">{{ testResult.errorMessage }}</p>
          </div>

          <!-- 成功 -->
          <div v-else-if="testResult && testResult.success">
            <div class="mb-4 text-sm text-gray-600">
              <span class="font-medium">{{ $t('endpoint.mcpUrl') }}:</span>
              <code class="ml-1 bg-gray-100 px-2 py-0.5 rounded text-xs">{{ testResult.mcpUrl }}</code>
            </div>
            <div class="mb-3 text-sm font-medium text-gray-700">
              {{ $t('endpoint.foundTools', { count: testResult.tools.length }) }}
            </div>

            <div v-if="testResult.tools.length === 0" class="text-center py-6 text-gray-500 text-sm">
              {{ $t('endpoint.noTools') }}
            </div>

            <div v-else class="space-y-3">
              <div
                v-for="tool in testResult.tools"
                :key="tool.name"
                class="border border-gray-200 rounded-lg p-4"
              >
                <div class="flex items-center gap-2 mb-1">
                  <svg class="w-4 h-4 text-primary-600 flex-shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 10V3L4 14h7v7l9-11h-7z"></path>
                  </svg>
                  <span class="font-medium text-gray-900 text-sm">{{ tool.name }}</span>
                </div>
                <p class="text-sm text-gray-600 ml-6">{{ tool.description || '-' }}</p>
              </div>
            </div>
          </div>
        </div>

        <!-- 弹窗底部 -->
        <div class="px-6 py-3 border-t border-gray-200 flex justify-end">
          <button @click="showTestModal = false" class="btn-secondary text-sm">
            {{ $t('endpoint.close') }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useEndpointStore } from '@/stores/endpoint'
import type { EndpointStatus, EndpointTestResult } from '@/types'

const router = useRouter()
const endpointStore = useEndpointStore()

const showTestModal = ref(false)
const testLoading = ref(false)
const testResult = ref<EndpointTestResult | null>(null)

const statusClass = (status: EndpointStatus): string => {
  const classes: Record<EndpointStatus, string> = {
    DRAFT: 'bg-gray-100 text-gray-700',
    PUBLISHED: 'bg-green-100 text-green-700',
    STOPPED: 'bg-amber-100 text-amber-700',
  }
  return classes[status] || classes.DRAFT
}

const handlePublish = async (id: number) => {
  await endpointStore.publish(id)
}

const handleStop = async (id: number) => {
  await endpointStore.stop(id)
}

const handleDelete = async (id: number) => {
  if (confirm('确认删除此端点？')) {
    await endpointStore.remove(id)
  }
}

const handleTest = async (id: number) => {
  showTestModal.value = true
  testLoading.value = true
  testResult.value = null
  try {
    testResult.value = await endpointStore.test(id)
  } finally {
    testLoading.value = false
  }
}

onMounted(() => {
  endpointStore.fetchAll()
})
</script>
