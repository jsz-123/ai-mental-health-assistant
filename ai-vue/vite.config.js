import vue from '@vitejs/plugin-vue'
import { defineConfig } from 'vite'
import { resolve } from 'path'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': resolve(import.meta.dirname, 'src'),
    },
  },
  server:{
    port: 8080,
    proxy:{
      '/api':{
        target:'http://159.75.169.224:1235',
        changeOrigin:true
      }
    }
  }
})
