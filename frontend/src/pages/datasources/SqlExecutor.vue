<template>
  <div class="flex flex-col" style="height: calc(100vh - 7rem)">
    <!-- 工具栏 -->
    <div class="flex items-center justify-between mb-4 flex-shrink-0">
      <div class="flex items-center gap-3">
        <button @click="router.push('/datasources')" class="text-gray-500 hover:text-gray-700">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 19l-7-7m0 0l7-7m-7 7h18"></path>
          </svg>
        </button>
        <h2 class="text-lg font-semibold text-gray-900">
          {{ ds?.name }} - {{ $t('datasource.sqlTitle') }}
        </h2>
      </div>
      <button @click="handleExecute" :disabled="executing" class="btn-primary text-sm flex items-center gap-2">
        <svg v-if="!executing" class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M14.752 11.168l-3.197-2.132A1 1 0 0010 9.87v4.263a1 1 0 001.555.832l3.197-2.132a1 1 0 000-1.664z"></path>
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path>
        </svg>
        <svg v-else class="w-4 h-4 animate-spin" fill="none" viewBox="0 0 24 24">
          <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
          <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"></path>
        </svg>
        {{ executing ? $t('datasource.sqlExecuting') : $t('datasource.sqlExecute') }}
        <span class="text-xs opacity-70">(Ctrl+Enter)</span>
      </button>
    </div>

    <!-- SQL 编辑器 -->
    <div class="flex-shrink-0 border border-gray-200 rounded-lg overflow-hidden" style="height: 35%">
      <vue-monaco-editor
        v-model:value="sqlContent"
        theme="vs-dark"
        language="sql"
        :options="editorOptions"
        height="100%"
        @mount="handleEditorMount"
      />
    </div>

    <!-- 结果区域 -->
    <div class="flex-1 mt-4 border border-gray-200 rounded-lg overflow-auto bg-white">
      <!-- 空状态 -->
      <div v-if="!executed" class="flex items-center justify-center h-full text-gray-400 text-sm">
        {{ $t('datasource.sqlPlaceholder') }}
      </div>

      <!-- 错误 -->
      <div v-else-if="result && !result.success" class="p-4">
        <div class="bg-red-50 border border-red-200 rounded-lg p-4">
          <div class="flex items-center gap-2 text-red-700 font-medium mb-2">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path>
            </svg>
            {{ $t('datasource.sqlError') }}
          </div>
          <pre class="text-sm text-red-600 whitespace-pre-wrap font-mono">{{ result.errorMessage }}</pre>
        </div>
        <div class="mt-2 text-xs text-gray-500">{{ $t('datasource.sqlDuration') }}: {{ result.durationMs }}ms</div>
      </div>

      <!-- 有结果集 -->
      <div v-else-if="result && result.hasResultSet" class="flex flex-col h-full">
        <div class="px-4 py-2 bg-gray-50 border-b border-gray-200 text-xs text-gray-600 flex-shrink-0 flex items-center justify-between">
          <span>{{ $t('datasource.sqlResult') }}: {{ result.rows?.length || 0 }} rows</span>
          <span>{{ $t('datasource.sqlDuration') }}: {{ result.durationMs }}ms</span>
        </div>
        <div class="flex-1 overflow-auto">
          <table class="w-full text-sm" v-if="result.columns && result.columns.length > 0">
            <thead class="bg-gray-50 sticky top-0">
              <tr>
                <th v-for="col in result.columns" :key="col" class="text-left px-4 py-2 text-xs font-semibold text-gray-600 uppercase border-b border-gray-200 whitespace-nowrap">
                  {{ col }}
                </th>
              </tr>
            </thead>
            <tbody class="divide-y divide-gray-100">
              <tr v-for="(row, idx) in result.rows" :key="idx" class="hover:bg-gray-50">
                <td v-for="(cell, cidx) in row" :key="cidx" class="px-4 py-2 text-gray-700 whitespace-nowrap max-w-xs truncate" :title="String(cell ?? '')">
                  {{ cell === null ? 'NULL' : String(cell) }}
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <!-- 无结果集（INSERT/UPDATE/DELETE） -->
      <div v-else-if="result" class="p-4">
        <div class="bg-green-50 border border-green-200 rounded-lg p-4">
          <div class="flex items-center gap-2 text-green-700 font-medium">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"></path>
            </svg>
            {{ $t('datasource.sqlAffectedRows') }}: {{ result.affectedRows }}
          </div>
        </div>
        <div class="mt-2 text-xs text-gray-500">{{ $t('datasource.sqlDuration') }}: {{ result.durationMs }}ms</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { VueMonacoEditor, loader } from '@guolao/vue-monaco-editor'
import { useDataSourceStore } from '@/stores/datasource'
import type { SqlExecutionResult } from '@/types'

loader.config({
  paths: {
    vs: 'https://cdn.jsdelivr.net/npm/monaco-editor@0.50.0/min/vs',
  },
})

const route = useRoute()
const router = useRouter()
const dsStore = useDataSourceStore()

const dsId = computed(() => Number(route.params.id))
const ds = computed(() => dsStore.getById(dsId.value))

const sqlContent = ref('')
const executing = ref(false)
const executed = ref(false)
const result = ref<SqlExecutionResult | null>(null)
const editorInstance = ref<unknown>(null)

const editorOptions = {
  minimap: { enabled: false },
  fontSize: 14,
  lineNumbers: 'on' as const,
  scrollBeyondLastLine: false,
  automaticLayout: true,
  tabSize: 2,
  wordWrap: 'on' as const,
}

const handleExecute = async () => {
  if (!sqlContent.value.trim()) return
  executing.value = true
  try {
    result.value = await dsStore.executeSql(dsId.value, sqlContent.value.trim())
    executed.value = true
  } finally {
    executing.value = false
  }
}

const handleEditorMount = (editor: unknown, monaco: unknown) => {
  editorInstance.value = editor
  const m = monaco as { KeyMod: { CtrlCmd: number }; KeyCode: { Enter: number } }
  const e = editor as { addCommand: (keybinding: number, handler: () => void) => void }
  e.addCommand(m.KeyMod.CtrlCmd | m.KeyCode.Enter, () => {
    handleExecute()
  })
}

onMounted(() => {
  if (dsStore.dataSources.length === 0) {
    dsStore.fetchAll()
  }
})
</script>
