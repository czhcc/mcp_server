<template>
  <div class="groovy-editor-wrapper" :class="{ 'is-fullscreen': isFullscreen }">
    <div v-if="isFullscreen" class="editor-header">
      <h3 class="text-base font-semibold text-white">Groovy 脚本编辑</h3>
      <div class="flex items-center gap-3">
        <span class="text-xs text-gray-400">使用 $paramName 获取参数值，_mate 获取 MCP 上下文</span>
        <button
          type="button"
          @click="toggleFullscreen"
          class="px-3 py-1 bg-primary-600 hover:bg-primary-700 text-white rounded text-xs transition-colors"
        >
          完成
        </button>
      </div>
    </div>
    <div class="editor-container">
      <button
        v-if="!isFullscreen"
        type="button"
        @click="toggleFullscreen"
        title="放大编辑"
        class="expand-btn"
      >
        <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 8V4m0 0h4M4 4l5 5m11-1V4m0 0h-4m4 0l-5 5M4 16v4m0 0h4m-4 0l5-5m11 5l-5-5m5 5v-4m0 4h-4"></path>
        </svg>
        放大
      </button>
      <vue-monaco-editor
        v-model:value="innerValue"
        theme="vs-dark"
        language="groovy"
        :options="editorOptions"
        :height="isFullscreen ? '100%' : height"
        @mount="handleMount"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, shallowRef } from 'vue'
import { VueMonacoEditor, loader } from '@guolao/vue-monaco-editor'

const props = withDefaults(
  defineProps<{
    modelValue: string
    height?: string
    params?: { name: string; description?: string }[]
  }>(),
  {
    height: '300px',
    params: () => [],
  }
)

const emit = defineEmits<{
  'update:modelValue': [value: string]
}>()

const innerValue = ref(props.modelValue || '')
const editorInstance = shallowRef<any>(null)
const isFullscreen = ref(false)

watch(
  () => props.modelValue,
  (val) => {
    if (val !== innerValue.value) {
      innerValue.value = val
    }
  }
)

watch(innerValue, (val) => {
  emit('update:modelValue', val)
})

const editorOptions = {
  minimap: { enabled: false },
  fontSize: 13,
  fontFamily: '"SF Mono", "Fira Code", "Cascadia Code", "JetBrains Mono", Consolas, monospace',
  lineHeight: 20,
  lineNumbers: 'on' as const,
  scrollBeyondLastLine: false,
  automaticLayout: true,
  tabSize: 4,
  wordWrap: 'on' as const,
  suggestOnTriggerCharacters: true,
  quickSuggestions: { other: true, comments: false, strings: true },
}

loader.config({
  paths: {
    vs: 'https://cdn.jsdelivr.net/npm/monaco-editor@0.50.0/min/vs',
  },
})

const toggleFullscreen = () => {
  isFullscreen.value = !isFullscreen.value
}

function registerGroovyLanguage(monaco: any) {
  if (monaco.languages.getLanguages().some((l: any) => l.id === 'groovy')) {
    monaco.languages.registerCompletionItemProvider('groovy', createCompletionProvider(monaco))
    return
  }

  monaco.languages.register({ id: 'groovy' })

  monaco.languages.setMonarchTokensProvider('groovy', {
    defaultToken: '',
    tokenPostfix: '.groovy',
    keywords: [
      'as', 'assert', 'break', 'case', 'catch', 'class', 'const', 'continue',
      'def', 'default', 'do', 'else', 'enum', 'extends', 'false', 'finally',
      'for', 'goto', 'if', 'implements', 'import', 'in', 'instanceof',
      'interface', 'new', 'null', 'package', 'return', 'super', 'switch',
      'this', 'throw', 'throws', 'trait', 'true', 'try', 'while',
    ],
    operators: [
      '=', '>', '<', '!', '~', '?', ':', '==', '<=', '>=', '!=',
      '&&', '||', '++', '--', '+', '-', '*', '/', '&', '|', '^', '%',
      '<<', '>>', '>>>', '+=', '-=', '*=', '/=', '&=', '|=', '^=', '%=',
      '<=', '>=', '**', '**=', '..', '..', '<=>', '?.', '*.', '.@', '.&', '+=',
    ],
    symbols: /[=><!~?:&|+\-*/^%]+/,
    escapes: /\\(?:[abfnrtv\\"']|x[0-9A-Fa-f]{1,4}|u[0-9A-Fa-f]{4}|U[0-9A-Fa-f]{8})/,
    digits: /\d+(_+\d+)*/,
    octaldigits: /[0-7]+(_+[0-7]+)*/,
    binarydigits: /[0-1]+(_+[0-1]+)*/,
    hexdigits: /[[0-9a-fA-F]+(_+[0-9a-fA-F]+)*/,
    regexp: /\/(?!\*|\/)(?:\[\/[^\]\/]\]|[^/])+\//,
    tokenizer: {
      root: [
        ['\\b(def|void|boolean|byte|char|short|int|long|float|double|String|List|Map|Set|Object)\\b', 'keyword.type'],
        [/\/\/.*$/, 'comment'],
        [/\/\*/, 'comment', '@comment'],
        [/'(?:[^'\\]|\\.)*'/, 'string'],
        [/"(?:[^"\\]|\\.)*"/, 'string'],
        [/"""[\s\S]*?"""/, 'string'],
        [/@[a-zA-Z_$][\w$]*/, 'annotation'],
        { include: '@whitespace' },
        [/[$a-zA-Z_$][\w$]*(?=\s*[(])/,
          { cases: { '@keywords': 'keyword', '@default': 'function' } }],
        [/[$a-zA-Z_$][\w$]*/,
          { cases: { '@keywords': 'keyword', '@default': 'identifier' } }],
        [/^\s*#\w+/, 'keyword'],
      ],
      whitespace: [
        [/\s+/, 'white'],
      ],
      comment: [
        [/[^/*]+/, 'comment'],
        [/\*\//, 'comment', '@pop'],
        [/[/*]/, 'comment'],
      ],
    },
  })

  monaco.languages.setLanguageConfiguration('groovy', {
    comments: {
      lineComment: '//',
      blockComment: ['/*', '*/'],
    },
    brackets: [
      ['{', '}'],
      ['[', ']'],
      ['(', ')'],
    ],
    autoClosingPairs: [
      { open: '{', close: '}' },
      { open: '[', close: ']' },
      { open: '(', close: ')' },
      { open: '"', close: '"', notIn: ['string'] },
      { open: "'", close: "'", notIn: ['string', 'comment'] },
    ],
  })

  monaco.languages.registerCompletionItemProvider('groovy', createCompletionProvider(monaco))
}

function createCompletionProvider(monaco: any) {
  return {
    provideCompletionItems: (model: any, position: any) => {
      const word = model.getWordUntilPosition(position)
      const range = {
        startLineNumber: position.lineNumber,
        endLineNumber: position.lineNumber,
        startColumn: word.startColumn,
        endColumn: word.endColumn,
      }

      const suggestions: any[] = [
        {
          label: '_mate',
          kind: monaco.languages.CompletionItemKind.Variable,
          insertText: '_mate',
          detail: 'MCP 调用上下文',
          documentation: '获取 MCP 调用时的 _meta 元数据',
          range,
        },
        {
          label: 'Result.OK',
          kind: monaco.languages.CompletionItemKind.EnumMember,
          insertText: 'Result.OK',
          detail: '成功状态码',
          range,
        },
        {
          label: 'Result.FAIL',
          kind: monaco.languages.CompletionItemKind.EnumMember,
          insertText: 'Result.FAIL',
          detail: '失败状态码',
          range,
        },
      ]

      for (const param of props.params) {
        suggestions.push({
          label: param.name,
          kind: monaco.languages.CompletionItemKind.Variable,
          insertText: param.name,
          detail: '工具参数' + (param.description ? ' - ' + param.description : ''),
          range,
        })
      }

      return { suggestions }
    },
  }
}

function handleMount(editor: any, monaco: any) {
  editorInstance.value = editor
  registerGroovyLanguage(monaco)
}
</script>

<style scoped>
.groovy-editor-wrapper {
  border: 1px solid #d1d5db;
  border-radius: 8px;
  overflow: hidden;
  position: relative;
}

.editor-container {
  position: relative;
}

.expand-btn {
  position: absolute;
  top: 8px;
  right: 8px;
  z-index: 10;
  padding: 2px 8px;
  background: rgba(55, 55, 55, 0.8);
  color: white;
  border-radius: 4px;
  font-size: 12px;
  display: flex;
  align-items: center;
  gap: 4px;
  transition: background 0.2s;
}

.expand-btn:hover {
  background: rgba(80, 80, 80, 0.9);
}

.groovy-editor-wrapper.is-fullscreen {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 60;
  border-radius: 0;
  display: flex;
  flex-direction: column;
  background: #1e1e1e;
}

.groovy-editor-wrapper.is-fullscreen .editor-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 24px;
  background: #252526;
  border-bottom: 1px solid #3c3c3c;
  flex-shrink: 0;
}

.groovy-editor-wrapper.is-fullscreen .editor-container {
  flex: 1;
  overflow: hidden;
}
</style>
