import { defineConfig, loadEnv } from 'vite'
import react, { reactCompilerPreset } from '@vitejs/plugin-react'
import babel from '@rolldown/plugin-babel'

// https://vite.dev/config/
export default defineConfig(({ mode }) => ({
  plugins: [
    react(),
    babel({ presets: [reactCompilerPreset()] })
  ],
  build: {
    rolldownOptions: {
      output: {
        codeSplitting: {
          groups: [
            { name: 'leaflet', test: /[/\\]node_modules[/\\]leaflet[/\\]/ },
            { name: 'react', test: /[/\\]node_modules[/\\](?:react|react-dom|scheduler)[/\\]/ },
          ],
        },
      },
    },
  },
  server: {
    proxy: {
      '/path': { target: loadEnv(mode, '.', '').VITE_API_URL || 'http://localhost:5000', changeOrigin: true },
    },
  },
}))
