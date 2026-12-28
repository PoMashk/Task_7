import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

const proxy = {
  '/api': process.env.TASK7_API_TARGET || 'http://127.0.0.1:8080',
};

export default defineConfig({
  plugins: [react()],
  server: { proxy },
  preview: { proxy },
});
