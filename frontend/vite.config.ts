import { defineConfig, type ProxyOptions } from 'vite';
import react from '@vitejs/plugin-react';

const apiTarget = process.env.VITE_API_TARGET || 'https://d20cenhi1qaasn.cloudfront.net';

const proxyPaths = ['/games', '/ranking', '/actuator', '/swagger-ui', '/v3'];

const proxyConfig: Record<string, ProxyOptions> = Object.fromEntries(
  proxyPaths.map((path) => [
    path,
    {
      target: apiTarget,
      changeOrigin: true,
      secure: true,
      configure: (proxy) => {
        proxy.on('proxyReq', (proxyReq) => {
          proxyReq.setHeader('origin', apiTarget);
        });
      },
    },
  ]),
);

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: proxyConfig,
  },
});
