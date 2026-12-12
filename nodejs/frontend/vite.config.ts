import { fileURLToPath, URL } from 'node:url'
import path from 'path'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueJsx from '@vitejs/plugin-vue-jsx'
import vueDevTools from 'vite-plugin-vue-devtools'

export default defineConfig({
  plugins: [vue(), vueJsx(), vueDevTools()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
      '@agendafacil/core': path.resolve(import.meta.dirname, 'node_modules/@agendafacil/core'),
      '@agendafacil/frontend': path.resolve(import.meta.dirname, '../core/frontend/vuejs'),
    },
  },
})
