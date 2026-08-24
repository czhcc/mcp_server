import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, resolve(__dirname, '../docker'), 'MCP_')
  const frontendPort = Number.parseInt(env.MCP_FRONTEND_DEV_PORT || '3000', 10)
  const backendPort = env.MCP_BACKEND_PORT || '8080'

  return {
    plugins: [vue()],
    resolve: {
      alias: {
        '@': resolve(__dirname, 'src'),
      },
    },
    server: {
      host: '0.0.0.0',
      port: frontendPort,
      proxy: {
        '/api': {
          target: `http://localhost:${backendPort}`,
          changeOrigin: true,
        },
      },
    },
    build: {
      outDir: 'dist',
      sourcemap: true,
      rollupOptions: {
        output: {
          manualChunks: {
            monaco: ['monaco-editor', '@guolao/vue-monaco-editor'],
          },
        },
      },
    },
    optimizeDeps: {
      include: ['monaco-editor/esm/vs/editor/editor.worker'],
    },
  }
})
