<template>
  <div class="expandable-textarea-wrapper relative">
    <textarea
      ref="textareaRef"
      :value="modelValue"
      @input="onInput"
      :rows="rows"
      :placeholder="placeholder"
      class="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-primary-500 focus:border-transparent resize-y pr-10"
    ></textarea>
    <button
      type="button"
      @click="openModal"
      title="放大编辑"
      class="absolute bottom-1 right-1 w-7 h-7 flex items-center justify-center text-gray-400 hover:text-primary-600 hover:bg-gray-100 rounded transition-colors"
    >
      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 8V4m0 0h4M4 4l5 5m11-1V4m0 0h-4m4 0l-5 5M4 16v4m0 0h4m-4 0l5-5m11 5l-5-5m5 5v-4m0 4h-4"></path>
      </svg>
    </button>

    <div v-if="showModal" class="fixed inset-0 z-50 flex items-center justify-center">
      <div class="fixed inset-0 bg-black/50" @click="closeModal"></div>
      <div class="relative bg-white rounded-lg shadow-xl max-w-3xl w-full mx-4 max-h-[85vh] flex flex-col">
        <div class="flex items-center justify-between px-6 py-4 border-b border-gray-200">
          <h3 class="text-lg font-semibold text-gray-900">{{ modalTitle }}</h3>
          <button @click="closeModal" class="text-gray-400 hover:text-gray-600">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path>
            </svg>
          </button>
        </div>
        <div class="px-6 py-4 flex-1 overflow-hidden">
          <textarea
            ref="modalTextareaRef"
            :value="modelValue"
            @input="onInput"
            rows="18"
            class="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-primary-500 focus:border-transparent resize-none font-mono"
            style="height: 60vh;"
          ></textarea>
        </div>
        <div class="px-6 py-3 border-t border-gray-200 flex justify-end">
          <button @click="closeModal" class="btn-primary text-sm">
            完成
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick } from 'vue'

const props = withDefaults(
  defineProps<{
    modelValue: string
    rows?: number
    placeholder?: string
    modalTitle?: string
  }>(),
  {
    rows: 2,
    placeholder: '',
    modalTitle: '放大编辑',
  }
)

const emit = defineEmits<{
  'update:modelValue': [value: string]
}>()

const textareaRef = ref<HTMLTextAreaElement | null>(null)
const modalTextareaRef = ref<HTMLTextAreaElement | null>(null)
const showModal = ref(false)

const onInput = (event: Event) => {
  const target = event.target as HTMLTextAreaElement
  emit('update:modelValue', target.value)
}

const openModal = () => {
  showModal.value = true
  nextTick(() => {
    modalTextareaRef.value?.focus()
  })
}

const closeModal = () => {
  showModal.value = false
  nextTick(() => {
    textareaRef.value?.focus()
  })
}
</script>
