import { defineConfig } from '@playwright/test';
import process from 'node:process';

export default defineConfig({
    testDir: './e2e',
    workers: 1,
    use: {
        baseURL: 'http://localhost:5173',
        channel: process.env.PLAYWRIGHT_CHANNEL,
        viewport: { width: 1440, height: 1000 },
        permissions: ['geolocation'],
        geolocation: { latitude: 47.9188, longitude: 106.9176 },
    },
    webServer: [
        { command: './scripts/run_backend.sh', cwd: '../backend',
            url: 'http://localhost:5000/path?start_lat=47.921&start_lon=106.918&end_lat=47.925&end_lon=106.930', reuseExistingServer: true },
        { command: 'pnpm dev --host 127.0.0.1 --port 5173 --strictPort', url: 'http://localhost:5173', reuseExistingServer: true },
    ],
});
