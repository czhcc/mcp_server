<template>
  <div>
    <div class="flex items-center justify-between mb-6">
      <h2 class="text-xl font-semibold text-gray-900">
        {{ $t('tool.title') }}
      </h2>
    </div>

    <div class="mb-4">
      <label class="block text-sm font-medium text-gray-700 mb-2">
        {{ $t('tool.selectEndpoint') }}
      </label>
      <select
        v-model="selectedEndpointId"
        @change="handleEndpointChange"
        class="input-field max-w-md"
      >
        <option :value="null" disabled>{{ $t('tool.selectEndpointPlaceholder') }}</option>
        <option v-for="ep in endpointStore.endpoints" :key="ep.id" :value="ep.id">
          {{ ep.name }} (/mcp{{ ep.path }})
        </option>
      </select>
    </div>

    <div v-if="!selectedEndpointId" class="card text-center py-12">
      <p class="text-gray-500">{{ $t('tool.selectEndpointPlaceholder') }}</p>
    </div>

    <template v-else>
      <div class="flex items-center justify-between mb-4">
        <h3 class="text-lg font-medium text-gray-900">
          {{ $t('tool.title') }} ({{ toolStore.tools.length }})
        </h3>
        <button @click="openCreateModal" class="btn-primary text-sm">
          + {{ $t('tool.create') }}
        </button>
      </div>

      <div v-if="toolStore.error" class="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg mb-4 text-sm">
        {{ toolStore.error }}
      </div>

      <div class="card !p-0 overflow-hidden">
        <table class="w-full">
          <thead class="bg-gray-50 border-b border-gray-200">
            <tr>
              <th class="text-left px-6 py-3 text-xs font-semibold text-gray-600 uppercase tracking-wide">
                {{ $t('tool.name') }}
              </th>
              <th class="text-left px-6 py-3 text-xs font-semibold text-gray-600 uppercase tracking-wide">
                {{ $t('tool.description') }}
              </th>
              <th class="text-left px-6 py-3 text-xs font-semibold text-gray-600 uppercase tracking-wide">
                {{ $t('tool.status') }}
              </th>
              <th class="text-left px-6 py-3 text-xs font-semibold text-gray-600 uppercase tracking-wide">
                {{ $t('tool.version') }}
              </th>
              <th class="text-right px-6 py-3 text-xs font-semibold text-gray-600 uppercase tracking-wide">
                {{ $t('tool.actions') }}
              </th>
            </tr>
          </thead>
          <tbody class="divide-y divide-gray-200">
            <tr v-if="toolStore.loading">
              <td colspan="5" class="text-center py-8 text-gray-500">{{ $t('tool.loading') }}</td>
            </tr>
            <tr v-else-if="toolStore.tools.length === 0">
              <td colspan="5" class="text-center py-12 text-gray-500">{{ $t('tool.empty') }}</td>
            </tr>
            <tr
              v-for="tool in toolStore.tools"
              :key="tool.id"
              class="hover:bg-gray-50 transition-colors"
            >
              <td class="px-6 py-4 text-sm font-medium text-gray-900">{{ tool.name }}</td>
              <td class="px-6 py-4 text-sm text-gray-600">{{ tool.description }}</td>
              <td class="px-6 py-4">
                <span
                  class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium"
                  :class="toolStatusClass(tool.status)"
                >
                  {{ $t(`tool.status_${tool.status.toLowerCase()}`) }}
                </span>
              </td>
              <td class="px-6 py-4 text-sm text-gray-600">
                <span v-if="tool.latestVersion">
                  {{ $t('tool.latestVersion') }}: V{{ tool.latestVersion.versionNumber }}
                </span>
                <span v-else class="text-gray-400">{{ $t('tool.noVersion') }}</span>
              </td>
              <td class="px-6 py-4 text-right space-x-2">
                <button
                  @click="openViewModal(tool)"
                  class="text-purple-600 hover:text-purple-700 text-sm font-medium"
                >
                  {{ $t('tool.view') }}
                </button>
                <button
                  @click="openEditModal(tool)"
                  class="text-primary-600 hover:text-primary-700 text-sm font-medium"
                >
                  {{ $t('tool.edit') }}
                </button>
                <button
                  v-if="tool.latestVersion"
                  @click="openTestModal(tool, tool.latestVersion)"
                  class="text-blue-600 hover:text-blue-700 text-sm font-medium"
                >
                  {{ $t('tool.test') }}
                </button>
                <button
                  v-if="tool.versions && tool.versions.length > 0"
                  @click="openPublishModal(tool)"
                  class="text-green-600 hover:text-green-700 text-sm font-medium"
                >
                  {{ $t('tool.publish') }}
                </button>
                <button
                  v-if="tool.status === 'PUBLISHED' || tool.status === 'UPDATED'"
                  @click="handleUnpublish(tool)"
                  class="text-amber-600 hover:text-amber-700 text-sm font-medium"
                >
                  {{ $t('tool.unpublish') }}
                </button>
                <button
                  @click="openDeleteVersionModal(tool)"
                  class="text-red-600 hover:text-red-700 text-sm font-medium"
                >
                  {{ $t('tool.delete') }}
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </template>

    <div v-if="showFormModal" class="fixed inset-0 z-50 flex items-center justify-center">
      <div class="fixed inset-0 bg-black/50" @click="showFormModal = false"></div>
      <div class="relative bg-white rounded-lg shadow-xl max-w-4xl w-full mx-4 max-h-[90vh] flex flex-col">
        <div class="flex items-center justify-between px-6 py-4 border-b border-gray-200">
          <h3 class="text-lg font-semibold text-gray-900">
            {{ isEdit ? $t('tool.edit') : $t('tool.create') }}
          </h3>
          <button @click="showFormModal = false" class="text-gray-400 hover:text-gray-600">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path>
            </svg>
          </button>
        </div>

        <div class="px-6 py-4 overflow-auto flex-1">
          <div class="space-y-4">
            <div class="grid grid-cols-1 gap-4">
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">
                  {{ $t('tool.name') }} <span class="text-red-500">*</span>
                </label>
                <input v-model="formData.name" type="text" required class="input-field" />
              </div>
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">
                  {{ $t('tool.description') }} <span class="text-red-500">*</span>
                </label>
                <ExpandableTextarea
                  v-model="formData.description"
                  :rows="2"
                  :placeholder="$t('tool.description_placeholder')"
                  :modal-title="$t('tool.description')"
                />
              </div>
            </div>

            <div>
              <div class="flex items-center justify-between mb-2">
                <label class="block text-sm font-medium text-gray-700">
                  {{ $t('tool.params') }}
                </label>
                <button @click="addParam" class="text-sm text-primary-600 hover:text-primary-700 font-medium">
                  + {{ $t('tool.addParam') }}
                </button>
              </div>
              <div v-if="formData.params.length === 0" class="text-sm text-gray-400 py-2">
                {{ $t('tool.noVersion') }}
              </div>
              <table v-else class="w-full text-sm border border-gray-200 rounded-lg overflow-hidden">
                <thead class="bg-gray-50 border-b border-gray-200">
                  <tr>
                    <th class="text-left px-3 py-2 text-xs font-medium text-gray-600">{{ $t('tool.paramName') }}</th>
                    <th class="text-left px-3 py-2 text-xs font-medium text-gray-600">{{ $t('tool.paramDescription') }}</th>
                    <th class="text-left px-3 py-2 text-xs font-medium text-gray-600">{{ $t('tool.paramType') }}</th>
                    <th class="text-center px-3 py-2 text-xs font-medium text-gray-600">{{ $t('tool.paramRequired') }}</th>
                    <th class="text-right px-3 py-2 text-xs font-medium text-gray-600">{{ $t('tool.actions') }}</th>
                  </tr>
                </thead>
                <tbody class="divide-y divide-gray-200">
                  <tr v-for="(param, index) in formData.params" :key="index">
                    <td class="px-3 py-2">
                      <input v-model="param.name" type="text" class="w-full px-2 py-1 border border-gray-300 rounded text-sm" />
                    </td>
                    <td class="px-3 py-2">
                      <ExpandableTextarea
                        v-model="param.description"
                        :rows="1"
                        :placeholder="$t('tool.paramDescription')"
                        :modal-title="$t('tool.paramDescription')"
                      />
                    </td>
                    <td class="px-3 py-2">
                      <select v-model="param.dataType" class="w-full px-2 py-1 border border-gray-300 rounded text-sm">
                        <option value="string">{{ $t('tool.type_string') }}</option>
                        <option value="number">{{ $t('tool.type_number') }}</option>
                        <option value="boolean">{{ $t('tool.type_boolean') }}</option>
                        <option value="object">{{ $t('tool.type_object') }}</option>
                        <option value="array">{{ $t('tool.type_array') }}</option>
                      </select>
                    </td>
                    <td class="px-3 py-2 text-center">
                      <input v-model="param.required" type="checkbox" class="rounded" />
                    </td>
                    <td class="px-3 py-2 text-right">
                      <button @click="removeParam(index)" class="text-red-600 hover:text-red-700 text-xs">
                        {{ $t('tool.delete') }}
                      </button>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>

            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">
                {{ $t('tool.script') }}
              </label>
              <p class="text-xs text-gray-500 mb-2">{{ $t('tool.scriptHint') }}</p>
              <GroovyEditor
                v-model="formData.scriptContent"
                :height="'280px'"
                :params="formData.params"
              />
            </div>
          </div>
        </div>

        <div class="px-6 py-3 border-t border-gray-200 flex justify-end gap-3">
          <button @click="showFormModal = false" class="btn-secondary text-sm">
            {{ $t('tool.cancel') }}
          </button>
          <button @click="handleSave" :disabled="saving" class="btn-primary text-sm">
            {{ saving ? $t('tool.saving') : $t('tool.save') }}
          </button>
        </div>
      </div>
    </div>

    <div v-if="showPublishModal" class="fixed inset-0 z-50 flex items-center justify-center">
      <div class="fixed inset-0 bg-black/50" @click="showPublishModal = false"></div>
      <div class="relative bg-white rounded-lg shadow-xl max-w-lg w-full mx-4 flex flex-col">
        <div class="flex items-center justify-between px-6 py-4 border-b border-gray-200">
          <h3 class="text-lg font-semibold text-gray-900">{{ $t('tool.publishVersion') }}</h3>
          <button @click="showPublishModal = false" class="text-gray-400 hover:text-gray-600">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path>
            </svg>
          </button>
        </div>
        <div class="px-6 py-4">
          <p class="text-sm text-gray-600 mb-3">
            {{ $t('tool.title') }}: <span class="font-medium text-gray-900">{{ publishTargetTool?.name }}</span>
          </p>
          <div v-if="publishTargetTool?.publishedVersionId" class="mb-3 text-sm">
            <span class="text-gray-600">{{ $t('tool.currentPublished') }}:</span>
            <span class="ml-1 font-medium text-green-600">
              V{{ getVersionsNumber(publishTargetTool, publishTargetTool.publishedVersionId) }}
            </span>
          </div>
          <div class="space-y-2">
            <label
              v-for="version in publishTargetTool?.versions || []"
              :key="version.id"
              class="flex items-center gap-3 p-3 border border-gray-200 rounded-lg cursor-pointer hover:bg-gray-50"
              :class="publishSelectedVersionId === version.id ? 'border-primary-500 bg-primary-50' : ''"
            >
              <input
                v-model="publishSelectedVersionId"
                :value="version.id"
                type="radio"
                name="publishVersion"
                class="text-primary-600"
              />
              <div class="flex-1">
                <span class="font-medium text-gray-900">V{{ version.versionNumber }}</span>
                <span class="ml-2 text-xs text-gray-500">{{ version.createdAt }}</span>
                <span class="ml-2 text-xs text-gray-500">({{ version.params.length }} {{ $t('tool.params') }})</span>
              </div>
            </label>
          </div>
        </div>
        <div class="px-6 py-3 border-t border-gray-200 flex justify-end gap-3">
          <button @click="showPublishModal = false" class="btn-secondary text-sm">
            {{ $t('tool.cancel') }}
          </button>
          <button @click="handlePublish" :disabled="!publishSelectedVersionId" class="btn-primary text-sm">
            {{ $t('tool.publish') }}
          </button>
        </div>
      </div>
    </div>

    <div v-if="showTestModal" class="fixed inset-0 z-50 flex items-center justify-center">
      <div class="fixed inset-0 bg-black/50" @click="showTestModal = false"></div>
      <div class="relative bg-white rounded-lg shadow-xl max-w-2xl w-full mx-4 max-h-[85vh] flex flex-col">
        <div class="flex items-center justify-between px-6 py-4 border-b border-gray-200">
          <h3 class="text-lg font-semibold text-gray-900">
            {{ $t('tool.testTitle') }}: {{ testTargetTool?.name }} (V{{ testTargetVersion?.versionNumber }})
          </h3>
          <button @click="showTestModal = false" class="text-gray-400 hover:text-gray-600">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path>
            </svg>
          </button>
        </div>
        <div class="px-6 py-4 overflow-auto flex-1">
          <div v-if="testTargetVersion && testTargetVersion.params.length > 0">
            <h4 class="text-sm font-medium text-gray-700 mb-3">{{ $t('tool.testArguments') }}</h4>
            <div class="space-y-3 mb-4">
              <div v-for="param in testTargetVersion.params" :key="param.id || param.name">
                <label class="block text-xs font-medium text-gray-600 mb-1">
                  {{ param.name }}
                  <span v-if="param.required" class="text-red-500">*</span>
                  <span class="text-gray-400">({{ $t(`tool.type_${param.dataType}`) }})</span>
                </label>
                <input
                  v-model="testArguments[param.name]"
                  :type="getInputType(param.dataType)"
                  :placeholder="param.description"
                  class="input-field"
                />
              </div>
            </div>
          </div>
          <button @click="handleTest" :disabled="testing" class="btn-primary text-sm mb-4">
            {{ testing ? $t('tool.loading') : $t('tool.test') }}
          </button>

          <div v-if="testResult" class="mt-4 border border-gray-200 rounded-lg p-4">
            <div class="flex items-center gap-2 mb-3">
              <span
                class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium"
                :class="testResult.success ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'"
              >
                {{ testResult.success ? $t('tool.testSuccess') : $t('tool.testFailed') }}
              </span>
              <span v-if="testResult.code" class="text-xs text-gray-500">{{ $t('tool.result_code') }}: {{ testResult.code }}</span>
            </div>
            <div class="space-y-2 text-sm">
              <div v-if="testResult.message">
                <span class="text-gray-600 font-medium">{{ $t('tool.result_message') }}:</span>
                <span class="ml-2 text-gray-900">{{ testResult.message }}</span>
              </div>
              <div v-if="testResult.data !== undefined && testResult.data !== null">
                <span class="text-gray-600 font-medium">{{ $t('tool.result_data') }}:</span>
                <pre class="mt-1 p-2 bg-gray-50 rounded text-xs overflow-auto max-h-40">{{ formatJson(testResult.data) }}</pre>
              </div>
              <div v-if="testResult.warnings && testResult.warnings.length > 0">
                <span class="text-gray-600 font-medium">{{ $t('tool.result_warnings') }}:</span>
                <span class="ml-2 text-amber-600">{{ testResult.warnings.join(', ') }}</span>
              </div>
              <div v-if="testResult.stdout && testResult.stdout.trim()">
                <span class="text-gray-600 font-medium">{{ $t('tool.result_stdout') }}:</span>
                <pre class="mt-1 p-2 bg-gray-900 text-green-400 rounded text-xs overflow-auto max-h-40 font-mono">{{ testResult.stdout }}</pre>
              </div>
              <div v-if="testResult.errorMessage" class="text-red-600">
                {{ testResult.errorMessage }}
              </div>
            </div>
          </div>
        </div>
        <div class="px-6 py-3 border-t border-gray-200 flex justify-end">
          <button @click="showTestModal = false" class="btn-secondary text-sm">
            {{ $t('tool.close') }}
          </button>
        </div>
      </div>
    </div>

    <!-- 查看配置模态框 -->
    <div v-if="showViewModal" class="fixed inset-0 z-50 flex items-center justify-center">
      <div class="fixed inset-0 bg-black/50" @click="showViewModal = false"></div>
      <div class="relative bg-white rounded-lg shadow-xl max-w-4xl w-full mx-4 max-h-[90vh] flex flex-col">
        <div class="flex items-center justify-between px-6 py-4 border-b border-gray-200">
          <h3 class="text-lg font-semibold text-gray-900">
            {{ $t('tool.viewConfig') }}: {{ viewTargetTool?.name }}
          </h3>
          <button @click="showViewModal = false" class="text-gray-400 hover:text-gray-600">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path>
            </svg>
          </button>
        </div>
        <div class="px-6 py-4 overflow-auto flex-1">
          <div class="mb-4">
            <label class="block text-sm font-medium text-gray-700 mb-1">{{ $t('tool.viewVersion') }}</label>
            <select v-model="viewSelectedVersionId" class="input-field max-w-xs">
              <option v-for="v in viewTargetTool?.versions || []" :key="v.id" :value="v.id">
                V{{ v.versionNumber }} ({{ v.createdAt }})
              </option>
            </select>
          </div>
          <div class="mb-4" v-if="viewTargetTool">
            <label class="block text-sm font-medium text-gray-700 mb-1">{{ $t('tool.description') }}</label>
            <p class="text-sm text-gray-600">{{ viewTargetTool.description }}</p>
          </div>
          <div class="mb-4" v-if="viewSelectedVersion">
            <label class="block text-sm font-medium text-gray-700 mb-1">{{ $t('tool.params') }}</label>
            <div v-if="viewSelectedVersion.params.length === 0" class="text-sm text-gray-400 py-2">
              {{ $t('tool.noParams') }}
            </div>
            <table v-else class="w-full text-sm border border-gray-200 rounded-lg overflow-hidden">
              <thead class="bg-gray-50 border-b border-gray-200">
                <tr>
                  <th class="text-left px-3 py-2 text-xs font-medium text-gray-600">{{ $t('tool.paramName') }}</th>
                  <th class="text-left px-3 py-2 text-xs font-medium text-gray-600">{{ $t('tool.paramDescription') }}</th>
                  <th class="text-left px-3 py-2 text-xs font-medium text-gray-600">{{ $t('tool.paramType') }}</th>
                  <th class="text-center px-3 py-2 text-xs font-medium text-gray-600">{{ $t('tool.paramRequired') }}</th>
                </tr>
              </thead>
              <tbody class="divide-y divide-gray-200">
                <tr v-for="param in viewSelectedVersion.params" :key="param.id || param.name">
                  <td class="px-3 py-2 text-gray-900">{{ param.name }}</td>
                  <td class="px-3 py-2 text-gray-600">{{ param.description }}</td>
                  <td class="px-3 py-2 text-gray-600">{{ $t(`tool.type_${param.dataType}`) }}</td>
                  <td class="px-3 py-2 text-center">
                    <span v-if="param.required" class="text-green-600">✓</span>
                    <span v-else class="text-gray-400">-</span>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
          <div v-if="viewSelectedVersion">
            <label class="block text-sm font-medium text-gray-700 mb-1">{{ $t('tool.scriptContent') }}</label>
            <pre class="p-4 bg-gray-900 text-green-400 rounded-lg text-sm overflow-auto max-h-80 font-mono">{{ viewSelectedVersion.scriptContent }}</pre>
          </div>
        </div>
        <div class="px-6 py-3 border-t border-gray-200 flex justify-end">
          <button @click="showViewModal = false" class="btn-secondary text-sm">{{ $t('tool.close') }}</button>
        </div>
      </div>
    </div>

    <!-- 删除版本模态框 -->
    <div v-if="showDeleteVersionModal" class="fixed inset-0 z-50 flex items-center justify-center">
      <div class="fixed inset-0 bg-black/50" @click="showDeleteVersionModal = false"></div>
      <div class="relative bg-white rounded-lg shadow-xl max-w-lg w-full mx-4 flex flex-col">
        <div class="flex items-center justify-between px-6 py-4 border-b border-gray-200">
          <h3 class="text-lg font-semibold text-gray-900">{{ $t('tool.deleteVersion') }}</h3>
          <button @click="showDeleteVersionModal = false" class="text-gray-400 hover:text-gray-600">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path>
            </svg>
          </button>
        </div>
        <div class="px-6 py-4">
          <p class="text-sm text-gray-600 mb-1">
            {{ $t('tool.title') }}: <span class="font-medium text-gray-900">{{ deleteVersionTargetTool?.name }}</span>
          </p>
          <p class="text-xs text-red-500 mb-3">{{ $t('tool.deleteVersionWarning') }}</p>
          <div v-if="!deleteVersionTargetTool?.versions || deleteVersionTargetTool.versions.length === 0" class="text-sm text-gray-400 py-4 text-center">
            {{ $t('tool.noVersion') }}
          </div>
          <div v-else class="space-y-2">
            <label
              v-for="version in deleteVersionTargetTool?.versions || []"
              :key="version.id"
              class="flex items-center gap-3 p-3 border rounded-lg"
              :class="[
                version.id === deleteVersionTargetTool?.publishedVersionId
                  ? 'border-gray-200 bg-gray-50 opacity-60 cursor-not-allowed'
                  : 'border-gray-200 cursor-pointer hover:bg-gray-50',
                deleteVersionSelectedId === version.id ? 'border-red-500 bg-red-50' : ''
              ]"
            >
              <input
                v-model="deleteVersionSelectedId"
                :value="version.id"
                type="radio"
                name="deleteVersion"
                class="text-red-600"
                :disabled="version.id === deleteVersionTargetTool?.publishedVersionId"
              />
              <div class="flex-1">
                <span class="font-medium text-gray-900">V{{ version.versionNumber }}</span>
                <span class="ml-2 text-xs text-gray-500">{{ version.createdAt }}</span>
                <span class="ml-2 text-xs text-gray-500">({{ version.params.length }} {{ $t('tool.params') }})</span>
              </div>
              <span
                v-if="version.id === deleteVersionTargetTool?.publishedVersionId"
                class="inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium bg-green-100 text-green-700"
              >
                {{ $t('tool.publishedTag') }}
              </span>
            </label>
          </div>
        </div>
        <div class="px-6 py-3 border-t border-gray-200 flex justify-end gap-3">
          <button @click="showDeleteVersionModal = false" class="btn-secondary text-sm">{{ $t('tool.cancel') }}</button>
          <button
            @click="handleDeleteVersion"
            :disabled="!deleteVersionSelectedId"
            class="px-4 py-2 bg-red-600 text-white text-sm font-medium rounded-lg hover:bg-red-700 disabled:opacity-50 disabled:cursor-not-allowed"
          >
            {{ $t('tool.delete') }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useEndpointStore } from '@/stores/endpoint'
import { useToolStore } from '@/stores/tool'
import type { Tool, ToolRequest, ToolVersionInfo, ToolTestResult } from '@/types'
import GroovyEditor from '@/components/GroovyEditor.vue'
import ExpandableTextarea from '@/components/ExpandableTextarea.vue'

const endpointStore = useEndpointStore()
const toolStore = useToolStore()

const selectedEndpointId = ref<number | null>(null)
const showFormModal = ref(false)
const showPublishModal = ref(false)
const showTestModal = ref(false)
const isEdit = ref(false)
const saving = ref(false)
const testing = ref(false)
const editingToolId = ref<number | null>(null)
const publishTargetTool = ref<Tool | null>(null)
const publishSelectedVersionId = ref<number | null>(null)
const testTargetTool = ref<Tool | null>(null)
const testTargetVersion = ref<ToolVersionInfo | null>(null)
const testArguments = reactive<Record<string, string>>({})
const testResult = ref<ToolTestResult | null>(null)
const showViewModal = ref(false)
const viewTargetTool = ref<Tool | null>(null)
const viewSelectedVersionId = ref<number | null>(null)
const showDeleteVersionModal = ref(false)
const deleteVersionTargetTool = ref<Tool | null>(null)
const deleteVersionSelectedId = ref<number | null>(null)

const viewSelectedVersion = computed(() => {
  if (!viewTargetTool.value || !viewSelectedVersionId.value) return null
  return viewTargetTool.value.versions?.find(v => v.id === viewSelectedVersionId.value) || null
})

const formData = reactive<ToolRequest>({
  name: '',
  description: '',
  scriptContent: '// 使用 $paramName 获取参数值，_mate 获取 MCP 上下文\n// 使用 return 返回结果\n\nreturn [Result.OK, "执行成功", ["result": "example"]]\n',
  params: [],
})

onMounted(() => {
  endpointStore.fetchAll()
})

const handleEndpointChange = () => {
  if (selectedEndpointId.value) {
    toolStore.fetchByEndpoint(selectedEndpointId.value)
  }
}

const toolStatusClass = (status: string): string => {
  const classes: Record<string, string> = {
    DRAFT: 'bg-gray-100 text-gray-700',
    PUBLISHED: 'bg-green-100 text-green-700',
    UPDATED: 'bg-amber-100 text-amber-700',
  }
  return classes[status] || classes.DRAFT
}

const getVersionsNumber = (tool: Tool, versionId: number): number => {
  const version = tool.versions?.find((v) => v.id === versionId)
  return version ? version.versionNumber : 0
}

const openCreateModal = () => {
  isEdit.value = false
  editingToolId.value = null
  formData.name = ''
  formData.description = ''
  formData.scriptContent = '// 使用 $paramName 获取参数值，_mate 获取 MCP 上下文\n// 使用 return 返回结果\n\nreturn [Result.OK, "执行成功", ["result": "example"]]\n'
  formData.params = []
  showFormModal.value = true
}

const openEditModal = (tool: Tool) => {
  isEdit.value = true
  editingToolId.value = tool.id
  formData.name = tool.name
  formData.description = tool.description
  const latest = tool.latestVersion || tool.versions?.[0]
  formData.scriptContent = latest?.scriptContent || ''
  formData.params = latest?.params
    ? latest.params.map((p) => ({
        id: p.id,
        name: p.name,
        description: p.description,
        dataType: p.dataType,
        required: p.required,
        sortOrder: p.sortOrder,
      }))
    : []
  showFormModal.value = true
}

const openPublishModal = (tool: Tool) => {
  publishTargetTool.value = tool
  publishSelectedVersionId.value = tool.publishedVersionId || null
  showPublishModal.value = true
}

const openTestModal = (tool: Tool, version: ToolVersionInfo) => {
  testTargetTool.value = tool
  testTargetVersion.value = version
  testResult.value = null
  Object.keys(testArguments).forEach((k) => delete testArguments[k])
  for (const param of version.params) {
    testArguments[param.name] = ''
  }
  showTestModal.value = true
}

const addParam = () => {
  formData.params.push({
    name: '',
    description: '',
    dataType: 'string',
    required: false,
    sortOrder: formData.params.length,
  })
}

const removeParam = (index: number) => {
  formData.params.splice(index, 1)
}

const handleSave = async () => {
  if (!selectedEndpointId.value || !formData.name.trim()) return
  saving.value = true
  try {
    const data: ToolRequest = {
      name: formData.name,
      description: formData.description,
      scriptContent: formData.scriptContent,
      params: formData.params
        .filter((p) => p.name.trim())
        .map((p, i) => ({ ...p, sortOrder: i })),
    }
    if (isEdit.value && editingToolId.value) {
      await toolStore.update(editingToolId.value, selectedEndpointId.value, data)
    } else {
      await toolStore.create(selectedEndpointId.value, data)
    }
    showFormModal.value = false
  } finally {
    saving.value = false
  }
}

const handlePublish = async () => {
  if (!publishTargetTool.value || !publishSelectedVersionId.value) return
  const result = await toolStore.publishVersion(publishTargetTool.value.id, publishSelectedVersionId.value)
  if (result) {
    showPublishModal.value = false
    if (selectedEndpointId.value) {
      await toolStore.fetchByEndpoint(selectedEndpointId.value)
    }
  }
}

const handleUnpublish = async (tool: Tool) => {
  if (!confirm(`确认撤销工具 "${tool.name}" 的发布状态？`)) return
  const result = await toolStore.unpublish(tool.id)
  if (result && selectedEndpointId.value) {
    await toolStore.fetchByEndpoint(selectedEndpointId.value)
  }
}

const handleTest = async () => {
  if (!testTargetTool.value || !testTargetVersion.value) return
  testing.value = true
  testResult.value = null
  try {
    const args: Record<string, unknown> = {}
    for (const param of testTargetVersion.value.params) {
      const raw = testArguments[param.name]
      args[param.name] = convertArg(raw, param.dataType)
    }
    testResult.value = await toolStore.test(testTargetTool.value.id, testTargetVersion.value.id, args)
  } finally {
    testing.value = false
  }
}

const openViewModal = (tool: Tool) => {
  viewTargetTool.value = tool
  const latest = tool.latestVersion || tool.versions?.[0]
  viewSelectedVersionId.value = latest?.id || null
  showViewModal.value = true
}

const openDeleteVersionModal = (tool: Tool) => {
  deleteVersionTargetTool.value = tool
  deleteVersionSelectedId.value = null
  showDeleteVersionModal.value = true
}

const handleDeleteVersion = async () => {
  if (!deleteVersionTargetTool.value || !deleteVersionSelectedId.value || !selectedEndpointId.value) return
  const success = await toolStore.deleteVersion(
    deleteVersionTargetTool.value.id,
    deleteVersionSelectedId.value,
    selectedEndpointId.value
  )
  if (success) {
    showDeleteVersionModal.value = false
  }
}

const getInputType = (dataType: string): string => {
  switch (dataType) {
    case 'number': return 'number'
    case 'boolean': return 'checkbox'
    default: return 'text'
  }
}

const convertArg = (raw: string, dataType: string): unknown => {
  if (raw === '' || raw === null) return null
  switch (dataType) {
    case 'number':
      return Number(raw)
    case 'boolean':
      return raw === 'true' || raw === 'on'
    case 'object':
    case 'array':
      try { return JSON.parse(raw) } catch { return raw }
    default:
      return raw
  }
}

const formatJson = (data: unknown): string => {
  if (data === null || data === undefined) return 'null'
  if (typeof data === 'string') return data
  try {
    return JSON.stringify(data, null, 2)
  } catch {
    return String(data)
  }
}
</script>
