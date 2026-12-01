import { defineConfig } from 'vite-plus/test/config';

export default defineConfig({
  test: {
    include: ['src/service/**/*.test.ts', 'src/utils/**/*.test.ts'],
    environment: 'node'
  }
});
