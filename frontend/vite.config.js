import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

export default defineConfig({
  plugins: [react()],
  // O build vai para dentro do Java, que entrega a tela e a API juntas
  build: {
    outDir: '../src/main/resources/static',
    emptyOutDir: true,
  },
  // Só no desenvolvimento: repassa as chamadas para a API em Java, na mesma porta que ela usa
  server: {
    proxy: { '/api': `http://localhost:${process.env.PORT ?? 8080}` },
  },
})
