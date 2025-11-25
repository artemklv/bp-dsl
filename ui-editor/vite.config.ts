import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import path from 'path'

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [react()],
  resolve: {
    alias: {
      'dsl-core': path.resolve(__dirname, '../dsl-core/build/compileSync/js/main/productionExecutable/kotlin/bp-dsl-dsl-core.js')
    }
  }
})
