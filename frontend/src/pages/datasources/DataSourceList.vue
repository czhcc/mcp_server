<template>
  <div>
    <div class="flex items-center justify-between mb-6">
      <h2 class="text-xl font-semibold text-gray-900">{{ $t('datasource.title') }}</h2>
      <button @click="openCreateModal" class="btn-primary text-sm">
        {{ $t('datasource.create') }}
      </button>
    </div>

    <div v-if="dsStore.error" class="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg mb-4 text-sm">
      {{ dsStore.error }}
    </div>

    <div class="card !p-0 overflow-hidden">
      <table class="w-full">
        <thead class="bg-gray-50 border-b border-gray-200">
          <tr>
            <th class="text-left px-6 py-3 text-xs font-semibold text-gray-600 uppercase tracking-wide">{{ $t('datasource.name') }}</th>
            <th class="text-left px-6 py-3 text-xs font-semibold text-gray-600 uppercase tracking-wide">{{ $t('datasource.description') }}</th>
            <th class="text-left px-6 py-3 text-xs font-semibold text-gray-600 uppercase tracking-wide">{{ $t('datasource.host') }}:{{ $t('datasource.port') }}</th>
            <th class="text-left px-6 py-3 text-xs font-semibold text-gray-600 uppercase tracking-wide">{{ $t('datasource.databaseName') }}</th>
            <th class="text-right px-6 py-3 text-xs font-semibold text-gray-600 uppercase tracking-wide">{{ $t('datasource.actions') }}</th>
          </tr>
        </thead>
        <tbody class="divide-y divide-gray-200">
          <tr v-if="dsStore.loading">
            <td colspan="5" class="text-center py-8 text-gray-500">{{ $t('datasource.loading') }}</td>
          </tr>
          <tr v-else-if="dsStore.dataSources.length === 0">
            <td colspan="5" class="text-center py-12 text-gray-500">{{ $t('datasource.empty') }}</td>
          </tr>
          <tr v-for="ds in dsStore.dataSources" :key="ds.id" class="hover:bg-gray-50 transition-colors">
            <td class="px-6 py-4 text-sm font-medium text-gray-900">{{ ds.name }}</td>
            <td class="px-6 py-4 text-sm text-gray-600">{{ ds.description || '-' }}</td>
            <td class="px-6 py-4 text-sm text-gray-600 font-mono">{{ ds.host }}:{{ ds.port }}</td>
            <td class="px-6 py-4 text-sm text-gray-600">{{ ds.databaseName }}</td>
            <td class="px-6 py-4 text-right space-x-2">
              <button @click="openEditModal(ds)" class="text-primary-600 hover:text-primary-700 text-sm font-medium">
                {{ $t('datasource.edit') }}
              </button>
              <button @click="handleTest(ds.id)" class="text-blue-600 hover:text-blue-700 text-sm font-medium">
                {{ $t('datasource.test') }}
              </button>
              <button @click="router.push(`/datasources/${ds.id}/sql`)" class="text-green-600 hover:text-green-700 text-sm font-medium">
                {{ $t('datasource.execute') }}
              </button>
              <button @click="handleDelete(ds)" class="text-red-600 hover:text-red-700 text-sm font-medium">
                {{ $t('datasource.delete') }}
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 表单弹窗 -->
    <div v-if="showFormModal" class="fixed inset-0 z-50 flex items-center justify-center">
      <div class="fixed inset-0 bg-black/50" @click="showFormModal = false"></div>
      <div class="relative bg-white rounded-lg shadow-xl max-w-2xl w-full mx-4 max-h-[90vh] flex flex-col">
        <div class="flex items-center justify-between px-6 py-4 border-b border-gray-200">
          <h3 class="text-lg font-semibold text-gray-900">
            {{ isEdit ? $t('datasource.edit') : $t('datasource.create') }}
          </h3>
          <button @click="showFormModal = false" class="text-gray-400 hover:text-gray-600">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path>
            </svg>
          </button>
        </div>

        <div class="px-6 py-4 overflow-auto flex-1 space-y-4">
          <div class="grid grid-cols-2 gap-4">
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">
                {{ $t('datasource.name') }} <span class="text-red-500">*</span>
              </label>
              <input v-model="formData.name" type="text" class="input-field" :placeholder="$t('datasource.namePlaceholder')" />
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">{{ $t('datasource.description') }}</label>
              <input v-model="formData.description" type="text" class="input-field" :placeholder="$t('datasource.descriptionPlaceholder')" />
            </div>
          </div>

          <div class="grid grid-cols-3 gap-4">
            <div class="col-span-2">
              <label class="block text-sm font-medium text-gray-700 mb-1">
                {{ $t('datasource.host') }} <span class="text-red-500">*</span>
              </label>
              <input v-model="formData.host" type="text" class="input-field" :placeholder="$t('datasource.hostPlaceholder')" />
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">
                {{ $t('datasource.port') }} <span class="text-red-500">*</span>
              </label>
              <input v-model.number="formData.port" type="number" class="input-field" :placeholder="$t('datasource.portPlaceholder')" />
            </div>
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">
              {{ $t('datasource.databaseName') }} <span class="text-red-500">*</span>
            </label>
            <input v-model="formData.databaseName" type="text" class="input-field" :placeholder="$t('datasource.databaseNamePlaceholder')" />
          </div>

          <div class="grid grid-cols-2 gap-4">
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">
                {{ $t('datasource.username') }} <span class="text-red-500">*</span>
              </label>
              <input v-model="formData.username" type="text" class="input-field" :placeholder="$t('datasource.usernamePlaceholder')" />
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">
                {{ $t('datasource.password') }} <span class="text-red-500">*</span>
              </label>
              <input v-model="formData.password" type="password" class="input-field" :placeholder="$t('datasource.passwordPlaceholder')" />
            </div>
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">{{ $t('datasource.jdbcParams') }}</label>
            <input v-model="formData.jdbcParams" type="text" class="input-field" :placeholder="$t('datasource.jdbcParamsPlaceholder')" />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">{{ $t('datasource.driverPath') }}</label>
            <input v-model="formData.driverPath" type="text" class="input-field" :placeholder="$t('datasource.driverPathPlaceholder')" />
          </div>
        </div>

        <div class="px-6 py-3 border-t border-gray-200 flex justify-end gap-3">
          <button @click="showFormModal = false" class="btn-secondary text-sm">{{ $t('datasource.cancel') }}</button>
          <button @click="handleSave" :disabled="saving" class="btn-primary text-sm">
            {{ saving ? $t('datasource.saving') : $t('datasource.save') }}
          </button>
        </div>
      </div>
    </div>

    <!-- 测试弹窗 -->
    <div v-if="showTestModal" class="fixed inset-0 z-50 flex items-center justify-center">
      <div class="fixed inset-0 bg-black/50" @click="showTestModal = false"></div>
      <div class="relative bg-white rounded-lg shadow-xl max-w-lg w-full mx-4 flex flex-col">
        <div class="flex items-center justify-between px-6 py-4 border-b border-gray-200">
          <h3 class="text-lg font-semibold text-gray-900">{{ $t('datasource.testTitle') }}</h3>
          <button @click="showTestModal = false" class="text-gray-400 hover:text-gray-600">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path>
            </svg>
          </button>
        </div>
        <div class="px-6 py-6">
          <div v-if="testLoading" class="text-center py-4 text-gray-500">{{ $t('datasource.testing') }}</div>
          <div v-else-if="testResult">
            <div v-if="testResult.success" class="flex items-center gap-3 text-green-600">
              <svg class="w-8 h-8 flex-shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"></path>
              </svg>
              <div>
                <p class="font-medium">{{ $t('datasource.testSuccess') }}</p>
                <p class="text-sm text-gray-600 mt-1">{{ testResult.message }}</p>
              </div>
            </div>
            <div v-else class="flex items-center gap-3 text-red-600">
              <svg class="w-8 h-8 flex-shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path>
              </svg>
              <div>
                <p class="font-medium">{{ $t('datasource.testFailed') }}</p>
                <p class="text-sm text-gray-600 mt-1">{{ testResult.message }}</p>
              </div>
            </div>
          </div>
        </div>
        <div class="px-6 py-3 border-t border-gray-200 flex justify-end">
          <button @click="showTestModal = false" class="btn-secondary text-sm">{{ $t('datasource.close') }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useDataSourceStore } from '@/stores/datasource'
import type { DataSource, DataSourceRequest, DataSourceTestResult } from '@/types'
import { useI18n } from 'vue-i18n'

const router = useRouter()
const dsStore = useDataSourceStore()
const { t } = useI18n()

const showFormModal = ref(false)
const showTestModal = ref(false)
const isEdit = ref(false)
const saving = ref(false)
const testLoading = ref(false)
const editingId = ref<number | null>(null)
const testResult = ref<DataSourceTestResult | null>(null)

const emptyForm = (): DataSourceRequest => ({
  name: '',
  description: '',
  host: '',
  port: 3306,
  databaseName: '',
  username: '',
  password: '',
  jdbcParams: '',
  driverPath: '',
})

const formData = reactive<DataSourceRequest>(emptyForm())

const openCreateModal = () => {
  isEdit.value = false
  editingId.value = null
  Object.assign(formData, emptyForm())
  showFormModal.value = true
}

const openEditModal = (ds: DataSource) => {
  isEdit.value = true
  editingId.value = ds.id
  Object.assign(formData, {
    name: ds.name,
    description: ds.description || '',
    host: ds.host,
    port: ds.port,
    databaseName: ds.databaseName,
    username: ds.username,
    password: ds.password,
    jdbcParams: ds.jdbcParams || '',
    driverPath: ds.driverPath || '',
  })
  showFormModal.value = true
}

const handleSave = async () => {
  if (!formData.name.trim() || !formData.host || !formData.databaseName || !formData.username || !formData.password) return
  saving.value = true
  try {
    if (isEdit.value && editingId.value) {
      await dsStore.update(editingId.value, formData)
    } else {
      await dsStore.create(formData)
    }
    showFormModal.value = false
  } finally {
    saving.value = false
  }
}

const handleTest = async (id: number) => {
  showTestModal.value = true
  testLoading.value = true
  testResult.value = null
  try {
    testResult.value = await dsStore.testConnection(id)
  } finally {
    testLoading.value = false
  }
}

const handleDelete = async (ds: DataSource) => {
  if (confirm(t('datasource.deleteConfirm', { name: ds.name }))) {
    await dsStore.remove(ds.id)
  }
}

onMounted(() => {
  dsStore.fetchAll()
})
</script>
