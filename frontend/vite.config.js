import { defineConfig } from 'vite';
export default defineConfig({
  server: { port: 5173, strictPort: true, proxy: { '/api/utilisateurs': 'http://127.0.0.1:8083', '/api/annonces': 'http://127.0.0.1:8081' } },
  test: { environment: 'jsdom', setupFiles: './src/test-setup.js', maxWorkers: 1, testTimeout: 15000 },
});
