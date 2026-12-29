import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  // En développement, les appels à /api sont transmis à Spring Boot (port 8080).
  server: { proxy: { '/api': 'http://localhost:8080' } },
  // Le site compilé est rangé dans le back : un seul programme à héberger.
  build: { outDir: '../backend/src/main/resources/static', emptyOutDir: true },
})
